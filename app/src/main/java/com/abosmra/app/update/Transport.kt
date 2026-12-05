package com.abosmra.app.update

import java.io.Closeable
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/** ردّ HTTP: الرمز والرؤوس (بحروف صغيرة) والمحتوى. يجب إغلاقه بعد القراءة. */
class HttpReply(
    val code: Int,
    private val headers: Map<String, String>,
    val body: InputStream?,
    /** طول المحتوى بالبايت أو -1 إن لم يُعلن */
    val contentLength: Long,
    private val onClose: () -> Unit = {},
) : Closeable {
    fun header(name: String): String? = headers[name.lowercase()]

    override fun close() {
        try {
            body?.close()
        } catch (_: Exception) {
        }
        onClose()
    }
}

/** طبقة الشبكة (تُستبدل في الاختبارات بنسخة وهمية) */
fun interface Transport {
    /** GET بلا تتبّع تلقائي للتحويلات؛ يرمي IOException عند انقطاع الاتصال */
    fun get(url: String, headers: Map<String, String>): HttpReply
}

/** التنفيذ الحقيقي على HttpURLConnection (بلا مكتبات خارجية) */
class UrlConnectionTransport : Transport {
    override fun get(url: String, headers: Map<String, String>): HttpReply {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.instanceFollowRedirects = false // نتتبّع التحويلات يدويًا للتحقق من كل مضيف
        conn.connectTimeout = CONNECT_TIMEOUT_MS
        conn.readTimeout = READ_TIMEOUT_MS
        conn.useCaches = false
        conn.requestMethod = "GET"
        headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
        try {
            val code = conn.responseCode
            val replyHeaders = HashMap<String, String>()
            for ((k, v) in conn.headerFields) {
                if (k != null && v.isNotEmpty()) replyHeaders[k.lowercase()] = v.first()
            }
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            return HttpReply(code, replyHeaders, stream, conn.contentLengthLong) { conn.disconnect() }
        } catch (e: Exception) {
            conn.disconnect()
            throw e
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 30_000
    }
}
