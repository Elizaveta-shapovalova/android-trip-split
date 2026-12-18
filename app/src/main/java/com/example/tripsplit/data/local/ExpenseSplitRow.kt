package com.example.tripsplit.data.local

import androidx.room.Embedded

data class ExpenseSplitRow(
    @Embedded(prefix = "expense_")
    val expense: ExpenseEntity,
    val participantId: String?,
    val splitPosition: Int?
)
