package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.HoloGameViewModel
import com.example.game.Player
import com.example.game.RenderMode
import com.example.ui.components.HoloBoard3D
import com.example.ui.components.HoloControlDock
import com.example.ui.components.HoloScoreBoard
import com.example.ui.components.HoloSettingsSheet
import com.example.ui.components.HoloSpaceBackground
import com.example.ui.components.HoloStatusBanner
import com.example.ui.components.HoloTopBar
import com.example.ui.components.rememberDeviceTilt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun HoloTicTacToeScreen(
    onBackToHub: (() -> Unit)? = null,
    viewModel: HoloGameViewModel = viewModel(),
) {
    if (onBackToHub != null) {
        BackHandler(onBack = onBackToHub)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var liveTiltX by remember { mutableFloatStateOf(0f) }
    var liveTiltY by remember { mutableFloatStateOf(0f) }

    val deviceTilt by rememberDeviceTilt(
        enabled = state.renderMode == RenderMode.HOLO_3D && state.gyroTiltEnabled,
    )

    // Crisp tactile feedback on every placed symbol and victory pulse
    LaunchedEffect(state.lastMoveEvent?.id) {
        if (state.lastMoveEvent != null && state.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    LaunchedEffect(state.victoryBurstId) {
        if (state.victoryBurstId > 0L && state.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val activeAccent = when {
        state.winLine != null -> if (state.winLine?.winner == Player.X) NeonCyan else NeonPurple
        state.currentPlayer == Player.X -> NeonCyan
        else -> NeonPurple
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Deep space animated holographic environment
        HoloSpaceBackground(
            renderMode = state.renderMode,
            accentColor = activeAccent,
            tiltX = liveTiltX,
            tiltY = liveTiltY,
        )

        // Adaptive Layout: Compact vertical vs Expanded wide/tablet side-by-side
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            val isExpandedWide = maxWidth >= 660.dp && maxWidth > maxHeight

            if (isExpandedWide) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    // Left column: HUD, Scoreboard, Status, Controls
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .widthIn(max = 420.dp),
                    ) {
                        HoloTopBar(
                            renderMode = state.renderMode,
                            onToggleRenderMode = viewModel::toggleRenderMode,
                            onOpenSettings = { showSettingsSheet = true },
                            onBackToHub = onBackToHub,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            HoloScoreBoard(state = state)
                            HoloStatusBanner(
                                state = state,
                                onPlayAgain = viewModel::startNewRound,
                            )
                        }
                        HoloControlDock(
                            state = state,
                            onSelectMode = viewModel::setGameMode,
                            onCycleDifficulty = viewModel::cycleAiDifficulty,
                            onNewRound = viewModel::startNewRound,
                        )
                    }

                    // Right focal pane: 3D Floating Glass Board
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                    ) {
                        HoloBoard3D(
                            state = state,
                            deviceTilt = deviceTilt,
                            onCellTap = viewModel::onCellTapped,
                            onTiltUpdate = { rx, ry ->
                                liveTiltX = rx
                                liveTiltY = ry
                            },
                            modifier = Modifier.widthIn(max = 480.dp),
                        )
                    }
                }
            } else {
                // Portrait Phone / Foldable Layout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        HoloTopBar(
                            renderMode = state.renderMode,
                            onToggleRenderMode = viewModel::toggleRenderMode,
                            onOpenSettings = { showSettingsSheet = true },
                            onBackToHub = onBackToHub,
                        )
                        HoloScoreBoard(state = state)
                    }

                    // Centerpiece Floating 3D Holographic Glass Board
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    ) {
                        HoloBoard3D(
                            state = state,
                            deviceTilt = deviceTilt,
                            onCellTap = viewModel::onCellTapped,
                            onTiltUpdate = { rx, ry ->
                                liveTiltX = rx
                                liveTiltY = ry
                            },
                            modifier = Modifier.widthIn(max = 440.dp),
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        HoloStatusBanner(
                            state = state,
                            onPlayAgain = viewModel::startNewRound,
                        )
                        HoloControlDock(
                            state = state,
                            onSelectMode = viewModel::setGameMode,
                            onCycleDifficulty = viewModel::cycleAiDifficulty,
                            onNewRound = viewModel::startNewRound,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        HoloSettingsSheet(
            state = state,
            onDismiss = { showSettingsSheet = false },
            onSetRenderMode = viewModel::setRenderMode,
            onSetDifficulty = viewModel::setAiDifficulty,
            onSetGyroTilt = viewModel::setGyroTiltEnabled,
            onSetHaptics = viewModel::setHapticsEnabled,
            onResetScores = viewModel::resetScoresAndBoard,
        )
    }
}
