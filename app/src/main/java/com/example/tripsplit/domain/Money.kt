package com.example.tripsplit.domain

import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

fun parseAmountCents(input: String): Long? {
    val normalized = input.filterNot(Char::isWhitespace).replace(',', '.')
    if (normalized.isEmpty()) return null
    return try {
        BigDecimal(normalized)
            .stripTrailingZeros()
            .setScale(2, RoundingMode.UNNECESSARY)
            .movePointRight(2)
            .longValueExact()
            .takeIf { it > 0L }
    } catch (_: NumberFormatException) {
        null
    } catch (_: ArithmeticException) {
        null
    }
}

fun formatMoney(amountCents: Long, currency: Currency): String {
    val amount = BigDecimal.valueOf(amountCents, 2)
    val formatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val formattedAmount = formatter.format(amount)
    return if (Locale.getDefault().language == "en") {
        "${currency.symbol}$formattedAmount"
    } else {
        "$formattedAmount ${currency.symbol}"
    }
}

fun parseExchangeRate(input: String): BigDecimal? {
    val normalized = input.filterNot(Char::isWhitespace).replace(',', '.')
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
