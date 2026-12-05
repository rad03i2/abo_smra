package com.abosmra.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abosmra.app.BuildConfig
import com.abosmra.app.R
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.AboDivider
import com.abosmra.app.ui.components.AboProgressBar
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.IconBadge
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.LocalReduceMotion
import com.abosmra.app.update.ApkInstaller
import com.abosmra.app.update.UpdateController
import com.abosmra.app.update.UpdateError
import com.abosmra.app.update.UpdateState
import java.util.Locale

/** بطاقة «تحديث التطبيق» في الإعدادات: تربط [UpdateController] بالواجهة وبنظام التثبيت. */
@Composable
fun UpdateSection(update: UpdateController, showBackupTip: Boolean, onBackup: () -> Unit) {
    val ctx = LocalContext.current
    val fb = LocalFeedback.current
    val state by update.state.collectAsStateWithLifecycle()
    val canInstall = rememberCanInstallPackages()
    val installFailed = stringResource(R.string.upd_install_failed)
    val settingsFailed = stringResource(R.string.upd_settings_failed)
    UpdateCard(
        state = state,
        currentVersion = BuildConfig.VERSION_NAME,
        canInstall = canInstall,
        showBackupTip = showBackupTip,
        onCheck = update::check,
        onDownload = update::download,
        onCancel = update::cancel,
        onInstall = { (state as? UpdateState.Ready)?.let { if (!ApkInstaller.install(ctx, it.file)) fb.message(installFailed) } },
        onAllowInstall = { if (!ApkInstaller.openAllowSettings(ctx)) fb.message(settingsFailed) },
        onBackup = onBackup,
    )
}

/** هل سمح المستخدم للتطبيق بتثبيت التطبيقات؟ يُعاد الفحص كلما عاد المستخدم من إعدادات الهاتف. */
@Composable
private fun rememberCanInstallPackages(): Boolean {
    val ctx = LocalContext.current
    var can by remember { mutableStateOf(ApkInstaller.canInstall(ctx)) }
    LifecycleResumeEffect(Unit) {
        can = ApkInstaller.canInstall(ctx)
        onPauseOrDispose { }
    }
    return can
}

/** البطاقة نفسها بلا أي اعتماد على الشبكة أو النظام (تُستعمل مباشرة في لقطات الشاشة) */
@Composable
fun UpdateCard(
    state: UpdateState,
    currentVersion: String,
    canInstall: Boolean,
    showBackupTip: Boolean,
    onCheck: () -> Unit,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onInstall: () -> Unit,
    onAllowInstall: () -> Unit,
    onBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    AboCard(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().then(if (reduce) Modifier else Modifier.animateContentSize()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state) {
                UpdateState.Idle -> {
                    Header(AboIcons.Update, Tone.Primary, stringResource(R.string.upd_idle_title, currentVersion), stringResource(R.string.upd_idle_hint))
                    AboButton(
                        stringResource(R.string.upd_check), onCheck, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Primary, size = ButtonSize.Medium, icon = AboIcons.Update,
                    )
                }

                UpdateState.Checking -> {
                    Header(AboIcons.Update, Tone.Primary, stringResource(R.string.upd_checking_title), stringResource(R.string.upd_checking_hint))
                    AboProgressBar(null)
                    AboButton(
                        stringResource(R.string.upd_cancel), onCancel, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Ghost, size = ButtonSize.Small,
                    )
                }

                UpdateState.UpToDate -> {
                    Header(AboIcons.Success, Tone.Success, stringResource(R.string.upd_latest_title), stringResource(R.string.upd_latest_hint, currentVersion))
                    AboButton(
                        stringResource(R.string.upd_check_again), onCheck, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Outline, size = ButtonSize.Medium, icon = AboIcons.Update,
                    )
                }

                is UpdateState.Available -> {
                    val size = state.release.sizeBytes
                    Header(
                        AboIcons.Update, Tone.Flame,
                        stringResource(R.string.upd_available_title, state.release.displayVersion),
                        if (size != null) stringResource(R.string.upd_available_hint_size, currentVersion, megabytes(size))
                        else stringResource(R.string.upd_available_hint, currentVersion),
                    )
                    if (state.release.notes.isNotBlank()) Notes(state.release.notes)
                    if (showBackupTip) BackupTip(onBackup)
                    AboButton(
                        stringResource(R.string.upd_download), onDownload, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Flame, size = ButtonSize.Medium, icon = AboIcons.Import,
                    )
                }

                is UpdateState.Downloading -> {
                    val progressText = if (state.total > 0) {
                        stringResource(R.string.upd_progress, megabytes(state.done), megabytes(state.total))
                    } else {
                        stringResource(R.string.upd_progress_unknown, megabytes(state.done))
                    }
                    Header(AboIcons.Update, Tone.Primary, stringResource(R.string.upd_downloading_title, state.release.displayVersion), progressText)
                    AboProgressBar(
                        if (state.total > 0) (state.done.toFloat() / state.total).coerceIn(0f, 1f) else null,
                        description = stringResource(R.string.upd_progress_a11y),
                    )
                    Text(stringResource(R.string.upd_keep_open), style = Abo.type.bodySmall, color = c.inkMid)
                    AboButton(
                        stringResource(R.string.upd_cancel), onCancel, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Outline, size = ButtonSize.Medium,
                    )
                }

                is UpdateState.Ready -> {
                    Header(AboIcons.Success, Tone.Success, stringResource(R.string.upd_ready_title, state.release.displayVersion), stringResource(R.string.upd_ready_hint))
                    if (!canInstall) InlineBanner(stringResource(R.string.upd_allow_text), Tone.Warning, AboIcons.Warning)
                    if (showBackupTip) BackupTip(onBackup)
                    if (canInstall) {
                        AboButton(
                            stringResource(R.string.upd_install), onInstall, Modifier.fillMaxWidth(),
                            kind = ButtonKind.Flame, size = ButtonSize.Medium, icon = AboIcons.Update,
                        )
                    } else {
                        AboButton(
                            stringResource(R.string.upd_allow_open), onAllowInstall, Modifier.fillMaxWidth(),
                            kind = ButtonKind.Primary, size = ButtonSize.Medium, icon = AboIcons.Settings,
                        )
                    }
                    AboButton(
                        stringResource(R.string.upd_cancel), onCancel, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Ghost, size = ButtonSize.Small,
                    )
                }

                is UpdateState.Failed -> {
                    Header(AboIcons.Warning, Tone.Danger, stringResource(R.string.upd_failed_title), stringResource(state.error.messageRes()))
                    AboButton(
                        stringResource(R.string.upd_retry), if (state.release != null) onDownload else onCheck, Modifier.fillMaxWidth(),
                        kind = ButtonKind.Primary, size = ButtonSize.Medium, icon = AboIcons.Update,
                    )
                }
            }

            AboDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Glyph(AboIcons.Info, null, Modifier.padding(top = 1.dp), size = 18.dp, tint = c.inkSoft)
                Text(stringResource(R.string.upd_privacy), style = Abo.type.bodySmall, color = c.inkMid)
            }
        }
    }
}

@Composable
private fun Header(icon: AboIcon, tone: Tone, title: String, subtitle: String?) {
    val c = Abo.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconBadge(icon, tone, size = 44.dp, iconSize = 26.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = Abo.type.titleSmall, color = c.ink)
            if (subtitle != null) Text(subtitle, style = Abo.type.bodySmall, color = c.inkMid)
        }
    }
}

@Composable
private fun Notes(notes: String) {
    val c = Abo.colors
    Column(
        Modifier.fillMaxWidth().clip(AboShapes.md).background(c.surfaceAlt).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(stringResource(R.string.upd_notes_title), style = Abo.type.label, color = c.inkMid)
        Text(notes, style = Abo.type.bodySmall, color = c.ink, maxLines = 12, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BackupTip(onBackup: () -> Unit) {
    InlineBanner(
        stringResource(R.string.upd_backup_tip), Tone.Info, AboIcons.Backup,
        actionText = stringResource(R.string.upd_backup_action), onAction = onBackup,
    )
}

private fun UpdateError.messageRes(): Int = when (this) {
    UpdateError.NETWORK -> R.string.upd_err_network
    UpdateError.SERVER -> R.string.upd_err_server
    UpdateError.NO_RELEASE -> R.string.upd_err_none
    UpdateError.BAD_FILE -> R.string.upd_err_file
    UpdateError.WRONG_APP -> R.string.upd_err_wrong
    UpdateError.STORAGE -> R.string.upd_err_storage
    UpdateError.BLOCKED -> R.string.upd_err_blocked
    UpdateError.UNKNOWN -> R.string.upd_err_unknown
}

/** حجم بالميغابايت بخانة عشرية واحدة وأرقام لاتينية: 12.4 */
internal fun megabytes(bytes: Long): String = String.format(Locale.US, "%.1f", bytes / 1_048_576.0)
