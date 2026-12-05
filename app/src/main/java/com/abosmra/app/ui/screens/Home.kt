package com.abosmra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.data.UiPrefs
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.EntryKind
import com.abosmra.app.domain.agingBuckets
import com.abosmra.app.domain.dailyQty
import com.abosmra.app.domain.daySummary
import com.abosmra.app.domain.debtDays
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDay
import com.abosmra.app.domain.money
import com.abosmra.app.domain.recentActivity
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.Amount
import com.abosmra.app.ui.components.Avatar
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.CylinderGauge
import com.abosmra.app.ui.components.DailyBars
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.FitText
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.QuickAction
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.SkeletonBlock
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VDivider
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.components.enterStagger
import com.abosmra.app.ui.forms.Form
import com.abosmra.app.ui.forms.LocalForms
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(
    state: AppState,
    vm: AppViewModel,
    ui: UiPrefs,
    onOpenCustomer: (Long) -> Unit,
    onOpenFactory: (Long) -> Unit,
    goCustomers: () -> Unit,
    goOverdue: () -> Unit,
    goReports: () -> Unit,
    goSettings: () -> Unit,
) {
    val c = Abo.colors
    val forms = LocalForms.current
    val cur = state.settings.currency
    val now = remember { System.currentTimeMillis() }
    val r = res()

    Column(Modifier.fillMaxSize().background(c.page).verticalScroll(rememberScrollState())) {
        ScreenHeader(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.home_subtitle, fmtDay(now)),
            actions = {
                Box(
                    Modifier.size(48.dp).clip(AboShapes.md).background(c.onHero.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Glyph(AboIcons.Logo, null, size = 32.dp, tint = c.onHero, accent = c.flame, softAlpha = 0.18f)
                }
            },
        ) {
            VSpace(14.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(AboShapes.lg)
                    .background(c.onHero.copy(alpha = 0.12f))
                    .padding(16.dp)
            ) {
                Text(stringResource(R.string.home_total_debt), style = Abo.type.body, color = c.onHeroMid)
                Amount(
                    state.totalCustomerDebt, cur,
                    style = Abo.type.amountHero.copy(fontSize = Abo.type.amountHero.fontSize * 1.1f),
                    color = c.onHero, currencyColor = c.onHeroMid, countUp = true,
                )
                VSpace(12.dp)
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    MiniStat(stringResource(R.string.home_debtors), state.debtorsCount.fmt(), Modifier.weight(1f))
                    VDivider(Modifier.padding(vertical = 2.dp))
                    MiniStat(stringResource(R.string.home_factory_debts), money(state.totalFactoryDebt, cur), Modifier.weight(1.5f))
                    VDivider(Modifier.padding(vertical = 2.dp))
                    MiniStat(stringResource(R.string.home_debt_ratio), "\u2066${(state.debtRatio * 100).toInt()}%\u2069", Modifier.weight(0.9f))
                }
            }
        }

        if (!state.loaded) {
            HomeSkeleton()
            return@Column
        }

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VSpace(4.dp)

            // تنبيهات
            if (state.lowStock) {
                InlineBanner(
                    text = stringResource(R.string.low_stock_title) + "\n" + if (state.stockFull > 0)
                        stringResource(R.string.low_stock_body, r.getQuantityString(R.plurals.cylinders, state.stockFull, state.stockFull.fmt()))
                    else stringResource(R.string.low_stock_none),
                    tone = if (state.stockFull > 0) Tone.Warning else Tone.Danger,
                    icon = AboIcons.CylinderWarning,
                    actionText = stringResource(R.string.qa_refill),
                    onAction = { forms.open(Form.Refill()) },
                    modifier = Modifier.enterStagger(0),
                )
            }
            val needsBackup = !state.isEmpty && (ui.lastBackupAt == 0L || now - ui.lastBackupAt > TimeUnit.DAYS.toMillis(14))
            if (needsBackup) {
                val days = if (ui.lastBackupAt == 0L) 0 else ((now - ui.lastBackupAt) / TimeUnit.DAYS.toMillis(1)).toInt()
                InlineBanner(
                    text = if (ui.lastBackupAt == 0L) stringResource(R.string.backup_reminder_never)
                    else stringResource(R.string.backup_reminder_old, r.getQuantityString(R.plurals.days_ago, days, days.fmt())),
                    tone = Tone.Info,
                    icon = AboIcons.Backup,
                    actionText = stringResource(R.string.backup_reminder_action),
                    onAction = goSettings,
                    modifier = Modifier.enterStagger(1),
                )
            }

            // إجراءات سريعة
            AboCard(Modifier.enterStagger(1), padding = PaddingValues(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickAction(AboIcons.Sale, stringResource(R.string.qa_sale), Tone.Flame, { forms.open(Form.Sale()) }, Modifier.weight(1f))
                    QuickAction(AboIcons.Payment, stringResource(R.string.qa_payment), Tone.Success, { forms.open(Form.Payment()) }, Modifier.weight(1f))
                    QuickAction(AboIcons.Refill, stringResource(R.string.qa_refill), Tone.Primary, { forms.open(Form.Refill()) }, Modifier.weight(1f))
                    QuickAction(AboIcons.CustomerAdd, stringResource(R.string.qa_new_customer), Tone.Info, { forms.open(Form.Customer()) }, Modifier.weight(1f))
                }
                VSpace(10.dp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AboButton(
                        stringResource(R.string.qa_factory_payment), { forms.open(Form.FactoryPayment()) },
                        Modifier.weight(1f), kind = ButtonKind.Tonal, size = ButtonSize.Small, icon = AboIcons.FactoryPayment,
                    )
                    AboButton(
                        stringResource(R.string.home_day_close), { forms.open(Form.DayClose) },
                        Modifier.weight(1f), kind = ButtonKind.Tonal, size = ButtonSize.Small, icon = AboIcons.DayClose,
                    )
                }
            }

            // المخزون
            SectionHeader(stringResource(R.string.home_stock_title))
            AboCard(Modifier.enterStagger(2), padding = PaddingValues(vertical = 16.dp, horizontal = 8.dp)) {
                val total = (state.stockFull.coerceAtLeast(0) + state.stockEmpty.coerceAtLeast(0) + state.emptiesAtCustomers.coerceAtLeast(0)).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CylinderGauge(state.stockFull, total, stringResource(R.string.stock_full), Tone.Primary, Modifier.weight(1f))
                    CylinderGauge(state.stockEmpty, total, stringResource(R.string.stock_empty), Tone.Flame, Modifier.weight(1f))
                    CylinderGauge(state.emptiesAtCustomers, total, stringResource(R.string.stock_at_customers), Tone.Info, Modifier.weight(1f))
                }
                if (state.stockFull <= 0 && state.refills.isEmpty() && state.settings.openingFull == 0) {
                    Text(
                        stringResource(R.string.home_stock_hint),
                        Modifier.padding(horizontal = 12.dp).padding(top = 12.dp),
                        style = Abo.type.bodySmall, color = c.inkMid,
                    )
                }
            }

            // اليوم
            SectionHeader(stringResource(R.string.home_today))
            val day = remember(state) { daySummary(state) }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.stat_qty_sold), day.qtySold.fmt(), AboIcons.TrendUp, Tone.Flame, Modifier.weight(1f).fillMaxSize())
                StatTile(stringResource(R.string.stat_collected, cur), day.collected.fmt(), AboIcons.Wallet, Tone.Success, Modifier.weight(1f).fillMaxSize())
                StatTile(stringResource(R.string.stat_new_debt, cur), day.newDebt.fmt(), AboIcons.Debt, Tone.Danger, Modifier.weight(1f).fillMaxSize())
            }

            // آخر 7 أيام
            SectionHeader(stringResource(R.string.home_week_title), action = stringResource(R.string.link_reports), onAction = goReports)
            AboCard {
                DailyBars(remember(state.sales) { dailyQty(state.sales, 7) })
            }

            // أعمار الديون
            if (state.debtorsCount > 0) {
                SectionHeader(stringResource(R.string.home_aging_title))
                AgingCard(remember(state) { agingBuckets(state) }, cur, goOverdue)
            }

            // أعلى المديونين
            SectionHeader(stringResource(R.string.home_top_debtors), action = stringResource(R.string.link_all_customers), onAction = goCustomers)
            AboCard(padding = PaddingValues(vertical = 4.dp)) {
                val top = remember(state) { state.customers.filter { it.debt > 0.5 }.sortedByDescending { it.debt }.take(5) }
                if (top.isEmpty()) {
                    EmptyState(
                        AboIllustrations.EmptyDebts,
                        stringResource(R.string.home_no_debts_title),
                        stringResource(R.string.home_no_debts_body),
                        illustrationSize = 120.dp,
                    )
                } else {
                    top.forEachIndexed { i, s ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .bounceClick(scaleDown = 0.99f, label = s.customer.name) { onOpenCustomer(s.customer.id) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Avatar(s.customer.name, size = 44.dp)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(s.customer.name, style = Abo.type.titleSmall, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        s.customer.area.ifBlank { stringResource(R.string.no_area) },
                                        style = Abo.type.bodySmall, color = c.inkMid, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    s.debtDays(now)?.let { AgePill(it) }
                                }
                            }
                            DebtLabel(s.debt, cur)
                        }
                        if (i < top.lastIndex) AboDivider(inset = 14.dp)
                    }
                }
            }

            // آخر العمليات
            SectionHeader(stringResource(R.string.home_recent))
            AboCard(padding = PaddingValues(vertical = 4.dp)) {
                val recent = remember(state) { recentActivity(state, 8) }
                if (recent.isEmpty()) {
                    EmptyState(
                        AboIllustrations.EmptyOperations,
                        stringResource(R.string.home_no_ops_title),
                        stringResource(R.string.home_no_ops_body),
                        illustrationSize = 120.dp,
                    )
                } else {
                    recent.forEachIndexed { i, a ->
                        ActivityRow(
                            a, state,
                            onClick = {
                                when (a.kind) {
                                    EntryKind.SALE, EntryKind.PAYMENT -> if (state.customer(a.partyId) != null) onOpenCustomer(a.partyId)
                                    EntryKind.REFILL, EntryKind.FACTORY_PAYMENT -> if (state.factory(a.partyId) != null) onOpenFactory(a.partyId)
                                    EntryKind.OPENING -> Unit
                                }
                            },
                        )
                        if (i < recent.lastIndex) AboDivider(inset = 14.dp)
                    }
                }
            }
            VSpace(24.dp)
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    val c = Abo.colors
    // التسمية قد تلتف على سطرين مع الخط الكبير؛ والمبلغ لا يُقطع أبدًا بل يصغّر خطه ليتّسع
    Column(modifier.fillMaxHeight().padding(horizontal = 10.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = Abo.type.labelSmall, color = c.onHeroMid, maxLines = 2)
        FitText(value, Abo.type.amount, color = c.onHero)
    }
}

@Composable
private fun HomeSkeleton() {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkeletonBlock(Modifier.fillMaxWidth().height(110.dp), AboShapes.lg)
        SkeletonBlock(Modifier.fillMaxWidth().height(150.dp), AboShapes.lg)
        SkeletonBlock(Modifier.fillMaxWidth().height(100.dp), AboShapes.lg)
        SkeletonBlock(Modifier.fillMaxWidth().height(160.dp), AboShapes.lg)
    }
}
