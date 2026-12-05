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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.FactorySummary
import com.abosmra.app.domain.LedgerEntry
import com.abosmra.app.domain.factoryLedger
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.isSettled
import com.abosmra.app.domain.money
import com.abosmra.app.share.Contact
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboFab
import com.abosmra.app.ui.components.Amount
import com.abosmra.app.ui.components.Avatar
import com.abosmra.app.ui.components.ConfirmDialog
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.FitText
import com.abosmra.app.ui.components.HeroAction
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.QuickAction
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VDivider
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.enterStagger
import com.abosmra.app.ui.cylinders
import com.abosmra.app.ui.factories
import com.abosmra.app.ui.forms.Form
import com.abosmra.app.ui.forms.LocalForms
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.refills
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import kotlin.math.abs

@Composable
fun FactoriesScreen(state: AppState, vm: AppViewModel, onOpen: (Long) -> Unit) {
    val c = Abo.colors
    val forms = LocalForms.current
    val r = res()
    val cur = state.settings.currency
    val list = remember(state) { state.factories.sortedByDescending { it.debt } }

    Box(Modifier.fillMaxSize().background(c.page)) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = stringResource(R.string.factories_title),
                subtitle = stringResource(R.string.factories_subtitle, r.factories(state.factories.size), money(state.totalFactoryDebt, cur)),
            ) {
                VSpace(14.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(AboShapes.lg)
                        .background(c.onHero.copy(alpha = 0.12f))
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeaderStat(stringResource(R.string.factories_stat_refills), state.refills.size.fmt(), Modifier.weight(1f))
                    VDivider()
                    HeaderStat(stringResource(R.string.factories_stat_qty), state.refills.sumOf { it.qty }.fmt(), Modifier.weight(1f))
                    VDivider()
                    HeaderStat(stringResource(R.string.factories_stat_cost), state.refills.sumOf { it.cost() }.fmt(), Modifier.weight(1.4f))
                }
            }

            if (state.loaded && list.isEmpty()) {
                EmptyState(
                    AboIllustrations.EmptyFactories,
                    stringResource(R.string.factories_empty_title),
                    stringResource(R.string.factories_empty_body),
                    modifier = Modifier.padding(top = 24.dp),
                    actionText = stringResource(R.string.fab_new_factory),
                    onAction = { forms.open(Form.Factory()) },
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(list, key = { it.factory.id }) { s ->
                        AboCard(Modifier.fillMaxWidth(), onClick = { onOpen(s.factory.id) }, label = s.factory.name, padding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Avatar(s.factory.name, icon = AboIcons.Factory)
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                    Text(s.factory.name, style = Abo.type.titleSmall, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        stringResource(R.string.factory_row_sub, r.refills(s.refillCount), r.cylinders(s.qtyRefilled)),
                                        style = Abo.type.bodySmall, color = c.inkMid, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                DebtLabel(s.debt, cur, creditLabel = R.string.balance_factory_credit)
                            }
                        }
                    }
                }
            }
        }
        AboFab(
            stringResource(R.string.fab_new_factory), AboIcons.Factory, { forms.open(Form.Factory()) },
            Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

@Composable
private fun HeaderStat(label: String, value: String, modifier: Modifier = Modifier) {
    val c = Abo.colors
    Column(modifier.fillMaxHeight().padding(horizontal = 12.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.Start) {
        Text(label, style = Abo.type.labelSmall, color = c.onHeroMid, maxLines = 2)
        FitText("\u2066$value\u2069", Abo.type.amount, color = c.onHero)
    }
}

// =================================================================== تفاصيل المعمل

@Composable
fun FactoryDetailScreen(id: Long, state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val summary = state.factory(id)
    if (summary == null) {
        LaunchedEffect(state.loaded) { if (state.loaded) onBack() }
        Box(Modifier.fillMaxSize().background(Abo.colors.page))
    } else {
        FactoryDetailContent(summary, state, vm, onBack)
    }
}

@Composable
private fun FactoryDetailContent(s: FactorySummary, state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val c = Abo.colors
    val ctx = LocalContext.current
    val forms = LocalForms.current
    val fb = LocalFeedback.current
    val cur = state.settings.currency
    var confirmDelete by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf<LedgerEntry?>(null) }

    val ledger = remember(s, state.refills, state.factoryPayments) {
        factoryLedger(
            s.factory,
            state.refills.filter { it.factoryId == s.factory.id },
            state.factoryPayments.filter { it.factoryId == s.factory.id },
        )
    }
    val noPhone = stringResource(R.string.call_no_phone_factory)
    val callFailed = stringResource(R.string.call_failed)
    val deletedMsg = stringResource(R.string.factory_deleted, s.factory.name)
    val undoLabel = stringResource(R.string.action_undo)

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.factory_delete_title),
            text = stringResource(R.string.factory_delete_text, s.factory.name),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                vm.deleteFactory(s.factory.id) { d -> fb.undo(deletedMsg, undoLabel) { vm.restore(d) } }
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
    entry?.let { e -> EntryActionsSheet(e, state, vm, isFactory = true) { entry = null } }

    Column(Modifier.fillMaxSize().background(c.page)) {
        ScreenHeader(
            title = s.factory.name,
            subtitle = s.factory.phone.ifBlank { stringResource(R.string.factory_default_subtitle) },
            leading = { HeroAction(AboIcons.ArrowBack, stringResource(R.string.action_back), onBack) },
            actions = {
                HeroAction(AboIcons.Edit, stringResource(R.string.action_edit)) { forms.open(Form.Factory(s.factory)) }
                HeroAction(AboIcons.Delete, stringResource(R.string.action_delete)) { confirmDelete = true }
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
                Text(
                    stringResource(
                        when {
                            isSettled(s.debt) -> R.string.balance_account
                            s.debt > 0 -> R.string.balance_factory_due
                            else -> R.string.balance_factory_credit
                        }
                    ),
                    style = Abo.type.body, color = c.onHeroMid,
                )
                if (isSettled(s.debt)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Glyph(AboIcons.Success, null, size = 30.dp, tint = c.onHero, accent = c.onHero)
                        Text(stringResource(R.string.balance_settled), style = Abo.type.amountHero, color = c.onHero)
                    }
                } else {
                    Amount(
                        abs(s.debt), cur, style = Abo.type.amountHero,
                        color = if (s.debt > 0.5) c.flame else c.onHero, currencyColor = c.onHeroMid, countUp = true,
                    )
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            VSpace(16.dp)
            AboCard(Modifier.enterStagger(0), padding = PaddingValues(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickAction(AboIcons.Refill, stringResource(R.string.qa_refill), Tone.Primary, { forms.open(Form.Refill(s.factory.id)) }, Modifier.weight(1f))
                    QuickAction(AboIcons.FactoryPayment, stringResource(R.string.qa_factory_payment), Tone.Success, { forms.open(Form.FactoryPayment(s.factory.id)) }, Modifier.weight(1f))
                    QuickAction(
                        AboIcons.Call, stringResource(R.string.action_call), Tone.Flame,
                        {
                            if (s.factory.phone.isBlank()) fb.message(noPhone)
                            else if (!Contact.dial(ctx, s.factory.phone)) fb.message(callFailed)
                        },
                        Modifier.weight(1f),
                    )
                }
            }

            VSpace(12.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.stat_refill_count), s.refillCount.fmt(), AboIcons.Refill, Tone.Primary, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_refill_qty), s.qtyRefilled.fmt(), AboIcons.Cylinder, Tone.Flame, Modifier.weight(1f))
            }
            VSpace(10.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.stat_refill_cost, cur), s.totalCost.fmt(), AboIcons.Document, Tone.Info, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_refill_paid, cur), s.totalPaid.fmt(), AboIcons.Wallet, Tone.Success, Modifier.weight(1f))
            }
            if (s.factory.notes.isNotBlank()) {
                VSpace(10.dp)
                AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Text(s.factory.notes, style = Abo.type.body, color = c.inkMid)
                }
            }

            SectionHeader(stringResource(R.string.factory_ledger_title))
            LedgerCard(ledger, cur, isFactory = true, onEntry = { entry = it })
            VSpace(32.dp)
        }
    }
}
