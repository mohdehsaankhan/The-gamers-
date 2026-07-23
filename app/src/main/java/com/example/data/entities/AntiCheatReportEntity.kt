package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anti_cheat_reports")
data class AntiCheatReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userUid: String,
    val username: String,
    val reason: String, // e.g. "Aimbot, ESP, Wallhack, Speedhack"
    val riskScore: Int, // 1 to 100
    val matchId: Int, // Refers to match id
    val matchNumber: Int,
    val status: String, // "Flagged", "Investigating", "Banned", "Dismissed"
    val detectedTime: Long = System.currentTimeMillis()
)
