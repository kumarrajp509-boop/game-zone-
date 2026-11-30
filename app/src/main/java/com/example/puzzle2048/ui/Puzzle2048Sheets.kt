package com.example.puzzle2048.ui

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzle2048.engine.Puzzle2048LevelCatalog
import com.example.puzzle2048.model.Achievement2048
import com.example.puzzle2048.model.DailyChallengeSpec2048
import com.example.puzzle2048.model.GameMode2048
import com.example.puzzle2048.model.LevelTier2048
import com.example.puzzle2048.model.Puzzle2048Settings
import com.example.puzzle2048.model.Puzzle2048Stats

enum class Puzzle2048SheetKind {
    NONE,
    MODES,
    DAILY,
    ACHIEVEMENTS,
    SETTINGS,
    HOW_TO_PLAY,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Puzzle2048SheetHost(
    sheetKind: Puzzle2048SheetKind,
    currentMode: GameMode2048,
    currentLevelNumber: Int?,
    settings: Puzzle2048Settings,
    stats: Puzzle2048Stats,
    achievements: List<Achievement2048>,
    todayDaily: DailyChallengeSpec2048?,
    onDismiss: () -> Unit,
    onSelectMode: (GameMode2048) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onStartDaily: () -> Unit,
    onUpdateSettings: ((Puzzle2048Settings) -> Puzzle2048Settings) -> Unit,
) {
    if (sheetKind == Puzzle2048SheetKind.NONE) return

    val palette = Puzzle2048Themes.palette(settings.isDarkMode)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBg,
        contentColor = palette.textPrimary,
    ) {
        when (sheetKind) {
            Puzzle2048SheetKind.MODES -> {
                ModesAndLevelsSheetContent(
                    palette = palette,
                    currentMode = currentMode,
                    currentLevelNumber = currentLevelNumber,
                    stats = stats,
                    onSelectMode = {
                        onSelectMode(it)
                        onDismiss()
                    },
                    onSelectLevel = {
                        onSelectLevel(it)
                        onDismiss()
                    },
                )
            }

            Puzzle2048SheetKind.DAILY -> {
                DailyChallengeSheetContent(
                    palette = palette,
                    todayDaily = todayDaily,
                    stats = stats,
                    onStartDaily = {
                        onStartDaily()
                        onDismiss()
                    },
                )
            }

            Puzzle2048SheetKind.ACHIEVEMENTS -> {
                AchievementsAndStatsSheetContent(
                    palette = palette,
                    stats = stats,
                    achievements = achievements,
                )
            }

            Puzzle2048SheetKind.SETTINGS -> {
                SettingsSheetContent(
                    palette = palette,
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                )
            }

            Puzzle2048SheetKind.HOW_TO_PLAY -> {
                HowToPlaySheetContent(
                    palette = palette,
                    onGotIt = onDismiss,
                )
            }

            Puzzle2048SheetKind.NONE -> Unit
        }
    }
}

@Composable
private fun ModesAndLevelsSheetContent(
    palette: Puzzle2048Palette,
    currentMode: GameMode2048,
    currentLevelNumber: Int?,
    stats: Puzzle2048Stats,
    onSelectMode: (GameMode2048) -> Unit,
    onSelectLevel: (Int) -> Unit,
) {
    var selectedTier by remember { mutableStateOf(LevelTier2048.BEGINNER) }
    val primaryModes = listOf(
        GameMode2048.CLASSIC,
        GameMode2048.MINI,
        GameMode2048.BIG,
        GameMode2048.TIME_ATTACK,
        GameMode2048.ENDLESS,
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text("GAME MODES", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
        Text(
            text = "Choose any playable board size or challenge ruleset",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
        )

        primaryModes.forEach { mode ->
            val selected = currentMode == mode
            val best = stats.bestFor(mode)
            Surface(
                onClick = { onSelectMode(mode) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) palette.accentCyan.copy(alpha = 0.16f) else palette.glassSurface,
                border = BorderStroke(1.2.dp, if (selected) palette.accentCyan else palette.glassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("puzzle_2048_mode_${mode.name.lowercase()}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.accentViolet.copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(mode.badge, style = MaterialTheme.typography.labelSmall, color = palette.accentViolet, fontWeight = FontWeight.Bold)
                            }
                            Text(mode.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BEST", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Text(best.toString(), style = MaterialTheme.typography.titleSmall, color = palette.accentGold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 100 Progressive Challenge Levels
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Text("100 CHALLENGE LEVELS", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text(
                    text = "Unlocked ${stats.highestUnlockedLevel}/100 • Cleared ${stats.completedLevels.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.accentCyan,
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(LevelTier2048.entries) { tier ->
                val isActive = selectedTier == tier
                val accent = Color(tier.accentHex)
                Surface(
                    onClick = { selectedTier = tier },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) accent.copy(alpha = 0.24f) else palette.glassSurface,
                    border = BorderStroke(1.2.dp, if (isActive) accent else palette.glassBorder),
                ) {
                    Text(
                        text = "${tier.title} (${tier.levelRange.first}–${tier.levelRange.last})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActive) accent else palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        val tierLevels = remember(selectedTier) { Puzzle2048LevelCatalog.levelsForTier(selectedTier) }
        val tierAccent = Color(selectedTier.accentHex)
        val rows = tierLevels.chunked(5)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowLevels ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rowLevels.forEach { lvl ->
                        val unlocked = lvl.levelNumber <= stats.highestUnlockedLevel
                        val completed = lvl.levelNumber in stats.completedLevels
                        val isPlaying = currentMode == GameMode2048.CHALLENGE && currentLevelNumber == lvl.levelNumber
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isPlaying -> tierAccent.copy(alpha = 0.35f)
                                        completed -> tierAccent.copy(alpha = 0.18f)
                                        unlocked -> palette.glassSurface
                                        else -> palette.emptySlotBg.copy(alpha = 0.55f)
                                    },
                                )
                                .border(
                                    width = if (isPlaying) 2.dp else 1.dp,
                                    color = when {
                                        isPlaying || completed -> tierAccent
                                        unlocked -> palette.glassBorder
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable(enabled = unlocked) { onSelectLevel(lvl.levelNumber) }
                                .padding(vertical = 6.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = palette.textSecondary.copy(alpha = 0.55f), modifier = Modifier.size(16.dp))
                                } else if (completed) {
                                    Icon(Icons.Filled.Star, contentDescription = "Completed", tint = palette.accentGold, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    text = lvl.levelNumber.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) palette.textPrimary else palette.textSecondary.copy(alpha = 0.55f),
                                )
                                Text(
                                    text = "${lvl.targetTile}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) tierAccent else palette.textSecondary.copy(alpha = 0.45f),
                                    fontSize = 9.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun DailyChallengeSheetContent(
    palette: Puzzle2048Palette,
    todayDaily: DailyChallengeSpec2048?,
    stats: Puzzle2048Stats,
    onStartDaily: () -> Unit,
) {
    val isDoneToday = todayDaily != null && todayDaily.dateKey in stats.completedDailyDates
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text("📅", fontSize = 38.sp)
        Text("DAILY CHALLENGE", style = MaterialTheme.typography.headlineSmall, color = palette.accentGold)
        if (todayDaily != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.glassSurface,
                border = BorderStroke(1.2.dp, palette.accentGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(todayDaily.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Text(todayDaily.dateKey, style = MaterialTheme.typography.labelMedium, color = palette.accentCyan)
                    }
                    Text(
                        text = "Objective: Create the ${todayDaily.targetTile} tile and score at least ${todayDaily.targetScore} points on today's seeded 4×4 board.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatChip(label = "STREAK", value = "${stats.dailyStreak} 🔥", palette = palette, modifier = Modifier.weight(1f))
                        StatChip(label = "CLEARED", value = "${stats.completedDailyDates.size}", palette = palette, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (isDoneToday) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                Text("Completed today! You can replay anytime.", style = MaterialTheme.typography.labelLarge, color = Color(0xFF10B981))
            }
        }

        Button(
            onClick = onStartDaily,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold, contentColor = Color(0xFF1E1302)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("puzzle_2048_start_daily_button"),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isDoneToday) "REPLAY TODAY'S CHALLENGE" else "PLAY TODAY'S CHALLENGE", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun AchievementsAndStatsSheetContent(
    palette: Puzzle2048Palette,
    stats: Puzzle2048Stats,
    achievements: List<Achievement2048>,
) {
    val unlockedCount = achievements.count { it.unlocked }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text("STATISTICS & AWARDS", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)

        // Personal Statistics 2x3 grid
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatChip(label = "BEST SCORE", value = stats.overallBestScore.toString(), palette = palette, modifier = Modifier.weight(1f))
            StatChip(label = "HIGHEST TILE", value = if (stats.highestTileEver > 0) stats.highestTileEver.toString() else "—", palette = palette, modifier = Modifier.weight(1f))
            StatChip(label = "2048 WINS", value = stats.totalWins2048.toString(), palette = palette, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatChip(label = "GAMES", value = stats.totalGamesPlayed.toString(), palette = palette, modifier = Modifier.weight(1f))
            StatChip(label = "TOTAL MOVES", value = stats.totalMoves.toString(), palette = palette, modifier = Modifier.weight(1f))
            StatChip(label = "LEVELS", value = "${stats.completedLevels.size}/100", palette = palette, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ACHIEVEMENTS ($unlockedCount / ${achievements.size})",
            style = MaterialTheme.typography.titleMedium,
            color = palette.accentGold,
        )

        achievements.forEach { ach ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (ach.unlocked) palette.accentGold.copy(alpha = 0.14f) else palette.glassSurface,
                border = BorderStroke(1.dp, if (ach.unlocked) palette.accentGold else palette.glassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Text(ach.iconEmoji, fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ach.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (ach.unlocked) palette.textPrimary else palette.textSecondary,
                        )
                        Text(ach.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Text(
                        text = if (ach.unlocked) "UNLOCKED" else "LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ach.unlocked) palette.accentGold else palette.textSecondary.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun SettingsSheetContent(
    palette: Puzzle2048Palette,
    settings: Puzzle2048Settings,
    onUpdateSettings: ((Puzzle2048Settings) -> Puzzle2048Settings) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text("2048 SETTINGS", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
        Text(
            text = "All preferences save automatically on your device.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
        )

        SettingToggleRow(
            icon = Icons.Filled.DarkMode,
            title = if (settings.isDarkMode) "Dark Mode" else "Light Mode",
            subtitle = "Switch between Neon Dark & Daylight Glass theme",
            checked = settings.isDarkMode,
            accent = palette.accentViolet,
            palette = palette,
            testTag = "puzzle_2048_setting_dark_mode",
            onCheckedChange = { checked -> onUpdateSettings { it.copy(isDarkMode = checked) } },
        )

        SettingToggleRow(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            title = "Sound Effects",
            subtitle = "Crisp swipe swoosh & harmonic merge chimes",
            checked = settings.soundEnabled,
            accent = palette.accentCyan,
            palette = palette,
            testTag = "puzzle_2048_setting_sound",
            onCheckedChange = { checked -> onUpdateSettings { it.copy(soundEnabled = checked) } },
        )

        SettingToggleRow(
            icon = Icons.Filled.MusicNote,
            title = "Background Music",
            subtitle = "Calm ambient synth pad (auto-pauses in background)",
            checked = settings.musicEnabled,
            accent = palette.accentGold,
            palette = palette,
            testTag = "puzzle_2048_setting_music",
            onCheckedChange = { checked -> onUpdateSettings { it.copy(musicEnabled = checked) } },
        )

        SettingToggleRow(
            icon = Icons.Filled.Vibration,
            title = "Vibration Feedback",
            subtitle = "Subtle tactile pulses on merges & milestones",
            checked = settings.vibrationEnabled,
            accent = palette.accentRose,
            palette = palette,
            testTag = "puzzle_2048_setting_vibration",
            onCheckedChange = { checked -> onUpdateSettings { it.copy(vibrationEnabled = checked) } },
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun HowToPlaySheetContent(
    palette: Puzzle2048Palette,
    onGotIt: () -> Unit,
) {
    val tips = listOf(
        "👆 Swipe Anywhere" to "Swipe Up, Down, Left, or Right on the board to slide every tile in that direction.",
        "✨ Merge Matching Numbers" to "When two tiles with the same number collide, they merge into their sum (2+2=4, 4+4=8 ... 1024+1024=2048!).",
        "👑 Reach 2048 & Keep Going" to "Forging the 2048 tile wins the game — choose Keep Going to chase 4096, 8192 and massive high scores.",
        "↩️ Strategic Free Undos" to "Every game gives you 3 free Undos to recover from a tricky swipe or rescue a tight board.",
        "🎯 6 Modes & 100 Levels" to "Play Classic (4×4), Mini (3×3), Big (5×5), Time Attack (2 min blitz), Endless, Daily Challenge, or 100 progressive Challenge Levels.",
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text("HOW TO PLAY 2048", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
        tips.forEach { (title, body) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.glassSurface,
                border = BorderStroke(1.dp, palette.glassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.accentCyan)
                    Text(body, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onGotIt,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF061320)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("GOT IT — LET'S PLAY!", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    palette: Puzzle2048Palette,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.glassSurface,
        border = BorderStroke(1.dp, palette.glassBorder),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    palette: Puzzle2048Palette,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.glassSurface,
        border = BorderStroke(1.dp, palette.glassBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accent,
                ),
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}
