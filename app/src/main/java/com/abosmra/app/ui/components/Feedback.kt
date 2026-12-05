package com.abosmra.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abosmra.app.R
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** رسائل سفلية: عادية أو مع زر «تراجع» */
class Feedback(
    val host: SnackbarHostState,
    private val scope: CoroutineScope,
    private val haptic: HapticFeedback,
) {
    fun message(text: String) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            host.showSnackbar(text, duration = SnackbarDuration.Short)
        }
    }

    /** يعرض رسالة حذف مع «تراجع»؛ يُنفَّذ [onUndo] إن ضغط المستخدم الزر */
    fun undo(text: String, actionLabel: String, onUndo: () -> Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            host.currentSnackbarData?.dismiss()
            val r = host.showSnackbar(text, actionLabel, withDismissAction = false, duration = SnackbarDuration.Long)
            if (r == SnackbarResult.ActionPerformed) onUndo()
        }
    }
}

val LocalFeedback = staticCompositionLocalOf<Feedback> { error("Feedback not provided") }

@Composable
fun AboSnackbar(data: SnackbarData) {
    val c = Abo.colors
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(AboShapes.md)
            .background(c.snackbar)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(data.visuals.message, Modifier.weight(1f).padding(vertical = 8.dp), style = Abo.type.body, color = c.onSnackbar)
        data.visuals.actionLabel?.let { label ->
            TextButton(onClick = { data.performAction() }) {
                Glyph(AboIcons.Undo, null, size = 18.dp, tint = c.flame)
                Text("  $label", style = Abo.type.button, color = c.flame)
            }
        }
    }
}

/** نافذة تأكيد (للأمور الخطرة مثل الاستعادة الكاملة) */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    icon: AboIcon = if (destructive) AboIcons.Delete else AboIcons.Info,
) {
    val c = Abo.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { IconBadge(icon, if (destructive) Tone.Danger else Tone.Primary, size = 52.dp, iconSize = 28.dp) },
        title = { Text(title, style = Abo.type.headline, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = { Text(text, style = Abo.type.body, color = c.inkMid, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(confirmText, style = Abo.type.button, color = if (destructive) c.danger else c.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), style = Abo.type.button, color = c.inkMid) }
        },
        shape = AboShapes.xl,
        containerColor = c.surface,
        tonalElevation = 0.dp,
    )
}

/** حالة فارغة: رسم توضيحي + عنوان + شرح + زر اختياري */
@Composable
fun EmptyState(
    illustration: AboIcon,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    illustrationSize: androidx.compose.ui.unit.Dp = 160.dp,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val enter = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { if (!reduce) enter.animateTo(1f, tween(AboMotion.LONG, easing = AboMotion.EmphasizedDecelerate)) }
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp)
            .graphicsLayer {
                alpha = enter.value
                translationY = (1f - enter.value) * 16.dp.toPx()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Glyph(
            illustration, null, size = illustrationSize,
            tint = c.iconMain, accent = c.iconAccent,
            softAlpha = if (c.isDark) 0.2f else 0.13f, accentSoftAlpha = if (c.isDark) 0.26f else 0.2f,
        )
        Text(title, style = Abo.type.title, color = c.ink, textAlign = TextAlign.Center)
        Text(body, style = Abo.type.body, color = c.inkMid, textAlign = TextAlign.Center)
        if (actionText != null && onAction != null) {
            VSpace(6.dp)
            AboButton(actionText, onAction, kind = ButtonKind.Flame, size = ButtonSize.Medium)
        }
    }
}

/**
 * شريط تنبيه داخل الصفحة (مخزون منخفض، ديون متأخرة…).
 * الإجراء يظهر بجانب النص، وينزل تحته إن كان الخط مكبَّرًا أو الشاشة ضيقة حتى لا يُعصَر النص في عمود رفيع.
 */
@Composable
fun InlineBanner(
    text: String,
    tone: Tone,
    icon: AboIcon,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val t = tone.colors()
    val hasAction = actionText != null && onAction != null
    val density = LocalDensity.current
    val windowWidth = LocalWindowInfo.current.containerSize.width // 0 = غير معروف بعد
    val narrow = windowWidth in 1 until (340 * density.density).toInt()
    val stacked = hasAction && (density.fontScale > 1.15f || narrow)
    val body = Abo.type.bodySmall.copy(fontSize = Abo.type.body.fontSize)
    val action: @Composable () -> Unit = {
        Text(
            actionText.orEmpty(),
            Modifier
                .clip(AboShapes.pill)
                .bounceClick(onClick = { onAction?.invoke() })
                .padding(horizontal = 12.dp, vertical = 6.dp),
            style = Abo.type.label,
            color = t.fg,
        )
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(AboShapes.md)
            .background(t.bg)
            .border(1.dp, t.fg.copy(alpha = 0.25f), AboShapes.md)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Glyph(icon, null, size = 26.dp, tint = t.fg)
        if (stacked) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text, style = body, color = t.fg)
                action()
            }
        } else {
            Text(text, Modifier.weight(1f), style = body, color = t.fg)
            if (hasAction) action()
        }
    }
}

/** ظهور عنصر بحركة تكبير ناعمة (للشارات والنجاح) */
@Composable
fun PopIn(visible: Boolean = true, content: @Composable () -> Unit) {
    AnimatedVisibility(visible, enter = fadeIn(tween(AboMotion.MEDIUM)) + scaleIn(AboMotion.press(), initialScale = 0.6f)) { content() }
}
