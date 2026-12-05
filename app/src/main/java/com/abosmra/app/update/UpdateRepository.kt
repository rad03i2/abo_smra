package com.abosmra.app.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URI
import java.security.MessageDigest

/**
 * يبحث عن أحدث إصدار ويُنزّله. لا يعرف شيئًا عن واجهة أندرويد (قابل للاختبار بالكامل).
 * كل رابط (وكل تحويل) يمرّ على [UrlPolicy]: HTTPS ومضيفات GitHub فقط.
 */
class UpdateRepository(private val transport: Transport = UrlConnectionTransport()) {

    /** أحدث إصدار منشور. يجرّب واجهة GitHub أولًا، فإن تعذّرت (حدّ الطلبات مثلًا) يقرأ الرقم من رابط التحويل. */
    suspend fun latest(): ReleaseInfo = withContext(Dispatchers.IO) {
        try {
            fromApi()
        } catch (e: CancellationException) {
            throw e
        } catch (e: UpdateException) {
            if (e.error == UpdateError.NO_RELEASE) throw e
            fromRedirect()
        }
    }

    private fun fromApi(): ReleaseInfo = open(UpdateConfig.API_LATEST, API_HEADERS).use { reply ->
        when (reply.code) {
            200 -> parseRelease(readText(reply))
            404 -> throw UpdateException(UpdateError.NO_RELEASE, "HTTP 404")
            else -> throw UpdateException(UpdateError.SERVER, "HTTP ${reply.code}")
        }
    }

    private fun fromRedirect(): ReleaseInfo {
        // لا نتبع التحويل: يكفينا رأس Location الذي يحمل الوسم
        val reply = try {
            transport.get(UpdateConfig.WEB_LATEST, WEB_HEADERS)
        } catch (e: IOException) {
            throw UpdateException(UpdateError.NETWORK, cause = e)
        }
        reply.use {
            if (it.code !in REDIRECT_CODES) throw UpdateException(if (it.code == 404) UpdateError.NO_RELEASE else UpdateError.SERVER, "HTTP ${it.code}")
            val location = it.header("location") ?: throw UpdateException(UpdateError.SERVER, "no location")
            val absolute = URI(UpdateConfig.WEB_LATEST).resolve(location).toString()
            if (!UrlPolicy.isAllowed(absolute)) throw UpdateException(UpdateError.BLOCKED, absolute)
            val tag = tagFromReleaseLocation(absolute) ?: throw UpdateException(UpdateError.NO_RELEASE, "no tag in $absolute")
            return ReleaseInfo(tag, Version.parse(tag)!!, notes = "", apkUrl = UpdateConfig.apkUrl(tag), sizeBytes = null, sha256 = null)
        }
    }

    /**
     * ينزّل ملف الإصدار إلى [dest] مع تقدّم (المنجَز، الكلي أو -1). يتحقق من الحجم والبصمة إن عُرفا.
     * عند أي فشل أو إلغاء يُحذف الملف الجزئي.
     */
    suspend fun download(info: ReleaseInfo, dest: File, onProgress: (done: Long, total: Long) -> Unit): File =
        withContext(Dispatchers.IO) {
            val dir = dest.parentFile ?: throw UpdateException(UpdateError.STORAGE, "no parent")
            if (!dir.isDirectory && !dir.mkdirs()) throw UpdateException(UpdateError.STORAGE, "mkdirs")
            val part = File(dir, dest.name + ".part")
            try {
                open(info.apkUrl, DOWNLOAD_HEADERS).use { reply ->
                    if (reply.code != 200) throw UpdateException(if (reply.code == 404) UpdateError.NO_RELEASE else UpdateError.SERVER, "HTTP ${reply.code}")
                    val body = reply.body ?: throw UpdateException(UpdateError.SERVER, "empty body")
                    val total = reply.contentLength.takeIf { it > 0 } ?: info.sizeBytes ?: -1L
                    if (total > UpdateConfig.MAX_APK_BYTES) throw UpdateException(UpdateError.BAD_FILE, "too large")

                    val digest = MessageDigest.getInstance("SHA-256")
                    var done = 0L
                    var lastEmit = 0L
                    val buffer = ByteArray(BUFFER_BYTES)
                    try {
                        part.outputStream().use { out ->
                            while (true) {
                                ensureActive()
                                val n = try {
                                    body.read(buffer)
                                } catch (e: IOException) {
                                    throw UpdateException(UpdateError.NETWORK, cause = e)
                                }
                                if (n < 0) break
                                out.write(buffer, 0, n)
                                digest.update(buffer, 0, n)
                                done += n
                                if (done > UpdateConfig.MAX_APK_BYTES) throw UpdateException(UpdateError.BAD_FILE, "too large")
                                val now = System.nanoTime()
                                if (now - lastEmit >= PROGRESS_INTERVAL_NS) {
                                    lastEmit = now
                                    onProgress(done, total)
                                }
                            }
                        }
                    } catch (e: IOException) {
                        // قراءة الشبكة حُوّلت أعلاه إلى UpdateException؛ ما بقي هو الكتابة على التخزين
                        throw UpdateException(UpdateError.STORAGE, cause = e)
                    }
                    onProgress(done, if (total > 0) total else done)

                    if (total > 0 && done != total) throw UpdateException(UpdateError.BAD_FILE, "truncated: $done of $total")
                    val expected = info.sha256
                    if (expected != null && !expected.equals(digest.digest().toHex(), ignoreCase = true)) {
                        throw UpdateException(UpdateError.BAD_FILE, "digest mismatch")
                    }
                }
                if (dest.exists() && !dest.delete()) throw UpdateException(UpdateError.STORAGE, "replace")
                if (!part.renameTo(dest)) throw UpdateException(UpdateError.STORAGE, "rename")
                dest
            } finally {
                if (part.exists()) part.delete()
            }
        }

    // ---------------------------------------------------------------- أدوات داخلية

    /** يفتح الرابط ويتبع التحويلات (حتى 5) مع فحص كل مضيف؛ يرمي UpdateException عند الرفض أو انقطاع الاتصال */
    private fun open(startUrl: String, headers: Map<String, String>): HttpReply {
        var url = startUrl
        repeat(MAX_REDIRECTS + 1) {
            if (!UrlPolicy.isAllowed(url)) throw UpdateException(UpdateError.BLOCKED, url)
            val reply = try {
                transport.get(url, headers)
            } catch (e: IOException) {
                throw UpdateException(UpdateError.NETWORK, cause = e)
            }
            if (reply.code !in REDIRECT_CODES) return reply
            val location = reply.header("location")
            reply.close()
            if (location == null) throw UpdateException(UpdateError.SERVER, "redirect without location")
            url = try {
                URI(url).resolve(location).toString()
            } catch (e: Exception) {
                throw UpdateException(UpdateError.SERVER, "bad redirect", e)
            }
        }
        throw UpdateException(UpdateError.SERVER, "too many redirects")
    }

    private fun readText(reply: HttpReply): String {
        val body = reply.body ?: throw UpdateException(UpdateError.SERVER, "empty body")
        try {
            val bytes = body.readNBytesCapped(MAX_JSON_BYTES)
            return String(bytes, Charsets.UTF_8)
        } catch (e: IOException) {
            throw UpdateException(UpdateError.NETWORK, cause = e)
        }
    }

    private companion object {
        const val MAX_REDIRECTS = 5
        const val MAX_JSON_BYTES = 1_000_000
        const val BUFFER_BYTES = 32 * 1024
        const val PROGRESS_INTERVAL_NS = 100_000_000L
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        const val AGENT = "AboSmra-Updater"
        val API_HEADERS = mapOf(
            "Accept" to "application/vnd.github+json",
            "X-GitHub-Api-Version" to "2022-11-28",
            "User-Agent" to AGENT,
        )
        val WEB_HEADERS = mapOf("User-Agent" to AGENT)
        val DOWNLOAD_HEADERS = mapOf("Accept" to "application/octet-stream", "Accept-Encoding" to "identity", "User-Agent" to AGENT)
    }
}

private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

/** يقرأ حتى [max] بايت ويرمي إن زاد الردّ عنها (حماية من ردّ ضخم غير متوقع) */
private fun java.io.InputStream.readNBytesCapped(max: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(8 * 1024)
    while (true) {
        val n = read(buf)
        if (n < 0) break
        out.write(buf, 0, n)
        if (out.size() > max) throw UpdateException(UpdateError.SERVER, "response too large")
    }
    return out.toByteArray()
}
