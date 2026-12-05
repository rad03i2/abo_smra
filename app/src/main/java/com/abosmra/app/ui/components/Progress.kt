package com.abosmra.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.LocalReduceMotion

/**
 * شريط تقدّم رفيع بأطراف مستديرة. يمتلئ من اليمين في الواجهة العربية.
 * [progress] بين 0 و1، أو null حين لا يُعرف المقدار (شريط يتحرك ذهابًا وإيابًا؛ ثابت إن فُعّل «تقليل الحركة»).
 */
@Composable
fun AboProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    description: String? = null,
    height: Dp = 10.dp,
) {
    val c = Abo.colors
    val reduce = LocalReduceMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shown by animateFloatAsState(progress?.coerceIn(0f, 1f) ?: 0f, AboMotion.tweenMedium(reduce), label = "progress")
    val sweep = if (progress == null && !reduce) {
        rememberInfiniteTransition(label = "indeterminate")
            .animateFloat(0f, 1f, infiniteRepeatable(tween(1_300, easing = LinearEasing), RepeatMode.Reverse), label = "sweep").value
    } else 0.5f

    val track = c.outline
    val fill = c.primaryContainer
    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = if (progress == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
                if (description != null) contentDescription = description
            },
    ) {
        val corner = CornerRadius(size.height / 2f)
        drawRoundRect(track, size = size, cornerRadius = corner)
        if (progress != null) {
            val len = if (shown > 0f) maxOf(size.width * shown, size.height) else 0f
            bar(0f, len, rtl, fill, corner)
        } else {
            val len = size.width * INDETERMINATE_SHARE
            bar((size.width - len) * sweep, len, rtl, fill, corner)
        }
    }
}

private const val INDETERMINATE_SHARE = 0.32f

/** يرسم جزءًا من الشريط يبدأ بعد [startPx] من بداية الاتجاه (يمين في العربية) وطوله [lenPx] */
private fun DrawScope.bar(startPx: Float, lenPx: Float, rtl: Boolean, color: androidx.compose.ui.graphics.Color, corner: CornerRadius) {
    if (lenPx <= 0f) return
    val left = if (rtl) size.width - startPx - lenPx else startPx
    drawRoundRect(color, topLeft = Offset(left, 0f), size = Size(lenPx, size.height), cornerRadius = corner)
}
