package com.example.ui

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ArrowSkinId
import com.example.game.DifficultyTier
import com.example.game.GameThemeId
import com.example.game.LevelRepository
import com.example.monetization.AdOverlayState
import com.example.monetization.SimulatedMonetizationService
import com.example.ui.theme.GamePalettes
import com.example.ui.theme.LocalArrowPalette
import kotlinx.coroutines.delay

@Composable
fun LevelCompleteOverlay(
    state: GameUiState,
    shareText: String,
    onDoubleCoins: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit
) {
    val palette = LocalArrowPalette.current
    val context = LocalContext.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(20.dp)
            .testTag("victory_modal")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.5.dp, palette.hudBorder, RoundedCornerShape(30.dp))
                .padding(24.dp)
        ) {
            Text(
                text = if (state.level.isDaily) "DAILY CLEARED!" else "SHAPE UNLOCKED!",
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondaryAccent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.level.name,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.onSurface
            )

            Spacer(Modifier.height(14.dp))

            // 1-3 Stars Row
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in 1..3) {
                    val earned = i <= state.earnedStars
                    val starScale by animateFloatAsState(
                        targetValue = if (earned) 1.15f else 0.9f,
                        animationSpec = spring(dampingRatio = 0.55f),
                        label = "win_star_$i"
                    )
                    Icon(
                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = if (earned) palette.coinGold else palette.onSurfaceMuted.copy(alpha = 0.4f),
                        modifier = Modifier
                            .size(48.dp)
                            .scale(starScale)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats Strip
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.hudSurface)
                    .border(1.dp, palette.hudBorder, RoundedCornerShape(18.dp))
                    .padding(vertical = 12.dp, horizontal = 8.dp)
            ) {
                WinStatItem("SCORE", "${state.lastRunScore}", palette.primaryAccent)
                WinStatItem("TIME", formatElapsedTime(state.elapsedMs))
                WinStatItem("FLOW", "${state.maxCombo}x")
                WinStatItem("COINS", "+${state.earnedCoinsThisLevel}", palette.coinGold)
            }

            // Shareable Wordle-style card preview (especially awesome for Daily Mode!)
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.primaryAccent.copy(alpha = 0.08f))
                    .border(1.dp, palette.hudBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = shareText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurface,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Rewarded 2x Coins Hook
            if (!state.coinsDoubled) {
                OutlinedButton(
                    onClick = onDoubleCoins,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("double_coins_ad_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = palette.coinGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Watch Ad • 2× Coins (+${state.earnedCoinsThisLevel})",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onSurface
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "Share Arrow Escape Result"))
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("share_result_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = palette.onSurface,
                        modifier = Modifier.size(23.dp)
                    )
                }

                OutlinedButton(
                    onClick = onOpenLeaderboard,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("victory_leaderboard_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Leaderboard,
                        contentDescription = stringResource(R.string.cd_leaderboard),
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(23.dp)
                    )
                }

                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("replay_level_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_restart),
                        tint = palette.onSurface,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Button(
                    onClick = onNextLevel,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryAccent,
                        contentColor = palette.onPrimaryAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("next_level_button")
                ) {
                    Text(
                        text = if (state.level.isDaily) "Continue" else "Next Level",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TwoPlayerResultOverlay(
    state: GameUiState,
    onRematchNextShape: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onGoHome: () -> Unit
) {
    val palette = LocalArrowPalette.current
    val tp = state.twoPlayer
    val winnerTitle = when (tp.winnerPlayer) {
        1 -> "Player 1 Wins!"
        2 -> "Player 2 Wins!"
        else -> "It's a Draw!"
    }
    val winnerAccent = when (tp.winnerPlayer) {
        1 -> Color(0xFF0284C7)
        2 -> Color(0xFFEA580C)
        else -> palette.primaryAccent
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .padding(20.dp)
            .testTag("two_player_result_modal")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.5.dp, winnerAccent.copy(alpha = 0.65f), RoundedCornerShape(30.dp))
                .padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(winnerAccent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = winnerAccent,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = winnerTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${state.level.name} • ${tp.winReason}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0284C7).copy(alpha = 0.12f))
                        .border(1.dp, Color(0xFF0284C7).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text("PLAYER 1", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0284C7))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${tp.p1Score}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onSurface
                    )
                    Text(
                        "❤️ ${tp.p1Lives}  •  Max ${tp.p1MaxStreak}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEA580C).copy(alpha = 0.12f))
                        .border(1.dp, Color(0xFFEA580C).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text("PLAYER 2", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEA580C))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${tp.p2Score}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onSurface
                    )
                    Text(
                        "❤️ ${tp.p2Lives}  •  Max ${tp.p2MaxStreak}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("two_player_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = palette.onSurface,
                        modifier = Modifier.size(23.dp)
                    )
                }
                OutlinedButton(
                    onClick = onOpenLeaderboard,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("two_player_leaderboard_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Leaderboard,
                        contentDescription = stringResource(R.string.cd_leaderboard),
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Button(
                    onClick = onRematchNextShape,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = winnerAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("two_player_rematch_button")
                ) {
                    Text("Next Shape Battle", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
private fun WinStatItem(
    label: String,
    value: String,
    valueColor: Color = LocalArrowPalette.current.onSurface
) {
    val palette = LocalArrowPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSurfaceMuted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SecondChanceOverlay(
    coins: Int,
    onWatchAdRefill: () -> Unit,
    onSpendCoinsRefill: () -> Unit,
    onRestart: () -> Unit
) {
    val palette = LocalArrowPalette.current
    val coinCost = SimulatedMonetizationService.EXTRA_LIFE_COIN_COST

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(20.dp)
            .testTag("second_chance_modal")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.5.dp, palette.blockedCrimson.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
                .padding(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(palette.blockedCrimson.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = palette.blockedCrimson,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Out of Hearts!",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Get a Second Chance to refill all 3 hearts right where you left off.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            Button(
                onClick = onWatchAdRefill,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.lifeActive,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("watch_ad_refill_button")
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Watch Ad • Refill Lives", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSpendCoinsRefill,
                enabled = coins >= coinCost,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("coins_refill_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = palette.coinGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Refill Lives • $coinCost Coins",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (coins >= coinCost) palette.onSurface else palette.onSurfaceMuted
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("second_chance_restart_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Restart Level", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
            }
        }
    }
}

@Composable
fun LevelSelectorModal(
    state: GameUiState,
    onSelectLevel: (Int) -> Unit,
    onStartDaily: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalArrowPalette.current
    var selectedTier by remember { mutableStateOf(state.level.tier) }
    val allLevels = remember { LevelRepository.getLevelMetadataList() }
    val filteredLevels = remember(selectedTier) { allLevels.filter { it.tier == selectedTier } }
    val dailyNum = remember { LevelRepository.getCurrentDailyNumber() }

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(onClick = onClose)
            .testTag("level_selector_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.dp, palette.hudBorder, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Levels & Daily",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onSurface
                    )
                    Text(
                        text = "${state.progress.levelStars.size}/${LevelRepository.TOTAL_CAMPAIGN_LEVELS} shapes cleared • 100% solvable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurfaceMuted
                    )
                }
                SpringCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    testTagName = "close_levels_button",
                    onClick = onClose
                )
            }

            Spacer(Modifier.height(14.dp))

            // Daily Challenge Banner Card ("Unhinged Speed-Run")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(palette.primaryAccent, palette.secondaryAccent)
                        )
                    )
                    .clickable(onClick = onStartDaily)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("daily_challenge_card")
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = palette.onPrimaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "DAILY CHALLENGE #$dailyNum",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onPrimaryAccent
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Unhinged Speed-Run • Streak: ${state.progress.dailyStreak} 🔥",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onPrimaryAccent
                    )
                    if (state.progress.bestDailyTimeMs > 0L) {
                        Text(
                            text = "Best time: ${formatElapsedTime(state.progress.bestDailyTimeMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onPrimaryAccent.copy(alpha = 0.85f)
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.onPrimaryAccent.copy(alpha = 0.22f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_daily_challenge),
                        tint = palette.onPrimaryAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Difficulty Tier Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (tier in DifficultyTier.entries) {
                    val active = selectedTier == tier
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) palette.primaryAccent else palette.hudSurface)
                            .border(1.dp, palette.hudBorder, RoundedCornerShape(14.dp))
                            .clickable { selectedTier = tier }
                            .testTag("tier_tab_${tier.name.lowercase()}")
                    ) {
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (active) palette.onPrimaryAccent else palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Scrollable Grid of Levels for Selected Tier
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                items(filteredLevels, key = { it.id }) { meta ->
                    val unlocked = meta.id <= state.progress.highestUnlockedLevel ||
                        meta.id <= 5 ||
                        meta.id in setOf(26, 56, 91)
                    val stars = state.progress.levelStars[meta.id] ?: 0
                    val isCurrent = !state.level.isDaily && state.level.id == meta.id

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .height(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    isCurrent -> palette.primaryAccent.copy(alpha = 0.16f)
                                    unlocked -> palette.hudSurface
                                    else -> palette.hudSurface.copy(alpha = 0.45f)
                                }
                            )
                            .border(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = if (isCurrent) palette.primaryAccent else palette.hudBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(enabled = unlocked) { onSelectLevel(meta.id) }
                            .padding(6.dp)
                            .testTag("level_tile_${meta.id}")
                    ) {
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = palette.onSurfaceMuted.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${meta.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onSurfaceMuted
                            )
                        } else {
                            Text(
                                text = "${meta.id}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = meta.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = palette.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                for (s in 1..3) {
                                    Icon(
                                        imageVector = if (s <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = null,
                                        tint = if (s <= stars) palette.coinGold else palette.onSurfaceMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShopModal(
    state: GameUiState,
    onSelectOrBuySkin: (ArrowSkinId) -> Unit,
    onSelectOrBuyTheme: (GameThemeId) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalArrowPalette.current

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(onClick = onClose)
            .testTag("shop_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.dp, palette.hudBorder, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Aesthetic Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = palette.coinGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${state.progress.coins} coins available",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onSurfaceMuted
                        )
                    }
                }
                SpringCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    testTagName = "close_shop_button",
                    onClick = onClose
                )
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                item {
                    Text(
                        text = "ARROW SKINS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSurfaceMuted
                    )
                }

                items(ArrowSkinId.entries.size) { idx ->
                    val skin = ArrowSkinId.entries[idx]
                    val unlocked = skin in state.progress.unlockedSkins
                    val equipped = state.progress.activeSkin == skin

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.hudSurface)
                            .border(
                                width = if (equipped) 2.dp else 1.dp,
                                color = if (equipped) palette.primaryAccent else palette.hudBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectOrBuySkin(skin) }
                            .padding(14.dp)
                            .testTag("shop_skin_${skin.name.lowercase()}")
                    ) {
                        SkinPreviewSwatch(
                            skin = skin,
                            strokeColor = palette.primaryAccent,
                            modifier = Modifier.size(56.dp, 38.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = skin.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onSurface
                            )
                            Text(
                                text = skin.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onSurfaceMuted
                            )
                        }
                        ShopStatusChip(
                            unlocked = unlocked,
                            equipped = equipped,
                            price = skin.price
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "BOARD THEMES",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSurfaceMuted
                    )
                }

                items(GameThemeId.entries.size) { idx ->
                    val theme = GameThemeId.entries[idx]
                    val previewPalette = GamePalettes.forTheme(theme)
                    val unlocked = theme in state.progress.unlockedThemes
                    val equipped = state.progress.activeTheme == theme

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.hudSurface)
                            .border(
                                width = if (equipped) 2.dp else 1.dp,
                                color = if (equipped) palette.primaryAccent else palette.hudBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectOrBuyTheme(theme) }
                            .padding(14.dp)
                            .testTag("shop_theme_${theme.name.lowercase()}")
                    ) {
                        // Swatch pill showing theme bg + arrow color + life droplet
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewPalette.canvasBgStart)
                                .border(1.dp, previewPalette.hudBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(previewPalette.arrowColors.first())
                            )
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(previewPalette.lifeActive)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onSurface
                            )
                            Text(
                                text = theme.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onSurfaceMuted
                            )
                        }
                        ShopStatusChip(
                            unlocked = unlocked,
                            equipped = equipped,
                            price = theme.price
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinPreviewSwatch(
    skin: ArrowSkinId,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.canvasBgStart)
            .border(1.dp, palette.hudBorder, RoundedCornerShape(12.dp))
    ) {
        val y = size.height / 2f
        val start = Offset(size.width * 0.16f, y)
        val tip = Offset(size.width * 0.84f, y)
        val strokeW = 3.2.dp.toPx()
        val headLen = strokeW * 2.55f
        val headHalfW = strokeW * 1.50f
        val shaftEnd = Offset(tip.x - headLen * 0.72f, y)
        val path = Path().apply {
            moveTo(start.x, start.y)
            lineTo(shaftEnd.x, shaftEnd.y)
        }

        when (skin) {
            ArrowSkinId.CLASSIC -> drawPath(
                path, strokeColor, style = Stroke(strokeW, cap = StrokeCap.Round)
            )
            ArrowSkinId.NEON_LASER -> {
                drawPath(path, strokeColor.copy(alpha = 0.28f), style = Stroke(strokeW * 2.1f, cap = StrokeCap.Round))
                drawPath(path, strokeColor, style = Stroke(strokeW, cap = StrokeCap.Round))
                drawPath(path, Color.White, style = Stroke(strokeW * 0.34f, cap = StrokeCap.Round))
            }
            ArrowSkinId.DOTTED -> drawPath(
                path,
                strokeColor,
                style = Stroke(
                    width = strokeW,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(strokeW * 0.55f, strokeW * 1.45f), 0f)
                )
            )
            ArrowSkinId.CANDY -> {
                drawPath(path, strokeColor, style = Stroke(strokeW * 1.22f, cap = StrokeCap.Round))
                drawPath(
                    path,
                    Color.White.copy(alpha = 0.65f),
                    style = Stroke(
                        width = strokeW * 0.42f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(strokeW * 1.2f, strokeW * 1.0f), 0f)
                    )
                )
            }
        }

        val head = Path().apply {
            moveTo(tip.x, y)
            lineTo(tip.x - headLen, y - headHalfW)
            lineTo(tip.x - headLen * 0.84f, y)
            lineTo(tip.x - headLen, y + headHalfW)
            close()
        }
        drawPath(head, strokeColor)
    }
}

@Composable
private fun ShopStatusChip(
    unlocked: Boolean,
    equipped: Boolean,
    price: Int
) {
    val palette = LocalArrowPalette.current
    when {
        equipped -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.primaryAccent)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = palette.onPrimaryAccent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelSmall,
                color = palette.onPrimaryAccent
            )
        }
        unlocked -> Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.hudSurfaceElevated)
                .border(1.dp, palette.hudBorder, CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Equip",
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurface
            )
        }
        else -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.coinGold.copy(alpha = 0.16f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = palette.coinGold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$price",
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurface
            )
        }
    }
}

@Composable
fun SimulatedAdOverlay(
    overlayState: AdOverlayState,
    onFinish: (grantReward: Boolean) -> Unit
) {
    if (overlayState is AdOverlayState.Hidden) return
    val palette = LocalArrowPalette.current
    var secondsLeft by remember(overlayState) { mutableIntStateOf(3) }

    LaunchedEffect(overlayState) {
        secondsLeft = 3
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val isRewarded = overlayState is AdOverlayState.RewardedPreview
    val title = when (overlayState) {
        is AdOverlayState.RewardedPreview -> "Rewarded Ad • ${overlayState.rewardType.title}"
        is AdOverlayState.InterstitialPreview -> "Sponsored Break"
        AdOverlayState.Hidden -> ""
    }
    val subtitle = when (overlayState) {
        is AdOverlayState.RewardedPreview -> overlayState.rewardType.subtitle
        is AdOverlayState.InterstitialPreview -> "Interstitial preview triggered every 3 completed levels (AdMob SDK ready)."
        AdOverlayState.Hidden -> ""
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(24.dp)
            .testTag("simulated_ad_modal")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(palette.hudSurfaceElevated)
                .border(1.5.dp, palette.hudBorder, RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.secondaryAccent.copy(alpha = 0.16f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = palette.secondaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "TEST AD PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondaryAccent
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))

            LinearProgressIndicator(
                progress = { (3 - secondsLeft) / 3f },
                color = palette.primaryAccent,
                trackColor = palette.hudBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = { onFinish(true) },
                enabled = secondsLeft == 0,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primaryAccent,
                    contentColor = palette.onPrimaryAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ad_claim_button")
            ) {
                Text(
                    text = when {
                        secondsLeft > 0 -> "Ready in ${secondsLeft}s..."
                        isRewarded -> "Claim Reward"
                        else -> "Continue"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (isRewarded && secondsLeft > 0) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onFinish(false) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "Cancel (No Reward)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSurfaceMuted
                    )
                }
            }
        }
    }
}
