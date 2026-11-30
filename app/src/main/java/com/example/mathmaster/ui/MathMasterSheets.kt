package com.example.mathmaster.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathmaster.model.InputStyle
import com.example.mathmaster.model.MathAchievement
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathProfile
import com.example.mathmaster.model.MathRunRecord
import com.example.mathmaster.model.MathSettings
import com.example.mathmaster.model.MathThemePreset
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassElevatedSurface
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

enum class MathSheetType {
    NONE,
    CATEGORIES,
    STATS_PROFILE,
    LEADERBOARD,
    ACHIEVEMENTS,
    SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathMasterSheetHost(
    sheetType: MathSheetType,
    profile: MathProfile,
    settings: MathSettings,
    selectedCategory: MathCategory,
    topicBankCounts: Map<MathCategory, Int>,
    totalBankQuestions: Int,
    achievements: List<MathAchievement>,
    topRuns: List<MathRunRecord>,
    onDismiss: () -> Unit,
    onSelectCategory: (MathCategory) -> Unit,
    onUpdateSettings: (MathSettings) -> Unit,
    onSelectTheme: (MathThemePreset) -> Unit,
) {
    if (sheetType == MathSheetType.NONE) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
        ) {
            when (sheetType) {
                MathSheetType.CATEGORIES -> CategoriesPickerSheet(
                    selected = selectedCategory,
                    profile = profile,
                    topicBankCounts = topicBankCounts,
                    totalBankQuestions = totalBankQuestions,
                    onPick = {
                        onSelectCategory(it)
                        onDismiss()
                    },
                )
                MathSheetType.STATS_PROFILE -> StatsProfileSheet(
                    profile = profile,
                    totalBankQuestions = totalBankQuestions,
                    onClose = onDismiss,
                )
                MathSheetType.LEADERBOARD -> LeaderboardSheet(topRuns = topRuns, onClose = onDismiss)
                MathSheetType.ACHIEVEMENTS -> AchievementsSheet(achievements = achievements, onClose = onDismiss)
                MathSheetType.SETTINGS -> SettingsSheet(
                    settings = settings,
                    onUpdate = onUpdateSettings,
                    onSelectTheme = onSelectTheme,
                    onClose = onDismiss,
                )
                MathSheetType.NONE -> Unit
            }
        }
    }
}

@Composable
private fun CategoriesPickerSheet(
    selected: MathCategory,
    profile: MathProfile,
    topicBankCounts: Map<MathCategory, Int>,
    totalBankQuestions: Int,
    onPick: (MathCategory) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ALL 25 MATHEMATICS TOPICS", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
        Text(
            text = "Choose any individual topic (40 questions each) or Mixed ($totalBankQuestions questions).",
            style = MaterialTheme.typography.bodySmall,
            color = MistSilver,
        )

        // Put MIXED first as a full-width highlighted card, then all 25 concrete topics in a clean 2-column grid
        val mixedSelected = selected == MathCategory.MIXED
        Surface(
            onClick = { onPick(MathCategory.MIXED) },
            shape = RoundedCornerShape(16.dp),
            color = if (mixedSelected) VictoryGold.copy(alpha = 0.22f) else GlassPanelSurface,
            border = BorderStroke(if (mixedSelected) 1.6.dp else 1.dp, if (mixedSelected) VictoryGold else VictoryGold.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 58.dp)
                .testTag("math_cat_mixed"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(VictoryGold.copy(alpha = 0.2f)),
                    ) {
                        Text(MathCategory.MIXED.shortSymbol, style = MaterialTheme.typography.titleMedium, color = VictoryGold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Mixed Mathematics Challenge", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                        Text("All 25 topics combined • $totalBankQuestions Qs", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    }
                }
                Text("ALL", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
            }
        }

        val rows = MathCategory.concreteCategories.chunked(2)
        rows.forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { cat ->
                    val isSelected = cat == selected
                    val stat = profile.topicStats[cat]
                    val qCount = topicBankCounts[cat] ?: 40
                    Surface(
                        onClick = { onPick(cat) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) cat.accentColor.copy(alpha = 0.22f) else GlassPanelSurface,
                        border = BorderStroke(
                            if (isSelected) 1.6.dp else 1.dp,
                            if (isSelected) cat.accentColor else SlateDim.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 64.dp)
                            .testTag("math_cat_${cat.name.lowercase()}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cat.accentColor.copy(alpha = 0.18f)),
                            ) {
                                Text(cat.shortSymbol, style = MaterialTheme.typography.labelSmall, color = cat.accentColor)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrismWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (stat != null && stat.attempted > 0) {
                                        "$qCount Qs • ${stat.accuracyPercent}%"
                                    } else {
                                        "$qCount Qs"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSilver,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatsProfileSheet(
    profile: MathProfile,
    totalBankQuestions: Int,
    onClose: () -> Unit,
) {
    val strongest = profile.strongestTopic()
    val weakest = profile.weakestTopic()
    val bankProgress = if (totalBankQuestions > 0) {
        (profile.uniqueSolvedIds.size.toFloat() / totalBankQuestions.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SMART PROGRESS & ANALYTICS", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(GlassPanelSurface)
                .padding(14.dp),
        ) {
            Column {
                Text("LEVEL ${profile.level}", style = MaterialTheme.typography.titleSmall, color = VictoryGold)
                Text("${profile.xpIntoLevel} / ${profile.xpPerLevel} XP", style = MaterialTheme.typography.bodySmall, color = MistSilver)
            }
            Text("${profile.coins} 🪙", style = MaterialTheme.typography.titleSmall, color = VictoryGold)
        }

        // 1,000-Question Bank Completion Progress
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPanelSurface)
                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("1,000-QUESTION BANK MASTERY", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                Text("${profile.uniqueSolvedIds.size} / $totalBankQuestions", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
            }
            LinearProgressIndicator(
                progress = { bankProgress },
                color = NeonCyan,
                trackColor = GlassElevatedSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
            )
        }

        // Core Totals
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatPill("ATTEMPTED", profile.totalAnswered.toString(), NeonCyan, Modifier.weight(1f))
            StatPill("ACCURACY", "${profile.accuracyPercent}%", Color(0xFF10D978), Modifier.weight(1f))
            StatPill("BEST SCORE", profile.highestScore.toString(), VictoryGold, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatPill("CORRECT", profile.totalCorrect.toString(), Color(0xFF10D978), Modifier.weight(1f))
            StatPill("WRONG", profile.totalIncorrect.toString(), Color(0xFFFF3B5C), Modifier.weight(1f))
            StatPill("BEST STREAK", profile.bestStreak.toString(), NeonPurple, Modifier.weight(1f))
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        // Difficulty-wise Performance (Easy / Moderate / Hard)
        Text("DIFFICULTY-WISE PERFORMANCE", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MathDifficulty.entries.forEach { diff ->
                val st = profile.difficultyStats[diff]
                val acc = st?.accuracyPercent ?: 0
                val attempted = st?.attempted ?: 0
                val correct = st?.correct ?: 0
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(diff.accentColor.copy(alpha = 0.14f))
                        .border(1.dp, diff.accentColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                ) {
                    Text(diff.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = diff.accentColor)
                    Text("$acc%", style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                    Text("$correct/$attempted ✓", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                }
            }
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        // Strongest vs Needs Practice
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF10D978).copy(alpha = 0.14f))
                    .border(1.dp, Color(0xFF10D978).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
            ) {
                Text("STRONGEST TOPIC", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10D978))
                Text(
                    text = strongest?.first?.title ?: "Play more",
                    style = MaterialTheme.typography.titleSmall,
                    color = PrismWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                strongest?.let {
                    Text("${it.second.accuracyPercent}% (${it.second.correct}/${it.second.attempted})", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFF3B5C).copy(alpha = 0.14f))
                    .border(1.dp, Color(0xFFFF3B5C).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
            ) {
                Text("NEEDS PRACTICE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF8096))
                Text(
                    text = weakest?.first?.title ?: "Play more",
                    style = MaterialTheme.typography.titleSmall,
                    color = PrismWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                weakest?.let {
                    Text("${it.second.accuracyPercent}% (${it.second.correct}/${it.second.attempted})", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                }
            }
        }

        // Topic-wise Performance Breakdown
        val attemptedTopics = MathCategory.concreteCategories
            .mapNotNull { cat -> profile.topicStats[cat]?.takeIf { it.attempted > 0 }?.let { cat to it } }
            .sortedByDescending { it.second.attempted }

        if (attemptedTopics.isNotEmpty()) {
            Text("TOPIC-WISE PERFORMANCE (${attemptedTopics.size}/25)", style = MaterialTheme.typography.labelMedium, color = MistSilver)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                attemptedTopics.forEach { (cat, stat) ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassPanelSurface)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${cat.shortSymbol} ${cat.title}", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
                            Text("${stat.correct}/${stat.attempted} (${stat.accuracyPercent}%)", style = MaterialTheme.typography.labelSmall, color = cat.accentColor)
                        }
                        LinearProgressIndicator(
                            progress = { (stat.accuracyPercent / 100f).coerceIn(0f, 1f) },
                            color = cat.accentColor,
                            trackColor = GlassElevatedSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                        )
                    }
                }
            }
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("CLOSE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun LeaderboardSheet(topRuns: List<MathRunRecord>, onClose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("PERSONAL BEST LEADERBOARD", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPanelSurface)
                .border(1.dp, NeonPurple.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Local Hall of Fame stored offline on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MistSilver,
            )
        }

        if (topRuns.isEmpty()) {
            Text(
                text = "Complete any Math Master quiz to record your first personal best!",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
            )
        } else {
            topRuns.take(10).forEachIndexed { idx, run ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPanelSurface)
                        .border(
                            1.dp,
                            if (idx == 0) VictoryGold.copy(alpha = 0.7f) else SlateDim.copy(alpha = 0.25f),
                            RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (idx == 0) VictoryGold else NeonCyan,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${run.mode.title} (${run.difficulty.label})",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrismWhite,
                            )
                            Text(
                                text = "${run.correctCount}/${run.totalAttempted} correct • Streak ${run.bestStreak} • ${run.category.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSilver,
                            )
                        }
                    }
                    Text(
                        text = "${run.score}",
                        style = MaterialTheme.typography.titleSmall,
                        color = VictoryGold,
                    )
                }
            }
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("DONE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AchievementsSheet(achievements: List<MathAchievement>, onClose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("BADGES & ACHIEVEMENTS", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
        achievements.forEach { ach ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface)
                    .border(
                        1.dp,
                        if (ach.isUnlocked) VictoryGold.copy(alpha = 0.7f) else SlateDim.copy(alpha = 0.25f),
                        RoundedCornerShape(14.dp),
                    )
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(ach.badgeEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(ach.title, style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                        Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MistSilver)
                    }
                }
                if (ach.isUnlocked) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Unlocked", tint = VictoryGold, modifier = Modifier.size(22.dp))
                } else {
                    Text(
                        text = "${ach.progress.coerceAtMost(ach.target)}/${ach.target}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                    )
                }
            }
        }
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("CLOSE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SettingsSheet(
    settings: MathSettings,
    onUpdate: (MathSettings) -> Unit,
    onSelectTheme: (MathThemePreset) -> Unit,
    onClose: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("MATH MASTER SETTINGS", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)

        ToggleRow(
            title = "Sound Effects",
            subtitle = "Audio chimes for answers, combos, and 20s countdown",
            checked = settings.soundEnabled,
            onCheckedChange = { onUpdate(settings.copy(soundEnabled = it)) },
        )
        ToggleRow(
            title = "Vibration Feedback",
            subtitle = "Tactile haptic response on each answer",
            checked = settings.vibrationEnabled,
            onCheckedChange = { onUpdate(settings.copy(vibrationEnabled = it)) },
        )

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        Text("DEFAULT ANSWER INPUT", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            InputStyle.entries.forEach { style ->
                val active = settings.defaultInputStyle == style
                Surface(
                    onClick = { onUpdate(settings.copy(defaultInputStyle = style)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) NeonCyan.copy(alpha = 0.22f) else GlassPanelSurface,
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) NeonCyan else SlateDim.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (style == InputStyle.MCQ_4) "4-Option MCQ" else "Direct Keypad",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrismWhite,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

        Text("NEON THEME", style = MaterialTheme.typography.labelMedium, color = MistSilver)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MathThemePreset.entries.take(2).forEach { preset ->
                ThemePresetChip(preset, settings.themePreset == preset, { onSelectTheme(preset) }, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MathThemePreset.entries.drop(2).forEach { preset ->
                ThemePresetChip(preset, settings.themePreset == preset, { onSelectTheme(preset) }, Modifier.weight(1f))
            }
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("DONE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ThemePresetChip(
    preset: MathThemePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = preset.bgTop,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) preset.primaryColor else SlateDim.copy(alpha = 0.4f)),
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(preset.primaryColor),
            )
            Text(preset.label, style = MaterialTheme.typography.labelMedium, color = PrismWhite)
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PrismWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSilver)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = NeonCyan),
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlassPanelSurface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}
