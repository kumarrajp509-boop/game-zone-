package com.example.mindninja.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindninja.NinjaSessionState
import com.example.mindninja.engine.MindNinjaPuzzleEngines
import com.example.mindninja.model.NinjaEngineKind
import com.example.mindninja.model.NinjaGameMode
import com.example.mindninja.model.NinjaQuestion
import com.example.mindninja.model.NinjaSettings
import com.example.mindninja.model.NinjaThemePreset
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MistSilver
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack

@Composable
fun MindNinjaPlayScreen(
    session: NinjaSessionState,
    settings: NinjaSettings,
    onTogglePause: (Boolean) -> Unit,
    onSkipMemorize: () -> Unit,
    onUseHint: () -> Unit,
    onSubmitQuizAnswer: (String) -> Unit,
    onProceedNextRound: () -> Unit,
    onSkipQuestion: () -> Unit,
    onStartPlayer2Turn: () -> Unit,
    onFinishNow: () -> Unit,
    onReplay: () -> Unit,
    onExitDashboard: () -> Unit,
    // Board callbacks
    onSudokuSelectCell: (Int) -> Unit,
    onSudokuEnterNumber: (Int) -> Unit,
    onSlidingTileTap: (Int) -> Unit,
    onWaterTubeTap: (Int) -> Unit,
    onHanoiPegTap: (Int) -> Unit,
    onMazeMove: (Int, Int) -> Unit,
    onWordSearchCellTap: (Int) -> Unit,
    onConnectDotTap: (Int) -> Unit,
    onSelectBlockPiece: (Int) -> Unit,
    onPlaceBlockCell: (Int, Int) -> Unit,
    onRubikShift: (Boolean, Int, Int) -> Unit,
    onCardMatchTap: (Int) -> Unit,
    onMemoryGridCellTap: (Int) -> Unit,
    onSimonPadTap: (Int) -> Unit,
    onVisualGridTapCell: (Int) -> Unit,
    onReactionPadTap: () -> Unit,
    onStroopOptionTap: (String) -> Unit,
    onArenaOrbTap: (Int) -> Unit,
) {
    BackHandler { onTogglePause(!session.isPaused) }

    val theme = settings.themePreset
    val showFinishButton = session.mode == NinjaGameMode.ENDLESS ||
        session.mode == NinjaGameMode.PRACTICE ||
        session.activity.id == "endless_brain_mode"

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
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                // Top Play HUD
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = { onTogglePause(true) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ninja_pause_btn"),
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = "Pause Game", tint = PrismWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.activity.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PrismWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "#${session.activity.number} • ${session.difficulty.shortLabel} • ${session.mode.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = session.difficulty.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (showFinishButton) {
                            Surface(
                                onClick = onFinishNow,
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF10D978).copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, Color(0xFF10D978)),
                                modifier = Modifier.testTag("ninja_finish_now_btn"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Icon(Icons.Filled.DoneAll, contentDescription = null, tint = Color(0xFF7AF5B4), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("FINISH", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7AF5B4))
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepObsidian.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, theme.goldColor.copy(alpha = 0.55f)),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text("${session.score} PTS", style = MaterialTheme.typography.labelMedium, color = theme.goldColor)
                                if (session.streak >= 2) {
                                    Text("🔥 ×${session.streak}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF7A59))
                                } else {
                                    Text("${session.elapsedSeconds}s", style = MaterialTheme.typography.labelSmall, color = MistSilver)
                                }
                            }
                        }
                    }
                }

                // Round & Timer Strip
                if (session.currentQuestion != null || session.totalBlitzSecondsLeft > 0 || session.targetRounds != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val roundText = if (session.targetRounds != null) {
                            "ROUND ${session.roundNumber} / ${session.targetRounds}"
                        } else {
                            "ROUND ${session.roundNumber}"
                        }
                        Text(roundText, style = MaterialTheme.typography.labelSmall, color = MistSilver)

                        if (session.totalBlitzSecondsLeft > 0) {
                            Text(
                                text = "BLITZ: ${session.totalBlitzSecondsLeft}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (session.totalBlitzSecondsLeft <= 10) theme.accentRed else theme.goldColor,
                                fontWeight = FontWeight.Bold,
                            )
                        } else if (session.currentQuestion != null && session.mode.usesPerQuestionTimer) {
                            Text(
                                text = "⏱ ${session.questionSecondsLeft}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (session.questionSecondsLeft <= 5) theme.accentRed else theme.primaryColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (session.currentQuestion != null && session.mode.usesPerQuestionTimer) {
                        val frac = (session.questionSecondsLeft.toFloat() / session.maxQuestionSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { frac },
                            color = if (session.questionSecondsLeft <= 5) theme.accentRed else theme.primaryColor,
                            trackColor = Color(0xFF17203D),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }
                }

                // Boss Battle HUD
                session.bossState?.let { boss ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF280B18),
                        border = BorderStroke(1.3.dp, theme.accentRed),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("👹 ${boss.bossName}", style = MaterialTheme.typography.labelLarge, color = theme.accentRed)
                                Text(
                                    text = "HP ${boss.currentHp}/${boss.maxHp}  •  " + "❤️".repeat(boss.playerHearts),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrismWhite,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { boss.currentHp.toFloat() / boss.maxHp.coerceAtLeast(1).toFloat() },
                                color = theme.accentRed,
                                trackColor = Color(0xFF3E1425),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                        }
                    }
                }

                // AI Opponent Race Strip
                session.aiState?.let { ai ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepObsidian.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, theme.secondaryColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text("YOU: ${session.score} pts", style = MaterialTheme.typography.labelMedium, color = theme.primaryColor)
                            Text("VS", style = MaterialTheme.typography.labelSmall, color = theme.goldColor)
                            Text("🤖 ${ai.aiName}: ${ai.aiScore} pts", style = MaterialTheme.typography.labelMedium, color = theme.secondaryColor)
                        }
                    }
                }

                // 2P Local Indicator
                session.multiplayer?.let { mp ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = theme.goldColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, theme.goldColor),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text("2P LOCAL DUEL • PLAYER ${mp.currentPlayer}'S TURN", style = MaterialTheme.typography.labelMedium, color = theme.goldColor)
                            if (mp.currentPlayer == 2) {
                                Text("P1 Target: ${mp.player1Score}", style = MaterialTheme.typography.labelSmall, color = PrismWhite)
                            }
                        }
                    }
                }

                // ==================== MAIN GAME STAGE ====================
                when (session.activity.engine) {
                    NinjaEngineKind.MEMORIZE_RECALL,
                    NinjaEngineKind.QUIZ_CHALLENGE,
                    NinjaEngineKind.VISUAL_CANVAS_QUIZ -> {
                        val question = session.currentQuestion
                        if (question != null) {
                            if (session.isMemorizePhase && question.memoryStimulus != null) {
                                MemorizePhaseCard(
                                    question = question,
                                    progress = session.memorizeProgress,
                                    theme = theme,
                                    onReadyNow = onSkipMemorize,
                                )
                            } else {
                                QuizPlayStage(
                                    session = session,
                                    question = question,
                                    theme = theme,
                                    onSelectOption = onSubmitQuizAnswer,
                                    onUseHint = onUseHint,
                                    onSkip = onSkipQuestion,
                                    onNext = onProceedNextRound,
                                )
                            }
                        }
                    }

                    NinjaEngineKind.SUDOKU_BOARD -> session.sudoku?.let {
                        SudokuBoardView(it, session.hintsLeft, theme, onSudokuSelectCell, onSudokuEnterNumber, onUseHint)
                    }

                    NinjaEngineKind.SLIDING_BOARD -> session.sliding?.let {
                        SlidingBoardView(it, theme, onSlidingTileTap)
                    }

                    NinjaEngineKind.WATER_SORT_BOARD -> session.waterSort?.let {
                        WaterSortBoardView(it, theme, onWaterTubeTap)
                    }

                    NinjaEngineKind.HANOI_BOARD -> session.hanoi?.let {
                        HanoiBoardView(it, theme, onHanoiPegTap)
                    }

                    NinjaEngineKind.MAZE_BOARD -> session.maze?.let {
                        MazeBoardView(it, theme, onMazeMove)
                    }

                    NinjaEngineKind.WORD_SEARCH_BOARD -> session.wordSearch?.let {
                        WordSearchBoardView(it, theme, onWordSearchCellTap)
                    }

                    NinjaEngineKind.CONNECT_DOTS_BOARD -> session.connectDots?.let {
                        ConnectDotsBoardView(it, theme, onConnectDotTap)
                    }

                    NinjaEngineKind.BLOCK_PUZZLE_BOARD -> session.blockPuzzle?.let {
                        BlockPuzzleBoardView(it, theme, onSelectBlockPiece, onPlaceBlockCell)
                    }

                    NinjaEngineKind.RUBIK_SLICE_BOARD -> session.rubikSlice?.let {
                        RubikSliceBoardView(it, theme, onRubikShift)
                    }

                    NinjaEngineKind.CARD_MATCHING -> session.cardMatch?.let {
                        CardMatchBoardView(it, theme, onCardMatchTap)
                    }

                    NinjaEngineKind.MEMORY_GRID -> session.memoryGrid?.let {
                        MemoryGridBoardView(it, theme, onMemoryGridCellTap)
                    }

                    NinjaEngineKind.SEQUENCE_SIMON -> session.simon?.let {
                        SimonBoardView(it, theme, onSimonPadTap)
                    }

                    NinjaEngineKind.VISUAL_GRID_TAP -> session.visualGridTap?.let {
                        VisualGridTapBoardView(it, theme, onVisualGridTapCell)
                    }

                    NinjaEngineKind.REACTION_TEST -> session.reactionTest?.let {
                        ReactionTestStage(it, theme, onReactionPadTap)
                    }

                    NinjaEngineKind.STROOP_ARENA -> session.stroopItem?.let {
                        StroopArenaStage(it, theme, onStroopOptionTap)
                    }

                    NinjaEngineKind.TARGET_ARENA -> session.targetArena?.let {
                        TargetArenaStage(it, theme, onArenaOrbTap)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // 2P Local Handoff Overlay
        if (session.multiplayer?.waitingForHandoff == true) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.90f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.8.dp, theme.goldColor),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("PASS THE DEVICE!", style = MaterialTheme.typography.headlineSmall, color = theme.goldColor)
                        Text(
                            text = "Player 1 finished with ${session.multiplayer.player1Score} pts (${session.multiplayer.player1Correct} correct).\nHand the device to Player 2 for the exact same challenge!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrismWhite,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onStartPlayer2Turn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.goldColor, contentColor = SpaceBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ninja_start_p2_btn"),
                        ) {
                            Text("START PLAYER 2 TURN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.86f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.5.dp, theme.primaryColor),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 400.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text("TRAINING PAUSED", style = MaterialTheme.typography.headlineSmall, color = PrismWhite)
                        Text(session.activity.title, style = MaterialTheme.typography.bodyMedium, color = theme.primaryColor)

                        Button(
                            onClick = { onTogglePause(false) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("ninja_resume_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RESUME", style = MaterialTheme.typography.labelLarge)
                        }

                        Surface(
                            onClick = onReplay,
                            shape = RoundedCornerShape(14.dp),
                            color = theme.secondaryColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.2.dp, theme.secondaryColor),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = PrismWhite)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RESTART", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                            }
                        }

                        Surface(
                            onClick = onExitDashboard,
                            shape = RoundedCornerShape(14.dp),
                            color = theme.accentRed.copy(alpha = 0.16f),
                            border = BorderStroke(1.2.dp, theme.accentRed),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("ninja_exit_dashboard_btn"),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, tint = theme.accentRed)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("EXIT TO DOJO", style = MaterialTheme.typography.labelLarge, color = theme.accentRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== PHASE 1: MEMORIZE FLASH CARD ====================

@Composable
private fun MemorizePhaseCard(
    question: NinjaQuestion,
    progress: Float,
    theme: NinjaThemePreset,
    onReadyNow: () -> Unit,
) {
    val stim = question.memoryStimulus ?: return
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DeepObsidian.copy(alpha = 0.96f),
        border = BorderStroke(1.8.dp, Brush.linearGradient(listOf(theme.goldColor, theme.primaryColor))),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(22.dp),
        ) {
            Text(
                text = stim.header.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = theme.goldColor,
                textAlign = TextAlign.Center,
            )

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = theme.goldColor,
                trackColor = Color(0xFF192242),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                stim.items.forEachIndexed { idx, item ->
                    val swatchHex = stim.colorHexes.getOrNull(idx)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0E1733))
                            .border(1.2.dp, (swatchHex?.let { Color(it) } ?: theme.primaryColor).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        if (swatchHex != null) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatchHex))
                                    .border(1.5.dp, PrismWhite, CircleShape),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = item,
                            style = if (stim.items.size == 1) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                            color = PrismWhite,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Button(
                onClick = onReadyNow,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ninja_memorize_ready_btn"),
            ) {
                Text("I MEMORIZED IT — RECALL NOW!", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==================== QUIZ / VISUAL CANVAS STAGE ====================

@Composable
private fun QuizPlayStage(
    session: NinjaSessionState,
    question: NinjaQuestion,
    theme: NinjaThemePreset,
    onSelectOption: (String) -> Unit,
    onUseHint: () -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val feedback = session.feedback

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Optional Visual Intelligence Live Canvas
        question.visualSpec?.let { spec ->
            VisualIntelligenceCanvas(spec = spec, theme = theme)
        }

        // Question Prompt Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DeepObsidian.copy(alpha = 0.94f),
            border = BorderStroke(1.4.dp, theme.primaryColor.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${question.category.emoji} ${question.category.shortTitle.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = question.category.accentColor,
                    )
                    Text(
                        text = "+${question.points} PTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.goldColor,
                    )
                }
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrismWhite,
                    lineHeight = 26.sp,
                )
            }
        }

        // Revealed Smart Hint
        session.revealedHint?.let { hintText ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = theme.goldColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, theme.goldColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = theme.goldColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(hintText, style = MaterialTheme.typography.bodySmall, color = PrismWhite)
                }
            }
        }

        // 4 Multiple Choice Neon Options
        val optionLabels = listOf("A", "B", "C", "D")
        question.options.forEachIndexed { idx, opt ->
            val isSelected = feedback?.selectedAnswer == opt
            val isCorrectOption = opt.trim().equals(question.correctAnswer.trim(), ignoreCase = true)
            val bgColor = when {
                feedback == null -> DeepObsidian.copy(alpha = 0.9f)
                isCorrectOption -> Color(0xFF10D978).copy(alpha = 0.28f)
                isSelected && !feedback.isCorrect -> theme.accentRed.copy(alpha = 0.28f)
                else -> DeepObsidian.copy(alpha = 0.55f)
            }
            val borderColor = when {
                feedback == null -> theme.primaryColor.copy(alpha = 0.45f)
                isCorrectOption -> Color(0xFF10D978)
                isSelected && !feedback.isCorrect -> theme.accentRed
                else -> MistSilver.copy(alpha = 0.18f)
            }

            Surface(
                onClick = { onSelectOption(opt) },
                enabled = feedback == null,
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(1.5.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("ninja_option_$idx"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(borderColor.copy(alpha = 0.25f))
                            .border(1.dp, borderColor, CircleShape),
                    ) {
                        Text(optionLabels.getOrElse(idx) { "${idx + 1}" }, style = MaterialTheme.typography.labelMedium, color = PrismWhite)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PrismWhite,
                        modifier = Modifier.weight(1f),
                    )
                    if (feedback != null && isCorrectOption) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = Color(0xFF10D978), modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // Hint + Skip Action Row (before answering)
        if (feedback == null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    onClick = onUseHint,
                    enabled = session.hintsLeft > 0 && session.revealedHint == null,
                    shape = RoundedCornerShape(14.dp),
                    color = theme.goldColor.copy(alpha = if (session.hintsLeft > 0) 0.16f else 0.06f),
                    border = BorderStroke(1.dp, theme.goldColor.copy(alpha = if (session.hintsLeft > 0) 0.7f else 0.2f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ninja_hint_btn"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = theme.goldColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("HINT (${session.hintsLeft})", style = MaterialTheme.typography.labelLarge, color = theme.goldColor)
                    }
                }
                Surface(
                    onClick = onSkip,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF141E3B),
                    border = BorderStroke(1.dp, MistSilver.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ninja_skip_btn"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null, tint = MistSilver, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SKIP", style = MaterialTheme.typography.labelLarge, color = MistSilver)
                    }
                }
            }
        } else {
            // Instant Feedback + Step-by-Step Explanation Card + Next Button
            val accent = if (feedback.isCorrect) Color(0xFF10D978) else theme.accentRed
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.5.dp, accent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(feedback.message, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
                    if (!feedback.isCorrect) {
                        Text("Correct Answer: ${feedback.correctAnswer}", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                    }
                    Text(feedback.explanation, style = MaterialTheme.typography.bodySmall, color = PrismWhite.copy(alpha = 0.92f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = SpaceBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ninja_next_round_btn"),
                    ) {
                        Text(
                            text = if (feedback.isSessionEnding) "VIEW FINAL RESULTS" else "NEXT QUESTION",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// ==================== REACTION TIME TEST (#76) ====================

@Composable
private fun ReactionTestStage(
    state: MindNinjaPuzzleEngines.ReactionTestState,
    theme: NinjaThemePreset,
    onPadTap: () -> Unit,
) {
    val bg = when (state.phase) {
        MindNinjaPuzzleEngines.ReactionPhase.WAITING_RED -> Color(0xFF8C142B)
        MindNinjaPuzzleEngines.ReactionPhase.READY_GREEN -> Color(0xFF0FA958)
        MindNinjaPuzzleEngines.ReactionPhase.TOO_EARLY -> Color(0xFF6B21A8)
        MindNinjaPuzzleEngines.ReactionPhase.RESULT_SHOWN -> DeepObsidian
    }
    val headline = when (state.phase) {
        MindNinjaPuzzleEngines.ReactionPhase.WAITING_RED -> "WAIT FOR GREEN…"
        MindNinjaPuzzleEngines.ReactionPhase.READY_GREEN -> "TAP NOW! ⚡"
        MindNinjaPuzzleEngines.ReactionPhase.TOO_EARLY -> "TOO EARLY! Wait for green…"
        MindNinjaPuzzleEngines.ReactionPhase.RESULT_SHOWN -> "${state.lastReactionMs ?: 0} ms!"
    }
    val avgMs = if (state.reactionTimesMs.isEmpty()) 0 else state.reactionTimesMs.average().toInt()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Round ${state.round}/${state.maxRounds}" + if (avgMs > 0) " • Average: ${avgMs}ms" else "",
            style = MaterialTheme.typography.titleSmall,
            color = theme.primaryColor,
        )

        Surface(
            onClick = onPadTap,
            shape = RoundedCornerShape(28.dp),
            color = bg,
            border = BorderStroke(2.5.dp, PrismWhite.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .testTag("reaction_tap_pad"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(20.dp),
            ) {
                Text(headline, style = MaterialTheme.typography.headlineMedium, color = PrismWhite, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (state.phase == MindNinjaPuzzleEngines.ReactionPhase.READY_GREEN) "Strike immediately!" else "Keep your finger hovering ready",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrismWhite.copy(alpha = 0.85f),
                )
            }
        }
    }
}

// ==================== STROOP & COLOR SWITCHING (#79, #82) ====================

@Composable
private fun StroopArenaStage(
    item: MindNinjaPuzzleEngines.StroopItem,
    theme: NinjaThemePreset,
    onPick: (String) -> Unit,
) {
    val choices = listOf(
        "RED" to Color(0xFFFF3B5C),
        "BLUE" to Color(0xFF00E5FF),
        "GREEN" to Color(0xFF10D978),
        "GOLD" to Color(0xFFFFD54F),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (item.askWordMeaning) theme.secondaryColor.copy(alpha = 0.25f) else theme.goldColor.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, if (item.askWordMeaning) theme.secondaryColor else theme.goldColor),
        ) {
            Text(
                text = if (item.askWordMeaning) "RULE: PICK THE WRITTEN WORD TEXT" else "RULE: PICK THE INK COLOR (IGNORE WORD!)",
                style = MaterialTheme.typography.labelLarge,
                color = PrismWhite,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DeepObsidian,
            border = BorderStroke(1.6.dp, Color(item.inkColorHex).copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = item.wordText,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(item.inkColorHex),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            choices.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { (name, col) ->
                        Surface(
                            onClick = { onPick(name) },
                            shape = RoundedCornerShape(16.dp),
                            color = col.copy(alpha = 0.22f),
                            border = BorderStroke(1.8.dp, col),
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .testTag("stroop_btn_$name"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(name, style = MaterialTheme.typography.titleMedium, color = PrismWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== MOVING / FOCUS / SEQUENCE TARGET ARENA ====================

@Composable
private fun TargetArenaStage(
    arena: MindNinjaPuzzleEngines.TargetArenaState,
    theme: NinjaThemePreset,
    onOrbTap: (Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = arena.instruction,
            style = MaterialTheme.typography.titleSmall,
            color = theme.goldColor,
            textAlign = TextAlign.Center,
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Hits: ${arena.hits} / ${arena.targetHitsGoal}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF10D978))
            Text("Errors: ${arena.wrongTaps}", style = MaterialTheme.typography.labelMedium, color = theme.accentRed)
            Text("⏱ ${arena.secondsLeft}s", style = MaterialTheme.typography.labelMedium, color = theme.primaryColor)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepObsidian)
                .border(1.8.dp, theme.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
        ) {
            val w = maxWidth
            val h = maxHeight
            val orbSize = 54.dp

            arena.orbs.filter { !it.isHit }.forEach { orb ->
                val orbColor = Color(orb.colorHex)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(
                            x = (w * orb.xFrac - orbSize / 2).coerceIn(4.dp, w - orbSize - 4.dp),
                            y = (h * orb.yFrac - orbSize / 2).coerceIn(4.dp, h - orbSize - 4.dp),
                        )
                        .size(orbSize)
                        .clip(CircleShape)
                        .background(orbColor.copy(alpha = 0.28f))
                        .border(2.2.dp, orbColor, CircleShape)
                        .clickable { onOrbTap(orb.id) }
                        .testTag("arena_orb_${orb.id}"),
                ) {
                    Text(
                        text = orb.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrismWhite,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
