package com.abosmra.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.abosmra.app.R

/** خط IBM Plex Sans Arabic (رخصة OFL) — أرقامه اللاتينية متساوية العرض فتصطف المبالغ */
val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

private val trimNone = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight, numbers: Boolean = false) = TextStyle(
    fontFamily = PlexArabic,
    fontSize = size,
    lineHeight = line,
    fontWeight = weight,
    fontFeatureSettings = if (numbers) "tnum" else null,
    lineHeightStyle = trimNone,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

/** سلّم الخطوط. أحجام سخية لأن القراءة غالبًا تكون في الشارع وتحت الشمس. */
@Immutable
data class AboType(
    val display: TextStyle = style(30.sp, 42.sp, FontWeight.Bold),
    val amountHero: TextStyle = style(34.sp, 46.sp, FontWeight.Bold, numbers = true),
    val amountLarge: TextStyle = style(24.sp, 34.sp, FontWeight.Bold, numbers = true),
    val amount: TextStyle = style(17.sp, 26.sp, FontWeight.SemiBold, numbers = true),
    val amountSmall: TextStyle = style(14.sp, 20.sp, FontWeight.SemiBold, numbers = true),
    val headline: TextStyle = style(22.sp, 32.sp, FontWeight.Bold),
    val title: TextStyle = style(18.sp, 28.sp, FontWeight.Bold),
    val titleSmall: TextStyle = style(16.sp, 24.sp, FontWeight.SemiBold),
    val body: TextStyle = style(15.sp, 24.sp, FontWeight.Normal),
    val bodyStrong: TextStyle = style(15.sp, 24.sp, FontWeight.SemiBold),
    val bodySmall: TextStyle = style(13.5.sp, 21.sp, FontWeight.Normal),
    val label: TextStyle = style(14.sp, 20.sp, FontWeight.SemiBold),
    val labelSmall: TextStyle = style(12.sp, 17.sp, FontWeight.Medium),
    val caption: TextStyle = style(12.sp, 18.sp, FontWeight.Normal),
    val button: TextStyle = style(16.sp, 22.sp, FontWeight.SemiBold),
)

val DefaultType = AboType()

/** نفس السلّم لمكوّنات Material الجاهزة */
fun AboType.toMaterial() = Typography(
    displayLarge = display.copy(fontSize = 40.sp, lineHeight = 52.sp),
    displayMedium = display.copy(fontSize = 34.sp, lineHeight = 46.sp),
    displaySmall = display,
    headlineLarge = headline.copy(fontSize = 26.sp, lineHeight = 36.sp),
    headlineMedium = headline,
    headlineSmall = title,
    titleLarge = title,
    titleMedium = titleSmall,
    titleSmall = label,
    bodyLarge = body,
    bodyMedium = bodySmall,
    bodySmall = caption,
    labelLarge = label,
    labelMedium = labelSmall,
    labelSmall = labelSmall.copy(fontSize = 11.sp),
)
