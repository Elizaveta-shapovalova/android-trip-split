package com.example.tripsplit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun parsesWholeAndFractionalAmounts() {
        assertEquals(1200L, parseAmountCents("12"))
        assertEquals(1230L, parseAmountCents("12,3"))
        assertEquals(1234L, parseAmountCents("12.34"))
    }

    @Test
    fun rejectsInvalidPrecisionAndOverflow() {
        assertNull(parseAmountCents("1.234"))
        assertNull(parseAmountCents("92233720368547758.08"))
        assertNull(parseAmountCents(" "))
    }

    @Test
    fun formatsCentsAsRubles() {
        assertEquals("123.45 ₽", formatMoney(12345L))
    }
}
