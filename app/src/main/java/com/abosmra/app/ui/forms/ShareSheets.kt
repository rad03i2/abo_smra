package com.abosmra.app.ui.forms

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.DaySummary
import com.abosmra.app.domain.daySummary
import com.abosmra.app.domain.fillReminder
import com.abosmra.app.domain.fmtDay
import com.abosmra.app.domain.money
import com.abosmra.app.domain.normalizeIraqMobile
import com.abosmra.app.share.Contact
import com.abosmra.app.share.StatementData
import com.abosmra.app.share.StatementRenderer
import com.abosmra.app.share.Statements
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.AboField
import com.abosmra.app.ui.components.Avatar
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.InfoRow
import com.abosmra.app.ui.components.InfoSheet
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.SkeletonBlock
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.operations
import com.abosmra.app.ui.cylinders
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------------------------------------------------------------- إقفال اليوم

@Composable
fun DayCloseSheet(state: AppState, vm: AppViewModel, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val c = Abo.colors
    val fb = LocalFeedback.current
    val cur = state.settings.currency
    val now = remember { System.currentTimeMillis() }
    val d = remember(state) { daySummary(state, now) }
    val closedMsg = stringResource(R.string.day_closed_toast)
    val shareTitle = stringResource(R.string.day_share_title, fmtDay(now))

    InfoSheet(title = stringResource(R.string.day_title), onDismiss = onClose) { ctl ->
        Text(fmtDay(now), style = Abo.type.body, color = c.inkMid)
        if (d.isEmpty) {
            EmptyState(
                AboIllustrations.DayDone,
                stringResource(R.string.day_empty_title),
                stringResource(R.string.day_empty_body),
                illustrationSize = 140.dp,
            )
        } else {
            AboCard(padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp), elevated = false) {
                val r = ctx.resources
                InfoRow(
                    stringResource(R.string.day_sales),
                    stringResource(R.string.day_sales_value, r.operations(d.salesCount), r.cylinders(d.qtySold)),
                )
                InfoRow(stringResource(R.string.day_revenue), money(d.revenue, cur))
                AboDivider()
                InfoRow(stringResource(R.string.day_cash_at_sale), money(d.cashAtSale, cur), valueColor = c.success)
                InfoRow(stringResource(R.string.day_payments_in), money(d.paymentsIn, cur), valueColor = c.success)
                InfoRow(stringResource(R.string.day_collected), money(d.collected, cur), valueColor = c.success)
                InfoRow(stringResource(R.string.day_new_debt), money(d.newDebt, cur), valueColor = if (d.newDebt > 0.5) c.danger else c.ink)
                AboDivider()
                InfoRow(stringResource(R.string.day_refills), r.cylinders(d.qtyRefilled))
                InfoRow(stringResource(R.string.day_refill_cost), money(d.refillCost, cur))
                InfoRow(stringResource(R.string.day_paid_factories), money(d.paidToFactories, cur))
            }
            SummaryBox(listOf(SummaryRow(stringResource(R.string.day_net_cash), money(d.netCash, cur), if (d.netCash >= 0) Tone.Success else Tone.Danger)))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AboButton(
                    stringResource(R.string.action_share),
                    { Contact.shareText(ctx, shareTitle, dayText(ctx, d, cur)) },
                    Modifier.weight(1f), kind = ButtonKind.Tonal, icon = AboIcons.Share, size = ButtonSize.Medium,
                )
                AboButton(
                    stringResource(R.string.day_close_action),
                    {
                        vm.prefs.setDayClosed(d.dayStart)
                        fb.message(closedMsg)
                        ctl.close()
                    },
                    Modifier.weight(1f), kind = ButtonKind.Flame, icon = AboIcons.DayClose, size = ButtonSize.Medium,
                )
            }
        }
    }
}

private fun dayText(ctx: android.content.Context, d: DaySummary, cur: String): String {
    val r = ctx.resources
    return r.getString(
        R.string.day_share_text,
        fmtDay(d.dayStart),
        r.getString(R.string.day_sales_value, r.operations(d.salesCount), r.cylinders(d.qtySold)),
        money(d.revenue, cur),
        money(d.collected, cur),
        money(d.newDebt, cur),
        money(d.paidToFactories, cur),
        money(d.netCash, cur),
    )
}

// ---------------------------------------------------------------- تذكير بالدين (واتساب / رسالة)

@Composable
fun ReminderSheet(state: AppState, vm: AppViewModel, customerId: Long, onClose: () -> Unit) {
    val s = state.customer(customerId)
    if (s == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val ctx = LocalContext.current
    val c = Abo.colors
    val cur = state.settings.currency
    val template = state.settings.reminderTemplate.ifBlank { stringResource(R.string.reminder_default_template) }
    val now = remember { System.currentTimeMillis() }
    var text by remember { mutableStateOf(fillReminder(template, s.customer.name, s.debt, cur, now)) }
    var error by remember { mutableStateOf<String?>(null) }
    val noPhone = stringResource(R.string.reminder_no_phone)
    val badNumber = stringResource(R.string.reminder_bad_number)
    val noApp = stringResource(R.string.reminder_no_app)
    val phone = s.customer.phone.trim()

    InfoSheet(title = stringResource(R.string.reminder_title), onDismiss = onClose) { ctl ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Avatar(s.customer.name, size = 48.dp)
            Column(Modifier.weight(1f)) {
                Text(s.customer.name, style = Abo.type.title, color = c.ink, maxLines = 1)
                Text(
                    phone.ifBlank { stringResource(R.string.reminder_no_phone) },
                    style = Abo.type.bodySmall, color = if (phone.isBlank()) c.warning else c.inkSoft, maxLines = 1,
                )
            }
        }
        if (s.debt > 0.5) {
            SummaryBox(listOf(SummaryRow(stringResource(R.string.balance_debt), money(s.debt, cur), Tone.Danger)))
        } else {
            InlineBanner(stringResource(R.string.reminder_no_debt), Tone.Info, AboIcons.Info)
        }
        AboField(
            stringResource(R.string.reminder_message), text, { text = it; error = null },
            singleLine = false, minLines = 4, imeAction = androidx.compose.ui.text.input.ImeAction.Default,
        )
        error?.let { InlineBanner(it, Tone.Warning, AboIcons.Warning) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AboButton(
                stringResource(R.string.reminder_whatsapp),
                {
                    error = when {
                        phone.isBlank() -> noPhone
                        normalizeIraqMobile(phone) == null -> badNumber
                        !Contact.whatsapp(ctx, phone, text) -> noApp
                        else -> null
                    }
                },
                Modifier.weight(1f), kind = ButtonKind.Flame, icon = AboIcons.Whatsapp, size = ButtonSize.Medium,
            )
            AboButton(
                stringResource(R.string.reminder_sms),
                {
                    error = when {
                        phone.isBlank() -> noPhone
                        !Contact.sms(ctx, phone, text) -> noApp
                        else -> null
                    }
                },
                Modifier.weight(1f), kind = ButtonKind.Tonal, icon = AboIcons.Message, size = ButtonSize.Medium,
            )
        }
    }
}

// ---------------------------------------------------------------- مشاركة كشف الحساب (صورة / PDF / نص)

@Composable
fun StatementSheet(state: AppState, customerId: Long, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val c = Abo.colors
    val data: StatementData? = remember(state, customerId) { Statements.build(ctx.resources, state, customerId) }
    if (data == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val failed = stringResource(R.string.statement_failed)
    val title = stringResource(R.string.statement_share_title)

    LaunchedEffect(data) {
        preview = withContext(Dispatchers.Default) {
            runCatching { StatementRenderer.renderBitmap(ctx, data, scale = 0.45f).asImageBitmap() }.getOrNull()
        }
    }

    fun share(kind: String, mime: String, make: () -> java.io.File) {
        if (busy != null) return
        busy = kind
        error = null
        scope.launch {
            val file = withContext(Dispatchers.IO) { runCatching(make).getOrNull() }
            busy = null
            if (file == null || !Contact.shareFile(ctx, file, mime, title)) error = failed
        }
    }

    InfoSheet(title = stringResource(R.string.statement_share_title), onDismiss = onClose) { _ ->
        Box(
            Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(AboShapes.md)
                .background(c.surfaceAlt)
                .border(1.dp, c.outline, AboShapes.md),
            contentAlignment = Alignment.TopCenter,
        ) {
            val img = preview
            if (img == null) {
                SkeletonBlock(Modifier.fillMaxWidth().height(300.dp), AboShapes.md)
            } else {
                Image(
                    img, null,
                    Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                    alignment = Alignment.TopCenter,
                )
            }
        }
        error?.let { InlineBanner(it, Tone.Warning, AboIcons.Warning) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AboButton(
                stringResource(R.string.statement_as_image),
                { share("png", "image/png") { StatementRenderer.writePng(ctx, data) } },
                Modifier.weight(1f), kind = ButtonKind.Flame, icon = AboIcons.Image, size = ButtonSize.Medium,
                loading = busy == "png", enabled = busy == null,
            )
            AboButton(
                stringResource(R.string.statement_as_pdf),
                { share("pdf", "application/pdf") { StatementRenderer.writePdf(ctx, data) } },
                Modifier.weight(1f), kind = ButtonKind.Primary, icon = AboIcons.Document, size = ButtonSize.Medium,
                loading = busy == "pdf", enabled = busy == null,
            )
            AboButton(
                stringResource(R.string.statement_as_text),
                { Contact.shareText(ctx, title, data.plainText) },
                Modifier.weight(1f), kind = ButtonKind.Tonal, icon = AboIcons.Note, size = ButtonSize.Medium,
                enabled = busy == null,
            )
        }
    }
}
