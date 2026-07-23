package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val gameMode: String, // "Solo", "Duo", "Squad"
    val entryFee: Double,
    val prizePool: Double,
    val slotsTotal: Int,
    val slotsFilled: Int,
    val status: String, // "Upcoming", "Ongoing", "Completed"
    val scheduledTime: Long,
    val firstPrize: Double,
    val secondPrize: Double,
    val thirdPrize: Double,
    val prizeDistributed: Boolean = false
)
