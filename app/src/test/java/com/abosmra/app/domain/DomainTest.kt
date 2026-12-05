package com.abosmra.app.domain

import com.abosmra.app.data.Customer
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.data.Factory
import com.abosmra.app.data.FactoryPayment
import com.abosmra.app.data.Refill
import com.abosmra.app.data.Sale
import com.abosmra.app.data.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTest {

    private val now = System.currentTimeMillis()
    private fun daysAgo(d: Int) = now - d * DAY_MS

    // ---------------------------------------------------------------- التنسيق
    @Test
    fun formatsAmountsWithLatinDigitsAndCommas() {
        assertEquals("1,250,000", 1_250_000.0.fmt())
        assertEquals("0", 0.4.fmt())
        assertEquals("1", 0.5.fmt())
        assertEquals("12,000 د.ع", money(12000.0, "د.ع"))
        assertEquals("\u2066+5,000\u2069", signed(5000.0))
        assertEquals("\u2066−5,000\u2069", signed(-5000.0))
        assertEquals("\u20660\u2069", signed(0.2))
    }

    @Test
    fun digitsOnlyAcceptsArabicIndicAndPersianDigits() {
        assertEquals("12500", digitsOnly("١٢٥٠٠"))
        assertEquals("12500", digitsOnly("۱۲۵۰۰"))
        assertEquals("1250", digitsOnly("1,25 0 د.ع"))
        assertEquals("", digitsOnly("abc"))
    }

    @Test
    fun dateFormatsUseArabicMonthsAndLatinDigits() {
        val text = fmtDate(now)
        assertTrue(text, text.any { it in '0'..'9' })
        assertFalse(text, text.any { it in '٠'..'٩' })
    }

    @Test
    fun withDateKeepsTimeOfDay() {
        val original = now
        val other = addDays(now, -3)
        val changed = withDate(original, other)
        assertEquals(startOfDay(other), startOfDay(changed))
        assertEquals(original - startOfDay(original), changed - startOfDay(changed))
    }

    // ---------------------------------------------------------------- عمر الدين
    @Test
    fun oldestDebtUsesFirstInFirstOut() {
        val c = Customer(id = 1, name = "أ", createdAt = daysAgo(60))
        val sales = listOf(
            Sale(1, 1, daysAgo(40), 2, 10000.0, 0.0, 2), // دين 20,000 قبل 40 يومًا
            Sale(2, 1, daysAgo(10), 1, 10000.0, 0.0, 1), // دين 10,000 قبل 10 أيام
        )
        // تسديد 20,000 يغطي الأقدم كاملًا → الأقدم المتبقي هو بيع قبل 10 أيام
        val pays = listOf(CustomerPayment(1, 1, daysAgo(2), 20000.0))
        assertEquals(daysAgo(10), oldestUnpaid(c, sales, pays))
        // تسديد جزئي لا يغطي الأقدم
        assertEquals(daysAgo(40), oldestUnpaid(c, sales, listOf(CustomerPayment(1, 1, daysAgo(2), 5000.0))))
        // تسديد الكل
        assertNull(oldestUnpaid(c, sales, listOf(CustomerPayment(1, 1, daysAgo(2), 30000.0))))
    }

    @Test
    fun openingDebtCountsFromCreationDate() {
        val c = Customer(id = 1, name = "أ", openingDebt = 50000.0, createdAt = daysAgo(45))
        val st = buildState(listOf(c), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), Settings())
        val s = st.customer(1)!!
        assertEquals(45, s.debtDays(now))
        assertTrue(s.isOverdue(now))
        assertEquals(DebtAge.OVERDUE, debtAge(45))
        assertEquals(DebtAge.AGING, debtAge(15))
        assertEquals(DebtAge.FRESH, debtAge(14))
    }

    @Test
    fun settledCustomerHasNoAge() {
        val c = Customer(id = 1, name = "أ", createdAt = daysAgo(45))
        val st = buildState(
            listOf(c), listOf(Sale(1, 1, daysAgo(40), 1, 10000.0, 10000.0, 1)), emptyList(),
            emptyList(), emptyList(), emptyList(), Settings(),
        )
        assertNull(st.customer(1)!!.oldestDebtAt)
    }

    // ---------------------------------------------------------------- المخزون واليوم
    @Test
    fun stockFormulasAndLowStock() {
        val settings = Settings(openingFull = 20, openingEmpty = 5, lowStockThreshold = 5)
        val st = buildState(
            listOf(Customer(id = 1, name = "أ")),
            listOf(Sale(1, 1, now, 18, 10000.0, 0.0, 15)),
            emptyList(),
            listOf(Factory(id = 1, name = "م")),
            listOf(Refill(1, 1, now, 2, 7000.0, 0.0)),
            emptyList(),
            settings,
        )
        assertEquals(20 + 2 - 18, st.stockFull)
        assertEquals(5 - 2 + 15, st.stockEmpty)
        assertEquals(3, st.emptiesAtCustomers)
        assertTrue(st.lowStock)
    }

    @Test
    fun daySummaryAddsCashAndPayments() {
        val st = buildState(
            listOf(Customer(id = 1, name = "أ")),
            listOf(
                Sale(1, 1, now, 2, 10000.0, 15000.0, 2),
                Sale(2, 1, daysAgo(1), 5, 10000.0, 0.0, 5),
            ),
            listOf(CustomerPayment(1, 1, now, 7000.0)),
            listOf(Factory(id = 1, name = "م")),
            listOf(Refill(1, 1, now, 10, 7000.0, 30000.0)),
            listOf(FactoryPayment(1, 1, now, 5000.0)),
            Settings(),
        )
        val d = daySummary(st, now)
        assertEquals(1, d.salesCount)
        assertEquals(2, d.qtySold)
        assertEquals(15000.0 + 7000.0, d.collected, 0.0)
        assertEquals(5000.0, d.newDebt, 0.0)
        assertEquals(35000.0, d.paidToFactories, 0.0)
        assertEquals(22000.0 - 35000.0, d.netCash, 0.0)
    }

    // ---------------------------------------------------------------- واتساب والتذكير
    @Test
    fun normalizesIraqiMobileNumbers() {
        assertEquals("9647701234567", normalizeIraqMobile("07701234567"))
        assertEquals("9647701234567", normalizeIraqMobile("0770 123 4567"))
        assertEquals("9647701234567", normalizeIraqMobile("+964 770 123 4567"))
        assertEquals("9647701234567", normalizeIraqMobile("00964 7701234567"))
        assertEquals("9647701234567", normalizeIraqMobile("+964 07701234567"))
        assertEquals("9647701234567", normalizeIraqMobile("٠٧٧٠١٢٣٤٥٦٧"))
        assertEquals("9647801234567", normalizeIraqMobile("7801234567"))
        assertNull(normalizeIraqMobile("0771234"))
        assertNull(normalizeIraqMobile("015551234"))
        assertNull(normalizeIraqMobile(""))
    }

    @Test
    fun fillsReminderTemplate() {
        val t = "مرحبًا {الاسم}، عليك {المبلغ} {العملة}"
        assertEquals("مرحبًا علي، عليك 25,000 د.ع", fillReminder(t, " علي ", 25000.0, "د.ع", now))
        val link = whatsappLink("9647701234567", "مرحبا علي")
        assertTrue(link, link.startsWith("https://wa.me/9647701234567?text="))
        assertFalse(link, link.contains("+"))
        assertFalse(link, link.contains(" "))
    }
}
