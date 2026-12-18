package com.example.tripsplit.model

data class Transfer(
    val fromId: String,
    val toId: String,
    val amountCents: Long
)
