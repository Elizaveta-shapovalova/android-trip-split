package com.example.tripsplit.domain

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

fun formatMoney(amountCents: Long): String =
    BigDecimal.valueOf(amountCents, 2).toPlainString() + " ₽"
