package com.abosmra.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------- الأشكال والمسافات

@Immutable
object AboShapes {
    val xs = RoundedCornerShape(8.dp)
    val sm = RoundedCornerShape(12.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(20.dp)
    val xl = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

@Immutable
object Space {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    /** الهامش الأفقي للشاشات */
    val screen = 16.dp

    /** أصغر مساحة لمس مريحة */
    val touch = 48.dp
}

// ---------------------------------------------------------------- الحركة

object AboMotion {
    const val SHORT = 150
    const val MEDIUM = 260
    const val LONG = 420
    const val COUNTER = 750

    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** نابض الضغط على الأزرار والبطاقات */
    fun <T> press() = spring<T>(dampingRatio = 0.55f, stiffness = 700f)

    /** نابض ناعم للتغيّرات في الحجم والمكان */
    fun <T> gentle() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> tweenMedium(reduce: Boolean): FiniteAnimationSpec<T> =
        if (reduce) snap() else tween(MEDIUM, easing = Emphasized)
}

/** «تقليل الحركة»: من إعداد النظام أو من إعدادات التطبيق */
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalAboColors = staticCompositionLocalOf { LightColors }
val LocalAboType = staticCompositionLocalOf { DefaultType }

/** الوصول السريع لرموز التصميم: Abo.colors و Abo.type */
object Abo {
    val colors: AboColors
        @Composable @ReadOnlyComposable get() = LocalAboColors.current
    val type: AboType
        @Composable @ReadOnlyComposable get() = LocalAboType.current
    val reduceMotion: Boolean
        @Composable @ReadOnlyComposable get() = LocalReduceMotion.current
}

private val materialShapes = Shapes(
    extraSmall = AboShapes.xs,
    small = AboShapes.sm,
    medium = AboShapes.md,
    large = AboShapes.lg,
    extraLarge = AboShapes.xl,
)

/**
 * ثيم التطبيق.
 * @param fontScale تكبير الخط من داخل التطبيق (يُضرب في إعداد الهاتف).
 */
@Composable
fun AboTheme(
    dark: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1f,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (dark) DarkColors else LightColors
    val type = DefaultType
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalAboColors provides colors,
        LocalAboType provides type,
        LocalReduceMotion provides reduceMotion,
        LocalDensity provides Density(density.density, density.fontScale * fontScale),
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterial(),
            typography = type.toMaterial(),
            shapes = materialShapes,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colors.ink,
                LocalTextStyle provides type.body,
                content = content,
            )
        }
    }
}
