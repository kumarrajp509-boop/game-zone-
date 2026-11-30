package com.example.ludo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludo.model.AudioGraphicsSettings
import com.example.ludo.model.AvatarCatalog
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoGameState
import com.example.ludo.model.LudoPlayerSeat
import com.example.ludo.model.PlayerProfile
import com.example.ludo.model.PlayerType
import com.example.ludo.model.TurnPhase
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

@Composable
fun LudoMatchScreen(
    match: LudoGameState,
    profile: PlayerProfile,
    settings: AudioGraphicsSettings,
    onRollDice: () -> Unit,
    onTokenTap: (String) -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onRestartMatch: () -> Unit,
    onExitToHome: () -> Unit,
) {
    BackHandler {
        if (match.phase == TurnPhase.GAME_OVER) {
            onExitToHome()
        } else {
            onTogglePause(!match.isPaused)
        }
    }

    val theme = profile.boardTheme
    val activeColor = match.currentTurnColor.primaryColor
    val canHumanRoll = !match.isPaused &&
        match.phase == TurnPhase.WAITING_FOR_ROLL &&
        match.currentSeat?.type == PlayerType.HUMAN

    val redSeat = match.seats.firstOrNull { it.color == LudoColor.RED }
    val greenSeat = match.seats.firstOrNull { it.color == LudoColor.GREEN }
    val yellowSeat = match.seats.firstOrNull { it.color == LudoColor.YELLOW }
    val blueSeat = match.seats.firstOrNull { it.color == LudoColor.BLUE }

    fun homeCount(color: LudoColor): Int = match.tokens.count { it.color == color && it.isFinished }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(theme.stageTop, theme.stageBottom)),
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            val isWide = maxWidth >= 680.dp && maxWidth > maxHeight

            if (isWide) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .widthIn(max = 380.dp),
                    ) {
                        MatchTopBar(
                            match = match,
                            isMuted = settings.isMuted,
                            onPause = { onTogglePause(true) },
                            onToggleMute = onToggleMute,
                            onOpenSettings = onOpenSettings,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                redSeat?.let {
                                    PlayerSeatChip(it, homeCount(LudoColor.RED), match.currentTurnColor == LudoColor.RED, Modifier.weight(1f))
                                }
                                greenSeat?.let {
                                    PlayerSeatChip(it, homeCount(LudoColor.GREEN), match.currentTurnColor == LudoColor.GREEN, Modifier.weight(1f))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                blueSeat?.let {
                                    PlayerSeatChip(it, homeCount(LudoColor.BLUE), match.currentTurnColor == LudoColor.BLUE, Modifier.weight(1f))
                                }
                                yellowSeat?.let {
                                    PlayerSeatChip(it, homeCount(LudoColor.YELLOW), match.currentTurnColor == LudoColor.YELLOW, Modifier.weight(1f))
                                }
                            }
                        }
                        MatchDiceDock(
                            match = match,
                            profile = profile,
                            canHumanRoll = canHumanRoll,
                            activeColor = activeColor,
                            highGraphics3D = settings.highGraphics3D,
                            onRollDice = onRollDice,
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight(),
                    ) {
                        LudoBoard3D(
                            state = match,
                            theme = theme,
                            tokenSkin = profile.tokenSkin,
                            highGraphics3D = settings.highGraphics3D,
                            onTokenTap = onTokenTap,
                            modifier = Modifier.widthIn(max = 520.dp),
                        )
                    }
                }
            } else {
                // Portrait Phone Layout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 540.dp)
                        .align(Alignment.Center),
                ) {
                    MatchTopBar(
                        match = match,
                        isMuted = settings.isMuted,
                        onPause = { onTogglePause(true) },
                        onToggleMute = onToggleMute,
                        onOpenSettings = onOpenSettings,
                    )

                    // Top Player Row (Red top-left, Green top-right)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        redSeat?.let {
                            PlayerSeatChip(it, homeCount(LudoColor.RED), match.currentTurnColor == LudoColor.RED, Modifier.weight(1f))
                        }
                        greenSeat?.let {
                            PlayerSeatChip(it, homeCount(LudoColor.GREEN), match.currentTurnColor == LudoColor.GREEN, Modifier.weight(1f))
                        }
                    }

                    // Center 3D Glossy Ludo Board
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    ) {
                        LudoBoard3D(
                            state = match,
                            theme = theme,
                            tokenSkin = profile.tokenSkin,
                            highGraphics3D = settings.highGraphics3D,
                            onTokenTap = onTokenTap,
                            modifier = Modifier.widthIn(max = 460.dp),
                        )
                    }

                    // Bottom Player Row (Blue bottom-left, Yellow bottom-right)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        blueSeat?.let {
                            PlayerSeatChip(it, homeCount(LudoColor.BLUE), match.currentTurnColor == LudoColor.BLUE, Modifier.weight(1f))
                        }
                        yellowSeat?.let {
                            PlayerSeatChip(it, homeCount(LudoColor.YELLOW), match.currentTurnColor == LudoColor.YELLOW, Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    MatchDiceDock(
                        match = match,
                        profile = profile,
                        canHumanRoll = canHumanRoll,
                        activeColor = activeColor,
                        highGraphics3D = settings.highGraphics3D,
                        onRollDice = onRollDice,
                    )
                }
            }
        }

        // Pause Overlay
        if (match.isPaused && match.phase != TurnPhase.GAME_OVER) {
            PauseOverlay(
                onResume = { onTogglePause(false) },
                onRestart = onRestartMatch,
                onOpenSettings = onOpenSettings,
                onSaveAndExit = onExitToHome,
            )
        }

        // Cinematic Victory Overlay
        if (match.phase == TurnPhase.GAME_OVER) {
            LudoVictoryOverlay(
                state = match,
                highGraphics3D = settings.highGraphics3D,
                onPlayAgain = onRestartMatch,
                onReturnHome = onExitToHome,
            )
        }
    }
}

@Composable
private fun MatchTopBar(
    match: LudoGameState,
    isMuted: Boolean,
    onPause: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        IconButton(
            onClick = onPause,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(GlassPanelSurface.copy(alpha = 0.8f))
                .border(1.dp, VictoryGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .testTag("ludo_pause_button"),
        ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause game", tint = PrismWhite)
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GlassPanelSurface.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.35f)),
        ) {
            Text(
                text = "${match.activeSeats.size}P CLASSIC • ${match.difficulty.label.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = VictoryGold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface.copy(alpha = 0.8f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .testTag("ludo_mute_button"),
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Unmute audio" else "Mute audio",
                    tint = if (isMuted) MistSilver else NeonCyan,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassPanelSurface.copy(alpha = 0.8f))
                    .border(1.dp, NeonPurple.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .testTag("ludo_match_settings_button"),
            ) {
                Icon(Icons.Filled.Tune, contentDescription = "Game settings", tint = PrismWhite)
            }
        }
    }
}

@Composable
private fun PlayerSeatChip(
    seat: LudoPlayerSeat,
    finishedCount: Int,
    isCurrentTurn: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = seat.color.primaryColor
    val borderColor by animateColorAsState(
        targetValue = if (isCurrentTurn && seat.isActive) accent else accent.copy(alpha = if (seat.isActive) 0.28f else 0.10f),
        animationSpec = tween(220),
        label = "seat_border_${seat.color}",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isCurrentTurn && seat.isActive) {
                    Brush.horizontalGradient(listOf(accent.copy(alpha = 0.28f), GlassPanelSurface.copy(alpha = 0.86f)))
                } else {
                    Brush.horizontalGradient(listOf(GlassPanelSurface.copy(alpha = 0.55f), DeepObsidian.copy(alpha = 0.72f)))
                },
            )
            .border(
                width = if (isCurrentTurn && seat.isActive) 1.8.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (seat.isActive) 0.26f else 0.10f))
                    .border(1.dp, accent.copy(alpha = if (seat.isActive) 0.8f else 0.25f), CircleShape),
            ) {
                if (!seat.isActive) {
                    Text("—", color = MistSilver, fontSize = 12.sp)
                } else if (seat.type == PlayerType.COMPUTER) {
                    Icon(Icons.Filled.SmartToy, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                } else {
                    val emoji = AvatarCatalog.avatars.getOrNull(seat.avatarIndex)?.first ?: "👑"
                    Text(emoji, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = if (seat.isActive) seat.name else "Empty",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (seat.isActive) PrismWhite else MistSilver.copy(alpha = 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (seat.isActive) {
                    Text(
                        text = if (isCurrentTurn) "ACTIVE TURN" else "${finishedCount}/4 HOME",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrentTurn) accent else MistSilver,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchDiceDock(
    match: LudoGameState,
    profile: PlayerProfile,
    canHumanRoll: Boolean,
    activeColor: Color,
    highGraphics3D: Boolean,
    onRollDice: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        activeColor.copy(alpha = 0.20f),
                        DeepObsidian.copy(alpha = 0.90f),
                        activeColor.copy(alpha = 0.14f),
                    ),
                ),
            )
            .border(1.5.dp, activeColor.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = (match.currentSeat?.name ?: match.currentTurnColor.displayName).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = activeColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = match.statusBanner,
                style = MaterialTheme.typography.bodyMedium,
                color = PrismWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("ludo_status_banner"),
            )
            if (match.phase == TurnPhase.SELECTING_TOKEN) {
                Text(
                    text = "Rolled ${match.diceValue} • ${match.validTokenIds.size} valid move(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = VictoryGold,
                )
            } else if (canHumanRoll) {
                Text(
                    text = "TAP 3D DICE TO ROLL",
                    style = MaterialTheme.typography.labelSmall,
                    color = VictoryGold,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        LudoDice3D(
            value = match.diceValue,
            isRolling = match.phase == TurnPhase.ROLLING_DICE,
            canRoll = canHumanRoll,
            turnGlowColor = activeColor,
            skin = profile.diceSkin,
            highGraphics3D = highGraphics3D,
            onRollClick = onRollDice,
            size = 66.dp,
        )
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack.copy(alpha = 0.82f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(DeepObsidian)
                .border(1.5.dp, VictoryGold.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                .padding(22.dp),
        ) {
            Text("GAME PAUSED", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
            Text(
                text = "Your offline progress is saved locally automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
            )

            Button(
                onClick = onResume,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VictoryGold, contentColor = SpaceBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("pause_resume_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESUME MATCH", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = NeonCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AUDIO & GRAPHICS", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
            }

            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, tint = PrismWhite)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESTART MATCH", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
            }

            OutlinedButton(
                onClick = onSaveAndExit,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MistSilver.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pause_exit_home_button"),
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, tint = MistSilver)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SAVE & RETURN HOME", style = MaterialTheme.typography.labelLarge, color = MistSilver)
            }
        }
    }
}
