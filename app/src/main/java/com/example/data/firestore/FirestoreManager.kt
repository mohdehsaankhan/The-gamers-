package com.example.data.firestore

import android.util.Log
import com.example.data.entities.MatchEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.UserEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreManager {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    companion object {
        private const val TAG = "FirestoreManager"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_TOURNAMENTS = "tournaments"
        private const val COLLECTION_MATCHES = "matches"
    }

    // --- Users ---
    suspend fun saveUser(user: UserEntity) {
        try {
            db.collection(COLLECTION_USERS)
                .document(user.uid)
                .set(user, SetOptions.merge())
                .await()
            Log.d(TAG, "User ${user.uid} saved to Firestore successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving user to Firestore", e)
        }
    }

    suspend fun fetchUsers(): List<UserEntity> {
        return try {
            val snapshot = db.collection(COLLECTION_USERS).get().await()
            snapshot.toObjects(UserEntity::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching users from Firestore", e)
            emptyList()
        }
    }

    suspend fun deleteUser(uid: String) {
        try {
            db.collection(COLLECTION_USERS).document(uid).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting user from Firestore", e)
        }
    }

    // --- Tournaments ---
    suspend fun saveTournament(tournament: TournamentEntity) {
        try {
            db.collection(COLLECTION_TOURNAMENTS)
                .document(tournament.id.toString())
                .set(tournament, SetOptions.merge())
                .await()
            Log.d(TAG, "Tournament ${tournament.id} saved to Firestore successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving tournament to Firestore", e)
        }
    }

    suspend fun fetchTournaments(): List<TournamentEntity> {
        return try {
            val snapshot = db.collection(COLLECTION_TOURNAMENTS).get().await()
            snapshot.toObjects(TournamentEntity::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching tournaments from Firestore", e)
            emptyList()
        }
    }

    suspend fun deleteTournament(id: Int) {
        try {
            db.collection(COLLECTION_TOURNAMENTS).document(id.toString()).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting tournament from Firestore", e)
        }
    }

    // --- Matches ---
    suspend fun saveMatch(match: MatchEntity) {
        try {
            db.collection(COLLECTION_MATCHES)
                .document(match.id.toString())
                .set(match, SetOptions.merge())
                .await()
            Log.d(TAG, "Match ${match.id} saved to Firestore successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving match to Firestore", e)
        }
    }

    suspend fun fetchMatches(): List<MatchEntity> {
        return try {
            val snapshot = db.collection(COLLECTION_MATCHES).get().await()
            snapshot.toObjects(MatchEntity::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching matches from Firestore", e)
            emptyList()
        }
    }

    suspend fun deleteMatch(id: Int) {
        try {
            db.collection(COLLECTION_MATCHES).document(id.toString()).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting match from Firestore", e)
        }
    }
}
