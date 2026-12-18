package com.example.tripsplit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trip_sessions")
data class TripSessionEntity(
    @PrimaryKey val id: String,
    val currencyCode: String
)
