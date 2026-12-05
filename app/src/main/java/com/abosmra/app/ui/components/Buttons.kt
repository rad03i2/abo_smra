package com.abosmra.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes

enum class ButtonKind { Primary, Flame, Tonal, Outline, Ghost, Danger }
enum class ButtonSize(val height: Dp) { Large(56.dp), Medium(48.dp), Small(40.dp) }

/** زر التطبيق. النص على البرتقالي كحلي (تباين 5.35) وليس أبيض. */
@Composable
fun AboButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    size: ButtonSize = ButtonSize.Large,
    icon: AboIcon? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val c = Abo.colors
    val (bg, fg, border) = when (kind) {
        ButtonKind.Primary -> Triple(c.primaryContainer, c.onPrimaryContainer, null)
        ButtonKind.Flame -> Triple(c.flame, c.onFlame, null)
        ButtonKind.Tonal -> Triple(c.primarySoft, c.onPrimarySoft, null)
        ButtonKind.Outline -> Triple(Color.Transparent, c.primary, c.outlineStrong)
        ButtonKind.Ghost -> Triple(Color.Transparent, c.primary, null)
        ButtonKind.Danger -> Triple(c.dangerSoft, c.danger, null)
    }
    val alpha by animateFloatAsState(if (enabled) 1f else 0.45f, label = "btnAlpha")
    val shape = if (size == ButtonSize.Small) AboShapes.pill else AboShapes.md
    Box(
        modifier
            .defaultMinSize(minHeight = size.height)
            .alpha(alpha)
            .then(
                if ((kind == ButtonKind.Primary || kind == ButtonKind.Flame) && !c.isDark && enabled) {
                    Modifier.shadow(8.dp, shape, ambientColor = bg.copy(alpha = 0.3f), spotColor = bg.copy(alpha = 0.35f))
                } else Modifier
            )
            .clip(shape)
            .background(bg)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .bounceClick(enabled = enabled && !loading, haptic = true, onClick = onClick)
            .padding(horizontal = if (size == ButtonSize.Small) 14.dp else 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(loading, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "btnLoading") { busy ->
            if (busy) {
                CircularProgressIndicator(Modifier.size(22.dp), color = fg, strokeWidth = 2.5.dp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (icon != null) Glyph(icon, null, size = if (size == ButtonSize.Small) 18.dp else 22.dp, tint = fg)
                    Text(
                        text,
                        style = if (size == ButtonSize.Small) Abo.type.label else Abo.type.button,
                        color = fg,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** زر أيقونة دائري بمساحة لمس 48 */
@Composable
fun IconAction(
    icon: AboIcon,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Abo.colors.ink,
    background: Color = Color.Transparent,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .bounceClick(enabled = enabled, scaleDown = 0.9f, label = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(icon, null, size = iconSize, tint = tint.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

/** مربع إجراء سريع: أيقونة ملوّنة فوق نص قصير */
@Composable
fun QuickAction(
    icon: AboIcon,
    label: String,
    tone: Tone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val c = Abo.colors
    Column(
        modifier
            .alpha(if (enabled || loading) 1f else 0.45f)
            .clip(AboShapes.lg)
            .background(c.surface)
            .border(1.dp, c.outline.copy(alpha = 0.7f), AboShapes.lg)
            .bounceClick(enabled = enabled && !loading, haptic = true, label = label, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (loading) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(26.dp), color = tone.colors().fg, strokeWidth = 3.dp)
            }
        } else {
            IconBadge(icon, tone, size = 48.dp, iconSize = 26.dp, shape = AboShapes.md)
        }
        FitText(label, Abo.type.label, color = c.ink, minSize = 10f)
    }
}

/** زر عائم ممتد (مثل «زبون جديد») */
@Composable
fun AboFab(text: String, icon: AboIcon, onClick: () -> Unit, modifier: Modifier = Modifier, expanded: Boolean = true) {
    val c = Abo.colors
    Row(
        modifier
            .height(56.dp)
            .shadow(10.dp, AboShapes.lg, ambientColor = c.flame.copy(alpha = 0.35f), spotColor = c.flame.copy(alpha = 0.4f))
            .clip(AboShapes.lg)
            .background(c.flame)
            .bounceClick(haptic = true, label = text, onClick = onClick)
            .padding(horizontal = if (expanded) 20.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Glyph(icon, if (expanded) null else text, size = 24.dp, tint = c.onFlame)
        androidx.compose.animation.AnimatedVisibility(expanded) {
            Text(text, style = Abo.type.button, color = c.onFlame, modifier = Modifier.padding(end = 2.dp))
        }
    }
}
