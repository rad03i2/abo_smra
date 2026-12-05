package com.abosmra.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abosmra.app.R
import com.abosmra.app.domain.digitsOnly
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

/** يضيف فاصلة كل 3 أرقام داخل الحقل دون المساس بالقيمة المخزّنة (أرقام فقط) */
class ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val n = raw.length
        val sb = StringBuilder()
        for (i in 0 until n) {
            sb.append(raw[i])
            val remaining = n - 1 - i
            if (remaining > 0 && remaining % 3 == 0) sb.append(',')
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                var commas = 0
                val upto = offset.coerceAtMost(n)
                for (i in 0 until upto) {
                    val remaining = n - 1 - i
                    if (remaining > 0 && remaining % 3 == 0) commas++
                }
                return upto + commas
            }

            override fun transformedToOriginal(offset: Int): Int {
                var orig = 0
                var t = 0
                for (i in 0 until n) {
                    if (t >= offset) break
                    t++
                    orig++
                    val remaining = n - 1 - i
                    if (remaining > 0 && remaining % 3 == 0) t++
                }
                return orig.coerceAtMost(n)
            }
        }
        return TransformedText(AnnotatedString(sb.toString()), mapping)
    }
}

@Composable
private fun fieldColors() = Abo.colors.let { c ->
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = c.ink,
        unfocusedTextColor = c.ink,
        errorTextColor = c.ink,
        focusedContainerColor = c.surface,
        unfocusedContainerColor = c.surface,
        errorContainerColor = c.surface,
        focusedBorderColor = c.primary,
        unfocusedBorderColor = c.outlineStrong,
        errorBorderColor = c.danger,
        focusedLabelColor = c.primary,
        unfocusedLabelColor = c.inkSoft,
        errorLabelColor = c.danger,
        cursorColor = c.primary,
        errorCursorColor = c.danger,
        focusedPlaceholderColor = c.inkSoft,
        unfocusedPlaceholderColor = c.inkSoft,
        focusedSuffixColor = c.inkMid,
        unfocusedSuffixColor = c.inkMid,
        errorSuffixColor = c.danger,
        focusedSupportingTextColor = c.inkSoft,
        unfocusedSupportingTextColor = c.inkSoft,
        errorSupportingTextColor = c.danger,
    )
}

@Composable
fun AboField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    isError: Boolean = false,
    supporting: String? = null,
    leading: AboIcon? = null,
    placeholder: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else maxOf(2, minLines),
        isError = isError,
        textStyle = Abo.type.body,
        leadingIcon = leading?.let { { Glyph(it, null, size = 22.dp, tint = Abo.colors.inkSoft) } },
        supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
        shape = AboShapes.md,
        colors = fieldColors(),
        modifier = modifier.fillMaxWidth(),
    )
}

/** حقل مبلغ: أرقام لاتينية فقط، فواصل آلاف، عملة بجانب الرقم */
@Composable
fun MoneyField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    currency: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supporting: String? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(digitsOnly(it).take(12)) },
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        textStyle = Abo.type.amount,
        suffix = { Text(currency, style = Abo.type.bodySmall) },
        supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        visualTransformation = ThousandsTransformation(),
        shape = AboShapes.md,
        colors = fieldColors(),
        modifier = modifier.fillMaxWidth(),
    )
}

/** حقل للقراءة فقط يفتح منتقيًا عند اللمس (تاريخ، زبون…) */
@Composable
fun PickerField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leading: AboIcon? = null,
    isError: Boolean = false,
) {
    Box(modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = leading?.let { { Glyph(it, null, size = 22.dp, tint = Abo.colors.inkSoft) } },
            trailingIcon = { Glyph(AboIcons.ChevronDown, null, size = 22.dp, tint = Abo.colors.inkSoft) },
            singleLine = true,
            isError = isError,
            textStyle = Abo.type.body,
            shape = AboShapes.md,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            Modifier
                .matchParentSize()
                .clip(AboShapes.md)
                .clickable(role = Role.Button, onClick = onClick)
        )
    }
}

// ---------------------------------------------------------------- التاريخ (تقويم Material بالعربية)

/** منتقي التاريخ يعمل بتوقيت UTC: نحوّل يوم المستخدم المحلي إلى منتصف ليل UTC ذهابًا وإيابًا */
private fun localDayToUtcMillis(ms: Long): Long {
    val l = Calendar.getInstance().apply { timeInMillis = ms }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(l.get(Calendar.YEAR), l.get(Calendar.MONTH), l.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun utcMillisToLocalDay(utc: Long, keepTimeOf: Long): Long {
    val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
    return Calendar.getInstance().apply {
        timeInMillis = keepTimeOf
        set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

@Composable
fun DateField(label: String, millis: Long, onChange: (Long) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    PickerField(label, fmtDate(millis), { open = true }, modifier, leading = AboIcons.Calendar)
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = localDayToUtcMillis(millis))
        val c = Abo.colors
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onChange(utcMillisToLocalDay(it, millis)) }
                    open = false
                }) { Text(stringResource(R.string.action_done), style = Abo.type.button, color = c.primary) }
            },
            dismissButton = {
                TextButton(onClick = { open = false }) {
                    Text(stringResource(R.string.action_cancel), style = Abo.type.button, color = c.inkMid)
                }
            },
            shape = AboShapes.xl,
            colors = DatePickerDefaults.colors(containerColor = c.surface),
        ) {
            DatePicker(
                state = state,
                colors = DatePickerDefaults.colors(
                    containerColor = c.surface,
                    selectedDayContainerColor = c.primaryContainer,
                    selectedDayContentColor = c.onPrimaryContainer,
                    todayContentColor = c.primary,
                    todayDateBorderColor = c.primary,
                ),
            )
        }
    }
}

// ---------------------------------------------------------------- الرقم الصحيح بالزر + و −

/** زر ضغط مع تكرار تلقائي عند الاستمرار عليه (للزيادة السريعة) */
@Composable
private fun RepeatButton(
    icon: AboIcon,
    description: String,
    primary: Boolean,
    enabled: Boolean,
    onStep: () -> Unit,
) {
    val c = Abo.colors
    val haptic = LocalHapticFeedback.current
    val step by rememberUpdatedState(onStep)
    var held by remember { mutableStateOf(false) }
    LaunchedEffect(held, enabled) {
        if (held && enabled) {
            delay(450)
            var wait = 140L
            while (true) {
                step()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(wait)
                if (wait > 50) wait -= 15
            }
        }
    }
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                when {
                    !enabled -> c.surfaceAlt
                    primary -> c.primaryContainer
                    else -> c.surfaceAlt
                }
            )
            .semantics { role = Role.Button; contentDescription = description }
            .pointerInput(enabled) {
                detectTapGestures(
                    onPress = {
                        if (enabled) {
                            held = true
                            tryAwaitRelease()
                            held = false
                        }
                    },
                    onTap = {
                        if (enabled) {
                            step()
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(
            icon, null, size = 24.dp,
            tint = when {
                !enabled -> c.inkFaint
                primary -> c.onPrimaryContainer
                else -> c.inkMid
            },
        )
    }
}

@Composable
fun Stepper(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 9999,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    Row(
        modifier
            .fillMaxWidth()
            .clip(AboShapes.md)
            .background(c.surfaceAlt)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = Abo.type.titleSmall, color = c.ink)
        RepeatButton(AboIcons.Minus, stringResource(R.string.cd_decrease), primary = false, enabled = value > min) {
            onChange((value - 1).coerceAtLeast(min))
        }
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                if (reduce) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else {
                    val up = targetState > initialState
                    (slideInVertically(tween(AboMotion.SHORT)) { if (up) it / 2 else -it / 2 } + fadeIn(tween(AboMotion.SHORT))) togetherWith
                        (slideOutVertically(tween(AboMotion.SHORT)) { if (up) -it / 2 else it / 2 } + fadeOut(tween(AboMotion.SHORT))) using
                        SizeTransform(clip = false)
                }
            },
            modifier = Modifier.widthIn(min = 64.dp),
            contentAlignment = Alignment.Center,
            label = "stepper",
        ) { v ->
            // بدون fillMaxWidth: وإلا أخذ الرقم كل العرض المتبقي وانضغط النص (العنوان) إلى عرض صفر
            Text(
                "\u2066${v.fmt()}\u2069",
                style = Abo.type.amountLarge,
                color = c.navy,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        RepeatButton(AboIcons.Add, stringResource(R.string.cd_increase), primary = true, enabled = value < max) {
            onChange((value + 1).coerceAtMost(max))
        }
    }
}

// ---------------------------------------------------------------- الشرائح (Chips)

@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, icon: AboIcon? = null) {
    val c = Abo.colors
    val bg = if (selected) c.primaryContainer else c.surface
    val fg = if (selected) c.onPrimaryContainer else c.inkMid
    Row(
        modifier
            .heightIn(min = 40.dp)
            .clip(AboShapes.pill)
            .background(bg)
            .border(1.dp, if (selected) c.primaryContainer else c.outlineStrong, AboShapes.pill)
            .bounceClick(role = Role.RadioButton, scaleDown = 0.95f, onClick = onClick)
            .semantics { role = Role.RadioButton }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) Glyph(icon, null, size = 18.dp, tint = fg)
        Text(text, style = Abo.type.label, color = fg, maxLines = 1)
    }
}

/** شريحة تفتح قائمة خيارات (ترتيب، منطقة…): نص الخيار الحالي مع سهم */
@Composable
fun MenuChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: AboIcon? = null, active: Boolean = false) {
    val c = Abo.colors
    val bg = if (active) c.primarySoft else c.surface
    val fg = if (active) c.onPrimarySoft else c.inkMid
    Row(
        modifier
            .heightIn(min = 40.dp)
            .clip(AboShapes.pill)
            .background(bg)
            .border(1.dp, if (active) c.primary.copy(alpha = 0.35f) else c.outlineStrong, AboShapes.pill)
            .bounceClick(role = Role.Button, scaleDown = 0.96f, onClick = onClick)
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) Glyph(icon, null, size = 18.dp, tint = fg)
        Text(text, Modifier.widthIn(max = 200.dp), style = Abo.type.label, color = fg, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Glyph(AboIcons.ChevronDown, null, size = 18.dp, tint = fg)
    }
}

/** صف شرائح يُمرَّر أفقيًا */
@Composable
fun ChipRow(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(0.dp), content: @Composable () -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/** حقل البحث في رأس الشاشة (فوق الخلفية الزرقاء) */
@Composable
fun SearchBox(query: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val c = Abo.colors
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(AboShapes.md)
            .background(c.surface)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Glyph(AboIcons.Search, null, size = 22.dp, tint = c.inkSoft)
        androidx.compose.foundation.text.BasicTextField(
            value = query,
            onValueChange = onChange,
            modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            singleLine = true,
            textStyle = Abo.type.body.copy(color = c.ink),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(c.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) Text(placeholder, style = Abo.type.body, color = c.inkSoft, maxLines = 1)
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onChange("") }
                    .semantics { contentDescription = "" },
                contentAlignment = Alignment.Center,
            ) { Glyph(AboIcons.Close, stringResource(R.string.cd_clear), size = 18.dp, tint = c.inkMid) }
        }
    }
}
