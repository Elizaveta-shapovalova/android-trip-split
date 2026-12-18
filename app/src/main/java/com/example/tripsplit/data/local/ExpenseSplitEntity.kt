package com.example.tripsplit.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "expense_splits",
    primaryKeys = ["sessionId", "expenseId", "participantId"],
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["sessionId", "id"],
            childColumns = ["sessionId", "expenseId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ParticipantEntity::class,
            parentColumns = ["sessionId", "id"],
            childColumns = ["sessionId", "participantId"]
        )
    ],
    indices = [
        Index(value = ["sessionId", "expenseId"]),
        Index(value = ["sessionId", "participantId"])
    ]
)
data class ExpenseSplitEntity(
    val sessionId: String,
    val expenseId: String,
    val participantId: String,
    val position: Int
)
