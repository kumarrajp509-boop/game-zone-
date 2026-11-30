package com.example.mindninja.ui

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindninja.model.NinjaAvatarSkin
import com.example.mindninja.model.NinjaRank
import com.example.mindninja.model.NinjaThemePreset
import com.example.mindninja.model.VisualSpec
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MistSilver
import com.example.ui.theme.PrismWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Cyber Ninja character avatar with breathing aura, rotating holo ring,
 * katana hilt, fluttering headband, and glowing cyber visor eyes.
 */
@Composable
fun AnimatedNinjaAvatar(
    skin: NinjaAvatarSkin,
    rank: NinjaRank,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 84.dp,
) {
    val infinite = rememberInfiniteTransition(label = "ninja_avatar")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val ringAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_angle",
    )
    val bobOffset by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(sizeDp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.44f

            // Outer glowing aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(skin.auraColor.copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.25f * pulse,
                ),
                radius = r * 1.25f * pulse,
                center = Offset(cx, cy),
            )

            // Rotating cyber tech ring
            rotate(degrees = ringAngle, pivot = Offset(cx, cy)) {
                drawArc(
                    color = skin.auraColor.copy(alpha = 0.75f),
                    startAngle = 0f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.04f, cy - r * 1.04f),
                    size = Size(r * 2.08f, r * 2.08f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = rank.accentColor.copy(alpha = 0.7f),
                    startAngle = 180f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.04f, cy - r * 1.04f),
                    size = Size(r * 2.08f, r * 2.08f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Katana hilt diagonal behind shoulder
            val hiltShift = bobOffset
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(cx + r * 0.38f, cy - r * 0.56f + hiltShift),
                end = Offset(cx + r * 0.78f, cy - r * 0.86f + hiltShift),
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = rank.accentColor,
                start = Offset(cx + r * 0.45f, cy - r * 0.72f + hiltShift),
                end = Offset(cx + r * 0.63f, cy - r * 0.48f + hiltShift),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Fluttering headband tails
            val tailPath = Path().apply {
                moveTo(cx + r * 0.42f, cy - r * 0.14f + hiltShift)
                lineTo(cx + r * 0.84f, cy - r * 0.24f + hiltShift * 1.6f)
                lineTo(cx + r * 0.76f, cy - r * 0.04f + hiltShift * 1.4f)
                close()
            }
            drawPath(tailPath, color = skin.headbandColor)

            // Ninja Shoulders / Cloak
            drawArc(
                color = skin.suitColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 0.72f, cy + r * 0.18f + hiltShift * 0.5f),
                size = Size(r * 1.44f, r * 1.1f),
            )

            // Ninja Head Hood
            val headCy = cy - r * 0.04f + hiltShift
            drawCircle(
                color = skin.suitColor,
                radius = r * 0.56f,
                center = Offset(cx, headCy),
            )
            drawCircle(
                color = skin.auraColor.copy(alpha = 0.55f),
                radius = r * 0.56f,
                center = Offset(cx, headCy),
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Headband across forehead
            drawRoundRect(
                color = skin.headbandColor,
                topLeft = Offset(cx - r * 0.55f, headCy - r * 0.30f),
                size = Size(r * 1.10f, r * 0.17f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            // Metal forehead crest
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(cx - r * 0.17f, headCy - r * 0.28f),
                size = Size(r * 0.34f, r * 0.13f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )
            drawCircle(
                color = rank.accentColor,
                radius = r * 0.055f,
                center = Offset(cx, headCy - r * 0.215f),
            )

            // Visor slit
            drawRoundRect(
                color = Color(0xFF040712),
                topLeft = Offset(cx - r * 0.42f, headCy - r * 0.06f),
                size = Size(r * 0.84f, r * 0.24f),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )

            // Glowing Cyber Eyes
            val eyeY = headCy + r * 0.06f
            val eyeGlow = skin.visorColor.copy(alpha = 0.42f * pulse)
            drawCircle(color = eyeGlow, radius = r * 0.15f, center = Offset(cx - r * 0.19f, eyeY))
            drawCircle(color = eyeGlow, radius = r * 0.15f, center = Offset(cx + r * 0.19f, eyeY))

            drawRoundRect(
                color = skin.visorColor,
                topLeft = Offset(cx - r * 0.30f, eyeY - r * 0.045f),
                size = Size(r * 0.21f, r * 0.09f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            drawRoundRect(
                color = skin.visorColor,
                topLeft = Offset(cx + r * 0.09f, eyeY - r * 0.045f),
                size = Size(r * 0.21f, r * 0.09f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
    }
}

/**
 * Live geometric Canvas renderer for all Visual Intelligence & Figure Reasoning questions.
 */
@Composable
fun VisualIntelligenceCanvas(
    spec: VisualSpec,
    theme: NinjaThemePreset,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DeepObsidian.copy(alpha = 0.92f))
            .border(1.3.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        when (spec.kind) {
            "SHAPE" -> ShapePolygonVisual(spec)
            "COLOR_SHADE" -> ColorShadeVisual(spec)
            "MIRROR_GRID", "ROTATE_GRID" -> GridTransformVisual(spec, theme)
            "PATTERN_GRID" -> PatternFramesVisual(spec, theme)
            "COMPLETION_GRID" -> CompletionGridVisual(spec, theme)
            "SPATIAL_CUBE" -> SpatialCubesVisual(spec, theme)
            else -> ShapePolygonVisual(spec)
        }
    }
}

@Composable
private fun ShapePolygonVisual(spec: VisualSpec) {
    val sides = spec.shapeSides.coerceIn(3, 10)
    val accent = Color(spec.primaryColorHex)
    Canvas(
        modifier = Modifier
            .size(164.dp)
            .padding(6.dp),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.40f

        // Holographic radar background rings
        drawCircle(accent.copy(alpha = 0.14f), radius = radius * 1.15f, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
        drawCircle(accent.copy(alpha = 0.10f), radius = radius * 0.65f, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))

        val path = Path()
        val points = List(sides) { i ->
            val angle = -PI / 2.0 + (2.0 * PI * i / sides)
            Offset((cx + radius * cos(angle)).toFloat(), (cy + radius * sin(angle)).toFloat())
        }
        points.forEachIndexed { idx, pt ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        path.close()

        drawPath(path, color = accent.copy(alpha = 0.22f))
        drawPath(path, color = accent, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
        points.forEach { pt ->
            drawCircle(color = PrismWhite, radius = 4.5.dp.toPx(), center = pt)
            drawCircle(color = accent, radius = 7.dp.toPx(), center = pt, style = Stroke(1.5.dp.toPx()))
        }
    }
}

@Composable
private fun ColorShadeVisual(spec: VisualSpec) {
    val oddIdx = spec.primaryData.getOrNull(0) ?: 0
    val diffLevel = spec.primaryData.getOrNull(1) ?: 1
    val baseColor = Color(spec.primaryColorHex)
    val altColor = Color(spec.secondaryColorHex)
    // Scale subtlety by difficulty: Beginner/Easy uses vivid contrast, Master uses close shade shift
    val blendFactor = when (diffLevel) {
        1 -> 0.85f
        2 -> 0.65f
        3 -> 0.48f
        4 -> 0.36f
        else -> 0.28f
    }
    val oddColor = lerp(baseColor, altColor, blendFactor)

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        repeat(4) { idx ->
            val swatchColor = if (idx == oddIdx) oddColor else baseColor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(swatchColor)
                        .border(2.dp, PrismWhite.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "#${idx + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrismWhite,
                )
            }
        }
    }
}

@Composable
private fun GridTransformVisual(spec: VisualSpec, theme: NinjaThemePreset) {
    val lit = spec.primaryData.toSet()
    val isMirror = spec.kind == "MIRROR_GRID"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        NumberedThreeByThreeGrid(lit = lit, accent = theme.primaryColor)
        Spacer(modifier = Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isMirror) "↔" else "↻",
                fontSize = 34.sp,
                color = theme.goldColor,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (isMirror) "FLIP\nLEFT ↔ RIGHT" else "ROTATE\n90° CW",
                style = MaterialTheme.typography.labelSmall,
                color = MistSilver,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CompletionGridVisual(spec: VisualSpec, theme: NinjaThemePreset) {
    val lit = spec.primaryData.toSet()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NumberedThreeByThreeGrid(lit = lit, accent = theme.secondaryColor)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cells are numbered 1 to 9 (left → right, top → bottom)",
            style = MaterialTheme.typography.labelSmall,
            color = MistSilver,
        )
    }
}

@Composable
private fun NumberedThreeByThreeGrid(
    lit: Set<Int>,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (r in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0 until 3) {
                    val idx = r * 3 + c
                    val isLit = idx in lit
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isLit) accent.copy(alpha = 0.85f) else Color(0xFF111936))
                            .border(
                                width = if (isLit) 2.dp else 1.dp,
                                color = if (isLit) PrismWhite else accent.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(10.dp),
                            ),
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLit) Color(0xFF040712) else MistSilver.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternFramesVisual(spec: VisualSpec, theme: NinjaThemePreset) {
    val counts = spec.primaryData
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        counts.forEachIndexed { frameIdx, litCount ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0C142B))
                        .border(1.dp, theme.primaryColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(6.dp),
                ) {
                    for (r in 0 until 3) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (c in 0 until 3) {
                                val idx = r * 3 + c
                                val on = idx < litCount
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (on) theme.primaryColor else Color(0xFF1C2544)),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("#${frameIdx + 1}", style = MaterialTheme.typography.labelSmall, color = MistSilver)
            }
        }

        // Frame #4 ?
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.goldColor.copy(alpha = 0.14f))
                    .border(1.5.dp, theme.goldColor, RoundedCornerShape(12.dp)),
            ) {
                Text("?", style = MaterialTheme.typography.headlineMedium, color = theme.goldColor)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("#4", style = MaterialTheme.typography.labelSmall, color = theme.goldColor)
        }
    }
}

@Composable
private fun SpatialCubesVisual(spec: VisualSpec, theme: NinjaThemePreset) {
    val cols = spec.primaryData.ifEmpty { listOf(2, 3, 1) }
    val maxH = (cols.maxOrNull() ?: 3).coerceAtLeast(1)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp),
    ) {
        val colSpacing = size.width / (cols.size + 1)
        val cubeW = (size.width / 7.5f).coerceIn(26f, 48f)
        val cubeH = (size.height / (maxH + 1.6f)).coerceIn(18f, 30f)
        val baseY = size.height - 18f

        cols.forEachIndexed { colIdx, height ->
            val cx = colSpacing * (colIdx + 1)
            for (level in 0 until height) {
                val topY = baseY - (level + 1) * cubeH
                // Front face
                drawRect(
                    color = theme.primaryColor.copy(alpha = 0.72f),
                    topLeft = Offset(cx - cubeW / 2f, topY),
                    size = Size(cubeW, cubeH),
                )
                // Top isometric diamond face
                val topFace = Path().apply {
                    moveTo(cx - cubeW / 2f, topY)
                    lineTo(cx - cubeW / 2f + cubeW * 0.28f, topY - cubeH * 0.38f)
                    lineTo(cx + cubeW / 2f + cubeW * 0.28f, topY - cubeH * 0.38f)
                    lineTo(cx + cubeW / 2f, topY)
                    close()
                }
                drawPath(topFace, color = PrismWhite.copy(alpha = 0.85f))

                // Right isometric side face
                val sideFace = Path().apply {
                    moveTo(cx + cubeW / 2f, topY)
                    lineTo(cx + cubeW / 2f + cubeW * 0.28f, topY - cubeH * 0.38f)
                    lineTo(cx + cubeW / 2f + cubeW * 0.28f, topY + cubeH - cubeH * 0.38f)
                    lineTo(cx + cubeW / 2f, topY + cubeH)
                    close()
                }
                drawPath(sideFace, color = theme.secondaryColor.copy(alpha = 0.85f))

                // Crisp outline
                drawRect(
                    color = Color(0xFF060B1A),
                    topLeft = Offset(cx - cubeW / 2f, topY),
                    size = Size(cubeW, cubeH),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
        }
    }
}

/**
 * Animated neon energy particle burst behind the victory trophy on the Result Screen.
 */
@Composable
fun NinjaVictoryParticles(
    primaryColor: Color,
    goldColor: Color,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "victory_particles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.48f
        val count = 14
        for (i in 0 until count) {
            val angle = (2.0 * PI * i / count) + phase * 0.5
            val t = (phase + i * 0.07f) % 1f
            val r = maxR * (0.22f + 0.78f * t)
            val alpha = (1f - t).coerceIn(0f, 1f)
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            val color = if (i % 2 == 0) goldColor else primaryColor
            drawCircle(
                color = color.copy(alpha = alpha * 0.85f),
                radius = (4.5f - t * 2.5f).dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}
