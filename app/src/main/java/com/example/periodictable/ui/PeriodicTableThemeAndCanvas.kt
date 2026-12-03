package com.example.periodictable.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.performance.LocalPerformanceSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class PeriodicThemeColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassCard: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentGold: Color,
    val accentPurple: Color,
    val accentGreen: Color,
    val accentRed: Color,
    val chipBg: Color,
)

fun periodicColors(isDark: Boolean): PeriodicThemeColors = if (isDark) {
    PeriodicThemeColors(
        isDark = true,
        bgTop = Color(0xFF060B18),
        bgBottom = Color(0xFF0C152B),
        surface = Color(0xFF0F1830),
        surfaceElevated = Color(0xFF152242),
        glassCard = Color(0xD9101B36),
        borderSubtle = Color(0xFF284374),
        textPrimary = Color(0xFFF4F8FF),
        textSecondary = Color(0xFF9BB0D4),
        accentCyan = Color(0xFF28D7FF),
        accentGold = Color(0xFFFFC933),
        accentPurple = Color(0xFFB366FF),
        accentGreen = Color(0xFF22E58B),
        accentRed = Color(0xFFFF4D6D),
        chipBg = Color(0xFF172546),
    )
} else {
    PeriodicThemeColors(
        isDark = false,
        bgTop = Color(0xFFF2F6FC),
        bgBottom = Color(0xFFE4EEFA),
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF8FAFF),
        glassCard = Color(0xEBFFFFFF),
        borderSubtle = Color(0xFFC5D5EC),
        textPrimary = Color(0xFF0E1B33),
        textSecondary = Color(0xFF475C80),
        accentCyan = Color(0xFF0284C7),
        accentGold = Color(0xFFD97706),
        accentPurple = Color(0xFF7C3AED),
        accentGreen = Color(0xFF15803D),
        accentRed = Color(0xFFDC2626),
        chipBg = Color(0xFFEAF1FB),
    )
}

/**
 * Interactive Bohr / 3D Orbital Atom visualizer inspired by both neon 3D atom views
 * and scientific shell diagrams. Renders exact shell electron counts (K..Q).
 */
@Composable
fun BohrAtom3DCanvas(
    shells: List<Int>,
    accentColor: Color,
    isDark: Boolean,
    animate: Boolean = true,
    is3DPerspective: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val perf = LocalPerformanceSettings.current
    val shouldAnimate = animate && !perf.reduceAnimations

    val phase = if (shouldAnimate) {
        val infinite = rememberInfiniteTransition(label = "bohrOrbit")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbitDeg",
        )
        deg
    } else {
        28f
    }

    val ringColor = if (isDark) accentColor.copy(alpha = 0.42f) else accentColor.copy(alpha = 0.55f)
    val electronCore = if (isDark) Color(0xFFE6FFFA) else Color.White

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = min(size.width, size.height) * 0.44f
        val shellCount = shells.size.coerceAtLeast(1)
        val innerR = maxR * 0.25f
        val stepR = if (shellCount > 1) (maxR - innerR) / (shellCount - 1) else 0f

        // Ambient radial quantum glow
        if (isDark) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = maxR * 1.12f,
                ),
                radius = maxR * 1.12f,
                center = Offset(cx, cy),
            )
        }

        // Draw each electron shell ring + electrons
        shells.forEachIndexed { idx, electronCount ->
            val r = if (shellCount == 1) maxR * 0.68f else innerR + idx * stepR
            val dir = if (idx % 2 == 0) 1f else -1f
            val speedMult = (1.6f - idx * 0.16f).coerceAtLeast(0.45f)
            val tiltAngle = if (is3DPerspective && shellCount <= 4) (idx * 24f - 18f) else 0f
            val squashY = if (is3DPerspective && shellCount <= 4) 0.72f else 1f

            rotate(degrees = tiltAngle, pivot = Offset(cx, cy)) {
                // Orbit path
                if (squashY < 0.99f) {
                    drawOval(
                        color = ringColor,
                        topLeft = Offset(cx - r, cy - r * squashY),
                        size = Size(r * 2f, r * 2f * squashY),
                        style = Stroke(width = if (idx == shellCount - 1) 2.2f else 1.4f),
                    )
                } else {
                    drawCircle(
                        color = ringColor,
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (idx == shellCount - 1) 2.2f else 1.4f),
                    )
                }

                // Electrons positioned evenly along shell
                val eRad = (min(size.width, size.height) * 0.026f).coerceIn(3.2f, 6.2f)
                val count = electronCount.coerceAtLeast(1)
                for (e in 0 until count) {
                    val angleDeg = (360f / count) * e + phase * speedMult * dir
                    val rad = angleDeg * (PI / 180.0)
                    val ex = cx + (r * cos(rad)).toFloat()
                    val ey = cy + (r * squashY * sin(rad)).toFloat()

                    // Soft electron glow
                    drawCircle(
                        color = accentColor.copy(alpha = if (isDark) 0.45f else 0.35f),
                        radius = eRad * 1.9f,
                        center = Offset(ex, ey),
                    )
                    drawCircle(
                        color = accentColor,
                        radius = eRad,
                        center = Offset(ex, ey),
                    )
                    drawCircle(
                        color = electronCore,
                        radius = eRad * 0.42f,
                        center = Offset(ex - eRad * 0.18f, ey - eRad * 0.18f),
                    )
                }
            }
        }

        // 3D Proton/Neutron Nucleus cluster
        val nucR = (min(size.width, size.height) * 0.095f).coerceIn(9f, 18f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF7A90), Color(0xFFE11D48), Color(0xFF4C1D95)),
                center = Offset(cx - nucR * 0.25f, cy - nucR * 0.25f),
                radius = nucR * 1.3f,
            ),
            radius = nucR,
            center = Offset(cx, cy),
        )
        // Small nucleon spheres for 3D depth
        val offsets = listOf(
            Offset(-nucR * 0.34f, -nucR * 0.26f) to Color(0xFFFF5E7E),
            Offset(nucR * 0.34f, -nucR * 0.22f) to Color(0xFF38BDF8),
            Offset(-nucR * 0.12f, nucR * 0.32f) to Color(0xFF60A5FA),
            Offset(nucR * 0.28f, nucR * 0.26f) to Color(0xFFFF8FAB),
        )
        offsets.forEach { (off, col) ->
            drawCircle(
                color = col.copy(alpha = 0.9f),
                radius = nucR * 0.38f,
                center = Offset(cx + off.x, cy + off.y),
            )
        }
    }
}

/**
 * Custom neon 3D Periodic Table artwork for the GAME ZONE Hub Cards and Home Banner.
 */
@Composable
fun PeriodicMasterHubHeroArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF07142C),
                    Color(0xFF10204A),
                    Color(0xFF1E1046),
                ),
            ),
        ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft cosmic glow behind atom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x6628D7FF), Color(0x22B366FF), Color.Transparent),
                    center = Offset(w * 0.72f, h * 0.48f),
                    radius = min(w, h) * 0.65f,
                ),
                radius = min(w, h) * 0.65f,
                center = Offset(w * 0.72f, h * 0.48f),
            )

            // Stylized neon periodic tiles silhouette on left/center
            val cols = 7
            val rows = 4
            val tileW = (w * 0.56f) / cols
            val tileH = (h * 0.62f) / rows
            val startX = w * 0.06f
            val startY = h * 0.22f
            val palette = listOf(
                Color(0xFF39FF14),
                Color(0xFFFF4D6D),
                Color(0xFFFF9F1C),
                Color(0xFF28D7FF),
                Color(0xFFA78BFA),
                Color(0xFFFFD60A),
                Color(0xFFE040FB),
            )
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    // Leave classic periodic-table gap in top row
                    if (r == 0 && c in 1..5) continue
                    if (r == 1 && c in 2..4) continue
                    val col = palette[(c + r) % palette.size]
                    val x = startX + c * tileW
                    val y = startY + r * tileH
                    drawRoundRect(
                        color = col.copy(alpha = 0.20f),
                        topLeft = Offset(x + 2f, y + 2f),
                        size = Size(tileW - 4f, tileH - 4f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    drawRoundRect(
                        color = col.copy(alpha = 0.85f),
                        topLeft = Offset(x + 2f, y + 2f),
                        size = Size(tileW - 4f, tileH - 4f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 1.5f),
                    )
                }
            }

            // Orbiting glowing 3D atom emblem on right
            val acx = w * 0.76f
            val acy = h * 0.50f
            val ar = min(w, h) * 0.34f
            listOf(0f, 60f, 120f).forEachIndexed { idx, deg ->
                val ringCol = when (idx) {
                    0 -> Color(0xFF28D7FF)
                    1 -> Color(0xFFE040FB)
                    else -> Color(0xFF39FF14)
                }
                rotate(deg, pivot = Offset(acx, acy)) {
                    drawOval(
                        color = ringCol.copy(alpha = 0.82f),
                        topLeft = Offset(acx - ar, acy - ar * 0.42f),
                        size = Size(ar * 2f, ar * 0.84f),
                        style = Stroke(
                            width = 2.2f,
                            pathEffect = if (idx == 2) PathEffect.dashPathEffect(floatArrayOf(10f, 5f)) else null,
                        ),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.2f,
                        center = Offset(acx + ar, acy),
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE066), Color(0xFFFF4D6D)),
                    center = Offset(acx, acy),
                    radius = ar * 0.34f,
                ),
                radius = ar * 0.28f,
                center = Offset(acx, acy),
            )
        }
    }
}
