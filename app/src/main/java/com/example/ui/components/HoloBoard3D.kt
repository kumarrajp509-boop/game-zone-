package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BoardRules
import com.example.game.GameOutcome
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.RenderMode
import com.example.game.WinLine
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.GlassElevatedSurface
import com.example.ui.theme.GlassHighlightWhite
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.IceCyanCore
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SlateDim
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VioletCore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HoloBoard3D(
    state: GameUiState,
    deviceTilt: Offset,
    onCellTap: (Int) -> Unit,
    onTiltUpdate: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val is3D = state.renderMode == RenderMode.HOLO_3D
    val density = LocalDensity.current.density

    var pointerTilt by remember { mutableStateOf(Offset.Zero) }
    var isPointerActive by remember { mutableStateOf(false) }

    // Continuous ambient floating & holographic animation clocks (paused in 2D Lite)
    val infiniteTransition = rememberInfiniteTransition(label = "holo_board_loop")
    val hoverBob by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floating_bob",
    )
    val gridPulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "grid_energy_phase",
    )
    val borderOrbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "border_orbit",
    )

    // Board energy pulse recoil on win or cell placement
    val boardPulseScale = remember { Animatable(1f) }
    val victoryGlowPulse = remember { Animatable(0f) }

    LaunchedEffect(state.lastMoveEvent?.id) {
        if (state.lastMoveEvent != null && is3D) {
            boardPulseScale.snapTo(0.988f)
            boardPulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    LaunchedEffect(state.victoryBurstId) {
        if (state.victoryBurstId > 0L) {
            victoryGlowPulse.snapTo(1f)
            victoryGlowPulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
    }

    // Combine subtle resting 3D incline + device gyro tilt + touch/mouse pointer tilt
    val targetRotX = if (!is3D) {
        0f
    } else {
        val basePitch = 8.5f
        val idleSway = hoverBob * 1.4f
        val gyroPitch = deviceTilt.y * 7.5f
        val pointerPitch = if (isPointerActive) -pointerTilt.y * 13f else 0f
        (basePitch + idleSway + gyroPitch + pointerPitch).coerceIn(-16f, 20f)
    }

    val targetRotY = if (!is3D) {
        0f
    } else {
        val idleYaw = cos(gridPulsePhase * 2f * PI.toFloat()) * 1.8f
        val gyroRoll = deviceTilt.x * 9f
        val pointerYaw = if (isPointerActive) pointerTilt.x * 13f else 0f
        (idleYaw + gyroRoll + pointerYaw).coerceIn(-18f, 18f)
    }

    val animRotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "board_rot_x",
    )
    val animRotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "board_rot_y",
    )

    LaunchedEffect(animRotX, animRotY) {
        onTiltUpdate(animRotX, animRotY)
    }

    val activeAccent = when {
        state.winLine != null -> if (state.winLine.winner == Player.X) NeonCyan else NeonPurple
        state.currentPlayer == Player.X -> NeonCyan
        else -> NeonPurple
    }

    val floatOffsetPx = if (is3D) hoverBob * 7f * density else 0f
    val boardShape = RoundedCornerShape(26.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("holo_board_container")
            .pointerInput(is3D) {
                if (!is3D) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null && size.width > 0 && size.height > 0) {
                            when (event.type) {
                                PointerEventType.Enter,
                                PointerEventType.Move,
                                PointerEventType.Press -> {
                                    val nx = ((change.position.x / size.width) - 0.5f) * 2f
                                    val ny = ((change.position.y / size.height) - 0.5f) * 2f
                                    pointerTilt = Offset(nx.coerceIn(-1f, 1f), ny.coerceIn(-1f, 1f))
                                    isPointerActive = true
                                }
                                PointerEventType.Exit,
                                PointerEventType.Release -> {
                                    isPointerActive = false
                                    pointerTilt = Offset.Zero
                                }
                            }
                        }
                    }
                }
            },
    ) {
        // 1. Floating Holographic Levitation Shadow & Projector Base Glow (3D depth parallax)
        if (is3D) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = -animRotY * 1.2f * density
                        translationY = (24f + animRotX * 0.65f - hoverBob * 3.5f) * density
                        scaleX = 0.94f - hoverBob * 0.015f
                        scaleY = 0.94f - hoverBob * 0.015f
                    },
            ) {
                val corner = 28.dp.toPx()
                // Deep floating ambient drop shadow
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.72f),
                            activeAccent.copy(alpha = 0.16f + victoryGlowPulse.value * 0.2f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.maxDimension * 0.66f,
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                )
                // Projector neon rim halo projected beneath the hovering glass plate
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.22f),
                            NeonPurple.copy(alpha = 0.22f),
                        ),
                    ),
                    topLeft = Offset(size.width * 0.06f, size.height * 0.06f),
                    size = Size(size.width * 0.88f, size.height * 0.88f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 8.dp.toPx()),
                )
            }
        }

        // 2. 3D Extruded Crystal Glass Slab Edge (gives authentic physical glass depth!)
        if (is3D) {
            val slabDepthX = (-animRotY * 0.55f).coerceIn(-10f, 10f) * density
            val slabDepthY = (7.5f + animRotX * 0.32f).coerceIn(3f, 15f) * density

            Canvas(
                modifier = Modifier
                    .fillMaxSize(0.92f)
                    .graphicsLayer {
                        rotationX = animRotX
                        rotationY = animRotY
                        cameraDistance = 13f * density
                        translationX = slabDepthX
                        translationY = floatOffsetPx + slabDepthY
                        scaleX = boardPulseScale.value
                        scaleY = boardPulseScale.value
                    },
            ) {
                val corner = 26.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.34f),
                            DeepObsidian.copy(alpha = 0.92f),
                            NeonPurple.copy(alpha = 0.38f),
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.65f),
                            ElectricBlue.copy(alpha = 0.45f),
                            NeonPurple.copy(alpha = 0.72f),
                        ),
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }

        // 3. Main Floating 3D Holographic Glass Plate
        Box(
            modifier = Modifier
                .fillMaxSize(0.92f)
                .graphicsLayer {
                    rotationX = animRotX
                    rotationY = animRotY
                    cameraDistance = 13f * density
                    translationY = floatOffsetPx
                    scaleX = boardPulseScale.value
                    scaleY = boardPulseScale.value
                }
                .clip(boardShape),
        ) {
            // Layer A: Glassmorphism body, refraction sheen, glowing neon borders, and holographic grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGlassBoardSurface(
                    is3D = is3D,
                    rotX = animRotX,
                    rotY = animRotY,
                    gridPulsePhase = gridPulsePhase,
                    borderOrbitAngle = borderOrbitAngle,
                    activeAccent = activeAccent,
                    victoryPulse = victoryGlowPulse.value,
                )
            }

            // Layer B: Interactive 3x3 Holographic Cells
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            val occupant = state.board[index]
                            val isWinningCell = state.winLine?.indices?.contains(index) == true
                            val isDimmed = state.outcome == GameOutcome.WIN && !isWinningCell && occupant != null
                            val canInteract = occupant == null && !state.isGameOver && !state.isAiThinking

                            HoloBoardCell(
                                index = index,
                                occupant = occupant,
                                currentPlayer = state.currentPlayer,
                                isWinningCell = isWinningCell,
                                isDimmed = isDimmed,
                                canInteract = canInteract,
                                renderMode = state.renderMode,
                                onClick = { onCellTap(index) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            }

            // Layer C: 3D Winning Laser Beam connecting the 3 winning cells
            if (state.winLine != null) {
                WinLaserBeamOverlay(
                    winLine = state.winLine,
                    is3D = is3D,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                )
            }

            // Layer D: Tap Ripples, Board Energy Waves, Placement Sparks, and Victory Celebration Particles
            BoardEffectsOverlay(
                lastMoveEvent = state.lastMoveEvent,
                victoryBurstId = state.victoryBurstId,
                winLine = state.winLine,
                boardResetId = state.boardResetId,
                renderMode = state.renderMode,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HoloBoardCell(
    index: Int,
    occupant: Player?,
    currentPlayer: Player,
    isWinningCell: Boolean,
    isDimmed: Boolean,
    canInteract: Boolean,
    renderMode: RenderMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val coordLabel = BoardRules.cellCoordinates[index]
    val stateLabel = when (occupant) {
        null -> stringResource(R.string.cd_cell_empty)
        Player.X -> stringResource(R.string.cd_cell_x)
        Player.O -> stringResource(R.string.cd_cell_o)
    }
    val cellDescription = stringResource(R.string.cd_board_cell, coordLabel, stateLabel)

    val hoverColor = if (currentPlayer == Player.X) NeonCyan else NeonPurple
    val winColor = if (occupant == Player.X) NeonCyan else NeonPurple

    val highlightAlpha by animateFloatAsState(
        targetValue = when {
            isWinningCell -> 0.30f
            isPressed && canInteract -> 0.28f
            isHovered && canInteract -> 0.16f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 180),
        label = "cell_glow_$index",
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && canInteract) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "cell_scale_$index",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(4.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(16.dp))
            .testTag("cell_$index")
            .semantics { contentDescription = cellDescription }
            .clickable(
                enabled = canInteract,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = hoverColor),
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        // Cell selection glow / winning cell luminous aura
        if (highlightAlpha > 0.005f) {
            val activeColor = if (isWinningCell) winColor else hoverColor
            Canvas(modifier = Modifier.fillMaxSize()) {
                val corner = 16.dp.toPx()
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeColor.copy(alpha = highlightAlpha * 1.15f),
                            activeColor.copy(alpha = highlightAlpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.maxDimension * 0.75f,
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                )
                drawRoundRect(
                    color = activeColor.copy(alpha = (highlightAlpha * 2.2f).coerceAtMost(0.9f)),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = if (isWinningCell) 2.dp.toPx() else 1.2.dp.toPx()),
                )
            }
        }

        // Subtle holographic coordinate micro-marker on empty cells
        if (occupant == null) {
            Text(
                text = coordLabel,
                style = MaterialTheme.typography.labelSmall,
                color = SlateDim.copy(alpha = if (isHovered || isPressed) 0.72f else 0.28f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp),
            )
        } else {
            HoloSymbolView(
                player = occupant,
                isWinningCell = isWinningCell,
                isDimmed = isDimmed,
                renderMode = renderMode,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun DrawScope.drawGlassBoardSurface(
    is3D: Boolean,
    rotX: Float,
    rotY: Float,
    gridPulsePhase: Float,
    borderOrbitAngle: Float,
    activeAccent: Color,
    victoryPulse: Float,
) {
    val w = size.width
    val h = size.height
    val corner = 26.dp.toPx()

    // 1. Translucent crystal glass base fill (glassmorphism depth)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                GlassElevatedSurface.copy(alpha = if (is3D) 0.74f else 0.88f),
                GlassPanelSurface.copy(alpha = if (is3D) 0.62f else 0.84f),
                DeepObsidian.copy(alpha = if (is3D) 0.78f else 0.90f),
            ),
            start = Offset.Zero,
            end = Offset(w, h),
        ),
        cornerRadius = CornerRadius(corner, corner),
    )

    // 2. Internal chromatic refraction pools (cyan top-left, purple bottom-right)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                NeonCyan.copy(alpha = 0.16f + victoryPulse * 0.18f),
                Color.Transparent,
            ),
            center = Offset(w * 0.14f, h * 0.14f),
            radius = w * 0.62f,
        ),
        radius = w * 0.62f,
        center = Offset(w * 0.14f, h * 0.14f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                NeonPurple.copy(alpha = 0.17f + victoryPulse * 0.18f),
                Color.Transparent,
            ),
            center = Offset(w * 0.86f, h * 0.86f),
            radius = w * 0.65f,
        ),
        radius = w * 0.65f,
        center = Offset(w * 0.86f, h * 0.86f),
    )

    // 3. Dynamic specular glass reflection band that shifts with 3D tilt angle!
    if (is3D) {
        val glareShiftX = (rotY / 18f) * w * 0.28f
        val glareShiftY = (-rotX / 18f) * h * 0.22f
        drawRoundRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.34f to Color.Transparent,
                    0.46f to GlassHighlightWhite.copy(alpha = 0.16f),
                    0.51f to Color.White.copy(alpha = 0.24f),
                    0.57f to GlassHighlightWhite.copy(alpha = 0.08f),
                    0.70f to Color.Transparent,
                    1.0f to Color.Transparent,
                ),
                start = Offset(-w * 0.2f + glareShiftX, -h * 0.2f + glareShiftY),
                end = Offset(w * 1.15f + glareShiftX, h * 1.15f + glareShiftY),
            ),
            cornerRadius = CornerRadius(corner, corner),
        )

        // Subtle holographic scanlines across the glass
        val scanStep = 7.dp.toPx()
        var yPos = 0f
        while (yPos < h) {
            drawLine(
                color = IceCyanCore.copy(alpha = 0.025f),
                start = Offset(0f, yPos),
                end = Offset(w, yPos),
                strokeWidth = 1f,
            )
            yPos += scanStep
        }
    }

    // 4. Victory board-wide holographic energy pulse flash
    if (victoryPulse > 0.01f) {
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeAccent.copy(alpha = victoryPulse * 0.34f),
                    VictoryGold.copy(alpha = victoryPulse * 0.14f),
                    Color.Transparent,
                ),
                center = center,
                radius = w * (0.35f + (1f - victoryPulse) * 0.85f),
            ),
            cornerRadius = CornerRadius(corner, corner),
        )
    }

    // 5. Animated Holographic 3x3 Grid Lines + Traveling Energy Pulses
    val pad = 16.dp.toPx()
    val innerLeft = pad
    val innerTop = pad
    val innerRight = w - pad
    val innerBottom = h - pad
    val cellW = (innerRight - innerLeft) / 3f
    val cellH = (innerBottom - innerTop) / 3f

    val vLines = listOf(innerLeft + cellW, innerLeft + cellW * 2f)
    val hLines = listOf(innerTop + cellH, innerTop + cellH * 2f)

    vLines.forEachIndexed { idx, x ->
        val start = Offset(x, innerTop)
        val end = Offset(x, innerBottom)
        // Wide soft plasma aura
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    NeonCyan.copy(alpha = 0.24f),
                    NeonPurple.copy(alpha = 0.24f),
                    Color.Transparent,
                ),
                startY = innerTop,
                endY = innerBottom,
            ),
            start = start,
            end = end,
            strokeWidth = 7.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Sharp luminous core line
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.25f),
                    NeonCyan.copy(alpha = 0.82f),
                    NeonPurple.copy(alpha = 0.82f),
                    NeonPurple.copy(alpha = 0.25f),
                ),
                startY = innerTop,
                endY = innerBottom,
            ),
            start = start,
            end = end,
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Animated traveling energy packet along vertical grid line
        if (is3D) {
            val packetPos = ((gridPulsePhase + idx * 0.5f) % 1f)
            val py = innerTop + (innerBottom - innerTop) * packetPos
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        NeonCyan.copy(alpha = 0.5f),
                        Color.Transparent,
                    ),
                    center = Offset(x, py),
                    radius = 10.dp.toPx(),
                ),
                radius = 10.dp.toPx(),
                center = Offset(x, py),
            )
        }
    }

    hLines.forEachIndexed { idx, y ->
        val start = Offset(innerLeft, y)
        val end = Offset(innerRight, y)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    NeonCyan.copy(alpha = 0.24f),
                    NeonPurple.copy(alpha = 0.24f),
                    Color.Transparent,
                ),
                startX = innerLeft,
                endX = innerRight,
            ),
            start = start,
            end = end,
            strokeWidth = 7.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.25f),
                    NeonCyan.copy(alpha = 0.82f),
                    NeonPurple.copy(alpha = 0.82f),
                    NeonPurple.copy(alpha = 0.25f),
                ),
                startX = innerLeft,
                endX = innerRight,
            ),
            start = start,
            end = end,
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        if (is3D) {
            val packetPos = ((1f - gridPulsePhase + idx * 0.45f) % 1f)
            val px = innerLeft + (innerRight - innerLeft) * packetPos
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        NeonPurple.copy(alpha = 0.5f),
                        Color.Transparent,
                    ),
                    center = Offset(px, y),
                    radius = 10.dp.toPx(),
                ),
                radius = 10.dp.toPx(),
                center = Offset(px, y),
            )
        }
    }

    // Glowing holographic grid intersection nodes
    for (x in vLines) {
        for (y in hLines) {
            drawCircle(
                color = IceCyanCore.copy(alpha = 0.9f),
                radius = 2.6.dp.toPx(),
                center = Offset(x, y),
            )
            drawCircle(
                color = activeAccent.copy(alpha = 0.38f),
                radius = 7.5.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }

    // 6. Dual Neon Blue & Purple Glowing Perimeter Borders + Orbiting Specular Beam
    val orbitRad = borderOrbitAngle * PI.toFloat() / 180f
    val borderStart = if (is3D) {
        Offset(w * 0.5f + cos(orbitRad) * w * 0.65f, h * 0.5f + sin(orbitRad) * h * 0.65f)
    } else {
        Offset.Zero
    }
    val borderEnd = if (is3D) {
        Offset(w * 0.5f - cos(orbitRad) * w * 0.65f, h * 0.5f - sin(orbitRad) * h * 0.65f)
    } else {
        Offset(w, h)
    }

    // Soft outer border bloom
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                NeonCyan.copy(alpha = 0.46f + victoryPulse * 0.3f),
                ElectricBlue.copy(alpha = 0.25f),
                NeonPurple.copy(alpha = 0.52f + victoryPulse * 0.3f),
            ),
            start = borderStart,
            end = borderEnd,
        ),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 6.dp.toPx()),
    )

    // Crisp neon prism glass rim
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                IceCyanCore,
                NeonCyan,
                NeonPurple,
                ElectricMagenta,
                VioletCore,
            ),
            start = borderStart,
            end = borderEnd,
        ),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 2.dp.toPx()),
    )

    // Inner glass bevel hairline highlight
    val bevelInset = 3.dp.toPx()
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.Transparent,
                Color.White.copy(alpha = 0.14f),
            ),
        ),
        topLeft = Offset(bevelInset, bevelInset),
        size = Size(w - bevelInset * 2f, h - bevelInset * 2f),
        cornerRadius = CornerRadius(corner - bevelInset, corner - bevelInset),
        style = Stroke(width = 1.dp.toPx()),
    )
}

@Composable
private fun WinLaserBeamOverlay(
    winLine: WinLine,
    is3D: Boolean,
    modifier: Modifier = Modifier,
) {
    val beamProgress = remember(winLine) { Animatable(0f) }

    LaunchedEffect(winLine) {
        beamProgress.snapTo(0f)
        beamProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "win_laser_pulse")
    val beamFlicker by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 460, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "laser_flicker",
    )

    val beamColor = if (winLine.winner == Player.X) NeonCyan else NeonPurple
    val hotCore = if (winLine.winner == Player.X) IceCyanCore else VioletCore

    Canvas(modifier = modifier) {
        val cellW = size.width / 3f
        val cellH = size.height / 3f

        fun centerOf(index: Int): Offset {
            val col = index % 3
            val row = index / 3
            return Offset((col + 0.5f) * cellW, (row + 0.5f) * cellH)
        }

        val rawStart = centerOf(winLine.startIndex)
        val rawEnd = centerOf(winLine.endIndex)

        // Extend laser slightly past the first and third symbols for dramatic projection
        val dx = rawEnd.x - rawStart.x
        val dy = rawEnd.y - rawStart.y
        val start = Offset(rawStart.x - dx * 0.12f, rawStart.y - dy * 0.12f)
        val end = Offset(rawEnd.x + dx * 0.12f, rawEnd.y + dy * 0.12f)

        val currentEnd = Offset(
            start.x + (end.x - start.x) * beamProgress.value,
            start.y + (end.y - start.y) * beamProgress.value,
        )

        val baseStroke = 8.dp.toPx()

        // 3D depth cast shadow of the hovering laser beam onto the glass surface
        if (is3D) {
            val shadowShift = Offset(5.dp.toPx(), 7.dp.toPx())
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = start + shadowShift,
                end = currentEnd + shadowShift,
                strokeWidth = baseStroke * 1.4f,
                cap = StrokeCap.Round,
            )
        }

        // Wide outer plasma bloom
        drawLine(
            color = beamColor.copy(alpha = (0.34f * beamFlicker).coerceAtMost(0.65f)),
            start = start,
            end = currentEnd,
            strokeWidth = baseStroke * 3.6f * beamFlicker,
            cap = StrokeCap.Round,
        )

        // Intense mid neon sheath
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(beamColor, VictoryGold.copy(alpha = 0.85f), beamColor),
                start = start,
                end = end,
            ),
            start = start,
            end = currentEnd,
            strokeWidth = baseStroke * 1.55f,
            cap = StrokeCap.Round,
        )

        // Blazing white-hot laser core
        drawLine(
            color = Color.White,
            start = start,
            end = currentEnd,
            strokeWidth = baseStroke * 0.62f,
            cap = StrokeCap.Round,
        )

        // Luminous energy emitter orbs at both ends
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, hotCore, beamColor.copy(alpha = 0.4f), Color.Transparent),
                center = start,
                radius = baseStroke * 2.4f,
            ),
            radius = baseStroke * 2.4f,
            center = start,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, hotCore, beamColor.copy(alpha = 0.45f), Color.Transparent),
                center = currentEnd,
                radius = baseStroke * 2.8f,
            ),
            radius = baseStroke * 2.8f,
            center = currentEnd,
        )
    }
}
