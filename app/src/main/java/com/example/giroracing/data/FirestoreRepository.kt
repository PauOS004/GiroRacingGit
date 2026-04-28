package com.example.giroracing.data

import com.example.giroracing.model.LeaderboardEntry
import com.example.giroracing.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val leaderboardCollection = db.collection("leaderboard")

    suspend fun createOrUpdateUser(user: User) {
        usersCollection.document(user.uid).set(
            mapOf(
                "email" to user.email,
                "displayName" to user.displayName,
                "highScore" to user.highScore,
                "totalGamesPlayed" to user.totalGamesPlayed,
                "selectedCarColor" to user.selectedCarColor,
                "selectedCarModel" to user.selectedCarModel,
                "fcmToken" to user.fcmToken
            )
        ).await()
    }

    suspend fun getUser(uid: String): User? {
        return try {
            val doc = usersCollection.document(uid).get().await()
            if (doc.exists()) {
                User(
                    uid = uid,
                    email = doc.getString("email") ?: "",
                    displayName = doc.getString("displayName") ?: "",
                    highScore = doc.getLong("highScore") ?: 0L,
                    totalGamesPlayed = (doc.getLong("totalGamesPlayed") ?: 0L).toInt(),
                    selectedCarColor = (doc.getLong("selectedCarColor") ?: 0L).toInt(),
                    selectedCarModel = doc.getString("selectedCarModel") ?: "F1",
                    fcmToken = doc.getString("fcmToken") ?: ""
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateFcmToken(uid: String, token: String) {
        try {
            usersCollection.document(uid).update("fcmToken", token).await()
        } catch (_: Exception) {}
    }

    suspend fun submitScore(uid: String, displayName: String, score: Long, carModel: String): Boolean {
        val user = getUser(uid)
        val isNewHighScore = user == null || score > user.highScore
        val gamesPlayed = (user?.totalGamesPlayed ?: 0) + 1

        usersCollection.document(uid).update(
            mapOf(
                "highScore" to if (isNewHighScore) score else (user?.highScore ?: score),
                "totalGamesPlayed" to gamesPlayed
            )
        ).await()

        if (isNewHighScore) {
            leaderboardCollection.document(uid).set(
                mapOf(
                    "uid" to uid,
                    "displayName" to displayName,
                    "score" to score,
                    "carModel" to carModel,
                    "timestamp" to System.currentTimeMillis()
                )
            ).await()
        }

        return isNewHighScore
    }

    fun observeLeaderboard(limit: Int = 20): Flow<List<LeaderboardEntry>> = callbackFlow {
        val listener = leaderboardCollection
            .orderBy("score", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val entries = snapshot.documents.mapNotNull { doc ->
                    LeaderboardEntry(
                        uid = doc.getString("uid") ?: "",
                        displayName = doc.getString("displayName") ?: "???",
                        score = doc.getLong("score") ?: 0L,
                        carModel = doc.getString("carModel") ?: "F1",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                }
                trySend(entries)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getUserRank(uid: String): Int {
        return try {
            val user = getUser(uid)
            if (user == null) return -1
            val docs = leaderboardCollection
                .orderBy("score", Query.Direction.DESCENDING)
                .get().await()
            val index = docs.documents.indexOfFirst { it.getString("uid") == uid }
            if (index >= 0) index + 1 else -1
        } catch (_: Exception) {
            -1
        }
    }

    suspend fun incrementGamesPlayed(uid: String) {
        try {
            val user = getUser(uid)
            if (user != null) {
                usersCollection.document(uid)
                    .update("totalGamesPlayed", user.totalGamesPlayed + 1)
                    .await()
            }
        } catch (_: Exception) {}
    }
}
