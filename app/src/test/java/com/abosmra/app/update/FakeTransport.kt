package com.abosmra.app.update

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/** شبكة وهمية: تسجّل الطلبات وتردّ بما يحدده الاختبار */
class FakeTransport(private val handler: (url: String, headers: Map<String, String>) -> HttpReply) : Transport {
    val requests = java.util.Collections.synchronizedList(mutableListOf<String>())
    val headersSeen = java.util.Collections.synchronizedList(mutableListOf<Map<String, String>>())

    override fun get(url: String, headers: Map<String, String>): HttpReply {
        requests += url
        headersSeen += headers
        return handler(url, headers)
    }
}

fun reply(
    code: Int,
    body: ByteArray? = null,
    headers: Map<String, String> = emptyMap(),
    length: Long = body?.size?.toLong() ?: -1L,
    stream: InputStream? = body?.let { ByteArrayInputStream(it) },
): HttpReply = HttpReply(code, headers.mapKeys { it.key.lowercase() }, stream, length)

fun redirect(to: String, code: Int = 302) = reply(code, headers = mapOf("Location" to to))

fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

/** نص JSON لإصدار منشور بالشكل الذي تردّ به GitHub (الحقول التي نقرؤها فقط) */
fun releaseJson(tag: String, size: Long = 1_000, sha: String? = null, notes: String = "- تحسينات"): String {
    val digest = if (sha != null) ""","digest":"sha256:$sha"""" else ""
    return """{"tag_name":"$tag","draft":false,"prerelease":false,"body":${org.json.JSONObject.quote(notes)},
        "assets":[{"name":"AboSmra.apk","size":$size,"browser_download_url":"https://github.com/rad03i2/abo_smra/releases/download/$tag/AboSmra.apk"$digest}]}"""
}

/** بايتات عشوائية ثابتة (نفس البذرة = نفس المحتوى) */
fun sampleBytes(n: Int): ByteArray = ByteArray(n).also { java.util.Random(42).nextBytes(it) }

/** ينفجر بـ IOException بعد أن يعطي [okBytes] بايت */
class FailingStream(private val okBytes: Int) : InputStream() {
    private var given = 0
    override fun read(): Int = if (given++ < okBytes) 1 else throw IOException("connection reset")
    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (given >= okBytes) throw IOException("connection reset")
        val n = minOf(len, okBytes - given)
        java.util.Arrays.fill(b, off, off + n, 1.toByte())
        given += n
        return n
    }
}
