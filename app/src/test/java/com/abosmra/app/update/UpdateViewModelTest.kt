package com.abosmra.app.update

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abosmra.app.ROBOLECTRIC_SDK
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/** الـ ViewModel يُنشأ عند كل فتح للتطبيق: يجب ألا ينهار، وألا يتصل بالشبكة، وأن ينظّف بقايا تنزيل سابق */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [ROBOLECTRIC_SDK])
class UpdateViewModelTest {

    @Test
    fun startsIdleWithoutTouchingTheNetworkAndCleansLeftovers() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val dir = File(app.cacheDir, "updates").apply { mkdirs() }
        File(dir, "AboSmra-3.0.apk").writeText("old")
        File(dir, "AboSmra-3.0.apk.part").writeText("half")

        val vm = UpdateViewModel(app)
        assertEquals(UpdateState.Idle, vm.state.value)

        val deadline = System.currentTimeMillis() + 5_000
        while (dir.list()!!.isNotEmpty() && System.currentTimeMillis() < deadline) Thread.sleep(10)
        assertTrue("بقايا التنزيل السابق تُحذف عند البدء", dir.list()!!.isEmpty())
        // ما زال خاملًا: لا شيء يحدث قبل أن يضغط المستخدم
        assertEquals(UpdateState.Idle, vm.state.value)
    }
}
