package com.example.arrowpuzzle.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.arrowpuzzle.ArrowSessionState
import com.example.arrowpuzzle.engine.ArrowShapeTemplates
import com.example.arrowpuzzle.model.ArrowAnimal
import com.example.arrowpuzzle.model.ArrowBoardTheme
import com.example.arrowpuzzle.model.ArrowDir
import com.example.arrowpuzzle.model.ArrowPiece
import com.example.arrowpuzzle.model.ArrowPuzzleBoard
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

/**
 * 60 FPS interactive Arrow Puzzle board with smooth rounded polyline snakes,
 * crisp arrowheads, fading silhouette underlay, slide-out animations, bump shakes,
 * golden hint highlight, pinch-to-zoom, and generous touch-friendly hit detection.
 */
@Composable
fun ArrowBoardCanvas(
    session: ArrowSessionState,
    theme: ArrowBoardTheme,
    onArrowTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestSession by rememberUpdatedState(session)
    val latestOnTap by rememberUpdatedState(onArrowTap)

    var zoomScale by remember(session.board.spec.levelNumber, session.board.spec.seed) { mutableFloatStateOf(1f) }
    var panOffset by remember(session.board.spec.levelNumber, session.board.spec.seed) { mutableStateOf(Offset.Zero) }

    val infinite = rememberInfiniteTransition(label = "arrow_hint_pulse")
    val hintPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hint_pulse",
    )

    val gridW = session.board.spec.gridWidth
    val gridH = session.board.spec.gridHeight

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(theme.boardBg)
            .border(
                width = 1.5.dp,
                color = if (theme.isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(24.dp),
            )
            .testTag("arrow_puzzle_board_canvas"),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(gridW, gridH) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextZoom = (zoomScale * zoom).coerceIn(1f, 2.8f)
                        zoomScale = nextZoom
                        if (nextZoom <= 1.02f) {
                            panOffset = Offset.Zero
                        } else {
                            val maxPanX = size.width * (nextZoom - 1f) * 0.55f
                            val maxPanY = size.height * (nextZoom - 1f) * 0.55f
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY),
                            )
                        }
                    }
                }
                .pointerInput(gridW, gridH) {
                    detectTapGestures { tapOffset ->
                        val s = latestSession
                        val pad = minOf(size.width, size.height) * 0.065f
                        val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
                        val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
                        val cell = minOf(usableW / gridW, usableH / gridH)
                        val originX = (size.width - cell * gridW) / 2f
                        val originY = (size.height - cell * gridH) / 2f

                        // Un-transform tap coordinates for zoom & pan
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val worldX = (tapOffset.x - cx - panOffset.x) / zoomScale + cx
                        val worldY = (tapOffset.y - cy - panOffset.y) / zoomScale + cy

                        val hitId = findTappedArrowId(
                            tapX = worldX,
                            tapY = worldY,
                            arrows = s.remainingArrows,
                            originX = originX,
                            originY = originY,
                            cell = cell,
                        )
                        if (hitId != null) {
                            latestOnTap(hitId)
                        }
                    }
                },
        ) {
            val pad = size.minDimension * 0.065f
            val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
            val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
            val baseCell = minOf(usableW / gridW, usableH / gridH)
            val cell = baseCell * zoomScale

            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseOriginX = (size.width - baseCell * gridW) / 2f
            val baseOriginY = (size.height - baseCell * gridH) / 2f

            fun cellCenter(row: Int, col: Int): Offset {
                val bx = baseOriginX + (col + 0.5f) * baseCell
                val by = baseOriginY + (row + 0.5f) * baseCell
                return Offset(
                    x = (bx - cx) * zoomScale + cx + panOffset.x,
                    y = (by - cy) * zoomScale + cy + panOffset.y,
                )
            }

            // 1. Subtle fading silhouette underlay (gradually disappears as arrows are cleared!)
            val remainFrac = 1f - session.progressFraction
            if (!session.board.spec.isHiddenShape && remainFrac > 0.02f) {
                val primaryTint = (session.board.spec.animal?.primaryColor ?: Color(0xFF6366F1))
                    .copy(alpha = (if (theme.isDark) 0.16f else 0.11f) * remainFrac)
                val secondaryTint = (session.board.spec.animal?.secondaryColor ?: Color(0xFF0EA5E9))
                    .copy(alpha = (if (theme.isDark) 0.20f else 0.14f) * remainFrac)

                val boxInset = cell * 0.08f
                val corner = CornerRadius(cell * 0.24f, cell * 0.24f)
                session.board.primaryMask.forEach { pt ->
                    val center = cellCenter(pt.row, pt.col)
                    drawRoundRect(
                        color = primaryTint,
                        topLeft = Offset(center.x - cell / 2f + boxInset, center.y - cell / 2f + boxInset),
                        size = Size(cell - boxInset * 2f, cell - boxInset * 2f),
                        cornerRadius = corner,
                    )
                }
                session.board.secondaryMask.forEach { pt ->
                    val center = cellCenter(pt.row, pt.col)
                    drawRoundRect(
                        color = secondaryTint,
                        topLeft = Offset(center.x - cell / 2f + boxInset, center.y - cell / 2f + boxInset),
                        size = Size(cell - boxInset * 2f, cell - boxInset * 2f),
                        cornerRadius = corner,
                    )
                }
            }

            // 2. Active arrows on board
            val strokeWidth = (cell * 0.30f).coerceIn(3.5f, 16f)
            val bump = session.blockedBump

            for (arrow in session.remainingArrows) {
                val isHinted = session.hintedArrowId == arrow.id
                val isBumped = bump != null && bump.arrowId == arrow.id
                val bumpShift = if (isBumped) {
                    val wave = sin(bump!!.progress * PI).toFloat()
                    Offset(
                        x = arrow.activeMoveDir.dc * cell * 0.26f * wave,
                        y = arrow.activeMoveDir.dr * cell * 0.26f * wave,
                    )
                } else {
                    Offset.Zero
                }

                val baseColor = when {
                    isBumped -> Color(0xFFEF4444)
                    theme.isDark && arrow.colorHex == 0xFF1E293B -> Color(0xFFE2E8F0)
                    else -> Color(arrow.colorHex)
                }

                if (isHinted) {
                    drawArrowPolyline(
                        arrow = arrow,
                        cellCenter = ::cellCenter,
                        shift = bumpShift,
                        color = Color(0xFFF59E0B).copy(alpha = 0.45f * hintPulse),
                        strokeWidth = strokeWidth * 2.15f,
                        cellSize = cell,
                        drawShadow = false,
                        isDark = theme.isDark,
                    )
                }

                drawArrowPolyline(
                    arrow = arrow,
                    cellCenter = ::cellCenter,
                    shift = bumpShift,
                    color = if (isHinted) Color(0xFFF59E0B) else baseColor,
                    strokeWidth = strokeWidth,
                    cellSize = cell,
                    drawShadow = !theme.isDark,
                    isDark = theme.isDark,
                )
            }

            // 3. Smoothly gliding escaped arrows + subtle sparkle trail
            for (sliding in session.slidingOut) {
                val eased = sliding.progress * sliding.progress
                val travel = eased * cell * (maxOf(gridW, gridH) * 0.72f)
                val dir = sliding.piece.activeMoveDir
                val shift = Offset(dir.dc * travel, dir.dr * travel)
                val alpha = (1f - sliding.progress).coerceIn(0f, 1f)
                val color = if (theme.isDark && sliding.piece.colorHex == 0xFF1E293B) {
                    Color(0xFF38BDF8)
                } else {
                    Color(sliding.piece.colorHex)
                }

                drawArrowPolyline(
                    arrow = sliding.piece,
                    cellCenter = ::cellCenter,
                    shift = shift,
                    color = color.copy(alpha = alpha),
                    strokeWidth = strokeWidth,
                    cellSize = cell,
                    drawShadow = false,
                    isDark = theme.isDark,
                )

                // Subtle sparkle dots trailing behind the exiting arrow
                val originPt = cellCenter(sliding.piece.activeExitOrigin.row, sliding.piece.activeExitOrigin.col)
                for (k in 0..2) {
                    val sp = (sliding.progress - k * 0.14f).coerceIn(0f, 1f)
                    val sPos = Offset(
                        x = originPt.x + dir.dc * sp * cell * 2.2f + (k - 1) * cell * 0.16f,
                        y = originPt.y + dir.dr * sp * cell * 2.2f + (1 - k) * cell * 0.14f,
                    )
                    drawCircle(
                        color = color.copy(alpha = alpha * 0.65f),
                        radius = (cell * 0.11f * (1f - sp)).coerceAtLeast(1.5f),
                        center = sPos,
                    )
                }
            }
        }

        if (zoomScale > 1.06f) {
            Surface(
                onClick = {
                    zoomScale = 1f
                    panOffset = Offset.Zero
                },
                shape = RoundedCornerShape(12.dp),
                color = if (theme.isDark) Color(0xFF1E293B) else Color(0xFF0F172A).copy(alpha = 0.82f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            ) {
                Text(
                    text = "Reset Zoom (${String.format("%.1f", zoomScale)}×)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawArrowPolyline(
    arrow: ArrowPiece,
    cellCenter: (Int, Int) -> Offset,
    shift: Offset,
    color: Color,
    strokeWidth: Float,
    cellSize: Float,
    drawShadow: Boolean,
    isDark: Boolean,
) {
    if (arrow.cells.size < 2) return
    val pts = arrow.cells.map { cellCenter(it.row, it.col) + shift }

    // Shorten the very last point slightly so the sharp triangular arrowhead tip aligns cleanly inside the head cell
    val tipDir = arrow.exitDir
    val headTip = pts.last() + Offset(tipDir.dc * cellSize * 0.26f, tipDir.dr * cellSize * 0.26f)
    val shaftEnd = pts.last() - Offset(tipDir.dc * cellSize * 0.10f, tipDir.dr * cellSize * 0.10f)

    val path = Path().apply {
        moveTo(pts.first().x, pts.first().y)
        if (pts.size == 2) {
            lineTo(shaftEnd.x, shaftEnd.y)
        } else {
            // Smooth rounded corners at every 90-degree bend like Screenshot 1 & 3
            val cornerR = cellSize * 0.30f
            for (i in 1 until pts.lastIndex) {
                val prev = pts[i - 1]
                val curr = pts[i]
                val next = if (i == pts.lastIndex - 1) shaftEnd else pts[i + 1]
                val d1 = hypot(curr.x - prev.x, curr.y - prev.y).coerceAtLeast(1f)
                val d2 = hypot(next.x - curr.x, next.y - curr.y).coerceAtLeast(1f)
                val r1 = minOf(cornerR, d1 * 0.45f)
                val r2 = minOf(cornerR, d2 * 0.45f)
                val before = Offset(
                    curr.x - (curr.x - prev.x) / d1 * r1,
                    curr.y - (curr.y - prev.y) / d1 * r1,
                )
                val after = Offset(
                    curr.x + (next.x - curr.x) / d2 * r2,
                    curr.y + (next.y - curr.y) / d2 * r2,
                )
                lineTo(before.x, before.y)
                quadraticTo(curr.x, curr.y, after.x, after.y)
            }
            lineTo(shaftEnd.x, shaftEnd.y)
        }
    }

    if (drawShadow) {
        val shadowShift = Offset(0f, strokeWidth * 0.25f)
        val shadowPath = Path().apply {
            addPath(path, shadowShift)
        }
        drawPath(
            path = shadowPath,
            color = Color(0xFF0F172A).copy(alpha = 0.12f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Crisp filled triangular arrowhead at headTip
    val headLen = (cellSize * 0.42f).coerceAtLeast(strokeWidth * 1.45f)
    val headHalfW = (cellSize * 0.28f).coerceAtLeast(strokeWidth * 0.98f)
    val ux = tipDir.dc.toFloat()
    val uy = tipDir.dr.toFloat()
    val px = -uy
    val py = ux

    val baseCenter = Offset(headTip.x - ux * headLen, headTip.y - uy * headLen)
    val leftWing = Offset(baseCenter.x + px * headHalfW, baseCenter.y + py * headHalfW)
    val rightWing = Offset(baseCenter.x - px * headHalfW, baseCenter.y - py * headHalfW)

    val headPath = Path().apply {
        moveTo(headTip.x, headTip.y)
        lineTo(leftWing.x, leftWing.y)
        lineTo(rightWing.x, rightWing.y)
        close()
    }
    drawPath(headPath, color = color)

    // In Reverse Direction Challenge, render a sleek ring at the tail so the player clearly sees tail-escape mode
    if (arrow.isReverseMode) {
        drawCircle(
            color = if (isDark) Color(0xFF0A1024) else Color.White,
            radius = strokeWidth * 0.42f,
            center = pts.first(),
        )
        drawCircle(
            color = color,
            radius = strokeWidth * 0.60f,
            center = pts.first(),
            style = Stroke(width = (strokeWidth * 0.24f).coerceAtLeast(1.5f)),
        )
    }
}

private fun findTappedArrowId(
    tapX: Float,
    tapY: Float,
    arrows: List<ArrowPiece>,
    originX: Float,
    originY: Float,
    cell: Float,
): Int? {
    var bestId: Int? = null
    var bestDist = cell * 0.78f // generous finger-friendly snap radius

    for (arrow in arrows) {
        val pts = arrow.cells
        for (i in 0 until pts.size) {
            val ax = originX + (pts[i].col + 0.5f) * cell
            val ay = originY + (pts[i].row + 0.5f) * cell
            val dPoint = hypot(tapX - ax, tapY - ay)
            if (dPoint < bestDist) {
                bestDist = dPoint
                bestId = arrow.id
            }
            if (i + 1 < pts.size) {
                val bx = originX + (pts[i + 1].col + 0.5f) * cell
                val by = originY + (pts[i + 1].row + 0.5f) * cell
                val dSeg = pointToSegmentDistance(tapX, tapY, ax, ay, bx, by)
                if (dSeg < bestDist) {
                    bestDist = dSeg
                    bestId = arrow.id
                }
            }
        }
    }
    return bestId
}

private fun pointToSegmentDistance(
    px: Float,
    py: Float,
    ax: Float,
    ay: Float,
    bx: Float,
    by: Float,
): Float {
    val dx = bx - ax
    val dy = by - ay
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.0001f) return hypot(px - ax, py - ay)
    val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (ax + t * dx), py - (ay + t * dy))
}

/**
 * Animated Animal / Shape Silhouette Reveal Canvas shown on Level Victory!
 */
@Composable
fun AnimalVictoryRevealCanvas(
    board: ArrowPuzzleBoard,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "animal_reveal")
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer",
    )

    val animal = board.spec.animal
    val primaryCol = animal?.primaryColor ?: Color(0xFF2563EB)
    val secondaryCol = animal?.secondaryColor ?: Color(0xFF7C3AED)
    val gridW = board.spec.gridWidth
    val gridH = board.spec.gridHeight

    Canvas(modifier = modifier) {
        val pad = size.minDimension * 0.08f
        val cell = minOf((size.width - pad * 2f) / gridW, (size.height - pad * 2f) / gridH)
        val ox = (size.width - cell * gridW) / 2f
        val oy = (size.height - cell * gridH) / 2f
        val inset = cell * 0.10f
        val radius = CornerRadius(cell * 0.30f, cell * 0.30f)

        // Glowing backdrop aura
        drawCircle(
            color = primaryCol.copy(alpha = 0.14f + 0.08f * shimmer),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width / 2f, size.height / 2f),
        )

        board.primaryMask.forEach { pt ->
            drawRoundRect(
                color = primaryCol.copy(alpha = 0.86f + 0.14f * shimmer),
                topLeft = Offset(ox + pt.col * cell + inset, oy + pt.row * cell + inset),
                size = Size(cell - inset * 2f, cell - inset * 2f),
                cornerRadius = radius,
            )
        }
        board.secondaryMask.forEach { pt ->
            drawRoundRect(
                color = secondaryCol,
                topLeft = Offset(ox + pt.col * cell + inset, oy + pt.row * cell + inset),
                size = Size(cell - inset * 2f, cell - inset * 2f),
                cornerRadius = radius,
            )
        }
    }
}

/**
 * Crisp high-DPI Compose Canvas hero illustration for the Game Zone Hub Card:
 * Colorful snake arrows forming a Butterfly silhouette on a clean light lavender studio background.
 */
@Composable
fun ArrowHubHeroArt(modifier: Modifier = Modifier) {
    val butterfly = remember { ArrowShapeTemplates.animalShape(ArrowAnimal.BUTTERFLY, 16, 12) }
    val palette = listOf(
        Color(0xFF7C3AED),
        Color(0xFF2563EB),
        Color(0xFFEC4899),
        Color(0xFF0D9488),
        Color(0xFFF59E0B),
    )

    Canvas(
        modifier = modifier.background(Color(0xFFF3EFFB)),
    ) {
        val gridW = 16
        val gridH = 12
        val cell = minOf(size.width * 0.78f / gridW, size.height * 0.86f / gridH)
        val ox = (size.width - cell * gridW) / 2f
        val oy = (size.height - cell * gridH) / 2f

        // Soft decorative background glow
        drawCircle(
            color = Color(0xFF7C3AED).copy(alpha = 0.10f),
            radius = size.minDimension * 0.65f,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
        )

        val all = (butterfly.primary + butterfly.secondary + butterfly.accent).sortedWith(compareBy({ it.row }, { it.col }))
        all.forEachIndexed { idx, pt ->
            val cx = ox + (pt.col + 0.5f) * cell
            val cy = oy + (pt.row + 0.5f) * cell
            val col = palette[(pt.row + pt.col + idx) % palette.size]
            val dir = ArrowDir.entries[(pt.row * 3 + pt.col) % 4]
            val len = cell * 0.34f
            val sx = cx - dir.dc * len
            val sy = cy - dir.dr * len
            val ex = cx + dir.dc * len
            val ey = cy + dir.dr * len
            drawLine(
                color = col,
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = (cell * 0.26f).coerceAtLeast(2.5f),
                cap = StrokeCap.Round,
            )
            // Small arrowhead triangle
            val ux = dir.dc.toFloat()
            val uy = dir.dr.toFloat()
            val px = -uy
            val py = ux
            val tip = Offset(ex + ux * cell * 0.14f, ey + uy * cell * 0.14f)
            val base = Offset(tip.x - ux * cell * 0.28f, tip.y - uy * cell * 0.28f)
            val head = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(base.x + px * cell * 0.20f, base.y + py * cell * 0.20f)
                lineTo(base.x - px * cell * 0.20f, base.y - py * cell * 0.20f)
                close()
            }
            drawPath(head, color = col)
        }
    }
}
