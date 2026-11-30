package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.example.game.Player
import com.example.game.RenderMode
import com.example.ui.theme.DeepCobaltShadow
import com.example.ui.theme.DeepPlumShadow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.IceCyanCore
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VioletCore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HoloSymbolView(
    player: Player,
    isWinningCell: Boolean,
    isDimmed: Boolean,
    renderMode: RenderMode,
    modifier: Modifier = Modifier,
) {
    // 0f -> 1f draw-in animation triggered once per placement
    val progress = remember(player) { Animatable(0f) }

    LaunchedEffect(player) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (player == Player.X) 380 else 440,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "symbol_pulse")
    val winPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "win_glow_pulse",
    )
    val orbitalAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbital_ring_spin",
    )

    val scaleBoost = if (isWinningCell) 1.06f + winPulse * 0.08f else 1f
    val alphaFactor = if (isDimmed) 0.34f else 1f

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scaleBoost
                scaleY = scaleBoost
                alpha = alphaFactor
            },
    ) {
        val p = progress.value
        val boost = if (isWinningCell) 1f + winPulse * 0.55f else 1f

        when (player) {
            Player.X -> drawHolographicLaserX(
                progress = p,
                glowBoost = boost,
                is3D = renderMode == RenderMode.HOLO_3D,
                orbitalPhase = orbitalAngle,
            )
            Player.O -> drawHolographicEnergyRingO(
                progress = p,
                glowBoost = boost,
                is3D = renderMode == RenderMode.HOLO_3D,
                orbitalPhase = orbitalAngle,
            )
        }
    }
}

private fun DrawScope.drawHolographicLaserX(
    progress: Float,
    glowBoost: Float,
    is3D: Boolean,
    orbitalPhase: Float,
) {
    val inset = size.minDimension * 0.23f
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset

    val strokeCore = size.minDimension * 0.088f
    val depthOffset = if (is3D) size.minDimension * 0.038f else 0f

    // Two-phase sequential laser beam draw
    val stroke1Progress = (progress / 0.52f).coerceIn(0f, 1f)
    val stroke2Progress = ((progress - 0.44f) / 0.56f).coerceIn(0f, 1f)

    fun drawLaserSegment(start: Offset, end: Offset, segProgress: Float) {
        if (segProgress <= 0f) return
        val currentEnd = Offset(
            x = start.x + (end.x - start.x) * segProgress,
            y = start.y + (end.y - start.y) * segProgress,
        )

        // 1. 3D metallic extruded shadow depth layer
        if (is3D) {
            drawLine(
                color = DeepCobaltShadow.copy(alpha = 0.85f),
                start = start + Offset(depthOffset, depthOffset * 1.25f),
                end = currentEnd + Offset(depthOffset, depthOffset * 1.25f),
                strokeWidth = strokeCore * 1.22f,
                cap = StrokeCap.Round,
            )
        }

        // 2. Wide outer blue neon bloom
        drawLine(
            color = ElectricBlue.copy(alpha = (0.28f * glowBoost).coerceAtMost(0.65f)),
            start = start,
            end = currentEnd,
            strokeWidth = strokeCore * (if (is3D) 3.1f else 2.1f),
            cap = StrokeCap.Round,
        )

        // 3. Mid cyan halo glow
        drawLine(
            color = NeonCyan.copy(alpha = (0.55f * glowBoost).coerceAtMost(0.95f)),
            start = start,
            end = currentEnd,
            strokeWidth = strokeCore * 1.85f,
            cap = StrokeCap.Round,
        )

        // 4. 3D metallic brushed holographic cyan-chrome body
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(IceCyanCore, NeonCyan, ElectricBlue, NeonCyan),
                start = start,
                end = end,
            ),
            start = start,
            end = currentEnd,
            strokeWidth = strokeCore,
            cap = StrokeCap.Round,
        )

        // 5. Specular metallic highlight filament shifted slightly top-left
        drawLine(
            color = IceCyanCore.copy(alpha = 0.92f),
            start = start - Offset(strokeCore * 0.14f, strokeCore * 0.14f),
            end = currentEnd - Offset(strokeCore * 0.14f, strokeCore * 0.14f),
            strokeWidth = strokeCore * 0.34f,
            cap = StrokeCap.Round,
        )

        // 6. Active white-hot laser cutting tip flare while drawing
        if (segProgress in 0.02f..0.97f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        IceCyanCore.copy(alpha = 0.9f),
                        NeonCyan.copy(alpha = 0.4f),
                        Color.Transparent,
                    ),
                    center = currentEnd,
                    radius = strokeCore * 2.5f,
                ),
                radius = strokeCore * 2.5f,
                center = currentEnd,
            )
        }
    }

    drawLaserSegment(Offset(left, top), Offset(right, bottom), stroke1Progress)
    drawLaserSegment(Offset(right, top), Offset(left, bottom), stroke2Progress)

    // Subtle holographic center intersection glint once complete
    if (progress >= 0.95f && is3D) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val glintAlpha = 0.35f + 0.25f * sin(orbitalPhase * PI.toFloat() / 180f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = glintAlpha),
                    NeonCyan.copy(alpha = glintAlpha * 0.5f),
                    Color.Transparent,
                ),
                center = center,
                radius = strokeCore * 1.9f,
            ),
            radius = strokeCore * 1.9f,
            center = center,
        )
    }
}

private fun DrawScope.drawHolographicEnergyRingO(
    progress: Float,
    glowBoost: Float,
    is3D: Boolean,
    orbitalPhase: Float,
) {
    val inset = size.minDimension * 0.21f
    val diameter = size.minDimension - inset * 2f
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    val arcSize = Size(diameter, diameter)
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = diameter / 2f

    val strokeCore = size.minDimension * 0.086f
    val depthOffset = if (is3D) size.minDimension * 0.038f else 0f
    val sweepAngle = 360f * progress
    val startAngle = -90f

    // 1. 3D metallic extruded ring depth shadow
    if (is3D) {
        drawArc(
            color = DeepPlumShadow.copy(alpha = 0.88f),
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = topLeft + Offset(depthOffset, depthOffset * 1.25f),
            size = arcSize,
            style = Stroke(width = strokeCore * 1.22f, cap = StrokeCap.Round),
        )
    }

    // 2. Wide outer violet-purple neon bloom
    drawArc(
        color = NeonPurple.copy(alpha = (0.28f * glowBoost).coerceAtMost(0.66f)),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeCore * (if (is3D) 3.15f else 2.1f), cap = StrokeCap.Round),
    )

    // 3. Mid electric magenta energy aura
    drawArc(
        color = ElectricMagenta.copy(alpha = (0.55f * glowBoost).coerceAtMost(0.95f)),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeCore * 1.85f, cap = StrokeCap.Round),
    )

    // 4. 3D metallic holographic violet-chrome ring body
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(VioletCore, NeonPurple, ElectricMagenta, NeonPurple, VioletCore),
            center = center,
        ),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeCore, cap = StrokeCap.Round),
    )

    // 5. Crisp specular edge highlight
    drawArc(
        color = VioletCore.copy(alpha = 0.92f),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft - Offset(strokeCore * 0.1f, strokeCore * 0.1f),
        size = arcSize,
        style = Stroke(width = strokeCore * 0.34f, cap = StrokeCap.Round),
    )

    // 6. Counter-rotating inner holographic energy harmonic arc (in 3D mode)
    if (is3D && progress > 0.3f) {
        val innerInset = inset + strokeCore * 1.15f
        val innerDiameter = (size.minDimension - innerInset * 2f).coerceAtLeast(4f)
        val innerTopLeft = Offset((size.width - innerDiameter) / 2f, (size.height - innerDiameter) / 2f)
        val innerAlpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f) * 0.55f
        drawArc(
            color = VioletCore.copy(alpha = innerAlpha),
            startAngle = -orbitalPhase,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = innerTopLeft,
            size = Size(innerDiameter, innerDiameter),
            style = Stroke(width = strokeCore * 0.22f, cap = StrokeCap.Round),
        )
        drawArc(
            color = NeonPurple.copy(alpha = innerAlpha),
            startAngle = -orbitalPhase + 180f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = innerTopLeft,
            size = Size(innerDiameter, innerDiameter),
            style = Stroke(width = strokeCore * 0.22f, cap = StrokeCap.Round),
        )
    }

    // 7. Blazing energy plasma head during ring formation
    if (progress in 0.02f..0.97f) {
        val rad = (startAngle + sweepAngle) * PI.toFloat() / 180f
        val tip = Offset(
            x = center.x + cos(rad) * radius,
            y = center.y + sin(rad) * radius,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White,
                    VioletCore.copy(alpha = 0.92f),
                    ElectricMagenta.copy(alpha = 0.45f),
                    Color.Transparent,
                ),
                center = tip,
                radius = strokeCore * 2.6f,
            ),
            radius = strokeCore * 2.6f,
            center = tip,
        )
    }
}
