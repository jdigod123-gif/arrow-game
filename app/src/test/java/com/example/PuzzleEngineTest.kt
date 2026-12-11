package com.example

import com.example.game.DifficultyTier
import com.example.game.LevelRepository
import com.example.game.PuzzleEngine
import com.example.game.SilhouetteMasks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PuzzleEngineTest {

    @Test
    fun all120CampaignLevelsAreMathematicallySolvableCollinearAndDense() {
        assertTrue("Campaign must have 100+ levels", LevelRepository.TOTAL_CAMPAIGN_LEVELS >= 120)

        for (tier in DifficultyTier.entries) {
            assertEquals("All tiers must have exactly 3 heart lives", 3, tier.maxLives)
        }

        for (id in 1..LevelRepository.TOTAL_CAMPAIGN_LEVELS) {
            val spec = SilhouetteMasks.getSilhouetteForLevel(id)
            val level = LevelRepository.getLevel(id)
            assertTrue("Level $id must contain arrows", level.arrows.isNotEmpty())
            assertTrue(
                "Level $id (${level.name}) must be 100% solvable",
                PuzzleEngine.verifySolvable(level.arrows, level.cols, level.rows)
            )
            val seen = HashSet<com.example.game.GridPos>()
            for (arrow in level.arrows) {
                assertTrue("Arrow length >= 2 in level $id", arrow.cells.size >= 2)
                // Verify strict collinear head-neck invariant (razor-clean arrowheads!)
                val neck = arrow.cells[arrow.cells.lastIndex - 1]
                assertEquals(
                    "Arrow head must be strictly collinear with neck in level $id",
                    neck.step(arrow.direction),
                    arrow.head
                )
                for (i in arrow.cells.indices) {
                    val cell = arrow.cells[i]
                    assertTrue("No overlapping cell at $cell in level $id", seen.add(cell))
                    if (i > 0) {
                        val prev = arrow.cells[i - 1]
                        val dist = abs(cell.col - prev.col) + abs(cell.row - prev.row)
                        assertEquals("Adjacent cells must be orthogonal in level $id", 1, dist)
                    }
                }
            }
            val coverageRatio = seen.size.toFloat() / spec.mask.size.coerceAtLeast(1)
            assertTrue(
                "Level $id (${level.name}) coverage ${(coverageRatio * 100).toInt()}% should be >= 85%",
                coverageRatio >= 0.85f
            )
            assertNotNull(
                "Hint solver must always find an unblocked arrow in level $id",
                PuzzleEngine.findBestHintArrow(level.arrows, level.cols, level.rows)
            )
        }
    }

    @Test
    fun difficultyIncreasesProgressivelyAcrossCampaign() {
        val earlyProfile = LevelRepository.difficultyProfileForLevel(1)
        val midProfile = LevelRepository.difficultyProfileForLevel(60)
        val lateProfile = LevelRepository.difficultyProfileForLevel(120)

        assertTrue(midProfile.turnBias > earlyProfile.turnBias)
        assertTrue(lateProfile.turnBias > midProfile.turnBias)
        assertTrue(midProfile.interlockBonus > earlyProfile.interlockBonus)
        assertTrue(lateProfile.interlockBonus > midProfile.interlockBonus)
        assertTrue(lateProfile.maxArrowLen > earlyProfile.maxArrowLen)

        val lv1 = LevelRepository.getLevel(1)
        val lv27 = LevelRepository.getLevel(27)
        val lv40 = LevelRepository.getLevel(40)
        val lv99 = LevelRepository.getLevel(99)
        val lv120 = LevelRepository.getLevel(120)

        assertEquals("Anchor", lv27.name)
        assertEquals("Dog", lv40.name)
        assertTrue(lv99.name.startsWith("Butterfly"))

        // Verify 3x-4x high arrow density on every level (board packed full of arrows!)
        assertTrue("Level 1 (${lv1.arrows.size} arrows) must have >= 45 arrows", lv1.arrows.size >= 45)
        assertTrue("Level 27 Anchor (${lv27.arrows.size} arrows) must have >= 45 arrows", lv27.arrows.size >= 45)
        assertTrue("Level 40 Dog (${lv40.arrows.size} arrows) must have >= 75 arrows", lv40.arrows.size >= 75)
        assertTrue("Level 99 Butterfly (${lv99.arrows.size} arrows) must have >= 100 arrows", lv99.arrows.size >= 100)
        assertTrue("Level 120 (${lv120.arrows.size} arrows) must have >= 120 arrows", lv120.arrows.size >= 120)

        val lv1Cells = lv1.arrows.sumOf { it.cells.size }
        val lv120Cells = lv120.arrows.sumOf { it.cells.size }
        assertTrue(
            "Level 120 ($lv120Cells cells) must be much denser than Level 1 ($lv1Cells cells)",
            lv120Cells > lv1Cells * 2
        )
        assertTrue(
            "Level 120 bends must exceed Level 1 bends",
            PuzzleEngine.countTotalBends(lv120.arrows) > PuzzleEngine.countTotalBends(lv1.arrows) * 2
        )
        assertTrue(
            "Level 120 must have deep multi-wave dependencies",
            PuzzleEngine.measureDependencyDepth(lv120.arrows, lv120.cols, lv120.rows) >= 12
        )
    }

    @Test
    fun twoPlayerMatchesAreSolvable() {
        for (match in 0 until 20) {
            val vs = LevelRepository.getTwoPlayerLevel(match)
            assertTrue("2P Match #$match (${vs.name}) must have arrows", vs.arrows.isNotEmpty())
            assertTrue(
                "2P Match #$match (${vs.name}) must be 100% solvable",
                PuzzleEngine.verifySolvable(vs.arrows, vs.cols, vs.rows)
            )
        }
    }

    @Test
    fun dailyChallengesAreSolvable() {
        for (day in 1..20) {
            val daily = LevelRepository.getDailyLevel(day)
            assertTrue("Daily #$day must have arrows", daily.arrows.isNotEmpty())
            assertTrue(
                "Daily #$day must be 100% solvable",
                PuzzleEngine.verifySolvable(daily.arrows, daily.cols, daily.rows)
            )
        }
    }

    @Test
    fun shuffleRemainingBoardPreservesSolvability() {
        val level = LevelRepository.getLevel(4) // Butterfly
        val shuffled = PuzzleEngine.shuffleRemainingBoard(
            activeArrows = level.arrows,
            cols = level.cols,
            rows = level.rows,
            tier = level.tier,
            seed = 99999L
        )
        assertNotNull(shuffled)
        assertTrue(PuzzleEngine.verifySolvable(shuffled!!, level.cols, level.rows))
    }
}
