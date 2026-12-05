package com.abosmra.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abosmra.app.AppViewModel
import com.abosmra.app.BuildConfig
import com.abosmra.app.ImportResult
import com.abosmra.app.R
import com.abosmra.app.data.BackupException
import com.abosmra.app.data.Settings
import com.abosmra.app.data.ThemeMode
import com.abosmra.app.data.UiPrefs
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.DAY_MS
import com.abosmra.app.domain.ReminderFields
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.AboField
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.ConfirmDialog
import com.abosmra.app.ui.components.IconBadge
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.MoneyField
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.SelectChip
import com.abosmra.app.ui.components.Stepper
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.forms.FlowChips
import com.abosmra.app.ui.forms.toPlainInput
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.items
import com.abosmra.app.ui.res
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.update.UpdateController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val FONT_SCALES = listOf(0.9f to R.string.font_small, 1f to R.string.font_normal, 1.15f to R.string.font_large, 1.3f to R.string.font_xlarge)

@Composable
fun SettingsScreen(
    state: AppState,
    vm: AppViewModel,
    ui: UiPrefs,
    update: UpdateController,
    onOpenTrash: () -> Unit,
    onOpenGallery: () -> Unit,
) {
    val c = Abo.colors
    val ctx = LocalContext.current
    val r = res()
    val scope = rememberCoroutineScope()
    val fb = LocalFeedback.current
    val s = state.settings
    val trash by vm.trash.collectAsStateWithLifecycle()
    val defaultTemplate = stringResource(R.string.reminder_default_template)

    var salePrice by remember(s) { mutableStateOf(s.salePrice.toPlainInput()) }
    var refillCost by remember(s) { mutableStateOf(s.refillCost.toPlainInput()) }
    var openingFull by remember(s) { mutableIntStateOf(s.openingFull) }
    var openingEmpty by remember(s) { mutableIntStateOf(s.openingEmpty) }
    var currency by remember(s) { mutableStateOf(s.currency) }
    var lowStock by remember(s) { mutableIntStateOf(s.lowStockThreshold) }
    var template by remember(s, defaultTemplate) { mutableStateOf(s.reminderTemplate.ifBlank { defaultTemplate }) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var showPinSetup by remember { mutableStateOf(false) }
    var confirmDisableLock by remember { mutableStateOf(false) }
    val bioAvailable = remember { canUseBiometric(ctx) }

    val savedMsg = stringResource(R.string.set_saved)
    val backupOk = stringResource(R.string.backup_saved)
    val backupFail = stringResource(R.string.backup_failed)
    val restoreOk = stringResource(R.string.restore_ok)
    val restoreInvalid = stringResource(R.string.restore_invalid)
    val restoreNot = stringResource(R.string.restore_not_abosmra)
    val restoreNewer = stringResource(R.string.restore_newer)
    val restoreCorrupt = stringResource(R.string.restore_corrupt)
    val lockOffMsg = stringResource(R.string.lock_disabled_toast)

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val ok = runCatching {
                    val text = vm.exportJson()
                    withContext(Dispatchers.IO) {
                        ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                            ?: error("no stream")
                    }
                }.isSuccess
                if (ok) vm.markBackedUp()
                fb.message(if (ok) backupOk else backupFail)
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) pendingImport = uri
    }
    val saveBackup = {
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        exportLauncher.launch("${ctx.getString(R.string.backup_file_prefix)}-$stamp.json")
    }

    pendingImport?.let { uri ->
        ConfirmDialog(
            title = stringResource(R.string.restore_title),
            text = stringResource(R.string.restore_text),
            confirmText = stringResource(R.string.action_restore),
            destructive = true,
            onConfirm = {
                pendingImport = null
                scope.launch {
                    val text = runCatching {
                        withContext(Dispatchers.IO) {
                            ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                        }
                    }.getOrNull()
                    val msg = if (text == null) restoreInvalid else when (val res = vm.importJson(text)) {
                        ImportResult.Success -> restoreOk
                        is ImportResult.Failure -> when (res.reason) {
                            BackupException.Reason.NOT_ABOSMRA -> restoreNot
                            BackupException.Reason.NEWER_VERSION -> restoreNewer
                            BackupException.Reason.CORRUPT -> restoreCorrupt
                        }
                    }
                    fb.message(msg)
                }
            },
            onDismiss = { pendingImport = null },
        )
    }
    if (showPinSetup) PinSetupSheet(vm) { showPinSetup = false }
    if (confirmDisableLock) {
        ConfirmDialog(
            title = stringResource(R.string.lock_disable_title),
            text = stringResource(R.string.lock_disable_text),
            confirmText = stringResource(R.string.lock_disable_confirm),
            onConfirm = {
                confirmDisableLock = false
                vm.prefs.disableLock()
                fb.message(lockOffMsg)
            },
            onDismiss = { confirmDisableLock = false },
        )
    }

    Column(Modifier.fillMaxSize().background(c.page).verticalScroll(rememberScrollState())) {
        ScreenHeader(stringResource(R.string.settings_title), subtitle = stringResource(R.string.settings_subtitle))

        Column(Modifier.padding(horizontal = 16.dp)) {
            // ------------------------------------------------ الأسعار
            SectionHeader(stringResource(R.string.set_prices))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MoneyField(stringResource(R.string.set_sale_price), salePrice, { salePrice = it }, currency)
                    MoneyField(stringResource(R.string.set_refill_cost), refillCost, { refillCost = it }, currency)
                    AboField(stringResource(R.string.set_currency), currency, { currency = it.take(8) })
                }
            }

            // ------------------------------------------------ المخزون الافتتاحي
            SectionHeader(stringResource(R.string.set_opening))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.set_opening_hint), style = Abo.type.bodySmall, color = c.inkMid)
                    Stepper(stringResource(R.string.set_opening_full), openingFull, { openingFull = it })
                    Stepper(stringResource(R.string.set_opening_empty), openingEmpty, { openingEmpty = it })
                }
            }

            // ------------------------------------------------ تنبيه المخزون
            SectionHeader(stringResource(R.string.set_low_stock))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.set_low_stock_hint), style = Abo.type.bodySmall, color = c.inkMid)
                    Stepper(stringResource(R.string.set_low_stock_field), lowStock, { lowStock = it })
                }
            }

            // ------------------------------------------------ رسالة التذكير
            SectionHeader(stringResource(R.string.set_reminder))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.set_reminder_hint, ReminderFields.all.joinToString("  ")),
                        style = Abo.type.bodySmall, color = c.inkMid,
                    )
                    AboField(
                        stringResource(R.string.set_reminder_field), template, { template = it },
                        singleLine = false, minLines = 3, imeAction = androidx.compose.ui.text.input.ImeAction.Default,
                    )
                    AboButton(
                        stringResource(R.string.set_reminder_reset), { template = defaultTemplate },
                        kind = ButtonKind.Ghost, size = ButtonSize.Small,
                    )
                }
            }

            VSpace(16.dp)
            AboButton(
                stringResource(R.string.set_save),
                {
                    vm.saveSettings(
                        Settings(
                            salePrice = salePrice.toDoubleOrNull() ?: s.salePrice,
                            refillCost = refillCost.toDoubleOrNull() ?: s.refillCost,
                            openingFull = openingFull,
                            openingEmpty = openingEmpty,
                            currency = currency.trim().ifBlank { Settings().currency },
                            lowStockThreshold = lowStock,
                            reminderTemplate = if (template.trim() == defaultTemplate.trim() || template.isBlank()) "" else template.trim(),
                        )
                    )
                    fb.message(savedMsg)
                },
                Modifier.fillMaxWidth(), kind = ButtonKind.Flame, icon = AboIcons.Check,
            )

            // ------------------------------------------------ المظهر
            SectionHeader(stringResource(R.string.set_appearance))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.set_theme), style = Abo.type.label, color = c.inkMid)
                    FlowChips {
                        SelectChip(stringResource(R.string.theme_system), ui.themeMode == ThemeMode.SYSTEM, { vm.setTheme(ThemeMode.SYSTEM) }, icon = AboIcons.ThemeAuto)
                        SelectChip(stringResource(R.string.theme_light), ui.themeMode == ThemeMode.LIGHT, { vm.setTheme(ThemeMode.LIGHT) }, icon = AboIcons.Sun)
                        SelectChip(stringResource(R.string.theme_dark), ui.themeMode == ThemeMode.DARK, { vm.setTheme(ThemeMode.DARK) }, icon = AboIcons.Moon)
                    }
                    AboDivider()
                    Text(stringResource(R.string.set_font), style = Abo.type.label, color = c.inkMid)
                    FlowChips {
                        FONT_SCALES.forEach { (scale, label) ->
                            SelectChip(stringResource(label), kotlin.math.abs(ui.fontScale - scale) < 0.01f, { vm.prefs.setFontScale(scale) })
                        }
                    }
                    AboDivider()
                    SwitchRow(
                        stringResource(R.string.set_reduce_motion), stringResource(R.string.set_reduce_motion_hint),
                        ui.reduceMotion, { vm.prefs.setReduceMotion(it) },
                    )
                }
            }

            // ------------------------------------------------ الأمان
            SectionHeader(stringResource(R.string.set_security))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SwitchRow(
                        stringResource(R.string.set_lock), stringResource(R.string.set_lock_hint), ui.lockEnabled,
                        { on -> if (on) showPinSetup = true else confirmDisableLock = true },
                        icon = AboIcons.Lock,
                    )
                    if (ui.lockEnabled) {
                        AboDivider()
                        NavRow(AboIcons.Edit, stringResource(R.string.set_lock_change), null) { showPinSetup = true }
                        if (bioAvailable) {
                            AboDivider()
                            SwitchRow(
                                stringResource(R.string.set_biometric), stringResource(R.string.set_biometric_hint),
                                ui.biometricEnabled, { vm.prefs.setBiometric(it) }, icon = AboIcons.Fingerprint,
                            )
                        }
                    }
                    AboDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Glyph(AboIcons.Info, null, size = 20.dp, tint = c.inkSoft)
                        Text(stringResource(R.string.set_privacy_note), style = Abo.type.bodySmall, color = c.inkMid)
                    }
                }
            }

            // ------------------------------------------------ النسخ الاحتياطي
            SectionHeader(stringResource(R.string.set_backup))
            AboCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.set_backup_hint), style = Abo.type.bodySmall, color = c.inkMid)
                    Text(
                        if (ui.lastBackupAt == 0L) stringResource(R.string.set_backup_never)
                        else stringResource(R.string.set_backup_last, fmtDate(ui.lastBackupAt)),
                        style = Abo.type.label, color = if (ui.lastBackupAt == 0L) c.warning else c.success,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AboButton(
                            stringResource(R.string.set_backup_save), saveBackup,
                            Modifier.weight(1f), kind = ButtonKind.Primary, size = ButtonSize.Medium, icon = AboIcons.Export,
                        )
                        AboButton(
                            stringResource(R.string.set_backup_restore),
                            { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            Modifier.weight(1f), kind = ButtonKind.Outline, size = ButtonSize.Medium, icon = AboIcons.Import,
                        )
                    }
                }
            }

            // ------------------------------------------------ البيانات
            SectionHeader(stringResource(R.string.set_data))
            AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                val count = trashTopCount(trash)
                NavRow(
                    AboIcons.RestoreTrash, stringResource(R.string.set_trash),
                    if (count == 0) stringResource(R.string.set_trash_hint) else r.items(count),
                    onOpenTrash,
                )
            }

            // ------------------------------------------------ تحديث التطبيق
            SectionHeader(stringResource(R.string.upd_section))
            UpdateSection(
                update,
                showBackupTip = ui.lastBackupAt == 0L || System.currentTimeMillis() - ui.lastBackupAt > DAY_MS,
                onBackup = saveBackup,
            )

            // ------------------------------------------------ حول
            SectionHeader(stringResource(R.string.set_about))
            AboCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(AboIcons.Logo, Tone.Primary, size = 48.dp, iconSize = 30.dp, shape = AboShapes.md)
                    Column {
                        Text(stringResource(R.string.app_name), style = Abo.type.title, color = c.ink)
                        Text(stringResource(R.string.about_line, BuildConfig.VERSION_NAME), style = Abo.type.bodySmall, color = c.inkMid)
                    }
                }
                AboDivider(inset = 16.dp)
                NavRow(AboIcons.Palette, stringResource(R.string.set_gallery), stringResource(R.string.set_gallery_hint), onOpenGallery)
            }
            VSpace(28.dp)
        }
    }
}

// ---------------------------------------------------------------- عناصر الإعدادات

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit, icon: AboIcon? = null) {
    val c = Abo.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(AboShapes.sm)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) IconBadge(icon, Tone.Primary, size = 40.dp, iconSize = 22.dp, shape = AboShapes.sm)
        Column(Modifier.weight(1f)) {
            Text(title, style = Abo.type.bodyStrong, color = c.ink)
            if (subtitle != null) Text(subtitle, style = Abo.type.bodySmall, color = c.inkMid)
        }
        Switch(
            checked = checked, onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                checkedTrackColor = c.primary,
                checkedBorderColor = c.primary,
                uncheckedThumbColor = c.inkSoft,
                uncheckedTrackColor = c.surfaceAlt,
                uncheckedBorderColor = c.outlineStrong,
            ),
        )
    }
}

@Composable
private fun NavRow(icon: AboIcon, title: String, subtitle: String?, onClick: () -> Unit) {
    val c = Abo.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .bounceClick(scaleDown = 0.99f, label = title, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconBadge(icon, Tone.Primary, size = 40.dp, iconSize = 22.dp, shape = AboShapes.sm)
        Column(Modifier.weight(1f)) {
            Text(title, style = Abo.type.bodyStrong, color = c.ink)
            if (subtitle != null) Text(subtitle, style = Abo.type.bodySmall, color = c.inkMid)
        }
        Glyph(AboIcons.ChevronEnd, null, size = 22.dp, tint = c.inkSoft)
    }
}
