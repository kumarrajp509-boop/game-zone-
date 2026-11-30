package com.example.ludo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ludo.model.DiceSkin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun LudoDice3D(
    value: Int,
    isRolling: Boolean,
    canRoll: Boolean,
    turnGlowColor: Color,
    skin: DiceSkin,
    highGraphics3D: Boolean,
    onRollClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
) {
    val density = LocalDensity.current.density
    var displayedFace by remember { mutableIntStateOf(value.coerceIn(1, 6)) }

    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }
    val rotZ = remember { Animatable(0f) }
    val bounceY = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }

    // Synchronize final settled face whenever rolling finishes
    LaunchedEffect(value, isRolling) {
        if (!isRolling) {
            displayedFace = value.coerceIn(1, 6)
        }
    }

    // Realistic 3D tumble, face cycling, parabolic bounce, and landing squash
    LaunchedEffect(isRolling) {
        if (isRolling) {
            val tumbleJob = launch {
                while (true) {
                    displayedFace = Random.nextInt(1, 7)
                    delay(65L)
                }
            }
            if (highGraphics3D) {
                val spinX = launch {
                    rotX.snapTo(0f)
                    rotX.animateTo(720f, tween(520, easing = FastOutSlowInEasing))
                }
                val spinY = launch {
                    rotY.snapTo(0f)
                    rotY.animateTo(540f, tween(520, easing = FastOutSlowInEasing))
                }
                val spinZ = launch {
                    rotZ.snapTo(0f)
                    rotZ.animateTo(360f, tween(520, easing = LinearEasing))
                }
                val jump = launch {
                    bounceY.snapTo(0f)
                    bounceY.animateTo(1f, tween(520, easing = LinearEasing))
                }
                spinX.join()
                spinY.join()
                spinZ.join()
                jump.join()
            } else {
                delay(480L)
            }
            tumbleJob.cancel()
            rotX.snapTo(0f)
            rotY.snapTo(0f)
            rotZ.snapTo(0f)
            bounceY.snapTo(0f)
            // Crisp landing squash & spring bounce
            scaleAnim.snapTo(1.22f)
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dice_turn_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dice_glow_pulse",
    )

    val jumpArcOffset = if (highGraphics3D && isRolling) {
        -sin(bounceY.value * PI.toFloat()) * 22f * density
    } else {
        0f
    }

    val interactionSource = remember { MutableInteractionSource() }
    val readyScale = if (canRoll && !isRolling) 1f + pulse * 0.055f else 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + 18.dp)
            .clip(RoundedCornerShape(22.dp))
            .testTag("ludo_dice_button")
            .semantics {
                contentDescription = if (canRoll) {
                    "Roll dice, current value $displayedFace"
                } else {
                    "Dice showing $displayedFace"
                }
            }
            .clickable(
                enabled = canRoll && !isRolling,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = turnGlowColor),
                role = Role.Button,
                onClick = onRollClick,
            ),
    ) {
        // Outer active turn glowing aura & floating drop shadow
        Canvas(modifier = Modifier.size(size + 18.dp)) {
            if (canRoll || isRolling) {
                val glowRadius = this.size.minDimension * (0.48f + pulse * 0.08f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            turnGlowColor.copy(alpha = 0.48f + pulse * 0.25f),
                            turnGlowColor.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = center,
                )
            }
            // Ground shadow underneath bouncing 3D dice
            val shadowScale = (1f - (if (isRolling) sin(bounceY.value * PI.toFloat()) * 0.28f else 0f))
            drawOval(
                color = Color.Black.copy(alpha = 0.45f * shadowScale),
                topLeft = Offset(
                    this.size.width * 0.22f,
                    this.size.height * 0.80f,
                ),
                size = Size(
                    this.size.width * 0.56f * shadowScale,
                    this.size.height * 0.13f * shadowScale,
                ),
            )
        }

        // 3D Extruded Glossy Dice Cube Face
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    rotationX = if (highGraphics3D) rotX.value else 0f
                    rotationY = if (highGraphics3D) rotY.value else 0f
                    rotationZ = if (highGraphics3D) rotZ.value else 0f
                    cameraDistance = 10f * density
                    translationY = jumpArcOffset
                    val s = scaleAnim.value * readyScale
                    scaleX = s
                    scaleY = s
                },
        ) {
            drawGlossy3DDiceFace(
                face = displayedFace,
                skin = skin,
                turnGlowColor = turnGlowColor,
                isActive = canRoll || isRolling,
                highGraphics3D = highGraphics3D,
            )
        }
    }
}

private fun DrawScope.drawGlossy3DDiceFace(
    face: Int,
    skin: DiceSkin,
    turnGlowColor: Color,
    isActive: Boolean,
    highGraphics3D: Boolean,
) {
    val w = size.width
    val h = size.height
    val corner = w * 0.22f

    // 1. 3D underside bevel thickness
    if (highGraphics3D) {
        drawRoundRect(
            color = skin.bodyDark.copy(alpha = 0.95f),
            topLeft = Offset(0f, h * 0.07f),
            size = Size(w, h * 0.93f),
            cornerRadius = CornerRadius(corner, corner),
        )
    }

    // 2. Main sculpted cube face with studio gradient lighting
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(skin.bodyLight, skin.bodyDark),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
        topLeft = Offset.Zero,
        size = Size(w, h * if (highGraphics3D) 0.94f else 1f),
        cornerRadius = CornerRadius(corner, corner),
    )

    // 3. Recessed glossy concave center dish
    val dishPad = w * 0.10f
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                skin.bodyLight.copy(alpha = 0.96f),
                skin.bodyDark.copy(alpha = 0.35f),
            ),
            center = Offset(w * 0.42f, h * 0.38f),
            radius = w * 0.65f,
        ),
        topLeft = Offset(dishPad, dishPad),
        size = Size(w - dishPad * 2f, h * 0.94f - dishPad * 2f),
        cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f),
    )

    // 4. Glossy top specular highlight strip
    if (highGraphics3D) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.45f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = h * 0.38f,
            ),
            topLeft = Offset(w * 0.08f, h * 0.04f),
            size = Size(w * 0.84f, h * 0.34f),
            cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
        )
    }

    // 5. Glowing metallic/neon rim border
    drawRoundRect(
        color = if (isActive) turnGlowColor else skin.rimColor.copy(alpha = 0.72f),
        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
        size = Size(w - 2.dp.toPx(), h * 0.94f - 2.dp.toPx()),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = if (isActive) 2.4.dp.toPx() else 1.5.dp.toPx()),
    )

    // 6. Recessed 3D pips
    val pipCoords = when (face.coerceIn(1, 6)) {
        1 -> listOf(0.50f to 0.50f)
        2 -> listOf(0.28f to 0.28f, 0.72f to 0.72f)
        3 -> listOf(0.27f to 0.27f, 0.50f to 0.50f, 0.73f to 0.73f)
        4 -> listOf(0.28f to 0.28f, 0.72f to 0.28f, 0.28f to 0.72f, 0.72f to 0.72f)
        5 -> listOf(0.28f to 0.28f, 0.72f to 0.28f, 0.50f to 0.50f, 0.28f to 0.72f, 0.72f to 0.72f)
        else -> listOf(
            0.28f to 0.25f, 0.72f to 0.25f,
            0.28f to 0.50f, 0.72f to 0.50f,
            0.28f to 0.75f, 0.72f to 0.75f,
        )
    }

    val pipRadius = if (face == 1) w * 0.125f else w * 0.088f
    val faceH = h * if (highGraphics3D) 0.94f else 1f
    val pipColor = if (face == 1 && skin == DiceSkin.IVORY_CLASSIC) Color(0xFFD9264B) else skin.pipColor

    pipCoords.forEach { (fx, fy) ->
        val pos = Offset(w * fx, faceH * fy)
        // Subtle bevel highlight below recessed pip
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = pipRadius * 1.05f,
            center = pos + Offset(0f, pipRadius * 0.22f),
        )
        // Deep pip body
        drawCircle(
            color = pipColor,
            radius = pipRadius,
            center = pos,
        )
        // Specular micro-dot inside pip
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = pipRadius * 0.32f,
            center = pos - Offset(pipRadius * 0.25f, pipRadius * 0.25f),
        )
    }
}
