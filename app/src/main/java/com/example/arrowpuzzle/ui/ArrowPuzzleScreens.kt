package com.example.arrowpuzzle.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arrowpuzzle.ArrowHomeTab
import com.example.arrowpuzzle.ArrowPuzzleUiState
import com.example.arrowpuzzle.ArrowSessionState
import com.example.arrowpuzzle.engine.ArrowPuzzleGenerator
import com.example.arrowpuzzle.model.ArrowAchievement
import com.example.arrowpuzzle.model.ArrowAnimal
import com.example.arrowpuzzle.model.ArrowBoardTheme
import com.example.arrowpuzzle.model.ArrowDifficulty
import com.example.arrowpuzzle.model.ArrowProgressProfile
import com.example.arrowpuzzle.model.ArrowSettings
import com.example.arrowpuzzle.model.ArrowStyle
import com.example.arrowpuzzle.model.ArrowTier

enum class ArrowSheetKind {
    NONE,
    SETTINGS,
    ACHIEVEMENTS,
}

// ==================== 500-LEVEL MAP, ANIMAL GALLERY & STYLES HOME ====================

@Composable
fun ArrowPuzzleHomeScreen(
    uiState: ArrowPuzzleUiState,
    onBackToHub: () -> Unit,
    onSelectTab: (ArrowHomeTab) -> Unit,
    onStartLevel: (Int) -> Unit,
    onContinueUnlocked: () -> Unit,
    onStartDaily: () -> Unit,
    onStartRandom: (ArrowDifficulty) -> Unit,
    onStartAnimal: (ArrowAnimal, ArrowDifficulty) -> Unit,
    onStartStyle: (ArrowStyle, ArrowDifficulty) -> Unit,
    onOpenSheet: (ArrowSheetKind) -> Unit,
) {
    BackHandler { onBackToHub() }

    val theme = uiState.settings.boardTheme
    val profile = uiState.profile
    val ink = theme.inkPrimary
    val subInk = if (theme.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val cardBg = if (theme.isDark) Color(0xFF111936) else Color.White
    val cardBorder = if (theme.isDark) Color(0xFF233058) else Color(0xFFE2E8F0)

    var customDifficulty by remember { mutableStateOf(ArrowDifficulty.MODERATE) }

    val levelRowsForTab = remember(uiState.selectedTab) {
        val range = when (uiState.selectedTab) {
            ArrowHomeTab.EASY -> 1..150
            ArrowHomeTab.MODERATE -> 151..350
            ArrowHomeTab.HARD -> 351..500
            else -> IntRange.EMPTY
        }
        val tiersInTab = ArrowTier.entries.filter { it.endLevel >= range.first && it.startLevel <= range.last }
        buildList<Any> {
            tiersInTab.forEach { tier ->
                val s = maxOf(tier.startLevel, range.first)
                val e = minOf(tier.endLevel, range.last)
                if (s <= e) {
                    add(tier)
                    (s..e).chunked(5).forEach { row -> add(row) }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.screenTop, theme.screenBottom))),
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Bar
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBackToHub,
                            modifier = Modifier.size(48.dp).testTag("arrow_back_to_hub"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = ink)
                        }
                        Column {
                            Text("ARROW PUZZLE", style = MaterialTheme.typography.titleLarge, color = ink, fontWeight = FontWeight.Bold)
                            Text("TAP AWAY MASTER • 500 LEVELS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4F46E5))
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { onOpenSheet(ArrowSheetKind.ACHIEVEMENTS) },
                            modifier = Modifier.size(48.dp).testTag("arrow_achievements_btn"),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Achievements", tint = Color(0xFFF59E0B))
                        }
                        IconButton(
                            onClick = { onOpenSheet(ArrowSheetKind.SETTINGS) },
                            modifier = Modifier.size(48.dp).testTag("arrow_settings_btn"),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = subInk)
                        }
                    }
                }
            }

            // Hero Progression Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.2.dp, cardBorder),
                    shadowElevation = if (theme.isDark) 0.dp else 4.dp,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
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
                                    text = "${profile.currentTier.badgeEmoji} ${profile.currentTier.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = profile.currentTier.accentColor,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${profile.completedCount}/500 Levels (${profile.completionPercent}%) • ${profile.totalStars} ⭐",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subInk,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatPill("${profile.coins} 🪙", Color(0xFFF59E0B))
                                StatPill("${profile.hintsAvailable} 💡", Color(0xFF3B82F6))
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (profile.completedCount / 500f).coerceIn(0f, 1f) },
                            color = Color(0xFF4F46E5),
                            trackColor = if (theme.isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                        )

                        Button(
                            onClick = onContinueUnlocked,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5), contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("arrow_continue_level_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PLAY LEVEL ${profile.highestUnlockedLevel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = onStartDaily,
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color(0xFF10B981)),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("arrow_daily_btn"),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                ) {
                                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("DAILY SPECIAL", style = MaterialTheme.typography.labelMedium, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                onClick = { onStartRandom(customDifficulty) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF7C3AED).copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("arrow_random_btn"),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                ) {
                                    Icon(Icons.Filled.Shuffle, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("RANDOM PUZZLE", style = MaterialTheme.typography.labelMedium, color = Color(0xFF7C3AED), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 5 Section Tabs (Easy / Moderate / Hard / 30 Animals / 17 Styles)
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    val tabs = listOf(
                        Triple(ArrowHomeTab.EASY, "Easy (1–150)", ArrowDifficulty.EASY.accentColor),
                        Triple(ArrowHomeTab.MODERATE, "Moderate (151–350)", ArrowDifficulty.MODERATE.accentColor),
                        Triple(ArrowHomeTab.HARD, "Hard (351–500)", ArrowDifficulty.HARD.accentColor),
                        Triple(ArrowHomeTab.ANIMALS, "🦁 Animals (30)", Color(0xFFD97706)),
                        Triple(ArrowHomeTab.STYLES, "✨ Styles (17)", Color(0xFF7C3AED)),
                    )
                    tabs.forEach { (tab, label, accent) ->
                        val selected = uiState.selectedTab == tab
                        Surface(
                            onClick = { onSelectTab(tab) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent else cardBg,
                            border = BorderStroke(1.2.dp, if (selected) accent else cardBorder),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("arrow_tab_${tab.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else ink,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content: 500-Level Map OR 30 Animals Gallery OR 17 Puzzle Styles
            when (uiState.selectedTab) {
                ArrowHomeTab.EASY, ArrowHomeTab.MODERATE, ArrowHomeTab.HARD -> {
                    val diff = when (uiState.selectedTab) {
                        ArrowHomeTab.EASY -> ArrowDifficulty.EASY
                        ArrowHomeTab.MODERATE -> ArrowDifficulty.MODERATE
                        else -> ArrowDifficulty.HARD
                    }
                    item {
                        Text(
                            text = "${diff.title}: ${diff.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = subInk,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                        )
                    }

                    items(levelRowsForTab) { entry ->
                        when (entry) {
                            is ArrowTier -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 600.dp)
                                        .padding(top = 6.dp),
                                ) {
                                    Text(
                                        text = "${entry.badgeEmoji} ${entry.title} (Lv ${entry.startLevel}–${entry.endLevel})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = entry.accentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            is List<*> -> {
                                @Suppress("UNCHECKED_CAST")
                                val levels = entry as List<Int>
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                                ) {
                                    levels.forEach { lvl ->
                                        val unlocked = lvl <= profile.highestUnlockedLevel
                                        val record = profile.levelRecords[lvl]
                                        val spec = remember(lvl) { ArrowPuzzleGenerator.specForLevel(lvl) }
                                        LevelMapNode(
                                            levelNumber = lvl,
                                            badge = spec.animal?.emoji ?: if (spec.style == ArrowStyle.BOSS_PUZZLE) "👑" else null,
                                            unlocked = unlocked,
                                            isCurrent = lvl == profile.highestUnlockedLevel,
                                            stars = record?.stars ?: 0,
                                            accent = diff.accentColor,
                                            cardBg = cardBg,
                                            cardBorder = cardBorder,
                                            ink = ink,
                                            onClick = { if (unlocked) onStartLevel(lvl) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(5 - levels.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                ArrowHomeTab.ANIMALS -> {
                    item {
                        DifficultyMiniPicker(
                            selected = customDifficulty,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            ink = ink,
                            onSelect = { customDifficulty = it },
                        )
                    }
                    item {
                        Text(
                            text = "30 Animal Silhouettes (${profile.animalsCompleted.size}/30 Solved) — Tap any animal to play immediately!",
                            style = MaterialTheme.typography.bodySmall,
                            color = subInk,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                        )
                    }
                    items(ArrowAnimal.entries.chunked(2)) { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                        ) {
                            pair.forEach { animal ->
                                val solved = animal.name in profile.animalsCompleted
                                Surface(
                                    onClick = { onStartAnimal(animal, customDifficulty) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.3.dp, if (solved) Color(0xFF10B981) else animal.primaryColor.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 96.dp)
                                        .testTag("arrow_animal_${animal.name.lowercase()}"),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(12.dp),
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(animal.emoji, fontSize = 26.sp)
                                            if (solved) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = "Solved", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Text(animal.displayName, style = MaterialTheme.typography.titleSmall, color = ink, fontWeight = FontWeight.Bold)
                                        Text(animal.fact, style = MaterialTheme.typography.labelSmall, color = subInk, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                ArrowHomeTab.STYLES -> {
                    item {
                        DifficultyMiniPicker(
                            selected = customDifficulty,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            ink = ink,
                            onSelect = { customDifficulty = it },
                        )
                    }
                    items(ArrowStyle.entries.chunked(2)) { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                        ) {
                            pair.forEach { style ->
                                Surface(
                                    onClick = { onStartStyle(style, customDifficulty) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.2.dp, Color(0xFF7C3AED).copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 82.dp)
                                        .testTag("arrow_style_${style.name.lowercase()}"),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(12.dp),
                                    ) {
                                        Text(style.badge, fontSize = 22.sp)
                                        Text(style.title, style = MaterialTheme.typography.labelLarge, color = ink, fontWeight = FontWeight.Bold, maxLines = 2)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun StatPill(text: String, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DifficultyMiniPicker(
    selected: ArrowDifficulty,
    cardBg: Color,
    cardBorder: Color,
    ink: Color,
    onSelect: (ArrowDifficulty) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
    ) {
        ArrowDifficulty.entries.forEach { diff ->
            val active = selected == diff
            Surface(
                onClick = { onSelect(diff) },
                shape = RoundedCornerShape(12.dp),
                color = if (active) diff.accentColor else cardBg,
                border = BorderStroke(1.dp, if (active) diff.accentColor else cardBorder),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(diff.shortLabel, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else ink, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LevelMapNode(
    levelNumber: Int,
    badge: String?,
    unlocked: Boolean,
    isCurrent: Boolean,
    stars: Int,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    ink: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(14.dp),
        color = when {
            isCurrent -> accent
            stars > 0 -> accent.copy(alpha = 0.15f)
            unlocked -> cardBg
            else -> cardBg.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = when {
                isCurrent -> Color(0xFFF59E0B)
                stars > 0 -> accent
                else -> cardBorder
            },
        ),
        modifier = modifier
            .height(64.dp)
            .testTag("arrow_level_node_$levelNumber"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(2.dp),
        ) {
            if (!unlocked) {
                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = ink.copy(alpha = 0.35f), modifier = Modifier.size(16.dp))
                Text("$levelNumber", style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.4f))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$levelNumber",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCurrent) Color.White else ink,
                        fontWeight = FontWeight.Bold,
                    )
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(badge, fontSize = 11.sp)
                    }
                }
                if (stars > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        repeat(3) { idx ->
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (idx < stars) Color(0xFFF59E0B) else ink.copy(alpha = 0.18f),
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== PLAY SCREEN (TOP / CENTER / BOTTOM) ====================

@Composable
fun ArrowPuzzlePlayScreen(
    session: ArrowSessionState,
    profile: ArrowProgressProfile,
    settings: ArrowSettings,
    toastMessage: String?,
    onBackToMap: () -> Unit,
    onArrowTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onNextLevel: () -> Unit,
    onSkipLevel: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearToast: () -> Unit,
) {
    BackHandler { onTogglePause(!session.isPaused) }

    val theme = settings.boardTheme
    val ink = theme.inkPrimary
    val subInk = if (theme.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val cardBg = if (theme.isDark) Color(0xFF111936) else Color.White
    val spec = session.board.spec

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.screenTop, theme.screenBottom))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
            ) {
                // ===== TOP HUD =====
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBackToMap,
                        modifier = Modifier.size(48.dp).testTag("arrow_play_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Levels", tint = ink)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        val title = when {
                            spec.levelNumber > 0 -> "Level ${spec.levelNumber}"
                            spec.levelNumber == 0 -> "Daily Special"
                            else -> spec.shapeLabel
                        }
                        Text(title, style = MaterialTheme.typography.titleLarge, color = ink, fontWeight = FontWeight.Bold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(spec.difficulty.accentColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(spec.difficulty.shortLabel, style = MaterialTheme.typography.labelSmall, color = spec.difficulty.accentColor, fontWeight = FontWeight.Bold)
                            }
                            Text(spec.shapeLabel, style = MaterialTheme.typography.labelSmall, color = subInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatPill("${profile.hintsAvailable} 💡", Color(0xFF3B82F6))
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.size(48.dp).testTag("arrow_play_settings"),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = subInk)
                        }
                    }
                }

                // Hearts + Progress + Timer Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Hearts (just like Screenshot 3!)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(spec.maxMistakes) { idx ->
                            val full = idx < session.heartsLeft
                            Icon(
                                imageVector = if (full) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (full) Color(0xFFEF4444) else subInk.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Text(
                        text = "${session.clearedArrows}/${session.totalArrows} Arrows",
                        style = MaterialTheme.typography.labelMedium,
                        color = ink,
                        fontWeight = FontWeight.SemiBold,
                    )

                    if (session.timeLeftSeconds != null) {
                        Text(
                            text = "⏱ ${session.timeLeftSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (session.timeLeftSeconds <= 15) Color(0xFFEF4444) else Color(0xFF4F46E5),
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text(
                            text = "${session.elapsedSeconds}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = subInk,
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { session.progressFraction },
                    color = spec.difficulty.accentColor,
                    trackColor = if (theme.isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(7.dp)),
                )

                // Special Mode Banner (Reverse Direction / Hidden Shape / Toast)
                if (spec.isReverseMode) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF7C3AED).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "⟲ REVERSE DIRECTION MODE: Arrows slide out from their RINGED TAIL!",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7C3AED),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                        )
                    }
                } else if (toastMessage != null) {
                    Surface(
                        onClick = onClearToast,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = toastMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = ink,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                        )
                    }
                }

                // ===== CENTER LARGE PUZZLE BOARD =====
                ArrowBoardCanvas(
                    session = session,
                    theme = theme,
                    onArrowTap = onArrowTap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )

                // ===== BOTTOM DOCK: Undo, Hint, Restart, Pause =====
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                ) {
                    BottomControlBtn(
                        label = "Undo",
                        icon = Icons.AutoMirrored.Filled.Undo,
                        enabled = session.undoStack.isNotEmpty(),
                        accent = Color(0xFF3B82F6),
                        cardBg = cardBg,
                        ink = ink,
                        tag = "arrow_undo_btn",
                        onClick = onUndo,
                        modifier = Modifier.weight(1f),
                    )
                    BottomControlBtn(
                        label = "Hint",
                        icon = Icons.Filled.Lightbulb,
                        enabled = true,
                        accent = Color(0xFFF59E0B),
                        cardBg = cardBg,
                        ink = ink,
                        tag = "arrow_hint_btn",
                        onClick = onHint,
                        modifier = Modifier.weight(1f),
                    )
                    BottomControlBtn(
                        label = "Restart",
                        icon = Icons.Filled.Refresh,
                        enabled = true,
                        accent = Color(0xFF10B981),
                        cardBg = cardBg,
                        ink = ink,
                        tag = "arrow_restart_btn",
                        onClick = onRestart,
                        modifier = Modifier.weight(1f),
                    )
                    BottomControlBtn(
                        label = "Pause",
                        icon = Icons.Filled.Pause,
                        enabled = true,
                        accent = Color(0xFF7C3AED),
                        cardBg = cardBg,
                        ink = ink,
                        tag = "arrow_pause_btn",
                        onClick = { onTogglePause(true) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // ===== VICTORY & ANIMAL REVEAL OVERLAY =====
        if (session.isCompleted) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.78f))
                    .padding(22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = cardBg,
                    border = BorderStroke(2.dp, Color(0xFFF59E0B)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text(
                            text = if (spec.animal != null) "${spec.animal.emoji} ${spec.animal.displayName.uppercase()} REVEALED!" else "LEVEL CLEARED!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFF4F46E5),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )

                        // Animated Animal / Shape Silhouette Reveal
                        AnimalVictoryRevealCanvas(
                            board = session.board,
                            modifier = Modifier.size(164.dp),
                        )

                        // 3-Star Rating
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx < session.starsEarned) Color(0xFFF59E0B) else subInk.copy(alpha = 0.25f),
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }

                        if (spec.animal != null) {
                            Text(
                                text = spec.animal.fact,
                                style = MaterialTheme.typography.bodySmall,
                                color = subInk,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            VictoryMiniStat("SCORE", "+${session.scoreEarned}", Color(0xFF4F46E5))
                            VictoryMiniStat("COINS", "+${session.coinsEarned} 🪙", Color(0xFFF59E0B))
                            VictoryMiniStat("TIME", "${session.elapsedSeconds}s", Color(0xFF10B981))
                        }

                        Button(
                            onClick = onNextLevel,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5), contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("arrow_next_level_btn"),
                        ) {
                            Text(
                                text = if (spec.levelNumber in 1..499) "NEXT LEVEL (${spec.levelNumber + 1})" else "PLAY ANOTHER",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = onRestart,
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color(0xFF10B981)),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("REPLAY", style = MaterialTheme.typography.labelLarge, color = Color(0xFF059669))
                                }
                            }
                            Surface(
                                onClick = onBackToMap,
                                shape = RoundedCornerShape(14.dp),
                                color = subInk.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, subInk.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("500 MAP", style = MaterialTheme.typography.labelLarge, color = ink)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== OUT OF HEARTS / TIME UP OVERLAY =====
        if (session.isFailed) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.78f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.8.dp, Color(0xFFEF4444)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 390.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text("PUZZLE BLOCKED!", style = MaterialTheme.typography.headlineSmall, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                        Text(session.failReason ?: "Try clearing the outer arrows first!", style = MaterialTheme.typography.bodyMedium, color = subInk, textAlign = TextAlign.Center)
                        Button(
                            onClick = onRestart,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5), contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("arrow_retry_btn"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RETRY LEVEL", style = MaterialTheme.typography.labelLarge)
                        }
                        if (spec.levelNumber in 1..499) {
                            Surface(
                                onClick = onSkipLevel,
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(10.dp),
                                ) {
                                    Icon(Icons.Filled.SkipNext, contentDescription = null, tint = Color(0xFFD97706))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SKIP LEVEL (60 🪙)", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD97706))
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== PAUSE OVERLAY =====
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.76f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.6.dp, Color(0xFF4F46E5)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 390.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text("GAME PAUSED", style = MaterialTheme.typography.headlineSmall, color = ink, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { onTogglePause(false) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5), contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("arrow_resume_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RESUME", style = MaterialTheme.typography.labelLarge)
                        }
                        Surface(
                            onClick = onRestart,
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("RESTART LEVEL", style = MaterialTheme.typography.labelLarge, color = Color(0xFF059669))
                            }
                        }
                        if (spec.levelNumber in 1..499) {
                            Surface(
                                onClick = onSkipLevel,
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("SKIP LEVEL (60 🪙)", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD97706))
                                }
                            }
                        }
                        Surface(
                            onClick = onBackToMap,
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("EXIT TO LEVEL MAP", style = MaterialTheme.typography.labelLarge, color = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomControlBtn(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    accent: Color,
    cardBg: Color,
    ink: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) cardBg else cardBg.copy(alpha = 0.5f),
        border = BorderStroke(1.2.dp, if (enabled) accent.copy(alpha = 0.55f) else ink.copy(alpha = 0.12f)),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .testTag(tag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = if (enabled) accent else ink.copy(alpha = 0.3f), modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) ink else ink.copy(alpha = 0.35f))
        }
    }
}

@Composable
private fun VictoryMiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
    }
}

// ==================== SETTINGS & ACHIEVEMENTS SHEETS ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArrowSheetHost(
    sheetKind: ArrowSheetKind,
    profile: ArrowProgressProfile,
    settings: ArrowSettings,
    achievements: List<ArrowAchievement>,
    onDismiss: () -> Unit,
    onUpdateSettings: (ArrowSettings) -> Unit,
    onSelectTheme: (ArrowBoardTheme) -> Unit,
    onBuyHints: () -> Unit,
) {
    if (sheetKind == ArrowSheetKind.NONE) return
    val theme = settings.boardTheme
    val bg = if (theme.isDark) Color(0xFF0F172A) else Color.White
    val ink = theme.inkPrimary
    val subInk = if (theme.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = bg,
        contentColor = ink,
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
                ArrowSheetKind.SETTINGS -> {
                    Text("ARROW PUZZLE SETTINGS", style = MaterialTheme.typography.titleLarge, color = ink, fontWeight = FontWeight.Bold)

                    SettingsToggleRow("Sound Effects", "Soft marimba slides, pops & victory chimes", settings.soundEnabled, ink, subInk) {
                        onUpdateSettings(settings.copy(soundEnabled = it))
                    }
                    SettingsToggleRow("Ambient Music", "Optional relaxing background synth loop", settings.musicEnabled, ink, subInk) {
                        onUpdateSettings(settings.copy(musicEnabled = it))
                    }
                    SettingsToggleRow("Vibration Feedback", "Subtle tactile haptics on taps & blocks", settings.vibrationEnabled, ink, subInk) {
                        onUpdateSettings(settings.copy(vibrationEnabled = it))
                    }

                    Text("BOARD CANVAS THEME", style = MaterialTheme.typography.labelMedium, color = subInk)
                    ArrowBoardTheme.entries.forEach { preset ->
                        val active = settings.boardThemeId == preset.id
                        Surface(
                            onClick = { onSelectTheme(preset) },
                            shape = RoundedCornerShape(14.dp),
                            color = preset.boardBg,
                            border = BorderStroke(if (active) 2.2.dp else 1.dp, if (active) Color(0xFF4F46E5) else subInk.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Text(preset.title, style = MaterialTheme.typography.titleSmall, color = preset.inkPrimary, fontWeight = FontWeight.Bold)
                                if (active) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = Color(0xFF4F46E5))
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = onBuyHints,
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text("Get +3 Smart Hints (50 🪙)", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD97706), fontWeight = FontWeight.Bold)
                            Text("You have ${profile.coins} 🪙", style = MaterialTheme.typography.labelSmall, color = subInk)
                        }
                    }
                }

                ArrowSheetKind.ACHIEVEMENTS -> {
                    Text("ARROW MASTER ACHIEVEMENTS", style = MaterialTheme.typography.titleLarge, color = ink, fontWeight = FontWeight.Bold)
                    Text("${achievements.count { it.isUnlocked }}/${achievements.size} Unlocked • Best Time: ${profile.fastestClearSeconds}s", style = MaterialTheme.typography.labelMedium, color = Color(0xFF4F46E5))
                    achievements.forEach { ach ->
                        val accent = if (ach.isUnlocked) Color(0xFF10B981) else Color(0xFF4F46E5)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accent.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, accent.copy(alpha = if (ach.isUnlocked) 0.7f else 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("${ach.emoji} ${ach.title}", style = MaterialTheme.typography.titleSmall, color = ink, fontWeight = FontWeight.Bold)
                                    Text(if (ach.isUnlocked) "UNLOCKED ✓" else "${ach.progress}/${ach.target}", style = MaterialTheme.typography.labelSmall, color = accent)
                                }
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = subInk)
                                LinearProgressIndicator(
                                    progress = { (ach.progress.toFloat() / ach.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                                    color = accent,
                                    trackColor = subInk.copy(alpha = 0.16f),
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
                                )
                            }
                        }
                    }
                }

                ArrowSheetKind.NONE -> Unit
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    ink: Color,
    subInk: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ink)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = subInk)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
