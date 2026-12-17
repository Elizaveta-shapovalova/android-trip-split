package com.example.tripsplit.model

data class Transfer(
    val fromId: Long,
    val toId: Long,
    val amountCents: Long
)
