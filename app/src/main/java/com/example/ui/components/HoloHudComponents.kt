package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.RenderMode
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassElevatedSurface
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IceCyanCore
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VioletCore

@Composable
fun HoloTopBar(
    renderMode: RenderMode,
    onToggleRenderMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackToHub: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val is3D = renderMode == RenderMode.HOLO_3D

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Brand Identity
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBackToHub != null) {
                IconButton(
                    onClick = onBackToHub,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassPanelSurface.copy(alpha = 0.78f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .testTag("ttt_back_to_hub"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Game Zone Hub",
                        tint = PrismWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.25f),
                                NeonPurple.copy(alpha = 0.25f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(NeonCyan, NeonPurple)),
                        shape = RoundedCornerShape(10.dp),
                    ),
            ) {
                Icon(
                    imageVector = Icons.Filled.ViewInAr,
                    contentDescription = null,
                    tint = IceCyanCore,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PrismWhite,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonCyan.copy(alpha = 0.18f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.brand_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                    )
                }
            }
        }

        // Right Controls: 3D/2D Mode Switcher + Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = onToggleRenderMode,
                shape = RoundedCornerShape(14.dp),
                color = if (is3D) NeonCyan.copy(alpha = 0.16f) else GlassPanelSurface.copy(alpha = 0.85f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (is3D) NeonCyan.copy(alpha = 0.7f) else SlateDim.copy(alpha = 0.6f),
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("render_mode_toggle"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = if (is3D) Icons.Filled.AutoAwesome else Icons.Outlined.Layers,
                        contentDescription = stringResource(R.string.cd_render_toggle),
                        tint = if (is3D) NeonCyan else MistSilver,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (is3D) R.string.mode_holo_3d else R.string.mode_lite_2d),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (is3D) IceCyanCore else MistSilver,
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface.copy(alpha = 0.78f))
                    .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = stringResource(R.string.cd_settings_button),
                    tint = VioletCore,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun HoloScoreBoard(
    state: GameUiState,
    modifier: Modifier = Modifier,
) {
    val xActive = !state.isGameOver && state.currentPlayer == Player.X
    val oActive = !state.isGameOver && state.currentPlayer == Player.O
    val xWon = state.winLine?.winner == Player.X
    val oWon = state.winLine?.winner == Player.O

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        ScorePod(
            label = stringResource(R.string.player_x_label),
            score = state.scores.xWins,
            accent = NeonCyan,
            isActive = xActive || xWon,
            symbolTag = "X",
            modifier = Modifier
                .weight(1f)
                .testTag("score_x_pod"),
        )
        ScorePod(
            label = stringResource(R.string.draws_label),
            score = state.scores.draws,
            accent = MistSilver,
            isActive = state.outcome == GameOutcome.DRAW,
            symbolTag = "—",
            modifier = Modifier
                .weight(0.76f)
                .testTag("score_draws_pod"),
        )
        ScorePod(
            label = stringResource(
                if (state.gameMode == GameMode.VS_AI) R.string.ai_o_label else R.string.player_o_label,
            ),
            score = state.scores.oWins,
            accent = NeonPurple,
            isActive = oActive || oWon,
            symbolTag = "O",
            modifier = Modifier
                .weight(1f)
                .testTag("score_o_pod"),
        )
    }
}

@Composable
private fun ScorePod(
    label: String,
    score: Int,
    accent: Color,
    isActive: Boolean,
    symbolTag: String,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.03f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pod_scale_$label",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accent.copy(alpha = 0.88f) else accent.copy(alpha = 0.22f),
        animationSpec = tween(220),
        label = "pod_border_$label",
    )
    val bgAlpha = if (isActive) 0.22f else 0.72f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isActive) {
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = bgAlpha),
                            GlassPanelSurface.copy(alpha = 0.85f),
                        ),
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            GlassPanelSurface.copy(alpha = 0.68f),
                            DeepObsidian.copy(alpha = 0.76f),
                        ),
                    )
                },
            )
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) accent else accent.copy(alpha = 0.35f)),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) PrismWhite else MistSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = if (isActive) accent else PrismWhite,
            )
            if (symbolTag != "—") {
                Text(
                    text = symbolTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
fun HoloStatusBanner(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusAccent = when {
        state.outcome == GameOutcome.WIN && state.winLine?.winner == Player.X -> NeonCyan
        state.outcome == GameOutcome.WIN && state.winLine?.winner == Player.O -> NeonPurple
        state.outcome == GameOutcome.DRAW -> VictoryGold
        state.currentPlayer == Player.X -> NeonCyan
        else -> NeonPurple
    }

    val statusText = when {
        state.outcome == GameOutcome.WIN && state.winLine?.winner == Player.X ->
            stringResource(R.string.victory_x_status)
        state.outcome == GameOutcome.WIN && state.gameMode == GameMode.VS_AI ->
            stringResource(R.string.victory_ai_status)
        state.outcome == GameOutcome.WIN ->
            stringResource(R.string.victory_o_status)
        state.outcome == GameOutcome.DRAW ->
            stringResource(R.string.draw_status)
        state.isAiThinking ->
            stringResource(R.string.ai_thinking_status)
        state.currentPlayer == Player.X ->
            stringResource(R.string.turn_x_status)
        else ->
            stringResource(R.string.turn_o_status)
    }

    AnimatedContent(
        targetState = Triple(state.outcome, statusText, statusAccent),
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240)))
                .togetherWith(fadeOut(tween(160)))
        },
        label = "status_banner_transition",
        modifier = modifier.fillMaxWidth(),
    ) { (outcome, text, accent) ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = if (outcome != GameOutcome.IN_PROGRESS) 0.24f else 0.12f),
                            GlassPanelSurface.copy(alpha = 0.80f),
                            accent.copy(alpha = if (outcome != GameOutcome.IN_PROGRESS) 0.16f else 0.06f),
                        ),
                    ),
                )
                .border(
                    width = if (outcome != GameOutcome.IN_PROGRESS) 1.5.dp else 1.dp,
                    color = accent.copy(alpha = if (outcome != GameOutcome.IN_PROGRESS) 0.85f else 0.36f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = when (outcome) {
                        GameOutcome.WIN -> Icons.Filled.EmojiEvents
                        GameOutcome.DRAW -> Icons.Filled.Bolt
                        GameOutcome.IN_PROGRESS -> Icons.Filled.Bolt
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    color = PrismWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("game_status_text"),
                )
            }

            if (outcome != GameOutcome.IN_PROGRESS) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onPlayAgain,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = SpaceBlack,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("play_again_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_play_again),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun HoloControlDock(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onCycleDifficulty: () -> Unit,
    onNewRound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        // Subtle interaction hint
        Text(
            text = stringResource(
                if (state.renderMode == RenderMode.HOLO_3D) {
                    R.string.hint_drag_tilt
                } else {
                    R.string.hint_lite_active
                },
            ),
            style = MaterialTheme.typography.labelSmall,
            color = SlateDim,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Mode Switcher Pill (VS AI / 2P LOCAL)
            Row(
                modifier = Modifier
                    .weight(1.35f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassPanelSurface.copy(alpha = 0.82f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                    .padding(4.dp),
            ) {
                ModeSegmentButton(
                    label = stringResource(R.string.mode_vs_ai),
                    icon = Icons.Filled.Memory,
                    selected = state.gameMode == GameMode.VS_AI,
                    accent = NeonCyan,
                    onClick = { onSelectMode(GameMode.VS_AI) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_vs_ai_button"),
                )
                ModeSegmentButton(
                    label = stringResource(R.string.mode_two_player),
                    icon = Icons.Filled.Group,
                    selected = state.gameMode == GameMode.TWO_PLAYER,
                    accent = NeonPurple,
                    onClick = { onSelectMode(GameMode.TWO_PLAYER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_two_player_button"),
                )
            }

            // Difficulty Quick-Cycle Pill (visible in VS AI)
            if (state.gameMode == GameMode.VS_AI) {
                val diffLabel = when (state.aiDifficulty) {
                    AiDifficulty.NOVICE -> stringResource(R.string.difficulty_novice)
                    AiDifficulty.TACTICAL -> stringResource(R.string.difficulty_tactical)
                    AiDifficulty.UNBEATABLE -> stringResource(R.string.difficulty_unbeatable)
                }
                Surface(
                    onClick = onCycleDifficulty,
                    shape = RoundedCornerShape(16.dp),
                    color = GlassElevatedSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("difficulty_cycle_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = diffLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = VioletCore,
                            maxLines = 1,
                        )
                    }
                }
            }

            // New Round Button
            Surface(
                onClick = onNewRound,
                shape = RoundedCornerShape(16.dp),
                color = NeonCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                    .testTag("new_round_button"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.action_new_round),
                        tint = IceCyanCore,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.72f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else MistSilver,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) PrismWhite else MistSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoloSettingsSheet(
    state: GameUiState,
    onDismiss: () -> Unit,
    onSetRenderMode: (RenderMode) -> Unit,
    onSetDifficulty: (AiDifficulty) -> Unit,
    onSetGyroTilt: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onResetScores: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepObsidian,
        contentColor = PrismWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = NeonCyan,
            )

            // Render Mode Picker (3D Holo vs 2D Lite for low-end devices)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_render_mode),
                    style = MaterialTheme.typography.titleMedium,
                    color = PrismWhite,
                )
                Text(
                    text = stringResource(R.string.settings_render_mode_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSilver,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SettingsChoiceChip(
                        label = stringResource(R.string.mode_holo_3d),
                        selected = state.renderMode == RenderMode.HOLO_3D,
                        accent = NeonCyan,
                        onClick = { onSetRenderMode(RenderMode.HOLO_3D) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_render_3d"),
                    )
                    SettingsChoiceChip(
                        label = stringResource(R.string.mode_lite_2d),
                        selected = state.renderMode == RenderMode.LITE_2D,
                        accent = NeonPurple,
                        onClick = { onSetRenderMode(RenderMode.LITE_2D) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_render_2d"),
                    )
                }
            }

            HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

            // AI Difficulty Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_ai_level),
                    style = MaterialTheme.typography.titleMedium,
                    color = PrismWhite,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SettingsChoiceChip(
                        label = stringResource(R.string.difficulty_novice),
                        selected = state.aiDifficulty == AiDifficulty.NOVICE,
                        accent = NeonCyan,
                        onClick = { onSetDifficulty(AiDifficulty.NOVICE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_diff_novice"),
                    )
                    SettingsChoiceChip(
                        label = stringResource(R.string.difficulty_tactical),
                        selected = state.aiDifficulty == AiDifficulty.TACTICAL,
                        accent = NeonPurple,
                        onClick = { onSetDifficulty(AiDifficulty.TACTICAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_diff_tactical"),
                    )
                    SettingsChoiceChip(
                        label = stringResource(R.string.difficulty_unbeatable),
                        selected = state.aiDifficulty == AiDifficulty.UNBEATABLE,
                        accent = VictoryGold,
                        onClick = { onSetDifficulty(AiDifficulty.UNBEATABLE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_diff_unbeatable"),
                    )
                }
            }

            HorizontalDivider(color = SlateDim.copy(alpha = 0.25f))

            // Motion Tilt Switch
            SettingsToggleRow(
                title = stringResource(R.string.settings_gyro_tilt),
                subtitle = stringResource(R.string.settings_gyro_tilt_desc),
                checked = state.gyroTiltEnabled && state.renderMode == RenderMode.HOLO_3D,
                enabled = state.renderMode == RenderMode.HOLO_3D,
                onCheckedChange = onSetGyroTilt,
                testTag = "sheet_gyro_switch",
            )

            // Haptics Switch
            SettingsToggleRow(
                title = stringResource(R.string.settings_haptics),
                subtitle = stringResource(R.string.settings_haptics_desc),
                checked = state.hapticsEnabled,
                enabled = true,
                onCheckedChange = onSetHaptics,
                testTag = "sheet_haptics_switch",
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onResetScores()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sheet_reset_scores_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_reset_scores),
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletCore,
                    )
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = SpaceBlack,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sheet_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsChoiceChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else GlassPanelSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else SlateDim.copy(alpha = 0.35f),
        ),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) PrismWhite else MistSilver,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) PrismWhite else SlateDim,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver.copy(alpha = if (enabled) 0.9f else 0.45f),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SpaceBlack,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = MistSilver,
                uncheckedTrackColor = GlassElevatedSurface,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
