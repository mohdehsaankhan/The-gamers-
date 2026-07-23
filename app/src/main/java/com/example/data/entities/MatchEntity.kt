package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tournamentId: Int,
    val matchNumber: Int,
    val map: String, // "Bermuda", "Purgatory", "Kalahari", "Alpine"
    val scheduledTime: Long,
    val status: String, // "Scheduled", "Live", "Completed"
    val lobbyId: String,
    val lobbyPassword: String,
    val winnerName: String = "",
    val finalScore: String = "",
    val rankings: String = "",
    val screenshotVerificationStatus: String = "Pending", // "Pending", "Verified", "Flagged_Mismatch", "Flagged_Cheater"
    val screenshotWinnerName: String = "",
    val screenshotWinnerKills: Int = 0,
    val screenshotDiscrepancyLog: String = "",
    val screenshotImageResourceName: String = "" // "img_victory_screenshot_1" or "img_victory_screenshot_2"
)
