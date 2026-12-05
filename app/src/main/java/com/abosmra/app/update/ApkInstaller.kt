package com.abosmra.app.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File

/** تسليم ملف التحديث إلى مثبّت النظام (يطلب من المستخدم التأكيد دائمًا) */
object ApkInstaller {

    /** هل سمح المستخدم لهذا التطبيق بتثبيت التطبيقات (يُمنح من إعدادات الهاتف مرة واحدة) */
    fun canInstall(ctx: Context): Boolean = ctx.packageManager.canRequestPackageInstalls()

    /** شاشة إعدادات الهاتف الخاصة بهذا التطبيق لتفعيل «السماح بالتثبيت» */
    fun allowIntent(ctx: Context): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${ctx.packageName}".toUri())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun openAllowSettings(ctx: Context): Boolean = start(ctx, allowIntent(ctx))

    /** يفتح شاشة التثبيت للملف. false إن تعذّر ذلك. */
    fun install(ctx: Context, apk: File): Boolean {
        val uri = try {
            FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", apk)
        } catch (e: IllegalArgumentException) {
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, APK_MIME)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return start(ctx, intent)
    }

    private fun start(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

    private const val APK_MIME = "application/vnd.android.package-archive"
}
