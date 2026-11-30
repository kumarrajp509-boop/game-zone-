package com.example.mindninja.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindninja.NinjaSessionState
import com.example.mindninja.model.NinjaAchievement
import com.example.mindninja.model.NinjaAvatarSkin
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaProfile
import com.example.mindninja.model.NinjaRank
import com.example.mindninja.model.NinjaRunRecord
import com.example.mindninja.model.NinjaSettings
import com.example.mindninja.model.NinjaThemePreset
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MistSilver
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack

@Composable
fun MindNinjaResultScreen(
    session: NinjaSessionState,
    profile: NinjaProfile,
    settings: NinjaSettings,
    onPlayAgain: () -> Unit,
    onNextChallenge: () -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val theme = settings.themePreset
    val rankedUp = profile.rank != session.rankBefore

    val headline = when {
        session.bossState != null && session.bossState.currentHp <= 0 -> "BOSS DEFEATED! ⚔️"
        session.bossState != null && session.bossState.playerHearts <= 0 -> "BOSS SURVIVED — TRAIN HARDER!"
        session.multiplayer != null -> {
            val p1 = session.multiplayer.player1Score
            val p2 = session.score
            when {
                p1 > p2 -> "PLAYER 1 WINS! ($p1 vs $p2)"
                p2 > p1 -> "PLAYER 2 WINS! ($p2 vs $p1)"
                else -> "EPIC 2P DRAW! ($p1 – $p2)"
            }
        }
        session.aiState != null -> {
            if (session.score >= session.aiState.aiScore) {
                "YOU DEFEATED ${session.aiState.aiName.uppercase()}!"
            } else {
                "${session.aiState.aiName.uppercase()} WON THIS ROUND!"
            }
        }
        session.isNewBest -> "NEW PERSONAL BEST! 🏆"
        else -> "CHALLENGE COMPLETE!"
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                // Victory Avatar + Animated Particles
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(150.dp),
                ) {
                    NinjaVictoryParticles(
                        primaryColor = theme.primaryColor,
                        goldColor = theme.goldColor,
                        modifier = Modifier.fillMaxSize(),
                    )
                    AnimatedNinjaAvatar(
                        skin = settings.avatarSkin,
                        rank = profile.rank,
                        sizeDp = 100.dp,
                    )
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = theme.goldColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${session.activity.title} • ${session.difficulty.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSilver,
                    textAlign = TextAlign.Center,
                )

                // Score & Accuracy Primary Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepObsidian.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(theme.primaryColor, theme.goldColor))),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ResultStatCell("SCORE", "${session.score}", theme.goldColor)
                            ResultStatCell("ACCURACY", "${session.accuracyPercent}%", Color(0xFF10D978))
                            ResultStatCell("TIME", "${session.elapsedSeconds}s", theme.primaryColor)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ResultStatCell("CORRECT", "${session.correctCount}", Color(0xFF7AF5B4))
                            ResultStatCell("INCORRECT", "${session.incorrectCount}", theme.accentRed)
                            ResultStatCell("BEST STREAK", "×${session.bestStreak}", Color(0xFFFF7A59))
                        }
                    }
                }

                // Rewards Earned Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = theme.goldColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, theme.goldColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                    ) {
                        Text("+${session.xpEarned} XP ⚡", style = MaterialTheme.typography.titleSmall, color = theme.secondaryColor)
                        Text("+${session.coinsEarned} 🪙", style = MaterialTheme.typography.titleSmall, color = theme.goldColor)
                        Text("+${session.diamondsEarned} 💎", style = MaterialTheme.typography.titleSmall, color = theme.primaryColor)
                    }
                }

                // Ninja Rank Progress Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DeepObsidian.copy(alpha = 0.9f),
                    border = BorderStroke(1.2.dp, if (rankedUp) theme.goldColor else theme.primaryColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${profile.rank.badgeEmoji} ${profile.rank.title}", style = MaterialTheme.typography.titleSmall, color = profile.rank.accentColor)
                            if (rankedUp) {
                                Text("RANK UP! 🎉", style = MaterialTheme.typography.labelMedium, color = theme.goldColor, fontWeight = FontWeight.Bold)
                            } else {
                                Text("${profile.xp} XP", style = MaterialTheme.typography.labelMedium, color = MistSilver)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { profile.rankProgressFraction },
                            color = profile.rank.accentColor,
                            trackColor = Color(0xFF1A2342),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Text(
                            text = profile.nextRank?.let { "Next Rank: ${it.title} at ${it.minXp} XP" } ?: "You have reached Ultimate Ninja Mastery!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver,
                        )
                    }
                }

                // Newly Unlocked Achievements
                if (session.newlyUnlockedAchievements.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF10D978).copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, Color(0xFF10D978)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text("ACHIEVEMENTS UNLOCKED!", style = MaterialTheme.typography.labelLarge, color = Color(0xFF7AF5B4))
                            session.newlyUnlockedAchievements.forEach { ach ->
                                Text("${ach.emoji} ${ach.title} — ${ach.description}", style = MaterialTheme.typography.bodySmall, color = PrismWhite)
                            }
                        }
                    }
                }

                // Action Buttons: Play Again, Next Challenge, Dashboard
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("ninja_result_play_again"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onNextChallenge,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.goldColor, contentColor = SpaceBlack),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("ninja_result_next_challenge"),
                    ) {
                        Text("NEXT GAME", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                Surface(
                    onClick = onBackToDashboard,
                    shape = RoundedCornerShape(14.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.2.dp, MistSilver.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ninja_result_dashboard"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = PrismWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("BACK TO MIND NINJA DOJO", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                    }
                }

                // Answer Review Log (for quiz/memory rounds)
                if (session.answeredRecords.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("ANSWER REVIEW (${session.answeredRecords.size})", style = MaterialTheme.typography.labelMedium, color = MistSilver)
                        session.answeredRecords.take(15).forEachIndexed { idx, rec ->
                            val accent = if (rec.isCorrect) Color(0xFF10D978) else theme.accentRed
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DeepObsidian.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Text("Q${idx + 1}: ${rec.prompt}", style = MaterialTheme.typography.bodySmall, color = PrismWhite)
                                    Text(
                                        text = "Your Answer: ${rec.userAnswer} • Correct: ${rec.correctAnswer}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                    )
                                    Text(rec.explanation, style = MaterialTheme.typography.labelSmall, color = MistSilver)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ResultStatCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
    }
}

// ==================== BOTTOM SHEETS HOST ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindNinjaSheetHost(
    sheetType: NinjaSheetType,
    profile: NinjaProfile,
    settings: NinjaSettings,
    achievements: List<NinjaAchievement>,
    topRuns: List<NinjaRunRecord>,
    onDismiss: () -> Unit,
    onSelectOrBuyTheme: (NinjaThemePreset) -> Unit,
    onSelectOrBuySkin: (NinjaAvatarSkin) -> Unit,
    onUpdateSettings: (NinjaSettings) -> Unit,
) {
    if (sheetType == NinjaSheetType.NONE) return
    val theme = settings.themePreset

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            when (sheetType) {
                NinjaSheetType.DOJO_SHOP -> DojoShopSheetContent(
                    profile = profile,
                    settings = settings,
                    onSelectOrBuySkin = onSelectOrBuySkin,
                    onSelectOrBuyTheme = onSelectOrBuyTheme,
                )

                NinjaSheetType.ANALYTICS_RANKS -> AnalyticsAndRanksSheetContent(profile = profile, theme = theme)

                NinjaSheetType.LEADERBOARD -> LeaderboardSheetContent(topRuns = topRuns, theme = theme)

                NinjaSheetType.ACHIEVEMENTS -> AchievementsSheetContent(achievements = achievements, theme = theme)

                NinjaSheetType.SETTINGS -> SettingsSheetContent(settings = settings, onUpdateSettings = onUpdateSettings)

                NinjaSheetType.NONE -> Unit
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun DojoShopSheetContent(
    profile: NinjaProfile,
    settings: NinjaSettings,
    onSelectOrBuySkin: (NinjaAvatarSkin) -> Unit,
    onSelectOrBuyTheme: (NinjaThemePreset) -> Unit,
) {
    Text("CYBER DOJO CUSTOMIZATION", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
    Text("Balance: ${profile.coins} 🪙 Coins  •  ${profile.diamonds} 💎 Diamonds", style = MaterialTheme.typography.labelMedium, color = settings.themePreset.goldColor)

    Text("NINJA AVATAR SKINS (UNLOCK WITH DIAMONDS)", style = MaterialTheme.typography.labelSmall, color = MistSilver)
    NinjaAvatarSkin.entries.forEach { skin ->
        val unlocked = skin.id in profile.unlockedSkinIds
        val equipped = settings.selectedSkinId == skin.id
        Surface(
            onClick = { onSelectOrBuySkin(skin) },
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0E1630),
            border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) skin.visorColor else MistSilver.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedNinjaAvatar(skin = skin, rank = profile.rank, sizeDp = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(skin.title, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                        Text(
                            text = if (equipped) "Equipped" else if (unlocked) "Unlocked — Tap to Equip" else "${skin.diamondCost} 💎 Diamonds",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (equipped) Color(0xFF10D978) else skin.visorColor,
                        )
                    }
                }
                if (equipped) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Equipped", tint = Color(0xFF10D978))
                } else if (!unlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MistSilver)
                }
            }
        }
    }

    Text("NEON DOJO THEMES (UNLOCK WITH COINS)", style = MaterialTheme.typography.labelSmall, color = MistSilver)
    NinjaThemePreset.entries.forEach { preset ->
        val unlocked = preset.id in profile.unlockedThemeIds
        val equipped = settings.selectedThemeId == preset.id
        Surface(
            onClick = { onSelectOrBuyTheme(preset) },
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0E1630),
            border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) preset.primaryColor else MistSilver.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(preset.primaryColor, preset.secondaryColor))),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(preset.label, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                        Text(
                            text = if (equipped) "Active Theme" else if (unlocked) "Unlocked — Tap to Apply" else "${preset.coinCost} 🪙 Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (equipped) Color(0xFF10D978) else preset.goldColor,
                        )
                    }
                }
                if (equipped) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = Color(0xFF10D978))
                } else if (!unlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MistSilver)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsAndRanksSheetContent(profile: NinjaProfile, theme: NinjaThemePreset) {
    Text("NINJA RANKS & BRAIN ANALYTICS", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
    Text(
        text = "Current Rank: ${profile.rank.badgeEmoji} ${profile.rank.title} (${profile.xp} XP) • Overall Accuracy: ${profile.accuracyPercent}%",
        style = MaterialTheme.typography.bodySmall,
        color = theme.primaryColor,
    )

    Text("8 NINJA RANK TIERS", style = MaterialTheme.typography.labelSmall, color = MistSilver)
    NinjaRank.entries.forEach { rank ->
        val reached = profile.xp >= rank.minXp
        val isCurrent = profile.rank == rank
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isCurrent) rank.accentColor.copy(alpha = 0.18f) else Color(0xFF0E1630))
                .border(1.dp, if (isCurrent) rank.accentColor else Color.Transparent, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(rank.badgeEmoji, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(rank.title, style = MaterialTheme.typography.labelLarge, color = if (reached) PrismWhite else MistSilver)
            }
            Text("${rank.minXp} XP", style = MaterialTheme.typography.labelSmall, color = if (reached) rank.accentColor else MistSilver)
        }
    }

    Text("CATEGORY PERFORMANCE (A – I)", style = MaterialTheme.typography.labelSmall, color = MistSilver)
    NinjaCategory.entries.forEach { cat ->
        val stat = profile.categoryStats[cat]
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0E1630))
                .padding(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("${cat.emoji} ${cat.title}", style = MaterialTheme.typography.labelMedium, color = PrismWhite)
                Text(
                    text = if (stat == null) "Not played yet" else "${stat.accuracyPercent}% • Best ${stat.bestScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cat.accentColor,
                )
            }
            LinearProgressIndicator(
                progress = { (stat?.accuracyPercent ?: 0) / 100f },
                color = cat.accentColor,
                trackColor = Color(0xFF1A2342),
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
            )
        }
    }
}

@Composable
private fun LeaderboardSheetContent(topRuns: List<NinjaRunRecord>, theme: NinjaThemePreset) {
    Text("DOJO HALL OF FAME", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
    Text(
        text = "Offline Local Leaderboard — Your top 30 Mind Ninja runs saved securely on this device.",
        style = MaterialTheme.typography.bodySmall,
        color = MistSilver,
    )

    if (topRuns.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0E1630),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Complete your first Mind Ninja challenge to claim the #1 Hall of Fame spot!",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
                modifier = Modifier.padding(18.dp),
            )
        }
    } else {
        topRuns.take(15).forEachIndexed { idx, run ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0E1630))
                    .border(1.dp, if (idx == 0) theme.goldColor else theme.primaryColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "#${idx + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (idx == 0) theme.goldColor else theme.primaryColor,
                        modifier = Modifier.width(34.dp),
                    )
                    Column {
                        Text(run.activityTitle, style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                        Text("${run.difficulty.shortLabel} • ${run.mode.title} • ${run.accuracyPercent}%", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                    }
                }
                Text("${run.score} pts", style = MaterialTheme.typography.titleSmall, color = theme.goldColor)
            }
        }
    }
}

@Composable
private fun AchievementsSheetContent(achievements: List<NinjaAchievement>, theme: NinjaThemePreset) {
    Text("NINJA ACHIEVEMENTS", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
    val unlocked = achievements.count { it.isUnlocked }
    Text("$unlocked of ${achievements.size} Badges Unlocked", style = MaterialTheme.typography.labelMedium, color = theme.goldColor)

    achievements.forEach { ach ->
        val accent = if (ach.isUnlocked) Color(0xFF10D978) else theme.primaryColor
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0E1630),
            border = BorderStroke(1.dp, accent.copy(alpha = if (ach.isUnlocked) 0.7f else 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("${ach.emoji} ${ach.title}", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                    Text(
                        text = if (ach.isUnlocked) "UNLOCKED ✓" else "${ach.progress}/${ach.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MistSilver)
                LinearProgressIndicator(
                    progress = { (ach.progress.toFloat() / ach.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    color = accent,
                    trackColor = Color(0xFF1A2342),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
                )
            }
        }
    }
}

@Composable
private fun SettingsSheetContent(
    settings: NinjaSettings,
    onUpdateSettings: (NinjaSettings) -> Unit,
) {
    Text("MIND NINJA SETTINGS", style = MaterialTheme.typography.titleLarge, color = PrismWhite)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E1630))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column {
            Text("Sound Effects & Musical Tones", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
            Text("Synthesized dojo audio, combo chimes & Sound Memory notes", style = MaterialTheme.typography.labelSmall, color = MistSilver)
        }
        Switch(
            checked = settings.soundEnabled,
            onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
            colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = settings.themePreset.primaryColor),
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E1630))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column {
            Text("Haptic Feedback", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
            Text("Tactile response during speed & reflex challenges", style = MaterialTheme.typography.labelSmall, color = MistSilver)
        }
        Switch(
            checked = settings.vibrationEnabled,
            onCheckedChange = { onUpdateSettings(settings.copy(vibrationEnabled = it)) },
            colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = settings.themePreset.primaryColor),
        )
    }
}
