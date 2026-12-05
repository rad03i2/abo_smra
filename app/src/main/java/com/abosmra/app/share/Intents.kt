package com.abosmra.app.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.abosmra.app.domain.normalizeIraqMobile
import com.abosmra.app.domain.whatsappLink
import java.io.File

/** فتح تطبيقات الهاتف الأخرى. التطبيق نفسه لا يتصل بالإنترنت: هذه مجرد نوايا (Intents) يفتحها النظام. */
object Contact {

    private fun start(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

    fun dial(ctx: Context, phone: String): Boolean =
        start(ctx, Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone.trim()))))

    fun sms(ctx: Context, phone: String, body: String): Boolean =
        start(
            ctx,
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(phone.trim()))).putExtra("sms_body", body),
        )

    /** false إن لم يكن الرقم رقم موبايل عراقيًا صالحًا أو لم يوجد تطبيق يفتح الرابط */
    fun whatsapp(ctx: Context, phone: String, body: String): Boolean {
        val intl = normalizeIraqMobile(phone) ?: return false
        return start(ctx, Intent(Intent.ACTION_VIEW, Uri.parse(whatsappLink(intl, body))))
    }

    fun shareText(ctx: Context, chooserTitle: String, text: String): Boolean {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        return start(ctx, Intent.createChooser(send, chooserTitle))
    }

    fun shareFile(ctx: Context, file: File, mime: String, chooserTitle: String): Boolean {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return start(ctx, Intent.createChooser(send, chooserTitle).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }
}
