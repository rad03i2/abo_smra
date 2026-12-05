package com.abosmra.app.screenshots

import com.abosmra.app.data.Customer
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.data.Factory
import com.abosmra.app.data.FactoryPayment
import com.abosmra.app.data.Refill
import com.abosmra.app.data.Sale
import com.abosmra.app.data.Settings
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.buildState

/** بيانات تجريبية واقعية للقطات الشاشة (لا علاقة لها ببيانات أي مستخدم) */
object SampleData {
    private const val DAY = 86_400_000L
    private val now = System.currentTimeMillis()
    private fun ago(days: Int, hour: Int = 0) = now - days * DAY - hour * 3_600_000L

    val settings = Settings(
        salePrice = 10_000.0,
        refillCost = 7_000.0,
        openingFull = 30,
        openingEmpty = 40,
        currency = "د.ع",
        lowStockThreshold = 5,
    )

    private val customers = listOf(
        Customer(1, "أبو علي الكرادي", "07701234567", "الكرادة", createdAt = ago(70)),
        Customer(2, "مطعم دجلة", "07801112233", "المنصور", createdAt = ago(60)),
        Customer(3, "أم زينب", "07509876543", "الزعفرانية", createdAt = ago(50)),
        Customer(4, "حسين كاظم", "07712345678", "الشعب", createdAt = ago(45)),
        Customer(5, "مقهى الأصدقاء", "07901234000", "الكرادة", createdAt = ago(40)),
        Customer(6, "علي الموسوي", "07805550000", "الأعظمية", createdAt = ago(35)),
        Customer(7, "فرن النور", "07701119999", "المنصور", openingDebt = 45_000.0, createdAt = ago(60)),
        Customer(8, "سلمان العبيدي", "", "الزعفرانية", createdAt = ago(20)),
    )

    private val sales = listOf(
        Sale(1, 1, ago(45), 6, 10_000.0, 0.0, 6),
        Sale(2, 1, ago(40), 3, 10_000.0, 5_000.0, 3),
        Sale(3, 2, ago(22), 10, 10_000.0, 0.0, 8),
        Sale(4, 2, ago(10), 8, 10_000.0, 0.0, 8),
        Sale(5, 2, ago(3), 6, 10_000.0, 0.0, 6, note = "توصيل للمطبخ"),
        Sale(6, 3, ago(5), 3, 10_000.0, 0.0, 3),
        Sale(7, 4, ago(12), 4, 10_000.0, 40_000.0, 4),
        Sale(8, 5, ago(33), 12, 10_000.0, 0.0, 12),
        Sale(9, 6, ago(8), 2, 10_000.0, 20_000.0, 2),
        Sale(10, 7, ago(2), 2, 10_000.0, 10_000.0, 2),
        Sale(11, 8, ago(1), 5, 9_000.0, 45_000.0, 4, note = "سعر خاص"),
        Sale(12, 4, ago(0), 2, 10_000.0, 20_000.0, 2),
    )

    private val payments = listOf(
        CustomerPayment(1, 1, ago(15), 20_000.0, "دفعة نقدًا"),
        CustomerPayment(2, 6, ago(4), 10_000.0),
        CustomerPayment(3, 2, ago(1), 50_000.0, "عن طريق زين كاش"),
    )

    private val factories = listOf(
        Factory(1, "معمل الرافدين", "07705556666", openingDebt = 0.0, createdAt = ago(80)),
        Factory(2, "معمل دجلة للغاز", "07811112222", createdAt = ago(75)),
    )

    private val refills = listOf(
        Refill(1, 1, ago(30), 40, 7_000.0, 140_000.0),
        Refill(2, 1, ago(10), 30, 7_000.0, 100_000.0),
        Refill(3, 2, ago(20), 20, 7_000.0, 140_000.0),
    )

    private val factoryPayments = listOf(
        FactoryPayment(1, 1, ago(5), 50_000.0, "تسديد جزء من الحساب"),
    )

    val state: AppState = buildState(customers, sales, payments, factories, refills, factoryPayments, settings)

    /** نفس البيانات مع مخزون ممتلئ قليل لإظهار تنبيه النقص */
    val lowStockState: AppState = state.copy(settings = settings.copy(lowStockThreshold = 100))

    val empty: AppState = buildState(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), settings)
}
