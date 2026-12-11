package com.example.game

import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

object LevelRepository {

    const val TOTAL_CAMPAIGN_LEVELS = 120

    private val levelCache = ConcurrentHashMap<Int, LevelDefinition>()

    fun tierForLevel(levelId: Int): DifficultyTier = when {
        levelId <= 20 -> DifficultyTier.CHILL
        levelId <= 50 -> DifficultyTier.FLOW
        levelId <= 85 -> DifficultyTier.LOCKED_IN
        else -> DifficultyTier.UNHINGED
    }

    /**
     * Hardcore ultra-dense difficulty curve across all 120 levels:
     * Balances a tight mix of short 2-5 cell interlocks with long 10-22 cell spirals and spines,
     * packing 3x to 4x more arrows (60..220+ arrows per board!) with deep multi-wave lock chains
     * starting right from Level 1 and escalating to brutal master labyrinths by Level 120.
     */
    fun difficultyProfileForLevel(levelId: Int): LevelDifficultyProfile {
        val clamped = levelId.coerceIn(1, TOTAL_CAMPAIGN_LEVELS)
        val progress = (clamped - 1) / (TOTAL_CAMPAIGN_LEVELS - 1).toFloat()

        val minLen = 2
        val maxLen = (11 + (progress * 11f).toInt()).coerceIn(11, 22)
        val turnBias = (0.68f + progress * 0.28f).coerceIn(0.68f, 0.96f)
        val interlockBonus = (62 + (progress * 78f).toInt()).coerceIn(62, 140)
        val targetDepthWaves = (12 + (progress * 20f).toInt()).coerceIn(12, 32)

        return LevelDifficultyProfile(
            minArrowLen = minLen,
            maxArrowLen = maxLen,
            turnBias = turnBias,
            interlockBonus = interlockBonus,
            targetDepthWaves = targetDepthWaves,
            candidateTrials = if (clamped <= 30) 3 else 2
        )
    }

    fun getLevel(levelId: Int): LevelDefinition {
        val clamped = levelId.coerceIn(1, TOTAL_CAMPAIGN_LEVELS)
        return levelCache.getOrPut(clamped) {
            val tier = tierForLevel(clamped)
            val spec = SilhouetteMasks.getSilhouetteForLevel(clamped)
            val profile = difficultyProfileForLevel(clamped)
            val arrows = PuzzleEngine.generateProgressiveArrows(
                mask = spec.mask,
                cols = spec.cols,
                rows = spec.rows,
                profile = profile,
                seed = clamped * 9187L + 3037L
            )
            LevelDefinition(
                id = clamped,
                name = spec.name,
                tag = spec.tag,
                tier = tier,
                cols = spec.cols,
                rows = spec.rows,
                arrows = arrows
            )
        }
    }

    fun getLevelMetadataList(): List<LevelMeta> = (1..TOTAL_CAMPAIGN_LEVELS).map { id ->
        val spec = SilhouetteMasks.getSilhouetteForLevel(id)
        LevelMeta(
            id = id,
            name = spec.name,
            tag = spec.tag,
            tier = tierForLevel(id)
        )
    }

    fun getCurrentDailyNumber(): Int {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return ((year - 2026) * 365 + dayOfYear).coerceAtLeast(1)
    }

    fun getTodayDateKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"
    }

    fun getDailyLevel(dailyNumber: Int = getCurrentDailyNumber()): LevelDefinition {
        val spec = SilhouetteMasks.getDailySilhouette(dailyNumber)
        val dailyProfile = LevelDifficultyProfile(
            minArrowLen = 2,
            maxArrowLen = 19,
            turnBias = 0.90f,
            interlockBonus = 115,
            targetDepthWaves = 24,
            candidateTrials = 2
        )
        val arrows = PuzzleEngine.generateProgressiveArrows(
            mask = spec.mask,
            cols = spec.cols,
            rows = spec.rows,
            profile = dailyProfile,
            seed = dailyNumber * 49999L + 777L
        )
        return LevelDefinition(
            id = 10000 + dailyNumber,
            name = spec.name,
            tag = "Daily #$dailyNumber",
            tier = DifficultyTier.UNHINGED,
            cols = spec.cols,
            rows = spec.rows,
            arrows = arrows,
            isDaily = true,
            dailyNumber = dailyNumber
        )
    }

    fun getTwoPlayerLevel(matchIndex: Int): LevelDefinition {
        val spec = SilhouetteMasks.getTwoPlayerSilhouette(matchIndex)
        val vsProfile = LevelDifficultyProfile(
            minArrowLen = 2,
            maxArrowLen = 15,
            turnBias = 0.82f,
            interlockBonus = 96,
            targetDepthWaves = 18,
            candidateTrials = 2
        )
        val arrows = PuzzleEngine.generateProgressiveArrows(
            mask = spec.mask,
            cols = spec.cols,
            rows = spec.rows,
            profile = vsProfile,
            seed = matchIndex * 27644437L + 8887L
        )
        return LevelDefinition(
            id = 20000 + matchIndex,
            name = spec.name,
            tag = "2P Battle",
            tier = DifficultyTier.FLOW,
            cols = spec.cols,
            rows = spec.rows,
            arrows = arrows,
            isDaily = false,
            dailyNumber = 0
        )
    }
}

data class LevelMeta(
    val id: Int,
    val name: String,
    val tag: String,
    val tier: DifficultyTier
)
