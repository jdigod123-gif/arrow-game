package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.DifficultyTier
import com.example.monetization.SimulatedMonetizationService
import com.example.ui.theme.LocalArrowPalette

@Composable
fun SpringCircleButton(
    icon: ImageVector,
    contentDescription: String,
    testTagName: String,
    onClick: () -> Unit,
    tint: Color = LocalArrowPalette.current.onSurface,
    containerColor: Color = LocalArrowPalette.current.hudSurface,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spring_circle_btn"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .size(48.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, palette.hudBorder, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun TopHudBar(
    state: GameUiState,
    onGoHome: () -> Unit,
    onOpenLevels: () -> Unit,
    onCycleTheme: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val tier = state.level.tier
    val (pillBg, pillText) = when (tier) {
        DifficultyTier.CHILL -> palette.pillChillBg to palette.pillChillText
        DifficultyTier.FLOW -> palette.pillFlowBg to palette.pillFlowText
        DifficultyTier.LOCKED_IN -> palette.pillLockedBg to palette.pillLockedText
        DifficultyTier.UNHINGED -> palette.pillUnhingedBg to palette.pillUnhingedText
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        SpringCircleButton(
            icon = Icons.Rounded.Home,
            contentDescription = stringResource(R.string.cd_home),
            testTagName = "top_home_button",
            onClick = onGoHome
        )

        // Level Badge + Shape Name + Difficulty Pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.hudSurface)
                .border(1.dp, palette.hudBorder, RoundedCornerShape(20.dp))
                .clickable {
                    if (state.gameMode != GameMode.TWO_PLAYER) onOpenLevels()
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("level_header_badge")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = when (state.gameMode) {
                        GameMode.TWO_PLAYER -> "2P Battle"
                        GameMode.DAILY -> "Daily #${state.level.dailyNumber}"
                        GameMode.SOLO -> "Level ${state.level.id}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = when (state.gameMode) {
                            GameMode.TWO_PLAYER -> "VS"
                            GameMode.DAILY -> "Daily"
                            GameMode.SOLO -> tier.pillLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = pillText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "${state.level.name} • ${state.clearedCount}/${state.totalArrowsInLevel}",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.5.sp,
                color = palette.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SpringCircleButton(
                icon = Icons.Rounded.Palette,
                contentDescription = stringResource(R.string.cd_theme_switcher),
                testTagName = "theme_switcher_button",
                tint = palette.primaryAccent,
                onClick = onCycleTheme
            )
            SpringCircleButton(
                icon = if (state.progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                contentDescription = stringResource(R.string.cd_music_toggle),
                testTagName = "music_toggle_button",
                tint = if (state.progress.musicEnabled) palette.secondaryAccent else palette.onSurfaceMuted,
                onClick = onToggleMusic
            )
            SpringCircleButton(
                icon = if (state.progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = stringResource(R.string.cd_sound_toggle),
                testTagName = "sound_toggle_button",
                tint = if (state.progress.soundEnabled) palette.onSurface else palette.onSurfaceMuted,
                onClick = onToggleSound
            )
        }
    }
}

@Composable
fun SubHudBar(
    state: GameUiState,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current

    if (state.gameMode == GameMode.TWO_PLAYER) {
        TwoPlayerHudSubBar(
            twoPlayer = state.twoPlayer,
            modifier = modifier
        )
        return
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // 3 Heart Lives Indicator (Enlarged)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.hudSurface)
                .border(1.dp, palette.hudBorder, CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("lives_indicator")
        ) {
            for (i in 0 until state.maxLives) {
                val isAlive = i < state.lives
                val heartScale by animateFloatAsState(
                    targetValue = if (isAlive) 1f else 0.78f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "heart_$i"
                )
                Icon(
                    imageVector = if (isAlive) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isAlive) palette.lifeActive else palette.lifeEmpty,
                    modifier = Modifier
                        .size(23.dp)
                        .scale(heartScale)
                )
            }
        }

        // Center: Combo Multiplier OR Daily Timer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (state.level.isDaily || state.level.tier == DifficultyTier.UNHINGED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.hudSurface)
                        .border(1.dp, palette.hudBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("timer_badge")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = formatElapsedTime(state.elapsedMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSurface
                    )
                }
            }

            AnimatedVisibility(
                visible = state.comboCount >= 2,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                val glowBrush = Brush.horizontalGradient(
                    colors = listOf(palette.comboGlow, palette.secondaryAccent)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(glowBrush)
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                        .testTag("combo_badge")
                ) {
                    Icon(
                        imageVector = if (state.comboMultiplier >= 4) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    AnimatedContent(
                        targetState = "x${state.comboMultiplier} • ${state.comboCount}",
                        label = "combo_text"
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Coin Balance Pill (clickable -> opens Shop)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.hudSurface)
                .border(1.dp, palette.hudBorder, CircleShape)
                .clickable(onClick = onOpenShop)
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("coin_balance_pill")
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = palette.coinGold,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = state.progress.coins.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurface
            )
        }
    }
}

@Composable
private fun TwoPlayerHudSubBar(
    twoPlayer: TwoPlayerState,
    modifier: Modifier = Modifier
) {
    val p1Color = Color(0xFF0284C7)
    val p2Color = Color(0xFFEA580C)

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("two_player_hud")
    ) {
        PlayerScorePill(
            label = "PLAYER 1",
            score = twoPlayer.p1Score,
            lives = twoPlayer.p1Lives,
            isActiveTurn = twoPlayer.currentTurn == 1,
            accentColor = p1Color,
            modifier = Modifier.weight(1f)
        )
        PlayerScorePill(
            label = "PLAYER 2",
            score = twoPlayer.p2Score,
            lives = twoPlayer.p2Lives,
            isActiveTurn = twoPlayer.currentTurn == 2,
            accentColor = p2Color,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlayerScorePill(
    label: String,
    score: Int,
    lives: Int,
    isActiveTurn: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val scale by animateFloatAsState(
        targetValue = if (isActiveTurn) 1.03f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "turn_scale_$label"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isActiveTurn) accentColor.copy(alpha = 0.16f) else palette.hudSurface)
            .border(
                width = if (isActiveTurn) 2.dp else 1.dp,
                color = if (isActiveTurn) accentColor else palette.hudBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isActiveTurn) "$label • TURN" else label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActiveTurn) accentColor else palette.onSurfaceMuted,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 0 until 3) {
                val alive = i < lives
                Icon(
                    imageVector = if (alive) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (alive) palette.lifeActive else palette.lifeEmpty,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun BottomActionDock(
    state: GameUiState,
    onOpenLevels: () -> Unit,
    onUseHint: () -> Unit,
    onUseNudge: () -> Unit,
    onOpenShop: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.hudSurface)
                .border(1.dp, palette.hudBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            DockButton(
                icon = Icons.Rounded.GridView,
                label = "Levels",
                badgeText = null,
                contentDescription = stringResource(R.string.cd_menu),
                testTagName = "dock_levels_button",
                accent = palette.onSurface,
                onClick = onOpenLevels,
                modifier = Modifier.weight(1f)
            )

            val hintBadge = when {
                state.progress.freeHints > 0 -> "${state.progress.freeHints}"
                state.progress.coins >= SimulatedMonetizationService.HINT_COIN_COST -> "${SimulatedMonetizationService.HINT_COIN_COST}c"
                else -> "AD"
            }
            DockButton(
                icon = Icons.Rounded.Lightbulb,
                label = "Hint",
                badgeText = hintBadge,
                contentDescription = stringResource(R.string.cd_hint),
                testTagName = "dock_hint_button",
                accent = palette.hintElectricBlue,
                highlighted = true,
                onClick = onUseHint,
                modifier = Modifier.weight(1.15f)
            )

            val nudgeBadge = if (state.progress.freeNudges > 0) {
                "${state.progress.freeNudges}"
            } else {
                "${SimulatedMonetizationService.NUDGE_COIN_COST}c"
            }
            DockButton(
                icon = Icons.Rounded.AutoAwesome,
                label = "Nudge",
                badgeText = nudgeBadge,
                contentDescription = stringResource(R.string.cd_nudge),
                testTagName = "dock_nudge_button",
                accent = palette.secondaryAccent,
                onClick = onUseNudge,
                modifier = Modifier.weight(1.05f)
            )

            DockButton(
                icon = Icons.Rounded.Storefront,
                label = "Shop",
                badgeText = null,
                contentDescription = stringResource(R.string.cd_shop),
                testTagName = "dock_shop_button",
                accent = palette.coinGold,
                onClick = onOpenShop,
                modifier = Modifier.weight(1f)
            )

            SpringCircleButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.cd_restart),
                testTagName = "dock_restart_button",
                containerColor = palette.hudSurfaceElevated,
                onClick = onRestart
            )
        }

        Spacer(Modifier.height(8.dp))

        // 320x50 AdMob-ready banner slot
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(320.dp)
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.hudSurface.copy(alpha = 0.72f))
                .border(1.dp, palette.hudBorder, RoundedCornerShape(12.dp))
                .testTag("ad_banner_slot")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.primaryAccent.copy(alpha = 0.14f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AD",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.ad_banner_placeholder),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onSurfaceMuted
                )
            }
        }
    }
}

@Composable
private fun DockButton(
    icon: ImageVector,
    label: String,
    badgeText: String?,
    contentDescription: String,
    testTagName: String,
    accent: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dock_btn_$label"
    )

    val bgColor = if (highlighted) {
        accent.copy(alpha = 0.14f)
    } else {
        Color.Transparent
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTagName)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(palette.primaryAccent)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = palette.onPrimaryAccent
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurface,
                maxLines = 1
            )
        }
    }
}

fun formatElapsedTime(elapsedMs: Long): String {
    val totalSec = (elapsedMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}
