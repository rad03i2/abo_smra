package com.abosmra.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// ملاحظة مهمة: أسماء الجداول والأعمدة القديمة لا تتغير أبدًا (بيانات المستخدم الحالية).
// الأعمدة الجديدة في الإصدار 2: deletedAt (حذف ناعم)، customPrice، lowStockThreshold، reminderTemplate.

/** زبون (مدين أو غير مدين) */
@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val area: String = "",
    val notes: String = "",
    val openingDebt: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    /** سعر خاص لهذا الزبون (فارغ = السعر الافتراضي) */
    @ColumnInfo(defaultValue = "NULL") val customPrice: Double? = null,
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
)

/** معمل تعبئة الغاز */
@Entity(tableName = "factories")
data class Factory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val notes: String = "",
    val openingDebt: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
)

/** عملية بيع اسطوانات لزبون */
@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val date: Long,
    val qty: Int,
    val unitPrice: Double,
    val paid: Double,
    val emptyReturned: Int,
    val note: String = "",
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
) {
    fun total(): Double = qty * unitPrice
}

/** تسديد من زبون */
@Entity(tableName = "customer_payments")
data class CustomerPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val date: Long,
    val amount: Double,
    val note: String = "",
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
)

/** تعبئة اسطوانات فارغة في معمل */
@Entity(tableName = "refills")
data class Refill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val factoryId: Long,
    val date: Long,
    val qty: Int,
    val unitCost: Double,
    val paid: Double,
    val note: String = "",
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
) {
    fun cost(): Double = qty * unitCost
}

/** دفعة للمعمل */
@Entity(tableName = "factory_payments")
data class FactoryPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val factoryId: Long,
    val date: Long,
    val amount: Double,
    val note: String = "",
    @ColumnInfo(defaultValue = "NULL") val deletedAt: Long? = null,
)

/** الإعدادات (صف واحد) */
@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey val id: Int = 1,
    val salePrice: Double = 10000.0,
    val refillCost: Double = 7000.0,
    val openingFull: Int = 0,
    val openingEmpty: Int = 0,
    val currency: String = "د.ع",
    /** تنبيه عندما يصبح المخزون الممتلئ بهذا العدد أو أقل */
    @ColumnInfo(defaultValue = "5") val lowStockThreshold: Int = 5,
    /** نص رسالة التذكير (فارغ = النص الافتراضي) */
    @ColumnInfo(defaultValue = "''") val reminderTemplate: String = "",
)
