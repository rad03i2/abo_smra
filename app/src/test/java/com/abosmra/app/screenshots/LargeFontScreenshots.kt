package com.abosmra.app.screenshots

import com.abosmra.app.ROBOLECTRIC_SDK
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abosmra.app.ui.forms.Form
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** خط مكبَّر 130% على شاشة صغيرة (320×640): أسوأ حالة لتقطّع النصوص */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w320dp-h640dp-xhdpi")
class LargeFontScreenshots : ScreenshotBase() {
    override val tag = "font130"
    override val fontScale = 1.3f

    @Test fun homeScreen() = home(state, "home")
    @Test fun customersList() = customers()
    @Test fun customerOverdue() = customerDetail(1, "customer_overdue")
    @Test fun factoriesList() = factories()
    @Test fun reportsScreen() = reports()
    @Test fun settingsScreen() = settings()
    @Test fun formSale() = form("form_sale", Form.Sale(customerId = 2))
    @Test fun formPayment() = form("form_payment", Form.Payment(customerId = 1))
}
