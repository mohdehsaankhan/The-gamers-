package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournament_notifications")
data class TournamentNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "Upcoming Match", "Registration Deadline", "General Announcement", "Admin Alert"
    val tournamentId: Int = 0,
    val isRead: Boolean = false
)
