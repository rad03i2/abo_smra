package com.abosmra.app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkVerifierTest {

    @Test
    fun sameSignerIsAccepted() {
        assertTrue(sameSigners(setOf("aa"), setOf("aa")))
        assertTrue(sameSigners(setOf("aa", "bb"), setOf("bb")))
        assertTrue(sameSigners(setOf("aa"), setOf("zz", "aa")))
    }

    @Test
    fun differentSignerIsRejected() {
        assertFalse(sameSigners(setOf("aa"), setOf("bb")))
        assertFalse(sameSigners(setOf("aa", "bb"), setOf("cc", "dd")))
    }

    @Test
    fun unreadableSignaturesAreLeftToTheSystemInstaller() {
        // النظام نفسه يرفض أي تحديث بتوقيع مختلف، فلا نمنع ما لا نستطيع قراءته
        assertTrue(sameSigners(emptySet(), setOf("aa")))
        assertTrue(sameSigners(setOf("aa"), emptySet()))
        assertTrue(sameSigners(emptySet(), emptySet()))
    }

    @Test
    fun errorMessagesExistForEveryError() {
        // كل سبب فشل يجب أن يُعرض للمستخدم برسالة عربية (يضمنها when الشامل في الواجهة)؛ نتأكد أن القائمة لم تتغير دون قصد
        assertEquals(
            listOf("NETWORK", "SERVER", "NO_RELEASE", "BAD_FILE", "WRONG_APP", "STORAGE", "BLOCKED", "UNKNOWN"),
            UpdateError.entries.map { it.name },
        )
    }
}
