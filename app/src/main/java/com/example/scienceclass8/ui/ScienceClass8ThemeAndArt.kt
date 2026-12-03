package com.example.scienceclass8.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.scienceclass8.model.Sci8Subject

@Immutable
data class Sci8Palette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val accentGold: Color,
    val success: Color,
    val error: Color,
    val warning: Color,
    val optionIdleBg: Color,
    val optionIdleBorder: Color,
    val navBarBg: Color,
)

fun sci8Palette(isDark: Boolean): Sci8Palette = if (isDark) {
    Sci8Palette(
        isDark = true,
        bgTop = Color(0xFF0C1222),
        bgBottom = Color(0xFF131D35),
        cardBg = Color(0xFF1A2540),
        cardElevated = Color(0xFF223052),
        cardBorder = Color(0xFF2E3F66),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        accentPrimary = Color(0xFF38BDF8),
        accentGold = Color(0xFFFBBF24),
        success = Color(0xFF22C55E),
        error = Color(0xFFEF4444),
        warning = Color(0xFFF59E0B),
        optionIdleBg = Color(0xFF1E293B),
        optionIdleBorder = Color(0xFF334155),
        navBarBg = Color(0xFF11192E),
    )
} else {
    Sci8Palette(
        isDark = false,
        bgTop = Color(0xFFF1F5F9),
        bgBottom = Color(0xFFE2E8F0),
        cardBg = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFF8FAFC),
        cardBorder = Color(0xFFCBD5E1),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        accentPrimary = Color(0xFF0284C7),
        accentGold = Color(0xFFD97706),
        success = Color(0xFF16A34A),
        error = Color(0xFFDC2626),
        warning = Color(0xFFD97706),
        optionIdleBg = Color(0xFFF8FAFC),
        optionIdleBorder = Color(0xFFCBD5E1),
        navBarBg = Color(0xFFFFFFFF),
    )
}

/**
 * Custom flat-vector subject emblem inspired by clean educational iconography:
 * - Physics: Sky-blue rounded tile with Horseshoe Magnet & field waves
 * - Chemistry: Coral-rose rounded tile with Erlenmeyer Flask & amber bubbling liquid
 * - Biology: Emerald rounded tile with Sprouting Leaf & cell rings
 */
@Composable
fun Sci8SubjectIconCanvas(
    subject: Sci8Subject,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(subject.gradientStart, subject.gradientEnd),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Subtle inner gloss highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = w * 0.42f,
                center = Offset(w * 0.25f, h * 0.22f),
            )
            when (subject) {
                Sci8Subject.PHYSICS -> {
                    // Horseshoe Magnet
                    val strokeW = w * 0.14f
                    val magnetRectSize = Size(w * 0.48f, h * 0.46f)
                    val topLeft = Offset(w * 0.26f, h * 0.30f)
                    drawArc(
                        color = Color(0xFFFF4D6D),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = magnetRectSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt),
                    )
                    // Left & right arms
                    drawLine(
                        color = Color(0xFFFF4D6D),
                        start = Offset(w * 0.26f, h * 0.32f),
                        end = Offset(w * 0.26f, h * 0.54f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Butt,
                    )
                    drawLine(
                        color = Color(0xFFFF4D6D),
                        start = Offset(w * 0.74f, h * 0.32f),
                        end = Offset(w * 0.74f, h * 0.54f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Butt,
                    )
                    // Silver pole tips
                    drawRoundRect(
                        color = Color(0xFFF1F5F9),
                        topLeft = Offset(w * 0.19f, h * 0.22f),
                        size = Size(w * 0.14f, h * 0.13f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    drawRoundRect(
                        color = Color(0xFFF1F5F9),
                        topLeft = Offset(w * 0.67f, h * 0.22f),
                        size = Size(w * 0.14f, h * 0.13f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    // Magnetic sparks
                    drawCircle(color = Color(0xFFFDE047), radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.18f))
                    drawLine(
                        color = Color(0xFFFDE047),
                        start = Offset(w * 0.42f, h * 0.26f),
                        end = Offset(w * 0.58f, h * 0.26f),
                        strokeWidth = w * 0.035f,
                        cap = StrokeCap.Round,
                    )
                }

                Sci8Subject.CHEMISTRY -> {
                    // Conical Erlenmeyer Flask with golden liquid & bubbles
                    val flaskPath = Path().apply {
                        moveTo(w * 0.41f, h * 0.20f)
                        lineTo(w * 0.59f, h * 0.20f)
                        lineTo(w * 0.59f, h * 0.38f)
                        lineTo(w * 0.78f, h * 0.76f)
                        lineTo(w * 0.22f, h * 0.76f)
                        lineTo(w * 0.41f, h * 0.38f)
                        close()
                    }
                    drawPath(path = flaskPath, color = Color.White.copy(alpha = 0.22f))
                    val liquidPath = Path().apply {
                        moveTo(w * 0.32f, h * 0.56f)
                        lineTo(w * 0.68f, h * 0.56f)
                        lineTo(w * 0.76f, h * 0.74f)
                        lineTo(w * 0.24f, h * 0.74f)
                        close()
                    }
                    drawPath(path = liquidPath, color = Color(0xFFFBBF24))
                    drawPath(
                        path = flaskPath,
                        color = Color.White,
                        style = Stroke(width = w * 0.055f, join = StrokeJoin.Round, cap = StrokeCap.Round),
                    )
                    // Rim
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.36f, h * 0.20f),
                        end = Offset(w * 0.64f, h * 0.20f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                    // Bubbles
                    drawCircle(color = Color(0xFFFEF08A), radius = w * 0.045f, center = Offset(w * 0.46f, h * 0.65f))
                    drawCircle(color = Color(0xFFFEF08A), radius = w * 0.035f, center = Offset(w * 0.56f, h * 0.46f))
                    drawCircle(color = Color.White, radius = w * 0.03f, center = Offset(w * 0.50f, h * 0.31f))
                }

                Sci8Subject.BIOLOGY -> {
                    // Sprouting Plant & Leaf
                    // Stem
                    drawLine(
                        color = Color(0xFFECFDF5),
                        start = Offset(w * 0.50f, h * 0.78f),
                        end = Offset(w * 0.50f, h * 0.34f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                    // Soil base
                    drawArc(
                        color = Color(0xFFFDE68A),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.26f, h * 0.70f),
                        size = Size(w * 0.48f, h * 0.18f),
                    )
                    // Right leaf
                    val rightLeaf = Path().apply {
                        moveTo(w * 0.50f, h * 0.52f)
                        quadraticTo(w * 0.72f, h * 0.24f, w * 0.80f, h * 0.42f)
                        quadraticTo(w * 0.68f, h * 0.60f, w * 0.50f, h * 0.52f)
                        close()
                    }
                    drawPath(rightLeaf, color = Color(0xFFBBF7D0))
                    // Left leaf
                    val leftLeaf = Path().apply {
                        moveTo(w * 0.50f, h * 0.44f)
                        quadraticTo(w * 0.28f, h * 0.18f, w * 0.20f, h * 0.36f)
                        quadraticTo(w * 0.32f, h * 0.54f, w * 0.50f, h * 0.44f)
                        close()
                    }
                    drawPath(leftLeaf, color = Color(0xFFDCFCE7))
                    // Top bud
                    drawCircle(color = Color(0xFFFDE047), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.28f))
                }
            }
        }
    }
}

/**
 * Hero artwork used in GAME ZONE Hub cards and Explore thumbnails for Science – Class 8.
 */
@Composable
fun ScienceClass8HubHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Deep scientific backdrop gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0B1F3A),
                    Color(0xFF14365D),
                    Color(0xFF0E4D45),
                ),
                start = Offset.Zero,
                end = Offset(w, h),
            ),
        )
        // Subtle glow orbs
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.32f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.35f),
                radius = w * 0.38f,
            ),
            radius = w * 0.38f,
            center = Offset(w * 0.24f, h * 0.35f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFF43F5E).copy(alpha = 0.30f), Color.Transparent),
                center = Offset(w * 0.78f, h * 0.34f),
                radius = w * 0.36f,
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.78f, h * 0.34f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF34D399).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.52f, h * 0.78f),
                radius = w * 0.36f,
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.52f, h * 0.78f),
        )

        // Left: Atom Orbit (Physics)
        val atomC = Offset(w * 0.24f, h * 0.52f)
        val r = minOf(w, h) * 0.22f
        drawOval(
            color = Color(0xFF38BDF8),
            topLeft = Offset(atomC.x - r, atomC.y - r * 0.45f),
            size = Size(r * 2f, r * 0.9f),
            style = Stroke(width = 2.6f),
        )
        drawOval(
            color = Color(0xFF7DD3FC),
            topLeft = Offset(atomC.x - r * 0.45f, atomC.y - r),
            size = Size(r * 0.9f, r * 2f),
            style = Stroke(width = 2.6f),
        )
        drawCircle(color = Color(0xFFFBBF24), radius = r * 0.24f, center = atomC)

        // Center: Conical Flask (Chemistry)
        val cx = w * 0.52f
        val flask = Path().apply {
            moveTo(cx - w * 0.05f, h * 0.22f)
            lineTo(cx + w * 0.05f, h * 0.22f)
            lineTo(cx + w * 0.05f, h * 0.40f)
            lineTo(cx + w * 0.16f, h * 0.78f)
            lineTo(cx - w * 0.16f, h * 0.78f)
            lineTo(cx - w * 0.05f, h * 0.40f)
            close()
        }
        val liq = Path().apply {
            moveTo(cx - w * 0.10f, h * 0.57f)
            lineTo(cx + w * 0.10f, h * 0.57f)
            lineTo(cx + w * 0.145f, h * 0.75f)
            lineTo(cx - w * 0.145f, h * 0.75f)
            close()
        }
        drawPath(flask, color = Color.White.copy(alpha = 0.15f))
        drawPath(liq, color = Color(0xFFFB7185))
        drawPath(flask, color = Color.White, style = Stroke(width = 3f, join = StrokeJoin.Round))
        drawCircle(color = Color(0xFFFDE047), radius = 4f, center = Offset(cx - 4f, h * 0.66f))
        drawCircle(color = Color(0xFFFDE047), radius = 3f, center = Offset(cx + 5f, h * 0.49f))

        // Right: Sprout Leaf (Biology)
        val bx = w * 0.79f
        drawLine(
            color = Color(0xFF6EE7B7),
            start = Offset(bx, h * 0.78f),
            end = Offset(bx, h * 0.36f),
            strokeWidth = 4f,
            cap = StrokeCap.Round,
        )
        val leafR = Path().apply {
            moveTo(bx, h * 0.56f)
            quadraticTo(bx + w * 0.12f, h * 0.30f, bx + w * 0.15f, h * 0.48f)
            quadraticTo(bx + w * 0.08f, h * 0.62f, bx, h * 0.56f)
            close()
        }
        val leafL = Path().apply {
            moveTo(bx, h * 0.48f)
            quadraticTo(bx - w * 0.12f, h * 0.24f, bx - w * 0.14f, h * 0.42f)
            quadraticTo(bx - w * 0.07f, h * 0.56f, bx, h * 0.48f)
            close()
        }
        drawPath(leafR, color = Color(0xFF34D399))
        drawPath(leafL, color = Color(0xFFA7F3D0))
    }
}
