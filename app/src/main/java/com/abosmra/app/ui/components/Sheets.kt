package com.abosmra.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abosmra.app.R
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboShapes
import kotlinx.coroutines.launch

/** يتحكم بإغلاق الصفحة السفلية مع حركة الإخفاء */
class SheetController internal constructor(
    private val state: SheetState,
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val onDismiss: () -> Unit,
) {
    fun close() {
        scope.launch { state.hide() }.invokeOnCompletion { onDismiss() }
    }
}

/**
 * صفحة سفلية قياسية للنماذج: عنوان + محتوى قابل للتمرير + زر حفظ ثابت أسفلها.
 * زر الحفظ ينفّذ [onConfirm] ثم يغلق الصفحة بحركة ناعمة.
 */
@Composable
fun FormSheet(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    confirmKind: ButtonKind = ButtonKind.Primary,
    headerIcon: AboIcon? = null,
    headerTone: Tone = Tone.Primary,
    content: @Composable ColumnScope.(SheetController) -> Unit,
) {
    val c = Abo.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val controller = SheetController(state, scope, onDismiss)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = c.surface,
        contentColor = c.ink,
        shape = AboShapes.sheet,
        scrimColor = c.scrim,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.outlineStrong) },
    ) {
        Column(modifier.fillMaxWidth().imePadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (headerIcon != null) IconBadge(headerIcon, headerTone, size = 44.dp, iconSize = 24.dp, shape = AboShapes.md)
                Text(title, Modifier.weight(1f), style = Abo.type.headline, color = c.ink)
                IconAction(
                    com.abosmra.app.ui.icons.AboIcons.Close, stringResource(R.string.action_close),
                    onClick = { controller.close() }, tint = c.inkMid, background = c.surfaceAlt, size = 40.dp, iconSize = 20.dp,
                )
            }
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) { content(controller) }
            Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
                AboButton(
                    confirmText,
                    onClick = {
                        onConfirm()
                        controller.close()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    kind = confirmKind,
                    enabled = confirmEnabled,
                )
            }
        }
    }
}

/** صفحة سفلية للقوائم والاختيار والمحتوى الحر (بدون زر حفظ) */
@Composable
fun InfoSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(SheetController) -> Unit,
) {
    val c = Abo.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val controller = SheetController(state, scope, onDismiss)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = c.surface,
        contentColor = c.ink,
        shape = AboShapes.sheet,
        scrimColor = c.scrim,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.outlineStrong) },
    ) {
        Column(modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, Modifier.weight(1f), style = Abo.type.headline, color = c.ink)
                IconAction(
                    com.abosmra.app.ui.icons.AboIcons.Close, stringResource(R.string.action_close),
                    onClick = { controller.close() }, tint = c.inkMid, background = c.surfaceAlt, size = 40.dp, iconSize = 20.dp,
                )
            }
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { content(controller) }
        }
    }
}

/** قائمة خيارات في صفحة سفلية: اختيار واحد مع علامة على الخيار الحالي */
@Composable
fun OptionSheet(
    title: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Abo.colors
    InfoSheet(title = title, onDismiss = onDismiss) { ctl ->
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEachIndexed { i, label ->
                val on = i == selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(AboShapes.md)
                        .background(if (on) c.primarySoft else androidx.compose.ui.graphics.Color.Transparent)
                        .bounceClick(role = androidx.compose.ui.semantics.Role.RadioButton, scaleDown = 0.98f) {
                            onSelect(i)
                            ctl.close()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label, Modifier.weight(1f),
                        style = if (on) Abo.type.bodyStrong else Abo.type.body,
                        color = if (on) c.onPrimarySoft else c.ink,
                    )
                    if (on) com.abosmra.app.ui.icons.Glyph(com.abosmra.app.ui.icons.AboIcons.Check, null, size = 22.dp, tint = c.primary)
                }
            }
        }
    }
}
