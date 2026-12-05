package com.abosmra.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDayMonth
import com.abosmra.app.domain.fmtWeekday
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.icons.drawAboIcon
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt

/** أعمدة المبيعات اليومية. العمود الأخير (اليوم) بلون اللهب. الأعمدة تنمو من الصفر عند الظهور. */
@Composable
fun DailyBars(
    data: List<Pair<Long, Int>>,
    modifier: Modifier = Modifier,
    barAreaHeight: Dp = 110.dp,
    compactLabels: Boolean = false,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val max = (data.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val summary = data.joinToString("، ") { "${fmtDayMonth(it.first)}: ${it.second}" }
    Row(
        modifier.fillMaxWidth().semantics { contentDescription = summary },
        horizontalArrangement = Arrangement.spacedBy(if (compactLabels) 3.dp else 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        data.forEachIndexed { i, (day, qty) ->
            val target = if (qty == 0) 0f else (qty.toFloat() / max).coerceIn(0.06f, 1f)
            val frac by animateFloatAsState(
                target,
                if (reduce) tween(0) else tween(700, delayMillis = i * 40, easing = AboMotion.EmphasizedDecelerate),
                label = "bar$i",
            )
            val today = i == data.lastIndex
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(barAreaHeight), contentAlignment = Alignment.BottomCenter) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        if (qty > 0) {
                            Text(
                                "\u2066${qty.fmt()}\u2069",
                                style = Abo.type.labelSmall,
                                color = if (today) c.flameText else c.inkMid,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                        Box(
                            Modifier
                                .fillMaxWidth(if (compactLabels) 0.8f else 0.62f)
                                .height(if (qty == 0) 4.dp else (barAreaHeight - 22.dp) * frac)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(if (qty == 0) c.outline else if (today) c.flame else c.primaryContainer.copy(alpha = if (c.isDark) 0.85f else 0.9f))
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (compactLabels) fmtDayMonth(day) else fmtWeekday(day),
                    style = Abo.type.caption.copy(fontSize = if (compactLabels) Abo.type.caption.fontSize * 0.85f else Abo.type.caption.fontSize),
                    color = if (today) c.flameText else c.inkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** شريط نسبة أفقي متحرك مع نسبة مئوية */
@Composable
fun RatioBar(label: String, ratio: Double, tone: Tone, modifier: Modifier = Modifier, valueText: String? = null) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val t = tone.colors()
    val frac by animateFloatAsState(
        ratio.toFloat().coerceIn(0f, 1f),
        if (reduce) tween(0) else tween(AboMotion.COUNTER, easing = AboMotion.EmphasizedDecelerate),
        label = "ratio",
    )
    val percent = "\u2066${(ratio * 100).roundToInt()}%\u2069"
    Column(modifier.fillMaxWidth().semantics { contentDescription = "$label $percent" }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = Abo.type.bodySmall, color = c.inkMid)
            Text(valueText ?: percent, style = Abo.type.amountSmall, color = t.fg)
        }
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(t.bg)) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(t.fg))
        }
    }
}

/**
 * اسطوانة بمستوى تعبئة متحرك: الارتفاع المعبّأ يتناسب مع [count] ÷ [max].
 * ترسم جسم الاسطوانة من مكتبة الأيقونات نفسها حتى تتطابق الهوية.
 */
@Composable
fun CylinderGauge(
    count: Int,
    max: Int,
    label: String,
    tone: Tone,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    icon: AboIcon = AboIcons.Cylinder,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val t = tone.colors()
    val level by animateFloatAsState(
        if (max <= 0) 0f else (count.toFloat() / max).coerceIn(0f, 1f),
        if (reduce) tween(0) else tween(1000, easing = AboMotion.EmphasizedDecelerate),
        label = "level",
    )
    val body = icon.layers.first().path
    val number = animatedNumber(count.toDouble(), countUpFromZero = true)
    Column(
        modifier.semantics { contentDescription = "$label ${count.fmt()}" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(size)
                .drawBehind {
                    val s = this.size.minDimension / icon.viewport
                    withTransform({
                        translate((this.size.width - icon.viewport * s) / 2f, (this.size.height - icon.viewport * s) / 2f)
                        scale(s, s, pivot = Offset.Zero)
                    }) {
                        val b = body.getBounds()
                        val top = b.bottom - b.height * level
                        clipRect(left = b.left - 1f, top = top, right = b.right + 1f, bottom = b.bottom + 1f) {
                            drawPath(body, t.fg.copy(alpha = if (c.isDark) 0.55f else 0.75f))
                        }
                    }
                    drawAboIcon(icon, tint = c.iconMain, accent = c.iconAccent, softAlpha = 0.0f, accentSoftAlpha = 0.0f)
                }
        )
        Text("\u2066${number.fmt()}\u2069", style = Abo.type.amountLarge, color = c.ink)
        Text(label, style = Abo.type.bodySmall, color = c.inkMid, textAlign = TextAlign.Center, maxLines = 1)
    }
}

/** فاصل رأسي رفيع بين أرقام ملخّصة */
@Composable
fun VDivider(modifier: Modifier = Modifier) {
    Box(modifier.width(1.dp).fillMaxHeight().background(Abo.colors.outline))
}

/** مفتاح لوني صغير للرسوم (نقطة + نص) */
@Composable
fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(color))
        Text(text, style = Abo.type.caption, color = Abo.colors.inkMid)
    }
}
