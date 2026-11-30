package com.example.mathmaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.mathmaster.MathMasterUiState
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathGameMode
import com.example.mathmaster.model.MathQuizLength
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

@Composable
fun MathMasterHomeScreen(
    uiState: MathMasterUiState,
    onBackToHub: () -> Unit,
    onSelectCategory: (MathCategory) -> Unit,
    onSelectDifficulty: (MathDifficulty) -> Unit,
    onSelectQuizLength: (MathQuizLength) -> Unit,
    onStartMode: (MathGameMode) -> Unit,
    onClaimDailyLogin: () -> Unit,
    onOpenSheet: (MathSheetType) -> Unit,
) {
    BackHandler(onBack = onBackToHub)

    val theme = uiState.settings.themePreset
    val profile = uiState.profile
    val today = System.currentTimeMillis() / 86_400_000L
    val canClaimDaily = profile.lastDailyLoginEpochDay < today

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
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                // Top Header Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("math_back_to_hub"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = PrismWhite)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, theme.primaryColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .clickable { onOpenSheet(MathSheetType.STATS_PROFILE) }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("math_profile_header"),
                    ) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = theme.primaryColor, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LEVEL ${profile.level} • ${profile.xp} XP", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                            Text("Accuracy ${profile.accuracyPercent}% • Best ${profile.highestScore}", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                        }
                        Text("${profile.coins} 🪙", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
                    }

                    IconButton(
                        onClick = { onOpenSheet(MathSheetType.SETTINGS) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, theme.secondaryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("math_settings_button"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Math Master Settings", tint = PrismWhite)
                    }
                }

                // Hero Banner with Live 1,000-Question Bank Badge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(
                            1.6.dp,
                            Brush.linearGradient(listOf(theme.primaryColor, theme.secondaryColor, VictoryGold)),
                            RoundedCornerShape(26.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_math_master_banner),
                        contentDescription = "Math Master 1000 Questions Brain Training",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, SpaceBlack.copy(alpha = 0.48f), SpaceBlack.copy(alpha = 0.94f)),
                                ),
                            ),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SpaceBlack.copy(alpha = 0.78f))
                                .border(1.dp, VictoryGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "${uiState.totalBankQuestions} Qs BANK",
                                style = MaterialTheme.typography.labelSmall,
                                color = VictoryGold,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.primaryColor)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "${profile.uniqueSolvedIds.size}/${uiState.totalBankQuestions} SOLVED",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpaceBlack,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text("BRAIN TRAINING • OFFLINE QUESTION BANK", style = MaterialTheme.typography.labelSmall, color = theme.primaryColor)
                        Text("MATH MASTER", style = MaterialTheme.typography.headlineMedium, color = PrismWhite)
                        Text("25 Topics • Easy (350) • Moderate (350) • Hard (300)", style = MaterialTheme.typography.bodySmall, color = MistSilver)
                    }
                }

                // Daily Login Bonus Banner
                if (canClaimDaily || uiState.dailyRewardBanner != null) {
                    Surface(
                        onClick = { if (canClaimDaily) onClaimDailyLogin() },
                        shape = RoundedCornerShape(16.dp),
                        color = VictoryGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.2.dp, VictoryGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("math_daily_login_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = uiState.dailyRewardBanner ?: "Claim Daily Login Bonus (Streak: ${profile.dailyLoginStreak + 1}d)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrismWhite,
                                )
                            }
                            if (canClaimDaily) {
                                Text("CLAIM", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
                            }
                        }
                    }
                }

                // 3 Difficulty Mode Cards: EASY (350) / MODERATE (350) / HARD (300)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DIFFICULTY MODE (1,000 QUESTIONS)", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MathDifficulty.entries.forEach { diff ->
                            val selected = uiState.selectedDifficulty == diff
                            val count = uiState.difficultyBankCounts[diff] ?: diff.expectedQuestionCount
                            val diffStat = profile.difficultyStats[diff]
                            Surface(
                                onClick = { onSelectDifficulty(diff) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) diff.accentColor.copy(alpha = 0.22f) else GlassPanelSurface.copy(alpha = 0.88f),
                                border = BorderStroke(
                                    if (selected) 1.8.dp else 1.dp,
                                    if (selected) diff.accentColor else SlateDim.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 76.dp)
                                    .testTag("math_diff_${diff.name.lowercase()}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        text = diff.label.uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PrismWhite else diff.accentColor,
                                    )
                                    Text(
                                        text = "$count Qs",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) diff.accentColor else PrismWhite,
                                    )
                                    Text(
                                        text = if (diffStat != null && diffStat.attempted > 0) "${diffStat.accuracyPercent}% acc" else "×${diff.scoreMultiplier}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSilver,
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Topic Picker (All 25 Categories + Mixed)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { onOpenSheet(MathSheetType.CATEGORIES) },
                        shape = RoundedCornerShape(16.dp),
                        color = GlassPanelSurface.copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, uiState.selectedCategory.accentColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 58.dp)
                            .testTag("math_open_categories_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(uiState.selectedCategory.accentColor.copy(alpha = 0.2f)),
                                ) {
                                    Text(
                                        text = uiState.selectedCategory.shortSymbol,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = uiState.selectedCategory.accentColor,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    val topicCount = uiState.topicBankCounts[uiState.selectedCategory]
                                        ?: if (uiState.selectedCategory == MathCategory.MIXED) 1000 else 40
                                    Text("TOPIC CATEGORY • $topicCount Qs", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                                    Text(
                                        text = uiState.selectedCategory.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrismWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text("ALL 25 ▾", style = MaterialTheme.typography.labelMedium, color = theme.primaryColor)
                        }
                    }

                    // Quick Topic Pills Row for 1-tap switching across popular categories
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        val quickTopics = listOf(
                            MathCategory.MIXED,
                            MathCategory.ADDITION,
                            MathCategory.PERCENTAGE,
                            MathCategory.PROFIT_LOSS,
                            MathCategory.BODMAS,
                            MathCategory.ALGEBRA,
                            MathCategory.GEOMETRY,
                            MathCategory.TRIGONOMETRY,
                            MathCategory.NUMBER_SERIES,
                            MathCategory.TIME_WORK,
                            MathCategory.DATA_INTERPRETATION,
                        )
                        quickTopics.forEach { cat ->
                            val active = uiState.selectedCategory == cat
                            Surface(
                                onClick = { onSelectCategory(cat) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) cat.accentColor.copy(alpha = 0.24f) else GlassPanelSurface,
                                border = BorderStroke(
                                    if (active) 1.4.dp else 1.dp,
                                    if (active) cat.accentColor else SlateDim.copy(alpha = 0.3f),
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(
                                        text = "${cat.shortSymbol} ${cat.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) PrismWhite else MistSilver,
                                    )
                                }
                            }
                        }
                    }
                }

                // 10 / 20 / 50 / 100 Question Quiz Selector + Primary Launch CTA
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassPanelSurface.copy(alpha = 0.88f))
                        .border(1.2.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("QUIZ LENGTH", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                        Text("20s / Question • Step-by-Step Solutions", style = MaterialTheme.typography.labelSmall, color = theme.primaryColor)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MathQuizLength.entries.forEach { len ->
                            val selected = uiState.selectedQuizLength == len
                            Surface(
                                onClick = { onSelectQuizLength(len) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) theme.primaryColor.copy(alpha = 0.24f) else DeepObsidian,
                                border = BorderStroke(
                                    if (selected) 1.6.dp else 1.dp,
                                    if (selected) theme.primaryColor else SlateDim.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("math_quiz_len_${len.questionCount}"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        text = len.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) theme.primaryColor else MistSilver,
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onStartMode(MathGameMode.QUIZ_CHALLENGE) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("math_start_quiz_cta"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "START ${uiState.selectedQuizLength.questionCount}-QUESTION QUIZ (${uiState.selectedDifficulty.label.uppercase()})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                // All 8 Playable Game Modes (2-column grid)
                Text("ALL GAME MODES", style = MaterialTheme.typography.labelSmall, color = MistSilver)

                val modeMeta = listOf(
                    Triple(MathGameMode.QUIZ_CHALLENGE, Icons.Filled.Quiz, NeonCyan),
                    Triple(MathGameMode.MIXED_CHALLENGE, Icons.Filled.Shuffle, VictoryGold),
                    Triple(MathGameMode.SPEED_CALCULATION, Icons.Filled.Bolt, Color(0xFF38BDF8)),
                    Triple(MathGameMode.PRACTICE, Icons.Filled.SelfImprovement, Color(0xFF10D978)),
                    Triple(MathGameMode.DAILY_CHALLENGE, Icons.Filled.CalendarToday, Color(0xFFFFB74D)),
                    Triple(MathGameMode.SURVIVAL, Icons.Filled.Favorite, Color(0xFFFF3B5C)),
                    Triple(MathGameMode.AI_CHALLENGE, Icons.Filled.SmartToy, NeonPurple),
                    Triple(MathGameMode.MULTIPLAYER, Icons.Filled.Group, Color(0xFF2DD4BF)),
                )

                modeMeta.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (mode, icon, accent) ->
                            val dynamicSubtitle = if (mode.usesSelectedQuizLength) {
                                "${uiState.selectedQuizLength.questionCount} Qs • 20s/Q • ${if (mode == MathGameMode.MIXED_CHALLENGE) "All 25 topics" else uiState.selectedCategory.title}"
                            } else {
                                mode.subtitle
                            }
                            ModeCard3D(
                                title = mode.title,
                                subtitle = dynamicSubtitle,
                                icon = icon,
                                accent = accent,
                                onClick = { onStartMode(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("math_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Bottom Utility Tiles (Stats, Leaderboard, Badges)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    UtilityChip(
                        title = "Stats",
                        icon = Icons.Filled.BarChart,
                        accent = NeonCyan,
                        onClick = { onOpenSheet(MathSheetType.STATS_PROFILE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("math_stats_tile"),
                    )
                    UtilityChip(
                        title = "Ranks",
                        icon = Icons.Filled.Leaderboard,
                        accent = VictoryGold,
                        onClick = { onOpenSheet(MathSheetType.LEADERBOARD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("math_leaderboard_tile"),
                    )
                    UtilityChip(
                        title = "Badges",
                        icon = Icons.Filled.EmojiEvents,
                        accent = NeonPurple,
                        onClick = { onOpenSheet(MathSheetType.ACHIEVEMENTS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("math_badges_tile"),
                    )
                }

                // Quick Topics Explorer Footer Button
                Surface(
                    onClick = { onOpenSheet(MathSheetType.CATEGORIES) },
                    shape = RoundedCornerShape(14.dp),
                    color = DeepObsidian.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EXPLORE ALL 25 MATHEMATICS TOPICS (40 Qs EACH)", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ModeCard3D(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(108.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(accent.copy(alpha = 0.25f)),
        )
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            color = DeepObsidian.copy(alpha = 0.94f),
            border = BorderStroke(1.3.dp, accent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun UtilityChip(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = GlassPanelSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = PrismWhite)
        }
    }
}
