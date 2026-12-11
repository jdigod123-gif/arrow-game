package com.example.game

import androidx.compose.runtime.Immutable

@Immutable
data class GridPos(val col: Int, val row: Int) {
    fun step(dir: Direction, count: Int = 1): GridPos =
        GridPos(col + dir.dx * count, row + dir.dy * count)

    fun neighbors(): List<GridPos> = listOf(
        GridPos(col, row - 1),
        GridPos(col + 1, row),
        GridPos(col, row + 1),
        GridPos(col - 1, row)
    )
}

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

@Immutable
data class ArrowPiece(
    val id: Int,
    val cells: List<GridPos>,
    val direction: Direction,
    val colorVariant: Int = 0
) {
    val head: GridPos get() = cells.last()
    val tail: GridPos get() = cells.first()
}

@Immutable
data class LevelDifficultyProfile(
    val minArrowLen: Int,
    val maxArrowLen: Int,
    val turnBias: Float,
    val interlockBonus: Int,
    val targetDepthWaves: Int,
    val candidateTrials: Int
)

enum class DifficultyTier(
    val title: String,
    val pillLabel: String,
    val maxLives: Int,
    val minArrowLen: Int,
    val maxArrowLen: Int,
    val turnBias: Float,
    val baseCoinReward: Int
) {
    CHILL(
        title = "Chill",
        pillLabel = "Chill",
        maxLives = 3,
        minArrowLen = 2,
        maxArrowLen = 4,
        turnBias = 0.35f,
        baseCoinReward = 25
    ),
    FLOW(
        title = "Flow",
        pillLabel = "Spicy",
        maxLives = 3,
        minArrowLen = 3,
        maxArrowLen = 6,
        turnBias = 0.65f,
        baseCoinReward = 40
    ),
    LOCKED_IN(
        title = "Locked In",
        pillLabel = "Brainrot",
        maxLives = 3,
        minArrowLen = 4,
        maxArrowLen = 9,
        turnBias = 0.82f,
        baseCoinReward = 60
    ),
    UNHINGED(
        title = "Unhinged",
        pillLabel = "Unhinged",
        maxLives = 3,
        minArrowLen = 5,
        maxArrowLen = 12,
        turnBias = 0.92f,
        baseCoinReward = 85
    )
}

@Immutable
data class LevelDefinition(
    val id: Int,
    val name: String,
    val tag: String,
    val tier: DifficultyTier,
    val cols: Int,
    val rows: Int,
    val arrows: List<ArrowPiece>,
    val isDaily: Boolean = false,
    val dailyNumber: Int = 0
)

enum class GameThemeId(
    val displayName: String,
    val subtitle: String,
    val price: Int,
    val isCoreTheme: Boolean
) {
    WARM_PAPER("Warm Paper", "Cozy cream & espresso", 0, true),
    MIDNIGHT_OLED("Midnight OLED", "Pitch black & neon lime", 0, true),
    Y2K_AURA("Y2K Aura", "Lavender & electric violet", 0, true),
    MATCHA_ZEN("Matcha Zen", "Ceremonial sage & ink", 180, false),
    CYBER_SUNSET("Cyber Sunset", "Twilight plum & coral", 240, false)
}

enum class ArrowSkinId(
    val displayName: String,
    val subtitle: String,
    val price: Int
) {
    CLASSIC("Classic", "Crisp architectural stroke", 0),
    NEON_LASER("Neon Laser", "Glowing dual-beam energy", 120),
    DOTTED("Dotted", "Tactile stitched trail", 160),
    CANDY("Candy", "Glossy dual-tone ribbon", 220)
}

@Immutable
data class ExitingArrowAnim(
    val arrow: ArrowPiece,
    val startTimeNanos: Long,
    val colorIndex: Int
)

@Immutable
data class BlockedArrowAnim(
    val arrowId: Int,
    val startTimeNanos: Long,
    val impactDistanceCells: Float
)

@Immutable
data class FloatingCallout(
    val id: Long,
    val text: String,
    val gridX: Float,
    val gridY: Float,
    val isComboBadge: Boolean,
    val createdAtNanos: Long
)

@Immutable
data class BurstParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val colorArgb: Long,
    val createdAtNanos: Long,
    val lifetimeMs: Float
)

@Immutable
data class ConfettiPiece(
    val xFraction: Float,
    val startYFraction: Float,
    val speedY: Float,
    val driftX: Float,
    val rotationSpeed: Float,
    val widthDp: Float,
    val heightDp: Float,
    val colorArgb: Long,
    val phase: Float
)

enum class GameOutcome {
    PLAYING,
    WON,
    LOST
}

enum class RewardType(val title: String, val subtitle: String) {
    EXTRA_LIFE("Refill Lives", "Restore all life droplets to keep flowing"),
    HINT("Free Smart Hint", "Highlight & slide an unblocked arrow"),
    DOUBLE_COINS("Double Coins", "2× your coin payout for this level")
}
