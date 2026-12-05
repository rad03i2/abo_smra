package com.abosmra.app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** المصدر الوحيد المسموح: HTTPS ومضيفات GitHub الرسمية. كل رابط (وكل تحويل) يمرّ من هنا. */
class UrlPolicyTest {

    @Test
    fun allowsGithubHttps() {
        assertTrue(UrlPolicy.isAllowed("https://github.com/rad03i2/abo_smra/releases/latest/download/AboSmra.apk"))
        assertTrue(UrlPolicy.isAllowed("https://api.github.com/repos/rad03i2/abo_smra/releases/latest"))
        assertTrue(UrlPolicy.isAllowed("https://objects.githubusercontent.com/github-production-release-asset/1/2?X-Amz-Signature=abc&response-content-type=application%2Foctet-stream"))
        assertTrue(UrlPolicy.isAllowed("https://release-assets.githubusercontent.com/github-production-release-asset/1/2"))
        assertTrue(UrlPolicy.isAllowed("HTTPS://GITHUB.COM/x"))
        assertTrue(UrlPolicy.isAllowed("https://github.com:443/x"))
    }

    @Test
    fun rejectsPlainHttpAndOtherSchemes() {
        assertFalse(UrlPolicy.isAllowed("http://github.com/x"))
        assertFalse(UrlPolicy.isAllowed("ftp://github.com/x"))
        assertFalse(UrlPolicy.isAllowed("file:///sdcard/AboSmra.apk"))
        assertFalse(UrlPolicy.isAllowed("//github.com/x"))
    }

    @Test
    fun rejectsLookalikeHosts() {
        assertFalse(UrlPolicy.isAllowed("https://evil.example/github.com"))
        assertFalse(UrlPolicy.isAllowed("https://github.com.evil.example/x"))
        assertFalse(UrlPolicy.isAllowed("https://notgithub.com/x"))
        assertFalse(UrlPolicy.isAllowed("https://evilgithubusercontent.com/x"))
        assertFalse(UrlPolicy.isAllowed("https://githubusercontent.com/x"))
        assertFalse(UrlPolicy.isAllowed("https://x.githubusercontent.com.evil.example/x"))
        assertFalse(UrlPolicy.isAllowed("https://gist.github.com/x"))
        assertFalse(UrlPolicy.isAllowed("https://github.com@evil.example/x"))
    }

    @Test
    fun rejectsCredentialsAndOddPorts() {
        assertFalse(UrlPolicy.isAllowed("https://user:pw@github.com/x"))
        assertFalse(UrlPolicy.isAllowed("https://github.com:8443/x"))
        assertFalse(UrlPolicy.isAllowed("https://github.com:80/x"))
    }

    @Test
    fun rejectsEmptyAndMalformed() {
        assertFalse(UrlPolicy.isAllowed(""))
        assertFalse(UrlPolicy.isAllowed("not a url"))
        assertFalse(UrlPolicy.isAllowed("https://"))
        assertFalse(UrlPolicy.isAllowed("https://github.com/a b"))
    }
}
