package com.example.brickblast.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.brickblast.BrickBlastUiState
import com.example.brickblast.BrickSessionState
import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BRICK_GRID_ROWS
import com.example.brickblast.model.BrickAchievement
import com.example.brickblast.model.BrickArenaTheme
import com.example.brickblast.model.BrickBallSkin
import com.example.brickblast.model.BrickDifficulty
import com.example.brickblast.model.BrickGameMode
import com.example.brickblast.model.BrickPowerUp
import com.example.brickblast.model.BrickProfile
import com.example.brickblast.model.BrickSettings
import com.example.brickblast.model.BrickTier
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold
import kotlinx.coroutines.delay

enum class BrickSheetKind {
    NONE,
    SHOP,
    STATS,
    SETTINGS,
}

@Composable
fun BrickBlastHomeScreen(
    uiState: BrickBlastUiState,
    onBackToHub: () -> Unit,
    onSelectDifficulty: (BrickDifficulty) -> Unit,
    onStartLevel: (Int) -> Unit,
    onContinueLevel: () -> Unit,
    onStartMode: (BrickGameMode) -> Unit,
    onClaimDailyReward: () -> Unit,
    onOpenSheet: (BrickSheetKind) -> Unit,
    onClearToast: () -> Unit,
) {
    BackHandler(onBack = onBackToHub)

    val profile = uiState.profile
    val theme = uiState.settings.theme
    val diff = uiState.selectedDifficulty
    val tiersForDiff = BrickTier.entries.filter {
        it.startLevel >= diff.startLevel && it.endLevel <= diff.endLevel
    }

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2800L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom, SpaceBlack))),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Bar
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBackToHub,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("brick_home_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = PrismWhite)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("BRICK BLAST", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                            Text("ULTIMATE BRICK BREAKER", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { onOpenSheet(BrickSheetKind.SHOP) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("brick_open_shop_button"),
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = "Ball Collection & Themes", tint = Color(0xFFE040FB))
                        }
                        IconButton(
                            onClick = { onOpenSheet(BrickSheetKind.STATS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("brick_open_stats_button"),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Achievements & Hall of Fame", tint = VictoryGold)
                        }
                        IconButton(
                            onClick = { onOpenSheet(BrickSheetKind.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("brick_open_settings_button"),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = MistSilver)
                        }
                    }
                }
            }

            // Stats Strip: Coins, Stars, Best Score
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    BrickMetricChip("🪙 ${profile.coins}", "Coins", VictoryGold, Modifier.weight(1f))
                    BrickMetricChip("⭐ ${profile.totalStars}", "Stars", Color(0xFF00E5FF), Modifier.weight(1f))
                    BrickMetricChip("🏆 ${profile.bestScore}", "Best Score", Color(0xFFE040FB), Modifier.weight(1f))
                }
            }

            // Hero Launch Card (Play Now + Continue Game)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian.copy(alpha = 0.90f),
                    border = BorderStroke(1.6.dp, Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFE040FB), VictoryGold))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                Text(
                                    "${profile.currentTier.emoji} ${profile.currentTier.title.uppercase()} TIER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = profile.currentTier.accentColor,
                                )
                                Text(
                                    "Level ${profile.highestUnlockedLevel} of 500",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PrismWhite,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF10D978).copy(alpha = 0.18f))
                                    .border(1.dp, Color(0xFF10D978).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text("${profile.completedLevelsCount}/500 Cleared", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7B7))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onContinueLevel,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = SpaceBlack),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("brick_play_now_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (profile.highestUnlockedLevel > 1) "CONTINUE LV ${profile.highestUnlockedLevel}" else "PLAY NOW",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            OutlinedButton(
                                onClick = { onStartMode(BrickGameMode.DAILY_CHALLENGE) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.4.dp, Color(0xFF10D978)),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("brick_daily_challenge_button"),
                            ) {
                                Text("📅 DAILY", style = MaterialTheme.typography.labelLarge, color = Color(0xFF6EE7B7))
                            }
                        }
                    }
                }
            }

            // Daily Rewards Claim Banner
            item {
                Surface(
                    onClick = onClaimDailyReward,
                    shape = RoundedCornerShape(18.dp),
                    color = if (uiState.canClaimDailyReward) Color(0xFF2B1B4D) else GlassPanelSurface.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.2.dp,
                        if (uiState.canClaimDailyReward) VictoryGold else MistSilver.copy(alpha = 0.25f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp)
                        .testTag("brick_daily_reward_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (uiState.canClaimDailyReward) "🎁 Daily Reward Ready!" else "✅ Daily Reward Claimed",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (uiState.canClaimDailyReward) VictoryGold else PrismWhite,
                            )
                            Text(
                                "Streak: Day ${profile.dailyStreak} • Free Coins + Bonus Power-Ups",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSilver,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (uiState.canClaimDailyReward) VictoryGold else Color.White.copy(alpha = 0.1f))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                if (uiState.canClaimDailyReward) "CLAIM" else "DONE",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.canClaimDailyReward) SpaceBlack else MistSilver,
                            )
                        }
                    }
                }
            }

            // 10 Game Modes Strip
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Text("GAME MODES (10)", style = MaterialTheme.typography.labelMedium, color = MistSilver)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BrickGameMode.entries) { mode ->
                            Surface(
                                onClick = { onStartMode(mode) },
                                shape = RoundedCornerShape(16.dp),
                                color = DeepObsidian.copy(alpha = 0.9f),
                                border = BorderStroke(1.3.dp, mode.accentColor.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .width(138.dp)
                                    .testTag("brick_mode_${mode.name.lowercase()}"),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Text(mode.emoji, fontSize = 22.sp)
                                    Text(mode.shortTitle, style = MaterialTheme.typography.titleSmall, color = PrismWhite, maxLines = 1)
                                    Text(
                                        mode.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSilver,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Difficulty Mode Selector (Easy 1-150 / Moderate 151-350 / Hard 351-500)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Text("SELECT DIFFICULTY & 500 LEVELS", style = MaterialTheme.typography.labelMedium, color = MistSilver)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BrickDifficulty.entries.forEach { d ->
                            val selected = d == diff
                            Surface(
                                onClick = { onSelectDifficulty(d) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) d.accentColor.copy(alpha = 0.24f) else GlassPanelSurface.copy(alpha = 0.7f),
                                border = BorderStroke(1.5.dp, if (selected) d.accentColor else Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("brick_diff_${d.name.lowercase()}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                ) {
                                    Text(d.shortLabel, style = MaterialTheme.typography.labelLarge, color = if (selected) d.accentColor else PrismWhite)
                                    Text("Lv ${d.startLevel}–${d.endLevel}", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                                }
                            }
                        }
                    }
                    Text(diff.description, style = MaterialTheme.typography.bodySmall, color = diff.accentColor)
                }
            }

            // Tiered Level Grid (rows of 5 levels per item for ultra-smooth scrolling across 500 levels)
            tiersForDiff.forEach { tier ->
                item(key = "tier_header_${tier.name}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 580.dp)
                            .padding(top = 6.dp),
                    ) {
                        Text(
                            "${tier.emoji} ${tier.title} (Levels ${tier.startLevel}–${tier.endLevel})",
                            style = MaterialTheme.typography.titleSmall,
                            color = tier.accentColor,
                        )
                    }
                }

                val rowsOf5 = (tier.startLevel..tier.endLevel).chunked(5)
                items(items = rowsOf5, key = { "lvl_row_${it.first()}" }) { chunk ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 580.dp),
                    ) {
                        chunk.forEach { lvl ->
                            val record = profile.levelRecords[lvl]
                            val unlocked = lvl <= profile.highestUnlockedLevel || lvl == tier.startLevel
                            val isBoss = lvl % 25 == 0
                            BrickLevelTile(
                                level = lvl,
                                stars = record?.stars ?: 0,
                                unlocked = unlocked,
                                isBoss = isBoss,
                                accentColor = tier.accentColor,
                                onClick = { if (unlocked) onStartLevel(lvl) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(5 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        // Toast Banner
        uiState.toastMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepObsidian.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, VictoryGold),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                Text(msg, style = MaterialTheme.typography.labelLarge, color = PrismWhite, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }
    }
}

@Composable
private fun BrickLevelTile(
    level: Int,
    stars: Int,
    unlocked: Boolean,
    isBoss: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderCol = when {
        isBoss && unlocked -> VictoryGold
        stars > 0 -> accentColor
        unlocked -> Color.White.copy(alpha = 0.28f)
        else -> Color.White.copy(alpha = 0.08f)
    }
    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(14.dp),
        color = when {
            stars > 0 -> accentColor.copy(alpha = 0.22f)
            unlocked -> GlassPanelSurface.copy(alpha = 0.85f)
            else -> DeepObsidian.copy(alpha = 0.50f)
        },
        border = BorderStroke(if (isBoss) 1.6.dp else 1.dp, borderCol),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .testTag("brick_level_tile_$level"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
        ) {
            if (!unlocked) {
                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MistSilver.copy(alpha = 0.45f), modifier = Modifier.size(16.dp))
                Text("$level", style = MaterialTheme.typography.labelSmall, color = MistSilver.copy(alpha = 0.45f))
            } else {
                Text(
                    if (isBoss) "👑 $level" else "$level",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isBoss) VictoryGold else PrismWhite,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (s in 1..3) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (s <= stars) VictoryGold else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrickMetricChip(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepObsidian.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, color = accent, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver, maxLines = 1)
        }
    }
}

@Composable
fun BrickBlastPlayScreen(
    session: BrickSessionState,
    profile: BrickProfile,
    settings: BrickSettings,
    toastMessage: String?,
    onAimUpdate: (Float, Float) -> Unit,
    onAimCancel: () -> Unit,
    onReleaseShoot: () -> Unit,
    onToggleFastForward: () -> Unit,
    onRecallAllBalls: () -> Unit,
    onActivatePowerUp: (BrickPowerUp) -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearToast: () -> Unit,
) {
    BackHandler {
        if (session.isVictory || session.isGameOver) {
            onExitToHome()
        } else {
            onTogglePause(!session.isPaused)
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400L)
            onClearToast()
        }
    }

    val theme = settings.theme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom, SpaceBlack))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            // Top HUD
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                IconButton(
                    onClick = { onTogglePause(true) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("brick_play_pause_button"),
                ) {
                    Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = PrismWhite)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        session.spec.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("SCORE ${session.score}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        Text("🪙 ${profile.coins + session.coinsEarned}", style = MaterialTheme.typography.labelMedium, color = VictoryGold)
                        session.timeLeftSeconds?.let { sec ->
                            Text("⏱️ ${sec}s", style = MaterialTheme.typography.labelMedium, color = if (sec <= 15) Color(0xFFFF3B5C) else Color(0xFFFFD54F))
                        }
                        session.spec.shotLimit?.let { lim ->
                            Text("🎯 ${session.shotsTaken}/$lim", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFD54F))
                        }
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("brick_play_settings_button"),
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = MistSilver)
                }
            }

            // 3-Star Progress Bar
            LinearProgressIndicator(
                progress = { session.clearProgress },
                color = VictoryGold,
                trackColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            // Active Buffs Indicator Row
            val activeBuffs = buildList {
                if (session.fireBallActive) add("🔥 Fire 2×")
                if (session.megaBallActive) add("🟣 Mega 3×")
                if (session.doubleDamageActive) add("⚔️ 2× Dmg")
                if (session.slowMotionActive) add("🐢 Slow")
                if (session.extraLifeArmed) add("❤️ Shield")
            }
            if (activeBuffs.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    activeBuffs.forEach { buff ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE040FB).copy(alpha = 0.25f))
                                .border(1.dp, Color(0xFFE040FB), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(buff, style = MaterialTheme.typography.labelSmall, color = PrismWhite)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main 60 FPS Playfield Canvas
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(BRICK_GRID_COLS.toFloat() / BRICK_GRID_ROWS.toFloat(), matchHeightConstraintsFirst = true),
                ) {
                    BrickBlastPlayfieldCanvas(
                        session = session,
                        settings = settings,
                        onAimUpdate = onAimUpdate,
                        onAimCancel = onAimCancel,
                        onReleaseShoot = onReleaseShoot,
                    )

                    // Floating power-up / combo banner inside playfield
                    session.bannerMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpaceBlack.copy(alpha = 0.85f),
                            border = BorderStroke(1.2.dp, NeonCyan),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp),
                        ) {
                            Text(
                                msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = PrismWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action Row: Fast-Forward + Recall Balls when shooting, or Aim Tip when idle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(48.dp),
            ) {
                if (session.isShooting) {
                    Button(
                        onClick = onToggleFastForward,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (session.fastForwardMultiplier > 1.2f) Color(0xFFE040FB) else GlassPanelSurface,
                            contentColor = PrismWhite,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("brick_fast_forward_button"),
                    ) {
                        Icon(Icons.Filled.FastForward, contentDescription = "Fast Forward", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${session.fastForwardMultiplier.toInt().coerceAtLeast(1)}× SPEED",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onRecallAllBalls,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = SpaceBlack),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("brick_recall_balls_button"),
                    ) {
                        Icon(Icons.Filled.KeyboardDoubleArrowDown, contentDescription = "Recall Balls", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("RECALL BALLS", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Text(
                        "Drag anywhere to aim • Release to launch ×${session.ballCount} balls",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistSilver,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 10 Power-Ups Booster Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                items(BrickPowerUp.entries) { pu ->
                    val owned = profile.powerUpInventory[pu] ?: 0
                    val accent = Color(pu.accentHex)
                    Surface(
                        onClick = { onActivatePowerUp(pu) },
                        shape = RoundedCornerShape(14.dp),
                        color = DeepObsidian.copy(alpha = 0.92f),
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 68.dp, minHeight = 56.dp)
                            .testTag("brick_booster_${pu.name.lowercase()}"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(pu.emoji, fontSize = 18.sp)
                            Text(pu.shortTitle, style = MaterialTheme.typography.labelSmall, color = PrismWhite, maxLines = 1)
                            Text(
                                if (owned > 0) "×$owned" else "${pu.coinCost}🪙",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (owned > 0) Color(0xFF6EE7B7) else VictoryGold,
                            )
                        }
                    }
                }
            }
        }

        // Toast inside Play Screen
        toastMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepObsidian.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, VictoryGold),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp),
            ) {
                Text(msg, style = MaterialTheme.typography.labelMedium, color = PrismWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }

        // Pause Overlay
        if (session.isPaused && !session.isVictory && !session.isGameOver) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.78f))
                    .clickable(enabled = false) {},
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.6.dp, NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .widthIn(max = 380.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text("GAME PAUSED", style = MaterialTheme.typography.headlineSmall, color = PrismWhite)
                        Text(session.spec.title, style = MaterialTheme.typography.bodyMedium, color = MistSilver)
                        Button(
                            onClick = { onTogglePause(false) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("brick_resume_button"),
                        ) {
                            Text("RESUME", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onRestart,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RESTART LEVEL", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onExitToHome,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("BACK TO HOME", style = MaterialTheme.typography.labelLarge, color = MistSilver)
                        }
                    }
                }
            }
        }

        // Result Screen Overlay (Victory OR Game Over with all required stats!)
        if (session.isVictory || session.isGameOver) {
            BrickResultOverlay(
                session = session,
                bestScore = profile.bestScore,
                onNextLevel = onNextLevel,
                onReplay = onRestart,
                onExitHome = onExitToHome,
            )
        }
    }
}

@Composable
private fun BrickResultOverlay(
    session: BrickSessionState,
    bestScore: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onExitHome: () -> Unit,
) {
    val isWin = session.isVictory
    val accent = if (isWin) VictoryGold else Color(0xFFFF3B5C)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack.copy(alpha = 0.84f))
            .clickable(enabled = false) {},
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DeepObsidian,
            border = BorderStroke(2.dp, Brush.linearGradient(listOf(accent, NeonPurple, NeonCyan))),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 420.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
            ) {
                Text(
                    if (isWin) "LEVEL COMPLETED!" else "STAGE FAILED",
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                )
                Text(
                    session.failReason ?: session.spec.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSilver,
                    textAlign = TextAlign.Center,
                )

                // Stars Earned (1-3)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (s in 1..3) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Star $s",
                            tint = if (isWin && s <= session.starsEarned) VictoryGold else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }

                // Detailed Stats Grid
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GlassPanelSurface.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        BrickStatRow("Total Score", "${session.score}", NeonCyan)
                        BrickStatRow("Best Score", "$bestScore", Color(0xFFE040FB))
                        BrickStatRow("Total Bricks Destroyed", "${session.bricksDestroyed}", Color(0xFF10D978))
                        BrickStatRow("Total Balls Used", "${session.totalBallsUsed}", PrismWhite)
                        BrickStatRow("Coins Earned", "+${session.coinsEarned} 🪙", VictoryGold)
                        BrickStatRow("Stars Earned", "${session.starsEarned} / 3 ⭐", VictoryGold)
                    }
                }

                if (isWin) {
                    Button(
                        onClick = onNextLevel,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10D978), contentColor = SpaceBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("brick_result_next_level_button"),
                    ) {
                        Text("NEXT LEVEL", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onReplay,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("brick_result_replay_button"),
                    ) {
                        Text("REPLAY", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    }
                    OutlinedButton(
                        onClick = onExitHome,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("brick_result_home_button"),
                    ) {
                        Text("HOME", style = MaterialTheme.typography.labelLarge, color = MistSilver)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrickStatRow(label: String, value: String, valueColor: Color) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MistSilver)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrickBlastSheetHost(
    sheetKind: BrickSheetKind,
    profile: BrickProfile,
    settings: BrickSettings,
    achievements: List<BrickAchievement>,
    onDismiss: () -> Unit,
    onSelectOrBuySkin: (BrickBallSkin) -> Unit,
    onSelectOrBuyTheme: (BrickArenaTheme) -> Unit,
    onUpdateSettings: (BrickSettings) -> Unit,
) {
    if (sheetKind == BrickSheetKind.NONE) return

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
            when (sheetKind) {
                BrickSheetKind.SHOP -> {
                    Text("BALL COLLECTION & ARENA THEMES", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                    Text("Balance: ${profile.coins} 🪙", style = MaterialTheme.typography.labelLarge, color = VictoryGold)

                    Text("BALL SKINS (6)", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    BrickBallSkin.entries.forEach { skin ->
                        val owned = skin.id in profile.unlockedSkinIds
                        val equipped = settings.selectedBallSkinId == skin.id
                        Surface(
                            onClick = { onSelectOrBuySkin(skin) },
                            shape = RoundedCornerShape(14.dp),
                            color = GlassPanelSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.3.dp, if (equipped) NeonCyan else skin.trailColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(skin.coreColor)
                                            .border(4.dp, skin.trailColor, CircleShape),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(skin.title, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                                }
                                Text(
                                    when {
                                        equipped -> "EQUIPPED"
                                        owned -> "SELECT"
                                        else -> "${skin.coinCost} 🪙"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (equipped) NeonCyan else VictoryGold,
                                )
                            }
                        }
                    }

                    Text("ARENA THEMES (4)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE040FB))
                    BrickArenaTheme.entries.forEach { t ->
                        val owned = t.id in profile.unlockedThemeIds
                        val equipped = settings.selectedThemeId == t.id
                        Surface(
                            onClick = { onSelectOrBuyTheme(t) },
                            shape = RoundedCornerShape(14.dp),
                            color = GlassPanelSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.3.dp, if (equipped) t.borderColor else Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Brush.linearGradient(listOf(t.bgTop, t.boardColor)))
                                            .border(2.dp, t.borderColor, RoundedCornerShape(8.dp)),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(t.title, style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                                }
                                Text(
                                    when {
                                        equipped -> "ACTIVE"
                                        owned -> "SELECT"
                                        else -> "${t.coinCost} 🪙"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (equipped) t.borderColor else VictoryGold,
                                )
                            }
                        }
                    }
                }

                BrickSheetKind.STATS -> {
                    Text("ACHIEVEMENTS & HALL OF FAME", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                    Text(
                        "Bricks Shattered: ${profile.totalBricksDestroyed} • Bosses Defeated: ${profile.bossesDefeated}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                    )

                    Text("ACHIEVEMENTS (${achievements.count { it.isUnlocked }}/${achievements.size})", style = MaterialTheme.typography.labelMedium, color = VictoryGold)
                    achievements.forEach { ach ->
                        val pct = (ach.progress.toFloat() / ach.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GlassPanelSurface.copy(alpha = if (ach.isUnlocked) 0.9f else 0.55f),
                            border = BorderStroke(1.dp, if (ach.isUnlocked) VictoryGold else Color.White.copy(alpha = 0.12f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("${ach.emoji} ${ach.title}", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                                    Text(
                                        "${ach.progress.coerceAtMost(ach.target)}/${ach.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ach.isUnlocked) VictoryGold else MistSilver,
                                    )
                                }
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MistSilver)
                                LinearProgressIndicator(
                                    progress = { pct },
                                    color = if (ach.isUnlocked) VictoryGold else NeonCyan,
                                    trackColor = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    }

                    if (profile.highScores.isNotEmpty()) {
                        Text("LOCAL HALL OF FAME", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE040FB))
                        profile.highScores.take(10).forEachIndexed { idx, run ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GlassPanelSurface.copy(alpha = 0.65f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text("#${idx + 1} ${run.label}", style = MaterialTheme.typography.bodyMedium, color = PrismWhite)
                                Text("${run.score} pts", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
                            }
                        }
                    }
                }

                BrickSheetKind.SETTINGS -> {
                    Text("BRICK BLAST SETTINGS", style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text("Sound Effects", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                            Text("Crisp bounce chimes, explosions & lasers", style = MaterialTheme.typography.bodySmall, color = MistSilver)
                        }
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = NeonCyan),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text("Vibration Feedback", style = MaterialTheme.typography.titleSmall, color = PrismWhite)
                            Text("Haptic punch on bombs, lasers & victories", style = MaterialTheme.typography.bodySmall, color = MistSilver)
                        }
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { onUpdateSettings(settings.copy(vibrationEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = SpaceBlack, checkedTrackColor = NeonCyan),
                        )
                    }
                }

                BrickSheetKind.NONE -> Unit
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
