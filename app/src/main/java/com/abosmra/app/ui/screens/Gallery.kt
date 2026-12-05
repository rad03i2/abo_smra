@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.abosmra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abosmra.app.R
import com.abosmra.app.domain.fmt
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.AboCard
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.ButtonSize
import com.abosmra.app.ui.components.CylinderGauge
import com.abosmra.app.ui.components.EmptyState
import com.abosmra.app.ui.components.HeroAction
import com.abosmra.app.ui.components.InlineBanner
import com.abosmra.app.ui.components.ScreenHeader
import com.abosmra.app.ui.components.SectionHeader
import com.abosmra.app.ui.components.SelectChip
import com.abosmra.app.ui.components.StatusPill
import com.abosmra.app.ui.components.Tone
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.AboTheme

/** معرض التصميم: كل الأيقونات والرسوم والألوان والعناصر، مع تبديل الوضع الداكن للمعاينة */
@Composable
fun GalleryScreen(onBack: () -> Unit) {
    var dark by remember { mutableStateOf(false) }
    val systemDark = isSystemInDarkTheme()
    var touched by remember { mutableStateOf(false) }
    val isDark = if (touched) dark else systemDark

    AboTheme(dark = isDark, reduceMotion = Abo.reduceMotion) {
        val c = Abo.colors
        Column(Modifier.fillMaxSize().background(c.page).verticalScroll(rememberScrollState())) {
            ScreenHeader(
                title = stringResource(R.string.gallery_title),
                subtitle = stringResource(R.string.gallery_subtitle),
                leading = { HeroAction(AboIcons.ArrowBack, stringResource(R.string.action_back), onBack) },
            ) {
                VSpace(12.dp)
                SelectChip(
                    stringResource(R.string.gallery_toggle_dark), isDark,
                    { touched = true; dark = !isDark },
                    icon = if (isDark) AboIcons.Moon else AboIcons.Sun,
                )
            }

            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(stringResource(R.string.gallery_colors))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Swatch(c.primary, stringResource(R.string.color_primary))
                    Swatch(c.flame, stringResource(R.string.color_flame))
                    Swatch(c.success, stringResource(R.string.color_success))
                    Swatch(c.danger, stringResource(R.string.color_danger))
                    Swatch(c.warning, stringResource(R.string.color_warning))
                    Swatch(c.info, stringResource(R.string.color_info))
                }

                SectionHeader(stringResource(R.string.gallery_buttons))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboButton(stringResource(R.string.btn_sample_primary), {}, kind = ButtonKind.Primary, size = ButtonSize.Medium, icon = AboIcons.Check)
                    AboButton(stringResource(R.string.btn_sample_flame), {}, kind = ButtonKind.Flame, size = ButtonSize.Medium, icon = AboIcons.Sale)
                    AboButton(stringResource(R.string.btn_sample_tonal), {}, kind = ButtonKind.Tonal, size = ButtonSize.Medium, icon = AboIcons.Share)
                    AboButton(stringResource(R.string.btn_sample_outline), {}, kind = ButtonKind.Outline, size = ButtonSize.Medium, icon = AboIcons.Export)
                    AboButton(stringResource(R.string.btn_sample_ghost), {}, kind = ButtonKind.Ghost, size = ButtonSize.Medium)
                    AboButton(stringResource(R.string.btn_sample_danger), {}, kind = ButtonKind.Danger, size = ButtonSize.Medium, icon = AboIcons.Delete)
                }

                SectionHeader(stringResource(R.string.gallery_components))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectChip(stringResource(R.string.sample_chip_a), true, {})
                        SelectChip(stringResource(R.string.sample_chip_b), false, {})
                        StatusPill(stringResource(R.string.balance_settled), Tone.Success, icon = AboIcons.Check)
                        StatusPill(stringResource(R.string.aging_overdue_pill), Tone.Danger, icon = AboIcons.Clock)
                    }
                    InlineBanner(stringResource(R.string.sample_banner), Tone.Warning, AboIcons.Warning)
                    InlineBanner(stringResource(R.string.sample_banner), Tone.Info, AboIcons.Info)
                    InlineBanner(stringResource(R.string.sample_banner), Tone.Success, AboIcons.Success)
                    AboCard(Modifier.fillMaxWidth()) {
                        EmptyState(
                            AboIllustrations.EmptyOperations,
                            stringResource(R.string.sample_empty_title), stringResource(R.string.sample_empty_body),
                            illustrationSize = 110.dp,
                        )
                    }
                }

                SectionHeader(stringResource(R.string.gallery_cylinders))
                AboCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CylinderGauge(24, 30, stringResource(R.string.stock_full), Tone.Primary)
                        CylinderGauge(9, 30, stringResource(R.string.stock_empty), Tone.Flame)
                        CylinderGauge(4, 30, stringResource(R.string.stock_at_customers), Tone.Info)
                    }
                }

                SectionHeader(stringResource(R.string.gallery_illustrations))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboIllustrations.all.forEach { IconCell(it, 92.dp, 112.dp) }
                }

                SectionHeader(stringResource(R.string.gallery_icons, AboIcons.all.size.fmt()))
                AboIcons.all.groupBy { it.group }.forEach { (group, icons) ->
                    Text(group, Modifier.padding(top = 12.dp, bottom = 6.dp), style = Abo.type.label, color = c.inkMid)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        icons.forEach { IconCell(it, 30.dp, 78.dp) }
                    }
                }
                VSpace(32.dp)
            }
        }
    }
}

@Composable
private fun Swatch(color: Color, label: String) {
    val c = Abo.colors
    Column(Modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(56.dp).clip(AboShapes.md).background(color).border(1.dp, c.outline, AboShapes.md))
        Text(label, style = Abo.type.caption, color = c.inkMid, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
private fun IconCell(icon: AboIcon, size: androidx.compose.ui.unit.Dp, cell: androidx.compose.ui.unit.Dp) {
    val c = Abo.colors
    Column(
        Modifier
            .width(cell)
            .clip(AboShapes.md)
            .background(c.surface)
            .border(1.dp, c.outline.copy(alpha = 0.7f), AboShapes.md)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Glyph(
            icon, icon.label, size = size, tint = c.iconMain, accent = c.iconAccent,
            softAlpha = if (c.isDark) 0.2f else 0.13f, accentSoftAlpha = if (c.isDark) 0.26f else 0.2f,
        )
        Text(icon.label, style = Abo.type.caption.copy(fontSize = Abo.type.caption.fontSize * 0.92f), color = c.inkMid, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
