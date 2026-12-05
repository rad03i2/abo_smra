package com.abosmra.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class BackupTest {

    private val snap = Snapshot(
        customers = listOf(
            Customer(1, "أبو علي", "07701234567", "القرية", "بيت قرب الجامع", 25000.0, 1_700_000_000_000, customPrice = 9500.0),
            Customer(2, "حسين", createdAt = 1_700_000_100_000),
        ),
        factories = listOf(Factory(1, "معمل الرحمة", "0780", "", 150000.0, 1_700_000_000_000)),
        sales = listOf(Sale(5, 1, 1_700_100_000_000, 3, 10000.0, 15000.0, 2, "دفع نصف")),
        payments = listOf(CustomerPayment(7, 1, 1_700_200_000_000, 5000.0, "")),
        refills = listOf(Refill(3, 1, 1_700_050_000_000, 20, 7000.0, 0.0, "")),
        factoryPayments = listOf(FactoryPayment(4, 1, 1_700_060_000_000, 70000.0, "نقدًا")),
        settings = Settings(1, 10500.0, 7200.0, 30, 12, "د.ع", lowStockThreshold = 8, reminderTemplate = "مرحبا {الاسم}"),
    )

    @Test
    fun roundTripKeepsEverything() {
        val back = Backup.fromJson(Backup.toJson(snap))
        assertEquals(snap, back)
    }

    /** ملف بنفس صيغة النسخة 2.0 تمامًا (الإصدار 1) */
    @Test
    fun readsVersion1Files() {
        val v1 = """
            {"app":"abosmra","version":1,"exportedAt":1700300000000,
             "customers":[{"id":1,"name":"أبو علي","phone":"07701234567","area":"القرية","notes":"","openingDebt":25000,"createdAt":1700000000000}],
             "factories":[{"id":1,"name":"معمل الرحمة","phone":"","notes":"","openingDebt":0,"createdAt":1700000000000}],
             "sales":[{"id":5,"customerId":1,"date":1700100000000,"qty":3,"unitPrice":10000,"paid":15000,"emptyReturned":2,"note":""}],
             "payments":[{"id":7,"customerId":1,"date":1700200000000,"amount":5000,"note":""}],
             "refills":[{"id":3,"factoryId":1,"date":1700050000000,"qty":20,"unitCost":7000,"paid":0,"note":""}],
             "factoryPayments":[],
             "settings":{"salePrice":10000,"refillCost":7000,"openingFull":30,"openingEmpty":12,"currency":"د.ع"}}
        """.trimIndent()
        val s = Backup.fromJson(v1)
        assertEquals(1, s.customers.size)
        assertEquals(25000.0, s.customers[0].openingDebt, 0.0)
        assertNull(s.customers[0].customPrice)
        assertEquals(3, s.sales[0].qty)
        assertEquals(15000.0, s.sales[0].paid, 0.0)
        assertEquals(5, s.settings.lowStockThreshold)
        assertEquals("", s.settings.reminderTemplate)
        assertEquals(30, s.settings.openingFull)
    }

    @Test
    fun rejectsOtherFiles() {
        expect(BackupException.Reason.NOT_ABOSMRA) { Backup.fromJson("""{"app":"other","version":1}""") }
        expect(BackupException.Reason.NEWER_VERSION) { Backup.fromJson("""{"app":"abosmra","version":99}""") }
        expect(BackupException.Reason.CORRUPT) { Backup.fromJson("not json") }
        expect(BackupException.Reason.CORRUPT) {
            Backup.fromJson("""{"app":"abosmra","version":1,"customers":[{"id":1}]}""")
        }
    }

    private fun expect(reason: BackupException.Reason, block: () -> Unit) {
        try {
            block()
            fail("expected $reason")
        } catch (e: BackupException) {
            assertEquals(reason, e.reason)
        }
    }
}
