package com.abosmra.app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** مقارنة أرقام الإصدارات: هي ما يقرّر هل «يوجد تحديث» أم لا */
class VersionTest {

    private fun v(s: String) = Version.parse(s)!!

    @Test
    fun parsesPlainAndPrefixedAndSuffixed() {
        assertEquals(Version.of(3, 1), v("3.1"))
        assertEquals(Version.of(3, 1), v("v3.1"))
        assertEquals(Version.of(3, 1), v("V3.1"))
        assertEquals(Version.of(3, 1), v(" v3.1 "))
        assertEquals(Version.of(3, 1), v("3.1-test.2"))
        assertEquals(Version.of(3, 1, 2), v("v3.1.2"))
        assertEquals(Version.of(4), v("4"))
    }

    @Test
    fun trailingZerosDoNotMatter() {
        assertEquals(v("3.1"), v("3.1.0"))
        assertEquals(v("3"), v("3.0.0"))
        assertEquals(0, v("3.1").compareTo(v("3.1.0.0")))
        assertEquals(v("3.1").hashCode(), v("3.1.0").hashCode())
        assertEquals("3.1", v("3.1.0").toString())
    }

    @Test
    fun ordersNumericallyNotAsText() {
        val ascending = listOf("2.9", "3.0", "3.0.1", "3.1", "3.2", "3.9", "3.10", "3.11", "4.0", "10.0").map(::v)
        for (i in ascending.indices) for (j in ascending.indices) {
            val expected = i.compareTo(j)
            assertEquals("${ascending[i]} ? ${ascending[j]}", expected, ascending[i].compareTo(ascending[j]).coerceIn(-1, 1))
        }
    }

    @Test
    fun newerThanChecksUsedByTheUpdater() {
        assertTrue(v("3.1") > v("3.0"))
        assertTrue(v("v3.1") > v("3.0"))
        assertTrue(!(v("3.0") > v("3.0")))
        assertTrue(!(v("3.0") > v("3.1")))
        assertTrue(v("3.10") > v("3.9"))
    }

    @Test
    fun rejectsGarbage() {
        assertNull(Version.parse(""))
        assertNull(Version.parse("v"))
        assertNull(Version.parse("abc"))
        assertNull(Version.parse("."))
        assertNull(Version.parse("..."))
        assertNull(Version.parse("latest"))
        assertNull(Version.parse("99999999999.1")) // أكبر من Int
        assertNotNull(Version.parse("0"))
    }
}
