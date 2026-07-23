package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.MatchEntity
import com.example.data.entities.PaymentEntity
import com.example.data.entities.AntiCheatReportEntity
import com.example.data.entities.TournamentNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GamersDao {

    // --- USERS ---
    @Query("SELECT * FROM users ORDER BY username ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("UPDATE users SET status = :status WHERE uid = :uid")
    suspend fun updateUserStatus(uid: String, status: String)


    // --- TOURNAMENTS ---
    @Query("SELECT * FROM tournaments ORDER BY scheduledTime DESC")
    fun getAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Int): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Delete
    suspend fun deleteTournament(tournament: TournamentEntity)


    // --- MATCHES ---
    @Query("SELECT * FROM matches ORDER BY scheduledTime ASC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY matchNumber ASC")
    fun getMatchesForTournament(tournamentId: Int): Flow<List<MatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Delete
    suspend fun deleteMatch(match: MatchEntity)


    // --- PAYMENTS ---
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)


    // --- ANTI-CHEAT ---
    @Query("SELECT * FROM anti_cheat_reports ORDER BY detectedTime DESC")
    fun getAllAntiCheatReports(): Flow<List<AntiCheatReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAntiCheatReport(report: AntiCheatReportEntity): Long

    @Update
    suspend fun updateAntiCheatReport(report: AntiCheatReportEntity)

    @Delete
    suspend fun deleteAntiCheatReport(report: AntiCheatReportEntity)


    // --- TOURNAMENT NOTIFICATIONS ---
    @Query("SELECT * FROM tournament_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<TournamentNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: TournamentNotificationEntity): Long

    @Update
    suspend fun updateNotification(notification: TournamentNotificationEntity)

    @Delete
    suspend fun deleteNotification(notification: TournamentNotificationEntity)

    @Query("DELETE FROM tournament_notifications")
    suspend fun clearAllNotifications()
}
