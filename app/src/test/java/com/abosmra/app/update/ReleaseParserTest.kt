package com.abosmra.app.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ReleaseParserTest {

    private fun sample(): String =
        javaClass.classLoader!!.getResourceAsStream("update/latest_release.json")!!.use { it.readBytes().toString(Charsets.UTF_8) }

    private fun failure(json: String): UpdateError {
        try {
            parseRelease(json)
        } catch (e: UpdateException) {
            return e.error
        }
        fail("كان يجب أن يُرفض")
        error("unreachable")
    }

    private fun release(
        tag: String = "v3.2",
        draft: Boolean = false,
        prerelease: Boolean = false,
        body: String = "",
        assets: List<JSONObject> = listOf(asset()),
    ): String = JSONObject()
        .put("tag_name", tag).put("draft", draft).put("prerelease", prerelease).put("body", body)
        .put("assets", JSONArray(assets)).toString()

    private fun asset(
        name: String = "AboSmra.apk",
        url: String = "https://github.com/rad03i2/abo_smra/releases/download/v3.2/$name",
        size: Long = 2_700_000,
        digest: String? = "sha256:" + "ab".repeat(32),
    ): JSONObject = JSONObject().put("name", name).put("browser_download_url", url).put("size", size).apply {
        if (digest != null) put("digest", digest)
    }

    @Test
    fun readsTheRealGithubResponse() {
        val r = parseRelease(sample())
        assertEquals("v3.0", r.tag)
        assertEquals(Version.of(3, 0), r.version)
        assertEquals("https://github.com/rad03i2/abo_smra/releases/download/v3.0/AboSmra.apk", r.apkUrl)
        assertEquals(2_535_525L, r.sizeBytes)
        assertEquals("ff2b0a94e38e9853fbdec428ba1b967ae9fe828e1dbcd835a74f05c097463bc6", r.sha256)
        assertTrue(r.notes.startsWith("إعادة بناء كاملة"))
        assertTrue(r.notes.contains("• تصميم جديد بالكامل"))
        assertFalse("لا رموز Markdown في ما يُعرض", r.notes.contains("**") || r.notes.contains("###"))
    }

    @Test
    fun displayVersionKeepsTheTrailingZero() {
        assertEquals("3.0", parseRelease(sample()).displayVersion)
        assertEquals("4.0", parseRelease(release(tag = "v4.0")).displayVersion)
        assertEquals("3.1", parseRelease(release(tag = "3.1")).displayVersion)
        assertEquals("3.1.2", parseRelease(release(tag = "V3.1.2")).displayVersion)
    }

    @Test
    fun draftsAndPrereleasesAreNotUpdates() {
        assertEquals(UpdateError.NO_RELEASE, failure(release(draft = true)))
        assertEquals(UpdateError.NO_RELEASE, failure(release(prerelease = true)))
    }

    @Test
    fun needsAnApkAsset() {
        assertEquals(UpdateError.NO_RELEASE, failure(release(assets = emptyList())))
        assertEquals(UpdateError.NO_RELEASE, failure(release(assets = listOf(asset(name = "notes.txt")))))
        assertEquals(UpdateError.NO_RELEASE, failure("""{"tag_name":"v3.2","draft":false,"prerelease":false}"""))
    }

    @Test
    fun prefersTheNamedApkOverOthers() {
        val json = release(assets = listOf(asset(name = "other.apk"), asset(name = "AboSmra.apk")))
        assertTrue(parseRelease(json).apkUrl.endsWith("/AboSmra.apk"))
        val onlyOther = release(assets = listOf(asset(name = "app-release.apk")))
        assertTrue(parseRelease(onlyOther).apkUrl.endsWith("/app-release.apk"))
    }

    @Test
    fun refusesDownloadLinksOutsideGithub() {
        assertEquals(UpdateError.BLOCKED, failure(release(assets = listOf(asset(url = "https://evil.example/AboSmra.apk")))))
        assertEquals(UpdateError.BLOCKED, failure(release(assets = listOf(asset(url = "http://github.com/x/AboSmra.apk")))))
        assertEquals(UpdateError.BLOCKED, failure(release(assets = listOf(asset(url = "")))))
    }

    @Test
    fun refusesBadTagsAndBadJson() {
        assertEquals(UpdateError.SERVER, failure(release(tag = "")))
        assertEquals(UpdateError.SERVER, failure(release(tag = "latest")))
        assertEquals(UpdateError.SERVER, failure(release(tag = "../../x")))
        assertEquals(UpdateError.SERVER, failure(release(tag = "v3.1 rc")))
        assertEquals(UpdateError.SERVER, failure(release(tag = "v" + "1".repeat(60))))
        assertEquals(UpdateError.SERVER, failure("<html>rate limited</html>"))
        assertEquals(UpdateError.SERVER, failure(""))
    }

    @Test
    fun digestAndSizeAreOptional() {
        val noDigest = parseRelease(release(assets = listOf(asset(digest = null))))
        assertNull(noDigest.sha256)
        assertNull(parseRelease(release(assets = listOf(asset(digest = "sha1:" + "a".repeat(40))))).sha256)
        assertNull(parseRelease(release(assets = listOf(asset(digest = "sha256:xyz")))).sha256)
        assertNull(parseRelease(release(assets = listOf(asset(size = 0)))).sizeBytes)
        assertEquals("AB".repeat(32).lowercase(), parseRelease(release(assets = listOf(asset(digest = "sha256:" + "AB".repeat(32))))).sha256)
    }

    // ---------------------------------------------------------------- الملاحظات
    @Test
    fun notesBecomeReadablePlainText() {
        val md = "## الجديد\r\n- **تحديث** التطبيق\r\n* رابط [هنا](https://example.com) و `رمز`\r\n\r\n\r\n\r\nنهاية"
        assertEquals("الجديد\n• تحديث التطبيق\n• رابط هنا و رمز\n\nنهاية", cleanNotes(md))
        assertEquals("", cleanNotes("   \n\n "))
    }

    @Test
    fun longNotesAreTruncated() {
        val text = cleanNotes("س".repeat(5_000), maxChars = 100)
        assertEquals(101, text.length)
        assertTrue(text.endsWith("…"))
    }

    // ---------------------------------------------------------------- رابط التحويل (احتياط)
    @Test
    fun readsTheTagFromTheRedirectLocation() {
        assertEquals("v3.1", tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/v3.1"))
        assertEquals("v3.1", tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/v3.1?x=1"))
        assertEquals("v3.1", tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/v3.1/"))
        assertNull(tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases"))
        assertNull(tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/"))
        assertNull(tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/nightly"))
        assertNull(tagFromReleaseLocation("https://github.com/rad03i2/abo_smra/releases/tag/v3.1%2F..%2Fx"))
    }
}
