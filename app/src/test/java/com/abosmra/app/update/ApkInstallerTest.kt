package com.abosmra.app.update

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abosmra.app.ROBOLECTRIC_SDK
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** تسليم ملف التحديث لمثبّت النظام: مسار FileProvider والنوايا (أخطاؤها لا تظهر إلا على الهاتف الحقيقي) */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [ROBOLECTRIC_SDK])
class ApkInstallerTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    private fun updatesFile(name: String): File = File(app.cacheDir, "updates/$name").also {
        it.parentFile!!.mkdirs()
        it.writeText("x")
    }

    @Test
    fun installHandsTheFileToTheSystemInstallerThroughTheProvider() {
        val apk = updatesFile("AboSmra-3.2.apk")
        assertTrue(ApkInstaller.install(app, apk))
        val started = shadowOf(app).nextStartedActivity
        assertNotNull(started)
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertEquals("application/vnd.android.package-archive", started.type)
        // مسار المجلد المؤقت للتحديث معرَّف في file_paths.xml؛ حذفه يكسر التثبيت على الهاتف
        assertEquals("content://com.abosmra.app.fileprovider/updates/AboSmra-3.2.apk", started.data.toString())
        assertTrue(started.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }

    @Test
    fun filesOutsideTheSharedFoldersAreNeverExposed() {
        val secret = File(app.filesDir, "abosmra.db").also { it.writeText("x") }
        assertFalse(ApkInstaller.install(app, secret))
        assertNull(shadowOf(app).nextStartedActivity)
    }

    @Test
    fun allowIntentOpensThePhoneSettingsForThisApp() {
        val i = ApkInstaller.allowIntent(app)
        assertEquals(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, i.action)
        assertEquals("package:com.abosmra.app", i.data.toString())
    }

    @Test
    fun aFileThatIsNotAnApkIsRejected() {
        assertEquals(UpdateError.BAD_FILE, ApkVerifier.check(app, updatesFile("AboSmra-9.9.apk")))
    }
}
