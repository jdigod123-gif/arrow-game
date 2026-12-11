package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.LevelRepository
import com.example.game.SilhouetteMasks
import com.example.ui.theme.LocalArrowPalette

@Composable
fun HomeScreen(
    state: GameUiState,
    onContinueSolo: () -> Unit,
    onStartTwoPlayer: () -> Unit,
    onStartDaily: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenShop: () -> Unit,
    onCycleTheme: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val currentLevelId = state.progress.currentLevelId.coerceIn(1, LevelRepository.TOTAL_CAMPAIGN_LEVELS)
    val currentShapeName = remember(currentLevelId) {
        SilhouetteMasks.getSilhouetteForLevel(currentLevelId).name
    }
    val totalStars = remember(state.progress.levelStars) {
        state.progress.levelStars.values.sum()
    }
    val dailyNumber = remember { LevelRepository.getCurrentDailyNumber() }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.canvasBgStart, palette.canvasBgEnd)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("home_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top Utility Row: Coins + Theme / Music / Sound controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.hudSurface)
                        .border(1.dp, palette.hudBorder, CircleShape)
                        .clickable(onClick = onOpenShop)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("home_coin_pill")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = palette.coinGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = state.progress.coins.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpringCircleButton(
                        icon = Icons.Rounded.Palette,
                        contentDescription = stringResource(R.string.cd_theme_switcher),
                        testTagName = "home_theme_button",
                        tint = palette.primaryAccent,
                        onClick = onCycleTheme
                    )
                    SpringCircleButton(
                        icon = if (state.progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = stringResource(R.string.cd_music_toggle),
                        testTagName = "home_music_button",
                        tint = if (state.progress.musicEnabled) palette.secondaryAccent else palette.onSurfaceMuted,
                        onClick = onToggleMusic
                    )
                    SpringCircleButton(
                        icon = if (state.progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        testTagName = "home_sound_button",
                        tint = if (state.progress.soundEnabled) palette.onSurface else palette.onSurfaceMuted,
                        onClick = onToggleSound
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Hero Geometric Arrow Crest + Title
            HeroArrowCrest(
                primary = palette.primaryAccent,
                secondary = palette.secondaryAccent,
                modifier = Modifier.size(116.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Arrow Escape",
                style = MaterialTheme.typography.displaySmall,
                color = palette.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${LevelRepository.TOTAL_CAMPAIGN_LEVELS} Iconic Shapes • 3 Hearts • Pure Flow",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceMuted
            )

            Spacer(Modifier.height(24.dp))

            // Primary CTA: Solo Campaign
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.primaryAccent)
                    .clickable(onClick = onContinueSolo)
                    .padding(horizontal = 22.dp, vertical = 20.dp)
                    .testTag("home_play_solo_button")
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SOLO CAMPAIGN",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onPrimaryAccent.copy(alpha = 0.80f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Play Level $currentLevelId",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onPrimaryAccent
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentShapeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onPrimaryAccent.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = palette.coinGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "$totalStars/${LevelRepository.TOTAL_CAMPAIGN_LEVELS * 3}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onPrimaryAccent
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(palette.onPrimaryAccent.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = palette.onPrimaryAccent,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Featured Mode: 2-Player Local Battle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.hudSurfaceElevated)
                    .border(1.5.dp, palette.secondaryAccent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onStartTwoPlayer)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .testTag("home_two_player_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.secondaryAccent.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = stringResource(R.string.cd_two_player),
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "2-Player Versus",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Pass & Play • 3 Hearts each • Score battle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSurfaceMuted
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = palette.secondaryAccent,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Daily Challenge Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.hudSurface)
                    .border(1.dp, palette.hudBorder, RoundedCornerShape(22.dp))
                    .clickable(onClick = onStartDaily)
                    .padding(horizontal = 18.dp, vertical = 15.dp)
                    .testTag("home_daily_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.lifeActive.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = palette.lifeActive,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Daily Shape #$dailyNumber",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onSurface
                        )
                        Text(
                            text = "Speed-run • Streak: ${state.progress.dailyStreak} days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSurfaceMuted
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = palette.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Secondary 3-Tile Action Row: All Levels + Leaderboards + Studio Shop
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HomeSecondaryTile(
                    icon = Icons.Rounded.GridView,
                    title = "Levels",
                    subtitle = "${LevelRepository.TOTAL_CAMPAIGN_LEVELS} shapes",
                    accent = palette.primaryAccent,
                    testTagName = "home_levels_button",
                    onClick = onOpenLevels,
                    modifier = Modifier.weight(1f)
                )
                HomeSecondaryTile(
                    icon = Icons.Rounded.Leaderboard,
                    title = "Scores",
                    subtitle = "${state.leaderboard.entries.size} records",
                    accent = palette.secondaryAccent,
                    testTagName = "home_leaderboard_button",
                    onClick = onOpenLeaderboard,
                    modifier = Modifier.weight(1f)
                )
                HomeSecondaryTile(
                    icon = Icons.Rounded.Storefront,
                    title = "Shop",
                    subtitle = "Skins",
                    accent = palette.coinGold,
                    testTagName = "home_shop_button",
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun HomeSecondaryTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.hudSurface)
            .border(1.dp, palette.hudBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(30.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceMuted
        )
    }
}

@Composable
private fun HeroArrowCrest(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(palette.hudSurfaceElevated)
            .border(1.5.dp, palette.hudBorder, RoundedCornerShape(28.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            val w = size.width
            val h = size.height
            val sw = 4.2.dp.toPx()
            val headLen = sw * 2.5f
            val headHalf = sw * 1.45f

            // Top-right orthogonal L-arrow pointing UP
            val p1 = Path().apply {
                moveTo(w * 0.20f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.16f)
            }
            drawPath(p1, primary, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val h1 = Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.50f - headHalf, h * 0.04f + headLen)
                lineTo(w * 0.50f + headHalf, h * 0.04f + headLen)
                close()
            }
            drawPath(h1, primary)

            // Middle horizontal arrow pointing RIGHT
            val p2 = Path().apply {
                moveTo(w * 0.16f, h * 0.56f)
                lineTo(w * 0.80f, h * 0.56f)
            }
            drawPath(p2, secondary, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val h2 = Path().apply {
                moveTo(w * 0.94f, h * 0.56f)
                lineTo(w * 0.94f - headLen, h * 0.56f - headHalf)
                lineTo(w * 0.94f - headLen, h * 0.56f + headHalf)
                close()
            }
            drawPath(h2, secondary)

            // Bottom orthogonal L-arrow pointing LEFT
            val p3 = Path().apply {
                moveTo(w * 0.78f, h * 0.72f)
                lineTo(w * 0.78f, h * 0.84f)
                lineTo(w * 0.26f, h * 0.84f)
            }
            drawPath(p3, primary, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val h3 = Path().apply {
                moveTo(w * 0.12f, h * 0.84f)
                lineTo(w * 0.12f + headLen, h * 0.84f - headHalf)
                lineTo(w * 0.12f + headLen, h * 0.84f + headHalf)
                close()
            }
            drawPath(h3, primary)
        }
    }
}
