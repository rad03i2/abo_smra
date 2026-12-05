package com.abosmra.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.fmt
import com.abosmra.app.ui.components.AboButton
import com.abosmra.app.ui.components.ButtonKind
import com.abosmra.app.ui.components.MoneyField
import com.abosmra.app.ui.components.Stepper
import com.abosmra.app.ui.components.VSpace
import com.abosmra.app.ui.forms.toPlainInput
import com.abosmra.app.ui.icons.AboIcon
import com.abosmra.app.ui.icons.AboIllustrations
import com.abosmra.app.ui.icons.Glyph
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.ui.theme.AboShapes
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(state: AppState, vm: AppViewModel, onFinish: () -> Unit) {
    val c = Abo.colors
    val s = state.settings
    val pager = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var salePrice by remember { mutableStateOf(s.salePrice.toPlainInput()) }
    var refillCost by remember { mutableStateOf(s.refillCost.toPlainInput()) }
    var openingFull by remember { mutableIntStateOf(s.openingFull) }
    var openingEmpty by remember { mutableIntStateOf(s.openingEmpty) }
    val last = pager.currentPage == 2

    fun finish(save: Boolean) {
        if (save) {
            vm.saveSettings(
                s.copy(
                    salePrice = salePrice.toDoubleOrNull() ?: s.salePrice,
                    refillCost = refillCost.toDoubleOrNull() ?: s.refillCost,
                    openingFull = openingFull,
                    openingEmpty = openingEmpty,
                )
            )
        }
        vm.prefs.setOnboardingDone()
        onFinish()
    }

    Column(Modifier.fillMaxSize().background(c.page).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.End) {
            if (!last) {
                AboButton(
                    stringResource(R.string.action_skip), { finish(save = false) },
                    kind = ButtonKind.Ghost, size = com.abosmra.app.ui.components.ButtonSize.Small,
                )
            } else {
                Box(Modifier.height(40.dp))
            }
        }
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (page) {
                    0 -> Page(AboIllustrations.Welcome, R.string.onb_welcome_title, R.string.onb_welcome_body, 220)
                    1 -> {
                        Page(AboIllustrations.Prices, R.string.onb_prices_title, R.string.onb_prices_body, 150)
                        VSpace(18.dp)
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            MoneyField(stringResource(R.string.set_sale_price), salePrice, { salePrice = it }, s.currency)
                            MoneyField(stringResource(R.string.set_refill_cost), refillCost, { refillCost = it }, s.currency)
                            Stepper(stringResource(R.string.set_opening_full), openingFull, { openingFull = it })
                            Stepper(stringResource(R.string.set_opening_empty), openingEmpty, { openingEmpty = it })
                        }
                        VSpace(16.dp)
                    }
                    else -> Page(AboIllustrations.Backup, R.string.onb_backup_title, R.string.onb_backup_body, 220)
                }
            }
        }
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Dots(pager.currentPage, 3)
            VSpace(16.dp)
            AboButton(
                stringResource(if (last) R.string.action_start else R.string.action_next),
                { if (last) finish(save = true) else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                Modifier.fillMaxWidth(),
                kind = if (last) ButtonKind.Flame else ButtonKind.Primary,
            )
        }
    }
}

@Composable
private fun Page(illustration: AboIcon, title: Int, body: Int, size: Int) {
    val c = Abo.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Glyph(
            illustration, null, size = size.dp, tint = c.iconMain, accent = c.iconAccent,
            softAlpha = if (c.isDark) 0.2f else 0.13f, accentSoftAlpha = if (c.isDark) 0.26f else 0.2f,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(stringResource(title), style = Abo.type.display, color = c.ink, textAlign = TextAlign.Center)
        Text(stringResource(body), style = Abo.type.body, color = c.inkMid, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Dots(current: Int, count: Int) {
    val c = Abo.colors
    val desc = stringResource(R.string.cd_page_indicator, (current + 1).fmt(), count.fmt())
    Row(Modifier.semantics { contentDescription = desc }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(count) { i ->
            val on = i == current
            val w by animateDpAsState(if (on) 26.dp else 8.dp, AboMotion.gentle(), label = "dotW")
            val col by animateColorAsState(if (on) c.flame else c.outlineStrong, label = "dotC")
            Box(Modifier.width(w).height(8.dp).clip(AboShapes.pill).background(col))
        }
    }
}
