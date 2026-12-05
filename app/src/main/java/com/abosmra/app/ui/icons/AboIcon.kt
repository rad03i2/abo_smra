package com.abosmra.app.ui.icons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * دور كل طبقة في الأيقونة. الأيقونات ثنائية اللون:
 * لون رئيسي (tint) + لون مميّز (accent) + تعبئات ناعمة شفافة + طبقات «قصّ» تفرّغ ما تحتها.
 */
enum class IconRole {
    Stroke, AccentStroke, Fill, AccentFill, Soft, AccentSoft, CutStroke, CutFill, Surface;

    internal val isStroke get() = this == Stroke || this == AccentStroke || this == CutStroke
    internal val isCut get() = this == CutStroke || this == CutFill || this == Surface
}

/** طبقة واحدة: مسار SVG ودوره. يُحلَّل المسار مرة واحدة عند أول رسم. */
@Immutable
class IconLayer(
    val role: IconRole,
    val pathData: String,
    val evenOdd: Boolean = false,
    val width: Float? = null,
) {
    internal val path: Path by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        PathParser().parsePathString(pathData).toPath().apply {
            if (evenOdd) fillType = PathFillType.EvenOdd
        }
    }
}

/** أيقونة (أو رسم توضيحي) من مكتبة أبو سمرة. البيانات مولَّدة في [AboIcons] و [AboIllustrations]. */
@Immutable
class AboIcon(
    val name: String,
    val label: String,
    val group: String,
    val viewport: Float,
    val stroke: Float,
    val autoMirror: Boolean,
    val layers: List<IconLayer>,
) {
    /** تحتاج الأيقونة طبقة رسم منفصلة لأن فيها قصًّا (تفريغًا) */
    val hasCut: Boolean = layers.any { it.role.isCut }

    internal val styles: List<DrawStyle> = layers.map { layer ->
        if (layer.role.isStroke) {
            Stroke(width = layer.width ?: stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        } else {
            Fill
        }
    }

    override fun toString() = "AboIcon($name)"
}

/** شفافية التعبئة الناعمة الافتراضية */
const val IconSoftAlpha = 0.16f
const val IconAccentSoftAlpha = 0.22f

/**
 * يرسم أيقونة من مكتبة أبو سمرة.
 *
 * @param tint اللون الرئيسي (افتراضيًا لون المحتوى الحالي).
 * @param accent اللون المميّز: مساوٍ لـ [tint] للأيقونة أحادية اللون، أو لون اللهب للأيقونة الملوّنة.
 */
@Composable
fun Glyph(
    icon: AboIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    accent: Color = tint,
    softAlpha: Float = IconSoftAlpha,
    accentSoftAlpha: Float = IconAccentSoftAlpha,
) {
    val mirror = icon.autoMirror && LocalLayoutDirection.current == LayoutDirection.Rtl
    val semantics = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    } else {
        Modifier
    }
    Spacer(
        modifier
            .then(semantics)
            .size(size)
            .then(
                if (icon.hasCut) Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                else Modifier
            )
            .drawBehind { drawAboIcon(icon, tint, accent, mirror, softAlpha, accentSoftAlpha) }
    )
}

/**
 * يرسم الأيقونة داخل مساحة الرسم الحالية (مع الحفاظ على النسبة وتوسيطها).
 * ملاحظة: طبقات القصّ تحتاج طبقة رسم منفصلة (Offscreen) وإلا ستفرّغ الخلفية أيضًا.
 */
fun DrawScope.drawAboIcon(
    icon: AboIcon,
    tint: Color,
    accent: Color = tint,
    mirror: Boolean = false,
    softAlpha: Float = IconSoftAlpha,
    accentSoftAlpha: Float = IconAccentSoftAlpha,
) {
    val scale = size.minDimension / icon.viewport
    val dx = (size.width - icon.viewport * scale) / 2f
    val dy = (size.height - icon.viewport * scale) / 2f
    val half = icon.viewport / 2f
    withTransform({
        translate(dx, dy)
        scale(scale, scale, pivot = Offset.Zero)
        if (mirror) scale(-1f, 1f, pivot = Offset(half, half))
    }) {
        icon.layers.forEachIndexed { i, layer ->
            val style = icon.styles[i]
            when (layer.role) {
                IconRole.Stroke, IconRole.Fill -> drawPath(layer.path, tint, style = style)
                IconRole.AccentStroke, IconRole.AccentFill -> drawPath(layer.path, accent, style = style)
                IconRole.Soft -> drawPath(layer.path, tint, alpha = softAlpha, style = style)
                IconRole.AccentSoft -> drawPath(layer.path, accent, alpha = accentSoftAlpha, style = style)
                IconRole.CutStroke, IconRole.CutFill, IconRole.Surface ->
                    drawPath(layer.path, Color.Black, style = style, blendMode = BlendMode.Clear)
            }
        }
    }
}
