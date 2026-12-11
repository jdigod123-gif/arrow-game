package com.example.ui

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LeaderboardCategory
import com.example.data.LocalScoreEntry
import com.example.game.LevelRepository
import com.example.ui.theme.LocalArrowPalette

private enum class LeaderboardTab(val label: String) {
    LOCAL("Local"),
    DAILY("Daily"),
    GLOBAL("Global")
}

private enum class LocalFilter(val label: String, val category: LeaderboardCategory?) {
    ALL("All", null),
    SOLO("Solo", LeaderboardCategory.SOLO),
    DAILY("Daily", LeaderboardCategory.DAILY),
    VERSUS("2P Battle", LeaderboardCategory.VERSUS)
}

@Composable
fun LeaderboardScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onPlaySolo: () -> Unit,
    onPlayDaily: () -> Unit,
    onUpdateNickname: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    var activeTab by remember { mutableStateOf(LeaderboardTab.LOCAL) }
    var activeLocalFilter by remember { mutableStateOf(LocalFilter.ALL) }
    var showNicknameDialog by remember { mutableStateOf(false) }

    val allEntries = state.leaderboard.entries
    val filteredLocalEntries = remember(allEntries, activeLocalFilter) {
        val cat = activeLocalFilter.category
        val list = if (cat == null) allEntries else allEntries.filter { it.category == cat }
        list.sortedWith(compareByDescending<LocalScoreEntry> { it.score }.thenBy { it.timeMs })
    }
    val dailyEntries = remember(allEntries) {
        allEntries
            .filter { it.category == LeaderboardCategory.DAILY }
            .sortedWith(compareByDescending<LocalScoreEntry> { it.score }.thenBy { it.timeMs })
    }
    val personalBestEntry = remember(allEntries) {
        allEntries.maxByOrNull { it.score }
    }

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
            .testTag("leaderboard_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            // Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SpringCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    testTagName = "leaderboard_back_button",
                    onClick = onBack
                )

                Text(
                    text = "Leaderboards",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.hudSurface)
                        .border(1.dp, palette.hudBorder, CircleShape)
                        .clickable { showNicknameDialog = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("edit_nickname_button")
                ) {
                    Text(
                        text = state.leaderboard.playerNickname,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 3-Tab Segmented Switcher: Local | Daily | Global
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.hudSurface)
                    .border(1.dp, palette.hudBorder, RoundedCornerShape(18.dp))
                    .padding(5.dp)
            ) {
                for (tab in LeaderboardTab.entries) {
                    val selected = activeTab == tab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.primaryAccent else Color.Transparent)
                            .clickable { activeTab = tab }
                            .testTag("leaderboard_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) palette.onPrimaryAccent else palette.onSurfaceMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            when (activeTab) {
                LeaderboardTab.LOCAL -> {
                    // Category Filter Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (filter in LocalFilter.entries) {
                            val selected = activeLocalFilter == filter
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) palette.secondaryAccent.copy(alpha = 0.20f) else palette.hudSurface)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) palette.secondaryAccent else palette.hudBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { activeLocalFilter = filter }
                                    .testTag("local_filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) palette.onSurface else palette.onSurfaceMuted,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    if (filteredLocalEntries.isEmpty()) {
                        EmptyScoresCard(
                            title = "No Local High Scores Yet",
                            subtitle = "Finish a Solo shape, Daily speed-run, or 2-Player Versus match to claim the #1 spot on this device.",
                            ctaLabel = "Play Now",
                            onCta = onPlaySolo
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(filteredLocalEntries, key = { idx, item -> "${item.id}_$idx" }) { index, entry ->
                                ScoreRowCard(rank = index + 1, entry = entry)
                            }
                        }
                    }
                }

                LeaderboardTab.DAILY -> {
                    val dailyNumber = remember { LevelRepository.getCurrentDailyNumber() }
                    // Daily Challenge Summary Card
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.hudSurfaceElevated)
                            .border(1.dp, palette.hudBorder, RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = palette.lifeActive,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Daily Shape #$dailyNumber",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onSurface
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            val bestTimeLabel = if (state.progress.bestDailyTimeMs > 0L) {
                                formatElapsedTime(state.progress.bestDailyTimeMs)
                            } else {
                                "--:--"
                            }
                            Text(
                                text = "Streak: ${state.progress.dailyStreak} days  •  Best: $bestTimeLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onSurfaceMuted
                            )
                        }
                        Button(
                            onClick = onPlayDaily,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryAccent,
                                contentColor = palette.onPrimaryAccent
                            ),
                            modifier = Modifier.testTag("leaderboard_play_daily_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    if (dailyEntries.isEmpty()) {
                        EmptyScoresCard(
                            title = "No Daily Challenge Runs Yet",
                            subtitle = "Beat today's Daily Challenge speed-run to log your time, flow combo, and streak on the Daily board.",
                            ctaLabel = "Start Daily #$dailyNumber",
                            onCta = onPlayDaily
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(dailyEntries, key = { idx, item -> "${item.id}_$idx" }) { index, entry ->
                                ScoreRowCard(rank = index + 1, entry = entry)
                            }
                        }
                    }
                }

                LeaderboardTab.GLOBAL -> {
                    GlobalUnavailablePanel(
                        playerName = state.leaderboard.playerNickname,
                        personalBest = personalBestEntry,
                        dailyStreak = state.progress.dailyStreak,
                        totalStars = state.progress.levelStars.values.sum()
                    )
                }
            }
        }
    }

    if (showNicknameDialog) {
        var draft by remember(state.leaderboard.playerNickname) {
            mutableStateOf(state.leaderboard.playerNickname)
        }
        AlertDialog(
            onDismissRequest = { showNicknameDialog = false },
            containerColor = palette.hudSurfaceElevated,
            title = {
                Text(
                    text = "Player Tag",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onSurface
                )
            },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 18) draft = it },
                    singleLine = true,
                    label = { Text("Display Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nickname_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateNickname(draft)
                        showNicknameDialog = false
                    },
                    modifier = Modifier.testTag("save_nickname_button")
                ) {
                    Text("Save", color = palette.primaryAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNicknameDialog = false }) {
                    Text("Cancel", color = palette.onSurfaceMuted)
                }
            }
        )
    }
}

@Composable
private fun ScoreRowCard(
    rank: Int,
    entry: LocalScoreEntry
) {
    val palette = LocalArrowPalette.current
    val badgeColor = when (rank) {
        1 -> Color(0xFFEAB308)
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFD97706)
        else -> palette.hudSurface
    }
    val badgeTextColor = if (rank <= 3) Color.White else palette.onSurfaceMuted

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.hudSurfaceElevated)
            .border(
                width = if (rank == 1) 1.5.dp else 1.dp,
                color = if (rank == 1) badgeColor.copy(alpha = 0.65f) else palette.hudBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("score_row_$rank")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badgeColor)
                .border(1.dp, palette.hudBorder, CircleShape)
        ) {
            if (rank == 1) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeTextColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.primaryAccent.copy(alpha = 0.12f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = entry.levelLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primaryAccent
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = entry.shapeName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = palette.onSurfaceMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatElapsedTime(entry.timeMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${entry.maxCombo}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${entry.score}",
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSurface,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(entry.stars.coerceIn(0, 3)) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = palette.coinGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyScoresCard(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    val palette = LocalArrowPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.hudSurfaceElevated)
            .border(1.dp, palette.hudBorder, RoundedCornerShape(24.dp))
            .padding(28.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = palette.coinGold,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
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
        Button(
            onClick = onCta,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primaryAccent,
                contentColor = palette.onPrimaryAccent
            )
        ) {
            Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun GlobalUnavailablePanel(
    playerName: String,
    personalBest: LocalScoreEntry?,
    dailyStreak: Int,
    totalStars: Int
) {
    val palette = LocalArrowPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(palette.hudSurfaceElevated)
            .border(1.dp, palette.hudBorder, RoundedCornerShape(26.dp))
            .padding(24.dp)
            .testTag("global_unavailable_panel")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(palette.secondaryAccent.copy(alpha = 0.14f))
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = palette.secondaryAccent,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Global Cloud Sync Offline",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Global rankings require Firebase cloud setup and Google Sign-In. All your Solo, Daily Challenge, and 2-Player scores are safely stored locally on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))

        // Player's own local qualifying card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.hudSurface)
                .border(1.dp, palette.hudBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$playerName • Local Qualifying Profile",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.onSurface
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOP SCORE", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    Text(
                        text = personalBest?.score?.toString() ?: "—",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("STARS", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    Text(
                        text = "$totalStars",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.coinGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("STREAK", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    Text(
                        text = "${dailyStreak}d",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.lifeActive,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
