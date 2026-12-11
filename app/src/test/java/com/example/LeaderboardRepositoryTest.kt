package com.example

import com.example.data.LeaderboardCategory
import com.example.data.LeaderboardRepository
import com.example.data.LocalScoreEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LeaderboardRepositoryTest {

    @Test
    fun encodeAndDecodeRoundTripPreservesAllCategories() {
        val entries = listOf(
            LocalScoreEntry(
                id = 101L,
                playerName = "Nova",
                category = LeaderboardCategory.SOLO,
                levelLabel = "Level 12",
                shapeName = "Butterfly",
                score = 2450,
                timeMs = 18400L,
                maxCombo = 9,
                stars = 3,
                mistakes = 0,
                dailyNumber = 0,
                timestampMs = 1700000000000L
            ),
            LocalScoreEntry(
                id = 102L,
                playerName = "SpeedRunner",
                category = LeaderboardCategory.DAILY,
                levelLabel = "Daily #42",
                shapeName = "Ring",
                score = 3120,
                timeMs = 14250L,
                maxCombo = 12,
                stars = 3,
                mistakes = 0,
                dailyNumber = 42,
                timestampMs = 1700000050000L
            ),
            LocalScoreEntry(
                id = 103L,
                playerName = "Player 1",
                category = LeaderboardCategory.VERSUS,
                levelLabel = "2P Battle",
                shapeName = "Apple",
                score = 1890,
                timeMs = 26500L,
                maxCombo = 6,
                stars = 3,
                mistakes = 1,
                dailyNumber = 0,
                timestampMs = 1700000100000L
            )
        )

        val encoded = LeaderboardRepository.encodeEntries(entries)
        val decoded = LeaderboardRepository.decodeEntries(encoded)

        assertEquals(entries, decoded)
    }

    @Test
    fun encodeSanitizesDelimiterCharactersAndIgnoresMalformedLines() {
        val tricky = LocalScoreEntry(
            id = 201L,
            playerName = "Ace|Pro\nOne",
            category = LeaderboardCategory.SOLO,
            levelLabel = "Level|5",
            shapeName = "Dog\nRun",
            score = 990,
            timeMs = 9500L,
            maxCombo = 4,
            stars = 2,
            mistakes = 1,
            dailyNumber = 0,
            timestampMs = 1700000200000L
        )

        val raw = LeaderboardRepository.encodeEntries(listOf(tricky)) + "\ncorrupt|line|only\n"
        val decoded = LeaderboardRepository.decodeEntries(raw)

        assertEquals(1, decoded.size)
        assertEquals("AceProOne", decoded[0].playerName)
        assertEquals("Level5", decoded[0].levelLabel)
        assertEquals("DogRun", decoded[0].shapeName)
        assertTrue(LeaderboardRepository.decodeEntries("").isEmpty())
    }
}
