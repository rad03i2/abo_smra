package com.abosmra.app.domain

import java.net.URLEncoder

/**
 * يحوّل رقم هاتف عراقي إلى الصيغة الدولية بدون + (مثال: 07701234567 → 9647701234567).
 * يقبل: 07xxxxxxxxx، 7xxxxxxxxx، +9647…، 009647…، +964 07…، والأرقام العربية الهندية والمسافات والشرطات.
 * يرجع null إن لم يكن رقم موبايل عراقيًا صالحًا.
 */
fun normalizeIraqMobile(raw: String): String? {
    var d = digitsOnly(raw)
    d = when {
        d.startsWith("00964") -> d.substring(5)
        d.startsWith("964") -> d.substring(3)
        else -> d
    }
    if (d.startsWith("0")) d = d.substring(1)
    return if (d.length == 10 && d.startsWith("7")) "964$d" else null
}

/** رابط واتساب مع نص جاهز (يفتح تطبيق واتساب، والتطبيق نفسه لا يتصل بالإنترنت) */
fun whatsappLink(intlPhone: String, text: String): String =
    "https://wa.me/$intlPhone?text=" + URLEncoder.encode(text, "UTF-8").replace("+", "%20")

/** الحقول المتاحة في نص التذكير */
object ReminderFields {
    const val NAME = "{الاسم}"
    const val AMOUNT = "{المبلغ}"
    const val CURRENCY = "{العملة}"
    const val DATE = "{التاريخ}"
    val all = listOf(NAME, AMOUNT, CURRENCY, DATE)
}

fun fillReminder(template: String, name: String, debt: Double, currency: String, now: Long): String =
    template
        .replace(ReminderFields.NAME, name.trim())
        .replace(ReminderFields.AMOUNT, debt.fmt())
        .replace(ReminderFields.CURRENCY, currency)
        .replace(ReminderFields.DATE, fmtDate(now))
