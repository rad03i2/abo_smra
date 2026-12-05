package com.abosmra.app.ui

import androidx.compose.ui.text.AnnotatedString
import com.abosmra.app.ui.components.ThousandsTransformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** فاصلة الآلاف داخل حقول المبالغ: النص الظاهر صحيح ومؤشر الكتابة لا يقفز أو يخرج من النص */
class ThousandsTransformationTest {
    private fun show(raw: String) = ThousandsTransformation().filter(AnnotatedString(raw))

    @Test
    fun insertsCommaEveryThreeDigits() {
        assertEquals("", show("").text.text)
        assertEquals("5", show("5").text.text)
        assertEquals("999", show("999").text.text)
        assertEquals("1,000", show("1000").text.text)
        assertEquals("12,500", show("12500").text.text)
        assertEquals("100,000", show("100000").text.text)
        assertEquals("1,234,567", show("1234567").text.text)
        assertEquals("10,000,000", show("10000000").text.text)
    }

    @Test
    fun storedValueIsNotChanged() {
        // التحويل بصري فقط: النص الأصلي الذي يخزَّن يبقى أرقامًا بلا فواصل
        val raw = "2500000"
        val shown = show(raw).text.text
        assertEquals(raw, shown.replace(",", ""))
    }

    @Test
    fun cursorAtEndStaysAtEnd() {
        for (n in 0..12) {
            val raw = "1".repeat(n)
            val t = show(raw)
            assertEquals("طول=$n", t.text.length, t.offsetMapping.originalToTransformed(n))
            assertEquals("طول=$n", n, t.offsetMapping.transformedToOriginal(t.text.length))
        }
    }

    @Test
    fun mappingsRoundTripAndStayInBounds() {
        for (n in 0..12) {
            val raw = "9".repeat(n)
            val t = show(raw)
            val map = t.offsetMapping
            var prev = -1
            for (o in 0..n) {
                val shown = map.originalToTransformed(o)
                assertTrue("داخل الحدود (n=$n, o=$o)", shown in 0..t.text.length)
                assertTrue("غير متناقص (n=$n, o=$o)", shown >= prev)
                prev = shown
                assertEquals("ذهابًا وإيابًا (n=$n, o=$o)", o, map.transformedToOriginal(shown))
            }
            var prevOrig = -1
            for (s in 0..t.text.length) {
                val orig = map.transformedToOriginal(s)
                assertTrue("داخل الحدود (n=$n, s=$s)", orig in 0..n)
                assertTrue("غير متناقص (n=$n, s=$s)", orig >= prevOrig)
                prevOrig = orig
            }
        }
    }

    @Test
    fun cursorInsideTheNumberMapsToTheRightDigit() {
        // "1234" تظهر "1,234": المؤشر بعد الرقم الثاني (2) يقابل الموضع 3 في النص الظاهر
        val t = show("1234")
        assertEquals("1,234", t.text.text)
        assertEquals(3, t.offsetMapping.originalToTransformed(2))
        assertEquals(2, t.offsetMapping.transformedToOriginal(3))
        // المؤشر قبل الفاصلة أو بعدها يقابل الموضع نفسه في النص الأصلي (بعد الرقم الأول)
        assertEquals(1, t.offsetMapping.transformedToOriginal(1))
        assertEquals(1, t.offsetMapping.transformedToOriginal(2))
    }
}
