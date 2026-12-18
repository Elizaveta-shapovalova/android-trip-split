package com.example.tripsplit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import java.math.BigDecimal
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

    @Test
    fun formatsAmountsUsingSelectedCurrency() {
        assertEquals("12.34 ₽", formatMoney(1234L, Currency.RUB))
        assertEquals("12.34 €", formatMoney(1234L, Currency.EUR))
        assertEquals("12.34 $", formatMoney(1234L, Currency.USD))
        assertEquals("12.34 ¥", formatMoney(1234L, Currency.CNY))
    }

    @Test
    fun parsesOnlyPositiveExchangeRates() {
        assertEquals(BigDecimal("0.92"), parseExchangeRate("0,92"))
        assertNull(parseExchangeRate("0"))
        assertNull(parseExchangeRate("-1"))
        assertNull(parseExchangeRate("invalid"))
    }

    @Test
    fun convertsExpenseAmountsAndRoundsToMinorUnits() {
        val expenses = listOf(
            Expense("lunch", "Lunch", 1000L, "a", listOf("a", "b")),
            Expense("coffee", "Coffee", 105L, "b", listOf("a", "b"))
        )

        assertEquals(
            listOf(
                expenses[0].copy(amountCents = 920L),
                expenses[1].copy(amountCents = 97L)
            ),
            convertExpenses(expenses, BigDecimal("0.92"))
        )
        assertEquals(1000L, expenses[0].amountCents)
    }

    @Test
    fun rejectsInvalidRatesAndAmountsThatOverflow() {
        val expense = Expense("large", "Large", Long.MAX_VALUE, "a", listOf("a"))

        assertNull(convertExpenses(listOf(expense), BigDecimal.ZERO))
        assertNull(convertExpenses(listOf(expense), BigDecimal("2")))
    }
}
