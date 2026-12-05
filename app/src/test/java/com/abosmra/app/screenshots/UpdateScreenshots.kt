package com.abosmra.app.screenshots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abosmra.app.ROBOLECTRIC_SDK
import com.abosmra.app.ui.screens.UpdateCard
import com.abosmra.app.update.ReleaseInfo
import com.abosmra.app.update.UpdateError
import com.abosmra.app.update.UpdateState
import com.abosmra.app.update.Version
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

private val SAMPLE_RELEASE = ReleaseInfo(
    tag = "v3.2",
    version = Version.of(3, 2),
    notes = "• تحسينات في سرعة فتح الشاشات.\n• إصلاح مشكلات صغيرة في كشف الحساب.\n• ألوان أوضح في الوضع الداكن.",
    apkUrl = "https://github.com/rad03i2/abo_smra/releases/download/v3.2/AboSmra.apk",
    sizeBytes = 13_000_000,
    sha256 = null,
)

private class Variant(val state: UpdateState, val canInstall: Boolean = true, val backupTip: Boolean = false)

private val ROW_A = listOf(
    Variant(UpdateState.Idle),
    Variant(UpdateState.Checking),
    Variant(UpdateState.UpToDate),
    Variant(UpdateState.Available(SAMPLE_RELEASE), backupTip = true),
)

private val ROW_B = listOf(
    Variant(UpdateState.Downloading(SAMPLE_RELEASE, 5_200_000, 13_000_000)),
    Variant(UpdateState.Ready(SAMPLE_RELEASE, File("AboSmra-3.2.apk")), canInstall = true),
    Variant(UpdateState.Ready(SAMPLE_RELEASE, File("AboSmra-3.2.apk")), canInstall = false, backupTip = true),
    Variant(UpdateState.Failed(UpdateError.NETWORK)),
    Variant(UpdateState.Failed(UpdateError.WRONG_APP, SAMPLE_RELEASE)),
)

/** كل حالات بطاقة «تحديث التطبيق» في الوضعين الفاتح والداكن (هاتف 360×… عادي) */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w360dp-h2100dp-xhdpi")
class UpdateScreenshots : ScreenshotBase() {
    override val tag = "update"

    @Test fun statesA() = stack("update_a", ROW_A)
    @Test fun statesB() = stack("update_b", ROW_B)

    private fun stack(name: String, items: List<Variant>) = shoot(name) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items.forEach { UpdateCard(it.state, "3.1", it.canInstall, it.backupTip, {}, {}, {}, {}, {}, {}) }
        }
    }
}

/** الأسوأ: خط 130% وعرض 320 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w320dp-h2600dp-xhdpi")
class UpdateLargeFontScreenshots : ScreenshotBase() {
    override val tag = "update130"
    override val fontScale = 1.3f

    @Test fun statesA() = stack("update_a", ROW_A)
    @Test fun statesB() = stack("update_b", ROW_B)

    private fun stack(name: String, items: List<Variant>) = shoot(name) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items.forEach { UpdateCard(it.state, "3.1", it.canInstall, it.backupTip, {}, {}, {}, {}, {}, {}) }
        }
    }
}

/** شاشة الإعدادات كاملة (طويلة جدًا) لرؤية موضع بطاقة التحديث بين «البيانات» و«حول التطبيق» */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w360dp-h3300dp-xhdpi")
class SettingsFullScreenshots : ScreenshotBase() {
    override val tag = "settingsfull"

    @Test fun settingsScreen() = settings()
}
