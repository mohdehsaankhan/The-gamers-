package com.example.data.repository

import com.example.data.dao.GamersDao
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.MatchEntity
import com.example.data.entities.PaymentEntity
import com.example.data.entities.AntiCheatReportEntity
import com.example.data.entities.TournamentNotificationEntity
import com.example.data.firestore.FirestoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class GamersRepository(
    private val gamersDao: GamersDao,
    private val firestoreManager: FirestoreManager = FirestoreManager()
) {

    val allUsers: Flow<List<UserEntity>> = gamersDao.getAllUsers()
    val allTournaments: Flow<List<TournamentEntity>> = gamersDao.getAllTournaments()
    val allMatches: Flow<List<MatchEntity>> = gamersDao.getAllMatches()
    val allPayments: Flow<List<PaymentEntity>> = gamersDao.getAllPayments()
    val allAntiCheatReports: Flow<List<AntiCheatReportEntity>> = gamersDao.getAllAntiCheatReports()
    val allNotifications: Flow<List<TournamentNotificationEntity>> = gamersDao.getAllNotifications()

    fun getMatchesForTournament(tournamentId: Int): Flow<List<MatchEntity>> =
        gamersDao.getMatchesForTournament(tournamentId)

    suspend fun insertUser(user: UserEntity) {
        gamersDao.insertUser(user)
        firestoreManager.saveUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        gamersDao.updateUser(user)
        firestoreManager.saveUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        gamersDao.deleteUser(user)
        firestoreManager.deleteUser(user.uid)
    }

    suspend fun updateUserStatus(uid: String, status: String) {
        gamersDao.updateUserStatus(uid, status)
    }

    suspend fun insertTournament(tournament: TournamentEntity): Long {
        val id = gamersDao.insertTournament(tournament)
        val updatedTournament = if (tournament.id == 0) tournament.copy(id = id.toInt()) else tournament
        firestoreManager.saveTournament(updatedTournament)
        return id
    }

    suspend fun updateTournament(tournament: TournamentEntity) {
        gamersDao.updateTournament(tournament)
        firestoreManager.saveTournament(tournament)
    }

    suspend fun deleteTournament(tournament: TournamentEntity) {
        gamersDao.deleteTournament(tournament)
        firestoreManager.deleteTournament(tournament.id)
    }

    suspend fun insertMatch(match: MatchEntity) {
        gamersDao.insertMatch(match)
        firestoreManager.saveMatch(match)
    }

    suspend fun updateMatch(match: MatchEntity) {
        gamersDao.updateMatch(match)
        firestoreManager.saveMatch(match)
    }

    suspend fun deleteMatch(match: MatchEntity) {
        gamersDao.deleteMatch(match)
        firestoreManager.deleteMatch(match.id)
    }

    suspend fun insertPayment(payment: PaymentEntity) = gamersDao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = gamersDao.updatePayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = gamersDao.deletePayment(payment)

    suspend fun insertAntiCheatReport(report: AntiCheatReportEntity) = gamersDao.insertAntiCheatReport(report)
    suspend fun updateAntiCheatReport(report: AntiCheatReportEntity) = gamersDao.updateAntiCheatReport(report)
    suspend fun deleteAntiCheatReport(report: AntiCheatReportEntity) = gamersDao.deleteAntiCheatReport(report)

    suspend fun insertNotification(notification: TournamentNotificationEntity) = gamersDao.insertNotification(notification)
    suspend fun updateNotification(notification: TournamentNotificationEntity) = gamersDao.updateNotification(notification)
    suspend fun deleteNotification(notification: TournamentNotificationEntity) = gamersDao.deleteNotification(notification)
    suspend fun clearAllNotifications() = gamersDao.clearAllNotifications()

    suspend fun prepopulateIfNeeded() {
        val currentUsers = gamersDao.getAllUsers().first()
        if (currentUsers.isNotEmpty()) return

        // Seed Users
        val users = listOf(
            UserEntity(uid = "FF-509122", username = "Viper_FF", email = "viper@gamers.com", phone = "9876543210", password = "password123", status = "Active", role = "Player", points = 1520, balance = 450.0),
            UserEntity(uid = "FF-882014", username = "Skylord_OP", email = "skylord@gamers.com", phone = "9876543211", password = "password123", status = "Active", role = "VIP", points = 3200, balance = 1200.0),
            UserEntity(uid = "FF-440912", username = "GarenaPro_99", email = "garena99@gamers.com", phone = "9876543212", password = "password123", status = "Active", role = "Player", points = 980, balance = 150.0),
            UserEntity(uid = "FF-110294", username = "HackDestroyer", email = "hax@cheatmail.com", phone = "9876543213", password = "password123", status = "Flagged", role = "Player", points = 2400, balance = 0.0),
            UserEntity(uid = "FF-991204", username = "FreeFireQueen", email = "queen@gamers.com", phone = "9876543214", password = "password123", status = "Active", role = "VIP", points = 4100, balance = 2500.0),
            UserEntity(uid = "FF-667102", username = "SniperKing_7", email = "sniper@gamers.com", phone = "9876543215", password = "password123", status = "Active", role = "Player", points = 1850, balance = 320.0),
            UserEntity(uid = "FF-221085", username = "CheatingClown", email = "clown@cheatmail.com", phone = "9876543216", password = "password123", status = "Banned", role = "Player", points = 50, balance = 0.0)
        )
        for (u in users) {
            gamersDao.insertUser(u)
        }

        // Seed Tournaments
        val now = System.currentTimeMillis()
        val oneHour = 3600000L
        val oneDay = 86400000L

        val t1Id = gamersDao.insertTournament(
            TournamentEntity(
                title = "Grand Masters Showdown",
                gameMode = "Squad",
                entryFee = 50.0,
                prizePool = 2500.0,
                slotsTotal = 48,
                slotsFilled = 45,
                status = "Upcoming",
                scheduledTime = now + oneDay,
                firstPrize = 1500.0,
                secondPrize = 700.0,
                thirdPrize = 300.0
            )
        ).toInt()

        val t2Id = gamersDao.insertTournament(
            TournamentEntity(
                title = "Sunday Clash Squad Cup",
                gameMode = "Duo",
                entryFee = 20.0,
                prizePool = 1000.0,
                slotsTotal = 32,
                slotsFilled = 32,
                status = "Ongoing",
                scheduledTime = now + (2 * oneHour),
                firstPrize = 600.0,
                secondPrize = 300.0,
                thirdPrize = 100.0
            )
        ).toInt()

        val t3Id = gamersDao.insertTournament(
            TournamentEntity(
                title = "Daily Bermuda Rush",
                gameMode = "Solo",
                entryFee = 10.0,
                prizePool = 400.0,
                slotsTotal = 50,
                slotsFilled = 50,
                status = "Completed",
                scheduledTime = now - oneDay,
                firstPrize = 250.0,
                secondPrize = 100.0,
                thirdPrize = 50.0,
                prizeDistributed = true
            )
        ).toInt()

        val t4Id = gamersDao.insertTournament(
            TournamentEntity(
                title = "Guild War Epic Cup",
                gameMode = "Squad",
                entryFee = 100.0,
                prizePool = 5000.0,
                slotsTotal = 24,
                slotsFilled = 12,
                status = "Upcoming",
                scheduledTime = now + (3 * oneDay),
                firstPrize = 3000.0,
                secondPrize = 1500.0,
                thirdPrize = 500.0
            )
        ).toInt()

        // Seed Matches
        gamersDao.insertMatch(MatchEntity(tournamentId = t1Id, matchNumber = 1, map = "Bermuda", scheduledTime = now + oneDay, status = "Scheduled", lobbyId = "LOBBY-GMS01", lobbyPassword = "gms_pass_99"))
        gamersDao.insertMatch(MatchEntity(tournamentId = t1Id, matchNumber = 2, map = "Purgatory", scheduledTime = now + oneDay + (oneHour * 2), status = "Scheduled", lobbyId = "LOBBY-GMS02", lobbyPassword = "gms_pass_99"))
        
        gamersDao.insertMatch(MatchEntity(tournamentId = t2Id, matchNumber = 1, map = "Kalahari", scheduledTime = now - 30 * 60000L, status = "Live", lobbyId = "LOBBY-CSC01", lobbyPassword = "csc_pass_77"))
        gamersDao.insertMatch(MatchEntity(tournamentId = t2Id, matchNumber = 2, map = "Bermuda", scheduledTime = now + (2 * oneHour), status = "Scheduled", lobbyId = "LOBBY-CSC02", lobbyPassword = "csc_pass_77"))

        gamersDao.insertMatch(MatchEntity(
            tournamentId = t3Id,
            matchNumber = 1,
            map = "Alpine",
            scheduledTime = now - oneDay,
            status = "Completed",
            lobbyId = "LOBBY-DBR01",
            lobbyPassword = "dbr_expired",
            winnerName = "Skylord_OP",
            finalScore = "Booyah! (18 Kills)",
            rankings = "1st: Skylord_OP, 2nd: FreeFireQueen, 3rd: Viper_FF",
            screenshotVerificationStatus = "Pending",
            screenshotWinnerName = "",
            screenshotWinnerKills = 0,
            screenshotDiscrepancyLog = "",
            screenshotImageResourceName = "img_victory_screenshot_1"
        ))

        gamersDao.insertMatch(MatchEntity(
            tournamentId = t3Id,
            matchNumber = 2,
            map = "Bermuda",
            scheduledTime = now - oneHour * 4,
            status = "Completed",
            lobbyId = "LOBBY-DBR02",
            lobbyPassword = "dbr_expired_2",
            winnerName = "HackDestroyer",
            finalScore = "Booyah! (22 Kills)",
            rankings = "1st: HackDestroyer, 2nd: FreeFireQueen",
            screenshotVerificationStatus = "Pending",
            screenshotWinnerName = "",
            screenshotWinnerKills = 0,
            screenshotDiscrepancyLog = "",
            screenshotImageResourceName = "img_victory_screenshot_2"
        ))

        // Seed Payments
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-882014", username = "Skylord_OP", tournamentId = t1Id, tournamentTitle = "Grand Masters Showdown", amount = 50.0, paymentType = "Entry Fee", transactionId = "TXN_991823901", status = "Approved", timestamp = now - (3 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-991204", username = "FreeFireQueen", tournamentId = t1Id, tournamentTitle = "Grand Masters Showdown", amount = 50.0, paymentType = "Entry Fee", transactionId = "TXN_772091211", status = "Approved", timestamp = now - (2 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-509122", username = "Viper_FF", tournamentId = t1Id, tournamentTitle = "Grand Masters Showdown", amount = 50.0, paymentType = "Entry Fee", transactionId = "TXN_112093845", status = "Pending", timestamp = now - 20 * 60000L))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-440912", username = "GarenaPro_99", tournamentId = t2Id, tournamentTitle = "Sunday Clash Squad Cup", amount = 20.0, paymentType = "Entry Fee", transactionId = "TXN_448201931", status = "Approved", timestamp = now - (4 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-110294", username = "HackDestroyer", tournamentId = t2Id, tournamentTitle = "Sunday Clash Squad Cup", amount = 20.0, paymentType = "Entry Fee", transactionId = "TXN_332019485", status = "Approved", timestamp = now - (5 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-667102", username = "SniperKing_7", tournamentId = t4Id, tournamentTitle = "Guild War Epic Cup", amount = 100.0, paymentType = "Entry Fee", transactionId = "TXN_228910482", status = "Pending", timestamp = now - 5 * 60000L))
        // Prize outflows
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-882014", username = "Skylord_OP", tournamentId = t3Id, tournamentTitle = "Daily Bermuda Rush", amount = 250.0, paymentType = "Prize Payout", transactionId = "PAYOUT_3301920", status = "Approved", timestamp = now - (12 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-991204", username = "FreeFireQueen", tournamentId = t3Id, tournamentTitle = "Daily Bermuda Rush", amount = 100.0, paymentType = "Prize Payout", transactionId = "PAYOUT_3301921", status = "Approved", timestamp = now - (11 * oneHour)))
        gamersDao.insertPayment(PaymentEntity(userUid = "FF-509122", username = "Viper_FF", tournamentId = t3Id, tournamentTitle = "Daily Bermuda Rush", amount = 50.0, paymentType = "Prize Payout", transactionId = "PAYOUT_3301922", status = "Pending", timestamp = now - (10 * oneHour)))

        // Seed AntiCheat Reports
        gamersDao.insertAntiCheatReport(AntiCheatReportEntity(userUid = "FF-110294", username = "HackDestroyer", reason = "Auto-Aim Headshot Ratio 96.4% in Bermuda Match", riskScore = 98, matchId = 1, matchNumber = 1, status = "Flagged", detectedTime = now - (oneHour * 2)))
        gamersDao.insertAntiCheatReport(AntiCheatReportEntity(userUid = "FF-509122", username = "Viper_FF", reason = "Impossible Speed Cooldown Trigger (Fast Healing)", riskScore = 48, matchId = 3, matchNumber = 1, status = "Investigating", detectedTime = now - 35 * 60000L))
        gamersDao.insertAntiCheatReport(AntiCheatReportEntity(userUid = "FF-221085", username = "CheatingClown", reason = "Noclip and ESP Teleportation Logs", riskScore = 100, matchId = 1, matchNumber = 1, status = "Banned", detectedTime = now - oneDay))

        // Seed Tournament Notifications
        gamersDao.insertNotification(
            TournamentNotificationEntity(
                title = "Grand Masters Match Scheduled",
                message = "The first match for the 'Grand Masters Showdown' has been scheduled on map Bermuda. Keep your devices ready!",
                timestamp = now - 30 * 60000L,
                type = "Upcoming Match",
                tournamentId = t1Id,
                isRead = false
            )
        )
        gamersDao.insertNotification(
            TournamentNotificationEntity(
                title = "Sunday Clash Squad Registration Deadline",
                message = "Only 2 slots remaining for the Sunday Clash Squad Cup! Register before slots are completely filled.",
                timestamp = now - 2 * 3600000L,
                type = "Registration Deadline",
                tournamentId = t2Id,
                isRead = false
            )
        )
        gamersDao.insertNotification(
            TournamentNotificationEntity(
                title = "Guild War Epic Cup Update",
                message = "Admin Alert: Team coordinates must be submitted 15 minutes prior to the scheduled game time.",
                timestamp = now - 10 * 60000L,
                type = "Admin Alert",
                tournamentId = t4Id,
                isRead = false
            )
        )
    }
}
