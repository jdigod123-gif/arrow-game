package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.ArrowSkinId
import com.example.game.GameThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arrowEscapeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arrow_escape_progress"
)

data class PersistedProgress(
    val highestUnlockedLevel: Int = 1,
    val currentLevelId: Int = 1,
    val coins: Int = 120,
    val levelStars: Map<Int, Int> = emptyMap(),
    val activeTheme: GameThemeId = GameThemeId.WARM_PAPER,
    val unlockedThemes: Set<GameThemeId> = setOf(
        GameThemeId.WARM_PAPER,
        GameThemeId.MIDNIGHT_OLED,
        GameThemeId.Y2K_AURA
    ),
    val activeSkin: ArrowSkinId = ArrowSkinId.CLASSIC,
    val unlockedSkins: Set<ArrowSkinId> = setOf(ArrowSkinId.CLASSIC),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val dailyStreak: Int = 0,
    val lastDailyDateKey: String = "",
    val bestDailyTimeMs: Long = 0L,
    val completedLevelsCount: Int = 0,
    val freeHints: Int = 3,
    val freeNudges: Int = 3
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val HIGHEST_LEVEL = intPreferencesKey("highest_level")
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val COINS = intPreferencesKey("coins")
        val LEVEL_STARS = stringPreferencesKey("level_stars")
        val ACTIVE_THEME = stringPreferencesKey("active_theme")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val ACTIVE_SKIN = stringPreferencesKey("active_skin")
        val UNLOCKED_SKINS = stringSetPreferencesKey("unlocked_skins")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val BEST_DAILY_MS = intPreferencesKey("best_daily_ms")
        val COMPLETED_COUNT = intPreferencesKey("completed_count")
        val FREE_HINTS = intPreferencesKey("free_hints")
        val FREE_NUDGES = intPreferencesKey("free_nudges")
    }

    val progressFlow: Flow<PersistedProgress> = context.arrowEscapeDataStore.data.map { prefs ->
        val defaultCoreThemes = setOf(
            GameThemeId.WARM_PAPER,
            GameThemeId.MIDNIGHT_OLED,
            GameThemeId.Y2K_AURA
        )
        val parsedThemes = prefs[Keys.UNLOCKED_THEMES]
            ?.mapNotNull { runCatching { GameThemeId.valueOf(it) }.getOrNull() }
            ?.toSet()
            .orEmpty() + defaultCoreThemes

        val parsedSkins = prefs[Keys.UNLOCKED_SKINS]
            ?.mapNotNull { runCatching { ArrowSkinId.valueOf(it) }.getOrNull() }
            ?.toSet()
            .orEmpty() + setOf(ArrowSkinId.CLASSIC)

        PersistedProgress(
            highestUnlockedLevel = prefs[Keys.HIGHEST_LEVEL] ?: 1,
            currentLevelId = prefs[Keys.CURRENT_LEVEL] ?: 1,
            coins = prefs[Keys.COINS] ?: 120,
            levelStars = decodeStars(prefs[Keys.LEVEL_STARS].orEmpty()),
            activeTheme = prefs[Keys.ACTIVE_THEME]
                ?.let { runCatching { GameThemeId.valueOf(it) }.getOrNull() }
                ?: GameThemeId.WARM_PAPER,
            unlockedThemes = parsedThemes,
            activeSkin = prefs[Keys.ACTIVE_SKIN]
                ?.let { runCatching { ArrowSkinId.valueOf(it) }.getOrNull() }
                ?: ArrowSkinId.CLASSIC,
            unlockedSkins = parsedSkins,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastDailyDateKey = prefs[Keys.LAST_DAILY_DATE] ?: "",
            bestDailyTimeMs = (prefs[Keys.BEST_DAILY_MS] ?: 0).toLong(),
            completedLevelsCount = prefs[Keys.COMPLETED_COUNT] ?: 0,
            freeHints = prefs[Keys.FREE_HINTS] ?: 3,
            freeNudges = prefs[Keys.FREE_NUDGES] ?: 3
        )
    }

    suspend fun saveProgress(transform: (PersistedProgress) -> PersistedProgress) {
        context.arrowEscapeDataStore.edit { prefs ->
            val defaultCoreThemes = setOf(
                GameThemeId.WARM_PAPER,
                GameThemeId.MIDNIGHT_OLED,
                GameThemeId.Y2K_AURA
            )
            val current = PersistedProgress(
                highestUnlockedLevel = prefs[Keys.HIGHEST_LEVEL] ?: 1,
                currentLevelId = prefs[Keys.CURRENT_LEVEL] ?: 1,
                coins = prefs[Keys.COINS] ?: 120,
                levelStars = decodeStars(prefs[Keys.LEVEL_STARS].orEmpty()),
                activeTheme = prefs[Keys.ACTIVE_THEME]
                    ?.let { runCatching { GameThemeId.valueOf(it) }.getOrNull() }
                    ?: GameThemeId.WARM_PAPER,
                unlockedThemes = prefs[Keys.UNLOCKED_THEMES]
                    ?.mapNotNull { runCatching { GameThemeId.valueOf(it) }.getOrNull() }
                    ?.toSet()
                    .orEmpty() + defaultCoreThemes,
                activeSkin = prefs[Keys.ACTIVE_SKIN]
                    ?.let { runCatching { ArrowSkinId.valueOf(it) }.getOrNull() }
                    ?: ArrowSkinId.CLASSIC,
                unlockedSkins = prefs[Keys.UNLOCKED_SKINS]
                    ?.mapNotNull { runCatching { ArrowSkinId.valueOf(it) }.getOrNull() }
                    ?.toSet()
                    .orEmpty() + setOf(ArrowSkinId.CLASSIC),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
                lastDailyDateKey = prefs[Keys.LAST_DAILY_DATE] ?: "",
                bestDailyTimeMs = (prefs[Keys.BEST_DAILY_MS] ?: 0).toLong(),
                completedLevelsCount = prefs[Keys.COMPLETED_COUNT] ?: 0,
                freeHints = prefs[Keys.FREE_HINTS] ?: 3,
                freeNudges = prefs[Keys.FREE_NUDGES] ?: 3
            )
            val updated = transform(current)
            prefs[Keys.HIGHEST_LEVEL] = updated.highestUnlockedLevel
            prefs[Keys.CURRENT_LEVEL] = updated.currentLevelId
            prefs[Keys.COINS] = updated.coins.coerceAtLeast(0)
            prefs[Keys.LEVEL_STARS] = encodeStars(updated.levelStars)
            prefs[Keys.ACTIVE_THEME] = updated.activeTheme.name
            prefs[Keys.UNLOCKED_THEMES] = updated.unlockedThemes.map { it.name }.toSet()
            prefs[Keys.ACTIVE_SKIN] = updated.activeSkin.name
            prefs[Keys.UNLOCKED_SKINS] = updated.unlockedSkins.map { it.name }.toSet()
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.MUSIC_ENABLED] = updated.musicEnabled
            prefs[Keys.DAILY_STREAK] = updated.dailyStreak
            prefs[Keys.LAST_DAILY_DATE] = updated.lastDailyDateKey
            prefs[Keys.BEST_DAILY_MS] = updated.bestDailyTimeMs.toInt()
            prefs[Keys.COMPLETED_COUNT] = updated.completedLevelsCount
            prefs[Keys.FREE_HINTS] = updated.freeHints.coerceAtLeast(0)
            prefs[Keys.FREE_NUDGES] = updated.freeNudges.coerceAtLeast(0)
        }
    }

    private fun encodeStars(stars: Map<Int, Int>): String =
        stars.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeStars(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<Int, Int>()
        for (entry in raw.split(",")) {
            val parts = entry.split(":")
            if (parts.size == 2) {
                val id = parts[0].toIntOrNull()
                val star = parts[1].toIntOrNull()
                if (id != null && star != null) {
                    result[id] = star.coerceIn(1, 3)
                }
            }
        }
        return result
    }
}
