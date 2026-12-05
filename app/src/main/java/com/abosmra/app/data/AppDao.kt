package com.abosmra.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * كل الاستعلامات «الحية» تتجاهل المحذوف (deletedAt IS NOT NULL).
 * الحذف ناعم: يضع وقت الحذف، والاستعادة تمسحه، والتفريغ النهائي بعد 30 يومًا.
 */
@Dao
interface AppDao {
    // ---------------------------------------------------------------- قراءة حية
    @Query("SELECT * FROM customers WHERE deletedAt IS NULL ORDER BY name")
    fun customers(): Flow<List<Customer>>

    @Query("SELECT * FROM factories WHERE deletedAt IS NULL ORDER BY name")
    fun factories(): Flow<List<Factory>>

    @Query("SELECT * FROM sales WHERE deletedAt IS NULL ORDER BY date DESC, id DESC")
    fun sales(): Flow<List<Sale>>

    @Query("SELECT * FROM customer_payments WHERE deletedAt IS NULL ORDER BY date DESC, id DESC")
    fun payments(): Flow<List<CustomerPayment>>

    @Query("SELECT * FROM refills WHERE deletedAt IS NULL ORDER BY date DESC, id DESC")
    fun refills(): Flow<List<Refill>>

    @Query("SELECT * FROM factory_payments WHERE deletedAt IS NULL ORDER BY date DESC, id DESC")
    fun factoryPayments(): Flow<List<FactoryPayment>>

    @Query("SELECT * FROM settings WHERE id = 1")
    fun settings(): Flow<Settings?>

    // ---------------------------------------------------------------- سلة المحذوفات
    @Query("SELECT * FROM customers WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM factories WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedFactories(): Flow<List<Factory>>

    @Query("SELECT * FROM sales WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedSales(): Flow<List<Sale>>

    @Query("SELECT * FROM customer_payments WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedPayments(): Flow<List<CustomerPayment>>

    @Query("SELECT * FROM refills WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedRefills(): Flow<List<Refill>>

    @Query("SELECT * FROM factory_payments WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun deletedFactoryPayments(): Flow<List<FactoryPayment>>

    // ---------------------------------------------------------------- كتابة
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(c: Customer): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFactory(f: Factory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSale(s: Sale): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(p: CustomerPayment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRefill(r: Refill): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFactoryPayment(p: FactoryPayment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(s: Settings)

    // ---------------------------------------------------------------- حذف ناعم / استعادة
    @Query("UPDATE customers SET deletedAt = :at WHERE id = :id")
    suspend fun markCustomer(id: Long, at: Long?)

    @Query("UPDATE factories SET deletedAt = :at WHERE id = :id")
    suspend fun markFactory(id: Long, at: Long?)

    @Query("UPDATE sales SET deletedAt = :at WHERE id = :id")
    suspend fun markSale(id: Long, at: Long?)

    @Query("UPDATE customer_payments SET deletedAt = :at WHERE id = :id")
    suspend fun markPayment(id: Long, at: Long?)

    @Query("UPDATE refills SET deletedAt = :at WHERE id = :id")
    suspend fun markRefill(id: Long, at: Long?)

    @Query("UPDATE factory_payments SET deletedAt = :at WHERE id = :id")
    suspend fun markFactoryPayment(id: Long, at: Long?)

    /** حذف عمليات زبون مع الزبون (نفس الوقت ليُستعاد الكل معًا) */
    @Query("UPDATE sales SET deletedAt = :at WHERE customerId = :customerId AND deletedAt IS NULL")
    suspend fun markSalesOf(customerId: Long, at: Long)

    @Query("UPDATE customer_payments SET deletedAt = :at WHERE customerId = :customerId AND deletedAt IS NULL")
    suspend fun markPaymentsOf(customerId: Long, at: Long)

    @Query("UPDATE refills SET deletedAt = :at WHERE factoryId = :factoryId AND deletedAt IS NULL")
    suspend fun markRefillsOf(factoryId: Long, at: Long)

    @Query("UPDATE factory_payments SET deletedAt = :at WHERE factoryId = :factoryId AND deletedAt IS NULL")
    suspend fun markFactoryPaymentsOf(factoryId: Long, at: Long)

    @Query("UPDATE sales SET deletedAt = NULL WHERE customerId = :customerId AND deletedAt = :at")
    suspend fun restoreSalesOf(customerId: Long, at: Long)

    @Query("UPDATE customer_payments SET deletedAt = NULL WHERE customerId = :customerId AND deletedAt = :at")
    suspend fun restorePaymentsOf(customerId: Long, at: Long)

    @Query("UPDATE refills SET deletedAt = NULL WHERE factoryId = :factoryId AND deletedAt = :at")
    suspend fun restoreRefillsOf(factoryId: Long, at: Long)

    @Query("UPDATE factory_payments SET deletedAt = NULL WHERE factoryId = :factoryId AND deletedAt = :at")
    suspend fun restoreFactoryPaymentsOf(factoryId: Long, at: Long)

    // ---------------------------------------------------------------- حذف نهائي
    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun purgeSale(id: Long)

    @Query("DELETE FROM customer_payments WHERE id = :id")
    suspend fun purgePayment(id: Long)

    @Query("DELETE FROM refills WHERE id = :id")
    suspend fun purgeRefill(id: Long)

    @Query("DELETE FROM factory_payments WHERE id = :id")
    suspend fun purgeFactoryPayment(id: Long)

    @Query("DELETE FROM sales WHERE customerId = :customerId AND deletedAt IS NOT NULL")
    suspend fun purgeDeletedSalesOf(customerId: Long)

    @Query("DELETE FROM customer_payments WHERE customerId = :customerId AND deletedAt IS NOT NULL")
    suspend fun purgeDeletedPaymentsOf(customerId: Long)

    @Query("DELETE FROM refills WHERE factoryId = :factoryId AND deletedAt IS NOT NULL")
    suspend fun purgeDeletedRefillsOf(factoryId: Long)

    @Query("DELETE FROM factory_payments WHERE factoryId = :factoryId AND deletedAt IS NOT NULL")
    suspend fun purgeDeletedFactoryPaymentsOf(factoryId: Long)

    @Query("DELETE FROM customers WHERE id = :id AND deletedAt IS NOT NULL")
    suspend fun purgeCustomer(id: Long)

    @Query("DELETE FROM factories WHERE id = :id AND deletedAt IS NOT NULL")
    suspend fun purgeFactory(id: Long)

    @Query("SELECT id FROM customers WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun expiredCustomerIds(before: Long): List<Long>

    @Query("SELECT id FROM factories WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun expiredFactoryIds(before: Long): List<Long>

    @Query("DELETE FROM sales WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun purgeSalesBefore(before: Long)

    @Query("DELETE FROM customer_payments WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun purgePaymentsBefore(before: Long)

    @Query("DELETE FROM refills WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun purgeRefillsBefore(before: Long)

    @Query("DELETE FROM factory_payments WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun purgeFactoryPaymentsBefore(before: Long)

    // ---------------------------------------------------------------- استيراد / نسخ احتياطي
    @Query("DELETE FROM customers")
    suspend fun clearCustomers()

    @Query("DELETE FROM factories")
    suspend fun clearFactories()

    @Query("DELETE FROM sales")
    suspend fun clearSales()

    @Query("DELETE FROM customer_payments")
    suspend fun clearPayments()

    @Query("DELETE FROM refills")
    suspend fun clearRefills()

    @Query("DELETE FROM factory_payments")
    suspend fun clearFactoryPayments()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(list: List<Customer>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFactories(list: List<Factory>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSales(list: List<Sale>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(list: List<CustomerPayment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRefills(list: List<Refill>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFactoryPayments(list: List<FactoryPayment>)
}
