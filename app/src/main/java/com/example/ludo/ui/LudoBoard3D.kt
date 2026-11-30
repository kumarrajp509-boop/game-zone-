package com.example.ludo.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ludo.engine.LudoBoardGeometry
import com.example.ludo.model.BoardTheme
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoGameState
import com.example.ludo.model.LudoToken
import com.example.ludo.model.TokenSkin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private class BoardBurstSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val radiusDp: Float,
    val color: Color,
)

@Composable
fun LudoBoard3D(
    state: LudoGameState,
    theme: BoardTheme,
    tokenSkin: TokenSkin,
    highGraphics3D: Boolean,
    onTokenTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density

    val infiniteTransition = rememberInfiniteTransition(label = "ludo_board_pulse")
    val highlightPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "valid_token_pulse",
    )

    // Particle burst system for captures and home arrivals
    val sparks = remember { mutableListOf<BoardBurstSpark>() }
    var sparkFrameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state.lastBurst?.id) {
        val burst = state.lastBurst ?: return@LaunchedEffect
        val count = if (highGraphics3D) (if (burst.isCelebration) 36 else 22) else 10
        val rng = Random(burst.id * 911L)
        repeat(count) { idx ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = 0.14f + rng.nextFloat() * 0.36f
            sparks.add(
                BoardBurstSpark(
                    x = burst.normX,
                    y = burst.normY,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = 0f,
                    maxLife = 0.45f + rng.nextFloat() * 0.45f,
                    radiusDp = 2.0f + rng.nextFloat() * 2.8f,
                    color = if (idx % 3 == 0) Color(0xFFFFD54F) else burst.color,
                ),
            )
        }
        sparkFrameTick++

        var lastNanos = 0L
        while (sparks.isNotEmpty()) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1e9f).coerceAtMost(0.045f)
                lastNanos = frameNanos
                val iter = sparks.iterator()
                while (iter.hasNext()) {
                    val s = iter.next()
                    s.life += dt
                    if (s.life >= s.maxLife) {
                        iter.remove()
                    } else {
                        s.vx *= 0.94f
                        s.vy *= 0.94f
                        s.x += s.vx * dt
                        s.y += s.vy * dt
                    }
                }
                sparkFrameTick++
            }
        }
    }

    // Group tokens sharing the exact same cell so we can offset stacked pawns cleanly
    val stackedGroups = remember(state.tokens) {
        state.tokens.groupBy { token ->
            val cell = LudoBoardGeometry.cellForToken(token)
            "${(cell.col * 10).toInt()}_${(cell.row * 10).toInt()}"
        }
    }

    val boardTiltX = if (highGraphics3D) 6.5f else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("ludo_board_canvas")
            .semantics { contentDescription = "Classic 3D Ludo game board" },
    ) {
        // 3D Extruded Glossy Frame Depth Underneath
        if (highGraphics3D) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize(0.97f)
                    .graphicsLayer {
                        rotationX = boardTiltX
                        cameraDistance = 15f * density
                        translationY = 10f * density
                    },
            ) {
                val r = 24.dp.toPx()
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.56f),
                    topLeft = Offset(0f, 6.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(theme.frameOuter, Color.Black.copy(alpha = 0.85f))),
                    cornerRadius = CornerRadius(r, r),
                )
            }
        }

        // Main Interactive 3D Glossy Ludo Board
        Canvas(
            modifier = Modifier
                .fillMaxSize(0.97f)
                .graphicsLayer {
                    rotationX = boardTiltX
                    cameraDistance = 15f * density
                }
                .clip(RoundedCornerShape(22.dp))
                .pointerInput(state.tokens, state.validTokenIds) {
                    detectTapGestures { tapOffset ->
                        if (state.validTokenIds.isEmpty()) return@detectTapGestures
                        val pad = size.width * 0.032f
                        val gridDim = size.width - pad * 2f
                        if (gridDim <= 0f) return@detectTapGestures

                        val cellPx = gridDim / LudoBoardGeometry.GRID_SIZE
                        var closestId: String? = null
                        var bestDist = cellPx * 1.45f

                        state.tokens
                            .filter { it.id in state.validTokenIds }
                            .forEach { token ->
                                val (cx, cy) = tokenCanvasCenter(
                                    token = token,
                                    stackedGroups = stackedGroups,
                                    gridOrigin = pad,
                                    cellPx = cellPx,
                                )
                                val d = hypot(tapOffset.x - cx, tapOffset.y - cy)
                                if (d < bestDist) {
                                    bestDist = d
                                    closestId = token.id
                                }
                            }

                        closestId?.let(onTokenTap)
                    }
                },
        ) {
            @Suppress("UNUSED_VARIABLE")
            val tick = sparkFrameTick

            val w = size.width
            val h = size.height
            val framePad = w * 0.032f
            val gridOrigin = framePad
            val gridDim = w - framePad * 2f
            val cell = gridDim / LudoBoardGeometry.GRID_SIZE

            // 1. Glossy outer wooden/crystal bezel frame
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(theme.frameInner, theme.frameOuter, theme.frameInner),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
            )
            drawRoundRect(
                color = theme.accentGold.copy(alpha = 0.72f),
                topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                size = Size(w - 3.dp.toPx(), h - 3.dp.toPx()),
                cornerRadius = CornerRadius(21.dp.toPx(), 21.dp.toPx()),
                style = Stroke(width = 2.dp.toPx()),
            )

            // 2. Inner Board Field Background
            drawRoundRect(
                color = theme.tileLight,
                topLeft = Offset(gridOrigin, gridOrigin),
                size = Size(gridDim, gridDim),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )

            // 3. Draw 52 outer track tiles + safe stars + colored starts
            LudoBoardGeometry.outerTrack.forEachIndexed { trackIdx, gridCell ->
                val x = gridOrigin + gridCell.col * cell
                val y = gridOrigin + gridCell.row * cell
                val startOwner = LudoBoardGeometry.startTrackByColor[trackIdx]
                val isStar = trackIdx in LudoBoardGeometry.starTrackIndices

                val tileColor = when {
                    startOwner != null -> startOwner.primaryColor
                    trackIdx % 2 == 0 -> theme.tileLight
                    else -> theme.tileTint
                }
                drawRect(
                    color = tileColor,
                    topLeft = Offset(x, y),
                    size = Size(cell, cell),
                )
                drawRect(
                    color = theme.gridLine.copy(alpha = 0.65f),
                    topLeft = Offset(x, y),
                    size = Size(cell, cell),
                    style = Stroke(width = 0.85.dp.toPx()),
                )

                // Glowing Safe Zone badge (Star or Start Shield)
                if (startOwner != null || isStar) {
                    val centerPt = Offset(x + cell * 0.5f, y + cell * 0.5f)
                    val glowColor = startOwner?.lightColor ?: theme.accentGold
                    if (highGraphics3D) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = 0.36f + highlightPulse * 0.18f),
                                    Color.Transparent,
                                ),
                                center = centerPt,
                                radius = cell * 0.58f,
                            ),
                            radius = cell * 0.58f,
                            center = centerPt,
                        )
                    }
                    drawFivePointStar(
                        center = centerPt,
                        outerRadius = cell * 0.33f,
                        innerRadius = cell * 0.145f,
                        color = if (startOwner != null) Color.White.copy(alpha = 0.94f) else theme.accentGold,
                    )
                }
            }

            // 4. Draw 4 Colored Home Stretch Lanes (5 tiles each)
            LudoBoardGeometry.homeStretches.forEach { (color, cells) ->
                cells.forEach { gridCell ->
                    val x = gridOrigin + gridCell.col * cell
                    val y = gridOrigin + gridCell.row * cell
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(color.primaryColor, color.darkColor.copy(alpha = 0.85f)),
                            start = Offset(x, y),
                            end = Offset(x + cell, y + cell),
                        ),
                        topLeft = Offset(x, y),
                        size = Size(cell, cell),
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.32f),
                        topLeft = Offset(x, y),
                        size = Size(cell, cell),
                        style = Stroke(width = 0.85.dp.toPx()),
                    )
                }
            }

            // 5. Draw 4 Vibrant Glossy Corner Home Yards with Pedestals & Active Turn Glow
            drawHomeYard(
                color = LudoColor.RED,
                startCol = 0,
                startRow = 0,
                gridOrigin = gridOrigin,
                cell = cell,
                isActiveTurn = state.currentTurnColor == LudoColor.RED,
                pulse = highlightPulse,
                theme = theme,
                highGraphics3D = highGraphics3D,
            )
            drawHomeYard(
                color = LudoColor.GREEN,
                startCol = 9,
                startRow = 0,
                gridOrigin = gridOrigin,
                cell = cell,
                isActiveTurn = state.currentTurnColor == LudoColor.GREEN,
                pulse = highlightPulse,
                theme = theme,
                highGraphics3D = highGraphics3D,
            )
            drawHomeYard(
                color = LudoColor.YELLOW,
                startCol = 9,
                startRow = 9,
                gridOrigin = gridOrigin,
                cell = cell,
                isActiveTurn = state.currentTurnColor == LudoColor.YELLOW,
                pulse = highlightPulse,
                theme = theme,
                highGraphics3D = highGraphics3D,
            )
            drawHomeYard(
                color = LudoColor.BLUE,
                startCol = 0,
                startRow = 9,
                gridOrigin = gridOrigin,
                cell = cell,
                isActiveTurn = state.currentTurnColor == LudoColor.BLUE,
                pulse = highlightPulse,
                theme = theme,
                highGraphics3D = highGraphics3D,
            )

            // 6. Center 3x3 Home Crown Triangles
            drawCenterHomeCrown(
                gridOrigin = gridOrigin,
                cell = cell,
                accentGold = theme.accentGold,
                highGraphics3D = highGraphics3D,
            )

            // 7. Glossy studio sheen diagonally across the board
            if (highGraphics3D) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.14f),
                            0.35f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.14f),
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    ),
                    topLeft = Offset(gridOrigin, gridOrigin),
                    size = Size(gridDim, gridDim),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                )
            }

            // 8. Draw all 3D Tokens (sorted so hopping & valid tokens render cleanly on top!)
            val sortedTokens = state.tokens.sortedWith(
                compareBy<LudoToken> { it.id in state.validTokenIds }
                    .thenBy { it.id == state.hoppingTokenId }
                    .thenBy { LudoBoardGeometry.cellForToken(it).row },
            )

            sortedTokens.forEach { token ->
                val (cx, cy) = tokenCanvasCenter(token, stackedGroups, gridOrigin, cell)
                val isValid = token.id in state.validTokenIds
                val isHopping = token.id == state.hoppingTokenId
                val hopLiftPx = if (isHopping) state.hopFraction * cell * 0.52f else 0f
                val isStacked = (stackedGroups[stackKey(token)]?.size ?: 1) > 1 && !token.isInBase && !token.isFinished
                val baseRadius = cell * if (isStacked) 0.34f else 0.42f

                drawLudoToken3D(
                    center = Offset(cx, cy),
                    radius = baseRadius,
                    hopLiftPx = hopLiftPx,
                    color = token.color,
                    skin = tokenSkin,
                    isValid = isValid,
                    pulse = highlightPulse,
                    highGraphics3D = highGraphics3D,
                )
            }

            // 9. Capture & Home-Arrival Particle Sparks
            sparks.forEach { s ->
                val progress = (s.life / s.maxLife).coerceIn(0f, 1f)
                val alpha = (1f - progress * progress).coerceIn(0f, 1f)
                val px = gridOrigin + s.x * gridDim
                val py = gridOrigin + s.y * gridDim
                val r = s.radiusDp.dp.toPx() * (1f - progress * 0.35f)
                drawCircle(
                    color = s.color.copy(alpha = alpha * 0.36f),
                    radius = r * 2.5f,
                    center = Offset(px, py),
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = r * 0.9f,
                    center = Offset(px, py),
                )
            }
        }
    }
}

private fun stackKey(token: LudoToken): String {
    val cell = LudoBoardGeometry.cellForToken(token)
    return "${(cell.col * 10).toInt()}_${(cell.row * 10).toInt()}"
}

private fun tokenCanvasCenter(
    token: LudoToken,
    stackedGroups: Map<String, List<LudoToken>>,
    gridOrigin: Float,
    cellPx: Float,
): Pair<Float, Float> {
    val gridCell = LudoBoardGeometry.cellForToken(token)
    val baseX = gridOrigin + (gridCell.col + 0.5f) * cellPx
    val baseY = gridOrigin + (gridCell.row + 0.5f) * cellPx

    if (token.isInBase || token.isFinished) return baseX to baseY

    val siblings = stackedGroups[stackKey(token)] ?: return baseX to baseY
    if (siblings.size <= 1) return baseX to baseY

    val idx = siblings.indexOfFirst { it.id == token.id }.coerceAtLeast(0)
    val spread = cellPx * 0.21f
    val offsets = listOf(
        -spread to -spread * 0.7f,
        spread to -spread * 0.7f,
        -spread to spread * 0.7f,
        spread to spread * 0.7f,
    )
    val (ox, oy) = offsets[idx % offsets.size]
    return (baseX + ox) to (baseY + oy)
}

private fun DrawScope.drawHomeYard(
    color: LudoColor,
    startCol: Int,
    startRow: Int,
    gridOrigin: Float,
    cell: Float,
    isActiveTurn: Boolean,
    pulse: Float,
    theme: BoardTheme,
    highGraphics3D: Boolean,
) {
    val x = gridOrigin + startCol * cell
    val y = gridOrigin + startRow * cell
    val yardSize = cell * 6f
    val corner = 12.dp.toPx()

    // Main rich glossy colored yard
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(color.primaryColor, color.darkColor),
            start = Offset(x, y),
            end = Offset(x + yardSize, y + yardSize),
        ),
        topLeft = Offset(x + 1f, y + 1f),
        size = Size(yardSize - 2f, yardSize - 2f),
        cornerRadius = CornerRadius(corner, corner),
    )

    // Animated pulsing glowing rim when it's this player's turn
    if (isActiveTurn) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f + pulse * 0.4f),
            topLeft = Offset(x + 2.dp.toPx(), y + 2.dp.toPx()),
            size = Size(yardSize - 4.dp.toPx(), yardSize - 4.dp.toPx()),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = (2.6f + pulse * 1.4f).dp.toPx()),
        )
    }

    // Inner bright recessed glass/ivory yard tray
    val innerPad = cell * 0.82f
    val innerSize = yardSize - innerPad * 2f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(theme.tileLight, theme.tileTint),
            start = Offset(x + innerPad, y + innerPad),
            end = Offset(x + innerPad + innerSize, y + innerPad + innerSize),
        ),
        topLeft = Offset(x + innerPad, y + innerPad),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
    )

    // 4 Sculpted token base pedestals
    val pedestals = LudoBoardGeometry.basePedestals.getValue(color)
    pedestals.forEach { pCell ->
        val px = gridOrigin + (pCell.col + 0.5f) * cell
        val py = gridOrigin + (pCell.row + 0.5f) * cell
        val r = cell * 0.52f
        if (highGraphics3D) {
            drawCircle(
                color = color.darkColor.copy(alpha = 0.28f),
                radius = r * 1.08f,
                center = Offset(px, py + 2.dp.toPx()),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.lightColor.copy(alpha = 0.55f), color.primaryColor.copy(alpha = 0.9f)),
                center = Offset(px - r * 0.2f, py - r * 0.2f),
                radius = r * 1.2f,
            ),
            radius = r,
            center = Offset(px, py),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 0.72f,
            center = Offset(px, py),
            style = Stroke(width = 1.4.dp.toPx()),
        )
    }
}

private fun DrawScope.drawCenterHomeCrown(
    gridOrigin: Float,
    cell: Float,
    accentGold: Color,
    highGraphics3D: Boolean,
) {
    val left = gridOrigin + 6f * cell
    val top = gridOrigin + 6f * cell
    val right = gridOrigin + 9f * cell
    val bottom = gridOrigin + 9f * cell
    val mid = Offset((left + right) / 2f, (top + bottom) / 2f)

    fun triangle(p1: Offset, p2: Offset, color: LudoColor) {
        val path = Path().apply {
            moveTo(mid.x, mid.y)
            lineTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(color.lightColor, color.primaryColor, color.darkColor),
                start = mid,
                end = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f),
            ),
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.45f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }

    triangle(Offset(left, top), Offset(left, bottom), LudoColor.RED)
    triangle(Offset(left, top), Offset(right, top), LudoColor.GREEN)
    triangle(Offset(right, top), Offset(right, bottom), LudoColor.YELLOW)
    triangle(Offset(left, bottom), Offset(right, bottom), LudoColor.BLUE)

    // Central golden medallion crown seal
    val sealR = cell * 0.62f
    if (highGraphics3D) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentGold.copy(alpha = 0.55f), Color.Transparent),
                center = mid,
                radius = sealR * 1.9f,
            ),
            radius = sealR * 1.9f,
            center = mid,
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7D6), accentGold, Color(0xFFB37D00)),
            center = mid - Offset(sealR * 0.25f, sealR * 0.25f),
            radius = sealR * 1.3f,
        ),
        radius = sealR,
        center = mid,
    )
    drawFivePointStar(
        center = mid,
        outerRadius = sealR * 0.62f,
        innerRadius = sealR * 0.28f,
        color = Color(0xFF4A2C00),
    )
}

private fun DrawScope.drawLudoToken3D(
    center: Offset,
    radius: Float,
    hopLiftPx: Float,
    color: LudoColor,
    skin: TokenSkin,
    isValid: Boolean,
    pulse: Float,
    highGraphics3D: Boolean,
) {
    val liftedCenter = Offset(center.x, center.y - hopLiftPx)

    // 1. Animated glowing valid-move target ring
    if (isValid) {
        val ringR = radius * (1.34f + pulse * 0.28f)
        drawCircle(
            color = Color.White.copy(alpha = 0.35f + pulse * 0.45f),
            radius = ringR,
            center = center,
            style = Stroke(width = 2.6.dp.toPx()),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.lightColor.copy(alpha = 0.48f), Color.Transparent),
                center = center,
                radius = ringR * 1.2f,
            ),
            radius = ringR * 1.2f,
            center = center,
        )
    }

    // 2. Ground cast shadow (shrinks softly while hopping upward)
    val shadowScale = (1f - (hopLiftPx / (radius * 4f))).coerceIn(0.65f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.42f * shadowScale),
        topLeft = Offset(center.x - radius * 0.9f * shadowScale, center.y + radius * 0.22f),
        size = Size(radius * 1.8f * shadowScale, radius * 0.72f * shadowScale),
    )

    // 3. 3D Sculpted Token Body (varies by selected TokenSkin)
    val bodyH = if (highGraphics3D) radius * 0.38f else 0f
    // Metallic rim base
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), color.darkColor),
            start = Offset(liftedCenter.x - radius, liftedCenter.y - radius),
            end = Offset(liftedCenter.x + radius, liftedCenter.y + radius),
        ),
        radius = radius * 1.02f,
        center = Offset(liftedCenter.x, liftedCenter.y + bodyH * 0.35f),
    )

    // Colored glossy dome
    val domeCenter = Offset(liftedCenter.x, liftedCenter.y - bodyH * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, color.lightColor, color.primaryColor, color.darkColor),
            center = domeCenter - Offset(radius * 0.28f, radius * 0.32f),
            radius = radius * 1.35f,
        ),
        radius = radius * 0.88f,
        center = domeCenter,
    )

    // Skin emblem on top of token
    when (skin) {
        TokenSkin.ROYAL_PAWN -> {
            drawCircle(
                color = Color.White.copy(alpha = 0.88f),
                radius = radius * 0.40f,
                center = domeCenter,
                style = Stroke(width = 1.6.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = radius * 0.16f,
                center = domeCenter - Offset(radius * 0.22f, radius * 0.22f),
            )
        }
        TokenSkin.CROWN_GEM -> {
            // Diamond facet gem top
            val r = radius * 0.48f
            val gem = Path().apply {
                moveTo(domeCenter.x, domeCenter.y - r)
                lineTo(domeCenter.x + r, domeCenter.y)
                lineTo(domeCenter.x, domeCenter.y + r)
                lineTo(domeCenter.x - r, domeCenter.y)
                close()
            }
            drawPath(gem, color = Color(0xFFFFF8DC).copy(alpha = 0.92f))
        }
        TokenSkin.NEON_CORE -> {
            drawCircle(
                color = Color.White,
                radius = radius * 0.34f,
                center = domeCenter,
            )
            drawCircle(
                color = color.lightColor,
                radius = radius * 0.56f,
                center = domeCenter,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        TokenSkin.STAR_SHIELD -> {
            drawFivePointStar(
                center = domeCenter,
                outerRadius = radius * 0.50f,
                innerRadius = radius * 0.22f,
                color = Color(0xFFFFF5C2),
            )
        }
    }
}

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
