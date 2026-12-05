package com.abosmra.app.ui

import com.abosmra.app.ui.screens.megabytes
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateFormatTest {
    @Test
    fun sizesShowOneDecimalWithLatinDigits() {
        assertEquals("0.0", megabytes(0))
        assertEquals("1.0", megabytes(1_048_576))
        assertEquals("12.4", megabytes(13_000_000))
        assertEquals("2.4", megabytes(2_556_933))
    }
}
