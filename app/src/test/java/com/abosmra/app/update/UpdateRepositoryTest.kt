package com.abosmra.app.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class UpdateRepositoryTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val apkUrl = "https://github.com/rad03i2/abo_smra/releases/download/v3.2/AboSmra.apk"
    private val cdn = "https://objects.githubusercontent.com/github-production-release-asset/1/2?X-Amz-Signature=abc"

    private fun info(size: Long? = null, sha: String? = null) =
        ReleaseInfo("v3.2", Version.of(3, 2), "", apkUrl, size, sha)

    private fun errorOf(block: () -> Unit): UpdateError {
        try {
            block()
        } catch (e: UpdateException) {
            return e.error
        }
        fail("كان يجب أن يفشل")
        error("unreachable")
    }

    private fun dest() = File(tmp.root, "updates/AboSmra-3.2.apk")

    // ---------------------------------------------------------------- أحدث إصدار
    @Test
    fun latestReadsTheApiAndSendsOnlyAGetWithPlainHeaders() {
        val t = FakeTransport { url, _ ->
            assertEquals(UpdateConfig.API_LATEST, url)
            reply(200, releaseJson("v3.2", size = 2_700_000, sha = "ab".repeat(32)).toByteArray())
        }
        val r = runBlocking { UpdateRepository(t).latest() }
        assertEquals("v3.2", r.tag)
        assertEquals(Version.of(3, 2), r.version)
        assertEquals(2_700_000L, r.sizeBytes)
        assertEquals(1, t.requests.size)
        val headers = t.headersSeen.single()
        assertEquals("application/vnd.github+json", headers["Accept"])
        // لا شيء من بيانات المستخدم: رؤوس تعريفية فقط
        assertEquals(setOf("Accept", "X-GitHub-Api-Version", "User-Agent"), headers.keys)
    }

    @Test
    fun latestFallsBackToTheRedirectWhenTheApiIsLimited() {
        val t = FakeTransport { url, _ ->
            when (url) {
                UpdateConfig.API_LATEST -> reply(403, """{"message":"API rate limit exceeded"}""".toByteArray())
                UpdateConfig.WEB_LATEST -> redirect("https://github.com/rad03i2/abo_smra/releases/tag/v3.3")
                else -> error("unexpected $url")
            }
        }
        val r = runBlocking { UpdateRepository(t).latest() }
        assertEquals("v3.3", r.tag)
        assertEquals(UpdateConfig.apkUrl("v3.3"), r.apkUrl)
        assertNull(r.sizeBytes)
        assertNull(r.sha256)
        assertEquals(listOf(UpdateConfig.API_LATEST, UpdateConfig.WEB_LATEST), t.requests)
    }

    @Test
    fun latestFallsBackWhenTheApiReturnsGarbage() {
        val t = FakeTransport { url, _ ->
            if (url == UpdateConfig.API_LATEST) reply(200, "<html>oops</html>".toByteArray())
            else redirect("/rad03i2/abo_smra/releases/tag/v3.4")
        }
        assertEquals("v3.4", runBlocking { UpdateRepository(t).latest() }.tag)
    }

    @Test
    fun noPublishedReleaseIsReportedWithoutFallback() {
        val t = FakeTransport { _, _ -> reply(404, """{"message":"Not Found"}""".toByteArray()) }
        assertEquals(UpdateError.NO_RELEASE, errorOf { runBlocking { UpdateRepository(t).latest() } })
        assertEquals(listOf(UpdateConfig.API_LATEST), t.requests)
    }

    @Test
    fun latestReportsNetworkFailure() {
        val t = FakeTransport { _, _ -> throw IOException("no route") }
        assertEquals(UpdateError.NETWORK, errorOf { runBlocking { UpdateRepository(t).latest() } })
    }

    @Test
    fun redirectFallbackRefusesForeignLocations() {
        val t = FakeTransport { url, _ ->
            if (url == UpdateConfig.API_LATEST) reply(500) else redirect("https://evil.example/rad03i2/abo_smra/releases/tag/v9.9")
        }
        assertEquals(UpdateError.BLOCKED, errorOf { runBlocking { UpdateRepository(t).latest() } })
    }

    // ---------------------------------------------------------------- التنزيل
    @Test
    fun downloadFollowsTheCdnRedirectAndVerifiesTheDigest() {
        val data = sampleBytes(300_000)
        val t = FakeTransport { url, headers ->
            when (url) {
                apkUrl -> redirect(cdn)
                cdn -> {
                    assertEquals("identity", headers["Accept-Encoding"])
                    reply(200, data)
                }
                else -> error("unexpected $url")
            }
        }
        val progress = mutableListOf<Pair<Long, Long>>()
        val out = runBlocking { UpdateRepository(t).download(info(size = data.size.toLong(), sha = sha256(data)), dest()) { d, total -> progress += d to total } }
        assertEquals(dest(), out)
        assertArrayEquals(data, out.readBytes())
        assertEquals(listOf(apkUrl, cdn), t.requests)
        assertEquals(data.size.toLong() to data.size.toLong(), progress.last())
        assertTrue(progress.all { it.first <= it.second })
        assertEquals("لا يبقى ملف جزئي", listOf("AboSmra-3.2.apk"), dest().parentFile!!.list()!!.toList())
    }

    @Test
    fun downloadReplacesAnOlderFileWithTheSameName() {
        val data = sampleBytes(1_000)
        dest().parentFile!!.mkdirs()
        dest().writeText("old")
        val t = FakeTransport { _, _ -> reply(200, data) }
        runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } }
        assertArrayEquals(data, dest().readBytes())
    }

    @Test
    fun downloadRejectsAWrongDigest() {
        val data = sampleBytes(5_000)
        val t = FakeTransport { _, _ -> reply(200, data) }
        assertEquals(UpdateError.BAD_FILE, errorOf { runBlocking { UpdateRepository(t).download(info(sha = "0".repeat(64)), dest()) { _, _ -> } } })
        assertFalse(dest().exists())
        assertEquals(emptyList<String>(), dest().parentFile!!.list()!!.toList())
    }

    @Test
    fun downloadRejectsATruncatedFile() {
        val data = sampleBytes(600)
        val t = FakeTransport { _, _ -> reply(200, data, length = 1_000) }
        assertEquals(UpdateError.BAD_FILE, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
        assertFalse(dest().exists())
    }

    @Test
    fun downloadRejectsAnOversizedFileBeforeReadingIt() {
        val t = FakeTransport { _, _ -> reply(200, ByteArray(10), length = UpdateConfig.MAX_APK_BYTES + 1) }
        assertEquals(UpdateError.BAD_FILE, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
        assertFalse(dest().exists())
    }

    @Test
    fun downloadBlocksRedirectsToOtherHosts() {
        val t = FakeTransport { url, _ ->
            if (url == apkUrl) redirect("https://evil.example.com/AboSmra.apk") else error("لا يجوز الاتصال بـ $url")
        }
        assertEquals(UpdateError.BLOCKED, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
        assertEquals(listOf(apkUrl), t.requests)
    }

    @Test
    fun downloadBlocksDowngradeToHttp() {
        val t = FakeTransport { url, _ ->
            if (url == apkUrl) redirect("http://github.com/rad03i2/abo_smra/AboSmra.apk") else error("لا يجوز الاتصال بـ $url")
        }
        assertEquals(UpdateError.BLOCKED, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
    }

    @Test
    fun downloadStopsAfterTooManyRedirects() {
        val t = FakeTransport { _, _ -> redirect("https://github.com/loop") }
        assertEquals(UpdateError.SERVER, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
        assertEquals(6, t.requests.size)
    }

    @Test
    fun downloadMapsHttpErrors() {
        assertEquals(UpdateError.NO_RELEASE, errorOf { runBlocking { UpdateRepository(FakeTransport { _, _ -> reply(404) }).download(info(), dest()) { _, _ -> } } })
        assertEquals(UpdateError.SERVER, errorOf { runBlocking { UpdateRepository(FakeTransport { _, _ -> reply(503) }).download(info(), dest()) { _, _ -> } } })
        assertEquals(UpdateError.NETWORK, errorOf { runBlocking { UpdateRepository(FakeTransport { _, _ -> throw IOException("down") }).download(info(), dest()) { _, _ -> } } })
    }

    @Test
    fun downloadCutOffMidwayIsANetworkErrorAndLeavesNothing() {
        val t = FakeTransport { _, _ -> reply(200, stream = FailingStream(okBytes = 70_000), length = 200_000) }
        assertEquals(UpdateError.NETWORK, errorOf { runBlocking { UpdateRepository(t).download(info(), dest()) { _, _ -> } } })
        assertEquals(emptyList<String>(), dest().parentFile!!.list()!!.toList())
    }

    @Test
    fun downloadReportsStorageProblems() {
        val blocker = tmp.newFile("not-a-folder")
        val t = FakeTransport { _, _ -> reply(200, sampleBytes(100)) }
        assertEquals(UpdateError.STORAGE, errorOf { runBlocking { UpdateRepository(t).download(info(), File(blocker, "x.apk")) { _, _ -> } } })
    }

    @Test
    fun cancellingADownloadRemovesThePartialFile() = runBlocking {
        val started = CountDownLatch(1)
        val slow = object : InputStream() {
            override fun read(): Int = read(ByteArray(1), 0, 1)
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                started.countDown()
                Thread.sleep(5)
                val n = minOf(len, 512)
                java.util.Arrays.fill(b, off, off + n, 7.toByte())
                return n
            }
        }
        val t = FakeTransport { _, _ -> reply(200, stream = slow, length = 50_000_000) }
        val job = async(Dispatchers.Default) { UpdateRepository(t).download(info(), dest()) { _, _ -> } }
        assertTrue(started.await(5, TimeUnit.SECONDS))
        job.cancel()
        withTimeout(5_000) { job.join() }
        assertTrue(job.isCancelled)
        assertFalse(dest().exists())
        assertEquals(emptyList<String>(), dest().parentFile!!.list()!!.toList())
        assertNotNull(t.requests.firstOrNull())
    }
}
