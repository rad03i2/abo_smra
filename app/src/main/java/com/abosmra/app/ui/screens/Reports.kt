package com.abosmra.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.ReportRange
import com.abosmra.app.domain.agingBuckets
import com.abosmra.app.domain.buildReport
import com.abosmra.app.domain.dailyQty
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.money
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.Amount
import com.abosmra.app.ui.components.DailyBars
import com.abosmra.app.ui.components.InfoRow
import com.abosmra.app.ui.components.RatioBar
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.components.enterStagger
import com.abosmra.app.ui.cylinders
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes

@Composable
fun ReportsScreen(state: AppState, onOpenCustomer: (Long) -> Unit) {
    val c = Abo.colors
    val r = res()
    var rangeIdx by rememberSaveable { mutableIntStateOf(ReportRange.WEEK.ordinal) }
    val range = ReportRange.entries[rangeIdx]
    val cur = state.settings.currency
    val rep = remember(state, range) { buildReport(state, range) }
    val pct = { v: Double -> "\u2066${(v * 100).toInt()}%\u2069" }

    Column(Modifier.fillMaxSize().background(c.page).verticalScroll(rememberScrollState())) {
        ScreenHeader(
            title = stringResource(R.string.reports_title),
            subtitle = stringResource(R.string.reports_subtitle),
        ) {
            VSpace(14.dp)
            RangeTabs(range) { rangeIdx = it.ordinal }
            VSpace(14.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(AboShapes.lg)
                    .background(c.onHero.copy(alpha = 0.12f))
                    .padding(16.dp)
            ) {
                Text(stringResource(R.string.rep_total_sales), style = Abo.type.body, color = c.onHeroMid)
                Amount(rep.revenue, cur, style = Abo.type.amountHero, color = c.onHero, currencyColor = c.onHeroMid)
                VSpace(4.dp)
                Text(
                    stringResource(R.string.rep_profit, money(rep.profit, cur)),
                    style = Abo.type.bodyStrong, color = c.flame,
                )
            }
        }

        Column(Modifier.padding(horizontal = 16.dp)) {
            VSpace(16.dp)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.rep_sales_count), rep.salesCount.fmt(), AboIcons.Sale, Tone.Flame, Modifier.weight(1f).fillMaxSize())
                StatTile(stringResource(R.string.rep_qty_sold), rep.qtySold.fmt(), AboIcons.Cylinder, Tone.Primary, Modifier.weight(1f).fillMaxSize())
            }
            VSpace(10.dp)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.rep_paid_at_sale, cur), rep.paidAtSale.fmt(), AboIcons.Payment, Tone.Success, Modifier.weight(1f).fillMaxSize())
                StatTile(stringResource(R.string.rep_new_debts, cur), rep.debtAdded.fmt(), AboIcons.Debt, Tone.Danger, Modifier.weight(1f).fillMaxSize())
            }
            VSpace(10.dp)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.rep_payments_in, cur), rep.paymentsIn.fmt(), AboIcons.Wallet, Tone.Info, Modifier.weight(1f).fillMaxSize())
                StatTile(
                    stringResource(R.string.rep_refills, rep.refillCount.fmt()), rep.qtyRefilled.fmt(), AboIcons.Refill, Tone.Primary,
                    Modifier.weight(1f).fillMaxSize(), sub = stringResource(R.string.rep_refills_sub),
                )
            }

            SectionHeader(stringResource(R.string.rep_ratios))
            AboCard(Modifier.fillMaxWidth().enterStagger(0)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    RatioBar(stringResource(R.string.rep_ratio_cash), rep.cashRatio, Tone.Success, valueText = pct(rep.cashRatio))
                    RatioBar(stringResource(R.string.rep_ratio_debt), rep.debtRatio, Tone.Danger, valueText = pct(rep.debtRatio))
                    RatioBar(stringResource(R.string.rep_ratio_collection), rep.collectionRatio, Tone.Primary, valueText = pct(rep.collectionRatio))
                }
            }

            val days = if (range == ReportRange.MONTH || range == ReportRange.ALL) 14 else 7
            SectionHeader(stringResource(if (days > 7) R.string.rep_chart_14 else R.string.rep_chart_7))
            AboCard(Modifier.fillMaxWidth()) {
                DailyBars(remember(state.sales, days) { dailyQty(state.sales, days) }, compactLabels = days > 7)
            }

            SectionHeader(stringResource(R.string.rep_by_area))
            AboCard(Modifier.fillMaxWidth()) {
                if (rep.byArea.isEmpty()) {
                    Text(stringResource(R.string.rep_none_in_period), style = Abo.type.body, color = c.inkMid)
                } else {
                    val maxQty = rep.byArea.maxOf { it.qty }.coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rep.byArea.forEach { a ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                RatioBar(
                                    a.area.ifBlank { stringResource(R.string.no_area) },
                                    a.qty.toDouble() / maxQty, Tone.Flame,
                                    valueText = r.cylinders(a.qty),
                                )
                                Text(
                                    stringResource(R.string.rep_area_detail, money(a.revenue, cur), money(a.debt, cur)),
                                    style = Abo.type.caption, color = c.inkSoft,
                                )
                            }
                        }
                    }
                }
            }

            SectionHeader(stringResource(R.string.rep_top_customers))
            AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                if (rep.topCustomers.isEmpty()) {
                    Text(stringResource(R.string.rep_none_in_period), Modifier.padding(16.dp), style = Abo.type.body, color = c.inkMid)
                } else {
                    rep.topCustomers.forEachIndexed { i, t ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .then(if (t.name != null) Modifier.bounceClick(scaleDown = 0.99f) { onOpenCustomer(t.id) } else Modifier)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(if (i == 0) c.flameSoft else c.surfaceAlt),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("\u2066${(i + 1)}\u2069", style = Abo.type.label, color = if (i == 0) c.flameText else c.inkMid)
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(
                                    t.name ?: stringResource(R.string.deleted_customer),
                                    style = Abo.type.titleSmall, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                                Text(r.cylinders(t.qty), style = Abo.type.bodySmall, color = c.inkMid)
                            }
                            Text(money(t.total, cur), style = Abo.type.amountSmall, color = c.navy.takeIf { !c.isDark } ?: c.ink, maxLines = 1)
                        }
                        if (i < rep.topCustomers.lastIndex) AboDivider(inset = 14.dp)
                    }
                }
            }

            SectionHeader(stringResource(R.string.rep_factories))
            AboCard(Modifier.fillMaxWidth()) {
                InfoRow(stringResource(R.string.rep_factory_qty), r.cylinders(rep.qtyRefilled))
                InfoRow(stringResource(R.string.rep_factory_cost), money(rep.refillCost, cur))
                InfoRow(stringResource(R.string.rep_factory_paid), money(rep.paidToFactories, cur), valueColor = c.success)
                InfoRow(stringResource(R.string.rep_factory_due), money(state.totalFactoryDebt, cur), valueColor = if (state.totalFactoryDebt > 0.5) c.danger else c.success)
            }

            if (state.debtorsCount > 0) {
                SectionHeader(stringResource(R.string.rep_aging))
                AgingCard(remember(state) { agingBuckets(state) }, cur, onOverdue = null)
            }
            VSpace(28.dp)
        }
    }
}

/** مبدّل الفترة: اليوم / 7 أيام / 30 يومًا / الكل */
@Composable
private fun RangeTabs(selected: ReportRange, onChange: (ReportRange) -> Unit) {
    val c = Abo.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(AboShapes.md)
            .background(c.onHero.copy(alpha = 0.12f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ReportRange.entries.forEach { r ->
            val sel = r == selected
            val bg by animateColorAsState(if (sel) c.surface else Color.Transparent, label = "tabBg")
            val fg by animateColorAsState(if (sel) c.ink else c.onHero, label = "tabFg")
            val label = stringResource(
                when (r) {
                    ReportRange.TODAY -> R.string.range_today
                    ReportRange.WEEK -> R.string.range_week
                    ReportRange.MONTH -> R.string.range_month
                    ReportRange.ALL -> R.string.range_all
                }
            )
            Box(
                Modifier
                    .weight(1f)
                    .clip(AboShapes.sm)
                    .background(bg)
                    .bounceClick(role = Role.Tab, scaleDown = 0.96f, label = label) { onChange(r) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, style = Abo.type.label, color = fg, maxLines = 1) }
        }
    }
}
