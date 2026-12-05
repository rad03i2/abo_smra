package com.abosmra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abosmra.app.AppViewModel
import com.abosmra.app.R
import com.abosmra.app.ui.components.AboBottomBar
import com.abosmra.app.ui.components.AboSnackbar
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
import com.abosmra.app.ui.theme.AboMotion
import com.abosmra.app.update.UpdateViewModel

/** إجراءات الاختصارات (الضغط المطوّل على أيقونة التطبيق) */
object ShortcutActions {
    const val SALE = "com.abosmra.app.action.SALE"
    const val PAYMENT = "com.abosmra.app.action.PAYMENT"
    const val REFILL = "com.abosmra.app.action.REFILL"
    const val CUSTOMER = "com.abosmra.app.action.CUSTOMER"
}

private enum class Stage { Loading, Lock, Onboarding, Main }

@Composable
fun AboApp(vm: AppViewModel, pendingAction: String?, onActionHandled: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val locked by vm.locked.collectAsStateWithLifecycle()

    // من يحدّث من النسخة 2.0 ولديه بيانات: لا حاجة لشاشة الترحيب
    LaunchedEffect(state.loaded, state.isEmpty, ui.onboardingDone) {
        if (state.loaded && !ui.onboardingDone && !state.isEmpty) vm.prefs.setOnboardingDone()
    }

    val stage = when {
        ui.lockEnabled && locked -> Stage.Lock
        !state.loaded -> Stage.Loading
        !ui.onboardingDone && state.isEmpty -> Stage.Onboarding
        else -> Stage.Main
    }
    Box(Modifier.fillMaxSize().background(Abo.colors.page)) {
        Crossfade(stage, animationSpec = tween(if (Abo.reduceMotion) 0 else AboMotion.MEDIUM), label = "stage") { s ->
            when (s) {
                Stage.Loading -> Box(Modifier.fillMaxSize())
                Stage.Lock -> LockScreen(vm, ui)
                Stage.Onboarding -> OnboardingScreen(state, vm) {}
                Stage.Main -> MainShell(vm, pendingAction, onActionHandled)
            }
        }
    }
}

private val TAB_ROUTES = listOf("home", "customers", "factories", "reports", "settings")

@Composable
private fun MainShell(vm: AppViewModel, pendingAction: String?, onActionHandled: () -> Unit) {
    val c = Abo.colors
    val state by vm.state.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    // محرّك التحديث على مستوى النشاط: لا يضيع التنزيل عند التنقل بين الشاشات
    val update: UpdateViewModel = viewModel()
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = route in TAB_ROUTES
    val reduce = Abo.reduceMotion
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val feedback = remember(snackbar, scope, haptic) { Feedback(snackbar, scope, haptic) }
    var form by remember { mutableStateOf<Form?>(null) }
    val forms = remember { FormController { form = it } }

    val tabs = listOf(
        TabItem("home", stringResource(R.string.tab_home), AboIcons.Home, AboIcons.HomeFill),
        TabItem("customers", stringResource(R.string.tab_customers), AboIcons.Customers, AboIcons.CustomersFill),
        TabItem("factories", stringResource(R.string.tab_factories), AboIcons.Factory, AboIcons.FactoryFill),
        TabItem("reports", stringResource(R.string.tab_reports), AboIcons.Chart, AboIcons.ChartFill),
        TabItem("settings", stringResource(R.string.tab_settings), AboIcons.Settings, AboIcons.SettingsFill),
    )

    fun goTab(r: String) {
        nav.navigate(r) {
            popUpTo("home") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // اختصارات أيقونة التطبيق
    LaunchedEffect(pendingAction) {
        if (pendingAction != null) {
            form = when (pendingAction) {
                ShortcutActions.SALE -> Form.Sale()
                ShortcutActions.PAYMENT -> Form.Payment()
                ShortcutActions.REFILL -> Form.Refill()
                ShortcutActions.CUSTOMER -> Form.Customer()
                else -> null
            }
            onActionHandled()
        }
    }

    fun isDetail(e: NavBackStackEntry?) = e?.destination?.route !in TAB_ROUTES
    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when {
            reduce -> EnterTransition.None
            isDetail(targetState) -> slideInHorizontally(tween(AboMotion.LONG, easing = AboMotion.EmphasizedDecelerate)) { sign * it / 3 } + fadeIn(tween(AboMotion.MEDIUM))
            else -> fadeIn(tween(AboMotion.MEDIUM))
        }
    }
    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (reduce) ExitTransition.None else fadeOut(tween(AboMotion.SHORT))
    }
    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (reduce) EnterTransition.None else fadeIn(tween(AboMotion.MEDIUM))
    }
    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when {
            reduce -> ExitTransition.None
            isDetail(initialState) -> slideOutHorizontally(tween(AboMotion.MEDIUM, easing = AboMotion.EmphasizedAccelerate)) { sign * it / 3 } + fadeOut(tween(AboMotion.MEDIUM))
            else -> fadeOut(tween(AboMotion.SHORT))
        }
    }

    CompositionLocalProvider(LocalFeedback provides feedback, LocalForms provides forms) {
        Scaffold(
            containerColor = c.page,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbar) { AboSnackbar(it) } },
            bottomBar = {
                AnimatedVisibility(
                    showBar,
                    enter = if (reduce) EnterTransition.None else slideInVertically(tween(AboMotion.MEDIUM)) { it } + fadeIn(),
                    exit = if (reduce) ExitTransition.None else slideOutVertically(tween(AboMotion.SHORT)) { it } + fadeOut(),
                ) {
                    AboBottomBar(tabs, route, onSelect = { goTab(it.route) })
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier.padding(padding).then(if (showBar) Modifier else Modifier.navigationBarsPadding()),
                enterTransition = enter,
                exitTransition = exit,
                popEnterTransition = popEnter,
                popExitTransition = popExit,
            ) {
                composable("home") {
                    HomeScreen(
                        state, vm, ui,
                        onOpenCustomer = { nav.navigate("customer/$it") },
                        onOpenFactory = { nav.navigate("factory/$it") },
                        goCustomers = { goTab("customers") },
                        goOverdue = { vm.showOverdueRequest.value = true; goTab("customers") },
                        goReports = { goTab("reports") },
                        goSettings = { goTab("settings") },
                    )
                }
                composable("customers") { CustomersScreen(state, vm) { nav.navigate("customer/$it") } }
                composable("factories") { FactoriesScreen(state, vm) { nav.navigate("factory/$it") } }
                composable("reports") { ReportsScreen(state) { nav.navigate("customer/$it") } }
                composable("settings") {
                    SettingsScreen(state, vm, ui, update, onOpenTrash = { nav.navigate("trash") }, onOpenGallery = { nav.navigate("gallery") })
                }
                composable("customer/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    CustomerDetailScreen(entry.arguments?.getLong("id") ?: 0L, state, vm) { nav.popBackStack() }
                }
                composable("factory/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    FactoryDetailScreen(entry.arguments?.getLong("id") ?: 0L, state, vm) { nav.popBackStack() }
                }
                composable("trash") { TrashScreen(state, vm) { nav.popBackStack() } }
                composable("gallery") { GalleryScreen { nav.popBackStack() } }
            }
        }
        FormHost(form, state, vm) { form = null }
    }
}
