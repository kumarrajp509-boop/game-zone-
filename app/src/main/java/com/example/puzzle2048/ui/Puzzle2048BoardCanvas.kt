package com.example.puzzle2048.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.performance.LocalPerformanceSettings
import com.example.puzzle2048.model.Direction2048
import com.example.puzzle2048.model.Tile2048
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 60 FPS GPU-accelerated Canvas renderer for 2048 Puzzle Master.
 * - Zero per-frame Paint/Brush leaks
 * - Smooth sliding from (fromRow, fromCol) -> (row, col)
 * - Pop-in scale animation for newly spawned tiles
 * - Springy bounce pulse for merged tiles + golden burst particles for 2048+
 * - Crisp single-gesture swipe detection with zero double-triggering
 */
@Composable
fun Puzzle2048BoardCanvas(
    gridSize: Int,
    tiles: List<Tile2048>,
    moveAnimToken: Long,
    palette: Puzzle2048Palette,
    interactionEnabled: Boolean,
    onSwipe: (Direction2048) -> Unit,
    modifier: Modifier = Modifier,
) {
    val perf = LocalPerformanceSettings.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val currentEnabled by rememberUpdatedState(interactionEnabled)

    // Animation progress: 0f -> 1f over 135ms on every move
    val animProgress = remember { Animatable(1f) }
    LaunchedEffect(moveAnimToken) {
        if (perf.reduceAnimations) {
            animProgress.snapTo(1f)
        } else {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 135, easing = FastOutSlowInEasing),
            )
        }
    }

    // Load Sora Bold typeface once and reuse a single Paint instance across frames
    val soraTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.sora) }.getOrNull() ?: Typeface.DEFAULT_BOLD
    }
    val textPaint = remember(soraTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(soraTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val highlightStroke = remember { Stroke(width = 2.2f) }

    val swipeThresholdPx = with(density) { 26.dp.toPx() }
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(palette.boardOuterBg)
            .border(1.5.dp, palette.boardOuterBorder, shape)
            .testTag("puzzle_2048_board")
            .pointerInput(swipeThresholdPx) {
                var accumX = 0f
                var accumY = 0f
                var triggered = false
                detectDragGestures(
                    onDragStart = {
                        accumX = 0f
                        accumY = 0f
                        triggered = false
                    },
                    onDragEnd = {
                        accumX = 0f
                        accumY = 0f
                        triggered = false
                    },
                    onDragCancel = {
                        accumX = 0f
                        accumY = 0f
                        triggered = false
                    },
                    onDrag = { change, dragAmount ->
                        if (!currentEnabled) return@detectDragGestures
                        change.consume()
                        if (triggered) return@detectDragGestures
                        accumX += dragAmount.x
                        accumY += dragAmount.y
                        val absX = abs(accumX)
                        val absY = abs(accumY)
                        if (absX >= swipeThresholdPx || absY >= swipeThresholdPx) {
                            triggered = true
                            val dir = if (absX > absY) {
                                if (accumX > 0f) Direction2048.RIGHT else Direction2048.LEFT
                            } else {
                                if (accumY > 0f) Direction2048.DOWN else Direction2048.UP
                            }
                            currentOnSwipe(dir)
                        }
                    },
                )
            }
            .padding(10.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalSize = minOf(size.width, size.height)
            val gap = when (gridSize) {
                3 -> totalSize * 0.036f
                5 -> totalSize * 0.022f
                else -> totalSize * 0.028f
            }
            val cellSize = (totalSize - gap * (gridSize + 1)) / gridSize
            val cornerPx = cellSize * 0.19f
            val cornerRadius = CornerRadius(cornerPx, cornerPx)

            // 1. Draw empty grid slots
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val left = gap + c * (cellSize + gap)
                    val top = gap + r * (cellSize + gap)
                    drawRoundRect(
                        color = palette.emptySlotBg,
                        topLeft = Offset(left, top),
                        size = Size(cellSize, cellSize),
                        cornerRadius = cornerRadius,
                    )
                }
            }

            val t = animProgress.value
            val slideT = (t / 0.72f).coerceIn(0f, 1f)
            val popT = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)

            // 2. Draw tiles (sliding tiles first, merged/new tiles cleanly on top)
            for (tile in tiles) {
                val style = Puzzle2048Themes.tileStyle(tile.value, palette.isDark)

                val drawRow = if (tile.isNew) {
                    tile.row.toFloat()
                } else {
                    tile.fromRow + (tile.row - tile.fromRow) * slideT
                }
                val drawCol = if (tile.isNew) {
                    tile.col.toFloat()
                } else {
                    tile.fromCol + (tile.col - tile.fromCol) * slideT
                }

                val scale = when {
                    perf.reduceAnimations -> 1f
                    tile.isNew -> 0.18f + 0.82f * popT
                    tile.isMerged -> {
                        // Overshoot pop pulse peaking at ~1.14x
                        val pulse = sin(popT * PI).toFloat()
                        1f + 0.14f * pulse
                    }
                    else -> 1f
                }

                val scaledSize = cellSize * scale
                val inset = (cellSize - scaledSize) * 0.5f
                val left = gap + drawCol * (cellSize + gap) + inset
                val top = gap + drawRow * (cellSize + gap) + inset

                // Subtle neon halo for high-value tiles when glow is enabled
                if (perf.enableNeonGlow && tile.value >= 128) {
                    val haloPad = if (tile.value >= 2048) cellSize * 0.08f else cellSize * 0.045f
                    drawRoundRect(
                        color = style.glowColor.copy(alpha = if (tile.value >= 2048) 0.42f else 0.24f),
                        topLeft = Offset(left - haloPad, top - haloPad),
                        size = Size(scaledSize + haloPad * 2f, scaledSize + haloPad * 2f),
                        cornerRadius = CornerRadius(cornerPx + haloPad * 0.5f, cornerPx + haloPad * 0.5f),
                    )
                }

                // Vibrant gradient tile fill
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(style.startColor, style.endColor),
                        start = Offset(left, top),
                        end = Offset(left + scaledSize, top + scaledSize),
                    ),
                    topLeft = Offset(left, top),
                    size = Size(scaledSize, scaledSize),
                    cornerRadius = CornerRadius(cornerPx * scale, cornerPx * scale),
                )

                // Crisp top-edge glass sheen highlight
                drawRoundRect(
                    color = Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.35f),
                    topLeft = Offset(left + 1.5f, top + 1.5f),
                    size = Size((scaledSize - 3f).coerceAtLeast(1f), (scaledSize - 3f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(cornerPx * scale, cornerPx * scale),
                    style = highlightStroke,
                )

                // Merge ring / celebratory 2048 spark burst during merge animation
                if (!perf.reduceAnimations && tile.isMerged && popT > 0.05f && popT < 0.98f) {
                    val cx = left + scaledSize * 0.5f
                    val cy = top + scaledSize * 0.5f
                    val burstAlpha = (1f - popT) * 0.75f
                    val sparkCount = if (tile.value >= 2048) 12 else if (perf.maxParticles >= 16) 6 else 0
                    val maxRadius = scaledSize * (if (tile.value >= 2048) 0.85f else 0.62f)
                    for (k in 0 until sparkCount) {
                        val angle = (2.0 * PI * k) / sparkCount
                        val r = maxRadius * popT
                        val px = cx + (cos(angle) * r).toFloat()
                        val py = cy + (sin(angle) * r).toFloat()
                        drawCircle(
                            color = style.glowColor.copy(alpha = burstAlpha),
                            radius = (scaledSize * (if (tile.value >= 2048) 0.075f else 0.045f)) * (1f - popT * 0.5f),
                            center = Offset(px, py),
                        )
                    }
                }

                // Draw centered tile number with crisp Sora Bold typography
                val label = tile.value.toString()
                val textFactor = when (label.length) {
                    1 -> 0.48f
                    2 -> 0.44f
                    3 -> 0.36f
                    4 -> 0.29f
                    else -> 0.23f
                }
                textPaint.color = style.textColor.toArgb()
                textPaint.textSize = (scaledSize * textFactor).coerceAtLeast(14f)
                val fm = textPaint.fontMetrics
                val textCenterY = top + scaledSize * 0.5f - (fm.ascent + fm.descent) * 0.5f
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    left + scaledSize * 0.5f,
                    textCenterY,
                    textPaint,
                )
            }
        }
    }
}

/**
 * Lightweight, razor-sharp Canvas hero art for the 2048 Puzzle Master card on the Game Zone Hub.
 * Zero bitmap RAM overhead!
 */
@Composable
fun Puzzle2048HubHeroArt(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val soraTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.sora) }.getOrNull() ?: Typeface.DEFAULT_BOLD
    }
    val paint = remember(soraTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(soraTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0D142E), Color(0xFF1E1B4B), Color(0xFF311042)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )

        // Subtle glowing aura behind tiles
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FACC15), Color.Transparent),
                center = Offset(size.width * 0.72f, size.height * 0.45f),
                radius = size.height * 0.9f,
            ),
            radius = size.height * 0.9f,
            center = Offset(size.width * 0.72f, size.height * 0.45f),
        )

        val previewTiles = listOf(
            Triple(0, 0, 16), Triple(0, 1, 64), Triple(0, 2, 256), Triple(0, 3, 512),
            Triple(1, 0, 32), Triple(1, 1, 128), Triple(1, 2, 1024), Triple(1, 3, 2048),
        )
        val cell = minOf(size.width * 0.145f, size.height * 0.34f)
        val gap = cell * 0.16f
        val startX = size.width - (4 * cell + 3 * gap) - size.width * 0.06f
        val startY = size.height * 0.14f

        for ((r, c, value) in previewTiles) {
            val style = Puzzle2048Themes.tileStyle(value, isDark = true)
            val x = startX + c * (cell + gap)
            val y = startY + r * (cell + gap)
            val cr = CornerRadius(cell * 0.22f, cell * 0.22f)

            if (value >= 1024) {
                drawRoundRect(
                    color = style.glowColor.copy(alpha = 0.35f),
                    topLeft = Offset(x - 4f, y - 4f),
                    size = Size(cell + 8f, cell + 8f),
                    cornerRadius = cr,
                )
            }
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(style.startColor, style.endColor),
                    start = Offset(x, y),
                    end = Offset(x + cell, y + cell),
                ),
                topLeft = Offset(x, y),
                size = Size(cell, cell),
                cornerRadius = cr,
            )
            val label = value.toString()
            paint.color = style.textColor.toArgb()
            paint.textSize = cell * (if (label.length >= 4) 0.29f else if (label.length == 3) 0.35f else 0.42f)
            val fm = paint.fontMetrics
            drawContext.canvas.nativeCanvas.drawText(
                label,
                x + cell * 0.5f,
                y + cell * 0.5f - (fm.ascent + fm.descent) * 0.5f,
                paint,
            )
        }
    }
}
