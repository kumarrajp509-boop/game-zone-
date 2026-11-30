package com.example.ludo.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ludo.model.LudoGameState
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class ConfettiPiece(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float,
    val spin: Float,
    val wDp: Float,
    val hDp: Float,
    val color: Color,
)

private class FireworkSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
)

@Composable
fun LudoVictoryOverlay(
    state: LudoGameState,
    highGraphics3D: Boolean,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val winnerColor = state.winnerColor ?: state.currentTurnColor
    val winnerSeat = state.seats.firstOrNull { it.color == winnerColor }
    val winnerName = winnerSeat?.name ?: winnerColor.displayName

    val palette = remember {
        listOf(
            Color(0xFFFF3B5C),
            Color(0xFF10D978),
            Color(0xFFFFC928),
            Color(0xFF2994FF),
            Color(0xFFC048FF),
            Color(0xFF00E5FF),
        )
    }

    val confetti = remember {
        val rng = Random(7741)
        List(if (highGraphics3D) 72 else 28) {
            ConfettiPiece(
                x = rng.nextFloat(),
                y = -rng.nextFloat() * 0.9f,
                vx = (rng.nextFloat() - 0.5f) * 0.16f,
                vy = 0.22f + rng.nextFloat() * 0.26f,
                angle = rng.nextFloat() * 360f,
                spin = (rng.nextFloat() - 0.5f) * 320f,
                wDp = 5f + rng.nextFloat() * 5f,
                hDp = 3f + rng.nextFloat() * 3.5f,
                color = palette[it % palette.size],
            )
        }
    }
    val fireworks = remember { mutableListOf<FireworkSpark>() }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(highGraphics3D) {
        var lastNanos = 0L
        var burstTimer = 0f
        val rng = Random(System.currentTimeMillis())

        fun spawnFirework() {
            val ox = 0.18f + rng.nextFloat() * 0.64f
            val oy = 0.12f + rng.nextFloat() * 0.34f
            val burstColor = palette[rng.nextInt(palette.size)]
            val count = if (highGraphics3D) 26 else 12
            repeat(count) { i ->
                val a = (i / count.toFloat()) * 2f * PI.toFloat() + rng.nextFloat() * 0.2f
                val spd = 0.14f + rng.nextFloat() * 0.24f
                fireworks.add(
                    FireworkSpark(
                        x = ox,
                        y = oy,
                        vx = cos(a) * spd,
                        vy = sin(a) * spd,
                        life = 0f,
                        maxLife = 0.75f + rng.nextFloat() * 0.45f,
                        color = if (i % 3 == 0) Color.White else burstColor,
                    ),
                )
            }
        }

        spawnFirework()
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1e9f).coerceAtMost(0.045f)
                lastNanos = frameNanos
                burstTimer += dt
                if (burstTimer >= 0.95f) {
                    burstTimer = 0f
                    spawnFirework()
                }

                confetti.forEach { c ->
                    c.x += c.vx * dt
                    c.y += c.vy * dt
                    c.angle += c.spin * dt
                    if (c.y > 1.12f) {
                        c.y = -0.06f
                        c.x = rng.nextFloat()
                    }
                }

                val iter = fireworks.iterator()
                while (iter.hasNext()) {
                    val f = iter.next()
                    f.life += dt
                    if (f.life >= f.maxLife) {
                        iter.remove()
                    } else {
                        f.vx *= 0.96f
                        f.vy = f.vy * 0.96f + 0.14f * dt
                        f.x += f.vx * dt
                        f.y += f.vy * dt
                    }
                }
                frameTick++
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack.copy(alpha = 0.84f))
            .testTag("ludo_victory_overlay"),
    ) {
        // Fireworks & Confetti Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick
            val w = size.width
            val h = size.height

            fireworks.forEach { f ->
                val p = (f.life / f.maxLife).coerceIn(0f, 1f)
                val alpha = (1f - p * p).coerceIn(0f, 1f)
                val center = Offset(f.x * w, f.y * h)
                drawCircle(
                    color = f.color.copy(alpha = alpha * 0.35f),
                    radius = 8.dp.toPx() * (1f - p * 0.4f),
                    center = center,
                )
                drawCircle(
                    color = f.color.copy(alpha = alpha),
                    radius = 3.dp.toPx(),
                    center = center,
                )
            }

            confetti.forEach { c ->
                val px = c.x * w
                val py = c.y * h
                val cw = c.wDp.dp.toPx()
                val ch = c.hDp.dp.toPx()
                rotate(degrees = c.angle, pivot = Offset(px, py)) {
                    drawRect(
                        color = c.color.copy(alpha = 0.92f),
                        topLeft = Offset(px - cw / 2f, py - ch / 2f),
                        size = Size(cw, ch),
                    )
                }
            }
        }

        // Victory Card
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            winnerColor.primaryColor.copy(alpha = 0.24f),
                            DeepObsidian.copy(alpha = 0.96f),
                            SpaceBlack.copy(alpha = 0.98f),
                        ),
                    ),
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(VictoryGold, winnerColor.primaryColor, NeonPurple)),
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(22.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(VictoryGold.copy(alpha = 0.2f))
                    .border(2.dp, VictoryGold, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = VictoryGold,
                    modifier = Modifier.size(40.dp),
                )
            }

            Text(
                text = "ROYAL VICTORY!",
                style = MaterialTheme.typography.headlineMedium,
                color = VictoryGold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "$winnerName conquered Classic Ludo",
                style = MaterialTheme.typography.titleMedium,
                color = PrismWhite,
                textAlign = TextAlign.Center,
            )

            // Match Statistics Summary Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                VictoryStatChip(
                    label = "TURNS",
                    value = state.stats.totalTurns.toString(),
                    accent = NeonCyan,
                    modifier = Modifier.weight(1f),
                )
                VictoryStatChip(
                    label = "CAPTURES",
                    value = state.stats.capturesByColor.values.sum().toString(),
                    accent = Color(0xFFFF3B5C),
                    modifier = Modifier.weight(1f),
                )
                VictoryStatChip(
                    label = "REWARD",
                    value = "+${state.xpAwarded} XP",
                    accent = VictoryGold,
                    modifier = Modifier.weight(1f),
                )
            }

            // Podium Rankings
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassPanelSurface.copy(alpha = 0.72f))
                    .padding(12.dp),
            ) {
                state.rankings.forEachIndexed { rankIdx, color ->
                    val seat = state.seats.firstOrNull { it.color == color }
                    val captures = state.stats.capturesByColor[color] ?: 0
                    val sixes = state.stats.sixesByColor[color] ?: 0
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "#${rankIdx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (rankIdx == 0) VictoryGold else MistSilver,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color.primaryColor),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = seat?.name ?: color.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PrismWhite,
                            )
                        }
                        Text(
                            text = "${captures}K • ${sixes}×6",
                            style = MaterialTheme.typography.labelMedium,
                            color = MistSilver,
                        )
                    }
                }
            }

            // Action Buttons
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VictoryGold,
                    contentColor = SpaceBlack,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("victory_play_again_button"),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = {
                        val shareText = "I just finished a Classic Ludo match in Game Zone — $winnerName won in ${state.stats.totalTurns} turns!"
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Ludo Result"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("victory_share_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                }

                OutlinedButton(
                    onClick = onReturnHome,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("victory_home_button"),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = PrismWhite, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HOME", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                }
            }
        }
    }
}

@Composable
private fun VictoryStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlassPanelSurface.copy(alpha = 0.8f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}
