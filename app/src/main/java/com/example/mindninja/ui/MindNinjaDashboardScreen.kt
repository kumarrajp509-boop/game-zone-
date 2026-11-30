package com.example.mindninja.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.mindninja.MindNinjaUiState
import com.example.mindninja.model.MindNinjaCatalog
import com.example.mindninja.model.NinjaActivity
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaGameMode
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MistSilver
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack

enum class NinjaSheetType {
    NONE,
    DOJO_SHOP,
    ANALYTICS_RANKS,
    LEADERBOARD,
    ACHIEVEMENTS,
    SETTINGS,
}

@Composable
fun MindNinjaDashboardScreen(
    uiState: MindNinjaUiState,
    onBackToHub: () -> Unit,
    onSelectCategory: (NinjaCategory) -> Unit,
    onSelectDifficulty: (NinjaDifficulty) -> Unit,
    onSelectMode: (NinjaGameMode) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onLaunchActivity: (NinjaActivity) -> Unit,
    onLaunchModeQuick: (NinjaGameMode) -> Unit,
    onLaunchRandom: () -> Unit,
    onClaimDailyLogin: () -> Unit,
    onOpenSheet: (NinjaSheetType) -> Unit,
) {
    BackHandler { onBackToHub() }

    val theme = uiState.settings.themePreset
    val profile = uiState.profile
    val todayEpoch = System.currentTimeMillis() / 86_400_000L
    val canClaimDaily = profile.lastDailyLoginEpochDay < todayEpoch
    val unlockedAchievementCount = uiState.achievements.count { it.isUnlocked }

    val displayedActivities = remember(uiState.selectedCategory, uiState.searchQuery) {
        val q = uiState.searchQuery.trim()
        if (q.isNotEmpty()) {
            MindNinjaCatalog.allActivities.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.tagline.contains(q, ignoreCase = true) ||
                    it.category.title.contains(q, ignoreCase = true) ||
                    it.number.toString() == q
            }
        } else {
            MindNinjaCatalog.activitiesForCategory(uiState.selectedCategory)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                // Top Dojo Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBackToHub,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ninja_back_to_hub"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = PrismWhite)
                        }
                        Column {
                            Text("MIND NINJA", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                            Text("ULTIMATE EDITION • 115 GAMES", style = MaterialTheme.typography.labelSmall, color = theme.primaryColor)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            onClick = { onOpenSheet(NinjaSheetType.DOJO_SHOP) },
                            shape = RoundedCornerShape(12.dp),
                            color = DeepObsidian.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, theme.goldColor.copy(alpha = 0.5f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Text("${profile.coins} 🪙", style = MaterialTheme.typography.labelSmall, color = theme.goldColor)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${profile.diamonds} 💎", style = MaterialTheme.typography.labelSmall, color = theme.primaryColor)
                            }
                        }
                        IconButton(
                            onClick = { onOpenSheet(NinjaSheetType.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ninja_settings_btn"),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Mind Ninja Settings", tint = MistSilver)
                        }
                    }
                }

                // Cyber Ninja Hero Dojo Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(theme.primaryColor, theme.secondaryColor, theme.goldColor))),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_mind_ninja_banner_1796001112792),
                            contentDescription = "Mind Ninja Cyber Dojo Banner",
                            contentScale = ContentScale.Crop,
                            alpha = 0.34f,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SpaceBlack.copy(alpha = 0.85f), SpaceBlack.copy(alpha = 0.52f)),
                                    ),
                                ),
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                AnimatedNinjaAvatar(
                                    skin = uiState.settings.avatarSkin,
                                    rank = profile.rank,
                                    sizeDp = 82.dp,
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(profile.rank.badgeEmoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = profile.rank.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = profile.rank.accentColor,
                                        )
                                    }
                                    Text(
                                        text = "Level ${profile.level} • ${profile.xp} XP" +
                                            (profile.nextRank?.let { " → ${it.minXp} XP (${it.title})" } ?: " • MAX RANK"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSilver,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    LinearProgressIndicator(
                                        progress = { profile.rankProgressFraction },
                                        color = theme.primaryColor,
                                        trackColor = Color(0xFF1A2342),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                    )
                                    Text(
                                        text = "Brain Mastery: ${profile.playedActivityIds.size}/115 Activities (${profile.brainTrainingProgressPercent}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.goldColor,
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = onLaunchRandom,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ninja_random_challenge_btn"),
                                ) {
                                    Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("RANDOM CHALLENGE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    onClick = { onOpenSheet(NinjaSheetType.DOJO_SHOP) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = theme.secondaryColor.copy(alpha = 0.22f),
                                    border = BorderStroke(1.2.dp, theme.secondaryColor),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ninja_open_dojo_shop"),
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                    ) {
                                        Icon(Icons.Filled.Palette, contentDescription = null, tint = PrismWhite, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("DOJO", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                // Daily Login Bonus Banner
                if (canClaimDaily || uiState.dailyBanner != null) {
                    Surface(
                        onClick = { if (canClaimDaily) onClaimDailyLogin() },
                        shape = RoundedCornerShape(16.dp),
                        color = theme.goldColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, theme.goldColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ninja_daily_claim_card"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = theme.goldColor, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = uiState.dailyBanner ?: "Daily Ninja Bonus Ready! Tap to claim Coins, Diamonds & XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrismWhite,
                                )
                            }
                            if (canClaimDaily) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(theme.goldColor)
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text("CLAIM", style = MaterialTheme.typography.labelSmall, color = SpaceBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 8-Metric Dashboard Overview (2 rows x 4 cards)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DashboardMetricTile("Games", "${profile.totalGamesPlayed}", theme.primaryColor, Modifier.weight(1f))
                        DashboardMetricTile("Total XP", "${profile.xp}", theme.secondaryColor, Modifier.weight(1f))
                        DashboardMetricTile("Rank", profile.rank.badgeEmoji, profile.rank.accentColor, Modifier.weight(1f))
                        DashboardMetricTile("Best", "${profile.bestScore}", theme.goldColor, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DashboardMetricTile("Streak", "${profile.dailyStreak}d 🔥", Color(0xFFFF7A59), Modifier.weight(1f))
                        DashboardMetricTile("Accuracy", "${profile.accuracyPercent}%", Color(0xFF10D978), Modifier.weight(1f))
                        DashboardMetricTile("Badges", "$unlockedAchievementCount/${uiState.achievements.size}", Color(0xFFE040FB), Modifier.weight(1f))
                        DashboardMetricTile("Progress", "${profile.playedActivityIds.size}/115", Color(0xFF38BDF8), Modifier.weight(1f))
                    }
                }

                // Quick Navigation Dock (Analytics, Leaderboard, Achievements, Skins)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    DojoUtilityButton("Ranks & Stats", Icons.Filled.Analytics, theme.primaryColor, Modifier.weight(1f), "ninja_btn_analytics") {
                        onOpenSheet(NinjaSheetType.ANALYTICS_RANKS)
                    }
                    DojoUtilityButton("Leaderboard", Icons.Filled.Leaderboard, theme.goldColor, Modifier.weight(1f), "ninja_btn_leaderboard") {
                        onOpenSheet(NinjaSheetType.LEADERBOARD)
                    }
                    DojoUtilityButton("Badges", Icons.Filled.EmojiEvents, theme.secondaryColor, Modifier.weight(1f), "ninja_btn_badges") {
                        onOpenSheet(NinjaSheetType.ACHIEVEMENTS)
                    }
                }

                // 5-Tier Difficulty Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DIFFICULTY TIER (5 LEVELS)", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        NinjaDifficulty.entries.forEach { diff ->
                            val selected = uiState.selectedDifficulty == diff
                            Surface(
                                onClick = { onSelectDifficulty(diff) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) diff.accentColor else DeepObsidian.copy(alpha = 0.85f),
                                border = BorderStroke(1.2.dp, if (selected) PrismWhite else diff.accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ninja_diff_${diff.name.lowercase()}"),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = diff.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) SpaceBlack else PrismWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "×${diff.scoreMultiplier}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) SpaceBlack.copy(alpha = 0.8f) else diff.accentColor,
                                    )
                                }
                            }
                        }
                    }
                }

                // 11 Game Modes Selector + Instant Mode Launch
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("GAME MODE (${uiState.selectedMode.title.uppercase()})", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                        Surface(
                            onClick = { onLaunchModeQuick(uiState.selectedMode) },
                            shape = RoundedCornerShape(10.dp),
                            color = theme.goldColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, theme.goldColor),
                            modifier = Modifier.testTag("ninja_quick_launch_mode"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = theme.goldColor, modifier = Modifier.size(15.dp))
                                Text("PLAY MODE", style = MaterialTheme.typography.labelSmall, color = theme.goldColor)
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        NinjaGameMode.entries.forEach { mode ->
                            val selected = uiState.selectedMode == mode
                            Surface(
                                onClick = { onSelectMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) theme.primaryColor.copy(alpha = 0.25f) else DeepObsidian.copy(alpha = 0.85f),
                                border = BorderStroke(1.2.dp, if (selected) theme.primaryColor else MistSilver.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ninja_mode_${mode.name.lowercase()}"),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(mode.title, style = MaterialTheme.typography.labelMedium, color = if (selected) theme.primaryColor else PrismWhite)
                                    Text(mode.subtitle, style = MaterialTheme.typography.labelSmall, color = MistSilver, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Search All 115 Games
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onUpdateSearch,
                    singleLine = true,
                    placeholder = { Text("Search all 115 Mind Ninja games (e.g. Sudoku, Stroop, IQ)…", style = MaterialTheme.typography.bodySmall, color = MistSilver) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = theme.primaryColor) },
                    trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { onUpdateSearch("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = MistSilver)
                            }
                        }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.primaryColor,
                        unfocusedBorderColor = theme.primaryColor.copy(alpha = 0.35f),
                        focusedTextColor = PrismWhite,
                        unfocusedTextColor = PrismWhite,
                        focusedContainerColor = DeepObsidian.copy(alpha = 0.9f),
                        unfocusedContainerColor = DeepObsidian.copy(alpha = 0.78f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ninja_search_input"),
                )

                // 9 Categories (A - I) Filter Strip
                if (uiState.searchQuery.isBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        NinjaCategory.entries.forEach { cat ->
                            val selected = uiState.selectedCategory == cat
                            val count = MindNinjaCatalog.activitiesForCategory(cat).size
                            Surface(
                                onClick = { onSelectCategory(cat) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) cat.accentColor else DeepObsidian.copy(alpha = 0.85f),
                                border = BorderStroke(1.3.dp, if (selected) PrismWhite else cat.accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ninja_cat_${cat.code}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(cat.emoji, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${cat.code}. ${cat.shortTitle} ($count)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) SpaceBlack else PrismWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) {
                            "SEARCH RESULTS (${displayedActivities.size})"
                        } else {
                            "${uiState.selectedCategory.code}. ${uiState.selectedCategory.title.uppercase()}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (uiState.searchQuery.isNotBlank()) theme.primaryColor else uiState.selectedCategory.accentColor,
                    )
                    Text(
                        text = "${displayedActivities.size} playable",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver,
                    )
                }

                // 2-Column Glowing Activity Cards Grid (All 115 activities directly launchable)
                if (displayedActivities.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DeepObsidian.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "No activity matched \"${uiState.searchQuery}\". Try searching Sudoku, Memory, Maths, Maze, or Boss.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSilver,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        displayedActivities.chunked(2).forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                pair.forEach { activity ->
                                    val played = activity.id in profile.playedActivityIds
                                    ActivityLaunchCard(
                                        activity = activity,
                                        isPlayed = played,
                                        onClick = { onLaunchActivity(activity) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun DashboardMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepObsidian.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, color = accent, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver, maxLines = 1)
        }
    }
}

@Composable
private fun DojoUtilityButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(tag),
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = PrismWhite, maxLines = 1)
        }
    }
}

@Composable
private fun ActivityLaunchCard(
    activity: NinjaActivity,
    isPlayed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = activity.category.accentColor
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = DeepObsidian.copy(alpha = 0.90f),
        border = BorderStroke(1.2.dp, if (isPlayed) Color(0xFF10D978).copy(alpha = 0.65f) else accent.copy(alpha = 0.42f)),
        modifier = modifier
            .defaultMinSize(minHeight = 116.dp)
            .testTag("ninja_activity_${activity.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                ) {
                    Text(activity.iconTag, style = MaterialTheme.typography.labelMedium, color = accent)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPlayed) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Played",
                            tint = Color(0xFF10D978),
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text("#${activity.number}", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PrismWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activity.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
