package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.leaderboardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arrow_escape_leaderboard"
)

enum class LeaderboardCategory(val label: String) {
    SOLO("Solo"),
    DAILY("Daily"),
    VERSUS("2P Battle")
}

data class LocalScoreEntry(
    val id: Long,
    val playerName: String,
    val category: LeaderboardCategory,
    val levelLabel: String,
    val shapeName: String,
    val score: Int,
    val timeMs: Long,
    val maxCombo: Int,
    val stars: Int,
    val mistakes: Int,
    val dailyNumber: Int = 0,
    val timestampMs: Long = System.currentTimeMillis()
)

data class LeaderboardData(
    val playerNickname: String = "Player",
    val entries: List<LocalScoreEntry> = emptyList()
)

class LeaderboardRepository(private val context: Context) {

    private object Keys {
        val PLAYER_NICKNAME = stringPreferencesKey("player_nickname")
        val SCORE_ENTRIES = stringPreferencesKey("score_entries_v1")
    }

    val leaderboardFlow: Flow<LeaderboardData> = context.leaderboardDataStore.data.map { prefs ->
        LeaderboardData(
            playerNickname = prefs[Keys.PLAYER_NICKNAME]?.takeIf { it.isNotBlank() } ?: "Player",
            entries = decodeEntries(prefs[Keys.SCORE_ENTRIES].orEmpty())
        )
    }

    suspend fun updateNickname(newName: String) {
        val sanitized = newName.trim().replace("|", "").replace("\n", "").take(18)
            .ifBlank { "Player" }
        context.leaderboardDataStore.edit { prefs ->
            prefs[Keys.PLAYER_NICKNAME] = sanitized
        }
    }

    suspend fun recordScore(entry: LocalScoreEntry) {
        context.leaderboardDataStore.edit { prefs ->
            val current = decodeEntries(prefs[Keys.SCORE_ENTRIES].orEmpty()).toMutableList()
            current.add(entry)
            // Keep top 80 scores by score desc, then fastest time asc
            val trimmed = current
                .sortedWith(compareByDescending<LocalScoreEntry> { it.score }.thenBy { it.timeMs })
                .take(80)
            prefs[Keys.SCORE_ENTRIES] = encodeEntries(trimmed)
        }
    }

    suspend fun clearLocalScores() {
        context.leaderboardDataStore.edit { prefs ->
            prefs[Keys.SCORE_ENTRIES] = ""
        }
    }

    companion object {
        private const val ROW_SEP = "\n"
        private const val COL_SEP = "|"

        fun encodeEntries(entries: List<LocalScoreEntry>): String =
            entries.joinToString(ROW_SEP) { e ->
                listOf(
                    e.id.toString(),
                    e.playerName.replace(COL_SEP, "").replace(ROW_SEP, ""),
                    e.category.name,
                    e.levelLabel.replace(COL_SEP, "").replace(ROW_SEP, ""),
                    e.shapeName.replace(COL_SEP, "").replace(ROW_SEP, ""),
                    e.score.toString(),
                    e.timeMs.toString(),
                    e.maxCombo.toString(),
                    e.stars.toString(),
                    e.mistakes.toString(),
                    e.dailyNumber.toString(),
                    e.timestampMs.toString()
                ).joinToString(COL_SEP)
            }

        fun decodeEntries(raw: String): List<LocalScoreEntry> {
            if (raw.isBlank()) return emptyList()
            val list = ArrayList<LocalScoreEntry>()
            for (line in raw.split(ROW_SEP)) {
                if (line.isBlank()) continue
                val parts = line.split(COL_SEP)
                if (parts.size < 12) continue
                val id = parts[0].toLongOrNull() ?: continue
                val category = runCatching { LeaderboardCategory.valueOf(parts[2]) }.getOrNull() ?: continue
                val score = parts[5].toIntOrNull() ?: continue
                val timeMs = parts[6].toLongOrNull() ?: 0L
                val maxCombo = parts[7].toIntOrNull() ?: 0
                val stars = parts[8].toIntOrNull() ?: 0
                val mistakes = parts[9].toIntOrNull() ?: 0
                val dailyNum = parts[10].toIntOrNull() ?: 0
                val ts = parts[11].toLongOrNull() ?: 0L
                list.add(
                    LocalScoreEntry(
                        id = id,
                        playerName = parts[1].ifBlank { "Player" },
                        category = category,
                        levelLabel = parts[3],
                        shapeName = parts[4],
                        score = score,
                        timeMs = timeMs,
                        maxCombo = maxCombo,
                        stars = stars,
                        mistakes = mistakes,
                        dailyNumber = dailyNum,
                        timestampMs = ts
                    )
                )
            }
            return list
        }
    }
}
