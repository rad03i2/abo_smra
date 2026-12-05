package com.abosmra.app.domain

import com.abosmra.app.data.Customer
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.data.Factory
import com.abosmra.app.data.FactoryPayment
import com.abosmra.app.data.Refill
import com.abosmra.app.data.Sale
import com.abosmra.app.data.Settings
import com.abosmra.app.legacy.buildState as legacyBuildState
import com.abosmra.app.legacy.buildReport as legacyBuildReport
import com.abosmra.app.legacy.customerLedger as legacyCustomerLedger
import com.abosmra.app.legacy.factoryLedger as legacyFactoryLedger
import com.abosmra.app.legacy.dailyQty as legacyDailyQty
import com.abosmra.app.legacy.recentActivity as legacyRecentActivity
import com.abosmra.app.legacy.ReportRange as LegacyRange
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

/**
 * «العقد» الحسابي: نولّد مئات مجموعات البيانات العشوائية ونتأكد أن كل الأرقام
 * (الديون، المخزون، كشوف الحساب، التقارير) مطابقة تمامًا لمنطق النسخة 2.0.
 */
class ContractTest {

    private class Data(
        val customers: List<Customer>,
        val sales: List<Sale>,
        val payments: List<CustomerPayment>,
        val factories: List<Factory>,
        val refills: List<Refill>,
        val factoryPayments: List<FactoryPayment>,
        val settings: Settings,
    )

    private fun randomData(seed: Int): Data {
        val r = Random(seed)
        val now = System.currentTimeMillis()
        fun time() = now - r.nextLong(0, 90L * DAY_MS)
        fun price() = listOf(9000.0, 10000.0, 10500.0, 12000.0, 7500.5)[r.nextInt(5)]
        val areas = listOf("", "الحي العسكري", "القرية", "السوق", " السوق ")
        val customers = (1..r.nextInt(0, 12)).map { i ->
            Customer(
                id = i.toLong(), name = "زبون $i", area = areas[r.nextInt(areas.size)],
                openingDebt = if (r.nextInt(3) == 0) r.nextInt(0, 50).toDouble() * 1000 else 0.0,
                createdAt = time(),
            )
        }
        val ids = customers.map { it.id } + listOf(99L) // 99 = زبون محذوف
        val sales = (1..r.nextInt(0, 60)).map { i ->
            val qty = r.nextInt(1, 8)
            val unit = price()
            val total = qty * unit
            val paid = when (r.nextInt(4)) { 0 -> total; 1 -> 0.0; 2 -> (total / 2).toLong().toDouble(); else -> r.nextInt(0, total.toInt() + 1).toDouble() }
            Sale(i.toLong(), ids[r.nextInt(ids.size)], time(), qty, unit, paid, r.nextInt(0, qty + 2), "")
        }.sortedWith(compareByDescending<Sale> { it.date }.thenByDescending { it.id })
        val payments = (1..r.nextInt(0, 40)).map { i ->
            CustomerPayment(i.toLong(), ids[r.nextInt(ids.size)], time(), r.nextInt(1, 60).toDouble() * 1000)
        }.sortedWith(compareByDescending<CustomerPayment> { it.date }.thenByDescending { it.id })
        val factories = (1..r.nextInt(0, 4)).map { i ->
            Factory(id = i.toLong(), name = "معمل $i", openingDebt = r.nextInt(0, 3) * 50000.0, createdAt = time())
        }
        val fids = factories.map { it.id } + listOf(77L)
        val refills = (1..r.nextInt(0, 20)).map { i ->
            val qty = r.nextInt(1, 40)
            val unit = listOf(7000.0, 6500.0, 7250.0)[r.nextInt(3)]
            Refill(i.toLong(), fids[r.nextInt(fids.size)], time(), qty, unit, if (r.nextBoolean()) 0.0 else qty * unit, "")
        }.sortedWith(compareByDescending<Refill> { it.date }.thenByDescending { it.id })
        val fpays = (1..r.nextInt(0, 10)).map { i ->
            FactoryPayment(i.toLong(), fids[r.nextInt(fids.size)], time(), r.nextInt(1, 200).toDouble() * 1000)
        }.sortedWith(compareByDescending<FactoryPayment> { it.date }.thenByDescending { it.id })
        val settings = Settings(
            salePrice = price(), refillCost = 7000.0,
            openingFull = r.nextInt(0, 100), openingEmpty = r.nextInt(0, 100),
        )
        return Data(customers, sales, payments, factories, refills, fpays, settings)
    }

    @Test
    fun stateMatchesVersion2() {
        repeat(300) { seed ->
            val d = randomData(seed)
            val old = legacyBuildState(d.customers, d.sales, d.payments, d.factories, d.refills, d.factoryPayments, d.settings)
            val new = buildState(d.customers, d.sales, d.payments, d.factories, d.refills, d.factoryPayments, d.settings)
            val m = "seed=$seed"
            assertEquals(m, old.stockFull, new.stockFull)
            assertEquals(m, old.stockEmpty, new.stockEmpty)
            assertEquals(m, old.emptiesAtCustomers, new.emptiesAtCustomers)
            assertEquals(m, old.totalCustomerDebt, new.totalCustomerDebt, 0.0)
            assertEquals(m, old.totalFactoryDebt, new.totalFactoryDebt, 0.0)
            assertEquals(m, old.debtorsCount, new.debtorsCount)
            assertEquals(m, old.totalSalesRevenue, new.totalSalesRevenue, 0.0)
            assertEquals(m, old.areas, new.areas)
            old.customers.zip(new.customers).forEach { (o, n) ->
                assertEquals(m, o.customer.id, n.customer.id)
                assertEquals(m, o.debt, n.debt, 0.0)
                assertEquals(m, o.qtyBought, n.qtyBought)
                assertEquals(m, o.salesCount, n.salesCount)
                assertEquals(m, o.totalBought, n.totalBought, 0.0)
                assertEquals(m, o.totalPaid, n.totalPaid, 0.0)
                assertEquals(m, o.emptiesHeld, n.emptiesHeld)
                assertEquals(m, o.lastActivity, n.lastActivity)
            }
            old.factories.zip(new.factories).forEach { (o, n) ->
                assertEquals(m, o.debt, n.debt, 0.0)
                assertEquals(m, o.qtyRefilled, n.qtyRefilled)
                assertEquals(m, o.refillCount, n.refillCount)
                assertEquals(m, o.totalCost, n.totalCost, 0.0)
                assertEquals(m, o.totalPaid, n.totalPaid, 0.0)
                assertEquals(m, o.lastActivity, n.lastActivity)
            }
        }
    }

    @Test
    fun ledgersMatchVersion2() {
        repeat(200) { seed ->
            val d = randomData(seed)
            d.customers.forEach { c ->
                val s = d.sales.filter { it.customerId == c.id }
                val p = d.payments.filter { it.customerId == c.id }
                val old = legacyCustomerLedger(c, s, p, "د.ع")
                val new = customerLedger(c, s, p)
                assertEquals(old.size, new.size)
                old.zip(new).forEach { (o, n) ->
                    assertEquals(o.kind.name, n.kind.name)
                    assertEquals(o.refId, n.refId)
                    assertEquals(o.date, n.date)
                    assertEquals(o.delta, n.delta, 0.0)
                    assertEquals(o.balance, n.balance, 0.0)
                }
            }
            d.factories.forEach { f ->
                val r = d.refills.filter { it.factoryId == f.id }
                val p = d.factoryPayments.filter { it.factoryId == f.id }
                val old = legacyFactoryLedger(f, r, p, "د.ع")
                val new = factoryLedger(f, r, p)
                assertEquals(old.size, new.size)
                old.zip(new).forEach { (o, n) ->
                    assertEquals(o.kind.name, n.kind.name)
                    assertEquals(o.delta, n.delta, 0.0)
                    assertEquals(o.balance, n.balance, 0.0)
                }
            }
        }
    }

    @Test
    fun reportsMatchVersion2() {
        repeat(200) { seed ->
            val d = randomData(seed)
            val oldState = legacyBuildState(d.customers, d.sales, d.payments, d.factories, d.refills, d.factoryPayments, d.settings)
            val newState = buildState(d.customers, d.sales, d.payments, d.factories, d.refills, d.factoryPayments, d.settings)
            ReportRange.entries.forEach { range ->
                val o = legacyBuildReport(oldState, LegacyRange.valueOf(range.name))
                val n = buildReport(newState, range)
                val m = "seed=$seed range=$range"
                assertEquals(m, o.salesCount, n.salesCount)
                assertEquals(m, o.qtySold, n.qtySold)
                assertEquals(m, o.revenue, n.revenue, 0.0)
                assertEquals(m, o.paidAtSale, n.paidAtSale, 0.0)
                assertEquals(m, o.debtAdded, n.debtAdded, 0.0)
                assertEquals(m, o.paymentsIn, n.paymentsIn, 0.0)
                assertEquals(m, o.refillCount, n.refillCount)
                assertEquals(m, o.qtyRefilled, n.qtyRefilled)
                assertEquals(m, o.refillCost, n.refillCost, 0.0)
                assertEquals(m, o.paidToFactories, n.paidToFactories, 0.0)
                assertEquals(m, o.profit, n.profit, 1e-6)
                assertEquals(m, o.cashRatio, n.cashRatio, 0.0)
                assertEquals(m, o.debtRatio, n.debtRatio, 0.0)
                assertEquals(m, o.collectionRatio, n.collectionRatio, 0.0)
                assertEquals(m, o.byArea.size, n.byArea.size)
                o.byArea.zip(n.byArea).forEach { (a, b) ->
                    assertEquals(m, a.area, b.area.ifBlank { "بدون منطقة" })
                    assertEquals(m, a.qty, b.qty)
                    assertEquals(m, a.revenue, b.revenue, 0.0)
                    assertEquals(m, a.debt, b.debt, 0.0)
                }
                o.topCustomers.zip(n.topCustomers).forEach { (a, b) ->
                    assertEquals(m, a.name, b.name ?: "زبون محذوف")
                    assertEquals(m, a.qty, b.qty)
                    assertEquals(m, a.total, b.total, 0.0)
                }
            }
            val now = System.currentTimeMillis()
            assertEquals(legacyDailyQty(d.sales, 14, now), dailyQty(d.sales, 14, now))
            val oa = legacyRecentActivity(oldState, 8)
            val na = recentActivity(newState, 8)
            assertEquals(oa.map { it.kind.name to it.time }, na.map { it.kind.name to it.time })
            assertEquals(oa.map { it.amount }, na.map { it.amount })
        }
    }
}
