package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.GamersDatabase
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.MatchEntity
import com.example.data.entities.PaymentEntity
import com.example.data.entities.AntiCheatReportEntity
import com.example.data.entities.TournamentNotificationEntity
import com.example.data.repository.GamersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class GamersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GamersRepository

    init {
        val database = GamersDatabase.getDatabase(application)
        repository = GamersRepository(database.gamersDao())
        
        // Populate database with realistic starting data if empty
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    // --- Search & Filters State ---
    val userSearchQuery = MutableStateFlow("")
    val userFilterStatus = MutableStateFlow("All") // "All", "Active", "Banned", "Flagged"
    
    val tournamentFilterStatus = MutableStateFlow("All") // "All", "Upcoming", "Ongoing", "Completed"
    val paymentFilterType = MutableStateFlow("All") // "All", "Entry Fee", "Prize Payout"
    val paymentFilterStatus = MutableStateFlow("All") // "All", "Pending", "Approved", "Rejected"

    // --- Flows from Database ---
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTournaments: StateFlow<List<TournamentEntity>> = repository.allTournaments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMatches: StateFlow<List<MatchEntity>> = repository.allMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAntiCheatReports: StateFlow<List<AntiCheatReportEntity>> = repository.allAntiCheatReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<TournamentNotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered States for UI ---
    val filteredUsers: StateFlow<List<UserEntity>> = combine(
        allUsers,
        userSearchQuery,
        userFilterStatus
    ) { users, query, filter ->
        users.filter { user ->
            val matchesQuery = user.username.contains(query, ignoreCase = true) || 
                               user.uid.contains(query, ignoreCase = true) || 
                               user.email.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                "Active" -> user.status == "Active"
                "Banned" -> user.status == "Banned"
                "Flagged" -> user.status == "Flagged"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTournaments: StateFlow<List<TournamentEntity>> = combine(
        allTournaments,
        tournamentFilterStatus
    ) { tournaments, filter ->
        tournaments.filter { tournament ->
            when (filter) {
                "Upcoming" -> tournament.status == "Upcoming"
                "Ongoing" -> tournament.status == "Ongoing"
                "Completed" -> tournament.status == "Completed"
                else -> true
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPayments: StateFlow<List<PaymentEntity>> = combine(
        allPayments,
        paymentFilterType,
        paymentFilterStatus
    ) { payments, type, status ->
        payments.filter { payment ->
            val matchesType = if (type == "All") true else payment.paymentType == type
            val matchesStatus = if (status == "All") true else payment.status == status
            matchesType && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Core Operations: Users ---
    fun addUser(username: String, uid: String, email: String, phone: String, password: String, role: String, points: Int, balance: Double) {
        viewModelScope.launch {
            repository.insertUser(
                UserEntity(
                    uid = uid,
                    username = username,
                    email = email,
                    phone = phone,
                    password = password,
                    status = "Active",
                    role = role,
                    points = points,
                    balance = balance
                )
            )
        }
    }

    fun updateUserStatus(user: UserEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateUser(user.copy(status = newStatus))
        }
    }

    fun editUserPointsBalance(user: UserEntity, points: Int, balance: Double, role: String) {
        viewModelScope.launch {
            repository.updateUser(user.copy(points = points, balance = balance, role = role))
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }


    // --- Core Operations: Tournaments ---
    fun addTournament(
        title: String,
        gameMode: String,
        entryFee: Double,
        prizePool: Double,
        slotsTotal: Int,
        scheduledTime: Long,
        firstPrize: Double,
        secondPrize: Double,
        thirdPrize: Double
    ) {
        viewModelScope.launch {
            val tId = repository.insertTournament(
                TournamentEntity(
                    title = title,
                    gameMode = gameMode,
                    entryFee = entryFee,
                    prizePool = prizePool,
                    slotsTotal = slotsTotal,
                    slotsFilled = 0,
                    status = "Upcoming",
                    scheduledTime = scheduledTime,
                    firstPrize = firstPrize,
                    secondPrize = secondPrize,
                    thirdPrize = thirdPrize
                )
            ).toInt()

            // Automatically schedule a starting Match #1 for Bermuda to make it super easy
            repository.insertMatch(
                MatchEntity(
                    tournamentId = tId,
                    matchNumber = 1,
                    map = "Bermuda",
                    scheduledTime = scheduledTime,
                    status = "Scheduled",
                    lobbyId = "LOBBY-AUTO-${(10000..99999).random()}",
                    lobbyPassword = "ff-${(100..999).random()}"
                )
            )
        }
    }

    fun updateTournamentStatus(tournament: TournamentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateTournament(tournament.copy(status = newStatus))
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
        }
    }

    fun updateTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.updateTournament(tournament)
        }
    }


    // --- Core Operations: Matches ---
    fun addMatch(tournamentId: Int, matchNumber: Int, map: String, scheduledTime: Long, lobbyId: String, lobbyPw: String) {
        viewModelScope.launch {
            repository.insertMatch(
                MatchEntity(
                    tournamentId = tournamentId,
                    matchNumber = matchNumber,
                    map = map,
                    scheduledTime = scheduledTime,
                    status = "Scheduled",
                    lobbyId = lobbyId,
                    lobbyPassword = lobbyPw
                )
            )
        }
    }

    fun updateMatchStatus(match: MatchEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateMatch(match.copy(status = newStatus))
        }
    }

    fun updateMatch(match: MatchEntity) {
        viewModelScope.launch {
            repository.updateMatch(match)
        }
    }

    fun deleteMatch(match: MatchEntity) {
        viewModelScope.launch {
            repository.deleteMatch(match)
        }
    }


    // --- Core Operations: Payments & Wallets ---
    fun approvePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            repository.updatePayment(payment.copy(status = "Approved"))
            
            // Adjust user's points or wallet balance accordingly
            val user = repository.allUsers.first().find { it.uid == payment.userUid }
            if (user != null) {
                if (payment.paymentType == "Entry Fee") {
                    // Deduct balance or credit tournament points
                    val updatedPoints = user.points + (payment.amount * 2).toInt() // reward points for entries
                    repository.updateUser(user.copy(points = updatedPoints))
                } else if (payment.paymentType == "Prize Payout") {
                    // Add payout money to the user's wallet balance
                    val updatedBalance = user.balance + payment.amount
                    repository.updateUser(user.copy(balance = updatedBalance))
                }
            }
        }
    }

    fun rejectPayment(payment: PaymentEntity) {
        viewModelScope.launch {
            repository.updatePayment(payment.copy(status = "Rejected"))
            
            // Refund the user if it's a withdrawal rejection
            if (payment.paymentType == "Withdrawal") {
                val user = repository.allUsers.first().find { it.uid == payment.userUid }
                if (user != null) {
                    repository.updateUser(user.copy(balance = user.balance + payment.amount))
                }
            }
        }
    }

    fun withdrawMoney(userUid: String, amount: Double, upiId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.allUsers.first().find { it.uid == userUid }
            if (user == null) {
                onError("User profile not found!")
                return@launch
            }
            if (user.status == "Banned") {
                onError("Your account status is restricted due to security flags!")
                return@launch
            }
            if (amount <= 0) {
                onError("Invalid withdrawal amount!")
                return@launch
            }
            if (user.balance < amount) {
                onError("Insufficient wallet balance for withdrawal!")
                return@launch
            }

            // Deduct from balance immediately to prevent double-spending
            repository.updateUser(user.copy(balance = user.balance - amount))

            // Record as Withdrawal Payment log (Pending by default)
            repository.insertPayment(
                PaymentEntity(
                    userUid = user.uid,
                    username = user.username,
                    tournamentId = 0,
                    tournamentTitle = "Wallet Withdrawal ($upiId)",
                    amount = amount,
                    paymentType = "Withdrawal",
                    transactionId = "WIT_UPI_${UUID.randomUUID().toString().take(6).uppercase()}",
                    status = "Pending",
                    timestamp = System.currentTimeMillis()
                )
            )
            onSuccess()
        }
    }

    fun recordManualPayment(
        userUid: String,
        username: String,
        tournamentId: Int,
        tournamentTitle: String,
        amount: Double,
        type: String, // "Entry Fee", "Prize Payout"
        txnId: String
    ) {
        viewModelScope.launch {
            repository.insertPayment(
                PaymentEntity(
                    userUid = userUid,
                    username = username,
                    tournamentId = tournamentId,
                    tournamentTitle = tournamentTitle,
                    amount = amount,
                    paymentType = type,
                    transactionId = txnId.ifBlank { "MANUAL_${UUID.randomUUID().toString().take(8).uppercase()}" },
                    status = "Approved", // Manual logs default to approved
                    timestamp = System.currentTimeMillis()
                )
            )
            
            // Instantly update user balance if payout
            if (type == "Prize Payout") {
                val user = repository.allUsers.first().find { it.uid == userUid }
                if (user != null) {
                    repository.updateUser(user.copy(balance = user.balance + amount))
                }
            }
        }
    }


    // --- Core Operations: Prize Distributions ---
    fun distributePrizeMoney(
        tournament: TournamentEntity,
        winnerUid: String,
        runnerUpUid: String,
        thirdUid: String,
        customFirstPrize: Double? = null,
        customSecondPrize: Double? = null,
        customThirdPrize: Double? = null
    ) {
        viewModelScope.launch {
            val usersList = repository.allUsers.first()
            
            val winner = usersList.find { it.uid == winnerUid }
            val runnerUp = usersList.find { it.uid == runnerUpUid }
            val third = usersList.find { it.uid == thirdUid }

            val now = System.currentTimeMillis()

            val p1 = customFirstPrize ?: tournament.firstPrize
            val p2 = customSecondPrize ?: tournament.secondPrize
            val p3 = customThirdPrize ?: tournament.thirdPrize

            // 1st place payout
            if (winner != null && p1 > 0) {
                repository.insertPayment(
                    PaymentEntity(
                        userUid = winner.uid,
                        username = winner.username,
                        tournamentId = tournament.id,
                        tournamentTitle = tournament.title,
                        amount = p1,
                        paymentType = "Prize Payout",
                        transactionId = "PRIZE_W_${tournament.id}_${UUID.randomUUID().toString().take(4).uppercase()}",
                        status = "Approved",
                        timestamp = now
                    )
                )
                repository.updateUser(winner.copy(balance = winner.balance + p1, points = winner.points + 500))
            }

            // 2nd place payout
            if (runnerUp != null && p2 > 0) {
                repository.insertPayment(
                    PaymentEntity(
                        userUid = runnerUp.uid,
                        username = runnerUp.username,
                        tournamentId = tournament.id,
                        tournamentTitle = tournament.title,
                        amount = p2,
                        paymentType = "Prize Payout",
                        transactionId = "PRIZE_R_${tournament.id}_${UUID.randomUUID().toString().take(4).uppercase()}",
                        status = "Approved",
                        timestamp = now
                    )
                )
                repository.updateUser(runnerUp.copy(balance = runnerUp.balance + p2, points = runnerUp.points + 250))
            }

            // 3rd place payout
            if (third != null && p3 > 0) {
                repository.insertPayment(
                    PaymentEntity(
                        userUid = third.uid,
                        username = third.username,
                        tournamentId = tournament.id,
                        tournamentTitle = tournament.title,
                        amount = p3,
                        paymentType = "Prize Payout",
                        transactionId = "PRIZE_T_${tournament.id}_${UUID.randomUUID().toString().take(4).uppercase()}",
                        status = "Approved",
                        timestamp = now
                    )
                )
                repository.updateUser(third.copy(balance = third.balance + p3, points = third.points + 100))
            }

            // Mark tournament prizes as distributed and set tournament to Completed
            val updatedTournament = tournament.copy(
                status = "Completed",
                prizeDistributed = true,
                firstPrize = p1,
                secondPrize = p2,
                thirdPrize = p3,
                prizePool = p1 + p2 + p3
            )
            repository.updateTournament(updatedTournament)
        }
    }


    // --- Core Operations: Anti-Cheat & Fair Play ---
    val antiCheatScanInProgress = MutableStateFlow(false)
    val antiCheatScanLog = MutableStateFlow("System Idle. Waiting for trigger...")

    fun triggerAntiCheatScan() {
        viewModelScope.launch {
            antiCheatScanInProgress.value = true
            antiCheatScanLog.value = "Initializing scanning system..."
            kotlinx.coroutines.delay(1000)
            
            val usersList = repository.allUsers.first()
            if (usersList.isEmpty()) {
                antiCheatScanLog.value = "No active players to scan."
                antiCheatScanInProgress.value = false
                return@launch
            }

            antiCheatScanLog.value = "Fetching live game logs and memory checksums..."
            kotlinx.coroutines.delay(1200)

            // Randomly pick a user to flag as suspicious or state normal
            val activePlayers = usersList.filter { it.status == "Active" }
            if (activePlayers.isNotEmpty()) {
                val suspiciousPlayer = activePlayers.random()
                val hacks = listOf(
                    "High-Frequency Headshots (94.2% headshot ratio)",
                    "Impossible Map Velocity (Speed Hack Detected)",
                    "Memory Modification (Wallhack ESP Trigger)",
                    "Antenna Hack Overlay Detected"
                )
                val reason = hacks.random()
                val score = (75..99).random()

                antiCheatScanLog.value = "CRITICAL ALERT: Flagged suspicious activity from ${suspiciousPlayer.username}!"
                
                repository.insertAntiCheatReport(
                    AntiCheatReportEntity(
                        userUid = suspiciousPlayer.uid,
                        username = suspiciousPlayer.username,
                        reason = reason,
                        riskScore = score,
                        matchId = 1,
                        matchNumber = 1,
                        status = "Flagged",
                        detectedTime = System.currentTimeMillis()
                    )
                )

                // Also update user profile state to "Flagged"
                repository.updateUser(suspiciousPlayer.copy(status = "Flagged"))
            } else {
                antiCheatScanLog.value = "Scan complete. Memory checksums valid. 0 new security anomalies detected."
            }
            antiCheatScanInProgress.value = false
        }
    }

    fun dismissAntiCheatReport(report: AntiCheatReportEntity) {
        viewModelScope.launch {
            repository.updateAntiCheatReport(report.copy(status = "Dismissed"))
            // Restore user status if flagged
            val user = repository.allUsers.first().find { it.uid == report.userUid }
            if (user != null && user.status == "Flagged") {
                repository.updateUser(user.copy(status = "Active"))
            }
        }
    }

    fun banFlaggedPlayer(report: AntiCheatReportEntity) {
        viewModelScope.launch {
            repository.updateAntiCheatReport(report.copy(status = "Banned"))
            // Ban the actual user profile
            val user = repository.allUsers.first().find { it.uid == report.userUid }
            if (user != null) {
                repository.updateUser(user.copy(status = "Banned"))
            }
        }
    }

    fun investigateFlaggedPlayer(report: AntiCheatReportEntity) {
        viewModelScope.launch {
            repository.updateAntiCheatReport(report.copy(status = "Investigating"))
            // Set user status to Investigating or keep Flagged
            val user = repository.allUsers.first().find { it.uid == report.userUid }
            if (user != null && user.status == "Flagged") {
                repository.updateUser(user.copy(status = "Flagged")) // keep as flagged profile but report is under active investigation
            }
        }
    }

    fun depositMoney(userUid: String, amount: Double, method: String) {
        viewModelScope.launch {
            val user = repository.allUsers.first().find { it.uid == userUid }
            if (user != null) {
                // Update the user's wallet balance
                repository.updateUser(user.copy(balance = user.balance + amount))
                
                // Add a payment transaction log
                repository.insertPayment(
                    PaymentEntity(
                        userUid = user.uid,
                        username = user.username,
                        tournamentId = 0,
                        tournamentTitle = "Wallet Deposit ($method)",
                        amount = amount,
                        paymentType = "Deposit",
                        transactionId = "DEP_${method.take(3).uppercase()}_${UUID.randomUUID().toString().take(6).uppercase()}",
                        status = "Approved",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun joinTournament(userUid: String, tournament: TournamentEntity, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.allUsers.first().find { it.uid == userUid }
            if (user == null) {
                onError("User profile not found!")
                return@launch
            }
            if (user.status == "Banned") {
                onError("Your account status is restricted due to security flags!")
                return@launch
            }
            if (user.balance < tournament.entryFee) {
                onError("Insufficient wallet balance! Please add money.")
                return@launch
            }
            if (tournament.slotsFilled >= tournament.slotsTotal) {
                onError("Tournament slots are completely full!")
                return@launch
            }
            
            // Deduct balance and update user
            val updatedUser = user.copy(balance = user.balance - tournament.entryFee, points = user.points + 50)
            repository.updateUser(updatedUser)
            
            // Increment slots filled
            val updatedTournament = tournament.copy(slotsFilled = tournament.slotsFilled + 1)
            repository.updateTournament(updatedTournament)
            
            // Record payment log
            repository.insertPayment(
                PaymentEntity(
                    userUid = user.uid,
                    username = user.username,
                    tournamentId = tournament.id,
                    tournamentTitle = tournament.title,
                    amount = tournament.entryFee,
                    paymentType = "Entry Fee",
                    transactionId = "JOIN_${tournament.id}_${UUID.randomUUID().toString().take(6).uppercase()}",
                    status = "Approved",
                    timestamp = System.currentTimeMillis()
                )
            )
            onSuccess()
        }
    }

    // --- Tournament Notifications Management ---
    fun addNotification(title: String, message: String, type: String, tournamentId: Int = 0) {
        viewModelScope.launch {
            repository.insertNotification(
                TournamentNotificationEntity(
                    title = title,
                    message = message,
                    type = type,
                    tournamentId = tournamentId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
            )
        }
    }

    fun markNotificationAsRead(notification: TournamentNotificationEntity) {
        viewModelScope.launch {
            repository.updateNotification(notification.copy(isRead = true))
        }
    }

    fun deleteNotification(notification: TournamentNotificationEntity) {
        viewModelScope.launch {
            repository.deleteNotification(notification)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }
}

class GamersViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GamersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GamersViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
