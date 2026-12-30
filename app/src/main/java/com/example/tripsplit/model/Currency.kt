package com.example.tripsplit.model

import java.util.Locale

enum class Currency(
    val code: String,
    val symbol: String
) {
    RUB("RUB", "₽"),
    EUR("EUR", "€"),
    USD("USD", "$"),
    CNY("CNY", "¥");

    companion object {
        fun defaultForLocale(locale: Locale = Locale.getDefault()): Currency =
            when (locale.country.uppercase()) {
                "RU" -> RUB
                "CN" -> CNY
                "US" -> USD
                else -> EUR
            }
    }
}
