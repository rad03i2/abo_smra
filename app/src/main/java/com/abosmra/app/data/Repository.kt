package com.abosmra.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/** كل البيانات الحية (غير المحذوفة) */
data class RawData(
    val customers: List<Customer>,
    val sales: List<Sale>,
    val payments: List<CustomerPayment>,
    val factories: List<Factory>,
    val refills: List<Refill>,
    val factoryPayments: List<FactoryPayment>,
    val settings: Settings,
)

/** محتوى سلة المحذوفات */
data class Trash(
    val customers: List<Customer> = emptyList(),
    val factories: List<Factory> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val payments: List<CustomerPayment> = emptyList(),
    val refills: List<Refill> = emptyList(),
    val factoryPayments: List<FactoryPayment> = emptyList(),
) {
    val isEmpty: Boolean
        get() = customers.isEmpty() && factories.isEmpty() && sales.isEmpty() &&
            payments.isEmpty() && refills.isEmpty() && factoryPayments.isEmpty()
}

/** ما يلزم للتراجع عن حذف */
sealed interface Deleted {
    data class CustomerItem(val id: Long, val at: Long) : Deleted
    data class FactoryItem(val id: Long, val at: Long) : Deleted
    data class SaleItem(val id: Long) : Deleted
    data class PaymentItem(val id: Long) : Deleted
    data class RefillItem(val id: Long) : Deleted
    data class FactoryPaymentItem(val id: Long) : Deleted
}

private class PartA(val c: List<Customer>, val s: List<Sale>, val p: List<CustomerPayment>)
private class PartB(val f: List<Factory>, val r: List<Refill>, val fp: List<FactoryPayment>, val st: Settings?)

class Repository(private val db: AppDatabase) {
    private val dao = db.dao()

    val data: Flow<RawData> = combine(
        combine(dao.customers(), dao.sales(), dao.payments()) { c, s, p -> PartA(c, s, p) },
        combine(dao.factories(), dao.refills(), dao.factoryPayments(), dao.settings()) { f, r, fp, st ->
            PartB(f, r, fp, st)
        },
    ) { a, b -> RawData(a.c, a.s, a.p, b.f, b.r, b.fp, b.st ?: Settings()) }

    val trash: Flow<Trash> = combine(
        combine(dao.deletedCustomers(), dao.deletedSales(), dao.deletedPayments()) { c, s, p -> PartA(c, s, p) },
        combine(dao.deletedFactories(), dao.deletedRefills(), dao.deletedFactoryPayments()) { f, r, fp ->
            PartB(f, r, fp, null)
        },
    ) { a, b -> Trash(a.c, b.f, a.s, a.p, b.r, b.fp) }

    // ---------------------------------------------------------------- حفظ (إضافة أو تعديل)
    suspend fun saveCustomer(c: Customer): Long = dao.upsertCustomer(c).let { if (c.id != 0L) c.id else it }
    suspend fun saveFactory(f: Factory): Long = dao.upsertFactory(f).let { if (f.id != 0L) f.id else it }
    suspend fun saveSale(s: Sale): Long = dao.upsertSale(s)
    suspend fun savePayment(p: CustomerPayment): Long = dao.upsertPayment(p)
    suspend fun saveRefill(r: Refill): Long = dao.upsertRefill(r)
    suspend fun saveFactoryPayment(p: FactoryPayment): Long = dao.upsertFactoryPayment(p)
    suspend fun saveSettings(s: Settings) = dao.saveSettings(s.copy(id = 1))
    suspend fun currentSettings(): Settings = dao.settings().first() ?: Settings()

    // ---------------------------------------------------------------- حذف ناعم
    suspend fun deleteCustomer(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        db.withTransaction {
            dao.markSalesOf(id, now)
            dao.markPaymentsOf(id, now)
            dao.markCustomer(id, now)
        }
        return Deleted.CustomerItem(id, now)
    }

    suspend fun deleteFactory(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        db.withTransaction {
            dao.markRefillsOf(id, now)
            dao.markFactoryPaymentsOf(id, now)
            dao.markFactory(id, now)
        }
        return Deleted.FactoryItem(id, now)
    }

    suspend fun deleteSale(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        dao.markSale(id, now); return Deleted.SaleItem(id)
    }

    suspend fun deletePayment(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        dao.markPayment(id, now); return Deleted.PaymentItem(id)
    }

    suspend fun deleteRefill(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        dao.markRefill(id, now); return Deleted.RefillItem(id)
    }

    suspend fun deleteFactoryPayment(id: Long, now: Long = System.currentTimeMillis()): Deleted {
        dao.markFactoryPayment(id, now); return Deleted.FactoryPaymentItem(id)
    }

    /** تراجع عن حذف / استعادة من السلة */
    suspend fun restore(item: Deleted) {
        when (item) {
            is Deleted.CustomerItem -> db.withTransaction {
                dao.markCustomer(item.id, null)
                dao.restoreSalesOf(item.id, item.at)
                dao.restorePaymentsOf(item.id, item.at)
            }
            is Deleted.FactoryItem -> db.withTransaction {
                dao.markFactory(item.id, null)
                dao.restoreRefillsOf(item.id, item.at)
                dao.restoreFactoryPaymentsOf(item.id, item.at)
            }
            is Deleted.SaleItem -> dao.markSale(item.id, null)
            is Deleted.PaymentItem -> dao.markPayment(item.id, null)
            is Deleted.RefillItem -> dao.markRefill(item.id, null)
            is Deleted.FactoryPaymentItem -> dao.markFactoryPayment(item.id, null)
        }
    }

    /** حذف نهائي من السلة */
    suspend fun purge(item: Deleted) {
        when (item) {
            is Deleted.CustomerItem -> db.withTransaction {
                dao.purgeDeletedSalesOf(item.id)
                dao.purgeDeletedPaymentsOf(item.id)
                dao.purgeCustomer(item.id)
            }
            is Deleted.FactoryItem -> db.withTransaction {
                dao.purgeDeletedRefillsOf(item.id)
                dao.purgeDeletedFactoryPaymentsOf(item.id)
                dao.purgeFactory(item.id)
            }
            is Deleted.SaleItem -> dao.purgeSale(item.id)
            is Deleted.PaymentItem -> dao.purgePayment(item.id)
            is Deleted.RefillItem -> dao.purgeRefill(item.id)
            is Deleted.FactoryPaymentItem -> dao.purgeFactoryPayment(item.id)
        }
    }

    /** تفريغ ما مضى عليه أكثر من [days] يومًا في السلة (أو كل السلة عند days = 0) */
    suspend fun purgeTrash(now: Long = System.currentTimeMillis(), days: Int = TRASH_DAYS) {
        val before = if (days <= 0) Long.MAX_VALUE else now - days * DAY_MS
        db.withTransaction {
            dao.expiredCustomerIds(before).forEach {
                dao.purgeDeletedSalesOf(it); dao.purgeDeletedPaymentsOf(it); dao.purgeCustomer(it)
            }
            dao.expiredFactoryIds(before).forEach {
                dao.purgeDeletedRefillsOf(it); dao.purgeDeletedFactoryPaymentsOf(it); dao.purgeFactory(it)
            }
            dao.purgeSalesBefore(before)
            dao.purgePaymentsBefore(before)
            dao.purgeRefillsBefore(before)
            dao.purgeFactoryPaymentsBefore(before)
        }
    }

    // ---------------------------------------------------------------- نسخ احتياطي
    suspend fun snapshot(): Snapshot {
        val d = data.first()
        return Snapshot(d.customers, d.factories, d.sales, d.payments, d.refills, d.factoryPayments, d.settings)
    }

    /** يستبدل كل البيانات (ومنها السلة) بمحتوى النسخة الاحتياطية، داخل معاملة واحدة */
    suspend fun replaceAll(snap: Snapshot) {
        db.withTransaction {
            dao.clearSales()
            dao.clearPayments()
            dao.clearRefills()
            dao.clearFactoryPayments()
            dao.clearCustomers()
            dao.clearFactories()
            dao.insertCustomers(snap.customers.map { it.copy(deletedAt = null) })
            dao.insertFactories(snap.factories.map { it.copy(deletedAt = null) })
            dao.insertSales(snap.sales.map { it.copy(deletedAt = null) })
            dao.insertPayments(snap.payments.map { it.copy(deletedAt = null) })
            dao.insertRefills(snap.refills.map { it.copy(deletedAt = null) })
            dao.insertFactoryPayments(snap.factoryPayments.map { it.copy(deletedAt = null) })
            dao.saveSettings(snap.settings.copy(id = 1))
        }
    }

    companion object {
        const val TRASH_DAYS = 30
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
