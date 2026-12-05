@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.abosmra.app.ui.forms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.data.CustomerPayment
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.isSettled
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboField
import com.abosmra.app.ui.components.Avatar
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.DateField
import com.abosmra.app.ui.components.IconAction
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.MoneyField
import com.abosmra.app.ui.components.PickerField
import com.abosmra.app.ui.components.SearchBox
import com.abosmra.app.ui.components.SelectChip
import com.abosmra.app.ui.components.Stepper
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.components.colors
import com.abosmra.app.ui.components.FormSheet
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.abosmra.app.data.Customer as CustomerEntity
import com.abosmra.app.data.Factory as FactoryEntity
import com.abosmra.app.data.FactoryPayment as FactoryPaymentEntity
import com.abosmra.app.data.Refill as RefillEntity
import com.abosmra.app.data.Sale as SaleEntity

/** كل النماذج والصفحات السفلية التي يمكن فتحها من أي شاشة */
sealed interface Form {
    data class Sale(val customerId: Long? = null, val edit: SaleEntity? = null) : Form
    data class Payment(val customerId: Long? = null, val edit: CustomerPayment? = null) : Form
    data class Refill(val factoryId: Long? = null, val edit: RefillEntity? = null) : Form
    data class FactoryPayment(val factoryId: Long? = null, val edit: FactoryPaymentEntity? = null) : Form
    data class Customer(val edit: CustomerEntity? = null) : Form
    data class Factory(val edit: FactoryEntity? = null) : Form
    data object DayClose : Form
    data class Reminder(val customerId: Long) : Form
    data class Statement(val customerId: Long) : Form
}

class FormController(private val opener: (Form) -> Unit) {
    fun open(form: Form) = opener(form)
}

val LocalForms = staticCompositionLocalOf<FormController> { error("FormController not provided") }

@Composable
fun FormHost(form: Form?, state: AppState, vm: AppViewModel, onClose: () -> Unit) {
    when (form) {
        null -> Unit
        is Form.Sale -> SaleSheet(state, vm, form, onClose)
        is Form.Payment -> PaymentSheet(state, vm, form, onClose)
        is Form.Refill -> RefillSheet(state, vm, form, onClose)
        is Form.FactoryPayment -> FactoryPaySheet(state, vm, form, onClose)
        is Form.Customer -> CustomerSheet(state, vm, form.edit, {}, onClose)
        is Form.Factory -> FactorySheet(state, vm, form.edit, {}, onClose)
        Form.DayClose -> DayCloseSheet(state, vm, onClose)
        is Form.Reminder -> ReminderSheet(state, vm, form.customerId, onClose)
        is Form.Statement -> StatementSheet(state, form.customerId, onClose)
    }
}

// ---------------------------------------------------------------- عناصر مساعدة

class SummaryRow(val label: String, val value: String, val tone: Tone = Tone.Neutral)

@Composable
fun SummaryBox(rows: List<SummaryRow>, modifier: Modifier = Modifier) {
    val c = Abo.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(AboShapes.md)
            .background(c.primarySoft.copy(alpha = if (c.isDark) 0.7f else 0.6f))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        rows.forEach { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(r.label, Modifier.weight(1f), style = Abo.type.bodySmall.copy(fontSize = Abo.type.body.fontSize), color = c.inkMid)
                Text(
                    r.value, style = Abo.type.amount,
                    color = if (r.tone == Tone.Neutral) c.navy else r.tone.colors().fg,
                )
            }
        }
    }
}

@Composable
fun WarnBox(text: String) = InlineBanner(text, Tone.Warning, AboIcons.Warning)

@Composable
fun FlowChips(content: @Composable () -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
fun LabelText(text: String) = Text(text, style = Abo.type.label, color = Abo.colors.inkMid)

fun Double.toPlainInput(): String = toLong().toString()

class PickItem(val id: Long, val title: String, val subtitle: String, val trailing: String?)

/** صفحة اختيار بقائمة قابلة للبحث وزر إضافة جديد */
@Composable
fun PickerSheet(
    title: String,
    searchHint: String,
    items: List<PickItem>,
    addLabel: String,
    onPick: (Long) -> Unit,
    onAddNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Abo.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val list = if (q.isEmpty()) items else items.filter { it.title.contains(q, true) || it.subtitle.contains(q, true) }
    fun close(then: () -> Unit) {
        scope.launch { state.hide() }.invokeOnCompletion { then() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = c.surface,
        contentColor = c.ink,
        shape = AboShapes.sheet,
        scrimColor = c.scrim,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.outlineStrong) },
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.82f).imePadding().navigationBarsPadding().padding(horizontal = 20.dp)) {
            Text(title, style = Abo.type.headline, color = c.ink, modifier = Modifier.padding(vertical = 4.dp))
            Row(Modifier.padding(vertical = 8.dp)) {
                Column(Modifier.weight(1f).clip(AboShapes.md).background(c.surfaceAlt)) {
                    SearchBox(query, { query = it }, searchHint)
                }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp)) {
                items(list, key = { it.id }) { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(AboShapes.md)
                            .bounceClick(scaleDown = 0.98f) { close { onPick(item.id) } }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(item.title, size = 44.dp)
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(item.title, style = Abo.type.titleSmall, color = c.ink, maxLines = 1)
                            if (item.subtitle.isNotBlank()) Text(item.subtitle, style = Abo.type.bodySmall, color = c.inkSoft, maxLines = 1)
                        }
                        if (item.trailing != null) Text(item.trailing, style = Abo.type.amountSmall, color = c.danger)
                    }
                }
            }
            AboButton(addLabel, { close { onAddNew() } }, Modifier.fillMaxWidth().padding(vertical = 12.dp), kind = ButtonKind.Tonal, icon = AboIcons.Add, size = ButtonSize.Medium)
        }
    }
}

@Composable
private fun CustomerPicker(state: AppState, vm: AppViewModel, selectedId: Long?, onSelect: (Long) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    val cur = state.settings.currency
    val selected = selectedId?.let { state.customer(it) }
    PickerField(
        label = stringResource(R.string.field_customer),
        value = selected?.customer?.name.orEmpty(),
        placeholder = stringResource(R.string.pick_customer),
        onClick = { showPicker = true },
        leading = AboIcons.Customer,
    )
    if (showPicker) {
        PickerSheet(
            title = stringResource(R.string.pick_customer),
            searchHint = stringResource(R.string.search_hint_customers),
            items = state.customers.sortedBy { it.customer.name }.map {
                PickItem(
                    it.customer.id, it.customer.name, it.customer.area.trim(),
                    if (it.debt > 0.5) "${it.debt.fmt()} $cur" else null,
                )
            },
            addLabel = stringResource(R.string.pick_new_customer),
            onPick = { onSelect(it); showPicker = false },
            onAddNew = { showPicker = false; showNew = true },
            onDismiss = { showPicker = false },
        )
    }
    if (showNew) CustomerSheet(state, vm, null, { id -> onSelect(id) }, { showNew = false })
}

@Composable
private fun FactoryPicker(state: AppState, vm: AppViewModel, selectedId: Long?, onSelect: (Long) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    val cur = state.settings.currency
    val selected = selectedId?.let { state.factory(it) }
    PickerField(
        label = stringResource(R.string.field_factory),
        value = selected?.factory?.name.orEmpty(),
        placeholder = stringResource(R.string.pick_factory),
        onClick = { showPicker = true },
        leading = AboIcons.Factory,
    )
    if (showPicker) {
        PickerSheet(
            title = stringResource(R.string.pick_factory),
            searchHint = stringResource(R.string.search_hint_factories),
            items = state.factories.sortedBy { it.factory.name }.map {
                PickItem(it.factory.id, it.factory.name, it.factory.phone, if (it.debt > 0.5) "${it.debt.fmt()} $cur" else null)
            },
            addLabel = stringResource(R.string.pick_new_factory),
            onPick = { onSelect(it); showPicker = false },
            onAddNew = { showPicker = false; showNew = true },
            onDismiss = { showPicker = false },
        )
    }
    if (showNew) FactorySheet(state, vm, null, { id -> onSelect(id) }, { showNew = false })
}

// ---------------------------------------------------------------- بيع

@Composable
fun SaleSheet(state: AppState, vm: AppViewModel, form: Form.Sale, onClose: () -> Unit) {
    val cur = state.settings.currency
    val edit = form.edit
    var customerId by remember { mutableStateOf(form.customerId ?: edit?.customerId) }
    val customer = customerId?.let { state.customer(it) }
    var qty by remember { mutableIntStateOf(edit?.qty ?: 1) }
    var priceText by remember {
        mutableStateOf((edit?.unitPrice ?: customer?.customer?.customPrice ?: state.settings.salePrice).toPlainInput())
    }
    var priceTouched by remember { mutableStateOf(edit != null) }
    var emptyInput by remember { mutableStateOf<Int?>(edit?.emptyReturned) }
    // null = مدفوع بالكامل (يتبع المجموع)
    var paidInput by remember {
        mutableStateOf<String?>(if (edit == null || edit.paid >= edit.total() - 0.5) null else edit.paid.toPlainInput())
    }
    var date by remember { mutableLongStateOf(edit?.date ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(edit?.note.orEmpty()) }

    LaunchedEffect(customerId) {
        if (!priceTouched) priceText = (customer?.customer?.customPrice ?: state.settings.salePrice).toPlainInput()
    }

    val price = priceText.toDoubleOrNull() ?: 0.0
    val total = qty * price
    val paid = (paidInput ?: total.toPlainInput()).toDoubleOrNull() ?: 0.0
    val empty = emptyInput ?: qty
    val debt = total - paid
    val valid = customer != null && qty > 0 && price > 0 && paid <= total + 0.5
    val availableFull = state.stockFull + (edit?.qty ?: 0)
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_sale)

    FormSheet(
        title = stringResource(if (edit == null) R.string.form_sale_title else R.string.form_sale_edit_title),
        onDismiss = onClose,
        confirmText = stringResource(R.string.form_sale_save),
        confirmEnabled = valid,
        headerIcon = AboIcons.Sale,
        headerTone = Tone.Flame,
        onConfirm = {
            fb.message(savedMsg)
            vm.saveSale(
                SaleEntity(
                    id = edit?.id ?: 0, customerId = customer!!.customer.id, date = date, qty = qty,
                    unitPrice = price, paid = paid, emptyReturned = empty, note = note.trim(),
                )
            )
        },
    ) {
        CustomerPicker(state, vm, customerId) { customerId = it }
        if (edit == null && customer != null && customer.debt > 0.5) {
            WarnBox(stringResource(R.string.warn_customer_has_debt, customer.debt.fmt(), cur))
        }
        Stepper(stringResource(R.string.field_qty_sold), qty, { qty = it }, min = 1)
        MoneyField(stringResource(R.string.field_sale_price), priceText, { priceText = it; priceTouched = true }, cur)
        Stepper(stringResource(R.string.field_empty_received), empty, { emptyInput = it })
        SummaryBox(listOf(SummaryRow(stringResource(R.string.field_total), "${total.fmt()} $cur")))

        LabelText(stringResource(R.string.pay_method))
        FlowChips {
            SelectChip(stringResource(R.string.pay_full), total > 0 && paid >= total - 0.5, { paidInput = null })
            SelectChip(stringResource(R.string.pay_half), total > 0 && paid > 0.5 && paid < total - 0.5, { paidInput = (total / 2).toPlainInput() })
            SelectChip(stringResource(R.string.pay_credit), paid < 0.5, { paidInput = "0" })
        }
        MoneyField(
            stringResource(R.string.field_paid), paidInput ?: total.toPlainInput(), { paidInput = it }, cur,
            isError = paid > total + 0.5,
        )
        if (debt > 0.5) {
            SummaryBox(listOf(SummaryRow(stringResource(R.string.summary_recorded_debt), "${debt.fmt()} $cur", Tone.Danger)))
        } else {
            SummaryBox(listOf(SummaryRow(stringResource(R.string.summary_status), stringResource(R.string.summary_paid_full), Tone.Success)))
        }
        if (qty > availableFull) WarnBox(stringResource(R.string.warn_low_stock, availableFull.fmt()))
        DateField(stringResource(R.string.date_sale), date, { date = it })
        AboField(stringResource(R.string.field_note), note, { note = it }, imeAction = ImeAction.Done)
    }
}

// ---------------------------------------------------------------- تسديد

@Composable
fun PaymentSheet(state: AppState, vm: AppViewModel, form: Form.Payment, onClose: () -> Unit) {
    val cur = state.settings.currency
    val edit = form.edit
    var customerId by remember { mutableStateOf(form.customerId ?: edit?.customerId) }
    var amountText by remember { mutableStateOf(edit?.amount?.toPlainInput().orEmpty()) }
    var date by remember { mutableLongStateOf(edit?.date ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(edit?.note.orEmpty()) }

    val customer = customerId?.let { state.customer(it) }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    // عند التعديل نحسب الدين دون هذا التسديد نفسه
    val debt = (customer?.debt ?: 0.0) + (if (edit != null && edit.customerId == customerId) edit.amount else 0.0)
    val valid = customer != null && amount > 0
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_payment)

    FormSheet(
        title = stringResource(if (edit == null) R.string.form_payment_title else R.string.form_payment_edit_title),
        onDismiss = onClose,
        confirmText = stringResource(R.string.form_payment_save),
        confirmEnabled = valid,
        headerIcon = AboIcons.Payment,
        headerTone = Tone.Success,
        onConfirm = {
            fb.message(savedMsg)
            vm.savePayment(
                CustomerPayment(id = edit?.id ?: 0, customerId = customer!!.customer.id, date = date, amount = amount, note = note.trim())
            )
        },
    ) {
        CustomerPicker(state, vm, customerId) { customerId = it }
        if (customer != null) {
            SummaryBox(
                listOf(
                    SummaryRow(
                        stringResource(R.string.summary_current_debt),
                        if (isSettled(debt)) stringResource(R.string.none) else "${debt.fmt()} $cur",
                        if (debt > 0.5) Tone.Danger else Tone.Success,
                    )
                )
            )
            if (debt > 0.5) {
                FlowChips {
                    SelectChip(stringResource(R.string.chip_pay_all_debt), abs(amount - debt) < 0.5, { amountText = debt.toPlainInput() })
                }
            }
        }
        MoneyField(stringResource(R.string.field_amount_received), amountText, { amountText = it }, cur)
        if (customer != null && amount > 0) {
            val left = debt - amount
            SummaryBox(
                listOf(
                    SummaryRow(
                        stringResource(if (left >= 0) R.string.summary_left_after else R.string.summary_credit_after),
                        "${abs(left).fmt()} $cur",
                        if (left > 0.5) Tone.Danger else Tone.Success,
                    )
                )
            )
        }
        DateField(stringResource(R.string.date_payment), date, { date = it })
        AboField(stringResource(R.string.field_note), note, { note = it }, imeAction = ImeAction.Done)
    }
}

// ---------------------------------------------------------------- تعبئة من معمل

@Composable
fun RefillSheet(state: AppState, vm: AppViewModel, form: Form.Refill, onClose: () -> Unit) {
    val cur = state.settings.currency
    val edit = form.edit
    var factoryId by remember { mutableStateOf(form.factoryId ?: edit?.factoryId) }
    var qty by remember { mutableIntStateOf(edit?.qty ?: 10) }
    var costText by remember { mutableStateOf((edit?.unitCost ?: state.settings.refillCost).toPlainInput()) }
    // null = مدفوع بالكامل. الافتراضي في التعبئة الجديدة: آجل (0) كما في النسخة 2.0
    var paidInput by remember {
        mutableStateOf<String?>(
            when {
                edit == null -> "0"
                edit.paid >= edit.cost() - 0.5 -> null
                else -> edit.paid.toPlainInput()
            }
        )
    }
    var date by remember { mutableLongStateOf(edit?.date ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(edit?.note.orEmpty()) }

    val cost = costText.toDoubleOrNull() ?: 0.0
    val total = qty * cost
    val paid = (paidInput ?: total.toPlainInput()).toDoubleOrNull() ?: 0.0
    val debt = total - paid
    val factory = factoryId?.let { state.factory(it) }
    val valid = factory != null && qty > 0 && cost >= 0 && paid <= total + 0.5
    val availableEmpty = state.stockEmpty + (edit?.qty ?: 0)
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_refill)

    FormSheet(
        title = stringResource(if (edit == null) R.string.form_refill_title else R.string.form_refill_edit_title),
        onDismiss = onClose,
        confirmText = stringResource(R.string.form_refill_save),
        confirmEnabled = valid,
        headerIcon = AboIcons.Refill,
        headerTone = Tone.Primary,
        onConfirm = {
            fb.message(savedMsg)
            vm.saveRefill(
                RefillEntity(
                    id = edit?.id ?: 0, factoryId = factory!!.factory.id, date = date, qty = qty,
                    unitCost = cost, paid = paid, note = note.trim(),
                )
            )
        },
    ) {
        FactoryPicker(state, vm, factoryId) { factoryId = it }
        Stepper(stringResource(R.string.field_refill_qty), qty, { qty = it }, min = 1)
        MoneyField(stringResource(R.string.field_refill_cost), costText, { costText = it }, cur)
        SummaryBox(listOf(SummaryRow(stringResource(R.string.summary_refill_total), "${total.fmt()} $cur")))

        LabelText(stringResource(R.string.pay_method_factory))
        FlowChips {
            SelectChip(stringResource(R.string.pay_full), total > 0 && paid >= total - 0.5, { paidInput = null })
            SelectChip(stringResource(R.string.pay_credit), paid < 0.5, { paidInput = "0" })
        }
        MoneyField(
            stringResource(R.string.field_paid), paidInput ?: total.toPlainInput(), { paidInput = it }, cur,
            isError = paid > total + 0.5,
        )
        if (debt > 0.5) {
            SummaryBox(listOf(SummaryRow(stringResource(R.string.summary_factory_debt), "${debt.fmt()} $cur", Tone.Danger)))
        } else {
            SummaryBox(listOf(SummaryRow(stringResource(R.string.summary_status), stringResource(R.string.summary_paid_full), Tone.Success)))
        }
        if (qty > availableEmpty) WarnBox(stringResource(R.string.warn_low_empty, availableEmpty.fmt()))
        DateField(stringResource(R.string.date_refill), date, { date = it })
        AboField(stringResource(R.string.field_note), note, { note = it }, imeAction = ImeAction.Done)
    }
}

// ---------------------------------------------------------------- دفعة لمعمل

@Composable
fun FactoryPaySheet(state: AppState, vm: AppViewModel, form: Form.FactoryPayment, onClose: () -> Unit) {
    val cur = state.settings.currency
    val edit = form.edit
    var factoryId by remember { mutableStateOf(form.factoryId ?: edit?.factoryId) }
    var amountText by remember { mutableStateOf(edit?.amount?.toPlainInput().orEmpty()) }
    var date by remember { mutableLongStateOf(edit?.date ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(edit?.note.orEmpty()) }

    val factory = factoryId?.let { state.factory(it) }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val debt = (factory?.debt ?: 0.0) + (if (edit != null && edit.factoryId == factoryId) edit.amount else 0.0)
    val valid = factory != null && amount > 0
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_fpay)

    FormSheet(
        title = stringResource(if (edit == null) R.string.form_fpay_title else R.string.form_fpay_edit_title),
        onDismiss = onClose,
        confirmText = stringResource(R.string.form_fpay_save),
        confirmEnabled = valid,
        headerIcon = AboIcons.FactoryPayment,
        headerTone = Tone.Info,
        onConfirm = {
            fb.message(savedMsg)
            vm.saveFactoryPayment(
                FactoryPaymentEntity(id = edit?.id ?: 0, factoryId = factory!!.factory.id, date = date, amount = amount, note = note.trim())
            )
        },
    ) {
        FactoryPicker(state, vm, factoryId) { factoryId = it }
        if (factory != null) {
            SummaryBox(
                listOf(
                    SummaryRow(
                        stringResource(R.string.summary_factory_due),
                        if (isSettled(debt)) stringResource(R.string.none) else "${debt.fmt()} $cur",
                        if (debt > 0.5) Tone.Danger else Tone.Success,
                    )
                )
            )
            if (debt > 0.5) {
                FlowChips {
                    SelectChip(stringResource(R.string.chip_pay_all_due), abs(amount - debt) < 0.5, { amountText = debt.toPlainInput() })
                }
            }
        }
        MoneyField(stringResource(R.string.field_amount_paid), amountText, { amountText = it }, cur)
        if (factory != null && amount > 0) {
            val left = debt - amount
            SummaryBox(
                listOf(
                    SummaryRow(
                        stringResource(if (left >= 0) R.string.summary_due_after else R.string.summary_credit_factory_after),
                        "${abs(left).fmt()} $cur",
                        if (left > 0.5) Tone.Danger else Tone.Success,
                    )
                )
            )
        }
        DateField(stringResource(R.string.date_fpay), date, { date = it })
        AboField(stringResource(R.string.field_note), note, { note = it }, imeAction = ImeAction.Done)
    }
}

// ---------------------------------------------------------------- زبون / معمل

@Composable
fun CustomerSheet(state: AppState, vm: AppViewModel, existing: CustomerEntity?, onSaved: (Long) -> Unit, onClose: () -> Unit) {
    val cur = state.settings.currency
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var area by remember { mutableStateOf(existing?.area.orEmpty()) }
    var debtText by remember {
        mutableStateOf(if ((existing?.openingDebt ?: 0.0) != 0.0) existing!!.openingDebt.toPlainInput() else "")
    }
    var priceText by remember { mutableStateOf(existing?.customPrice?.toPlainInput().orEmpty()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_customer)

    FormSheet(
        title = stringResource(if (existing == null) R.string.form_customer_new else R.string.form_customer_edit),
        onDismiss = onClose,
        confirmText = stringResource(R.string.action_save),
        confirmEnabled = name.isNotBlank(),
        headerIcon = if (existing == null) AboIcons.CustomerAdd else AboIcons.Customer,
        headerTone = Tone.Primary,
        onConfirm = {
            val c = (existing ?: CustomerEntity(name = "")).copy(
                name = name.trim(),
                phone = phone.trim(),
                area = area.trim(),
                notes = notes.trim(),
                openingDebt = debtText.toDoubleOrNull() ?: 0.0,
                customPrice = priceText.toDoubleOrNull()?.takeIf { it > 0 },
            )
            fb.message(savedMsg)
            vm.saveCustomer(c) { id -> onSaved(id) }
        },
    ) {
        AboField(stringResource(R.string.field_customer_name), name, { name = it }, leading = AboIcons.Customer)
        AboField(stringResource(R.string.field_phone), phone, { phone = it }, keyboardType = KeyboardType.Phone, leading = AboIcons.Call)
        AboField(stringResource(R.string.field_area), area, { area = it }, leading = AboIcons.Area)
        if (state.areas.isNotEmpty()) {
            FlowChips { state.areas.forEach { a -> SelectChip(a, area.trim() == a, { area = a }) } }
        }
        MoneyField(stringResource(R.string.field_opening_debt), debtText, { debtText = it }, cur)
        MoneyField(
            stringResource(R.string.field_custom_price), priceText, { priceText = it }, cur,
            supporting = stringResource(R.string.hint_custom_price),
        )
        AboField(stringResource(R.string.field_notes), notes, { notes = it }, singleLine = false, imeAction = ImeAction.Default)
    }
}

@Composable
fun FactorySheet(state: AppState, vm: AppViewModel, existing: FactoryEntity?, onSaved: (Long) -> Unit, onClose: () -> Unit) {
    val cur = state.settings.currency
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var debtText by remember {
        mutableStateOf(if ((existing?.openingDebt ?: 0.0) != 0.0) existing!!.openingDebt.toPlainInput() else "")
    }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    val fb = LocalFeedback.current
    val savedMsg = stringResource(R.string.saved_factory)

    FormSheet(
        title = stringResource(if (existing == null) R.string.form_factory_new else R.string.form_factory_edit),
        onDismiss = onClose,
        confirmText = stringResource(R.string.action_save),
        confirmEnabled = name.isNotBlank(),
        headerIcon = AboIcons.Factory,
        headerTone = Tone.Info,
        onConfirm = {
            val f = (existing ?: FactoryEntity(name = "")).copy(
                name = name.trim(),
                phone = phone.trim(),
                notes = notes.trim(),
                openingDebt = debtText.toDoubleOrNull() ?: 0.0,
            )
            fb.message(savedMsg)
            vm.saveFactory(f) { id -> onSaved(id) }
        },
    ) {
        AboField(stringResource(R.string.field_factory_name), name, { name = it }, leading = AboIcons.Factory)
        AboField(stringResource(R.string.field_phone), phone, { phone = it }, keyboardType = KeyboardType.Phone, leading = AboIcons.Call)
        MoneyField(stringResource(R.string.field_opening_due), debtText, { debtText = it }, cur)
        AboField(stringResource(R.string.field_notes), notes, { notes = it }, singleLine = false, imeAction = ImeAction.Default)
    }
}
