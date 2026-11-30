package com.example.brickblast.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.brickblast.BrickSessionState
import com.example.brickblast.engine.BrickPhysicsEngine
import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BRICK_GRID_ROWS
import com.example.brickblast.model.BrickEntity
import com.example.brickblast.model.BrickKind
import com.example.brickblast.model.BrickSettings
import com.example.performance.LocalPerformanceSettings
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

private val STROKE_BRICK_NORMAL = Stroke(width = 3.4f)
private val STROKE_BRICK_HEAVY = Stroke(width = 5.5f)
private val STROKE_FROZEN = Stroke(width = 3f)
private val STROKE_ORB = Stroke(width = 4f)
private val STROKE_LAUNCHER = Stroke(width = 3f)
private val STROKE_FRAME = Stroke(width = 3.5f)
private val DANGER_DASH = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)

/**
 * High-performance 60 FPS Jetpack Compose Canvas rendering all 13 brick types,
 * glowing balls & trails, reflected aim beam, pickup orbs, lasers & explosion particles.
 */
@Composable
fun BrickBlastPlayfieldCanvas(
    session: BrickSessionState,
    settings: BrickSettings,
    onAimUpdate: (Float, Float) -> Unit,
    onAimCancel: () -> Unit,
    onReleaseShoot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestSession by rememberUpdatedState(session)
    val latestAimUpdate by rememberUpdatedState(onAimUpdate)
    val latestAimCancel by rememberUpdatedState(onAimCancel)
    val latestRelease by rememberUpdatedState(onReleaseShoot)

    val perf = LocalPerformanceSettings.current
    val enableGlow = perf.enableNeonGlow
    val enableShake = perf.enableScreenShake

    val hpPaint = remember(enableGlow) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            if (enableGlow) {
                setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(180, 0, 0, 0))
            }
        }
    }
    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val theme = settings.theme
    val ballSkin = settings.ballSkin

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("brick_blast_playfield_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val s = latestSession
                    if (s.isShooting || s.isPaused || s.isVictory || s.isGameOver) {
                        return@awaitEachGesture
                    }
                    val cellW = size.width.toFloat() / BRICK_GRID_COLS
                    val cellH = size.height.toFloat() / BRICK_GRID_ROWS
                    val launchPxX = s.launcherX * cellW
                    val launchPxY = BrickPhysicsEngine.LAUNCH_Y * cellH

                    fun emitAimForPosition(pos: Offset) {
                        val rawDx = pos.x - launchPxX
                        val rawDy = pos.y - launchPxY
                        // Support both direct-aim (finger above launcher) & slingshot pull-back (finger below)
                        val dirX = if (rawDy < -18f) rawDx else -rawDx
                        val dirY = if (rawDy < -18f) rawDy else -rawDy
                        if (hypot(dirX, dirY) > 10f) {
                            latestAimUpdate(dirX, if (dirY > -15f) -15f else dirY)
                        }
                    }

                    emitAimForPosition(down.position)
                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            break
                        }
                        if (change.position.y > size.height * 1.05f) {
                            cancelled = true
                            latestAimCancel()
                        } else {
                            cancelled = false
                            emitAimForPosition(change.position)
                        }
                    }
                    if (!cancelled) {
                        latestRelease()
                    }
                }
            },
    ) {
        val cellW = size.width / BRICK_GRID_COLS
        val cellH = size.height / BRICK_GRID_ROWS
        val cellMin = min(cellW, cellH)

        // Screen shake offset on explosions & boss hits (disabled in Reduce Animations / Battery Saver)
        val shakeMag = if (enableShake) session.screenShake * cellMin * 0.22f else 0f
        val shakeX = if (shakeMag > 0.2f) sin(session.screenShake * 45f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.2f) sin(session.screenShake * 62f) * shakeMag * 0.7f else 0f

        drawContext.canvas.save()
        drawContext.canvas.translate(shakeX, shakeY)

        // 1. Arena Background + Subtle Cyber Grid
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(theme.boardColor, theme.bgBottom)),
            cornerRadius = CornerRadius(24f, 24f),
        )
        if (enableGlow) {
            val gridColor = theme.borderColor.copy(alpha = 0.08f)
            for (c in 1 until BRICK_GRID_COLS) {
                drawLine(gridColor, Offset(c * cellW, 0f), Offset(c * cellW, size.height), strokeWidth = 1.2f)
            }
            for (r in 1 until BRICK_GRID_ROWS) {
                drawLine(gridColor, Offset(0f, r * cellH), Offset(size.width, r * cellH), strokeWidth = 1.2f)
            }
        }

        // 2. Bottom Danger Line (Row 10)
        val dangerY = (BRICK_GRID_ROWS - 1) * cellH
        drawLine(
            color = Color(0xFFFF3B5C).copy(alpha = 0.72f),
            start = Offset(10f, dangerY),
            end = Offset(size.width - 10f, dangerY),
            strokeWidth = 3f,
            pathEffect = DANGER_DASH,
        )

        // 3. Draw All Bricks (13 types with adaptive glow, bevel, overlays & crisp HP numbers)
        for (brick in session.bricks) {
            drawNeonBrick(brick, cellW, cellH, hpPaint, badgePaint, enableGlow)
        }

        // 4. Draw Collectible Pickup Orbs (+1/+2/+3 Balls & Bonus Power-ups)
        for (orb in session.pickups) {
            val ox = (orb.col + 0.5f) * cellW
            val oy = (orb.row + 0.5f) * cellH
            val orbR = cellMin * 0.30f
            val accent = orb.powerUp?.let { Color(it.accentHex) } ?: Color(0xFF10D978)
            if (enableGlow) {
                drawCircle(accent.copy(alpha = 0.24f), radius = orbR * 1.42f, center = Offset(ox, oy))
            }
            drawCircle(Color(0xFF0D1433), radius = orbR, center = Offset(ox, oy))
            drawCircle(accent, radius = orbR, center = Offset(ox, oy), style = STROKE_ORB)
            badgePaint.textSize = cellMin * 0.31f
            badgePaint.color = android.graphics.Color.WHITE
            val text = orb.powerUp?.emoji ?: "+${orb.bonusBalls}"
            drawContext.canvas.nativeCanvas.drawText(text, ox, oy + badgePaint.textSize * 0.35f, badgePaint)
        }

        // 5. Draw Plasma Lasers (Rainbow Brick & Laser Ball Booster)
        for (laser in session.lasers) {
            val col = Color(laser.colorHex)
            val alpha = laser.life.coerceIn(0f, 1f)
            if (laser.isHorizontal) {
                val y = laser.index * cellH
                drawLine(col.copy(alpha = alpha * 0.38f), Offset(0f, y), Offset(size.width, y), strokeWidth = cellH * 0.62f)
                drawLine(Color.White.copy(alpha = alpha), Offset(0f, y), Offset(size.width, y), strokeWidth = cellH * 0.16f)
            } else {
                val x = laser.index * cellW
                drawLine(col.copy(alpha = alpha * 0.38f), Offset(x, 0f), Offset(x, size.height), strokeWidth = cellW * 0.62f)
                drawLine(Color.White.copy(alpha = alpha), Offset(x, 0f), Offset(x, size.height), strokeWidth = cellW * 0.16f)
            }
        }

        // 6. Draw Dotted Reflected Aim Trajectory Beam
        if (session.isAiming && session.aimTrajectory.size >= 2) {
            val pts = session.aimTrajectory.map { (gx, gy) -> Offset(gx * cellW, gy * cellH) }
            val beamColor = when {
                session.fireBallActive -> Color(0xFFFF6B35)
                session.megaBallActive -> Color(0xFFC048FF)
                else -> ballSkin.trailColor
            }
            // Subtle beam ribbon
            for (i in 0 until pts.lastIndex) {
                drawLine(
                    color = beamColor.copy(alpha = 0.28f),
                    start = pts[i],
                    end = pts[i + 1],
                    strokeWidth = cellMin * 0.24f,
                    cap = StrokeCap.Round,
                )
            }
            // Glowing evenly-spaced white plasma dots along segments
            val spacing = cellMin * 0.44f
            var carry = 0f
            for (i in 0 until pts.lastIndex) {
                val a = pts[i]
                val b = pts[i + 1]
                val segLen = hypot(b.x - a.x, b.y - a.y)
                if (segLen < 1f) continue
                val ux = (b.x - a.x) / segLen
                val uy = (b.y - a.y) / segLen
                var d = spacing - carry
                while (d <= segLen) {
                    val px = a.x + ux * d
                    val py = a.y + uy * d
                    drawCircle(beamColor.copy(alpha = 0.48f), radius = cellMin * 0.16f, center = Offset(px, py))
                    drawCircle(Color.White, radius = cellMin * 0.10f, center = Offset(px, py))
                    d += spacing
                }
                carry = (segLen - (d - spacing)).coerceIn(0f, spacing)
            }
        }

        // 7. Draw Launcher Ball & Ball Count Badge
        val launchX = session.launcherX * cellW
        val launchY = BrickPhysicsEngine.LAUNCH_Y * cellH
        val launchColor = when {
            session.fireBallActive -> Color(0xFFFF6B35)
            session.megaBallActive -> Color(0xFFC048FF)
            else -> ballSkin.trailColor
        }
        drawCircle(launchColor.copy(alpha = 0.32f), radius = cellMin * 0.38f, center = Offset(launchX, launchY))
        drawCircle(ballSkin.coreColor, radius = cellMin * 0.21f, center = Offset(launchX, launchY))
        drawCircle(launchColor, radius = cellMin * 0.21f, center = Offset(launchX, launchY), style = STROKE_LAUNCHER)

        badgePaint.textSize = cellMin * 0.30f
        badgePaint.color = android.graphics.Color.WHITE
        val shownBalls = if (session.isShooting) session.ballsQueuedToSpawn + session.balls.size else session.ballCount
        drawContext.canvas.nativeCanvas.drawText(
            "×$shownBalls",
            (launchX + cellMin * 0.58f).coerceAtMost(size.width - cellMin * 0.55f),
            launchY + badgePaint.textSize * 0.32f,
            badgePaint,
        )

        // Next landing indicator if balls already started returning
        session.nextLauncherX?.let { nx ->
            val npx = nx * cellW
            drawCircle(Color(0xFF00E5FF).copy(alpha = 0.5f), radius = cellMin * 0.18f, center = Offset(npx, launchY))
        }

        // 8. Draw Flying Balls + Adaptive Neon Trails
        for (ball in session.balls) {
            val trailColor = when {
                session.fireBallActive -> Color(0xFFFF6B35)
                session.megaBallActive -> Color(0xFFC048FF)
                else -> ballSkin.trailColor
            }
            val coreColor = when {
                session.fireBallActive -> Color(0xFFFFF3B0)
                session.megaBallActive -> Color(0xFFF5D0FE)
                else -> ballSkin.coreColor
            }
            val rPx = ball.radius * cellMin
            if (enableGlow) {
                ball.trail.forEachIndexed { idx, (tx, ty) ->
                    val frac = (idx + 1).toFloat() / (ball.trail.size + 1)
                    drawCircle(
                        color = trailColor.copy(alpha = frac * 0.42f),
                        radius = rPx * (0.55f + frac * 0.65f),
                        center = Offset(tx * cellW, ty * cellH),
                    )
                }
            }
            val bx = ball.x * cellW
            val by = ball.y * cellH
            if (enableGlow) {
                drawCircle(trailColor.copy(alpha = 0.48f), radius = rPx * 1.48f, center = Offset(bx, by))
            }
            drawCircle(coreColor, radius = rPx, center = Offset(bx, by))
        }

        // 9. Draw Shatter / Explosion Particles
        for (p in session.particles) {
            val alpha = p.life.coerceIn(0f, 1f)
            drawCircle(
                color = Color(p.colorHex).copy(alpha = alpha),
                radius = p.size * cellMin * (0.5f + alpha * 0.7f),
                center = Offset(p.x * cellW, p.y * cellH),
            )
        }

        // Outer neon arena frame
        drawRoundRect(
            color = theme.borderColor.copy(alpha = 0.55f),
            cornerRadius = CornerRadius(24f, 24f),
            style = STROKE_FRAME,
        )

        drawContext.canvas.restore()
    }
}

private fun DrawScope.drawNeonBrick(
    b: BrickEntity,
    cellW: Float,
    cellH: Float,
    hpPaint: Paint,
    badgePaint: Paint,
    enableGlow: Boolean,
) {
    val pad = min(cellW, cellH) * 0.065f
    val left = b.col * cellW + pad
    val top = b.row * cellH + pad
    val w = b.widthCells * cellW - pad * 2f
    val h = b.heightCells * cellH - pad * 2f
    val corner = CornerRadius(min(w, h) * 0.22f, min(w, h) * 0.22f)

    val neonColor = Color(BrickPhysicsEngine.colorHexForBrick(b))

    // Outer neon halo (skipped on Low Graphics / Battery Saver to halve per-brick overdraw!)
    if (enableGlow) {
        drawRoundRect(
            color = neonColor.copy(alpha = 0.24f + b.hitFlash * 0.35f),
            topLeft = Offset(left - 3f, top - 3f),
            size = Size(w + 6f, h + 6f),
            cornerRadius = CornerRadius(corner.x + 3f, corner.y + 3f),
        )
    }

    // Brick body fill
    if (!enableGlow && b.kind == BrickKind.NORMAL) {
        drawRoundRect(
            color = neonColor.copy(alpha = 0.52f),
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = corner,
        )
    } else {
        val fillBrush = when (b.kind) {
            BrickKind.RAINBOW -> Brush.linearGradient(
                listOf(Color(0xFFFF3B5C), Color(0xFFFFD54F), Color(0xFF10D978), Color(0xFF00E5FF), Color(0xFFE040FB)),
                start = Offset(left, top),
                end = Offset(left + w, top + h),
            )
            BrickKind.GOLDEN -> Brush.linearGradient(
                listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFB45309)),
                start = Offset(left, top),
                end = Offset(left + w, top + h),
            )
            BrickKind.STEEL -> Brush.linearGradient(
                listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B)),
                start = Offset(left, top),
                end = Offset(left + w, top + h),
            )
            else -> Brush.verticalGradient(
                listOf(neonColor.copy(alpha = 0.72f), neonColor.copy(alpha = 0.28f)),
                startY = top,
                endY = top + h,
            )
        }
        drawRoundRect(brush = fillBrush, topLeft = Offset(left, top), size = Size(w, h), cornerRadius = corner)
    }

    // Top specular gloss highlight
    if (enableGlow) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.20f),
            topLeft = Offset(left + 4f, top + 3f),
            size = Size((w - 8f).coerceAtLeast(1f), (h * 0.24f).coerceAtLeast(2f)),
            cornerRadius = CornerRadius(corner.x * 0.6f, corner.y * 0.6f),
        )
    }

    // Crisp luminous neon border (zero Stroke object allocation per brick!)
    drawRoundRect(
        color = if (b.hitFlash > 0.2f) Color.White else neonColor,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = corner,
        style = if (b.kind == BrickKind.BOSS || b.kind == BrickKind.HIGH_HEALTH) STROKE_BRICK_HEAVY else STROKE_BRICK_NORMAL,
    )

    // Frozen crystal frost overlay
    if (b.frozenLayers > 0) {
        drawRoundRect(
            color = Color(0xFFBAE6FD).copy(alpha = 0.38f),
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = Color(0xFFE0F2FE),
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(w - 4f, h - 4f),
            cornerRadius = corner,
            style = STROKE_FROZEN,
        )
    }

    // Shield energy bars on top & bottom
    if (b.shieldHits > 0) {
        drawLine(Color(0xFF60A5FA), Offset(left + 6f, top + 3f), Offset(left + w - 6f, top + 3f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFF60A5FA), Offset(left + 6f, top + h - 3f), Offset(left + w - 6f, top + h - 3f), strokeWidth = 5f, cap = StrokeCap.Round)
    }

    // White impact flash
    if (b.hitFlash > 0.05f) {
        drawRoundRect(
            color = Color.White.copy(alpha = b.hitFlash * 0.45f),
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = corner,
        )
    }

    // Boss health bar
    if (b.kind == BrickKind.BOSS) {
        val barW = w * 0.78f
        val barH = h * 0.10f
        val barX = left + (w - barW) / 2f
        val barY = top + h - barH - 8f
        val ratio = (b.hp.toFloat() / b.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
        drawRoundRect(Color.Black.copy(alpha = 0.55f), Offset(barX, barY), Size(barW, barH), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFFFFD54F), Offset(barX, barY), Size(barW * ratio, barH), CornerRadius(6f, 6f))
    }

    // Centered HP number or Steel gear
    val centerX = left + w / 2f
    val centerY = top + h / 2f
    if (b.kind == BrickKind.STEEL) {
        hpPaint.textSize = min(w, h) * 0.46f
        drawContext.canvas.nativeCanvas.drawText("⚙️", centerX, centerY + hpPaint.textSize * 0.36f, hpPaint)
    } else {
        val hpStr = b.hp.toString()
        val scale = when {
            b.kind == BrickKind.BOSS -> 0.34f
            hpStr.length >= 3 -> 0.36f
            else -> 0.44f
        }
        hpPaint.textSize = min(w, h) * scale
        drawContext.canvas.nativeCanvas.drawText(
            hpStr,
            centerX,
            centerY + hpPaint.textSize * 0.36f + (if (b.kind.badge.isNotEmpty() && b.kind != BrickKind.BOSS) h * 0.08f else 0f),
            hpPaint,
        )

        // Small top-right / top-center special badge for non-normal bricks
        if (b.kind.badge.isNotEmpty()) {
            badgePaint.textSize = min(w, h) * (if (b.kind == BrickKind.BOSS) 0.24f else 0.26f)
            badgePaint.color = android.graphics.Color.WHITE
            val by = if (b.kind == BrickKind.BOSS) top + badgePaint.textSize * 1.15f else top + badgePaint.textSize * 1.05f
            val bx = if (b.kind == BrickKind.BOSS) centerX else left + w - badgePaint.textSize * 0.72f
            drawContext.canvas.nativeCanvas.drawText(b.kind.badge, bx, by, badgePaint)
        }
    }
}

/**
 * Custom vibrant neon Canvas hero art for the Game Zone Hub Card (no external image needed).
 */
@Composable
fun BrickBlastHubHeroArt(modifier: Modifier = Modifier) {
    val hpPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(180, 0, 0, 0))
        }
    }

    Canvas(modifier = modifier) {
        // Deep cyber-violet cosmic backdrop
        drawRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF1E0B38), Color(0xFF10183B), Color(0xFF0A0E24)),
            ),
        )

        // Draw neon glowing brick wall clusters on left & right (inspired by uploaded screenshots)
        val cols = 9
        val rows = 4
        val cellW = size.width / cols
        val cellH = size.height / (rows + 0.6f)

        data class SampleBrick(val c: Int, val r: Int, val label: String, val color: Color)
        val samples = listOf(
            SampleBrick(0, 0, "20", Color(0xFF00E5FF)),
            SampleBrick(1, 0, "35", Color(0xFFFFD54F)),
            SampleBrick(2, 0, "50", Color(0xFFE040FB)),
            SampleBrick(6, 0, "100", Color(0xFFFF7A59)),
            SampleBrick(7, 0, "130", Color(0xFFFF3B5C)),
            SampleBrick(8, 0, "200", Color(0xFFC048FF)),
            SampleBrick(0, 1, "35", Color(0xFFFFD54F)),
            SampleBrick(1, 1, "50", Color(0xFFE040FB)),
            SampleBrick(2, 1, "💣", Color(0xFFFF3B5C)),
            SampleBrick(6, 1, "🌈", Color(0xFF10D978)),
            SampleBrick(7, 1, "35", Color(0xFF00E5FF)),
            SampleBrick(8, 1, "50", Color(0xFFE040FB)),
            SampleBrick(0, 2, "50", Color(0xFFE040FB)),
            SampleBrick(1, 2, "20", Color(0xFF00E5FF)),
            SampleBrick(7, 2, "👑", Color(0xFFFFD54F)),
            SampleBrick(8, 2, "20", Color(0xFF10D978)),
        )

        val pad = 5f
        for (sb in samples) {
            val l = sb.c * cellW + pad
            val t = sb.r * cellH + pad + 8f
            val w = cellW - pad * 2
            val h = cellH - pad * 2
            drawRoundRect(
                color = sb.color.copy(alpha = 0.26f),
                topLeft = Offset(l - 3f, t - 3f),
                size = Size(w + 6f, h + 6f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(sb.color.copy(alpha = 0.65f), sb.color.copy(alpha = 0.20f)), t, t + h),
                topLeft = Offset(l, t),
                size = Size(w, h),
                cornerRadius = CornerRadius(10f, 10f),
            )
            drawRoundRect(
                color = sb.color,
                topLeft = Offset(l, t),
                size = Size(w, h),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3f),
            )
            hpPaint.textSize = min(w, h) * 0.44f
            drawContext.canvas.nativeCanvas.drawText(
                sb.label,
                l + w / 2f,
                t + h / 2f + hpPaint.textSize * 0.36f,
                hpPaint,
            )
        }

        // Ricocheting glowing violet + white energy ball volley stream across the center!
        val p0 = Offset(size.width * 0.48f, size.height * 0.92f)
        val p1 = Offset(size.width * 0.24f, size.height * 0.56f)
        val p2 = Offset(size.width * 0.65f, size.height * 0.30f)
        val p3 = Offset(size.width * 0.36f, size.height * 0.06f)
        val beamPts = listOf(p0, p1, p2, p3)
        for (i in 0 until beamPts.lastIndex) {
            drawLine(
                color = Color(0xFFC048FF).copy(alpha = 0.45f),
                start = beamPts[i],
                end = beamPts[i + 1],
                strokeWidth = 22f,
                cap = StrokeCap.Round,
            )
            val a = beamPts[i]
            val b = beamPts[i + 1]
            val steps = 5
            for (s in 0..steps) {
                val frac = s.toFloat() / steps
                val cx = a.x + (b.x - a.x) * frac
                val cy = a.y + (b.y - a.y) * frac
                drawCircle(Color(0xFFE040FB).copy(alpha = 0.6f), radius = 11f, center = Offset(cx, cy))
                drawCircle(Color.White, radius = 6.5f, center = Offset(cx, cy))
            }
        }
    }
}
