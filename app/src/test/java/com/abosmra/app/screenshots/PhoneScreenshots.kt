package com.abosmra.app.screenshots

import com.abosmra.app.ROBOLECTRIC_SDK
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abosmra.app.ui.forms.Form
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** شاشة هاتف عادية (360×800) عربية من اليمين لليسار */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = "ar-rIQ-ldrtl-w360dp-h800dp-xhdpi")
class PhoneScreenshots : ScreenshotBase() {
    override val tag = "phone"

    @Test fun homeScreen() = home(state, "home")
    @Test fun homeLowStock() = home(SampleData.lowStockState, "home_low_stock")
    @Test fun homeEmpty() = home(SampleData.empty, "home_empty")
    @Test fun customersList() = customers()
    @Test fun customerOverdue() = customerDetail(1, "customer_overdue")
    @Test fun customerAging() = customerDetail(2, "customer_aging")
    @Test fun customerSettled() = customerDetail(4, "customer_settled")
    @Test fun factoriesList() = factories()
    @Test fun factoryDetailScreen() = factoryDetail()
    @Test fun reportsScreen() = reports()
    @Test fun settingsScreen() = settings()
    @Test fun galleryScreen() = gallery()
    @Test fun trashScreen() = trash()
    @Test fun lockScreen() = lock()
    @Test fun onboardingScreen() = onboarding()

    @Test fun formSale() = form("form_sale", Form.Sale(customerId = 2))
    @Test fun formPayment() = form("form_payment", Form.Payment(customerId = 1))
    @Test fun formRefill() = form("form_refill", Form.Refill(factoryId = 1))
    @Test fun formCustomer() = form("form_customer", Form.Customer())
    @Test fun formDayClose() = form("form_day_close", Form.DayClose)
    @Test fun formReminder() = form("form_reminder", Form.Reminder(1))
    @Test fun formStatement() = form("form_statement", Form.Statement(2))
}
