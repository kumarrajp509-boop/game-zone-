package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.MoveEvent
import com.example.game.Player
import com.example.game.RenderMode
import com.example.game.WinLine
import com.example.performance.LocalPerformanceSettings
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.IceCyanCore
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VioletCore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class SparkParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vxNorm: Float,
    var vyNorm: Float,
    var life: Float,
    var maxLife: Float,
    var radiusDp: Float,
    val color: Color,
    val coreColor: Color,
    val gravityNorm: Float = 0f,
    val isVictory: Boolean = false,
)

private class EnergyWavePulse(
    val originXNorm: Float,
    val originYNorm: Float,
    var age: Float,
    val duration: Float,
    val maxRadiusNorm: Float,
    val color: Color,
    val strokeDp: Float,
)

private fun cellIndexToNormalizedCenter(index: Int): Offset {
    val col = index % 3
    val row = index / 3
    return Offset((col + 0.5f) / 3f, (row + 0.5f) / 3f)
}

@Composable
fun BoardEffectsOverlay(
    lastMoveEvent: MoveEvent?,
    victoryBurstId: Long,
    winLine: WinLine?,
    boardResetId: Long,
    renderMode: RenderMode,
    modifier: Modifier = Modifier,
) {
    val perf = LocalPerformanceSettings.current
    val particles = remember { mutableListOf<SparkParticle>() }
    val waves = remember { mutableListOf<EnergyWavePulse>() }
    var frameTick by remember { mutableLongStateOf(0L) }

    // Clear particles cleanly on board reset
    LaunchedEffect(boardResetId) {
        if (boardResetId > 0L) {
            particles.clear()
            waves.clear()
            if (!perf.reduceAnimations) {
                waves.add(
                    EnergyWavePulse(
                        originXNorm = 0.5f,
                        originYNorm = 0.5f,
                        age = 0f,
                        duration = 0.55f,
                        maxRadiusNorm = 0.85f,
                        color = NeonCyan,
                        strokeDp = 2.4f,
                    ),
                )
            }
            frameTick++
        }
    }

    // Spawn tap ripple + board energy wave + neon spark burst whenever X or O is placed
    LaunchedEffect(lastMoveEvent?.id) {
        val event = lastMoveEvent ?: return@LaunchedEffect
        if (perf.reduceAnimations) return@LaunchedEffect
        val center = cellIndexToNormalizedCenter(event.cellIndex)
        val primaryColor = if (event.player == Player.X) NeonCyan else NeonPurple
        val coreColor = if (event.player == Player.X) IceCyanCore else VioletCore

        // Expanding ripple ring centered on the tapped cell
        waves.add(
            EnergyWavePulse(
                originXNorm = center.x,
                originYNorm = center.y,
                age = 0f,
                duration = 0.52f,
                maxRadiusNorm = 0.28f,
                color = primaryColor,
                strokeDp = 3.2f,
            ),
        )

        if (renderMode == RenderMode.HOLO_3D) {
            // Sweeping board-wide holographic energy wave
            waves.add(
                EnergyWavePulse(
                    originXNorm = center.x,
                    originYNorm = center.y,
                    age = 0f,
                    duration = 0.88f,
                    maxRadiusNorm = 1.05f,
                    color = primaryColor.copy(alpha = 0.72f),
                    strokeDp = 2.0f,
                ),
            )

            // Radial neon particle burst on placement
            val rng = Random(event.id * 997L + event.cellIndex)
            repeat(24) {
                val angle = rng.nextFloat() * (2f * PI.toFloat())
                val speed = 0.18f + rng.nextFloat() * 0.42f
                particles.add(
                    SparkParticle(
                        xNorm = center.x + (rng.nextFloat() - 0.5f) * 0.03f,
                        yNorm = center.y + (rng.nextFloat() - 0.5f) * 0.03f,
                        vxNorm = cos(angle) * speed,
                        vyNorm = sin(angle) * speed,
                        life = 0f,
                        maxLife = 0.45f + rng.nextFloat() * 0.42f,
                        radiusDp = 1.6f + rng.nextFloat() * 2.6f,
                        color = primaryColor,
                        coreColor = coreColor,
                    ),
                )
            }
        }
        frameTick++
    }

    // Spawn intense cinematic victory pulses and celebratory floating particles
    LaunchedEffect(victoryBurstId) {
        if (victoryBurstId <= 0L || winLine == null) return@LaunchedEffect
        val winColor = if (winLine.winner == Player.X) NeonCyan else NeonPurple
        val altColor = if (winLine.winner == Player.X) ElectricBlue else ElectricMagenta
        val coreColor = if (winLine.winner == Player.X) IceCyanCore else VioletCore
        val midCenter = cellIndexToNormalizedCenter(winLine.middleIndex)

        // Dual holographic shockwave pulse across the board
        waves.add(
            EnergyWavePulse(
                originXNorm = midCenter.x,
                originYNorm = midCenter.y,
                age = 0f,
                duration = 1.05f,
                maxRadiusNorm = 1.25f,
                color = winColor,
                strokeDp = 4.5f,
            ),
        )
        waves.add(
            EnergyWavePulse(
                originXNorm = midCenter.x,
                originYNorm = midCenter.y,
                age = -0.18f,
                duration = 1.15f,
                maxRadiusNorm = 1.35f,
                color = VictoryGold,
                strokeDp = 2.6f,
            ),
        )

        val particleCount = if (renderMode == RenderMode.HOLO_3D) 64 else 18
        val rng = Random(victoryBurstId * 313L)
        val winCenters = listOf(
            cellIndexToNormalizedCenter(winLine.startIndex),
            midCenter,
            cellIndexToNormalizedCenter(winLine.endIndex),
        )

        val cappedCount = particleCount.coerceAtMost(perf.maxParticles)
        repeat(cappedCount) { idx ->
            val origin = winCenters[idx % 3]
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = 0.14f + rng.nextFloat() * 0.56f
            val colorChoice = when (idx % 4) {
                0 -> winColor
                1 -> altColor
                2 -> VictoryGold
                else -> coreColor
            }
            particles.add(
                SparkParticle(
                    xNorm = origin.x + (rng.nextFloat() - 0.5f) * 0.08f,
                    yNorm = origin.y + (rng.nextFloat() - 0.5f) * 0.08f,
                    vxNorm = cos(angle) * speed,
                    vyNorm = sin(angle) * speed - 0.14f,
                    life = 0f,
                    maxLife = 0.95f + rng.nextFloat() * 1.05f,
                    radiusDp = 2.0f + rng.nextFloat() * 3.2f,
                    color = colorChoice,
                    coreColor = Color.White,
                    gravityNorm = 0.24f,
                    isVictory = true,
                ),
            )
        }
        frameTick++
    }

    // 60 FPS animation loop active ONLY while particles or waves exist
    LaunchedEffect(lastMoveEvent?.id, victoryBurstId, boardResetId) {
        var lastNanos = 0L
        while (particles.isNotEmpty() || waves.isNotEmpty()) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) {
                    0.016f
                } else {
                    ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                }
                lastNanos = frameNanos

                val pIter = particles.iterator()
                while (pIter.hasNext()) {
                    val p = pIter.next()
                    p.life += dt
                    if (p.life >= p.maxLife) {
                        pIter.remove()
                    } else {
                        val drag = if (p.isVictory) 0.965f else 0.93f
                        p.vxNorm *= drag
                        p.vyNorm = p.vyNorm * drag + p.gravityNorm * dt
                        p.xNorm += p.vxNorm * dt
                        p.yNorm += p.vyNorm * dt
                    }
                }

                val wIter = waves.iterator()
                while (wIter.hasNext()) {
                    val wave = wIter.next()
                    wave.age += dt
                    if (wave.age >= wave.duration) {
                        wIter.remove()
                    }
                }
                frameTick++
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Bind read of frameTick so Compose redraws smoothly each animation frame
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val w = size.width
        val h = size.height
        val dim = minOf(w, h)
        if (dim <= 0f) return@Canvas

        // Draw expanding tap ripples and board-wide energy waves
        waves.forEach { wave ->
            if (wave.age < 0f) return@forEach
            val progress = (wave.age / wave.duration).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress) * (1f - progress)
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val center = Offset(wave.originXNorm * w, wave.originYNorm * h)
            val radius = (0.04f + eased * wave.maxRadiusNorm) * dim

            // Soft radial wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        wave.color.copy(alpha = alpha * 0.22f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius.coerceAtLeast(1f),
                ),
                radius = radius,
                center = center,
            )

            // Crisp neon energy ring
            drawCircle(
                color = wave.color.copy(alpha = alpha * 0.85f),
                radius = radius,
                center = center,
                style = Stroke(width = wave.strokeDp * density * (1f - progress * 0.45f)),
            )
        }

        // Draw neon sparks and victory particles
        particles.forEach { p ->
            val progress = (p.life / p.maxLife).coerceIn(0f, 1f)
            val alpha = (1f - progress * progress).coerceIn(0f, 1f)
            val pos = Offset(p.xNorm * w, p.yNorm * h)
            val radiusPx = p.radiusDp * density * (1f - progress * 0.35f)

            // Velocity streak trail in 3D mode
            if (renderMode == RenderMode.HOLO_3D) {
                val tail = Offset(
                    pos.x - p.vxNorm * w * 0.045f,
                    pos.y - p.vyNorm * h * 0.045f,
                )
                drawLine(
                    color = p.color.copy(alpha = alpha * 0.55f),
                    start = tail,
                    end = pos,
                    strokeWidth = radiusPx * 1.15f,
                    cap = StrokeCap.Round,
                )
            }

            // Outer bloom glow
            drawCircle(
                color = p.color.copy(alpha = alpha * 0.32f),
                radius = radiusPx * 2.6f,
                center = pos,
            )
            // Intense plasma core
            drawCircle(
                color = p.coreColor.copy(alpha = alpha),
                radius = radiusPx * 0.9f,
                center = pos,
            )
        }
    }
}
