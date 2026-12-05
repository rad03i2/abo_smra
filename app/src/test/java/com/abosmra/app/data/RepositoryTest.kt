package com.abosmra.app.data

import com.abosmra.app.ROBOLECTRIC_SDK
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [ROBOLECTRIC_SDK])
class RepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: Repository
    private val day = Repository.DAY_MS

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = Repository(db)
    }

    @After
    fun tearDown() = db.close()

    private fun seed() = runBlocking {
        repo.saveCustomer(Customer(1, "أ"))
        repo.saveCustomer(Customer(2, "ب"))
        repo.saveSale(Sale(1, 1, 1000, 2, 10000.0, 0.0, 2))
        repo.saveSale(Sale(2, 1, 2000, 1, 10000.0, 0.0, 1))
        repo.savePayment(CustomerPayment(1, 1, 3000, 5000.0))
        repo.saveSale(Sale(3, 2, 2500, 1, 10000.0, 10000.0, 1))
    }

    @Test
    fun deletingCustomerHidesItsOperationsAndUndoRestoresThem() = runBlocking {
        seed()
        val token = repo.deleteCustomer(1, now = 50_000)
        val d = repo.data.first()
        assertEquals(listOf(2L), d.customers.map { it.id })
        assertEquals(listOf(3L), d.sales.map { it.id })
        assertTrue(d.payments.isEmpty())
        assertEquals(1, repo.trash.first().customers.size)

        repo.restore(token)
        val r = repo.data.first()
        assertEquals(2, r.customers.size)
        assertEquals(3, r.sales.size)
        assertEquals(1, r.payments.size)
        assertTrue(repo.trash.first().isEmpty)
    }

    @Test
    fun restoringCustomerDoesNotBringBackOperationsDeletedEarlier() = runBlocking {
        seed()
        repo.deleteSale(2, now = 10_000)
        val token = repo.deleteCustomer(1, now = 20_000)
        repo.restore(token)
        assertEquals(listOf(3L, 1L), repo.data.first().sales.map { it.id }.sortedDescending())
        assertEquals(1, repo.trash.first().sales.size)
    }

    @Test
    fun trashIsEmptiedAfter30Days() = runBlocking {
        seed()
        repo.deleteSale(3, now = 0)
        repo.deleteCustomer(1, now = 25 * day)
        repo.purgeTrash(now = 40 * day)
        val t = repo.trash.first()
        assertTrue(t.sales.none { it.id == 3L })
        assertEquals(1, t.customers.size) // حُذف قبل 15 يومًا فقط
        repo.purgeTrash(now = 60 * day)
        assertTrue(repo.trash.first().isEmpty)
        assertEquals(listOf(2L), repo.data.first().customers.map { it.id })
    }

    @Test
    fun editingKeepsId() = runBlocking {
        seed()
        repo.saveSale(Sale(1, 1, 1000, 4, 10000.0, 40000.0, 4))
        val s = repo.data.first().sales.first { it.id == 1L }
        assertEquals(4, s.qty)
        assertEquals(3, repo.data.first().sales.size)
    }

    @Test
    fun replaceAllSwapsEverything() = runBlocking {
        seed()
        repo.deleteSale(1)
        val snap = Snapshot(
            listOf(Customer(9, "ج")), emptyList(), listOf(Sale(9, 9, 1, 1, 1.0, 1.0, 1)),
            emptyList(), emptyList(), emptyList(), Settings(salePrice = 1.0),
        )
        repo.replaceAll(snap)
        val d = repo.data.first()
        assertEquals(listOf(9L), d.customers.map { it.id })
        assertEquals(listOf(9L), d.sales.map { it.id })
        assertEquals(1.0, d.settings.salePrice, 0.0)
        assertTrue(repo.trash.first().isEmpty)
    }
}
