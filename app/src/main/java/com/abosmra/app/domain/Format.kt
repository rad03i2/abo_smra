package com.abosmra.app.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** عربي بأرقام لاتينية: أسماء الأشهر والأيام عربية والأرقام 0-9 */
val ArabicLatin: Locale = Locale.forLanguageTag("ar-IQ-u-nu-latn")

const val DAY_MS = 24L * 60 * 60 * 1000

private fun intFormat() = NumberFormat.getIntegerInstance(Locale.US)

/** مبلغ مقرَّب بفواصل آلاف وأرقام لاتينية: 1,250,000 */
fun Double.fmt(): String = intFormat().format(Math.round(this))
fun Int.fmt(): String = intFormat().format(this)
fun Long.fmt(): String = intFormat().format(this)

fun money(v: Double, cur: String): String = "${v.fmt()} $cur"

/** عزل اتجاهي (LRI … PDI) حتى تبقى الإشارة والأرقام بترتيبها داخل النص العربي */
fun ltr(s: String): String = "\u2066$s\u2069"

/** مبلغ بإشارة صريحة: +5,000 أو −5,000 (معزول اتجاهيًا) */
fun signed(v: Double): String {
    val sign = when {
        v > 0.5 -> "+"
        v < -0.5 -> "−"
        else -> ""
    }
    return ltr(sign + abs(v).fmt())
}

fun fmtDate(ms: Long): String = SimpleDateFormat("d MMMM yyyy", ArabicLatin).format(Date(ms))
fun fmtDay(ms: Long): String = SimpleDateFormat("EEEE d MMMM", ArabicLatin).format(Date(ms))
fun fmtWeekday(ms: Long): String = SimpleDateFormat("EEE", ArabicLatin).format(Date(ms))
fun fmtDayMonth(ms: Long): String = SimpleDateFormat("d/M", ArabicLatin).format(Date(ms))
fun fmtMonthYear(ms: Long): String = SimpleDateFormat("MMMM yyyy", ArabicLatin).format(Date(ms))
fun fmtTime(ms: Long): String = SimpleDateFormat("h:mm a", ArabicLatin).format(Date(ms))
fun fmtShortDate(ms: Long): String = SimpleDateFormat("d MMM", ArabicLatin).format(Date(ms))

/** أرقام لاتينية فقط (يحوّل الأرقام العربية الهندية إن كتبها المستخدم) */
fun digitsOnly(s: String): String = buildString {
    for (c in s) {
        val d = Character.digit(c, 10)
        if (d >= 0) append(d)
    }
}

fun startOfDay(ms: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = ms
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

fun addDays(ms: Long, days: Int): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = ms
    c.add(Calendar.DAY_OF_YEAR, days)
    return c.timeInMillis
}

/** عدد الأيام الكاملة (بالتقويم) بين يومين */
fun daysBetween(from: Long, to: Long): Int {
    val a = startOfDay(from)
    val b = startOfDay(to)
    return Math.round((b - a).toDouble() / DAY_MS).toInt()
}

/** يغيّر اليوم ويحافظ على وقت العملية (كما في النسخة 2.0) */
fun withDate(original: Long, dayMillis: Long): Long {
    val src = Calendar.getInstance().apply { timeInMillis = dayMillis }
    return Calendar.getInstance().apply {
        timeInMillis = original
        set(src.get(Calendar.YEAR), src.get(Calendar.MONTH), src.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

fun isSettled(debt: Double): Boolean = abs(debt) < 0.5
