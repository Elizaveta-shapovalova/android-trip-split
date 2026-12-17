package com.example.tripsplit.model

data class Expense(
    val id: Long,
    val title: String,
    val amountCents: Long,
    val paidById: Long,
    val splitParticipantIds: List<Long>
)
