package com.example.tripsplit.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ParticipantEntity::class,
            parentColumns = ["sessionId", "id"],
            childColumns = ["sessionId", "paidById"]
        ),
        ForeignKey(
            entity = TripSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId", "paidById"]),
        Index(value = ["sessionId", "id"], unique = true)
    ]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amountCents: Long,
    val paidById: String,
    val sessionId: String,
    val position: Int
)
