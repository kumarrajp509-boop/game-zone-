package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.game.RenderMode
import com.example.performance.GraphicsQuality
import com.example.performance.LocalPerformanceSettings
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SpaceBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientStar(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedY: Float,
    val driftX: Float,
    val phase: Float,
    val isCyan: Boolean,
    val baseAlpha: Float,
)

@Composable
fun HoloSpaceBackground(
    renderMode: RenderMode,
    accentColor: Color,
    tiltX: Float,
    tiltY: Float,
    modifier: Modifier = Modifier,
) {
    val perf = LocalPerformanceSettings.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val animateBackground = renderMode == RenderMode.HOLO_3D && perf.enableAmbientBackgroundAnim && isResumed

    val stars = remember {
        val rng = Random(4207)
        List(44) {
            AmbientStar(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 1.1f + rng.nextFloat() * 2.4f,
                speedY = 0.012f + rng.nextFloat() * 0.026f,
                driftX = (rng.nextFloat() - 0.5f) * 0.014f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                isCyan = rng.nextBoolean(),
                baseAlpha = 0.22f + rng.nextFloat() * 0.52f,
            )
        }
    }

    // Pre-allocated reusable Path objects (eliminates 360 GC Path allocations/sec!)
    val rayPath = remember { Path() }
    val wavePath = remember { Path() }

    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(animateBackground, perf.targetFrameDelayMs) {
        if (animateBackground) {
            var lastNanos = 0L
            val minStepNanos = perf.targetFrameDelayMs * 1_000_000L
            var accumNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val delta = frameNanos - lastNanos
                        accumNanos += delta
                        if (accumNanos >= minStepNanos) {
                            val dt = (accumNanos / 1_000_000_000f).coerceAtMost(0.06f)
                            elapsedSeconds += dt
                            accumNanos = 0L
                        }
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val starLimit = when (perf.effectiveQuality) {
        GraphicsQuality.LOW -> 0
        GraphicsQuality.MEDIUM -> 20
        GraphicsQuality.HIGH -> stars.size
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_holo_nebula_1795932505907),
            contentDescription = stringResource(R.string.cd_nebula_backdrop),
            contentScale = ContentScale.Crop,
            alpha = if (renderMode == RenderMode.HOLO_3D) 0.48f else 0.25f,
            modifier = Modifier.fillMaxSize(),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val parallaxX = if (renderMode == RenderMode.HOLO_3D && perf.enableTiltParallax) tiltY * 1.4f else 0f
            val parallaxY = if (renderMode == RenderMode.HOLO_3D && perf.enableTiltParallax) -tiltX * 1.4f else 0f

            // Ambient deep cyan & purple volumetric pools
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.14f),
                        ElectricBlue.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.16f + parallaxX, h * 0.18f + parallaxY),
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.16f + parallaxX, h * 0.18f + parallaxY),
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.15f),
                        ElectricMagenta.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.86f - parallaxX, h * 0.82f - parallaxY),
                    radius = w * 0.85f,
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.86f - parallaxX, h * 0.82f - parallaxY),
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (renderMode == RenderMode.HOLO_3D) 0.11f else 0.06f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.62f,
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.5f, h * 0.5f),
            )

            if (renderMode == RenderMode.LITE_2D || !perf.enableAmbientBackgroundAnim) {
                return@Canvas
            }

            val t = elapsedSeconds

            // Moving holographic diagonal light rays (reusing rayPath, 2 rays on Medium / 4 on High)
            val rayCount = if (perf.effectiveQuality == GraphicsQuality.HIGH) 4 else 2
            for (rayIndex in 0 until rayCount) {
                val speed = 0.09f + rayIndex * 0.03f
                val cycle = ((t * speed + rayIndex * 0.27f) % 1.6f) - 0.3f
                val startX = w * cycle
                val rayWidth = w * (0.14f + rayIndex * 0.03f)
                val rayColor = if (rayIndex % 2 == 0) NeonCyan else NeonPurple
                val rayAlpha = (0.045f + 0.025f * sin(t * 0.8f + rayIndex)).coerceIn(0.02f, 0.08f)

                rayPath.reset()
                rayPath.moveTo(startX, -h * 0.1f)
                rayPath.lineTo(startX + rayWidth, -h * 0.1f)
                rayPath.lineTo(startX + rayWidth - w * 0.42f, h * 1.1f)
                rayPath.lineTo(startX - w * 0.42f, h * 1.1f)
                rayPath.close()

                drawPath(
                    path = rayPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            rayColor.copy(alpha = rayAlpha),
                            Color.Transparent,
                        ),
                        start = Offset(startX - rayWidth * 0.2f, 0f),
                        end = Offset(startX + rayWidth * 0.8f, h * 0.35f),
                    ),
                )
            }

            // Drifting sinusoidal energy waves (reusing wavePath!)
            if (perf.effectiveQuality == GraphicsQuality.HIGH) {
                drawEnergyWave(
                    path = wavePath,
                    width = w,
                    baseY = h * 0.28f + parallaxY * 0.5f,
                    amplitude = h * 0.026f,
                    frequency = 2.1f,
                    phase = t * 0.9f,
                    color = NeonCyan.copy(alpha = 0.14f),
                )
                drawEnergyWave(
                    path = wavePath,
                    width = w,
                    baseY = h * 0.74f - parallaxY * 0.5f,
                    amplitude = h * 0.032f,
                    frequency = 1.7f,
                    phase = -t * 0.75f + 1.8f,
                    color = NeonPurple.copy(alpha = 0.14f),
                )
            }

            // Floating cosmic holographic particles (capped by GraphicsQuality)
            for (idx in 0 until starLimit) {
                val star = stars[idx]
                val rawY = (star.yFraction - t * star.speedY) % 1f
                val yFrac = if (rawY < 0f) rawY + 1f else rawY
                val rawX = (star.xFraction + sin(t * 0.7f + star.phase) * 0.015f + t * star.driftX) % 1f
                val xFrac = if (rawX < 0f) rawX + 1f else rawX

                val px = xFrac * w + parallaxX * (star.radiusDp * 0.35f)
                val py = yFrac * h + parallaxY * (star.radiusDp * 0.35f)
                val twinkle = 0.55f + 0.45f * sin(t * 2.2f + star.phase)
                val alpha = (star.baseAlpha * twinkle).coerceIn(0.08f, 0.85f)
                val baseColor = if (star.isCyan) NeonCyan else NeonPurple
                val rPx = star.radiusDp * density

                drawCircle(
                    color = baseColor.copy(alpha = alpha * 0.28f),
                    radius = rPx * 3.1f,
                    center = Offset(px, py),
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.85f),
                    radius = rPx * 0.85f,
                    center = Offset(px, py),
                )
            }
        }
    }
}

private fun DrawScope.drawEnergyWave(
    path: Path,
    width: Float,
    baseY: Float,
    amplitude: Float,
    frequency: Float,
    phase: Float,
    color: Color,
) {
    path.reset()
    val steps = 28
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = frac * width
        val y = baseY + sin(frac * frequency * 2f * PI.toFloat() + phase) * amplitude +
            cos(frac * frequency * 1.1f * PI.toFloat() - phase * 0.6f) * (amplitude * 0.45f)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = color.alpha * 0.45f),
        style = Stroke(width = 7f * density, cap = StrokeCap.Round),
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 1.5f * density, cap = StrokeCap.Round),
    )
}
