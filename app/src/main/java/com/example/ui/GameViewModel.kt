package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientMusicEngine
import com.example.audio.AsmrSoundEngine
import com.example.audio.HapticsManager
import com.example.data.GamePreferencesRepository
import com.example.data.LeaderboardCategory
import com.example.data.LeaderboardData
import com.example.data.LeaderboardRepository
import com.example.data.LocalScoreEntry
import com.example.data.PersistedProgress
import com.example.game.ArrowPiece
import com.example.game.ArrowSkinId
import com.example.game.BlockedArrowAnim
import com.example.game.BurstParticle
import com.example.game.ConfettiPiece
import com.example.game.ExitingArrowAnim
import com.example.game.FloatingCallout
import com.example.game.GameOutcome
import com.example.game.GameThemeId
import com.example.game.LevelDefinition
import com.example.game.LevelRepository
import com.example.game.PuzzleEngine
import com.example.game.RewardType
import com.example.monetization.AdOverlayState
import com.example.monetization.MonetizationService
import com.example.monetization.SimulatedMonetizationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class AppScreen {
    HOME,
    PLAY,
    LEADERBOARD
}

enum class GameMode {
    SOLO,
    DAILY,
    TWO_PLAYER
}

enum class ActiveModal {
    NONE,
    LEVEL_SELECT,
    SHOP
}

data class TwoPlayerState(
    val currentTurn: Int = 1,
    val p1Score: Int = 0,
    val p2Score: Int = 0,
    val p1Lives: Int = 3,
    val p2Lives: Int = 3,
    val p1Streak: Int = 0,
    val p2Streak: Int = 0,
    val p1MaxStreak: Int = 0,
    val p2MaxStreak: Int = 0,
    val matchIndex: Int = 0,
    val winnerPlayer: Int = 0, // 0 = tie, 1 = Player 1, 2 = Player 2
    val winReason: String = ""
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val gameMode: GameMode = GameMode.SOLO,
    val twoPlayer: TwoPlayerState = TwoPlayerState(),
    val level: LevelDefinition = LevelRepository.getLevel(1),
    val activeArrows: List<ArrowPiece> = emptyList(),
    val totalArrowsInLevel: Int = 0,
    val exitingArrows: List<ExitingArrowAnim> = emptyList(),
    val blockedAnim: BlockedArrowAnim? = null,
    val markedBlockedArrowIds: Set<Int> = emptySet(),
    val hintArrowId: Int? = null,
    val floatingCallouts: List<FloatingCallout> = emptyList(),
    val burstParticles: List<BurstParticle> = emptyList(),
    val confettiPieces: List<ConfettiPiece> = emptyList(),
    val lives: Int = 3,
    val maxLives: Int = 3,
    val mistakes: Int = 0,
    val comboCount: Int = 0,
    val maxCombo: Int = 0,
    val outcome: GameOutcome = GameOutcome.PLAYING,
    val earnedStars: Int = 0,
    val earnedCoinsThisLevel: Int = 0,
    val lastRunScore: Int = 0,
    val coinsDoubled: Boolean = false,
    val elapsedMs: Long = 0L,
    val progress: PersistedProgress = PersistedProgress(),
    val leaderboard: LeaderboardData = LeaderboardData(),
    val activeModal: ActiveModal = ActiveModal.NONE,
    val statusBannerText: String? = null,
    val boardResetToken: Int = 0
) {
    val comboMultiplier: Int
        get() = when {
            comboCount >= 10 -> 8
            comboCount >= 6 -> 4
            comboCount >= 3 -> 2
            else -> 1
        }

    val clearedCount: Int
        get() = (totalArrowsInLevel - activeArrows.size).coerceAtLeast(0)

    val completionFraction: Float
        get() = if (totalArrowsInLevel <= 0) 0f else clearedCount.toFloat() / totalArrowsInLevel.toFloat()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val leaderboardRepository = LeaderboardRepository(application.applicationContext)
    private val soundEngine = AsmrSoundEngine()
    private val ambientMusic = AmbientMusicEngine()
    private val hapticsManager = HapticsManager(application.applicationContext)
    val monetizationService: MonetizationService = SimulatedMonetizationService()

    val adOverlayState: StateFlow<AdOverlayState> = monetizationService.adOverlayState

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var hintJob: Job? = null
    private var bannerJob: Job? = null
    private var calloutIdCounter = 1L
    private var shuffleCounter = 1
    private var twoPlayerMatchCounter = 0

    private val streakBadges = listOf(
        "CLEAN!",
        "SMOOTH!",
        "FLOW STATE!",
        "LOCKED IN!",
        "UNSTOPPABLE!",
        "NO CRUMBS!"
    )

    init {
        viewModelScope.launch {
            val initial = repository.progressFlow.first()
            soundEngine.isEnabled = initial.soundEnabled
            hapticsManager.isEnabled = initial.soundEnabled
            ambientMusic.setTheme(initial.activeTheme)
            ambientMusic.setEnabled(initial.musicEnabled)
            val savedLevel = LevelRepository.getLevel(
                initial.currentLevelId.coerceIn(1, LevelRepository.TOTAL_CAMPAIGN_LEVELS)
            )
            _uiState.update {
                it.copy(
                    progress = initial,
                    level = savedLevel,
                    activeArrows = savedLevel.arrows,
                    totalArrowsInLevel = savedLevel.arrows.size
                )
            }

            repository.progressFlow.collect { persisted ->
                soundEngine.isEnabled = persisted.soundEnabled
                hapticsManager.isEnabled = persisted.soundEnabled
                ambientMusic.setTheme(persisted.activeTheme)
                ambientMusic.setEnabled(persisted.musicEnabled)
                _uiState.update { it.copy(progress = persisted) }
            }
        }
        viewModelScope.launch {
            leaderboardRepository.leaderboardFlow.collect { lb ->
                _uiState.update { it.copy(leaderboard = lb) }
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        ambientMusic.setForeground(inForeground)
    }

    override fun onCleared() {
        ambientMusic.release()
        super.onCleared()
    }

    fun goHome() {
        hintJob?.cancel()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                activeModal = ActiveModal.NONE
            )
        }
    }

    fun openLeaderboard() {
        hintJob?.cancel()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.LEADERBOARD,
                activeModal = ActiveModal.NONE
            )
        }
    }

    fun updatePlayerNickname(name: String) {
        viewModelScope.launch {
            leaderboardRepository.updateNickname(name)
        }
        showTransientBanner("Player tag saved")
    }

    fun clearLocalLeaderboard() {
        viewModelScope.launch {
            leaderboardRepository.clearLocalScores()
        }
        showTransientBanner("Local records cleared")
    }

    fun continueSoloCampaign() {
        val currentId = _uiState.value.progress.currentLevelId.coerceIn(1, LevelRepository.TOTAL_CAMPAIGN_LEVELS)
        loadCampaignLevel(currentId)
    }

    fun loadCampaignLevel(levelId: Int) {
        val clamped = levelId.coerceIn(1, LevelRepository.TOTAL_CAMPAIGN_LEVELS)
        val level = LevelRepository.getLevel(clamped)
        startLevel(level, GameMode.SOLO)
        viewModelScope.launch {
            repository.saveProgress { it.copy(currentLevelId = clamped) }
        }
    }

    fun loadDailyChallenge() {
        val dailyLevel = LevelRepository.getDailyLevel()
        startLevel(dailyLevel, GameMode.DAILY)
    }

    fun startTwoPlayerMatch(matchIndex: Int = twoPlayerMatchCounter++) {
        val vsLevel = LevelRepository.getTwoPlayerLevel(matchIndex)
        hintJob?.cancel()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PLAY,
                gameMode = GameMode.TWO_PLAYER,
                twoPlayer = TwoPlayerState(matchIndex = matchIndex),
                level = vsLevel,
                activeArrows = vsLevel.arrows,
                totalArrowsInLevel = vsLevel.arrows.size,
                exitingArrows = emptyList(),
                blockedAnim = null,
                markedBlockedArrowIds = emptySet(),
                hintArrowId = null,
                floatingCallouts = emptyList(),
                burstParticles = emptyList(),
                confettiPieces = emptyList(),
                lives = 3,
                maxLives = 3,
                mistakes = 0,
                comboCount = 0,
                maxCombo = 0,
                outcome = GameOutcome.PLAYING,
                earnedStars = 0,
                earnedCoinsThisLevel = 0,
                coinsDoubled = false,
                elapsedMs = 0L,
                activeModal = ActiveModal.NONE,
                boardResetToken = it.boardResetToken + 1
            )
        }
        startLevelTimer()
    }

    fun restartCurrentLevel() {
        val state = _uiState.value
        when (state.gameMode) {
            GameMode.TWO_PLAYER -> startTwoPlayerMatch(state.twoPlayer.matchIndex)
            GameMode.DAILY -> startLevel(LevelRepository.getDailyLevel(state.level.dailyNumber), GameMode.DAILY)
            GameMode.SOLO -> startLevel(LevelRepository.getLevel(state.level.id), GameMode.SOLO)
        }
    }

    private fun startLevel(level: LevelDefinition, mode: GameMode) {
        hintJob?.cancel()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PLAY,
                gameMode = mode,
                level = level,
                activeArrows = level.arrows,
                totalArrowsInLevel = level.arrows.size,
                exitingArrows = emptyList(),
                blockedAnim = null,
                markedBlockedArrowIds = emptySet(),
                hintArrowId = null,
                floatingCallouts = emptyList(),
                burstParticles = emptyList(),
                confettiPieces = emptyList(),
                lives = level.tier.maxLives,
                maxLives = level.tier.maxLives,
                mistakes = 0,
                comboCount = 0,
                maxCombo = 0,
                outcome = GameOutcome.PLAYING,
                earnedStars = 0,
                earnedCoinsThisLevel = 0,
                coinsDoubled = false,
                elapsedMs = 0L,
                activeModal = ActiveModal.NONE,
                boardResetToken = it.boardResetToken + 1
            )
        }
        startLevelTimer()
    }

    private fun startLevelTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceAtLeast(0L)
                lastTick = now
                val s = _uiState.value
                if (s.outcome != GameOutcome.PLAYING || s.currentScreen != AppScreen.PLAY) break
                if (s.activeModal == ActiveModal.NONE && adOverlayState.value is AdOverlayState.Hidden) {
                    _uiState.update { it.copy(elapsedMs = it.elapsedMs + delta) }
                }
            }
        }
    }

    fun onArrowTapped(arrowId: Int) {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.PLAY || state.outcome != GameOutcome.PLAYING) return
        val arrow = state.activeArrows.firstOrNull { it.id == arrowId } ?: return

        val blockingCell = PuzzleEngine.findBlockingCell(
            arrow = arrow,
            activeArrows = state.activeArrows,
            cols = state.level.cols,
            rows = state.level.rows
        )

        if (blockingCell == null) {
            if (state.gameMode == GameMode.TWO_PLAYER) {
                executeTwoPlayerSlide(arrow)
            } else {
                executeArrowSlide(arrow)
            }
        } else {
            val dist = abs(blockingCell.col - arrow.head.col) + abs(blockingCell.row - arrow.head.row)
            if (state.gameMode == GameMode.TWO_PLAYER) {
                executeTwoPlayerBlocked(arrow, (dist - 0.55f).coerceIn(0.25f, 1.1f))
            } else {
                executeBlockedCollision(arrow, (dist - 0.55f).coerceIn(0.25f, 1.1f))
            }
        }
    }

    private fun executeTwoPlayerSlide(arrow: ArrowPiece) {
        val nowNanos = System.nanoTime()
        val prev = _uiState.value
        val tp = prev.twoPlayer
        val activePlayer = tp.currentTurn
        val newActive = prev.activeArrows.filter { it.id != arrow.id }

        val updatedTp = if (activePlayer == 1) {
            val streak = tp.p1Streak + 1
            val pts = 10 + arrow.cells.size * 5 + (streak - 1) * 5
            tp.copy(
                currentTurn = 2,
                p1Score = tp.p1Score + pts,
                p1Streak = streak,
                p1MaxStreak = maxOf(tp.p1MaxStreak, streak)
            )
        } else {
            val streak = tp.p2Streak + 1
            val pts = 10 + arrow.cells.size * 5 + (streak - 1) * 5
            tp.copy(
                currentTurn = 1,
                p2Score = tp.p2Score + pts,
                p2Streak = streak,
                p2MaxStreak = maxOf(tp.p2MaxStreak, streak)
            )
        }

        val earnedPts = if (activePlayer == 1) updatedTp.p1Score - tp.p1Score else updatedTp.p2Score - tp.p2Score
        val activeStreak = if (activePlayer == 1) updatedTp.p1Streak else updatedTp.p2Streak

        soundEngine.playSlidePop((activeStreak - 1).coerceAtLeast(0))
        hapticsManager.tapPop(isStreak = activeStreak >= 2)

        val newCallouts = ArrayList(prev.floatingCallouts.filter { nowNanos - it.createdAtNanos < 950_000_000L })
        newCallouts.add(
            FloatingCallout(
                id = calloutIdCounter++,
                text = "P$activePlayer +$earnedPts",
                gridX = arrow.head.col + 0.5f,
                gridY = arrow.head.row + 0.25f,
                isComboBadge = activeStreak >= 3,
                createdAtNanos = nowNanos
            )
        )

        val particles = spawnBurstParticles(
            gridX = arrow.head.col + 0.5f,
            gridY = arrow.head.row + 0.5f,
            count = 11,
            isError = false,
            nowNanos = nowNanos
        )

        val cleanedExiting = prev.exitingArrows.filter { nowNanos - it.startTimeNanos < 700_000_000L } +
            ExitingArrowAnim(arrow = arrow, startTimeNanos = nowNanos, colorIndex = arrow.colorVariant)
        val cleanedParticles = prev.burstParticles.filter {
            (nowNanos - it.createdAtNanos) / 1_000_000f < it.lifetimeMs
        } + particles

        _uiState.update {
            it.copy(
                twoPlayer = updatedTp,
                activeArrows = newActive,
                exitingArrows = cleanedExiting,
                markedBlockedArrowIds = it.markedBlockedArrowIds - arrow.id,
                hintArrowId = if (it.hintArrowId == arrow.id) null else it.hintArrowId,
                floatingCallouts = newCallouts,
                burstParticles = cleanedParticles
            )
        }

        if (newActive.isEmpty()) {
            val winner = when {
                updatedTp.p1Score > updatedTp.p2Score -> 1
                updatedTp.p2Score > updatedTp.p1Score -> 2
                else -> 0
            }
            finishTwoPlayerMatch(
                winner = winner,
                reason = if (winner == 0) "Perfect Tie!" else "Board Cleared • Score Victory"
            )
        }
    }

    private fun executeTwoPlayerBlocked(arrow: ArrowPiece, impactDistCells: Float) {
        val nowNanos = System.nanoTime()
        val prev = _uiState.value
        val tp = prev.twoPlayer
        val activePlayer = tp.currentTurn

        soundEngine.playBlockedThud()
        hapticsManager.blockedRattle()

        val impactX = arrow.head.col + 0.5f + arrow.direction.dx * 0.45f
        val impactY = arrow.head.row + 0.5f + arrow.direction.dy * 0.45f
        val sparks = spawnBurstParticles(
            gridX = impactX,
            gridY = impactY,
            count = 10,
            isError = true,
            nowNanos = nowNanos
        )

        val updatedTp = if (activePlayer == 1) {
            tp.copy(
                currentTurn = 2,
                p1Lives = (tp.p1Lives - 1).coerceAtLeast(0),
                p1Streak = 0
            )
        } else {
            tp.copy(
                currentTurn = 1,
                p2Lives = (tp.p2Lives - 1).coerceAtLeast(0),
                p2Streak = 0
            )
        }

        _uiState.update {
            it.copy(
                twoPlayer = updatedTp,
                blockedAnim = BlockedArrowAnim(
                    arrowId = arrow.id,
                    startTimeNanos = nowNanos,
                    impactDistanceCells = impactDistCells
                ),
                markedBlockedArrowIds = it.markedBlockedArrowIds + arrow.id,
                burstParticles = it.burstParticles.filter { p ->
                    (nowNanos - p.createdAtNanos) / 1_000_000f < p.lifetimeMs
                } + sparks
            )
        }

        if (updatedTp.p1Lives <= 0 || updatedTp.p2Lives <= 0) {
            val winner = if (updatedTp.p1Lives <= 0) 2 else 1
            finishTwoPlayerMatch(
                winner = winner,
                reason = "Knockout • Player $activePlayer ran out of hearts"
            )
        }

        viewModelScope.launch {
            delay(440L)
            _uiState.update { current ->
                if (current.blockedAnim?.startTimeNanos == nowNanos) {
                    current.copy(blockedAnim = null)
                } else {
                    current
                }
            }
        }
    }

    private fun finishTwoPlayerMatch(winner: Int, reason: String) {
        timerJob?.cancel()
        val confetti = buildConfettiWave()
        soundEngine.playLevelComplete()
        hapticsManager.levelComplete()
        val bonusCoins = 30
        val snapshot = _uiState.value
        val tp = snapshot.twoPlayer
        val bestScore = maxOf(tp.p1Score, tp.p2Score)
        val bestStreak = if (winner == 2) tp.p2MaxStreak else tp.p1MaxStreak
        val winnerLabel = when (winner) {
            1 -> "Player 1"
            2 -> "Player 2"
            else -> "P1 & P2 Draw"
        }

        _uiState.update {
            it.copy(
                twoPlayer = it.twoPlayer.copy(winnerPlayer = winner, winReason = reason),
                outcome = GameOutcome.WON,
                earnedCoinsThisLevel = bonusCoins,
                lastRunScore = bestScore,
                confettiPieces = confetti
            )
        }
        viewModelScope.launch {
            repository.saveProgress { it.copy(coins = it.coins + bonusCoins) }
            leaderboardRepository.recordScore(
                LocalScoreEntry(
                    id = System.currentTimeMillis(),
                    playerName = winnerLabel,
                    category = LeaderboardCategory.VERSUS,
                    levelLabel = "2P VS",
                    shapeName = snapshot.level.name,
                    score = bestScore,
                    timeMs = snapshot.elapsedMs,
                    maxCombo = bestStreak,
                    stars = 3,
                    mistakes = 0
                )
            )
        }
    }

    private fun executeArrowSlide(arrow: ArrowPiece) {
        val nowNanos = System.nanoTime()
        val prev = _uiState.value
        val newCombo = prev.comboCount + 1
        val newMaxCombo = maxOf(prev.maxCombo, newCombo)
        val newActive = prev.activeArrows.filter { it.id != arrow.id }
        val multiplier = when {
            newCombo >= 10 -> 8
            newCombo >= 6 -> 4
            newCombo >= 3 -> 2
            else -> 1
        }
        val pointsEarned = 10 * multiplier

        soundEngine.playSlidePop(newCombo - 1)
        hapticsManager.tapPop(isStreak = newCombo >= 3)

        val newCallouts = ArrayList(prev.floatingCallouts.filter { nowNanos - it.createdAtNanos < 950_000_000L })
        newCallouts.add(
            FloatingCallout(
                id = calloutIdCounter++,
                text = "+$pointsEarned",
                gridX = arrow.head.col + 0.5f,
                gridY = arrow.head.row + 0.25f,
                isComboBadge = false,
                createdAtNanos = nowNanos
            )
        )
        if (newCombo >= 3 && (newCombo == 3 || newCombo == 5 || newCombo == 8 || newCombo % 4 == 0)) {
            val badge = streakBadges[(newCombo / 2).coerceIn(0, streakBadges.lastIndex)]
            newCallouts.add(
                FloatingCallout(
                    id = calloutIdCounter++,
                    text = "$badge ${multiplier}x",
                    gridX = arrow.head.col + 0.5f,
                    gridY = arrow.head.row - 0.35f,
                    isComboBadge = true,
                    createdAtNanos = nowNanos
                )
            )
        }

        val particles = spawnBurstParticles(
            gridX = arrow.head.col + 0.5f,
            gridY = arrow.head.row + 0.5f,
            count = if (newCombo >= 5) 14 else 9,
            isError = false,
            nowNanos = nowNanos
        )

        val cleanedExiting = prev.exitingArrows.filter { nowNanos - it.startTimeNanos < 700_000_000L } +
            ExitingArrowAnim(arrow = arrow, startTimeNanos = nowNanos, colorIndex = arrow.colorVariant)

        val cleanedParticles = prev.burstParticles.filter {
            (nowNanos - it.createdAtNanos) / 1_000_000f < it.lifetimeMs
        } + particles

        _uiState.update {
            it.copy(
                activeArrows = newActive,
                exitingArrows = cleanedExiting,
                markedBlockedArrowIds = it.markedBlockedArrowIds - arrow.id,
                hintArrowId = if (it.hintArrowId == arrow.id) null else it.hintArrowId,
                comboCount = newCombo,
                maxCombo = newMaxCombo,
                floatingCallouts = newCallouts,
                burstParticles = cleanedParticles
            )
        }

        if (newActive.isEmpty()) {
            handleLevelWon(newMaxCombo)
        }
    }

    private fun executeBlockedCollision(arrow: ArrowPiece, impactDistCells: Float) {
        val nowNanos = System.nanoTime()
        val prev = _uiState.value
        val remainingLives = (prev.lives - 1).coerceAtLeast(0)
        val totalMistakes = prev.mistakes + 1

        soundEngine.playBlockedThud()
        hapticsManager.blockedRattle()

        val impactX = arrow.head.col + 0.5f + arrow.direction.dx * 0.45f
        val impactY = arrow.head.row + 0.5f + arrow.direction.dy * 0.45f
        val sparks = spawnBurstParticles(
            gridX = impactX,
            gridY = impactY,
            count = 10,
            isError = true,
            nowNanos = nowNanos
        )

        val outcome = if (remainingLives <= 0) GameOutcome.LOST else GameOutcome.PLAYING
        if (outcome == GameOutcome.LOST) {
            timerJob?.cancel()
        }

        _uiState.update {
            it.copy(
                lives = remainingLives,
                mistakes = totalMistakes,
                comboCount = 0,
                blockedAnim = BlockedArrowAnim(
                    arrowId = arrow.id,
                    startTimeNanos = nowNanos,
                    impactDistanceCells = impactDistCells
                ),
                markedBlockedArrowIds = it.markedBlockedArrowIds + arrow.id,
                burstParticles = it.burstParticles.filter { p ->
                    (nowNanos - p.createdAtNanos) / 1_000_000f < p.lifetimeMs
                } + sparks,
                outcome = outcome
            )
        }

        viewModelScope.launch {
            delay(440L)
            _uiState.update { current ->
                if (current.blockedAnim?.startTimeNanos == nowNanos) {
                    current.copy(blockedAnim = null)
                } else {
                    current
                }
            }
        }
    }

    private fun handleLevelWon(finalMaxCombo: Int) {
        timerJob?.cancel()
        val state = _uiState.value
        val stars = when {
            state.mistakes == 0 -> 3
            state.mistakes == 1 -> 2
            else -> 1
        }
        val comboBonus = (finalMaxCombo * 2).coerceAtMost(40)
        val starBonus = stars * 10
        val coinsEarned = state.level.tier.baseCoinReward + starBonus + comboBonus

        // Competitive score: arrow density + combo mastery + accuracy + speed bonus
        val elapsedSec = (state.elapsedMs / 1000L).coerceAtLeast(1L)
        val speedBonus = (300 - elapsedSec.toInt() * 2).coerceIn(20, 260)
        val runScore = (state.totalArrowsInLevel * 25) +
            (finalMaxCombo * 20) +
            (stars * 75) +
            speedBonus -
            (state.mistakes * 40)
        val finalScore = runScore.coerceAtLeast(50)

        val confetti = buildConfettiWave()
        soundEngine.playLevelComplete()
        hapticsManager.levelComplete()

        _uiState.update {
            it.copy(
                outcome = GameOutcome.WON,
                earnedStars = stars,
                earnedCoinsThisLevel = coinsEarned,
                lastRunScore = finalScore,
                confettiPieces = confetti
            )
        }

        viewModelScope.launch {
            leaderboardRepository.recordScore(
                LocalScoreEntry(
                    id = System.currentTimeMillis(),
                    playerName = state.leaderboard.playerNickname,
                    category = if (state.level.isDaily) LeaderboardCategory.DAILY else LeaderboardCategory.SOLO,
                    levelLabel = if (state.level.isDaily) "Daily #${state.level.dailyNumber}" else "Lv.${state.level.id}",
                    shapeName = state.level.name,
                    score = finalScore,
                    timeMs = state.elapsedMs,
                    maxCombo = finalMaxCombo,
                    stars = stars,
                    mistakes = state.mistakes,
                    dailyNumber = state.level.dailyNumber
                )
            )
            repository.saveProgress { p ->
                val newCompletedCount = p.completedLevelsCount + 1
                if (state.level.isDaily) {
                    val todayKey = LevelRepository.getTodayDateKey()
                    val alreadyCompletedToday = p.lastDailyDateKey == todayKey
                    val nextStreak = if (alreadyCompletedToday) p.dailyStreak.coerceAtLeast(1) else p.dailyStreak + 1
                    val bestMs = if (p.bestDailyTimeMs == 0L || state.elapsedMs < p.bestDailyTimeMs) {
                        state.elapsedMs
                    } else {
                        p.bestDailyTimeMs
                    }
                    p.copy(
                        coins = p.coins + coinsEarned,
                        dailyStreak = nextStreak,
                        lastDailyDateKey = todayKey,
                        bestDailyTimeMs = bestMs,
                        completedLevelsCount = newCompletedCount
                    )
                } else {
                    val nextUnlocked = maxOf(
                        p.highestUnlockedLevel,
                        (state.level.id + 1).coerceAtMost(LevelRepository.TOTAL_CAMPAIGN_LEVELS)
                    )
                    val prevBest = p.levelStars[state.level.id] ?: 0
                    val updatedStars = p.levelStars.toMutableMap().apply {
                        put(state.level.id, maxOf(prevBest, stars))
                    }
                    p.copy(
                        highestUnlockedLevel = nextUnlocked,
                        coins = p.coins + coinsEarned,
                        levelStars = updatedStars,
                        completedLevelsCount = newCompletedCount
                    )
                }
            }
        }
    }

    fun proceedToNextLevel() {
        val state = _uiState.value
        if (state.gameMode == GameMode.TWO_PLAYER) {
            startTwoPlayerMatch()
            return
        }
        val completedCount = state.progress.completedLevelsCount
        val goNext: () -> Unit = {
            if (state.level.isDaily) {
                loadCampaignLevel(state.progress.highestUnlockedLevel)
            } else {
                val nextId = if (state.level.id < LevelRepository.TOTAL_CAMPAIGN_LEVELS) {
                    state.level.id + 1
                } else {
                    1
                }
                loadCampaignLevel(nextId)
            }
        }

        if (monetizationService.shouldTriggerInterstitial(completedCount)) {
            monetizationService.showInterstitialAd(completedCount, onDismissed = goNext)
        } else {
            goNext()
        }
    }

    fun useSmartHint() {
        val state = _uiState.value
        if (state.outcome != GameOutcome.PLAYING || state.activeArrows.isEmpty()) return
        if (state.hintArrowId != null) return

        val hasFree = state.progress.freeHints > 0
        val canAfford = state.progress.coins >= SimulatedMonetizationService.HINT_COIN_COST

        if (!hasFree && !canAfford) {
            monetizationService.showRewardedAd(RewardType.HINT) {
                triggerHintAnimation()
            }
            return
        }

        viewModelScope.launch {
            repository.saveProgress { p ->
                if (p.freeHints > 0) {
                    p.copy(freeHints = p.freeHints - 1)
                } else {
                    p.copy(coins = (p.coins - SimulatedMonetizationService.HINT_COIN_COST).coerceAtLeast(0))
                }
            }
        }
        triggerHintAnimation()
    }

    private fun triggerHintAnimation() {
        val state = _uiState.value
        val bestArrow = PuzzleEngine.findBestHintArrow(
            activeArrows = state.activeArrows,
            cols = state.level.cols,
            rows = state.level.rows
        ) ?: return

        soundEngine.playHintChime()
        hapticsManager.hintPulse()
        _uiState.update { it.copy(hintArrowId = bestArrow.id) }

        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(540L)
            val current = _uiState.value
            if (current.outcome == GameOutcome.PLAYING && current.activeArrows.any { it.id == bestArrow.id }) {
                if (current.gameMode == GameMode.TWO_PLAYER) {
                    executeTwoPlayerSlide(bestArrow)
                } else {
                    executeArrowSlide(bestArrow)
                }
            }
        }
    }

    fun useShuffleNudge() {
        val state = _uiState.value
        if (state.outcome != GameOutcome.PLAYING || state.activeArrows.isEmpty()) return

        val hasFree = state.progress.freeNudges > 0
        val canAfford = state.progress.coins >= SimulatedMonetizationService.NUDGE_COIN_COST
        if (!hasFree && !canAfford) {
            showTransientBanner("Need ${SimulatedMonetizationService.NUDGE_COIN_COST} coins for Nudge")
            return
        }

        val shuffled = PuzzleEngine.shuffleRemainingBoard(
            activeArrows = state.activeArrows,
            cols = state.level.cols,
            rows = state.level.rows,
            tier = state.level.tier,
            seed = System.nanoTime() + (shuffleCounter++ * 9973L)
        )

        viewModelScope.launch {
            repository.saveProgress { p ->
                if (p.freeNudges > 0) {
                    p.copy(freeNudges = p.freeNudges - 1)
                } else {
                    p.copy(coins = (p.coins - SimulatedMonetizationService.NUDGE_COIN_COST).coerceAtLeast(0))
                }
            }
        }

        if (shuffled != null) {
            soundEngine.playShuffleSweep()
            hapticsManager.hintPulse()
            _uiState.update {
                it.copy(
                    activeArrows = shuffled,
                    markedBlockedArrowIds = emptySet(),
                    hintArrowId = null
                )
            }
            showTransientBanner("Board remixed • 100% solvable")
        } else {
            state.activeArrows.firstOrNull()?.let { arrow ->
                if (state.gameMode == GameMode.TWO_PLAYER) {
                    executeTwoPlayerSlide(arrow)
                } else {
                    executeArrowSlide(arrow)
                }
            }
        }
    }

    fun refillLivesWithCoins() {
        val state = _uiState.value
        val cost = SimulatedMonetizationService.EXTRA_LIFE_COIN_COST
        if (state.progress.coins < cost) {
            showTransientBanner("Not enough coins ($cost needed)")
            return
        }
        viewModelScope.launch {
            repository.saveProgress { it.copy(coins = it.coins - cost) }
        }
        restoreLivesAndResume()
    }

    fun refillLivesWithRewardedAd() {
        monetizationService.showRewardedAd(RewardType.EXTRA_LIFE) {
            restoreLivesAndResume()
        }
    }

    private fun restoreLivesAndResume() {
        soundEngine.playCoinSparkle()
        hapticsManager.hintPulse()
        _uiState.update {
            it.copy(
                lives = it.maxLives,
                outcome = GameOutcome.PLAYING
            )
        }
        startLevelTimer()
    }

    fun doubleCoinsWithRewardedAd() {
        val state = _uiState.value
        if (state.coinsDoubled || state.earnedCoinsThisLevel <= 0) return
        monetizationService.showRewardedAd(RewardType.DOUBLE_COINS) {
            val bonus = _uiState.value.earnedCoinsThisLevel
            soundEngine.playCoinSparkle()
            _uiState.update {
                it.copy(
                    earnedCoinsThisLevel = it.earnedCoinsThisLevel * 2,
                    coinsDoubled = true
                )
            }
            viewModelScope.launch {
                repository.saveProgress { it.copy(coins = it.coins + bonus) }
            }
        }
    }

    fun cycleTheme() {
        val progress = _uiState.value.progress
        val available = GameThemeId.entries.filter { it in progress.unlockedThemes }
        if (available.isEmpty()) return
        val nextIndex = (available.indexOf(progress.activeTheme) + 1) % available.size
        val nextTheme = available[nextIndex]
        selectTheme(nextTheme)
        showTransientBanner("Theme: ${nextTheme.displayName}")
    }

    fun selectTheme(themeId: GameThemeId) {
        val progress = _uiState.value.progress
        if (themeId !in progress.unlockedThemes) return
        hapticsManager.tapPop(isStreak = false)
        viewModelScope.launch {
            repository.saveProgress { it.copy(activeTheme = themeId) }
        }
    }

    fun purchaseOrEquipTheme(themeId: GameThemeId) {
        val progress = _uiState.value.progress
        if (themeId in progress.unlockedThemes) {
            selectTheme(themeId)
            return
        }
        if (progress.coins < themeId.price) {
            showTransientBanner("Need ${themeId.price} coins to unlock")
            return
        }
        soundEngine.playCoinSparkle()
        hapticsManager.tapPop(isStreak = true)
        viewModelScope.launch {
            repository.saveProgress {
                it.copy(
                    coins = it.coins - themeId.price,
                    unlockedThemes = it.unlockedThemes + themeId,
                    activeTheme = themeId
                )
            }
        }
    }

    fun purchaseOrEquipSkin(skinId: ArrowSkinId) {
        val progress = _uiState.value.progress
        if (skinId in progress.unlockedSkins) {
            hapticsManager.tapPop(isStreak = false)
            viewModelScope.launch {
                repository.saveProgress { it.copy(activeSkin = skinId) }
            }
            return
        }
        if (progress.coins < skinId.price) {
            showTransientBanner("Need ${skinId.price} coins to unlock")
            return
        }
        soundEngine.playCoinSparkle()
        hapticsManager.tapPop(isStreak = true)
        viewModelScope.launch {
            repository.saveProgress {
                it.copy(
                    coins = it.coins - skinId.price,
                    unlockedSkins = it.unlockedSkins + skinId,
                    activeSkin = skinId
                )
            }
        }
    }

    fun toggleSoundAndHaptics() {
        val next = !_uiState.value.progress.soundEnabled
        soundEngine.isEnabled = next
        hapticsManager.isEnabled = next
        if (next) {
            soundEngine.playSlidePop(2)
            hapticsManager.tapPop(isStreak = false)
        }
        viewModelScope.launch {
            repository.saveProgress { it.copy(soundEnabled = next) }
        }
    }

    fun toggleMusic() {
        val next = !_uiState.value.progress.musicEnabled
        ambientMusic.setEnabled(next)
        hapticsManager.tapPop(isStreak = false)
        showTransientBanner(if (next) "Ambient Music On" else "Ambient Music Off")
        viewModelScope.launch {
            repository.saveProgress { it.copy(musicEnabled = next) }
        }
    }

    fun openModal(modal: ActiveModal) {
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        _uiState.update { it.copy(activeModal = ActiveModal.NONE) }
    }

    fun buildShareableResultCard(): String {
        val state = _uiState.value
        val seconds = state.elapsedMs / 1000
        val mins = seconds / 60
        val secs = seconds % 60
        val timeText = "%d:%02d".format(mins, secs)
        val starRow = "⭐".repeat(state.earnedStars) + "☆".repeat(3 - state.earnedStars)
        val mistakeText = if (state.mistakes == 1) "1 mistake" else "${state.mistakes} mistakes"
        val heartRow = "❤️".repeat(state.lives) + "🖤".repeat((state.maxLives - state.lives).coerceAtLeast(0))
        val header = if (state.level.isDaily) {
            "I cleared Daily Shape #${state.level.dailyNumber} with $mistakeText 🔥"
        } else {
            "I cleared Arrow Escape Lv.${state.level.id} (${state.level.name}) with $mistakeText 🔥"
        }
        return buildString {
            appendLine(header)
            appendLine("$starRow  |  ⏱ $timeText  |  ⚡ ${state.maxCombo}x Flow")
            appendLine(heartRow)
            if (state.level.isDaily && state.progress.dailyStreak > 0) {
                append("🔥 ${state.progress.dailyStreak}-day Daily Streak")
            }
        }.trim()
    }

    private fun showTransientBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(statusBannerText = message) }
        bannerJob = viewModelScope.launch {
            delay(2000L)
            _uiState.update { it.copy(statusBannerText = null) }
        }
    }

    private fun spawnBurstParticles(
        gridX: Float,
        gridY: Float,
        count: Int,
        isError: Boolean,
        nowNanos: Long
    ): List<BurstParticle> {
        val rng = Random(nowNanos)
        val palette = if (isError) {
            listOf(0xFFFF3B5CL, 0xFFFF6B81L, 0xFFFDA4AFL)
        } else {
            listOf(0xFF38BDF8L, 0xFFA3E635L, 0xFFFACC15L, 0xFFC084FCL, 0xFFFB7185L)
        }
        return List(count) {
            val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 1.6f + rng.nextFloat() * 3.8f
            BurstParticle(
                startX = gridX,
                startY = gridY,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                radius = 3.2f + rng.nextFloat() * 4.5f,
                colorArgb = palette[it % palette.size],
                createdAtNanos = nowNanos,
                lifetimeMs = 380f + rng.nextFloat() * 240f
            )
        }
    }

    private fun buildConfettiWave(): List<ConfettiPiece> {
        val rng = Random(System.nanoTime())
        val colors = listOf(
            0xFF38BDF8L,
            0xFFA3E635L,
            0xFFFACC15L,
            0xFFEC4899L,
            0xFF7C3AEDL,
            0xFFFB7185L
        )
        return List(64) { i ->
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startYFraction = -0.05f - rng.nextFloat() * 0.45f,
                speedY = 0.28f + rng.nextFloat() * 0.42f,
                driftX = (rng.nextFloat() - 0.5f) * 0.18f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f,
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 10f + rng.nextFloat() * 8f,
                colorArgb = colors[i % colors.size],
                phase = rng.nextFloat() * 6.28f
            )
        }
    }
}
