package com.example.tripsplit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

class MoneyTest {
    @Test
    fun parsesWholeAndFractionalAmounts() {
        assertEquals(1200L, parseAmountCents("12"))
        assertEquals(1230L, parseAmountCents("12,3"))
        assertEquals(1234L, parseAmountCents("12.34"))
        assertEquals(150000L, parseAmountCents("1 500,00"))
        assertEquals(1050L, parseAmountCents("10.500"))
    }

    @Test
    fun rejectsInvalidPrecisionOverflowAndNonPositiveAmounts() {
        assertNull(parseAmountCents("1.234"))
        assertNull(parseAmountCents("92233720368547758.08"))
        assertNull(parseAmountCents(" "))
        assertNull(parseAmountCents("0"))
        assertNull(parseAmountCents("-1"))
    }

    @Test
    fun formatsCentsAsRubles() {
        assertEquals(expectedMoneyFormat(12345L, Currency.RUB), formatMoney(12345L, Currency.RUB))
    }

    @Test
    fun parsesAndFormatsDeterministicRandomWholeRubles() {
        val random = Random(731)

        repeat(100) {
            val rubles = random.nextLong(from = 1L, until = 1_000_001L)

            assertEquals(rubles * 100L, parseAmountCents(rubles.toString()))
            assertEquals(
                expectedMoneyFormat(rubles * 100L, Currency.RUB),
                formatMoney(rubles * 100L, Currency.RUB)
            )
        }
    }

    @Test
    fun formatsAmountsUsingSelectedCurrency() {
        Currency.values().forEach { currency ->
            assertEquals(
                expectedMoneyFormat(1234L, currency),
                formatMoney(1234L, currency)
            )
        }
    }

    @Test
    fun formatsSymbolPositionAccordingToDefaultLanguage() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            assertEquals("$1,305.00", formatMoney(130500L, Currency.USD))

            Locale.setDefault(Locale.GERMANY)
            assertEquals("1.305,00 $", formatMoney(130500L, Currency.USD))
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    private fun expectedMoneyFormat(amountCents: Long, currency: Currency): String =
        NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(BigDecimal.valueOf(amountCents, 2)).let { formattedAmount ->
            if (Locale.getDefault().language == "en") {
                "${currency.symbol}$formattedAmount"
            } else {
                "$formattedAmount ${currency.symbol}"
            }
        }

    @Test
    fun parsesOnlyPositiveExchangeRates() {
        assertEquals(BigDecimal("0.92"), parseExchangeRate("0,92"))
        assertEquals(BigDecimal("1500.00"), parseExchangeRate("1 500,00"))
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
