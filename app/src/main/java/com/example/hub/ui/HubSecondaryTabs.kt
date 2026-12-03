package com.example.hub.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hub.HubAchievement
import com.example.hub.HubDailyMission
import com.example.hub.HubGameCardModel
import com.example.hub.HubGameCategory
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubSortOption
import com.example.hub.HubUiState
import com.example.ludo.model.AvatarCatalog
import com.example.performance.HubSummarySnapshot
import com.example.performance.PerformanceSettings
import com.example.settings.ui.ProfileAvatarView

@Composable
fun HubExploreTab(
    uiState: HubUiState,
    filteredGames: List<HubGameCardModel>,
    recentGames: List<HubGameCardModel>,
    favoriteGames: List<HubGameCardModel>,
    onSelectCategory: (HubGameCategory) -> Unit,
    onSelectSort: (HubSortOption) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onLaunchGame: (HubGameId) -> Unit,
    onToggleFavorite: (HubGameId) -> Unit,
) {
    val gamePairs = remember(filteredGames) { filteredGames.chunked(2) }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "explore_title") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Text(
                    text = "🧭 Explore All Arenas",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = HubPalette.TextPrimary,
                )
                Text(
                    text = "Search, filter by category, or sort your Game Zone library",
                    style = MaterialTheme.typography.bodySmall,
                    color = HubPalette.TextSecondary,
                )
            }
        }

        item(key = "explore_search_sort") {
            CompactSearchAndSortBar(
                query = uiState.searchQuery,
                selectedSort = uiState.selectedSort,
                onQueryChange = onUpdateSearch,
                onSelectSort = onSelectSort,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        item(key = "explore_categories") {
            CategoryTileRow(
                selected = uiState.selectedCategory,
                onSelect = onSelectCategory,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        if (favoriteGames.isNotEmpty()) {
            item(key = "explore_favorites_shelf") {
                HorizontalGameShelf(
                    title = "❤️ Your Favorite Games (${favoriteGames.size})",
                    games = favoriteGames,
                    onLaunchGame = onLaunchGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                )
            }
        }

        if (recentGames.isNotEmpty()) {
            item(key = "explore_recent_shelf") {
                HorizontalGameShelf(
                    title = "🕒 Recently Played",
                    games = recentGames,
                    onLaunchGame = onLaunchGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                )
            }
        }

        item(key = "explore_catalog_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Text(
                    text = "${uiState.selectedCategory.label} (${filteredGames.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = HubPalette.TextPrimary,
                )
                Text(
                    text = uiState.selectedSort.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = HubPalette.BorderCyan,
                )
            }
        }

        items(gamePairs.size, key = { "explore_pair_$it" }) { idx ->
            val pair = gamePairs[idx]
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                CompactGameGridCard(
                    model = pair[0],
                    onPlay = { onLaunchGame(pair[0].id) },
                    onToggleFavorite = { onToggleFavorite(pair[0].id) },
                    modifier = Modifier.weight(1f),
                )
                if (pair.size > 1) {
                    CompactGameGridCard(
                        model = pair[1],
                        onPlay = { onLaunchGame(pair[1].id) },
                        onToggleFavorite = { onToggleFavorite(pair[1].id) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HorizontalGameShelf(
    title: String,
    games: List<HubGameCardModel>,
    onLaunchGame: (HubGameId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = HubPalette.TextPrimary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(games, key = { "shelf_${title}_${it.id.name}" }) { game ->
                Surface(
                    onClick = { onLaunchGame(game.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = HubPalette.GlassCard,
                    border = BorderStroke(1.dp, game.id.accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier.width(136.dp),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp),
                        ) {
                            GameThumbnailArt(gameId = game.id, modifier = Modifier.fillMaxSize())
                        }
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = game.id.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = HubPalette.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = game.statSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = game.id.accentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HubRewardsTab(
    uiState: HubUiState,
    dailyMissions: List<HubDailyMission>,
    achievements: List<HubAchievement>,
    onClaimDailyReward: () -> Unit,
    onClaimMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onLaunchGame: (HubGameId) -> Unit,
) {
    val dailyAvailable = uiState.isDailyRewardAvailable()
    val cycleDay = uiState.persisted.dailyRewardCycleDay % 7

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. 7-Day Daily Login Reward Card
        item(key = "rewards_daily_login") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HubPalette.GlassCardElevated,
                border = BorderStroke(1.4.dp, Brush.horizontalGradient(listOf(HubPalette.Gold, HubPalette.BorderCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text(
                                text = "🎁 Daily Login Rewards",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = HubPalette.Gold,
                            )
                            Text(
                                text = "Streak: ${uiState.persisted.dayStreak} day(s) • Real coins & XP added to your account",
                                style = MaterialTheme.typography.bodySmall,
                                color = HubPalette.TextSecondary,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for (day in 0 until 7) {
                            val isPast = day < cycleDay
                            val isCurrent = day == cycleDay
                            val coins = HubMetricsCalculator.dailyRewardCoinsForCycleDay(day)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isCurrent && dailyAvailable -> HubPalette.Gold.copy(alpha = 0.22f)
                                            isPast -> HubPalette.PlayGreen.copy(alpha = 0.16f)
                                            else -> HubPalette.TrackDark
                                        },
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            isCurrent && dailyAvailable -> HubPalette.Gold
                                            isPast -> HubPalette.PlayGreen.copy(alpha = 0.6f)
                                            else -> Color.White.copy(alpha = 0.08f)
                                        },
                                        RoundedCornerShape(10.dp),
                                    )
                                    .padding(vertical = 6.dp, horizontal = 2.dp),
                            ) {
                                Text(
                                    text = "D${day + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = HubPalette.TextSecondary,
                                )
                                Text(
                                    text = if (isPast) "✓" else "🪙",
                                    fontSize = 13.sp,
                                    color = HubPalette.PlayGreen,
                                )
                                Text(
                                    text = "$coins",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = if (isCurrent) HubPalette.Gold else HubPalette.TextPrimary,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onClaimDailyReward,
                        enabled = dailyAvailable,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HubPalette.Gold,
                            contentColor = Color(0xFF1A0E00),
                            disabledContainerColor = HubPalette.TrackDark,
                            disabledContentColor = HubPalette.TextSecondary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hub_claim_daily_reward_button"),
                    ) {
                        val coinsToday = HubMetricsCalculator.dailyRewardCoinsForCycleDay(cycleDay)
                        Text(
                            text = if (dailyAvailable) {
                                "CLAIM DAY ${cycleDay + 1} REWARD (+$coinsToday 🪙)"
                            } else {
                                "✓ TODAY'S REWARD CLAIMED — COME BACK TOMORROW"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        )
                    }
                }
            }
        }

        // 2. Daily Challenge Quick Launchers
        item(key = "rewards_daily_challenges") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Text(
                    text = "🏆 Today's Daily Challenges",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = HubPalette.TextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ChallengeQuickCard("Science Daily", "Hindi 15s Quiz", HubGameId.SCIENCE_MASTER, onLaunchGame, Modifier.weight(1f))
                    ChallengeQuickCard("2048 Daily", "Number Merge", HubGameId.PUZZLE_2048, onLaunchGame, Modifier.weight(1f))
                    ChallengeQuickCard("Math Daily", "1000 Q Bank", HubGameId.MATH_MASTER, onLaunchGame, Modifier.weight(1f))
                }
            }
        }

        // 3. Daily Missions
        item(key = "rewards_missions_header") {
            Text(
                text = "📋 Daily Missions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = HubPalette.TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        items(dailyMissions, key = { it.id }) { mission ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HubPalette.GlassCard,
                border = BorderStroke(
                    1.dp,
                    if (mission.isClaimable) HubPalette.PlayGreen else HubPalette.BorderBlue.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(mission.title, style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(mission.description, style = MaterialTheme.typography.bodySmall, color = HubPalette.TextSecondary)
                        Text(
                            text = "Progress: ${mission.current}/${mission.target} • +${mission.rewardCoins} 🪙  +${mission.rewardXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = HubPalette.Gold,
                        )
                    }

                    when {
                        mission.claimed -> {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = HubPalette.PlayGreen, modifier = Modifier.size(28.dp))
                        }
                        mission.isClaimable -> {
                            Button(
                                onClick = { onClaimMission(mission.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HubPalette.PlayGreen, contentColor = Color(0xFF00210A)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 42.dp)
                                    .testTag("hub_claim_${mission.id}"),
                            ) {
                                Text("CLAIM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HubPalette.TrackDark)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text("${mission.current}/${mission.target}", style = MaterialTheme.typography.labelMedium, color = HubPalette.TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 4. Hub Achievements
        item(key = "rewards_achievements_header") {
            Text(
                text = "🏅 Game Zone Achievements",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = HubPalette.TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            )
        }

        items(achievements, key = { it.id }) { ach ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HubPalette.GlassCard,
                border = BorderStroke(
                    1.dp,
                    when {
                        ach.isClaimable -> HubPalette.Gold
                        ach.claimed -> HubPalette.PlayGreen.copy(alpha = 0.55f)
                        else -> HubPalette.BorderPurple.copy(alpha = 0.4f)
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HubPalette.TrackDark),
                    ) {
                        Text(ach.emoji, fontSize = 22.sp)
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(ach.title, style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(ach.description, style = MaterialTheme.typography.bodySmall, color = HubPalette.TextSecondary)
                        Text(
                            text = "${ach.current}/${ach.target} • +${ach.rewardCoins} 🪙  +${ach.rewardXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = HubPalette.BorderCyan,
                        )
                    }
                    when {
                        ach.claimed -> Icon(Icons.Filled.CheckCircle, contentDescription = "Unlocked", tint = HubPalette.PlayGreen, modifier = Modifier.size(28.dp))
                        ach.isClaimable -> {
                            Button(
                                onClick = { onClaimAchievement(ach.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HubPalette.Gold, contentColor = Color(0xFF1A0E00)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 42.dp)
                                    .testTag("hub_claim_${ach.id}"),
                            ) {
                                Text("CLAIM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        else -> Text("${ach.current}/${ach.target}", style = MaterialTheme.typography.labelMedium, color = HubPalette.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeQuickCard(
    title: String,
    subtitle: String,
    gameId: HubGameId,
    onLaunchGame: (HubGameId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = { onLaunchGame(gameId) },
        shape = RoundedCornerShape(14.dp),
        color = HubPalette.GlassCard,
        border = BorderStroke(1.dp, gameId.accentColor.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = HubPalette.TextSecondary, maxLines = 1)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(gameId.accentColor.copy(alpha = 0.22f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text("PLAY", style = MaterialTheme.typography.labelSmall, color = gameId.accentColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HubLeaderboardTab(
    playerName: String,
    avatarIndex: Int,
    customPhotoPath: String = "",
    photoVersion: Long = 0L,
    playerLevel: Int,
    totalXp: Int,
    totalCoins: Int,
    summary: HubSummarySnapshot,
    allGameCards: List<HubGameCardModel>,
    onLaunchGame: (HubGameId) -> Unit,
) {
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "lb_header") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HubPalette.GlassCardElevated,
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(HubPalette.Gold, HubPalette.BorderPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(text = "👑 Personal Hall of Fame", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = HubPalette.Gold)
                    Text(
                        text = "Your real verified high scores & level progress across all ${HubGameId.entries.size} Game Zone arenas",
                        style = MaterialTheme.typography.bodySmall,
                        color = HubPalette.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(HubPalette.TrackDark)
                            .padding(12.dp),
                    ) {
                        ProfileAvatarView(
                            customPhotoPath = customPhotoPath,
                            photoVersion = photoVersion,
                            avatarIndex = avatarIndex,
                            size = 44.dp,
                            borderColor = HubPalette.Gold,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(playerName, style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Level $playerLevel • $totalXp Total XP", style = MaterialTheme.typography.labelSmall, color = HubPalette.BorderCyan)
                        }
                        Text("${formatCompactNumber(totalCoins)} 🪙", style = MaterialTheme.typography.titleSmall, color = HubPalette.Gold, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        val rankedByProgress = allGameCards.sortedByDescending { it.progressPercent }
        items(rankedByProgress.size, key = { "lb_game_${rankedByProgress[it].id.name}" }) { index ->
            val card = rankedByProgress[index]
            val rankColor = when (index) {
                0 -> HubPalette.Gold
                1 -> Color(0xFFD6E0F5)
                2 -> Color(0xFFFF9E5E)
                else -> HubPalette.TextSecondary
            }
            val detailLine = when (card.id) {
                HubGameId.SCIENCE_CLASS_9 -> "Chapters Read: ${summary.scienceClass9CompletedChapters}/15 • Quiz Attempted: ${summary.scienceClass9Attempted} • Best Accuracy: ${summary.scienceClass9BestAccuracy}%"
                HubGameId.SCIENCE_CLASS_8 -> "Levels: ${summary.scienceClass8CompletedLevels}/72 • Attempted: ${summary.scienceClass8Attempted} • Best Accuracy: ${summary.scienceClass8BestAccuracy}%"
                HubGameId.PERIODIC_TABLE_MASTER -> "Revised: ${summary.periodicRevisedCount}/118 • Best Quiz Score: ${summary.periodicQuizBestScore} • Accuracy: ${summary.periodicQuizBestAccuracy}%"
                HubGameId.PUZZLE_2048 -> "Best Score: ${summary.puzzle2048BestScore} • Highest Tile: ${summary.puzzle2048HighestTile} • Level ${summary.puzzle2048UnlockedLevel}/100"
                HubGameId.VOCABULARY_MASTER -> "Levels: ${summary.vocabCompletedLevels}/20 • Attempted: ${summary.vocabAttempted} • Best Accuracy: ${summary.vocabBestAccuracy}%"
                HubGameId.CUBE_MASTER -> "Learned: ${summary.cubeMasterLearnedCount}/100 • Best Score: ${summary.cubeMasterBestScore} • ${summary.cubeMasterXp} XP"
                HubGameId.SQUARE_MASTER -> "Learned: ${summary.squareMasterLearnedCount}/100 • Best Score: ${summary.squareMasterBestScore} • Best Accuracy: ${summary.squareMasterBestAccuracy}%"
                HubGameId.SCIENCE_MASTER -> "Score: ${summary.scienceTotalScore} • Completed: ${summary.scienceCompletedLevels}/150 Levels"
                HubGameId.BRICK_BLAST -> "Unlocked Level: ${summary.brickUnlockedLevel}/500 • Stars: ${summary.brickStars} ⭐"
                HubGameId.ARROW_PUZZLE -> "Unlocked Level: ${summary.arrowUnlockedLevel}/500 • Stars: ${summary.arrowStars} ⭐"
                HubGameId.MIND_NINJA -> "${summary.ninjaRankEmoji} ${summary.ninjaRankTitle} • ${summary.ninjaPlayedCount}/115 Games Played"
                HubGameId.MATH_MASTER -> "Best Score: ${summary.mathBestScore} • Level ${summary.mathLevel}"
                HubGameId.CLASSIC_LUDO -> "Ludo Level ${summary.ludoLevel} • ${summary.ludoCoins} Coins"
                HubGameId.HOLO_TIC_TAC_TOE -> "Instant Holographic AI Arena"
            }

            Surface(
                onClick = { onLaunchGame(card.id) },
                shape = RoundedCornerShape(16.dp),
                color = HubPalette.GlassCard,
                border = BorderStroke(1.dp, card.id.accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(rankColor.copy(alpha = 0.16f))
                            .border(1.dp, rankColor.copy(alpha = 0.6f), CircleShape),
                    ) {
                        Text("#${index + 1}", style = MaterialTheme.typography.labelMedium, color = rankColor, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    ) {
                        GameThumbnailArt(gameId = card.id, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(card.id.title, style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(detailLine, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = HubPalette.TextSecondary)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${card.id.title}", tint = HubPalette.PlayGreen)
                }
            }
        }
    }
}

@Composable
fun HubProfileTab(
    uiState: HubUiState,
    playerName: String,
    avatarIndex: Int,
    customPhotoPath: String = "",
    photoVersion: Long = 0L,
    playerLevel: Int,
    xpInLevel: Int,
    totalCoins: Int,
    perfSettings: PerformanceSettings,
    favoriteGames: List<HubGameCardModel>,
    onUpdateProfile: (String, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFullSettings: () -> Unit = onOpenSettings,
    onLaunchGame: (HubGameId) -> Unit,
) {
    var editingName by remember(playerName) { mutableStateOf(playerName) }
    var editingAvatar by remember(avatarIndex) { mutableIntStateOf(avatarIndex) }
    var isEditing by remember { mutableStateOf(false) }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "profile_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HubPalette.GlassCardElevated,
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(HubPalette.BorderCyan, HubPalette.BorderPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    ProfileAvatarView(
                        customPhotoPath = if (isEditing) "" else customPhotoPath,
                        photoVersion = photoVersion,
                        avatarIndex = editingAvatar,
                        size = 76.dp,
                        borderColor = HubPalette.BorderCyan,
                    )

                    if (!isEditing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = playerName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = HubPalette.Gold,
                            )
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Profile",
                                tint = HubPalette.BorderCyan,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { isEditing = true }
                                    .testTag("hub_edit_profile_button"),
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = editingName,
                            onValueChange = { editingName = it.take(24) },
                            label = { Text("Player Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = HubPalette.TextPrimary,
                                unfocusedTextColor = HubPalette.TextPrimary,
                                focusedBorderColor = HubPalette.BorderCyan,
                                unfocusedBorderColor = HubPalette.BorderBlue,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hub_profile_name_input"),
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvatarCatalog.avatars.size) { idx ->
                                val avEmoji = AvatarCatalog.avatars[idx].first
                                val picked = idx == editingAvatar
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (picked) HubPalette.BorderCyan.copy(alpha = 0.28f) else HubPalette.TrackDark)
                                        .border(if (picked) 2.dp else 1.dp, if (picked) HubPalette.BorderCyan else Color.White.copy(alpha = 0.12f), CircleShape)
                                        .clickable { editingAvatar = idx },
                                ) {
                                    Text(avEmoji, fontSize = 22.sp)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onUpdateProfile(editingName, editingAvatar)
                                isEditing = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HubPalette.PlayGreen, contentColor = Color(0xFF00210A)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hub_save_profile_button"),
                        ) {
                            Text("SAVE PROFILE", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    // Level + XP progress bar
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Level $playerLevel • $xpInLevel / ${HubMetricsCalculator.XP_PER_LEVEL} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = HubPalette.TextSecondary,
                        )
                        val frac = (xpInLevel.toFloat() / HubMetricsCalculator.XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(HubPalette.TrackDark),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac.coerceAtLeast(if (xpInLevel > 0) 0.05f else 0f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Brush.horizontalGradient(listOf(HubPalette.GoldDeep, HubPalette.Gold))),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatTile("Day Streak", "${uiState.persisted.dayStreak} 🔥", HubPalette.Gold, Modifier.weight(1f))
                        ProfileStatTile("Games Played", "${uiState.persisted.totalGamesLaunched}", HubPalette.BorderCyan, Modifier.weight(1f))
                        ProfileStatTile("Coins", formatCompactNumber(totalCoins), HubPalette.PlayGreen, Modifier.weight(1f))
                    }
                }
            }
        }

        // Full Settings, Photo Studio & Update Center Card
        item(key = "profile_full_settings") {
            Surface(
                onClick = onOpenFullSettings,
                shape = RoundedCornerShape(16.dp),
                color = HubPalette.GlassCardElevated,
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(HubPalette.BorderPurple, HubPalette.BorderCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("hub_profile_full_settings_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = HubPalette.Gold, modifier = Modifier.size(26.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Settings, Photo Studio & Update Center", style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Profile photo crop, DOB/Age, Appearance, Storage, Privacy & App Updates",
                            style = MaterialTheme.typography.bodySmall,
                            color = HubPalette.TextSecondary,
                        )
                    }
                    Text("OPEN", style = MaterialTheme.typography.labelMedium, color = HubPalette.Gold, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Performance & Graphics Settings Card
        item(key = "profile_perf_settings") {
            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(16.dp),
                color = HubPalette.GlassCard,
                border = BorderStroke(1.dp, HubPalette.BorderCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("hub_profile_perf_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = HubPalette.BorderCyan, modifier = Modifier.size(26.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Graphics & Performance Settings", style = MaterialTheme.typography.titleSmall, color = HubPalette.TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (perfSettings.batterySaverMode) {
                                "Battery Saver Active • Optimized for Low-End Devices"
                            } else {
                                "${perfSettings.effectiveQuality.title} • ${perfSettings.effectiveQuality.targetFpsLabel}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = HubPalette.TextSecondary,
                        )
                    }
                    Text("OPEN", style = MaterialTheme.typography.labelMedium, color = HubPalette.BorderCyan, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (favoriteGames.isNotEmpty()) {
            item(key = "profile_favorites") {
                HorizontalGameShelf(
                    title = "❤️ Favorite Games",
                    games = favoriteGames,
                    onLaunchGame = onLaunchGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                )
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HubPalette.TrackDark)
            .padding(vertical = 10.dp, horizontal = 4.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = HubPalette.TextSecondary)
    }
}
