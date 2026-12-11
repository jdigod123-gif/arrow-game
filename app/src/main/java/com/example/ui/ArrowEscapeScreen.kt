package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameOutcome
import com.example.monetization.AdOverlayState
import com.example.ui.theme.LocalArrowPalette

@Composable
fun ArrowEscapeScreen(
    viewModel: GameViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val adState by viewModel.adOverlayState.collectAsStateWithLifecycle()
    val palette = LocalArrowPalette.current

    // System back button dismisses modals first, then returns from Play/Leaderboard to Home
    BackHandler(enabled = state.activeModal != ActiveModal.NONE || state.currentScreen != AppScreen.HOME) {
        if (state.activeModal != ActiveModal.NONE) {
            viewModel.closeModal()
        } else if (state.currentScreen != AppScreen.HOME) {
            viewModel.goHome()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.currentScreen) {
            AppScreen.HOME -> {
                HomeScreen(
                    state = state,
                    onContinueSolo = viewModel::continueSoloCampaign,
                    onStartTwoPlayer = { viewModel.startTwoPlayerMatch() },
                    onStartDaily = viewModel::loadDailyChallenge,
                    onOpenLevels = { viewModel.openModal(ActiveModal.LEVEL_SELECT) },
                    onOpenLeaderboard = viewModel::openLeaderboard,
                    onOpenShop = { viewModel.openModal(ActiveModal.SHOP) },
                    onCycleTheme = viewModel::cycleTheme,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleSound = viewModel::toggleSoundAndHaptics
                )
            }

            AppScreen.LEADERBOARD -> {
                LeaderboardScreen(
                    state = state,
                    onBack = viewModel::goHome,
                    onPlaySolo = viewModel::continueSoloCampaign,
                    onPlayDaily = viewModel::loadDailyChallenge,
                    onUpdateNickname = viewModel::updatePlayerNickname
                )
            }

            AppScreen.PLAY -> {
                GameBoardCanvas(
                    state = state,
                    onArrowTap = viewModel::onArrowTapped,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                ) {
                    TopHudBar(
                        state = state,
                        onGoHome = viewModel::goHome,
                        onOpenLevels = { viewModel.openModal(ActiveModal.LEVEL_SELECT) },
                        onCycleTheme = viewModel::cycleTheme,
                        onToggleMusic = viewModel::toggleMusic,
                        onToggleSound = viewModel::toggleSoundAndHaptics
                    )
                    SubHudBar(
                        state = state,
                        onOpenShop = { viewModel.openModal(ActiveModal.SHOP) }
                    )

                    AnimatedVisibility(
                        visible = state.statusBannerText != null,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut()
                    ) {
                        state.statusBannerText?.let { banner ->
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clip(CircleShape)
                                    .background(palette.primaryAccent)
                                    .border(1.dp, palette.hudBorder, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = banner,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onPrimaryAccent
                                )
                            }
                        }
                    }
                }

                BottomActionDock(
                    state = state,
                    onOpenLevels = { viewModel.openModal(ActiveModal.LEVEL_SELECT) },
                    onUseHint = viewModel::useSmartHint,
                    onUseNudge = viewModel::useShuffleNudge,
                    onOpenShop = { viewModel.openModal(ActiveModal.SHOP) },
                    onRestart = viewModel::restartCurrentLevel,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )

                if (state.outcome == GameOutcome.WON && adState is AdOverlayState.Hidden) {
                    if (state.gameMode == GameMode.TWO_PLAYER) {
                        TwoPlayerResultOverlay(
                            state = state,
                            onRematchNextShape = { viewModel.startTwoPlayerMatch() },
                            onOpenLeaderboard = viewModel::openLeaderboard,
                            onGoHome = viewModel::goHome
                        )
                    } else {
                        LevelCompleteOverlay(
                            state = state,
                            shareText = viewModel.buildShareableResultCard(),
                            onDoubleCoins = viewModel::doubleCoinsWithRewardedAd,
                            onOpenLeaderboard = viewModel::openLeaderboard,
                            onReplay = viewModel::restartCurrentLevel,
                            onNextLevel = viewModel::proceedToNextLevel
                        )
                    }
                } else if (state.outcome == GameOutcome.LOST && adState is AdOverlayState.Hidden) {
                    SecondChanceOverlay(
                        coins = state.progress.coins,
                        onWatchAdRefill = viewModel::refillLivesWithRewardedAd,
                        onSpendCoinsRefill = viewModel::refillLivesWithCoins,
                        onRestart = viewModel::restartCurrentLevel
                    )
                }
            }
        }

        if (state.activeModal == ActiveModal.LEVEL_SELECT) {
            LevelSelectorModal(
                state = state,
                onSelectLevel = { levelId -> viewModel.loadCampaignLevel(levelId) },
                onStartDaily = viewModel::loadDailyChallenge,
                onClose = viewModel::closeModal
            )
        }

        if (state.activeModal == ActiveModal.SHOP) {
            ShopModal(
                state = state,
                onSelectOrBuySkin = viewModel::purchaseOrEquipSkin,
                onSelectOrBuyTheme = viewModel::purchaseOrEquipTheme,
                onClose = viewModel::closeModal
            )
        }

        SimulatedAdOverlay(
            overlayState = adState,
            onFinish = { grant -> viewModel.monetizationService.dismissOverlay(grant) }
        )
    }
}
