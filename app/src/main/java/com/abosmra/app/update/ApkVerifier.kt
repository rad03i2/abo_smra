package com.abosmra.app.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.security.MessageDigest

/** هل يشترك الملف الجديد مع التطبيق المثبَّت في توقيع واحد على الأقل؟ (فارغ = تعذّرت القراءة فنترك القرار لنظام التثبيت) */
fun sameSigners(installed: Set<String>, candidate: Set<String>): Boolean =
    installed.isEmpty() || candidate.isEmpty() || installed.any { it in candidate }

/**
 * فحص ملف التحديث قبل عرض شاشة التثبيت: نفس التطبيق، رقم إصدار أحدث، ونفس توقيع التطبيق المثبَّت.
 * (نظام أندرويد نفسه يرفض أي تحديث بتوقيع مختلف؛ هذا فحص مبكر برسالة واضحة.)
 */
object ApkVerifier {

    /** null إن كان الملف سليمًا، وإلا سبب الرفض */
    fun check(ctx: Context, apk: File): UpdateError? {
        val pm = ctx.packageManager
        val archive = try {
            pm.getPackageArchiveInfo(apk.path, flags())
        } catch (e: Exception) {
            null
        } ?: return UpdateError.BAD_FILE

        if (archive.packageName != ctx.packageName) return UpdateError.WRONG_APP

        val installed = try {
            pm.getPackageInfo(ctx.packageName, flags())
        } catch (e: Exception) {
            return null // لا نستطيع المقارنة؛ يتولاها نظام التثبيت
        }
        if (PackageInfoCompat.getLongVersionCode(archive) <= PackageInfoCompat.getLongVersionCode(installed)) return UpdateError.WRONG_APP
        if (!sameSigners(signerHashes(installed), signerHashes(archive))) return UpdateError.WRONG_APP
        return null
    }

    @Suppress("DEPRECATION")
    private fun flags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

    @Suppress("DEPRECATION")
    private fun signerHashes(info: PackageInfo): Set<String> {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val s = info.signingInfo ?: return emptySet()
            if (s.hasMultipleSigners()) s.apkContentsSigners else s.signingCertificateHistory
        } else {
            info.signatures
        } ?: return emptySet()
        return signatures.mapTo(HashSet()) { sig ->
            MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }
}
