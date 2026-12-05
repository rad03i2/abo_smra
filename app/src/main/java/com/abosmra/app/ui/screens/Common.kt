package com.abosmra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.domain.Activity
import com.abosmra.app.domain.AgingBuckets
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.DebtAge
import com.abosmra.app.domain.EntryKind
import com.abosmra.app.domain.LedgerEntry
import com.abosmra.app.domain.debtAge
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.domain.fmtDayMonth
import com.abosmra.app.domain.isSettled
import com.abosmra.app.domain.money
import com.abosmra.app.domain.signed
import com.abosmra.app.ui.ActivityText
import com.abosmra.app.ui.LedgerText
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.Amount
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.FitText
import com.abosmra.app.ui.components.IconBadge
import com.abosmra.app.ui.components.InfoSheet
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.StatusPill
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.components.colors
import com.abosmra.app.ui.customers
import com.abosmra.app.ui.daysAgo
import com.abosmra.app.ui.forms.Form
import com.abosmra.app.ui.forms.LocalForms
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.Space
import kotlin.math.abs

// ---------------------------------------------------------------- فلاتر الزبائن

enum class CustomerFilter { ALL, DEBTORS, SETTLED, OVERDUE }
enum class CustomerSort { DEBT, NAME, RECENT, OLDEST }

// ---------------------------------------------------------------- أيقونة ولون لكل نوع عملية

fun EntryKind.icon(): AboIcon = when (this) {
    EntryKind.OPENING -> AboIcons.Ledger
    EntryKind.SALE -> AboIcons.Sale
    EntryKind.PAYMENT -> AboIcons.Payment
    EntryKind.REFILL -> AboIcons.Refill
    EntryKind.FACTORY_PAYMENT -> AboIcons.FactoryPayment
}

fun EntryKind.tone(): Tone = when (this) {
    EntryKind.OPENING -> Tone.Neutral
    EntryKind.SALE -> Tone.Flame
    EntryKind.PAYMENT -> Tone.Success
    EntryKind.REFILL -> Tone.Primary
    EntryKind.FACTORY_PAYMENT -> Tone.Info
}

fun DebtAge.tone(): Tone = when (this) {
    DebtAge.FRESH -> Tone.Success
    DebtAge.AGING -> Tone.Warning
    DebtAge.OVERDUE -> Tone.Danger
}

// ---------------------------------------------------------------- عناصر صغيرة مشتركة

/** بطاقة رقم: أيقونة ملوّنة + قيمة كبيرة + وصف */
@Composable
fun StatTile(
    label: String,
    value: String,
    icon: AboIcon,
    tone: Tone,
    modifier: Modifier = Modifier,
    sub: String? = null,
) {
    val c = Abo.colors
    AboCard(modifier, padding = PaddingValues(14.dp)) {
        IconBadge(icon, tone, size = 36.dp, iconSize = 20.dp)
        VSpace(10.dp)
        FitText("\u2066$value\u2069", Abo.type.amountLarge, color = c.ink)
        Text(label, style = Abo.type.bodySmall, color = c.inkMid, maxLines = 2)
        if (sub != null) Text(sub, style = Abo.type.caption, color = c.inkSoft, maxLines = 1)
    }
}

/** حالة الحساب في صف قائمة: مسدّد / دين بالأحمر / رصيد للزبون بالأخضر */
@Composable
fun DebtLabel(
    debt: Double,
    cur: String,
    modifier: Modifier = Modifier,
    ageDays: Int? = null,
    creditLabel: Int = R.string.balance_credit,
) {
    val c = Abo.colors
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        when {
            isSettled(debt) -> StatusPill(stringResource(R.string.balance_settled), Tone.Success, icon = AboIcons.Check)
            debt > 0 -> {
                Amount(debt, cur, style = Abo.type.amount, color = c.danger, animate = false)
                if (ageDays != null) AgePill(ageDays)
            }
            else -> {
                Amount(abs(debt), cur, style = Abo.type.amount, color = c.success, animate = false)
                Text(stringResource(creditLabel), style = Abo.type.caption, color = c.inkSoft)
            }
        }
    }
}

/** عمر الدين: أخضر أقل من 15 يومًا، أصفر 15–30، أحمر أكثر من 30 */
@Composable
fun AgePill(days: Int, modifier: Modifier = Modifier) {
    StatusPill(res().daysAgo(days), debtAge(days).tone(), modifier, icon = AboIcons.Clock)
}

/** سطر في «آخر العمليات» */
@Composable
fun ActivityRow(a: Activity, state: AppState, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val c = Abo.colors
    val r = res()
    val cur = state.settings.currency
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.bounceClick(scaleDown = 0.99f, onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(a.kind.icon(), a.kind.tone(), size = 40.dp, iconSize = 22.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(ActivityText.title(r, a, state), style = Abo.type.titleSmall, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(ActivityText.subtitle(r, a, state), style = Abo.type.bodySmall, color = c.inkMid, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(money(a.amount, cur), style = Abo.type.amountSmall, color = a.kind.tone().colors().fg, maxLines = 1)
            Text(fmtDayMonth(a.time), style = Abo.type.caption, color = c.inkSoft)
        }
    }
}

// ---------------------------------------------------------------- كشف الحساب

/** قائمة كشف الحساب (للزبون أو للمعمل). الضغط على سطر يفتح تفاصيله للتعديل أو الحذف */
@Composable
fun LedgerCard(
    entries: List<LedgerEntry>,
    cur: String,
    isFactory: Boolean,
    onEntry: (LedgerEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Abo.colors
    val r = res()
    var showAll by remember { mutableStateOf(false) }
    val shown = if (showAll) entries else entries.take(30)
    AboCard(modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
        if (entries.isEmpty()) {
            EmptyState(
                AboIllustrations.EmptyOperations,
                stringResource(R.string.ledger_empty_title),
                stringResource(R.string.ledger_empty_body),
                illustrationSize = 120.dp,
            )
        } else {
            shown.forEachIndexed { i, e ->
                val clickable = e.kind != EntryKind.OPENING
                Row(
                    Modifier
                        .fillMaxWidth()
                        .then(if (clickable) Modifier.bounceClick(scaleDown = 0.99f, label = LedgerText.title(r, e, cur)) { onEntry(e) } else Modifier)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(e.kind.icon(), e.kind.tone(), size = 40.dp, iconSize = 22.dp)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(LedgerText.title(r, e, cur), style = Abo.type.titleSmall, color = c.ink)
                        Text(LedgerText.detail(r, e, isFactory), style = Abo.type.bodySmall, color = c.inkMid, maxLines = 3)
                        Text(fmtDate(e.date), style = Abo.type.caption, color = c.inkSoft)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val up = e.delta > 0.5
                        Text(
                            if (abs(e.delta) <= 0.5) "0" else signed(e.delta),
                            style = Abo.type.amount,
                            color = if (up) c.danger else c.success,
                            maxLines = 1,
                        )
                        Text(
                            stringResource(R.string.ledger_balance, "\u2066${e.balance.fmt()}\u2069"),
                            style = Abo.type.caption, color = c.inkSoft, maxLines = 1,
                        )
                    }
                }
                if (i < shown.lastIndex) AboDivider(inset = 14.dp)
            }
            if (!showAll && entries.size > 30) {
                AboDivider()
                Text(
                    stringResource(R.string.ledger_show_all, entries.size.fmt()),
                    Modifier
                        .fillMaxWidth()
                        .bounceClick(scaleDown = 0.99f) { showAll = true }
                        .padding(14.dp),
                    style = Abo.type.label,
                    color = c.primary,
                )
            }
        }
    }
}

/** تفاصيل عملية من الكشف: تعديل أو حذف (مع «تراجع») */
@Composable
fun EntryActionsSheet(entry: LedgerEntry, state: AppState, vm: AppViewModel, isFactory: Boolean, onClose: () -> Unit) {
    val c = Abo.colors
    val r = res()
    val forms = LocalForms.current
    val fb = LocalFeedback.current
    val cur = state.settings.currency
    val deletedMsg = stringResource(R.string.entry_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    InfoSheet(title = stringResource(R.string.entry_actions_title), onDismiss = onClose) { ctl ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(entry.kind.icon(), entry.kind.tone(), size = 48.dp, iconSize = 26.dp)
            Column(Modifier.weight(1f)) {
                Text(LedgerText.title(r, entry, cur), style = Abo.type.title, color = c.ink)
                Text(fmtDate(entry.date), style = Abo.type.bodySmall, color = c.inkSoft)
            }
        }
        Text(LedgerText.detail(r, entry, isFactory), style = Abo.type.body, color = c.inkMid)
        Row(Modifier.fillMaxWidth().padding(top = Space.sm), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AboButton(
                stringResource(R.string.action_edit),
                {
                    ctl.close()
                    when (entry.kind) {
                        EntryKind.SALE -> state.sales.firstOrNull { it.id == entry.refId }?.let { forms.open(Form.Sale(edit = it)) }
                        EntryKind.PAYMENT -> state.payments.firstOrNull { it.id == entry.refId }?.let { forms.open(Form.Payment(edit = it)) }
                        EntryKind.REFILL -> state.refills.firstOrNull { it.id == entry.refId }?.let { forms.open(Form.Refill(edit = it)) }
                        EntryKind.FACTORY_PAYMENT -> state.factoryPayments.firstOrNull { it.id == entry.refId }?.let { forms.open(Form.FactoryPayment(edit = it)) }
                        EntryKind.OPENING -> Unit
                    }
                },
                Modifier.weight(1f), kind = ButtonKind.Tonal, icon = AboIcons.Edit, size = ButtonSize.Medium,
            )
            AboButton(
                stringResource(R.string.action_delete),
                {
                    ctl.close()
                    val done = { d: com.abosmra.app.data.Deleted -> fb.undo(deletedMsg, undoLabel) { vm.restore(d) } }
                    when (entry.kind) {
                        EntryKind.SALE -> vm.deleteSale(entry.refId, done)
                        EntryKind.PAYMENT -> vm.deletePayment(entry.refId, done)
                        EntryKind.REFILL -> vm.deleteRefill(entry.refId, done)
                        EntryKind.FACTORY_PAYMENT -> vm.deleteFactoryPayment(entry.refId, done)
                        EntryKind.OPENING -> Unit
                    }
                },
                Modifier.weight(1f), kind = ButtonKind.Danger, icon = AboIcons.Delete, size = ButtonSize.Medium,
            )
        }
    }
}

// ---------------------------------------------------------------- أعمار الديون

/** شريط ملوّن بنسب الديون (حديثة / متوسطة / متأخرة) مع عدد الزبائن والمبلغ لكل فئة */
@Composable
fun AgingCard(b: AgingBuckets, cur: String, onOverdue: (() -> Unit)?, modifier: Modifier = Modifier) {
    val c = Abo.colors
    val r = res()
    val rows = listOf(
        Triple(b.fresh, Tone.Success, R.string.aging_fresh),
        Triple(b.aging, Tone.Warning, R.string.aging_mid),
        Triple(b.overdue, Tone.Danger, R.string.aging_over),
    )
    val total = rows.sumOf { it.first.second }.coerceAtLeast(1.0).toFloat()
    AboCard(modifier.fillMaxWidth(), onClick = onOverdue) {
        Row(
            Modifier.fillMaxWidth().height(12.dp).clip(AboShapes.pill),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            rows.forEach { (bucket, tone, _) ->
                if (bucket.first > 0) {
                    Box(
                        Modifier
                            .weight(bucket.second.toFloat().coerceAtLeast(total * 0.04f))
                            .fillMaxHeight()
                            .background(tone.colors().fg)
                    )
                }
            }
        }
        VSpace(12.dp)
        rows.forEach { (bucket, tone, label) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(tone.colors().fg))
                Text(stringResource(label), Modifier.weight(1f).padding(start = 8.dp), style = Abo.type.bodySmall, color = c.inkMid)
                Text(r.customers(bucket.first), style = Abo.type.caption, color = c.inkSoft)
                Text(money(bucket.second, cur), Modifier.padding(start = 10.dp), style = Abo.type.amountSmall, color = tone.colors().fg, maxLines = 1)
            }
        }
    }
}
