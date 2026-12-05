package com.abosmra.app.update

import java.net.URI

/**
 * إعدادات التحديث من داخل التطبيق.
 *
 * الاتصال بالإنترنت هنا **عند ضغط المستخدم زر التحقق فقط**، ولا يُرسل أي شيء من بيانات التطبيق:
 * طلبات قراءة (GET) لصفحة الإصدارات العامة ثم تنزيل ملف الـ APK المنشور فيها.
 */
object UpdateConfig {
    const val OWNER = "rad03i2"
    const val REPO = "abo_smra"

    /** اسم ملف الـ APK في كل إصدار (يثبّته سير بناء GitHub Actions) */
    const val APK_NAME = "AboSmra.apk"

    const val API_LATEST = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"

    /** يعيد التوجيه إلى صفحة آخر إصدار: نقرأ منه رقم الإصدار إن تعذّر استعمال واجهة البرمجة */
    const val WEB_LATEST = "https://github.com/$OWNER/$REPO/releases/latest"

    fun apkUrl(tag: String) = "https://github.com/$OWNER/$REPO/releases/download/$tag/$APK_NAME"

    /** أكبر حجم مقبول للملف المنزَّل (حماية من ملف ضخم يملأ التخزين) */
    const val MAX_APK_BYTES = 80L * 1024 * 1024
}

/** سبب فشل التحديث (يُترجم إلى رسالة عربية في الواجهة) */
enum class UpdateError {
    /** لا إنترنت أو انقطع الاتصال */
    NETWORK,

    /** GitHub لا يرد الآن (خطأ خادم، حدّ طلبات…) */
    SERVER,

    /** لا يوجد إصدار منشور أو ملف APK فيه */
    NO_RELEASE,

    /** الملف المنزَّل ناقص أو تالف أو لا يطابق بصمته */
    BAD_FILE,

    /** الملف ليس لهذا التطبيق، أو بتوقيع مختلف، أو ليس أحدث من المثبَّت */
    WRONG_APP,

    /** لا مساحة كافية للتنزيل */
    STORAGE,

    /** رابط خارج المصادر الرسمية رُفض */
    BLOCKED,

    /** خطأ غير متوقع */
    UNKNOWN,
}

class UpdateException(val error: UpdateError, message: String? = null, cause: Throwable? = null) : Exception(message ?: error.name, cause)

/**
 * رقم إصدار من أجزاء رقمية (3.1 أو 3.1.2). المقارنة تتجاهل الأصفار الأخيرة: 3.1 = 3.1.0.
 * `v3.1` و `3.1-test.2` يُقرآن 3.1 (نتجاهل البادئة v وأي لاحقة بعد الأرقام).
 */
class Version private constructor(val parts: List<Int>) : Comparable<Version> {

    override fun compareTo(other: Version): Int {
        for (i in 0 until maxOf(parts.size, other.parts.size)) {
            val a = parts.getOrElse(i) { 0 }
            val b = other.parts.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }

    override fun equals(other: Any?) = other is Version && parts == other.parts
    override fun hashCode() = parts.hashCode()
    override fun toString() = parts.joinToString(".")

    companion object {
        fun of(vararg parts: Int) = Version(normalize(parts.toList()))

        fun parse(raw: String): Version? {
            val core = raw.trim().removePrefix("v").removePrefix("V").takeWhile { it.isDigit() || it == '.' }
            val numbers = core.split('.').filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: return null }
            return if (numbers.isEmpty()) null else Version(normalize(numbers))
        }

        private fun normalize(p: List<Int>): List<Int> {
            val trimmed = p.dropLastWhile { it == 0 }
            return trimmed.ifEmpty { listOf(0) }
        }
    }
}

/** الروابط المسموحة: HTTPS فقط ومن مضيفات GitHub الرسمية (بما فيها شبكة ملفات الإصدارات التي يحوّل إليها) */
object UrlPolicy {
    private val EXACT_HOSTS = setOf("github.com", "api.github.com")

    fun isAllowed(url: String): Boolean {
        val uri = try {
            URI(url)
        } catch (e: Exception) {
            return false
        }
        val host = uri.host?.lowercase() ?: return false
        val hostOk = host in EXACT_HOSTS || host.endsWith(".githubusercontent.com")
        return uri.scheme.equals("https", ignoreCase = true) && uri.userInfo == null && (uri.port == -1 || uri.port == 443) && hostOk
    }
}
