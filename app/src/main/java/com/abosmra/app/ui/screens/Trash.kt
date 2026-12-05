package com.abosmra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.data.Deleted
import com.abosmra.app.data.Trash
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.EntryKind
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.domain.money
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.ConfirmDialog
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.HeroAction
import com.abosmra.app.ui.components.IconBadge
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.cylinders
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.operations
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo

/** سطر في السلة (زبون أو معمل أو عملية منفردة) */
private class TrashRow(
    val key: String,
    val icon: AboIcon,
    val tone: Tone,
    val kind: Int,
    val title: String,
    val subtitle: String,
    val at: Long,
    val item: Deleted,
)

/** كم عنصرًا ظاهرًا في السلة (العمليات التابعة لزبون/معمل محذوف لا تُعدّ منفصلة) */
fun trashTopCount(t: Trash): Int {
    val delC = t.customers.map { it.id }.toSet()
    val delF = t.factories.map { it.id }.toSet()
    return t.customers.size + t.factories.size +
        t.sales.count { it.customerId !in delC } + t.payments.count { it.customerId !in delC } +
        t.refills.count { it.factoryId !in delF } + t.factoryPayments.count { it.factoryId !in delF }
}

@Composable
fun TrashScreen(state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val c = Abo.colors
    val r = res()
    val fb = LocalFeedback.current
    val cur = state.settings.currency
    val trash by vm.trash.collectAsStateWithLifecycle()
    var purge by remember { mutableStateOf<Deleted?>(null) }
    var confirmEmpty by remember { mutableStateOf(false) }
    val restoredMsg = stringResource(R.string.trash_restored)

    val rows = remember(trash, state) {
        val delC = trash.customers.associateBy { it.id }
        val delF = trash.factories.associateBy { it.id }
        fun customerName(id: Long) = state.customer(id)?.customer?.name ?: delC[id]?.name ?: r.getString(R.string.deleted_customer)
        fun factoryName(id: Long) = state.factory(id)?.factory?.name ?: delF[id]?.name ?: r.getString(R.string.deleted_factory)
        buildList {
            trash.customers.forEach { cu ->
                val at = cu.deletedAt ?: 0L
                val ops = trash.sales.count { it.customerId == cu.id && it.deletedAt == at } +
                    trash.payments.count { it.customerId == cu.id && it.deletedAt == at }
                add(
                    TrashRow(
                        "c${cu.id}", AboIcons.Customer, Tone.Primary, R.string.trash_kind_customer, cu.name,
                        if (ops > 0) r.getString(R.string.trash_children, r.operations(ops)) else "",
                        at, Deleted.CustomerItem(cu.id, at),
                    )
                )
            }
            trash.factories.forEach { f ->
                val at = f.deletedAt ?: 0L
                val ops = trash.refills.count { it.factoryId == f.id && it.deletedAt == at } +
                    trash.factoryPayments.count { it.factoryId == f.id && it.deletedAt == at }
                add(
                    TrashRow(
                        "f${f.id}", AboIcons.Factory, Tone.Info, R.string.trash_kind_factory, f.name,
                        if (ops > 0) r.getString(R.string.trash_children, r.operations(ops)) else "",
                        at, Deleted.FactoryItem(f.id, at),
                    )
                )
            }
            trash.sales.filter { it.customerId !in delC }.forEach {
                add(
                    TrashRow(
                        "s${it.id}", EntryKind.SALE.icon(), EntryKind.SALE.tone(), R.string.trash_kind_sale,
                        r.getString(R.string.entry_sale_title, r.cylinders(it.qty)), customerName(it.customerId),
                        it.deletedAt ?: 0L, Deleted.SaleItem(it.id),
                    )
                )
            }
            trash.payments.filter { it.customerId !in delC }.forEach {
                add(
                    TrashRow(
                        "p${it.id}", EntryKind.PAYMENT.icon(), EntryKind.PAYMENT.tone(), R.string.trash_kind_payment,
                        r.getString(R.string.entry_payment_title, money(it.amount, cur)), customerName(it.customerId),
                        it.deletedAt ?: 0L, Deleted.PaymentItem(it.id),
                    )
                )
            }
            trash.refills.filter { it.factoryId !in delF }.forEach {
                add(
                    TrashRow(
                        "r${it.id}", EntryKind.REFILL.icon(), EntryKind.REFILL.tone(), R.string.trash_kind_refill,
                        r.getString(R.string.entry_refill_title, r.cylinders(it.qty)), factoryName(it.factoryId),
                        it.deletedAt ?: 0L, Deleted.RefillItem(it.id),
                    )
                )
            }
            trash.factoryPayments.filter { it.factoryId !in delF }.forEach {
                add(
                    TrashRow(
                        "x${it.id}", EntryKind.FACTORY_PAYMENT.icon(), EntryKind.FACTORY_PAYMENT.tone(), R.string.trash_kind_fpay,
                        r.getString(R.string.entry_fpay_title, money(it.amount, cur)), factoryName(it.factoryId),
                        it.deletedAt ?: 0L, Deleted.FactoryPaymentItem(it.id),
                    )
                )
            }
        }.sortedByDescending { it.at }
    }

    purge?.let { item ->
        ConfirmDialog(
            title = stringResource(R.string.trash_purge_title),
            text = stringResource(R.string.trash_purge_text),
            confirmText = stringResource(R.string.trash_purge),
            destructive = true,
            onConfirm = { vm.purge(item); purge = null },
            onDismiss = { purge = null },
        )
    }
    if (confirmEmpty) {
        ConfirmDialog(
            title = stringResource(R.string.trash_empty_confirm_title),
            text = stringResource(R.string.trash_empty_confirm_text),
            confirmText = stringResource(R.string.trash_empty_action),
            destructive = true,
            onConfirm = { vm.emptyTrash(); confirmEmpty = false },
            onDismiss = { confirmEmpty = false },
        )
    }

    Column(Modifier.fillMaxSize().background(c.page)) {
        ScreenHeader(
            title = stringResource(R.string.trash_title),
            subtitle = stringResource(R.string.trash_subtitle),
            leading = { HeroAction(AboIcons.ArrowBack, stringResource(R.string.action_back), onBack) },
            actions = {
                if (rows.isNotEmpty()) HeroAction(AboIcons.Delete, stringResource(R.string.trash_empty_action)) { confirmEmpty = true }
            },
        )
        if (rows.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                EmptyState(
                    AboIllustrations.EmptyOperations,
                    stringResource(R.string.trash_empty_title),
                    stringResource(R.string.trash_empty_body),
                    modifier = Modifier.padding(top = 32.dp),
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(rows, key = { it.key }) { row ->
                    AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconBadge(row.icon, row.tone, size = 44.dp, iconSize = 24.dp)
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(row.kind), style = Abo.type.caption, color = c.inkSoft)
                                Text(row.title, style = Abo.type.titleSmall, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (row.subtitle.isNotBlank()) {
                                    Text(row.subtitle, style = Abo.type.bodySmall, color = c.inkMid, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(stringResource(R.string.trash_deleted_at, fmtDate(row.at)), style = Abo.type.caption, color = c.inkSoft)
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AboButton(
                                stringResource(R.string.action_restore),
                                { vm.restore(row.item); fb.message(restoredMsg) },
                                Modifier.weight(1f), kind = ButtonKind.Tonal, size = ButtonSize.Small, icon = AboIcons.RestoreTrash,
                            )
                            AboButton(
                                stringResource(R.string.trash_purge),
                                { purge = row.item },
                                Modifier.weight(1f), kind = ButtonKind.Danger, size = ButtonSize.Small, icon = AboIcons.Delete,
                            )
                        }
                    }
                }
            }
        }
    }
}
