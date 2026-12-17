package com.example.tripsplit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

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

    @Test
    fun parsesAndFormatsDeterministicRandomWholeRubles() {
        val random = Random(731)

        repeat(100) {
            val rubles = random.nextLong(from = 0L, until = 1_000_001L)

            assertEquals(rubles * 100L, parseAmountCents(rubles.toString()))
            assertEquals("$rubles.00 ₽", formatMoney(rubles * 100L))
        }
    }
}
