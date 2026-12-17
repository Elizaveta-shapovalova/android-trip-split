package com.example.tripsplit.model

enum class Currency(
    val code: String,
    val symbol: String
) {
    RUB("RUB", "₽"),
    EUR("EUR", "€"),
    USD("USD", "$"),
    CNY("CNY", "¥")
}
