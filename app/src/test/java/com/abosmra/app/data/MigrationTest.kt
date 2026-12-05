package com.abosmra.app.data

import com.abosmra.app.ROBOLECTRIC_SDK
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * أهم اختبار في المشروع: قاعدة بيانات المستخدم الحالية (الإصدار 1 من النسخة 2.0)
 * تُرحَّل إلى الإصدار 2 دون أن يضيع أو يتغير أي رقم.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [ROBOLECTRIC_SDK])
class MigrationTest {

    private val dbName = "migration-test.db"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun migrate1To2KeepsAllData() {
        helper.createDatabase(dbName, 1).apply {
            execSQL("INSERT INTO customers (id, name, phone, area, notes, openingDebt, createdAt) VALUES (1, 'أبو علي', '07701234567', 'القرية', 'ملاحظة', 25000.0, 1700000000000)")
            execSQL("INSERT INTO customers (id, name, phone, area, notes, openingDebt, createdAt) VALUES (2, 'حسين', '', '', '', 0.0, 1700000100000)")
            execSQL("INSERT INTO factories (id, name, phone, notes, openingDebt, createdAt) VALUES (1, 'معمل الرحمة', '', '', 150000.0, 1700000000000)")
            execSQL("INSERT INTO sales (id, customerId, date, qty, unitPrice, paid, emptyReturned, note) VALUES (5, 1, 1700100000000, 3, 10000.0, 15000.0, 2, 'نصف')")
            execSQL("INSERT INTO customer_payments (id, customerId, date, amount, note) VALUES (7, 1, 1700200000000, 5000.0, '')")
            execSQL("INSERT INTO refills (id, factoryId, date, qty, unitCost, paid, note) VALUES (3, 1, 1700050000000, 20, 7000.0, 0.0, '')")
            execSQL("INSERT INTO factory_payments (id, factoryId, date, amount, note) VALUES (4, 1, 1700060000000, 70000.0, '')")
            execSQL("INSERT INTO settings (id, salePrice, refillCost, openingFull, openingEmpty, currency) VALUES (1, 10500.0, 7200.0, 30, 12, 'د.ع')")
            close()
        }

        // يتحقق Room هنا أن المخطط بعد الترحيل يطابق الكيانات تمامًا
        helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2).close()

        val db = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java, dbName)
            .addMigrations(*ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            runBlocking {
                val customers = dao.customers().first()
                assertEquals(listOf("أبو علي", "حسين"), customers.map { it.name })
                val c = customers.first { it.id == 1L }
                assertEquals(25000.0, c.openingDebt, 0.0)
                assertEquals("07701234567", c.phone)
                assertEquals(1700000000000, c.createdAt)
                assertNull(c.customPrice)
                assertNull(c.deletedAt)

                val sale = dao.sales().first().single()
                assertEquals(3, sale.qty)
                assertEquals(15000.0, sale.paid, 0.0)
                assertEquals(2, sale.emptyReturned)
                assertEquals("نصف", sale.note)

                assertEquals(5000.0, dao.payments().first().single().amount, 0.0)
                assertEquals(20, dao.refills().first().single().qty)
                assertEquals(70000.0, dao.factoryPayments().first().single().amount, 0.0)

                val st = dao.settings().first()!!
                assertEquals(10500.0, st.salePrice, 0.0)
                assertEquals(30, st.openingFull)
                assertEquals(12, st.openingEmpty)
                assertEquals(5, st.lowStockThreshold)
                assertEquals("", st.reminderTemplate)
            }
        } finally {
            db.close()
        }
    }
}
