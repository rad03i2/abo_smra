package com.abosmra.app.ui.screens

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.data.UiPrefs
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.InfoSheet
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.components.bounceClick
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion

const val PIN_LENGTH = 4

/** هل يوجد مستشعر بصمة مسجَّل على هذا الهاتف؟ */
fun canUseBiometric(ctx: Context): Boolean =
    BiometricManager.from(ctx).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS

private fun showBiometric(activity: FragmentActivity, title: String, subtitle: String, cancel: String, onSuccess: () -> Unit) {
    val prompt = BiometricPrompt(
        activity, ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
        },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(cancel)
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()
    prompt.authenticate(info)
}

// ---------------------------------------------------------------- مكوّنات لوحة الرمز

/** نقاط الرمز: تمتلئ بلون اللهب، وتهتز وتحمرّ عند الخطأ */
@Composable
fun PinDots(filled: Int, errorTick: Int, onDark: Boolean, modifier: Modifier = Modifier) {
    val c = Abo.colors
    val reduce = Abo.reduceMotion
    val shake = remember { Animatable(0f) }
    LaunchedEffect(errorTick) {
        if (errorTick > 0 && !reduce) {
            repeat(3) {
                shake.animateTo(14f, tween(45))
                shake.animateTo(-14f, tween(45))
            }
            shake.animateTo(0f, tween(45))
        }
    }
    val error = errorTick > 0 && filled == 0
    Row(
        modifier.graphicsLayer { translationX = shake.value },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        repeat(PIN_LENGTH) { i ->
            val on = i < filled
            val fill by animateColorAsState(
                when {
                    error -> c.danger
                    on -> c.flame
                    else -> Color.Transparent
                },
                label = "dot",
            )
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .border(2.dp, if (error) c.danger else if (on) c.flame else if (onDark) c.onHeroMid else c.outlineStrong, CircleShape)
            )
        }
    }
}

/** لوحة أرقام: 1-9 ثم [مفتاح إضافي | 0 | مسح] */
@Composable
fun PinPad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onDark: Boolean,
    modifier: Modifier = Modifier,
    extra: (@Composable () -> Unit)? = null,
) {
    // لوحة الأرقام تبقى 1-2-3 من اليسار لليمين دائمًا (كلوحة الهاتف) حتى في الواجهة العربية
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { d -> PadKey(onDark, label = "\u2066$d\u2069", onClick = { onDigit(d) }) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(KEY), contentAlignment = Alignment.Center) { extra?.invoke() }
                PadKey(onDark, label = "\u20660\u2069", onClick = { onDigit(0) })
                PadKey(onDark, icon = AboIcons.Backspace, description = stringResource(R.string.cd_backspace), onClick = onBackspace)
            }
        }
    }
}

private val KEY = 72.dp

@Composable
private fun PadKey(onDark: Boolean, label: String? = null, icon: AboIcon? = null, description: String? = null, onClick: () -> Unit) {
    val c = Abo.colors
    val fg = if (onDark) c.onHero else c.ink
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier
            .size(KEY)
            .clip(CircleShape)
            .background(if (onDark) c.onHero.copy(alpha = 0.12f) else c.surfaceAlt)
            .bounceClick(scaleDown = 0.9f, role = Role.Button, label = description ?: label) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { if (description != null) contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) Text(label, style = Abo.type.display.copy(fontSize = Abo.type.display.fontSize * 0.95f), color = fg)
        if (icon != null) Glyph(icon, null, size = 28.dp, tint = fg)
    }
}

// ---------------------------------------------------------------- شاشة القفل

@Composable
fun LockScreen(vm: AppViewModel, ui: UiPrefs) {
    val c = Abo.colors
    val ctx = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var errorTick by remember { mutableIntStateOf(0) }
    val bioAvailable = remember { canUseBiometric(ctx) }
    val bioTitle = stringResource(R.string.lock_biometric_title)
    val bioSubtitle = stringResource(R.string.lock_biometric_subtitle)
    val bioCancel = stringResource(R.string.lock_biometric_cancel)

    fun askBiometric() {
        val activity = ctx as? FragmentActivity ?: return
        showBiometric(activity, bioTitle, bioSubtitle, bioCancel) { vm.unlock() }
    }
    LaunchedEffect(Unit) { if (ui.biometricEnabled && bioAvailable) askBiometric() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.heroTop, c.heroBottom)))
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Glyph(AboIllustrations.Lock, null, size = 130.dp, tint = c.onHero, accent = c.flame, softAlpha = 0.16f, accentSoftAlpha = 0.22f)
            VSpace(8.dp)
            Text(stringResource(R.string.lock_title), style = Abo.type.headline, color = c.onHero)
            Text(
                stringResource(if (errorTick > 0 && pin.isEmpty()) R.string.lock_wrong else R.string.lock_enter),
                style = Abo.type.body,
                color = if (errorTick > 0 && pin.isEmpty()) c.flame else c.onHeroMid,
                textAlign = TextAlign.Center,
            )
            VSpace(22.dp)
            PinDots(pin.length, errorTick, onDark = true)
            Spacer(Modifier.weight(1f))
            PinPad(
                onDigit = { d ->
                    if (pin.length < PIN_LENGTH) {
                        pin += d
                        if (pin.length == PIN_LENGTH) {
                            if (!vm.tryPin(pin)) {
                                errorTick++
                                pin = ""
                            }
                        }
                    }
                },
                onBackspace = { pin = pin.dropLast(1) },
                onDark = true,
                extra = if (ui.biometricEnabled && bioAvailable) {
                    {
                        Box(
                            Modifier
                                .size(KEY)
                                .clip(CircleShape)
                                .bounceClick(scaleDown = 0.9f, label = stringResource(R.string.lock_use_biometric)) { askBiometric() },
                            contentAlignment = Alignment.Center,
                        ) { Glyph(AboIcons.Fingerprint, stringResource(R.string.lock_use_biometric), size = 34.dp, tint = c.onHero, accent = c.flame) }
                    }
                } else null,
            )
            VSpace(28.dp)
        }
    }
}

// ---------------------------------------------------------------- إعداد الرمز (من الإعدادات)

@Composable
fun PinSetupSheet(vm: AppViewModel, onClose: () -> Unit) {
    val c = Abo.colors
    val fb = LocalFeedback.current
    var first by remember { mutableStateOf<String?>(null) }
    var pin by remember { mutableStateOf("") }
    var errorTick by remember { mutableIntStateOf(0) }
    var mismatch by remember { mutableStateOf(false) }
    val doneMsg = stringResource(R.string.lock_setup_done)

    InfoSheet(title = stringResource(R.string.lock_setup_title), onDismiss = onClose) { ctl ->
        InlineBanner(stringResource(R.string.lock_setup_warning), Tone.Warning, AboIcons.Warning)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                stringResource(
                    when {
                        mismatch -> R.string.lock_setup_mismatch
                        first == null -> R.string.lock_setup_enter
                        else -> R.string.lock_setup_confirm
                    }
                ),
                style = Abo.type.bodyStrong, color = if (mismatch) c.danger else c.ink, textAlign = TextAlign.Center,
            )
            PinDots(pin.length, errorTick, onDark = false)
            Spacer(Modifier.height(4.dp))
            PinPad(
                onDigit = { d ->
                    if (pin.length < PIN_LENGTH) {
                        pin += d
                        mismatch = false
                        if (pin.length == PIN_LENGTH) {
                            val f = first
                            when {
                                f == null -> { first = pin; pin = "" }
                                f == pin -> {
                                    vm.prefs.setPin(pin)
                                    fb.message(doneMsg)
                                    ctl.close()
                                }
                                else -> { mismatch = true; errorTick++; first = null; pin = "" }
                            }
                        }
                    }
                },
                onBackspace = { pin = pin.dropLast(1) },
                onDark = false,
            )
        }
        AboButton(stringResource(R.string.action_cancel), { ctl.close() }, Modifier.fillMaxWidth(), kind = ButtonKind.Ghost, size = ButtonSize.Medium)
    }
}
