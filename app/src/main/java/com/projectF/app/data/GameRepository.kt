package com.projectF.app.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.projectF.app.model.GameClock
import com.projectF.app.model.LeaderboardEntry
import com.projectF.app.model.SavedGame
import kotlinx.coroutines.CancellationException

/**
 * Cloud storage (Firestore).
 *   players/{uid}      the whole game of one player (private: only the owner can read/write)
 *   leaderboard/{uid}  nickname + level (every signed-in player can read; owner writes)
 */
object GameRepository {
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    private fun playerDoc(uid: String) = db.collection("players").document(uid)
    private fun boardDoc(uid: String) = db.collection("leaderboard").document(uid)

    /** The saved game of this player, or null if there is none yet. */
    suspend fun load(uid: String): SavedGame? {
        val snapshot = playerDoc(uid).get().await()
        val data = snapshot.data ?: return null
        if (!data.containsKey("nickname")) return null
        return SavedGame.fromMap(data)
    }

    suspend fun save(uid: String, game: SavedGame) {
        playerDoc(uid).set(game.toMap()).await()
    }

    /**
     * Asks the server what time it is and remembers the difference to the phone clock,
     * so the daily reset (UTC) cannot be moved by changing the time on the phone.
     * If the server cannot be reached the phone clock is used.
     */
    suspend fun syncClock(uid: String) {
        try {
            val doc = playerDoc(uid)
            doc.set(mapOf("lastSync" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            val snapshot = doc.get(Source.SERVER).await()
            val serverTime = snapshot.getTimestamp("lastSync") ?: return
            GameClock.offsetMillis = serverTime.toDate().time - System.currentTimeMillis()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GameClock.offsetMillis = 0L
        }
    }

    suspend fun publishScore(uid: String, nickname: String, level: Int) {
        boardDoc(uid).set(mapOf("nickname" to nickname, "level" to level)).await()
    }

    /** Anonymous Mode: the player disappears from the leaderboard. */
    suspend fun removeScore(uid: String) {
        boardDoc(uid).delete().await()
    }

    /** Top 50 players by level. */
    suspend fun leaderboard(): List<LeaderboardEntry> {
        val snapshot = db.collection("leaderboard")
            .orderBy("level", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .await()
        return snapshot.documents.mapIndexed { index, document ->
            LeaderboardEntry(
                position = index + 1,
                nickname = document.getString("nickname") ?: "?",
                level = (document.getLong("level") ?: 1L).toInt()
            )
        }
    }

    suspend fun deleteAll(uid: String) {
        boardDoc(uid).delete().await()
        playerDoc(uid).delete().await()
    }
}
