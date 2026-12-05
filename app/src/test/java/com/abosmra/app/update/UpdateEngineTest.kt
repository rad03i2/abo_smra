package com.abosmra.app.update

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** آلة حالات التحديث كاملة بشبكة وهمية: التحقق ← تنزيل ← فحص ← جاهز، وحالات الفشل والإلغاء */
class UpdateEngineTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @After
    fun tearDown() = scope.cancel()

    private val data = sampleBytes(120_000)
    private val updatesDir get() = File(tmp.root, "cache/updates")

    private fun engine(
        transport: Transport,
        current: String = "3.1",
        verify: (File) -> UpdateError? = { null },
    ) = UpdateEngine(scope, UpdateRepository(transport), updatesDir, Version.parse(current)!!, verify)

    /** شبكة تردّ بإصدار [tag] ثم بملف [data] */
    private fun serving(tag: String = "v3.2", onDownload: () -> HttpReply = { reply(200, data) }) = FakeTransport { url, _ ->
        when {
            url == UpdateConfig.API_LATEST -> reply(200, releaseJson(tag, size = data.size.toLong(), sha = sha256(data)).toByteArray())
            url.endsWith("/AboSmra.apk") -> onDownload()
            else -> error("unexpected $url")
        }
    }

    private fun UpdateEngine.await(timeoutMs: Long = 10_000, p: (UpdateState) -> Boolean): UpdateState =
        runBlocking { withTimeout(timeoutMs) { state.first(p) } }

    private fun UpdateEngine.checked(): UpdateState.Available {
        check()
        return await { it is UpdateState.Available || it is UpdateState.Failed || it is UpdateState.UpToDate } as UpdateState.Available
    }

    // ---------------------------------------------------------------- التحقق
    @Test
    fun startsIdle() {
        assertEquals(UpdateState.Idle, engine(serving()).state.value)
    }

    @Test
    fun newerReleaseIsAvailable() {
        val e = engine(serving("v3.2"))
        val a = e.checked()
        assertEquals("v3.2", a.release.tag)
        assertEquals(data.size.toLong(), a.release.sizeBytes)
    }

    @Test
    fun sameOrOlderReleaseMeansUpToDate() {
        val same = engine(serving("v3.1"))
        same.check()
        assertEquals(UpdateState.UpToDate, same.await { it !is UpdateState.Idle && it !is UpdateState.Checking })

        val older = engine(serving("v3.0"))
        older.check()
        assertEquals(UpdateState.UpToDate, older.await { it !is UpdateState.Idle && it !is UpdateState.Checking })
    }

    @Test
    fun checkFailuresAreShownWithoutAReleaseSoRetryChecksAgain() {
        val e = engine(FakeTransport { _, _ -> throw IOException("offline") })
        e.check()
        val s = e.await { it is UpdateState.Failed } as UpdateState.Failed
        assertEquals(UpdateError.NETWORK, s.error)
        assertEquals(null, s.release)
    }

    @Test
    fun noPublishedReleaseIsAnError() {
        val e = engine(FakeTransport { _, _ -> reply(404) })
        e.check()
        assertEquals(UpdateError.NO_RELEASE, (e.await { it is UpdateState.Failed } as UpdateState.Failed).error)
    }

    @Test
    fun aSecondCheckWhileBusyIsIgnored() {
        val gate = CountDownLatch(1)
        val t = FakeTransport { _, _ ->
            gate.await(5, TimeUnit.SECONDS)
            reply(200, releaseJson("v3.2").toByteArray())
        }
        val e = engine(t)
        e.check()
        e.await { it is UpdateState.Checking }
        e.check()
        e.check()
        gate.countDown()
        e.await { it is UpdateState.Available }
        assertEquals(1, t.requests.size)
    }

    // ---------------------------------------------------------------- التنزيل
    @Test
    fun downloadLeadsToReadyWithTheVerifiedFile() {
        val e = engine(serving())
        e.checked()
        e.download()
        val ready = e.await { it is UpdateState.Ready || it is UpdateState.Failed } as UpdateState.Ready
        assertEquals("v3.2", ready.release.tag)
        assertArrayEquals(data, ready.file.readBytes())
        assertEquals(listOf(ready.file.name), updatesDir.list()!!.toList())
    }

    @Test
    fun downloadDoesNothingUnlessAReleaseIsAvailable() {
        val t = serving()
        val e = engine(t)
        e.download()
        assertEquals(UpdateState.Idle, e.state.value)
        assertTrue(t.requests.isEmpty())
    }

    @Test
    fun aFileThatFailsVerificationIsDeletedAndReported() {
        val e = engine(serving(), verify = { UpdateError.WRONG_APP })
        e.checked()
        e.download()
        val failed = e.await { it is UpdateState.Failed || it is UpdateState.Ready } as UpdateState.Failed
        assertEquals(UpdateError.WRONG_APP, failed.error)
        assertEquals("v3.2", failed.release?.tag)
        assertEquals(emptyList<String>(), updatesDir.list()!!.toList())
    }

    @Test
    fun failedDownloadCanBeRetriedAndThenSucceeds() {
        var attempts = 0
        val e = engine(serving(onDownload = { if (attempts++ == 0) throw IOException("dropped") else reply(200, data) }))
        e.checked()
        e.download()
        val failed = e.await { it is UpdateState.Failed || it is UpdateState.Ready } as UpdateState.Failed
        assertEquals(UpdateError.NETWORK, failed.error)
        // «إعادة المحاولة» بعد فشل التنزيل = تنزيل مرة أخرى (لا إعادة تحقق)
        e.download()
        e.await { it is UpdateState.Ready }
        assertEquals(2, attempts)
    }

    @Test
    fun corruptDownloadIsRejectedByTheDigest() {
        val e = engine(serving(onDownload = { reply(200, data.copyOf().also { it[10] = (it[10] + 1).toByte() }) }))
        e.checked()
        e.download()
        val failed = e.await { it is UpdateState.Failed || it is UpdateState.Ready } as UpdateState.Failed
        assertEquals(UpdateError.BAD_FILE, failed.error)
        assertEquals(emptyList<String>(), updatesDir.list()!!.toList())
    }

    @Test
    fun staleFilesFromEarlierDownloadsAreRemovedBeforeDownloading() {
        updatesDir.mkdirs()
        File(updatesDir, "AboSmra-3.0.apk").writeText("old")
        File(updatesDir, "AboSmra-3.1.apk.part").writeText("half")
        val e = engine(serving())
        e.checked()
        e.download()
        val ready = e.await { it is UpdateState.Ready } as UpdateState.Ready
        assertEquals(listOf(ready.file.name), updatesDir.list()!!.toList())
    }

    @Test
    fun cleanupRemovesLeftovers() {
        updatesDir.mkdirs()
        File(updatesDir, "AboSmra-3.0.apk").writeText("old")
        val e = engine(serving())
        e.cleanup()
        val deadline = System.currentTimeMillis() + 5_000
        while (updatesDir.list()!!.isNotEmpty() && System.currentTimeMillis() < deadline) Thread.sleep(10)
        assertEquals(emptyList<String>(), updatesDir.list()!!.toList())
    }

    // ---------------------------------------------------------------- الإلغاء
    @Test
    fun cancelDuringDownloadGoesBackToAvailableAndLeavesNoFiles() {
        val started = CountDownLatch(1)
        val slow = object : InputStream() {
            override fun read(): Int = read(ByteArray(1), 0, 1)
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                started.countDown()
                Thread.sleep(5)
                val n = minOf(len, 256)
                java.util.Arrays.fill(b, off, off + n, 3.toByte())
                return n
            }
        }
        val e = engine(serving(onDownload = { reply(200, stream = slow, length = 5_000_000) }))
        val available = e.checked()
        e.download()
        e.await { it is UpdateState.Downloading }
        assertTrue(started.await(5, TimeUnit.SECONDS))
        e.cancel()
        assertEquals(UpdateState.Available(available.release), e.state.value)
        // ثم يمكن بدء تنزيل جديد دون أن يتصادم مع بقايا الملغى
        e.download()
        e.await { it is UpdateState.Downloading }
        e.cancel()
        Thread.sleep(300)
        assertEquals(UpdateState.Available(available.release), e.state.value)
        assertEquals(emptyList<String>(), updatesDir.list()!!.toList())
    }

    @Test
    fun cancelOnAReadyFileDeletesItAndGoesBackToAvailable() {
        val e = engine(serving())
        e.checked()
        e.download()
        val ready = e.await { it is UpdateState.Ready } as UpdateState.Ready
        assertTrue(ready.file.exists())
        e.cancel()
        assertFalse(ready.file.exists())
        assertEquals(UpdateState.Available(ready.release), e.state.value)
        // ويمكن تنزيله من جديد
        e.download()
        assertTrue(e.await { it is UpdateState.Ready } is UpdateState.Ready)
    }

    @Test
    fun cancelDuringTheCheckGoesBackToIdleAndIgnoresTheLateAnswer() {
        val gate = CountDownLatch(1)
        val t = FakeTransport { _, _ ->
            gate.await(5, TimeUnit.SECONDS)
            reply(200, releaseJson("v3.2").toByteArray())
        }
        val e = engine(t)
        e.check()
        e.await { it is UpdateState.Checking }
        e.cancel()
        assertEquals(UpdateState.Idle, e.state.value)
        gate.countDown()
        Thread.sleep(200)
        assertEquals("الرد المتأخر لا يغيّر الحالة", UpdateState.Idle, e.state.value)
        // ويمكن التحقق من جديد
        e.check()
        e.await { it is UpdateState.Available }
    }

    @Test
    fun cancelIsIgnoredInOtherStates() {
        val e = engine(serving())
        e.cancel()
        assertEquals(UpdateState.Idle, e.state.value)
    }

    @Test
    fun checkIsIgnoredWhileAFileIsReady() {
        val t = serving()
        val e = engine(t)
        e.checked()
        e.download()
        e.await { it is UpdateState.Ready }
        val before = t.requests.size
        e.check()
        Thread.sleep(100)
        assertTrue(e.state.value is UpdateState.Ready)
        assertEquals(before, t.requests.size)
    }
}
