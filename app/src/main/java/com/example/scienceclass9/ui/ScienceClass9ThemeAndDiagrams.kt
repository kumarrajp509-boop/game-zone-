package com.example.scienceclass9.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scienceclass9.model.Sci9Diagram
import com.example.scienceclass9.model.Sci9Subject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Sci9Palette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val navBarBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
    val physicsAccent: Color,
    val chemistryAccent: Color,
    val biologyAccent: Color,
    val archivedAccent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
) {
    fun accentFor(subject: Sci9Subject, isArchived: Boolean = false): Color = when {
        isArchived -> archivedAccent
        subject == Sci9Subject.PHYSICS -> physicsAccent
        subject == Sci9Subject.CHEMISTRY -> chemistryAccent
        else -> biologyAccent
    }
}

fun sci9Palette(isDark: Boolean): Sci9Palette = if (isDark) {
    Sci9Palette(
        isDark = true,
        bgTop = Color(0xFF0A1224),
        bgBottom = Color(0xFF060B16),
        cardBg = Color(0xFF111C35),
        cardElevated = Color(0xFF172546),
        cardBorder = Color(0xFF283C66),
        navBarBg = Color(0xFF0D162B),
        textPrimary = Color(0xFFF3F7FF),
        textSecondary = Color(0xFF9EB2D8),
        accentPrimary = Color(0xFF38BDF8),
        physicsAccent = Color(0xFF38BDF8),
        chemistryAccent = Color(0xFFF59E0B),
        biologyAccent = Color(0xFF10B981),
        archivedAccent = Color(0xFFA78BFA),
        success = Color(0xFF22C55E),
        warning = Color(0xFFFBBF24),
        error = Color(0xFFFB7185),
    )
} else {
    Sci9Palette(
        isDark = false,
        bgTop = Color(0xFFF8F6F0),
        bgBottom = Color(0xFFEEECE4),
        cardBg = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFF4F7FB),
        cardBorder = Color(0xFFD5DCE8),
        navBarBg = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        accentPrimary = Color(0xFF0284C7),
        physicsAccent = Color(0xFF0284C7),
        chemistryAccent = Color(0xFFD97706),
        biologyAccent = Color(0xFF059669),
        archivedAccent = Color(0xFF7C3AED),
        success = Color(0xFF16A34A),
        warning = Color(0xFFD97706),
        error = Color(0xFFE11D48),
    )
}

/**
 * Custom vector hero artwork for the Game Zone Hub card (Class 9 NCERT Science Digital Textbook).
 */
@Composable
fun ScienceClass9HubHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0B1F44), Color(0xFF192452), Color(0xFF0A303E)),
                start = Offset.Zero,
                end = Offset(w, h),
            ),
        )
        // Open NCERT digital textbook base
        val bookW = w * 0.68f
        val bookH = h * 0.56f
        val bx = (w - bookW) / 2f
        val by = h * 0.28f
        drawRoundRect(
            color = Color(0xFF1E3A5F),
            topLeft = Offset(bx, by),
            size = Size(bookW, bookH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(bx + w * 0.03f, by + h * 0.04f),
            size = Size(bookW * 0.45f, bookH - h * 0.08f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(bx + bookW * 0.52f, by + h * 0.04f),
            size = Size(bookW * 0.45f, bookH - h * 0.08f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        // Page lines
        for (i in 0..3) {
            val ly = by + h * (0.14f + i * 0.09f)
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(bx + w * 0.06f, ly),
                end = Offset(bx + bookW * 0.43f, ly),
                strokeWidth = h * 0.025f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFF59E0B),
                start = Offset(bx + bookW * 0.56f, ly),
                end = Offset(bx + bookW * 0.92f, ly),
                strokeWidth = h * 0.025f,
                cap = StrokeCap.Round,
            )
        }
        // Floating glowing Bohr Atom above book
        val cx = w * 0.50f
        val cy = h * 0.24f
        val r = minOf(w, h) * 0.16f
        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.25f), radius = r * 1.45f, center = Offset(cx, cy))
        drawOval(
            color = Color(0xFF38BDF8),
            topLeft = Offset(cx - r * 1.3f, cy - r * 0.55f),
            size = Size(r * 2.6f, r * 1.1f),
            style = Stroke(width = minOf(w, h) * 0.022f),
        )
        drawOval(
            color = Color(0xFF10B981),
            topLeft = Offset(cx - r * 0.55f, cy - r * 1.3f),
            size = Size(r * 1.1f, r * 2.6f),
            style = Stroke(width = minOf(w, h) * 0.022f),
        )
        drawCircle(color = Color(0xFFF59E0B), radius = r * 0.34f, center = Offset(cx, cy))
        // Corner badge dot accents
        drawCircle(color = Color(0xFF10B981), radius = r * 0.2f, center = Offset(w * 0.18f, h * 0.22f))
        drawCircle(color = Color(0xFFF59E0B), radius = r * 0.2f, center = Offset(w * 0.84f, h * 0.20f))
    }
}

/**
 * Interactive scientific diagram card with bespoke Canvas illustration and labelled callouts
 * plus a "Hide Labels" self-test practice toggle.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Sci9DiagramCard(
    diagram: Sci9Diagram,
    accent: Color,
    palette: Sci9Palette,
    hideLabels: Boolean,
    onToggleHideLabels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = diagram.title,
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = diagram.description,
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleHideLabels)
                        .testTag("sci9_toggle_labels_${diagram.diagramKey}"),
                ) {
                    Text(
                        text = if (hideLabels) "लेबल दिखाएँ" else "लेबल अभ्यास",
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (palette.isDark) Color(0xFF0A1428) else Color(0xFFF1F5F9)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawScientificDiagram(
                        key = diagram.diagramKey,
                        accent = accent,
                        isDark = palette.isDark,
                    )
                }
            }

            Text(
                text = "चित्र नामांकन (Diagram Labelling — ${diagram.labels.size} बिंदु):",
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                diagram.labels.forEachIndexed { idx, label ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.cardElevated,
                        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Text(
                                text = if (hideLabels) "??? (स्वयं सोचें)" else label,
                                color = palette.textPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawScientificDiagram(key: String, accent: Color, isDark: Boolean) {
    val w = size.width
    val h = size.height
    val gridColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)
    val ink = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)

    // Subtle blueprint grid
    val step = w / 12f
    var x = step
    while (x < w) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
        x += step
    }
    var y = h / 6f
    while (y < h) {
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        y += h / 6f
    }

    when (key) {
        "ch01_states_triangle" -> {
            val top = Offset(w * 0.5f, h * 0.22f)
            val left = Offset(w * 0.22f, h * 0.78f)
            val right = Offset(w * 0.78f, h * 0.78f)
            drawLine(accent, top, left, strokeWidth = 4f)
            drawLine(Color(0xFFF59E0B), left, right, strokeWidth = 4f)
            drawLine(Color(0xFF10B981), right, top, strokeWidth = 4f)
            // Solid box (tightly packed dots)
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.25f), w * 0.09f, left)
            drawCircle(Color(0xFF38BDF8), w * 0.09f, left, style = Stroke(3f))
            for (r in -1..1) for (c in -1..1) {
                drawCircle(Color(0xFF38BDF8), 4.5f, Offset(left.x + c * 11f, left.y + r * 11f))
            }
            // Liquid circle (medium spacing)
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.25f), w * 0.09f, right)
            drawCircle(Color(0xFFF59E0B), w * 0.09f, right, style = Stroke(3f))
            for (i in 0..5) {
                val ang = i * (PI / 3.0)
                drawCircle(Color(0xFFF59E0B), 5f, Offset(right.x + (cos(ang) * 16).toFloat(), right.y + (sin(ang) * 14).toFloat()))
            }
            // Gas circle (far apart)
            drawCircle(Color(0xFF10B981).copy(alpha = 0.25f), w * 0.09f, top)
            drawCircle(Color(0xFF10B981), w * 0.09f, top, style = Stroke(3f))
            drawCircle(Color(0xFF10B981), 5f, Offset(top.x - 16f, top.y - 8f))
            drawCircle(Color(0xFF10B981), 5f, Offset(top.x + 15f, top.y + 7f))
            drawCircle(Color(0xFF10B981), 5f, Offset(top.x + 2f, top.y - 16f))
        }

        "ch01_sublimation_setup" -> {
            val cx = w * 0.5f
            // Inverted funnel
            val funnel = Path().apply {
                moveTo(cx - w * 0.04f, h * 0.14f)
                lineTo(cx + w * 0.04f, h * 0.14f)
                lineTo(cx + w * 0.04f, h * 0.34f)
                lineTo(cx + w * 0.22f, h * 0.68f)
                lineTo(cx - w * 0.22f, h * 0.68f)
                lineTo(cx - w * 0.04f, h * 0.34f)
                close()
            }
            drawPath(funnel, color = accent.copy(alpha = 0.18f))
            drawPath(funnel, color = ink, style = Stroke(3f))
            // Cotton plug
            drawOval(Color.White, Offset(cx - w * 0.045f, h * 0.08f), Size(w * 0.09f, h * 0.08f))
            // China dish
            drawArc(Color(0xFFF59E0B), 0f, 180f, false, Offset(cx - w * 0.25f, h * 0.56f), Size(w * 0.50f, h * 0.24f), style = Stroke(4f))
            // Burner flame
            drawOval(Color(0xFFFB7185), Offset(cx - w * 0.03f, h * 0.78f), Size(w * 0.06f, h * 0.14f))
            drawOval(Color(0xFFFBBF24), Offset(cx - w * 0.015f, h * 0.82f), Size(w * 0.03f, h * 0.08f))
        }

        "ch02_tyndall_effect" -> {
            // Torch
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.06f, h * 0.42f), Size(w * 0.12f, h * 0.16f), CornerRadius(8f, 8f))
            // True solution beaker
            drawRect(Color(0xFF38BDF8).copy(alpha = 0.22f), Offset(w * 0.26f, h * 0.28f), Size(w * 0.22f, h * 0.52f))
            drawRect(ink, Offset(w * 0.26f, h * 0.28f), Size(w * 0.22f, h * 0.52f), style = Stroke(3f))
            // Colloid beaker
            drawRect(Color(0xFFE2E8F0).copy(alpha = 0.28f), Offset(w * 0.58f, h * 0.28f), Size(w * 0.24f, h * 0.52f))
            drawRect(ink, Offset(w * 0.58f, h * 0.28f), Size(w * 0.24f, h * 0.52f), style = Stroke(3f))
            // Light ray: visible before, invisible inside beaker 1, bright scattering cone in beaker 2
            drawLine(Color(0xFFFBBF24), Offset(w * 0.18f, h * 0.50f), Offset(w * 0.26f, h * 0.50f), strokeWidth = 5f)
            drawLine(Color(0xFFFBBF24), Offset(w * 0.48f, h * 0.50f), Offset(w * 0.58f, h * 0.50f), strokeWidth = 5f)
            drawRect(Color(0xFFFBBF24).copy(alpha = 0.55f), Offset(w * 0.58f, h * 0.44f), Size(w * 0.24f, h * 0.12f))
            drawLine(Color(0xFFFBBF24), Offset(w * 0.82f, h * 0.50f), Offset(w * 0.94f, h * 0.50f), strokeWidth = 4f)
        }

        "ch04_bohr_atom" -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val maxR = minOf(w, h) * 0.44f
            val radii = listOf(0.28f, 0.52f, 0.76f, 0.98f)
            val colors = listOf(Color(0xFF38BDF8), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFA78BFA))
            radii.forEachIndexed { idx, frac ->
                val r = maxR * frac
                drawCircle(colors[idx], r, c, style = Stroke(2.6f))
                val eCount = idx + 2
                for (k in 0 until eCount) {
                    val ang = (2 * PI * k / eCount) + idx * 0.4
                    drawCircle(colors[idx], 5.5f, Offset(c.x + (cos(ang) * r).toFloat(), c.y + (sin(ang) * r).toFloat()))
                }
            }
            drawCircle(Color(0xFFFB7185), maxR * 0.14f, c)
        }

        "ch04_rutherford_scattering" -> {
            val nucleus = Offset(w * 0.54f, h * 0.50f)
            drawCircle(Color(0xFFF59E0B), minOf(w, h) * 0.08f, nucleus)
            // Straight alpha rays
            for (row in listOf(0.18f, 0.30f, 0.70f, 0.82f)) {
                drawLine(Color(0xFF38BDF8), Offset(w * 0.08f, h * row), Offset(w * 0.92f, h * row), strokeWidth = 3f)
            }
            // Deflected rays
            val upper = Path().apply {
                moveTo(w * 0.08f, h * 0.42f)
                quadraticTo(w * 0.50f, h * 0.42f, w * 0.88f, h * 0.16f)
            }
            val lower = Path().apply {
                moveTo(w * 0.08f, h * 0.58f)
                quadraticTo(w * 0.50f, h * 0.58f, w * 0.88f, h * 0.84f)
            }
            drawPath(upper, Color(0xFF10B981), style = Stroke(3.2f))
            drawPath(lower, Color(0xFF10B981), style = Stroke(3.2f))
            // Rebounded ray (180°)
            drawLine(Color(0xFFFB7185), Offset(w * 0.08f, h * 0.50f), Offset(w * 0.46f, h * 0.50f), strokeWidth = 4f)
        }

        "ch05_plant_cell" -> {
            // Hexagonal/rounded cell wall + membrane
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.14f, h * 0.10f), Size(w * 0.72f, h * 0.80f), CornerRadius(24f, 24f), style = Stroke(8f))
            drawRoundRect(Color(0xFF34D399).copy(alpha = 0.12f), Offset(w * 0.17f, h * 0.14f), Size(w * 0.66f, h * 0.72f), CornerRadius(18f, 18f))
            // Large central vacuole
            drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.32f), Offset(w * 0.30f, h * 0.24f), Size(w * 0.38f, h * 0.50f), CornerRadius(28f, 28f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.30f, h * 0.24f), Size(w * 0.38f, h * 0.50f), CornerRadius(28f, 28f), style = Stroke(2.5f))
            // Nucleus pushed to side
            drawCircle(Color(0xFFA78BFA), minOf(w, h) * 0.12f, Offset(w * 0.74f, h * 0.36f))
            // Chloroplasts
            drawOval(Color(0xFF22C55E), Offset(w * 0.20f, h * 0.26f), Size(w * 0.08f, h * 0.12f))
            drawOval(Color(0xFF22C55E), Offset(w * 0.21f, h * 0.62f), Size(w * 0.08f, h * 0.12f))
            // Mitochondria
            drawOval(Color(0xFFF59E0B), Offset(w * 0.70f, h * 0.64f), Size(w * 0.10f, h * 0.12f))
        }

        "ch06_neuron" -> {
            val soma = Offset(w * 0.24f, h * 0.50f)
            // Dendrites
            for (ang in listOf(-2.4, -1.8, 1.8, 2.4, 3.1)) {
                drawLine(
                    accent,
                    soma,
                    Offset(soma.x + (cos(ang) * w * 0.14f).toFloat(), soma.y + (sin(ang) * h * 0.32f).toFloat()),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                )
            }
            // Cell body + nucleus
            drawCircle(accent.copy(alpha = 0.28f), minOf(w, h) * 0.16f, soma)
            drawCircle(accent, minOf(w, h) * 0.16f, soma, style = Stroke(3f))
            drawCircle(Color(0xFFF59E0B), minOf(w, h) * 0.06f, soma)
            // Axon with myelin segments
            drawLine(accent, Offset(w * 0.33f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = 5f)
            for (i in 0..3) {
                drawRoundRect(
                    Color(0xFF38BDF8).copy(alpha = 0.45f),
                    Offset(w * (0.38f + i * 0.10f), h * 0.44f),
                    Size(w * 0.075f, h * 0.12f),
                    CornerRadius(8f, 8f),
                )
            }
            // Nerve endings
            for (dy in listOf(-0.22f, -0.08f, 0.08f, 0.22f)) {
                drawLine(Color(0xFF10B981), Offset(w * 0.80f, h * 0.50f), Offset(w * 0.92f, h * (0.50f + dy)), strokeWidth = 3f)
            }
        }

        "ch07_vt_graph" -> {
            val ox = w * 0.16f
            val oy = h * 0.82f
            // Axes
            drawLine(ink, Offset(ox, h * 0.14f), Offset(ox, oy), strokeWidth = 3.5f)
            drawLine(ink, Offset(ox, oy), Offset(w * 0.90f, oy), strokeWidth = 3.5f)
            // Trapezoid shaded area = displacement s
            val pA = Offset(ox, h * 0.58f)
            val pB = Offset(w * 0.78f, h * 0.22f)
            val pC = Offset(w * 0.78f, oy)
            val area = Path().apply {
                moveTo(ox, oy)
                lineTo(pA.x, pA.y)
                lineTo(pB.x, pB.y)
                lineTo(pC.x, pC.y)
                close()
            }
            drawPath(area, accent.copy(alpha = 0.24f))
            drawLine(Color(0xFFF59E0B), pA, pB, strokeWidth = 5f)
            drawLine(accent, Offset(ox, pA.y), Offset(pB.x, pA.y), strokeWidth = 2f)
            drawLine(accent, pB, pC, strokeWidth = 2.5f)
            drawCircle(Color(0xFFFB7185), 6f, pA)
            drawCircle(Color(0xFF10B981), 6f, pB)
        }

        "ch10_energy_conservation" -> {
            // Vertical drop path with 3 energy bar indicators (A, B, C)
            drawLine(ink, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.88f, h * 0.86f), strokeWidth = 4f)
            val xs = listOf(0.24f, 0.50f, 0.76f)
            val ballYs = listOf(0.20f, 0.52f, 0.80f)
            val epFracs = listOf(1.0f, 0.5f, 0.0f)
            val ekFracs = listOf(0.0f, 0.5f, 1.0f)
            for (i in 0..2) {
                val bx = w * xs[i]
                drawCircle(Color(0xFFF59E0B), 10f, Offset(bx, h * ballYs[i]))
                // Ep bar (cyan) + Ek bar (green) beside ball
                val barH = h * 0.45f
                val epH = barH * epFracs[i]
                val ekH = barH * ekFracs[i]
                if (epH > 0f) {
                    drawRect(Color(0xFF38BDF8), Offset(bx + 18f, h * 0.84f - epH), Size(14f, epH))
                }
                if (ekH > 0f) {
                    drawRect(Color(0xFF10B981), Offset(bx + 36f, h * 0.84f - ekH), Size(14f, ekH))
                }
            }
        }

        "ch11_sound_wave" -> {
            // Top: Longitudinal compression/rarefaction particles
            for (i in 0..34) {
                val t = i / 34f
                val px = w * (0.08f + t * 0.84f) + sin(t * 4 * PI).toFloat() * 9f
                drawLine(accent.copy(alpha = 0.75f), Offset(px, h * 0.14f), Offset(px, h * 0.36f), strokeWidth = 2.5f)
            }
            // Bottom: Transverse pressure-density wave representation
            val midY = h * 0.68f
            drawLine(ink.copy(alpha = 0.5f), Offset(w * 0.06f, midY), Offset(w * 0.94f, midY), strokeWidth = 2f)
            val wave = Path()
            val steps = 80
            for (s in 0..steps) {
                val frac = s.toFloat() / steps
                val wx = w * (0.08f + frac * 0.84f)
                val wy = midY - sin(frac * 4 * PI).toFloat() * h * 0.20f
                if (s == 0) wave.moveTo(wx, wy) else wave.lineTo(wx, wy)
            }
            drawPath(wave, Color(0xFFF59E0B), style = Stroke(4f))
        }

        "ch12_composite_fish" -> {
            // Layered pond zones
            drawRect(Color(0xFF38BDF8).copy(alpha = 0.25f), Offset(w * 0.08f, h * 0.14f), Size(w * 0.84f, h * 0.22f))
            drawRect(Color(0xFF0284C7).copy(alpha = 0.30f), Offset(w * 0.08f, h * 0.36f), Size(w * 0.84f, h * 0.24f))
            drawRect(Color(0xFF1E3A5F).copy(alpha = 0.45f), Offset(w * 0.08f, h * 0.60f), Size(w * 0.84f, h * 0.24f))
            drawRect(ink, Offset(w * 0.08f, h * 0.14f), Size(w * 0.84f, h * 0.70f), style = Stroke(3f))
            // Fish ovals in 3 strata
            drawOval(Color(0xFFFBBF24), Offset(w * 0.24f, h * 0.20f), Size(w * 0.14f, h * 0.09f))
            drawOval(Color(0xFF34D399), Offset(w * 0.46f, h * 0.43f), Size(w * 0.15f, h * 0.10f))
            drawOval(Color(0xFFFB7185), Offset(w * 0.64f, h * 0.68f), Size(w * 0.15f, h * 0.10f))
            // Aquatic weed on right
            drawLine(Color(0xFF22C55E), Offset(w * 0.86f, h * 0.84f), Offset(w * 0.84f, h * 0.44f), strokeWidth = 4f)
        }

        else -> {
            // Clean scientific process/concept node diagram for remaining chapters (Criss-Cross, Meristem, Force, Buoyancy, Kingdoms, Disease, Nitrogen)
            val c = Offset(w * 0.5f, h * 0.5f)
            val r = minOf(w, h) * 0.33f
            drawCircle(accent.copy(alpha = 0.18f), r, c)
            drawCircle(accent, r, c, style = Stroke(3f))
            val nodes = 5
            for (i in 0 until nodes) {
                val ang = -PI / 2 + (2 * PI * i / nodes)
                val p = Offset(c.x + (cos(ang) * r).toFloat(), c.y + (sin(ang) * r).toFloat())
                drawLine(ink.copy(alpha = 0.5f), c, p, strokeWidth = 2.5f)
                drawCircle(
                    when (i % 3) {
                        0 -> Color(0xFF38BDF8)
                        1 -> Color(0xFFF59E0B)
                        else -> Color(0xFF10B981)
                    },
                    12f,
                    p,
                )
            }
            drawCircle(accent, 16f, c)
        }
    }
}
