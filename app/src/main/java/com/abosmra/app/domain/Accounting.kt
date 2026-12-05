package com.abosmra.app.domain

import com.abosmra.app.data.Customer
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.data.Factory
import com.abosmra.app.data.FactoryPayment
import com.abosmra.app.data.Refill
import com.abosmra.app.data.Sale
import com.abosmra.app.data.Settings

// =====================================================================================
// «العقد» الحسابي — منقول حرفيًا من النسخة 2.0 (Logic.kt). أي تغيير هنا يجب أن يبقي
// نتائج اختبارات AccountingTest كما هي.
// =====================================================================================

data class CustomerSummary(
    val customer: Customer,
    val debt: Double,
    val qtyBought: Int,
    val salesCount: Int,
    val totalBought: Double,
    val totalPaid: Double,
    val emptiesHeld: Int,
    val lastActivity: Long,
    /** تاريخ أقدم دين لم يُسدَّد بعد (حسب مبدأ: التسديد يغطي الأقدم أولًا)، أو null إن لا دين */
    val oldestDebtAt: Long? = null,
)

data class FactorySummary(
    val factory: Factory,
    val debt: Double,
    val qtyRefilled: Int,
    val refillCount: Int,
    val totalCost: Double,
    val totalPaid: Double,
    val lastActivity: Long,
)

data class AppState(
    val loaded: Boolean = false,
    val customers: List<CustomerSummary> = emptyList(),
    val factories: List<FactorySummary> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val payments: List<CustomerPayment> = emptyList(),
    val refills: List<Refill> = emptyList(),
    val factoryPayments: List<FactoryPayment> = emptyList(),
    val settings: Settings = Settings(),
    val stockFull: Int = 0,
    val stockEmpty: Int = 0,
    val emptiesAtCustomers: Int = 0,
    val totalCustomerDebt: Double = 0.0,
    val totalFactoryDebt: Double = 0.0,
    val debtorsCount: Int = 0,
    val totalSalesRevenue: Double = 0.0,
) {
    private val customerById by lazy { customers.associateBy { it.customer.id } }
    private val factoryById by lazy { factories.associateBy { it.factory.id } }

    fun customer(id: Long): CustomerSummary? = customerById[id]
    fun factory(id: Long): FactorySummary? = factoryById[id]

    val areas: List<String> by lazy {
        customers.map { it.customer.area.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
    }

    /** المخزون الممتلئ وصل حد التنبيه */
    val lowStock: Boolean get() = loaded && stockFull <= settings.lowStockThreshold

    /** نسبة الدين = مجموع الديون ÷ مجموع المبيعات (كما في الرئيسية في 2.0) */
    val debtRatio: Double
        get() = if (totalSalesRevenue > 0) (totalCustomerDebt / totalSalesRevenue).coerceIn(0.0, 1.0) else 0.0

    val isEmpty: Boolean get() = customers.isEmpty() && factories.isEmpty() && sales.isEmpty() && refills.isEmpty()
}

fun buildState(
    customers: List<Customer>,
    sales: List<Sale>,
    payments: List<CustomerPayment>,
    factories: List<Factory>,
    refills: List<Refill>,
    factoryPayments: List<FactoryPayment>,
    settings: Settings,
): AppState {
    val salesBy = sales.groupBy { it.customerId }
    val payBy = payments.groupBy { it.customerId }
    val cs = customers.map { c ->
        val s = salesBy[c.id].orEmpty()
        val p = payBy[c.id].orEmpty()
        val debt = c.openingDebt + s.sumOf { it.total() - it.paid } - p.sumOf { it.amount }
        val last = maxOf(
            c.createdAt,
            s.maxOfOrNull { it.date } ?: 0L,
            p.maxOfOrNull { it.date } ?: 0L,
        )
        CustomerSummary(
            customer = c,
            debt = debt,
            qtyBought = s.sumOf { it.qty },
            salesCount = s.size,
            totalBought = s.sumOf { it.total() },
            totalPaid = s.sumOf { it.paid } + p.sumOf { it.amount },
            emptiesHeld = s.sumOf { it.qty - it.emptyReturned },
            lastActivity = last,
            oldestDebtAt = if (debt > 0.5) oldestUnpaid(c, s, p) else null,
        )
    }

    val refBy = refills.groupBy { it.factoryId }
    val fpBy = factoryPayments.groupBy { it.factoryId }
    val fs = factories.map { f ->
        val r = refBy[f.id].orEmpty()
        val p = fpBy[f.id].orEmpty()
        val debt = f.openingDebt + r.sumOf { it.cost() - it.paid } - p.sumOf { it.amount }
        val last = maxOf(
            f.createdAt,
            r.maxOfOrNull { it.date } ?: 0L,
            p.maxOfOrNull { it.date } ?: 0L,
        )
        FactorySummary(
            factory = f,
            debt = debt,
            qtyRefilled = r.sumOf { it.qty },
            refillCount = r.size,
            totalCost = r.sumOf { it.cost() },
            totalPaid = r.sumOf { it.paid } + p.sumOf { it.amount },
            lastActivity = last,
        )
    }

    val refilledQty = refills.sumOf { it.qty }
    val soldQty = sales.sumOf { it.qty }
    return AppState(
        loaded = true,
        customers = cs,
        factories = fs,
        sales = sales,
        payments = payments,
        refills = refills,
        factoryPayments = factoryPayments,
        settings = settings,
        stockFull = settings.openingFull + refilledQty - soldQty,
        stockEmpty = settings.openingEmpty - refilledQty + sales.sumOf { it.emptyReturned },
        emptiesAtCustomers = sales.sumOf { it.qty - it.emptyReturned },
        totalCustomerDebt = cs.filter { it.debt > 0.5 }.sumOf { it.debt },
        totalFactoryDebt = fs.filter { it.debt > 0.5 }.sumOf { it.debt },
        debtorsCount = cs.count { it.debt > 0.5 },
        totalSalesRevenue = sales.sumOf { it.total() },
    )
}

// ------------------------------------------------------------------
// عمر الدين (جديد): التسديدات تغطي أقدم الديون أولًا
// ------------------------------------------------------------------

/** تاريخ أقدم مبلغ دين لم يُغطَّ بعد */
fun oldestUnpaid(c: Customer, sales: List<Sale>, payments: List<CustomerPayment>): Long? {
    data class Charge(val date: Long, val amount: Double)

    val charges = buildList {
        if (c.openingDebt > 0.5) add(Charge(c.createdAt, c.openingDebt))
        sales.forEach { val d = it.total() - it.paid; if (d > 0.5) add(Charge(it.date, d)) }
    }.sortedBy { it.date }
    var credit = payments.sumOf { it.amount } + (if (c.openingDebt < 0) -c.openingDebt else 0.0)
    for (ch in charges) {
        if (credit >= ch.amount - 0.5) {
            credit -= ch.amount
        } else {
            return ch.date
        }
    }
    return null
}

enum class DebtAge { FRESH, AGING, OVERDUE }

/** أخضر أقل من 15 يومًا، أصفر حتى 30، أحمر أكثر من 30 */
fun debtAge(days: Int): DebtAge = when {
    days > 30 -> DebtAge.OVERDUE
    days >= 15 -> DebtAge.AGING
    else -> DebtAge.FRESH
}

fun CustomerSummary.debtDays(now: Long): Int? = oldestDebtAt?.let { daysBetween(it, now).coerceAtLeast(0) }

fun CustomerSummary.isOverdue(now: Long): Boolean = (debtDays(now) ?: 0) > 30

// ------------------------------------------------------------------
// كشف الحساب
// ------------------------------------------------------------------

enum class EntryKind { OPENING, SALE, PAYMENT, REFILL, FACTORY_PAYMENT }

/**
 * سطر في كشف الحساب. [delta] موجب = دين يزيد، سالب = تسديد. [balance] الرصيد بعد العملية.
 * التفاصيل (الكمية، السعر…) تُعرض في الواجهة بنصوص من strings.xml.
 */
data class LedgerEntry(
    val kind: EntryKind,
    val refId: Long,
    val date: Long,
    val delta: Double,
    val balance: Double,
    val qty: Int = 0,
    val unitPrice: Double = 0.0,
    val total: Double = 0.0,
    val paid: Double = 0.0,
    val emptyReturned: Int = 0,
    val note: String = "",
)

private fun runBalances(opening: LedgerEntry?, rest: List<LedgerEntry>): List<LedgerEntry> {
    val sorted = rest.sortedWith(compareBy({ it.date }, { it.kind.ordinal }, { it.refId }))
    val all = listOfNotNull(opening) + sorted
    var bal = 0.0
    val out = all.map {
        bal += it.delta
        it.copy(balance = bal)
    }
    return out.reversed()
}

fun customerLedger(c: Customer, sales: List<Sale>, payments: List<CustomerPayment>): List<LedgerEntry> {
    val opening = if (c.openingDebt != 0.0) {
        LedgerEntry(EntryKind.OPENING, 0, c.createdAt, c.openingDebt, 0.0, total = c.openingDebt)
    } else null
    val rest = ArrayList<LedgerEntry>()
    sales.forEach {
        rest += LedgerEntry(
            EntryKind.SALE, it.id, it.date, it.total() - it.paid, 0.0,
            qty = it.qty, unitPrice = it.unitPrice, total = it.total(), paid = it.paid,
            emptyReturned = it.emptyReturned, note = it.note,
        )
    }
    payments.forEach {
        rest += LedgerEntry(EntryKind.PAYMENT, it.id, it.date, -it.amount, 0.0, total = it.amount, paid = it.amount, note = it.note)
    }
    return runBalances(opening, rest)
}

fun factoryLedger(f: Factory, refills: List<Refill>, payments: List<FactoryPayment>): List<LedgerEntry> {
    val opening = if (f.openingDebt != 0.0) {
        LedgerEntry(EntryKind.OPENING, 0, f.createdAt, f.openingDebt, 0.0, total = f.openingDebt)
    } else null
    val rest = ArrayList<LedgerEntry>()
    refills.forEach {
        rest += LedgerEntry(
            EntryKind.REFILL, it.id, it.date, it.cost() - it.paid, 0.0,
            qty = it.qty, unitPrice = it.unitCost, total = it.cost(), paid = it.paid, note = it.note,
        )
    }
    payments.forEach {
        rest += LedgerEntry(EntryKind.FACTORY_PAYMENT, it.id, it.date, -it.amount, 0.0, total = it.amount, paid = it.amount, note = it.note)
    }
    return runBalances(opening, rest)
}

// ------------------------------------------------------------------
// النشاط الأخير
// ------------------------------------------------------------------

data class Activity(
    val kind: EntryKind,
    val refId: Long,
    val time: Long,
    /** معرّف الزبون أو المعمل */
    val partyId: Long,
    val qty: Int,
    val amount: Double,
)

fun recentActivity(state: AppState, limit: Int): List<Activity> {
    val list = ArrayList<Activity>()
    state.sales.take(limit).forEach { list += Activity(EntryKind.SALE, it.id, it.date, it.customerId, it.qty, it.total()) }
    state.payments.take(limit).forEach { list += Activity(EntryKind.PAYMENT, it.id, it.date, it.customerId, 0, it.amount) }
    state.refills.take(limit).forEach { list += Activity(EntryKind.REFILL, it.id, it.date, it.factoryId, it.qty, it.cost()) }
    state.factoryPayments.take(limit).forEach {
        list += Activity(EntryKind.FACTORY_PAYMENT, it.id, it.date, it.factoryId, 0, it.amount)
    }
    return list.sortedByDescending { it.time }.take(limit)
}

// ------------------------------------------------------------------
// التقارير
// ------------------------------------------------------------------

enum class ReportRange { TODAY, WEEK, MONTH, ALL }

/** [area] فارغة = «بدون منطقة» */
data class AreaStat(val area: String, val qty: Int, val revenue: Double, val debt: Double)

/** [name] = null للزبون المحذوف */
data class TopCustomer(val id: Long, val name: String?, val qty: Int, val total: Double)

data class Report(
    val salesCount: Int,
    val qtySold: Int,
    val revenue: Double,
    val paidAtSale: Double,
    val debtAdded: Double,
    val paymentsIn: Double,
    val refillCount: Int,
    val qtyRefilled: Int,
    val refillCost: Double,
    val paidToFactories: Double,
    val profit: Double,
    val cashRatio: Double,
    val debtRatio: Double,
    val collectionRatio: Double,
    val byArea: List<AreaStat>,
    val topCustomers: List<TopCustomer>,
)

fun rangeStart(range: ReportRange, now: Long = System.currentTimeMillis()): Long = when (range) {
    ReportRange.TODAY -> startOfDay(now)
    ReportRange.WEEK -> startOfDay(addDays(now, -6))
    ReportRange.MONTH -> startOfDay(addDays(now, -29))
    ReportRange.ALL -> 0L
}

fun buildReport(state: AppState, range: ReportRange, now: Long = System.currentTimeMillis()): Report {
    val from = rangeStart(range, now)
    val sales = state.sales.filter { it.date >= from }
    val pays = state.payments.filter { it.date >= from }
    val refills = state.refills.filter { it.date >= from }
    val fpays = state.factoryPayments.filter { it.date >= from }

    val qtySold = sales.sumOf { it.qty }
    val revenue = sales.sumOf { it.total() }
    val paidAtSale = sales.sumOf { it.paid }
    val debtAdded = revenue - paidAtSale
    val paymentsIn = pays.sumOf { it.amount }

    val allRefilledQty = state.refills.sumOf { it.qty }
    val avgCost = if (allRefilledQty > 0) state.refills.sumOf { it.cost() } / allRefilledQty
    else state.settings.refillCost

    val areaOf = state.customers.associate { it.customer.id to it.customer.area.trim() }
    val nameOf = state.customers.associate { it.customer.id to it.customer.name }
    val byArea = sales.groupBy { areaOf[it.customerId].orEmpty() }
        .map { (area, list) ->
            AreaStat(area, list.sumOf { it.qty }, list.sumOf { it.total() }, list.sumOf { it.total() - it.paid })
        }
        .sortedByDescending { it.qty }
    val top = sales.groupBy { it.customerId }
        .map { (id, list) -> TopCustomer(id, nameOf[id], list.sumOf { it.qty }, list.sumOf { it.total() }) }
        .sortedByDescending { it.qty }
        .take(5)

    return Report(
        salesCount = sales.size,
        qtySold = qtySold,
        revenue = revenue,
        paidAtSale = paidAtSale,
        debtAdded = debtAdded,
        paymentsIn = paymentsIn,
        refillCount = refills.size,
        qtyRefilled = refills.sumOf { it.qty },
        refillCost = refills.sumOf { it.cost() },
        paidToFactories = refills.sumOf { it.paid } + fpays.sumOf { it.amount },
        profit = revenue - qtySold * avgCost,
        cashRatio = if (revenue > 0) (paidAtSale / revenue).coerceIn(0.0, 1.0) else 0.0,
        debtRatio = if (revenue > 0) (debtAdded / revenue).coerceIn(0.0, 1.0) else 0.0,
        collectionRatio = if (revenue > 0) ((paidAtSale + paymentsIn) / revenue).coerceIn(0.0, 1.0) else 0.0,
        byArea = byArea,
        topCustomers = top,
    )
}

/** عدد الاسطوانات المباعة لكل يوم خلال آخر [days] يومًا (الأقدم أولًا) */
fun dailyQty(sales: List<Sale>, days: Int, now: Long = System.currentTimeMillis()): List<Pair<Long, Int>> {
    val today = startOfDay(now)
    return (days - 1 downTo 0).map { back ->
        val start = startOfDay(addDays(today, -back))
        val end = addDays(start, 1)
        start to sales.filter { it.date in start until end }.sumOf { it.qty }
    }
}

/** توزيع الديون حسب عمرها: (حديث، متوسط، متأخر) → (عدد، مبلغ) */
data class AgingBuckets(
    val fresh: Pair<Int, Double>,
    val aging: Pair<Int, Double>,
    val overdue: Pair<Int, Double>,
)

fun agingBuckets(state: AppState, now: Long = System.currentTimeMillis()): AgingBuckets {
    val debtors = state.customers.filter { it.debt > 0.5 }
    fun of(age: DebtAge) = debtors.filter { debtAge(it.debtDays(now) ?: 0) == age }.let { l -> l.size to l.sumOf { it.debt } }
    return AgingBuckets(of(DebtAge.FRESH), of(DebtAge.AGING), of(DebtAge.OVERDUE))
}

// ------------------------------------------------------------------
// اليوم: ملخص الرئيسية وإقفال اليوم
// ------------------------------------------------------------------

data class DaySummary(
    val dayStart: Long,
    val salesCount: Int,
    val qtySold: Int,
    val revenue: Double,
    val cashAtSale: Double,
    val paymentsIn: Double,
    val newDebt: Double,
    val refillCount: Int,
    val qtyRefilled: Int,
    val refillCost: Double,
    val paidToFactories: Double,
) {
    /** كل ما قُبض اليوم: نقد البيع + التسديدات (كما في الرئيسية في 2.0) */
    val collected: Double get() = cashAtSale + paymentsIn

    /** صافي النقد في اليد = المقبوض − المدفوع للمعامل */
    val netCash: Double get() = collected - paidToFactories

    val isEmpty: Boolean get() = salesCount == 0 && paymentsIn == 0.0 && refillCount == 0 && paidToFactories == 0.0
}

fun daySummary(state: AppState, day: Long = System.currentTimeMillis()): DaySummary {
    val start = startOfDay(day)
    val end = addDays(start, 1)
    val s = state.sales.filter { it.date in start until end }
    val p = state.payments.filter { it.date in start until end }
    val r = state.refills.filter { it.date in start until end }
    val fp = state.factoryPayments.filter { it.date in start until end }
    return DaySummary(
        dayStart = start,
        salesCount = s.size,
        qtySold = s.sumOf { it.qty },
        revenue = s.sumOf { it.total() },
        cashAtSale = s.sumOf { it.paid },
        paymentsIn = p.sumOf { it.amount },
        newDebt = s.sumOf { it.total() - it.paid },
        refillCount = r.size,
        qtyRefilled = r.sumOf { it.qty },
        refillCost = r.sumOf { it.cost() },
        paidToFactories = r.sumOf { it.paid } + fp.sumOf { it.amount },
    )
}
