package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

/**
 * Fast, sleek branded Splash Screen showing the official GAME ZONE – GAME KA KHAJANA logo
 * centered over a dark cosmic backdrop with neon blue & purple radial glow and smooth fade-in.
 */
@Composable
fun GameZoneSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            revealed = true
            delay(1050L)
            onFinished()
        }
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "splashLogoAlpha",
    )
    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.88f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splashLogoScale",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(260)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF040714),
                            Color(0xFF080D24),
                            Color(0xFF0C0720),
                        ),
                    ),
                )
                .drawBehind {
                    // Neon blue & purple radial halo behind the official logo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x552979FF), Color.Transparent),
                            center = Offset(size.width * 0.36f, size.height * 0.42f),
                            radius = size.minDimension * 0.56f,
                        ),
                        radius = size.minDimension * 0.56f,
                        center = Offset(size.width * 0.36f, size.height * 0.42f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55A855F7), Color.Transparent),
                            center = Offset(size.width * 0.64f, size.height * 0.52f),
                            radius = size.minDimension * 0.54f,
                        ),
                        radius = size.minDimension * 0.54f,
                        center = Offset(size.width * 0.64f, size.height * 0.52f),
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished,
                )
                .testTag("game_zone_splash_screen"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .alpha(logoAlpha)
                    .scale(logoScale),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(204.dp)
                        .clip(RoundedCornerShape(42.dp))
                        .background(Color(0xFF02040E))
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFF28C8FF),
                                    Color(0xFFB14CFF),
                                    Color(0xFFFFC933),
                                ),
                            ),
                            shape = RoundedCornerShape(42.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_game_zone_logo),
                        contentDescription = "GAME ZONE Official Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "GAME ",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                        ),
                        color = Color(0xFFF6F9FF),
                    )
                    Text(
                        text = "ZONE",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                        ),
                        color = Color(0xFFFFC933),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.dp)
                            .background(Color(0xFF28C8FF)),
                    )
                    Text(
                        text = "GAME KA KHAJANA",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.2.sp,
                        ),
                        color = Color(0xFFDDE8FF),
                    )
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.dp)
                            .background(Color(0xFFB14CFF)),
                    )
                }
            }
        }
    }
}
