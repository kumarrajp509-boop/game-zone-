package com.example.puzzle2048.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.puzzle2048.model.ActiveGame2048
import com.example.puzzle2048.model.Direction2048
import com.example.puzzle2048.model.GameMode2048
import com.example.puzzle2048.model.Puzzle2048UiState
import kotlinx.coroutines.delay

@Composable
fun Puzzle2048Screen(
    uiState: Puzzle2048UiState,
    onBackToHub: () -> Unit,
    onSwipe: (Direction2048) -> Unit,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
    onTogglePause: () -> Unit,
    onContinueAfterWin: () -> Unit,
    onNextLevel: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSheet: (Puzzle2048SheetKind) -> Unit,
    onClearToast: () -> Unit,
) {
    BackHandler {
        if (uiState.game.isPaused) {
            onTogglePause()
        } else {
            onBackToHub()
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2200L)
            onClearToast()
        }
    }

    val palette = Puzzle2048Themes.palette(uiState.settings.isDarkMode)
    val game = uiState.game

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                ),
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            // TOP SECTION: Back button, GAME ZONE logo, Theme switch, Pause, Settings
            Puzzle2048TopBar(
                palette = palette,
                isPaused = game.isPaused,
                isDarkMode = uiState.settings.isDarkMode,
                onBackToHub = onBackToHub,
                onTogglePause = onTogglePause,
                onToggleDarkMode = onToggleDarkMode,
                onOpenSettings = { onOpenSheet(Puzzle2048SheetKind.SETTINGS) },
            )

            // MAIN SECTION: Scoreboard, Mode/Objective strip, 2048 Grid, Undo & New Game
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                ScoreAndStatsHeader(
                    game = game,
                    palette = palette,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                )

                ModeObjectiveBanner(
                    game = game,
                    palette = palette,
                    onTapMode = { onOpenSheet(Puzzle2048SheetKind.MODES) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                )

                // Interactive 2048 Board with state overlays
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp),
                ) {
                    val boardInteractive = uiState.isLoaded &&
                        !game.isPaused &&
                        !game.isGameOver &&
                        !game.show2048Celebration &&
                        !game.isObjectiveCompleted

                    Puzzle2048BoardCanvas(
                        gridSize = game.gridSize,
                        tiles = game.tiles,
                        moveAnimToken = game.moveAnimToken,
                        palette = palette,
                        interactionEnabled = boardInteractive,
                        onSwipe = onSwipe,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Pause overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = game.isPaused && !game.isGameOver && !game.show2048Celebration && !game.isObjectiveCompleted,
                        enter = fadeIn() + scaleIn(initialScale = 0.92f),
                        exit = fadeOut() + scaleOut(targetScale = 0.92f),
                        modifier = Modifier.matchParentSize(),
                    ) {
                        BoardOverlayCard(
                            palette = palette,
                            emoji = "⏸️",
                            title = "GAME PAUSED",
                            subtitle = "Your progress is automatically saved.",
                            accentColor = palette.accentCyan,
                            primaryLabel = "RESUME",
                            onPrimary = onTogglePause,
                            secondaryLabel = "RESTART",
                            onSecondary = onNewGame,
                        )
                    }

                    // 2048 Winning Celebration overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = game.show2048Celebration,
                        enter = fadeIn() + scaleIn(initialScale = 0.85f),
                        exit = fadeOut() + scaleOut(targetScale = 0.90f),
                        modifier = Modifier.matchParentSize(),
                    ) {
                        BoardOverlayCard(
                            palette = palette,
                            emoji = "👑",
                            title = "2048 REACHED!",
                            subtitle = "Score: ${game.score} • Moves: ${game.moves}\nYou forged the legendary 2048 tile!",
                            accentColor = palette.accentGold,
                            primaryLabel = "KEEP GOING",
                            onPrimary = onContinueAfterWin,
                            secondaryLabel = "NEW GAME",
                            onSecondary = onNewGame,
                        )
                    }

                    // Level / Daily Objective Completed overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = game.isObjectiveCompleted,
                        enter = fadeIn() + scaleIn(initialScale = 0.88f),
                        exit = fadeOut() + scaleOut(targetScale = 0.92f),
                        modifier = Modifier.matchParentSize(),
                    ) {
                        val isChallenge = game.mode == GameMode2048.CHALLENGE && game.levelDef != null
                        val title = if (isChallenge) {
                            "LEVEL ${game.levelDef?.levelNumber} CLEARED!"
                        } else {
                            "DAILY CHALLENGE WON!"
                        }
                        val sub = "Score: ${game.score} • Best Tile: ${game.highestTileOnBoard} • Moves: ${game.moves}"
                        BoardOverlayCard(
                            palette = palette,
                            emoji = "🏆",
                            title = title,
                            subtitle = sub,
                            accentColor = palette.accentGold,
                            primaryLabel = if (isChallenge && (game.levelDef?.levelNumber ?: 100) < 100) "NEXT LEVEL" else "PLAY AGAIN",
                            onPrimary = if (isChallenge && (game.levelDef?.levelNumber ?: 100) < 100) onNextLevel else onNewGame,
                            secondaryLabel = "ALL MODES",
                            onSecondary = { onOpenSheet(Puzzle2048SheetKind.MODES) },
                        )
                    }

                    // Game Over Popup
                    androidx.compose.animation.AnimatedVisibility(
                        visible = game.isGameOver,
                        enter = fadeIn() + scaleIn(initialScale = 0.90f),
                        exit = fadeOut() + scaleOut(targetScale = 0.92f),
                        modifier = Modifier.matchParentSize(),
                    ) {
                        val canRescueUndo = game.undosLeft > 0 && game.undoStack.isNotEmpty() && game.timeLeftSeconds != 0
                        BoardOverlayCard(
                            palette = palette,
                            emoji = "💥",
                            title = "GAME OVER",
                            subtitle = "${game.gameOverReason}\nScore: ${game.score} • Best Tile: ${game.highestTileOnBoard} • Moves: ${game.moves}",
                            accentColor = palette.accentRose,
                            primaryLabel = "PLAY AGAIN",
                            onPrimary = onNewGame,
                            secondaryLabel = if (canRescueUndo) "UNDO (${game.undosLeft})" else "MODES",
                            onSecondary = if (canRescueUndo) onUndo else { { onOpenSheet(Puzzle2048SheetKind.MODES) } },
                        )
                    }
                }

                // Undo & New Game Primary Action Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                ) {
                    val undoEnabled = game.undosLeft > 0 && game.undoStack.isNotEmpty() && !game.isPaused && !game.isObjectiveCompleted
                    Button(
                        onClick = onUndo,
                        enabled = undoEnabled,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentViolet,
                            contentColor = Color.White,
                            disabledContainerColor = palette.glassSurface,
                            disabledContentColor = palette.textSecondary.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("puzzle_2048_undo_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UNDO (${game.undosLeft}/${ActiveGame2048.MAX_FREE_UNDOS})",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onNewGame,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = Color(0xFF061320),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("puzzle_2048_new_game_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("NEW GAME", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }

                Text(
                    text = "Swipe anywhere on the board to slide & merge tiles",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            // BOTTOM SECTION: Game Modes, Daily Challenge, Achievements, How to Play
            Puzzle2048BottomBar(
                palette = palette,
                onOpenModes = { onOpenSheet(Puzzle2048SheetKind.MODES) },
                onOpenDaily = { onOpenSheet(Puzzle2048SheetKind.DAILY) },
                onOpenAchievements = { onOpenSheet(Puzzle2048SheetKind.ACHIEVEMENTS) },
                onOpenHowToPlay = { onOpenSheet(Puzzle2048SheetKind.HOW_TO_PLAY) },
            )
        }

        // Floating toast pill
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 64.dp, start = 20.dp, end = 20.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.glassSurfaceStrong,
                border = BorderStroke(1.2.dp, palette.accentGold),
                shadowElevation = 8.dp,
            ) {
                Text(
                    text = uiState.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                )
            }
        }
    }
}

@Composable
private fun Puzzle2048TopBar(
    palette: Puzzle2048Palette,
    isPaused: Boolean,
    isDarkMode: Boolean,
    onBackToHub: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onBackToHub,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .testTag("puzzle_2048_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game Zone", tint = palette.textPrimary)
            }

            Column {
                Text(
                    text = "GAME ZONE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "2048 MASTER",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onTogglePause,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .testTag("puzzle_2048_pause_button"),
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (isPaused) "Resume Game" else "Pause Game",
                    tint = palette.accentCyan,
                )
            }

            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .testTag("puzzle_2048_theme_toggle"),
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                    tint = palette.accentGold,
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                    .testTag("puzzle_2048_settings_button"),
            ) {
                Icon(Icons.Filled.Settings, contentDescription = "2048 Settings", tint = palette.textPrimary)
            }
        }
    }
}

@Composable
private fun ScoreAndStatsHeader(
    game: ActiveGame2048,
    palette: Puzzle2048Palette,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        GlassMetricCard(
            label = "SCORE",
            value = game.score.toString(),
            delta = if (game.lastMoveDeltaScore > 0) "+${game.lastMoveDeltaScore}" else null,
            accent = palette.accentCyan,
            palette = palette,
            modifier = Modifier.weight(1.15f),
        )
        GlassMetricCard(
            label = "BEST",
            value = game.bestScore.toString(),
            delta = null,
            accent = palette.accentGold,
            palette = palette,
            modifier = Modifier.weight(1.15f),
        )
        GlassMetricCard(
            label = if (game.timeLeftSeconds != null) "TIME" else "MOVES",
            value = if (game.timeLeftSeconds != null) formatTimer(game.timeLeftSeconds) else game.moves.toString(),
            delta = if (game.levelDef?.maxMoves != null) "/${game.levelDef.maxMoves}" else null,
            accent = if (game.timeLeftSeconds != null && game.timeLeftSeconds <= 15) palette.accentRose else palette.accentViolet,
            palette = palette,
            modifier = Modifier.weight(0.9f),
        )
    }
}

@Composable
private fun GlassMetricCard(
    label: String,
    value: String,
    delta: String?,
    accent: Color,
    palette: Puzzle2048Palette,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.glassSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (delta != null) {
                    Text(
                        text = delta,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeObjectiveBanner(
    game: ActiveGame2048,
    palette: Puzzle2048Palette,
    onTapMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onTapMode,
        shape = RoundedCornerShape(16.dp),
        color = palette.glassSurface,
        border = BorderStroke(1.dp, palette.glassBorder),
        modifier = modifier.testTag("puzzle_2048_mode_banner"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.accentViolet.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (game.levelDef != null) "LV ${game.levelDef.levelNumber}" else game.mode.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentViolet,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = when {
                            game.levelDef != null -> "${game.levelDef.tier.title} • ${game.levelDef.title}"
                            game.dailySpec != null -> "Daily • ${game.dailySpec.title}"
                            else -> game.mode.title
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (game.timeLeftSeconds != null) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(14.dp))
                        Text("Moves: ${game.moves}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    } else {
                        Text(
                            text = "Top Tile: ${game.highestTileOnBoard}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentGold,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Target progress bar for Challenge Level or Daily Challenge
            val targetTile = game.levelDef?.targetTile ?: game.dailySpec?.targetTile
            val targetScore = game.levelDef?.targetScore ?: game.dailySpec?.targetScore
            if (targetTile != null && targetScore != null) {
                val scoreFrac = (game.score.toFloat() / targetScore.coerceAtLeast(1)).coerceIn(0f, 1f)
                val tileFrac = (game.highestTileOnBoard.toFloat() / targetTile.coerceAtLeast(1)).coerceIn(0f, 1f)
                val progress = ((scoreFrac + tileFrac) * 0.5f).coerceIn(0f, 1f)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Goal: Tile $targetTile (${game.highestTileOnBoard}/$targetTile) & $targetScore pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = palette.accentCyan,
                    trackColor = palette.emptySlotBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                )
            }
        }
    }
}

@Composable
private fun BoardOverlayCard(
    palette: Puzzle2048Palette,
    emoji: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(if (palette.isDark) Color(0xD90A0F1F) else Color(0xE6F8FAFC))
            .padding(20.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.glassSurfaceStrong,
            border = BorderStroke(1.5.dp, accentColor),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp),
            ) {
                Text(emoji, fontSize = 36.sp)
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accentColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onSecondary,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(secondaryLabel, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    }
                    Button(
                        onClick = onPrimary,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color(0xFF0A0F1F)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(primaryLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun Puzzle2048BottomBar(
    palette: Puzzle2048Palette,
    onOpenModes: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenHowToPlay: () -> Unit,
) {
    Surface(
        color = palette.bottomBarBg,
        border = BorderStroke(1.dp, palette.glassBorder),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            BottomNavAction(
                icon = Icons.Filled.GridView,
                label = "Modes",
                tint = palette.accentCyan,
                textColor = palette.textPrimary,
                testTag = "puzzle_2048_nav_modes",
                onClick = onOpenModes,
                modifier = Modifier.weight(1f),
            )
            BottomNavAction(
                icon = Icons.Filled.CalendarToday,
                label = "Daily",
                tint = palette.accentGold,
                textColor = palette.textPrimary,
                testTag = "puzzle_2048_nav_daily",
                onClick = onOpenDaily,
                modifier = Modifier.weight(1f),
            )
            BottomNavAction(
                icon = Icons.Filled.EmojiEvents,
                label = "Awards",
                tint = palette.accentViolet,
                textColor = palette.textPrimary,
                testTag = "puzzle_2048_nav_achievements",
                onClick = onOpenAchievements,
                modifier = Modifier.weight(1f),
            )
            BottomNavAction(
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                label = "How to Play",
                tint = palette.accentRose,
                textColor = palette.textPrimary,
                testTag = "puzzle_2048_nav_help",
                onClick = onOpenHowToPlay,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomNavAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    textColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatTimer(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return "$min:${sec.toString().padStart(2, '0')}"
}
