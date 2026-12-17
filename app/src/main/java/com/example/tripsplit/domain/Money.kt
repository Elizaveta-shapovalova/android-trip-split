package com.example.tripsplit.domain

import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import java.math.BigDecimal
import java.math.RoundingMode

fun parseAmountCents(input: String): Long? {
    val normalized = input.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return try {
        BigDecimal(normalized)
            .setScale(2, RoundingMode.UNNECESSARY)
            .movePointRight(2)
            .longValueExact()
    } catch (_: NumberFormatException) {
        null
    } catch (_: ArithmeticException) {
        null
    }
}

fun formatMoney(amountCents: Long, currency: Currency = Currency.RUB): String =
    BigDecimal.valueOf(amountCents, 2).toPlainString() + " ${currency.symbol}"

fun parseExchangeRate(input: String): BigDecimal? {
    val normalized = input.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return try {
        BigDecimal(normalized).takeIf { it > BigDecimal.ZERO }
    } catch (_: NumberFormatException) {
        null
    }
}

fun convertExpenses(
    expenses: List<Expense>,
    exchangeRate: BigDecimal
): List<Expense>? {
    if (exchangeRate <= BigDecimal.ZERO) return null
    return try {
        expenses.map { expense ->
            expense.copy(
                amountCents = BigDecimal.valueOf(expense.amountCents)
                    .multiply(exchangeRate)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact()
            )
        }
    } catch (_: ArithmeticException) {
        null
    }
}
