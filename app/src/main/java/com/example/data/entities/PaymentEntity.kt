package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userUid: String,
    val username: String,
    val tournamentId: Int,
    val tournamentTitle: String,
    val amount: Double,
    val paymentType: String, // "Entry Fee", "Prize Payout"
    val transactionId: String,
    val status: String, // "Pending", "Approved", "Rejected"
    val timestamp: Long = System.currentTimeMillis()
)
