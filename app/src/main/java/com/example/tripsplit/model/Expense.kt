package com.example.tripsplit.model

data class Expense(
    val id: String,
    val title: String,
    val amountCents: Long,
    val paidById: String,
    val splitParticipantIds: List<String>
)
