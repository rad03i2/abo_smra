package com.abosmra.app.screenshots

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.data.UiPrefs
import com.abosmra.app.domain.AppState
import com.abosmra.app.ui.components.AboBottomBar
import com.abosmra.app.ui.components.Feedback
import com.abosmra.app.ui.components.LocalFeedback
import com.abosmra.app.ui.components.TabItem
import com.abosmra.app.ui.forms.Form
import com.abosmra.app.ui.forms.FormController
import com.abosmra.app.ui.forms.FormHost
import com.abosmra.app.ui.forms.LocalForms
import com.abosmra.app.ui.icons.AboIcons
import com.abosmra.app.ui.screens.CustomerDetailScreen
import com.abosmra.app.ui.screens.CustomersScreen
import com.abosmra.app.ui.screens.FactoriesScreen
import com.abosmra.app.ui.screens.FactoryDetailScreen
import com.abosmra.app.ui.screens.GalleryScreen
import com.abosmra.app.ui.screens.HomeScreen
import com.abosmra.app.ui.screens.LockScreen
import com.abosmra.app.ui.screens.OnboardingScreen
import com.abosmra.app.ui.screens.ReportsScreen
import com.abosmra.app.ui.screens.SettingsScreen
import com.abosmra.app.ui.screens.TrashScreen
import com.abosmra.app.ui.theme.Abo
import com.abosmra.app.ui.theme.AboTheme
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule

/**
 * أساس لقطات الشاشة: يرسم كل شاشة ببيانات تجريبية في الوضعين الفاتح والداكن.
 * لا تُحفَظ الصور إلا عند تشغيل مهمة recordRoborazziDebug (وإلا لا يحدث شيء).
 * الصور تُكتب في app/build/screenshots/<الوسم>.
 */
abstract class ScreenshotBase {
    @get:Rule
    val rule = createComposeRule()

    protected abstract val tag: String
    protected open val fontScale: Float = 1f
    protected open val reduceMotion: Boolean = true

    private val dark = mutableStateOf(false)

    protected val vm: AppViewModel by lazy {
        AppViewModel(ApplicationProvider.getApplicationContext<Application>())
    }
    protected val state: AppState get() = SampleData.state
    private val ui = UiPrefs(onboardingDone = true)

    // ------------------------------------------------------------------ أدوات

    @Composable
    private fun Harness(content: @Composable () -> Unit) {
        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current
        val feedback = remember { Feedback(snackbar, scope, haptic) }
        val forms = remember { FormController { } }
        AboTheme(dark = dark.value, fontScale = fontScale, reduceMotion = reduceMotion) {
            CompositionLocalProvider(LocalFeedback provides feedback, LocalForms provides forms) {
                Box(Modifier.fillMaxSize().background(Abo.colors.page)) { content() }
            }
        }
    }

    @Composable
    private fun WithTabs(route: String, content: @Composable () -> Unit) {
        val tabs = listOf(
            TabItem("home", stringResource(R.string.tab_home), AboIcons.Home, AboIcons.HomeFill),
            TabItem("customers", stringResource(R.string.tab_customers), AboIcons.Customers, AboIcons.CustomersFill),
            TabItem("factories", stringResource(R.string.tab_factories), AboIcons.Factory, AboIcons.FactoryFill),
            TabItem("reports", stringResource(R.string.tab_reports), AboIcons.Chart, AboIcons.ChartFill),
            TabItem("settings", stringResource(R.string.tab_settings), AboIcons.Settings, AboIcons.SettingsFill),
        )
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { content() }
            AboBottomBar(tabs, route, onSelect = {})
        }
    }

    private fun settle() {
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1_500)
        rule.waitForIdle()
    }

    private fun file(name: String) = "build/screenshots/$tag/${name}_${if (dark.value) "dark" else "light"}.png"

    private fun snap(name: String, wholeScreen: Boolean) {
        if (wholeScreen) captureScreenRoboImage(file(name)) else rule.onRoot().captureRoboImage(file(name))
    }

    /** يرسم المحتوى ويلتقط صورتين: فاتحة ثم داكنة */
    protected fun shoot(name: String, wholeScreen: Boolean = false, bothThemes: Boolean = true, content: @Composable () -> Unit) {
        rule.setContent { Harness(content) }
        settle()
        snap(name, wholeScreen)
        if (bothThemes) {
            dark.value = true
            settle()
            snap(name, wholeScreen)
        }
    }

    // ------------------------------------------------------------------ الشاشات

    protected fun home(s: AppState = state, name: String = "home") = shoot(name) {
        WithTabs("home") { HomeScreen(s, vm, ui, {}, {}, {}, {}, {}, {}) }
    }

    protected fun customers() = shoot("customers") {
        WithTabs("customers") { CustomersScreen(state, vm) {} }
    }

    protected fun customerDetail(id: Long, name: String) = shoot(name) {
        CustomerDetailScreen(id, state, vm) {}
    }

    protected fun factories() = shoot("factories") {
        WithTabs("factories") { FactoriesScreen(state, vm) {} }
    }

    protected fun factoryDetail() = shoot("factory_detail") {
        FactoryDetailScreen(1, state, vm) {}
    }

    protected fun reports() = shoot("reports") {
        WithTabs("reports") { ReportsScreen(state) {} }
    }

    protected fun settings() = shoot("settings") {
        WithTabs("settings") { SettingsScreen(state, vm, ui, FakeUpdateController(), {}, {}) }
    }

    protected fun gallery() = shoot("gallery") { GalleryScreen {} }

    protected fun trash() = shoot("trash") { TrashScreen(state, vm) {} }

    protected fun lock() = shoot("lock") { LockScreen(vm, ui.copy(lockEnabled = true)) }

    protected fun onboarding() = shoot("onboarding") { OnboardingScreen(SampleData.empty, vm) {} }

    protected fun form(name: String, form: Form, behind: String = "home") = shoot(name, wholeScreen = true) {
        WithTabs(behind) { HomeScreen(state, vm, ui, {}, {}, {}, {}, {}, {}) }
        FormHost(form, state, vm) {}
    }
}
