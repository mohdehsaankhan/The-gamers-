package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uid: String, // Free Fire UID
    val username: String, // In-game name
    val email: String,
    val status: String, // "Active", "Suspended", "Banned"
    val role: String, // "Player", "VIP", "Moderator"
    val points: Int = 0,
    val balance: Double = 0.0, // In-app wallet
    val phone: String = "",
    val password: String = "pass123",
    val joinedAt: Long = System.currentTimeMillis()
)
