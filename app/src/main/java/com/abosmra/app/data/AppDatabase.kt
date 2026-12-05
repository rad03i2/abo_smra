package com.abosmra.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * قاعدة البيانات `abosmra.db`.
 *
 * تحذير: لا تستعمل fallbackToDestructiveMigration أبدًا — أي تغيير في المخطط يحتاج Migration
 * مختبَرًا في MigrationTest، وإلا ضاعت ديون المستخدم.
 */
@Database(
    entities = [
        Customer::class, Factory::class, Sale::class, CustomerPayment::class,
        Refill::class, FactoryPayment::class, Settings::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        const val NAME = "abosmra.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { instance = it }
            }
    }
}

/** 1 → 2: إضافة أعمدة فقط (الحذف الناعم، السعر الخاص، حد التنبيه، نص التذكير). لا يُحذف أي شيء. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        for (table in listOf("customers", "factories", "sales", "customer_payments", "refills", "factory_payments")) {
            db.execSQL("ALTER TABLE `$table` ADD COLUMN `deletedAt` INTEGER DEFAULT NULL")
        }
        db.execSQL("ALTER TABLE `customers` ADD COLUMN `customPrice` REAL DEFAULT NULL")
        db.execSQL("ALTER TABLE `settings` ADD COLUMN `lowStockThreshold` INTEGER NOT NULL DEFAULT 5")
        db.execSQL("ALTER TABLE `settings` ADD COLUMN `reminderTemplate` TEXT NOT NULL DEFAULT ''")
    }
}

val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2)
