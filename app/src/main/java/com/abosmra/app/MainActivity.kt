package com.abosmra.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abosmra.app.data.ThemeMode
import com.abosmra.app.domain.ArabicLatin
import com.abosmra.app.ui.AboApp
import com.abosmra.app.ui.theme.AboTheme

class MainActivity : FragmentActivity() {

    private val vm: AppViewModel by viewModels()
    private val pendingAction = mutableStateOf<String?>(null)
    private var stoppedAt = 0L

    /** عربي بأرقام لاتينية: جمع عربي صحيح في النصوص وأرقام 0-9 ثابتة على كل الأجهزة */
    override fun attachBaseContext(newBase: Context) {
        val cfg = Configuration(newBase.resources.configuration)
        cfg.setLocale(ArabicLatin)
        cfg.setLayoutDirection(ArabicLatin)
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !vm.state.value.loaded }
        if (savedInstanceState == null) pendingAction.value = intent?.action

        setContent {
            val ui by vm.ui.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (ui.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // رأس الشاشات كحلي دائمًا → أيقونات شريط الحالة فاتحة؛ شريط التنقل يتبع السمة
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                )
                onDispose { }
            }
            // عند تفعيل القفل: إخفاء المحتوى في شاشة التطبيقات الأخيرة
            SideEffect { hideInRecents(ui.lockEnabled) }

            AboTheme(dark = dark, fontScale = ui.fontScale, reduceMotion = ui.reduceMotion || systemReducedMotion()) {
                AboApp(vm, pendingAction.value) { pendingAction.value = null }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingAction.value = intent.action
    }

    override fun onStop() {
        stoppedAt = SystemClock.elapsedRealtime()
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        // قفل تلقائي بعد مهلة قصيرة من مغادرة التطبيق (حتى لا يُقفل أثناء حفظ نسخة أو مشاركة)
        if (stoppedAt != 0L && SystemClock.elapsedRealtime() - stoppedAt > LOCK_GRACE_MS) vm.lockIfEnabled()
    }

    private fun hideInRecents(hide: Boolean) {
        if (Build.VERSION.SDK_INT >= 33) {
            setRecentsScreenshotEnabled(!hide)
        } else if (hide) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    /** المستخدم أوقف حركات النظام من إعدادات الهاتف */
    private fun systemReducedMotion(): Boolean =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

    private companion object {
        const val LOCK_GRACE_MS = 30_000L
    }
}
