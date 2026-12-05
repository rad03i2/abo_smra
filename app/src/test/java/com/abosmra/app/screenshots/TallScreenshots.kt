package com.abosmra.app.screenshots

import com.abosmra.app.ROBOLECTRIC_SDK
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** شاشة طويلة جدًا (360×2200): لرؤية كامل محتوى الشاشات الطويلة في صورة واحدة */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w360dp-h2200dp-xhdpi")
class TallScreenshots : ScreenshotBase() {
    override val tag = "tall"

    @Test fun homeScreen() = home(state, "home")
    @Test fun customersList() = customers()
    @Test fun customerOverdue() = customerDetail(1, "customer_overdue")
    @Test fun customerAging() = customerDetail(2, "customer_aging")
    @Test fun factoryDetailScreen() = factoryDetail()
    @Test fun reportsScreen() = reports()
    @Test fun settingsScreen() = settings()
    @Test fun galleryScreen() = gallery()
}
