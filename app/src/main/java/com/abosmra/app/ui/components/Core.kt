package com.abosmra.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abosmra.app.domain.fmt
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.LocalReduceMotion
import com.abosmra.app.ui.theme.Space
import kotlin.math.abs

// ---------------------------------------------------------------- ضغط بنابض + اهتزاز خفيف

/** نقرة مع تصغير ناعم عند الضغط (يُلغى مع «تقليل الحركة») واهتزاز اختياري */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    scaleDown: Float = 0.97f,
    role: Role = Role.Button,
    label: String? = null,
    haptic: Boolean = false,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        if (pressed && !reduce && enabled) scaleDown else 1f,
        AboMotion.press(),
        label = "press",
    )
    val hf = LocalHapticFeedback.current
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interaction, ripple(), enabled, label, role) {
            if (haptic) hf.performHapticFeedback(HapticFeedbackType.ContextClick)
            onClick()
        }
}

/** ظهور متتابع للعناصر (تلاشي + انزلاق بسيط) عند أول عرض للشاشة */
fun Modifier.enterStagger(index: Int, enabled: Boolean = true): Modifier = composed {
    val reduce = LocalReduceMotion.current
    if (!enabled || reduce || index > 10) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(AboMotion.LONG, delayMillis = index * 45, easing = AboMotion.EmphasizedDecelerate))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

// ---------------------------------------------------------------- البطاقة

@Composable
fun AboCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = Abo.colors.surface,
    shape: Shape = AboShapes.lg,
    padding: PaddingValues = PaddingValues(Space.lg),
    elevated: Boolean = true,
    label: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Abo.colors
    val base = modifier
        .then(
            if (elevated && !c.isDark) Modifier.shadow(6.dp, shape, ambientColor = c.shadow.copy(alpha = 0.06f), spotColor = c.shadow.copy(alpha = 0.10f))
            else Modifier
        )
        .clip(shape)
        .background(color)
        .border(1.dp, c.outline.copy(alpha = if (c.isDark) 1f else 0.7f), shape)
    Column(
        (if (onClick != null) base.bounceClick(label = label, onClick = onClick) else base).padding(padding),
        content = content,
    )
}

// ---------------------------------------------------------------- العناوين

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(top = Space.xl, bottom = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            style = Abo.type.titleSmall,
            color = Abo.colors.ink,
        )
        if (action != null && onAction != null) {
            Text(
                action,
                Modifier
                    .clip(AboShapes.pill)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = Space.md, vertical = Space.xs),
                style = Abo.type.label,
                color = Abo.colors.primary,
            )
        }
    }
}

@Composable
fun AboDivider(modifier: Modifier = Modifier, inset: Dp = 0.dp) {
    Box(
        modifier
            .padding(horizontal = inset)
            .fillMaxWidth()
            .height(1.dp)
            .background(Abo.colors.outline)
    )
}

@Composable
fun VSpace(h: Dp) = Spacer(Modifier.height(h))

@Composable
fun RowScope.HSpace(w: Dp) = Spacer(Modifier.width(w))

// ---------------------------------------------------------------- الألوان الدلالية

enum class Tone { Neutral, Primary, Flame, Success, Danger, Warning, Info }

data class ToneColors(val fg: Color, val bg: Color)

@Composable
fun Tone.colors(): ToneColors {
    val c = Abo.colors
    return when (this) {
        Tone.Neutral -> ToneColors(c.inkMid, c.surfaceAlt)
        Tone.Primary -> ToneColors(c.primary, c.primarySoft)
        Tone.Flame -> ToneColors(c.flameText, c.flameSoft)
        Tone.Success -> ToneColors(c.success, c.successSoft)
        Tone.Danger -> ToneColors(c.danger, c.dangerSoft)
        Tone.Warning -> ToneColors(c.warning, c.warningSoft)
        Tone.Info -> ToneColors(c.info, c.infoSoft)
    }
}

/** شارة حالة صغيرة (مسدّد، دين، متأخر…) */
@Composable
fun StatusPill(text: String, tone: Tone, modifier: Modifier = Modifier, icon: AboIcon? = null) {
    val t = tone.colors()
    Row(
        modifier
            .clip(AboShapes.pill)
            .background(t.bg)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Glyph(icon, null, size = 14.dp, tint = t.fg)
        Text(text, style = Abo.type.labelSmall, color = t.fg, maxLines = 1)
    }
}

/** أيقونة داخل دائرة ملوّنة ناعمة */
@Composable
fun IconBadge(
    icon: AboIcon,
    tone: Tone,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    shape: Shape = CircleShape,
    duo: Boolean = true,
) {
    val t = tone.colors()
    Box(
        modifier.size(size).clip(shape).background(t.bg),
        contentAlignment = Alignment.Center,
    ) {
        Glyph(icon, null, size = iconSize, tint = t.fg, accent = if (duo) Abo.colors.iconAccent else t.fg)
    }
}

// ---------------------------------------------------------------- الصورة الرمزية للزبون

private val namePrefixes = setOf("أبو", "ابو", "أم", "ام", "حجي", "الحاج", "الحجي", "حاج", "السيد", "سيد", "الشيخ", "شيخ", "ملا", "الملا")

/** الحرف الأول من الاسم مع تجاوز الألقاب الشائعة (أبو علي → ع) */
fun initialOf(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val word = words.firstOrNull { it !in namePrefixes } ?: words.firstOrNull() ?: return "؟"
    return word.substring(0, Character.charCount(word.codePointAt(0)))
}

@Composable
private fun avatarPalette(): List<ToneColors> {
    val dark = Abo.colors.isDark
    return if (!dark) listOf(
        ToneColors(Color(0xFF1456B8), Color(0xFFE7EFFC)),
        ToneColors(Color(0xFFB53B0A), Color(0xFFFFEDE0)),
        ToneColors(Color(0xFF127535), Color(0xFFE3F4E8)),
        ToneColors(Color(0xFF0F766E), Color(0xFFDDF3F1)),
        ToneColors(Color(0xFF6D28D9), Color(0xFFF1E8FD)),
        ToneColors(Color(0xFFBE185D), Color(0xFFFDE8F3)),
        ToneColors(Color(0xFFA85007), Color(0xFFFEF1D6)),
    ) else listOf(
        ToneColors(Color(0xFF8AB4F8), Color(0xFF1B2B4A)),
        ToneColors(Color(0xFFFFA061), Color(0xFF3D2414)),
        ToneColors(Color(0xFF5BD68A), Color(0xFF143524)),
        ToneColors(Color(0xFF4FD1C5), Color(0xFF11332F)),
        ToneColors(Color(0xFFC4A5FA), Color(0xFF2D1F4A)),
        ToneColors(Color(0xFFF9A8D4), Color(0xFF3D1830)),
        ToneColors(Color(0xFFF6C056), Color(0xFF3A2E12)),
    )
}

@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: Dp = 46.dp, icon: AboIcon? = null) {
    val palette = avatarPalette()
    val t = palette[(name.trim().hashCode() and 0x7fffffff) % palette.size]
    Box(
        modifier.size(size).clip(CircleShape).background(t.bg),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Glyph(icon, null, size = size * 0.52f, tint = t.fg, accent = Abo.colors.iconAccent)
        } else {
            Text(
                initialOf(name),
                style = Abo.type.title.copy(fontSize = Abo.type.title.fontSize * (size.value / 46f)),
                color = t.fg,
            )
        }
    }
}

// ---------------------------------------------------------------- المبالغ والعدّادات

/** رقم يتحرك بسلاسة من قيمته السابقة إلى الجديدة (عدّاد) */
@Composable
fun animatedNumber(target: Double, countUpFromZero: Boolean = false): Double {
    val reduce = LocalReduceMotion.current
    var start by remember { mutableDoubleStateOf(if (countUpFromZero && !reduce) 0.0 else target) }
    var end by remember { mutableDoubleStateOf(if (countUpFromZero && !reduce) 0.0 else target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target, reduce) {
        if (reduce) {
            start = target; end = target; progress.snapTo(1f); return@LaunchedEffect
        }
        start += (end - start) * progress.value
        end = target
        progress.snapTo(0f)
        progress.animateTo(1f, tween(AboMotion.COUNTER, easing = AboMotion.EmphasizedDecelerate))
    }
    return start + (end - start) * progress.value
}

/** مبلغ مع العملة بخط أصغر. [signed] يضيف + أو − */
@Composable
fun Amount(
    value: Double,
    currency: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Abo.type.amount,
    color: Color = Abo.colors.ink,
    currencyColor: Color = color.copy(alpha = 0.72f),
    animate: Boolean = true,
    countUp: Boolean = false,
    absolute: Boolean = false,
) {
    val shown = if (animate) animatedNumber(value, countUp) else value
    val v = if (absolute) abs(shown) else shown
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text("\u2066${v.fmt()}\u2069", style = style, color = color, maxLines = 1)
        Spacer(Modifier.width(4.dp))
        Text(
            currency,
            style = Abo.type.labelSmall.copy(fontSize = style.fontSize * 0.5f),
            color = currencyColor,
            maxLines = 1,
            modifier = Modifier.padding(bottom = (style.fontSize.value * 0.12f).dp),
        )
    }
}

/** سطر «عنوان … قيمة» */
@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Abo.colors.ink) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 36.dp).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = Abo.type.bodySmall, color = Abo.colors.inkMid)
        Text(value, style = Abo.type.amountSmall, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------------------------------------------------------- هيكل التحميل

fun Modifier.shimmer(): Modifier = composed {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val base = c.surfaceAlt
    val hi = if (c.isDark) c.outline else Color.White
    if (reduce) return@composed background(base)
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(
        -1f, 2f,
        infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "x",
    )
    drawWithContent {
        val w = size.width
        drawRect(base)
        drawRect(
            Brush.linearGradient(
                listOf(base, hi.copy(alpha = 0.7f), base),
                start = Offset(w * x - w * 0.5f, 0f),
                end = Offset(w * x, size.height),
            )
        )
    }
}

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = AboShapes.md) {
    Box(modifier.clip(shape).shimmer())
}

// ---------------------------------------------------------------- نص يتقلّص ليتّسع في عرضه

/**
 * نص من سطر واحد يصغّر خطه حتى يتّسع في العرض المتاح (للمبالغ والتسميات في بطاقات ضيقة مع الخط الكبير).
 * الحساب حتمي: يُقاس النص بالعرض الذي يعطيه الأب فعلًا، فيخرج المقاس نفسه دائمًا لنفس النص والعرض
 * (بدل تصغير متكرر يتأثر بتوقيت القياس). لا يُرسم النص قبل معرفة العرض كي لا يظهر مقطوعًا للحظة.
 */
@Composable
fun FitText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Abo.colors.ink,
    minSize: Float = 11f,
) {
    val measurer = rememberTextMeasurer()
    val effective = LocalTextStyle.current.merge(style) // النمط نفسه الذي يرسمه Text فعليًا
    var avail by remember { mutableIntStateOf(WIDTH_UNKNOWN) }
    // [آخر عرض مُبلَّغ، عدد مرات التغيير]: غير مرصود كحالة كي لا يتسبب بإعادة تركيب إضافية
    val reported = remember { intArrayOf(WIDTH_UNKNOWN, 0) }
    val size = remember(text, effective, avail, minSize) { shrinkToFit(measurer, text, effective, avail, minSize) }
    Text(
        text,
        modifier
            .layout { measurable, constraints ->
                val w = if (constraints.hasBoundedWidth) constraints.maxWidth else Constraints.Infinity
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    // يُكتب العرض أثناء الوضع الفعلي فقط (لا أثناء قياسات الأحجام الذاتية التي تمرّر قيودًا مؤقتة)
                    if (w != reported[0] && reported[1] < MAX_WIDTH_CHANGES) {
                        reported[0] = w
                        reported[1]++
                        avail = w
                    }
                    placeable.place(0, 0)
                }
            }
            .drawWithContent { if (avail != WIDTH_UNKNOWN) drawContent() },
        color = color,
        style = style.copy(fontSize = size),
        maxLines = 1,
        softWrap = false,
    )
}

private const val WIDTH_UNKNOWN = -1

/** حارس: إن تذبذب العرض باستمرار (قيود غير مستقرة) نثبّت آخر قيمة بدل إعادة الرسم بلا نهاية */
private const val MAX_WIDTH_CHANGES = 12

/** أكبر مقاس خط (بين الأصلي والأدنى) يتّسع فيه النص في [availPx] */
private fun shrinkToFit(measurer: TextMeasurer, text: String, style: TextStyle, availPx: Int, minSize: Float): TextUnit {
    val base = style.fontSize
    if (availPx == WIDTH_UNKNOWN || availPx == Constraints.Infinity || base.type != TextUnitType.Sp) return base
    var size = base.value
    while (size > minSize) {
        val width = measurer.measure(text, style.copy(fontSize = size.sp), softWrap = false, maxLines = 1).size.width
        if (width <= availPx) break
        size *= 0.94f
    }
    return maxOf(size, minOf(minSize, base.value)).sp
}
