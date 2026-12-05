package com.abosmra.app.update

import org.json.JSONException
import org.json.JSONObject

/** معلومات إصدار منشور على GitHub */
data class ReleaseInfo(
    /** الوسم كما هو (مثل v3.1) */
    val tag: String,
    val version: Version,
    /** ملاحظات الإصدار كنص عادي جاهز للعرض (قد تكون فارغة) */
    val notes: String,
    val apkUrl: String,
    /** حجم الملف بالبايت إن عُرف */
    val sizeBytes: Long?,
    /** بصمة SHA-256 (16 خانة صغيرة) إن نشرتها GitHub مع الملف */
    val sha256: String?,
) {
    /** الرقم كما يقرؤه المستخدم: الوسم بلا حرف v (3.1، وكذلك 4.0 دون أن يصير 4) */
    val displayVersion: String get() = tag.removePrefix("v").removePrefix("V")
}

private val SAFE_TAG = Regex("^[A-Za-z0-9._-]{1,40}$")
private val SHA256_HEX = Regex("^[0-9a-fA-F]{64}$")

/** يقرأ ردّ `GET /repos/{owner}/{repo}/releases/latest`. يرمي [UpdateException] إن لم يكن صالحًا. */
fun parseRelease(json: String): ReleaseInfo {
    val root = try {
        JSONObject(json)
    } catch (e: JSONException) {
        throw UpdateException(UpdateError.SERVER, "bad json", e)
    }
    if (root.optBoolean("draft") || root.optBoolean("prerelease")) throw UpdateException(UpdateError.NO_RELEASE, "draft or prerelease")

    val tag = root.optString("tag_name").trim()
    val version = Version.parse(tag)
    if (!SAFE_TAG.matches(tag) || version == null) throw UpdateException(UpdateError.SERVER, "bad tag")

    val assets = root.optJSONArray("assets")
    var chosen: JSONObject? = null
    if (assets != null) {
        for (i in 0 until assets.length()) {
            val a = assets.optJSONObject(i) ?: continue
            val name = a.optString("name")
            if (name == UpdateConfig.APK_NAME) {
                chosen = a
                break
            }
            if (chosen == null && name.endsWith(".apk", ignoreCase = true)) chosen = a
        }
    }
    val asset = chosen ?: throw UpdateException(UpdateError.NO_RELEASE, "no apk asset")

    val url = asset.optString("browser_download_url")
    if (!UrlPolicy.isAllowed(url)) throw UpdateException(UpdateError.BLOCKED, "asset url")

    val size = asset.optLong("size", -1L).takeIf { it > 0 }
    val digest = asset.optString("digest").removePrefix("sha256:").takeIf { SHA256_HEX.matches(it) }?.lowercase()

    return ReleaseInfo(tag, version, cleanNotes(root.optString("body")), url, size, digest)
}

/** يحوّل ملاحظات Markdown إلى نص عادي مرتب: بلا رموز عناوين ولا خط عريض، وقوائم بنقاط */
fun cleanNotes(markdown: String, maxChars: Int = 1_500): String {
    val lines = markdown.replace("\r\n", "\n").replace('\r', '\n').lines().map { raw ->
        var l = raw.trim()
        l = l.replace(Regex("^#{1,6}\\s*"), "")
        l = l.replace(Regex("^[-*+]\\s+"), "• ")
        l = l.replace(Regex("\\[([^\\]]*)]\\([^)]*\\)"), "$1")
        l.replace("**", "").replace("__", "").replace("`", "")
    }
    val out = StringBuilder()
    var blanks = 0
    for (l in lines) {
        if (l.isEmpty()) {
            blanks++
            if (blanks == 1 && out.isNotEmpty()) out.append('\n')
        } else {
            blanks = 0
            out.append(l).append('\n')
        }
    }
    val text = out.toString().trim()
    return if (text.length > maxChars) text.take(maxChars).trimEnd() + "…" else text
}

/** رقم الإصدار من رابط التحويل `.../releases/tag/v3.1` (احتياط إن تعذّرت واجهة البرمجة) */
fun tagFromReleaseLocation(location: String): String? {
    val marker = "/releases/tag/"
    val i = location.indexOf(marker)
    if (i < 0) return null
    val tag = location.substring(i + marker.length).substringBefore('?').substringBefore('#').trimEnd('/')
    return tag.takeIf { SAFE_TAG.matches(it) && Version.parse(it) != null }
}
