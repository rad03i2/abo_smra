package com.abosmra.app.ui

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.abosmra.app.R
import com.abosmra.app.domain.Activity
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.EntryKind
import com.abosmra.app.domain.LedgerEntry
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.money

/**
 * نصوص تُبنى من الموارد (وليس من الكود): صيغ الجمع العربية، وعناوين العمليات.
 * تعمل مع [Resources] حتى تُستعمل في الواجهة وفي مشاركة كشف الحساب معًا.
 */

@Composable
@ReadOnlyComposable
fun res(): Resources = LocalContext.current.resources

fun Resources.cylinders(n: Int): String = getQuantityString(R.plurals.cylinders, n, n.fmt())
fun Resources.customers(n: Int): String = getQuantityString(R.plurals.customers_count, n, n.fmt())
fun Resources.factories(n: Int): String = getQuantityString(R.plurals.factories_count, n, n.fmt())
fun Resources.refills(n: Int): String = getQuantityString(R.plurals.refills_count, n, n.fmt())
fun Resources.items(n: Int): String = getQuantityString(R.plurals.items_count, n, n.fmt())
fun Resources.operations(n: Int): String = getQuantityString(R.plurals.operations_count, n, n.fmt())
fun Resources.daysAgo(n: Int): String = getQuantityString(R.plurals.days_ago, n, n.fmt())
fun Resources.days(n: Int): String = getQuantityString(R.plurals.days_count, n, n.fmt())

object LedgerText {

    fun title(r: Resources, e: LedgerEntry, cur: String): String = when (e.kind) {
        EntryKind.OPENING -> r.getString(R.string.entry_opening_title)
        EntryKind.SALE -> r.getString(R.string.entry_sale_title, r.cylinders(e.qty))
        EntryKind.PAYMENT -> r.getString(R.string.entry_payment_title, money(e.total, cur))
        EntryKind.REFILL -> r.getString(R.string.entry_refill_title, r.cylinders(e.qty))
        EntryKind.FACTORY_PAYMENT -> r.getString(R.string.entry_fpay_title, money(e.total, cur))
    }

    fun detail(r: Resources, e: LedgerEntry, isFactory: Boolean): String {
        val join = { a: String, b: String -> r.getString(R.string.entry_join, a, b) }
        // مسافة غير قابلة للكسر داخل كل جزء: يلتفّ السطر عند الفواصل فقط ولا يُقطَّع «فارغ مستلم 6»
        val nb = { t: String -> t.replace(' ', '\u00A0') }
        return when (e.kind) {
            EntryKind.OPENING -> r.getString(
                if (isFactory) R.string.entry_opening_factory_detail else R.string.entry_opening_customer_detail
            )
            EntryKind.SALE -> {
                val parts = mutableListOf(
                    nb(r.getString(R.string.entry_price, e.unitPrice.fmt())),
                    nb(r.getString(R.string.entry_total, e.total.fmt())),
                    nb(if (e.total - e.paid > 0.5) r.getString(R.string.entry_paid, e.paid.fmt()) else r.getString(R.string.entry_paid_full)),
                )
                if (e.emptyReturned > 0) parts += nb(r.getString(R.string.entry_empty_received, e.emptyReturned.fmt()))
                if (e.note.isNotBlank()) parts += e.note
                parts.reduce(join)
            }
            EntryKind.REFILL -> {
                val parts = mutableListOf(
                    nb(r.getString(R.string.entry_price, e.unitPrice.fmt())),
                    nb(r.getString(R.string.entry_cost, e.total.fmt())),
                    nb(if (e.total - e.paid > 0.5) r.getString(R.string.entry_paid, e.paid.fmt()) else r.getString(R.string.entry_paid_full)),
                )
                if (e.note.isNotBlank()) parts += e.note
                parts.reduce(join)
            }
            EntryKind.PAYMENT -> e.note.ifBlank { r.getString(R.string.entry_payment_default) }
            EntryKind.FACTORY_PAYMENT -> e.note.ifBlank { r.getString(R.string.entry_fpay_default) }
        }
    }
}

object ActivityText {

    private fun customerName(r: Resources, s: AppState, id: Long) =
        s.customer(id)?.customer?.name ?: r.getString(R.string.deleted_customer)

    private fun factoryName(r: Resources, s: AppState, id: Long) =
        s.factory(id)?.factory?.name ?: r.getString(R.string.deleted_factory)

    fun title(r: Resources, a: Activity, s: AppState): String = when (a.kind) {
        EntryKind.SALE -> r.getString(R.string.entry_sale_title, r.cylinders(a.qty))
        EntryKind.PAYMENT -> r.getString(R.string.activity_payment_from, customerName(r, s, a.partyId))
        EntryKind.REFILL -> r.getString(R.string.entry_refill_title, r.cylinders(a.qty))
        EntryKind.FACTORY_PAYMENT -> r.getString(R.string.activity_fpay_to, factoryName(r, s, a.partyId))
        EntryKind.OPENING -> r.getString(R.string.entry_opening_title)
    }

    fun subtitle(r: Resources, a: Activity, s: AppState): String = when (a.kind) {
        EntryKind.SALE -> customerName(r, s, a.partyId)
        EntryKind.PAYMENT -> r.getString(R.string.activity_received, money(a.amount, s.settings.currency))
        EntryKind.REFILL -> factoryName(r, s, a.partyId)
        EntryKind.FACTORY_PAYMENT -> money(a.amount, s.settings.currency)
        EntryKind.OPENING -> ""
    }
}
