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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.CustomerSummary
import com.abosmra.app.domain.LedgerEntry
import com.abosmra.app.domain.customerLedger
import com.abosmra.app.domain.debtDays
import com.abosmra.app.domain.digitsOnly
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.domain.isOverdue
import com.abosmra.app.domain.isSettled
import com.abosmra.app.domain.money
import com.abosmra.app.share.Contact
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboFab
import com.abosmra.app.ui.components.Amount
import com.abosmra.app.ui.components.Avatar
import com.abosmra.app.ui.components.ChipRow
import com.abosmra.app.ui.components.ConfirmDialog
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.HeroAction
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.QuickAction
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SearchBox
import com.abosmra.app.ui.components.OptionSheet
import com.abosmra.app.ui.components.MenuChip
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.SelectChip
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.components.enterStagger
import com.abosmra.app.ui.cylinders
import com.abosmra.app.ui.customers
import com.abosmra.app.ui.forms.Form
import com.abosmra.app.ui.forms.LocalForms
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import kotlin.math.abs

@Composable
fun CustomersScreen(state: AppState, vm: AppViewModel, onOpen: (Long) -> Unit) {
    val c = Abo.colors
    val forms = LocalForms.current
    val r = res()
    val cur = state.settings.currency
    val now = remember { System.currentTimeMillis() }

    var query by rememberSaveable { mutableStateOf("") }
    var filterIdx by rememberSaveable { mutableIntStateOf(0) }
    var sortIdx by rememberSaveable { mutableIntStateOf(0) }
    var area by rememberSaveable { mutableStateOf<String?>(null) }
    val filter = CustomerFilter.entries[filterIdx]
    val sort = CustomerSort.entries[sortIdx]
    var showSortMenu by rememberSaveable { mutableStateOf(false) }
    var showAreaMenu by rememberSaveable { mutableStateOf(false) }
    val sortLabels = listOf(
        stringResource(R.string.sort_debt), stringResource(R.string.sort_name),
        stringResource(R.string.sort_recent), stringResource(R.string.sort_oldest),
    )

    // طلب من الرئيسية: افتح على «المتأخرون»
    val overdueRequest by vm.showOverdueRequest.collectAsStateWithLifecycle()
    LaunchedEffect(overdueRequest) {
        if (overdueRequest) {
            filterIdx = CustomerFilter.OVERDUE.ordinal
            vm.showOverdueRequest.value = false
        }
    }

    val q = query.trim()
    val qDigits = digitsOnly(q)
    val list = remember(state, q, filter, sort, area) {
        state.customers
            .filter { s ->
                val matches = q.isEmpty() ||
                    s.customer.name.contains(q, true) ||
                    s.customer.area.contains(q, true) ||
                    s.customer.phone.contains(q) ||
                    (qDigits.isNotEmpty() && digitsOnly(s.customer.phone).contains(qDigits))
                matches && (area == null || s.customer.area.trim() == area) &&
                    when (filter) {
                        CustomerFilter.ALL -> true
                        CustomerFilter.DEBTORS -> s.debt > 0.5
                        CustomerFilter.SETTLED -> isSettled(s.debt) || s.debt < 0
                        CustomerFilter.OVERDUE -> s.isOverdue(now)
                    }
            }
            .let { l ->
                when (sort) {
                    CustomerSort.DEBT -> l.sortedByDescending { it.debt }
                    CustomerSort.NAME -> l.sortedBy { it.customer.name }
                    CustomerSort.RECENT -> l.sortedByDescending { it.lastActivity }
                    CustomerSort.OLDEST -> l.sortedWith(compareBy(nullsLast()) { it.oldestDebtAt })
                }
            }
    }

    Box(Modifier.fillMaxSize().background(c.page)) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = stringResource(R.string.customers_title),
                subtitle = stringResource(
                    R.string.customers_subtitle, r.customers(state.customers.size), money(state.totalCustomerDebt, cur),
                ),
            ) {
                VSpace(14.dp)
                SearchBox(query, { query = it }, stringResource(R.string.search_hint_customers))
            }

            ChipRow(padding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
                SelectChip(stringResource(R.string.filter_all), filter == CustomerFilter.ALL, { filterIdx = 0 })
                SelectChip(stringResource(R.string.filter_debtors), filter == CustomerFilter.DEBTORS, { filterIdx = 1 })
                SelectChip(stringResource(R.string.filter_settled), filter == CustomerFilter.SETTLED, { filterIdx = 2 })
                SelectChip(stringResource(R.string.filter_overdue), filter == CustomerFilter.OVERDUE, { filterIdx = 3 }, icon = AboIcons.Clock)
            }
            // الترتيب والمنطقة في قائمتين منسدلتين بدل صفّين طويلين من الشرائح
            ChipRow(padding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)) {
                MenuChip(sortLabels[sortIdx], { showSortMenu = true }, icon = AboIcons.Sort)
                if (state.areas.isNotEmpty()) {
                    MenuChip(area ?: stringResource(R.string.all_areas), { showAreaMenu = true }, icon = AboIcons.Area, active = area != null)
                }
            }
            if (showSortMenu) {
                OptionSheet(stringResource(R.string.sort_title), sortLabels, sortIdx, { sortIdx = it }) { showSortMenu = false }
            }
            if (showAreaMenu) {
                val areaOptions = listOf(stringResource(R.string.all_areas)) + state.areas
                OptionSheet(
                    stringResource(R.string.area_title), areaOptions, if (area == null) 0 else areaOptions.indexOf(area).coerceAtLeast(0),
                    { area = if (it == 0) null else areaOptions[it] },
                ) { showAreaMenu = false }
            }

            if (state.loaded && list.isEmpty()) {
                if (state.customers.isEmpty()) {
                    EmptyState(
                        AboIllustrations.EmptyCustomers,
                        stringResource(R.string.customers_empty_title),
                        stringResource(R.string.customers_empty_body),
                        modifier = Modifier.padding(top = 24.dp),
                        actionText = stringResource(R.string.fab_new_customer),
                        onAction = { forms.open(Form.Customer()) },
                    )
                } else {
                    EmptyState(
                        AboIllustrations.EmptyCustomers,
                        stringResource(R.string.no_results_title),
                        stringResource(R.string.no_results_body),
                        modifier = Modifier.padding(top = 24.dp),
                        illustrationSize = 120.dp,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(list, key = { it.customer.id }) { s ->
                        CustomerRow(s, cur, now) { onOpen(s.customer.id) }
                    }
                }
            }
        }
        AboFab(
            stringResource(R.string.fab_new_customer), AboIcons.CustomerAdd, { forms.open(Form.Customer()) },
            Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

@Composable
private fun CustomerRow(s: CustomerSummary, cur: String, now: Long, onClick: () -> Unit) {
    val c = Abo.colors
    val r = res()
    AboCard(Modifier.fillMaxWidth(), onClick = onClick, label = stringResource(R.string.cd_open_customer, s.customer.name), padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(s.customer.name)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(s.customer.name, style = Abo.type.titleSmall, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(R.string.customer_row_sub, s.customer.area.ifBlank { stringResource(R.string.no_area) }, r.cylinders(s.qtyBought)),
                    style = Abo.type.bodySmall, color = c.inkMid, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            DebtLabel(s.debt, cur, ageDays = if (s.debt > 0.5) s.debtDays(now) else null)
        }
    }
}

// =================================================================== تفاصيل الزبون

@Composable
fun CustomerDetailScreen(id: Long, state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val summary = state.customer(id)
    if (summary == null) {
        LaunchedEffect(state.loaded) { if (state.loaded) onBack() }
        Box(Modifier.fillMaxSize().background(Abo.colors.page))
    } else {
        CustomerDetailContent(summary, state, vm, onBack)
    }
}

@Composable
private fun CustomerDetailContent(s: CustomerSummary, state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val c = Abo.colors
    val ctx = LocalContext.current
    val r = res()
    val forms = LocalForms.current
    val fb = LocalFeedback.current
    val cur = state.settings.currency
    val now = remember { System.currentTimeMillis() }
    var confirmDelete by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf<LedgerEntry?>(null) }

    val ledger = remember(s, state.sales, state.payments) {
        customerLedger(
            s.customer,
            state.sales.filter { it.customerId == s.customer.id },
            state.payments.filter { it.customerId == s.customer.id },
        )
    }
    val noPhone = stringResource(R.string.call_no_phone)
    val callFailed = stringResource(R.string.call_failed)
    val deletedMsg = stringResource(R.string.customer_deleted, s.customer.name)
    val undoLabel = stringResource(R.string.action_undo)

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.customer_delete_title),
            text = stringResource(R.string.customer_delete_text, s.customer.name),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                vm.deleteCustomer(s.customer.id) { d -> fb.undo(deletedMsg, undoLabel) { vm.restore(d) } }
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
    entry?.let { e -> EntryActionsSheet(e, state, vm, isFactory = false) { entry = null } }

    Column(Modifier.fillMaxSize().background(c.page)) {
        ScreenHeader(
            title = s.customer.name,
            subtitle = listOf(s.customer.area, s.customer.phone).filter { it.isNotBlank() }.joinToString(" •\u00A0")
                .ifBlank { stringResource(R.string.customer_default_subtitle) },
            leading = { HeroAction(AboIcons.ArrowBack, stringResource(R.string.action_back), onBack) },
            actions = {
                HeroAction(AboIcons.Edit, stringResource(R.string.action_edit)) { forms.open(Form.Customer(s.customer)) }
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
                            s.debt > 0 -> R.string.balance_debt
                            else -> R.string.balance_credit
                        }
                    ),
                    style = Abo.type.body, color = c.onHeroMid,
                )
                if (isSettled(s.debt)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.abosmra.app.ui.icons.Glyph(AboIcons.Success, null, size = 30.dp, tint = c.onHero, accent = c.onHero)
                        Text(stringResource(R.string.balance_settled), style = Abo.type.amountHero, color = c.onHero)
                    }
                } else {
                    Amount(
                        abs(s.debt), cur, style = Abo.type.amountHero,
                        color = if (s.debt > 0.5) c.flame.copy(alpha = 1f) else c.onHero,
                        currencyColor = c.onHeroMid, countUp = true,
                    )
                }
                s.debtDays(now)?.let {
                    VSpace(6.dp)
                    AgePill(it)
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            VSpace(16.dp)
            AboCard(Modifier.enterStagger(0), padding = PaddingValues(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickAction(AboIcons.Sale, stringResource(R.string.qa_sale), Tone.Flame, { forms.open(Form.Sale(s.customer.id)) }, Modifier.weight(1f))
                    QuickAction(AboIcons.Payment, stringResource(R.string.qa_payment), Tone.Success, { forms.open(Form.Payment(s.customer.id)) }, Modifier.weight(1f))
                    QuickAction(
                        AboIcons.Call, stringResource(R.string.action_call), Tone.Primary,
                        {
                            if (s.customer.phone.isBlank()) fb.message(noPhone)
                            else if (!Contact.dial(ctx, s.customer.phone)) fb.message(callFailed)
                        },
                        Modifier.weight(1f),
                    )
                    QuickAction(AboIcons.Whatsapp, stringResource(R.string.qa_reminder), Tone.Info, { forms.open(Form.Reminder(s.customer.id)) }, Modifier.weight(1f))
                    QuickAction(AboIcons.Share, stringResource(R.string.qa_statement), Tone.Neutral, { forms.open(Form.Statement(s.customer.id)) }, Modifier.weight(1f))
                }
            }

            VSpace(12.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.stat_purchases), s.salesCount.fmt(), AboIcons.Receipt, Tone.Flame, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_qty_bought), s.qtyBought.fmt(), AboIcons.Cylinder, Tone.Primary, Modifier.weight(1f))
            }
            VSpace(10.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(stringResource(R.string.stat_total_bought, cur), s.totalBought.fmt(), AboIcons.Document, Tone.Info, Modifier.weight(1f))
                StatTile(stringResource(R.string.stat_total_paid, cur), s.totalPaid.fmt(), AboIcons.Wallet, Tone.Success, Modifier.weight(1f))
            }

            if (s.emptiesHeld > 0) {
                VSpace(10.dp)
                InlineBanner(
                    stringResource(R.string.empties_held, r.cylinders(s.emptiesHeld)),
                    Tone.Info, AboIcons.CylinderCustomer,
                )
            }
            s.customer.customPrice?.let {
                VSpace(10.dp)
                InlineBanner(stringResource(R.string.custom_price_note, money(it, cur)), Tone.Primary, AboIcons.Coins)
            }
            s.oldestDebtAt?.let {
                VSpace(10.dp)
                InlineBanner(
                    stringResource(R.string.oldest_debt_note, fmtDate(it)),
                    com.abosmra.app.domain.debtAge(s.debtDays(now) ?: 0).tone(), AboIcons.Clock,
                )
            }
            if (s.customer.notes.isNotBlank()) {
                VSpace(10.dp)
                AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                    Text(s.customer.notes, style = Abo.type.body, color = c.inkMid)
                }
            }

            SectionHeader(stringResource(R.string.ledger_title))
            LedgerCard(ledger, cur, isFactory = false, onEntry = { entry = it })
            VSpace(32.dp)
        }
    }
}
