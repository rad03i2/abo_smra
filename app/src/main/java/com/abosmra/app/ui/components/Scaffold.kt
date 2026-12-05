package com.abosmra.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.AboShapes
import com.abosmra.app.ui.theme.LocalReduceMotion

private val HeroShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

/** رأس الشاشة الأزرق المتدرّج: عنوان + وصف + أزرار + محتوى إضافي (بحث، أرقام…) */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val c = Abo.colors
    Box(
        modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(Brush.verticalGradient(listOf(c.heroTop, c.heroBottom)))
    ) {
        // اسطوانة كبيرة خافتة كعلامة مائية في الزاوية؛ لا تؤثر على ارتفاع الرأس (يُقصّ ما يتجاوزه)
        Box(Modifier.matchParentSize()) {
            Glyph(
                AboIcons.Cylinder, null, size = 190.dp,
                tint = c.onHero, accent = c.onHero, softAlpha = 0f, accentSoftAlpha = 0f,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .padding(start = 8.dp, top = 12.dp)
                    .alpha(0.06f),
            )
        }
        Column(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (leading != null) {
                    leading()
                    Box(Modifier.width(8.dp))
                }
                Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                    Text(title, style = Abo.type.headline.copy(fontSize = Abo.type.headline.fontSize * 1.05f), color = c.onHero, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (subtitle != null) Text(subtitle, style = Abo.type.bodySmall, color = c.onHeroMid, maxLines = 2)
                }
                actions()
            }
            content()
        }
    }
}

/** زر دائري شفاف فوق الرأس الأزرق */
@Composable
fun HeroAction(icon: AboIcon, description: String, onClick: () -> Unit) {
    IconAction(
        icon, description, onClick,
        tint = Abo.colors.onHero,
        background = Abo.colors.onHero.copy(alpha = 0.14f),
        size = 44.dp,
    )
}

class TabItem(val route: String, val label: String, val icon: AboIcon, val iconSelected: AboIcon)

/** شريط التنقل السفلي: مؤشر برتقالي ناعم ينزلق بين التبويبات، وأيقونة معبّأة للتبويب المحدد */
@Composable
fun AboBottomBar(items: List<TabItem>, selectedRoute: String?, onSelect: (TabItem) -> Unit, modifier: Modifier = Modifier) {
    val c = Abo.colors
    val haptic = LocalHapticFeedback.current
    Column(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), ambientColor = c.shadow.copy(alpha = 0.08f), spotColor = c.shadow.copy(alpha = 0.12f))
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(c.surface)
            .border(1.dp, c.outline.copy(alpha = 0.6f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .navigationBarsPadding()
    ) {
        Row(Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                BottomItem(item, selected, Modifier.weight(1f)) {
                    if (!selected) haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onSelect(item)
                }
            }
        }
    }
}

@Composable
private fun BottomItem(item: TabItem, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val pillWidth by animateDpAsState(if (selected) 64.dp else 36.dp, if (reduce) androidx.compose.animation.core.snap() else AboMotion.press(), label = "pillW")
    val pillColor by animateColorAsState(if (selected) c.flameSoft else androidx.compose.ui.graphics.Color.Transparent, label = "pillC")
    val textColor by animateColorAsState(if (selected) c.ink else c.inkSoft, label = "txtC")
    val lift by animateFloatAsState(if (selected && !reduce) 1f else 0f, AboMotion.press(), label = "lift")
    Column(
        modifier
            .height(70.dp)
            .bounceClick(role = Role.Tab, scaleDown = 0.92f, label = item.label, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.width(pillWidth).height(34.dp).clip(AboShapes.pill).background(pillColor),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(
                if (selected) item.iconSelected else item.icon, null,
                size = (24f + 2f * lift).dp,
                tint = if (selected) c.iconMain else c.inkSoft,
                accent = if (selected) c.iconAccent else c.inkSoft,
            )
        }
        Box(Modifier.height(3.dp))
        Text(item.label, style = Abo.type.labelSmall, color = textColor, maxLines = 1)
    }
}
