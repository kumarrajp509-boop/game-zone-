package com.example.mathmaster.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mathmaster.model.MathProfile
import com.example.mathmaster.model.MathSessionState
import com.example.mathmaster.model.MathSettings
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

@Composable
fun MathMasterResultScreen(
    session: MathSessionState,
    profile: MathProfile,
    settings: MathSettings,
    onPlayAgain: () -> Unit,
    onBackToHub: () -> Unit,
) {
    BackHandler(onBack = onBackToHub)

    val context = LocalContext.current
    val theme = settings.themePreset
    val avgSec = session.avgSolveMs / 1000.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
            .testTag("math_result_screen"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .navigationBarsPadding(),
            ) {
                // Hero Result Card
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    theme.primaryColor.copy(alpha = 0.22f),
                                    DeepObsidian.copy(alpha = 0.96f),
                                ),
                            ),
                        )
                        .border(
                            1.8.dp,
                            Brush.linearGradient(listOf(theme.primaryColor, VictoryGold, theme.secondaryColor)),
                            RoundedCornerShape(26.dp),
                        )
                        .padding(20.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(VictoryGold.copy(alpha = 0.18f))
                            .border(2.dp, VictoryGold, CircleShape),
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(34.dp))
                    }

                    if (session.isNewPersonalBest) {
                        Text("NEW PERSONAL BEST!", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
                    }
                    Text(
                        text = "${session.score}",
                        style = MaterialTheme.typography.displayMedium,
                        color = PrismWhite,
                    )
                    Text(
                        text = "${session.mode.title} • ${session.difficulty.label} • ${session.category.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSilver,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "+${session.xpEarned} XP  •  +${session.coinsEarned} Coins  •  Level ${profile.level}",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.primaryColor,
                    )
                }

                // AI Challenge Comparison Banner
                session.aiRace?.let { ai ->
                    val humanWon = session.score >= ai.aiScore
                    val accent = if (humanWon) Color(0xFF10D978) else Color(0xFFFF3B5C)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.5.dp, accent, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    ) {
                        Column {
                            Text(
                                text = if (humanWon) "YOU DEFEATED ${ai.aiName.uppercase()}!" else "${ai.aiName.uppercase()} WON THIS RACE",
                                style = MaterialTheme.typography.titleSmall,
                                color = accent,
                            )
                            Text(
                                text = "You: ${session.score} pts (${session.correctCount} right) vs AI: ${ai.aiScore} pts (${ai.aiCorrectCount} right)",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrismWhite,
                            )
                        }
                    }
                }

                // Multiplayer 2P Comparison Card
                session.multiplayer?.let { mp ->
                    val winnerMsg = when {
                        mp.player1Score > session.score -> "PLAYER 1 WINS THE DUEL!"
                        session.score > mp.player1Score -> "PLAYER 2 WINS THE DUEL!"
                        else -> "IT'S A DEAD HEAT TIE!"
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NeonCyan.copy(alpha = 0.14f))
                            .border(1.5.dp, NeonCyan, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    ) {
                        Text(winnerMsg, style = MaterialTheme.typography.titleSmall, color = VictoryGold)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Player 1: ${mp.player1Score} pts (${mp.player1Correct} ✓)", style = MaterialTheme.typography.bodyMedium, color = PrismWhite)
                            Text("Player 2: ${session.score} pts (${session.correctCount} ✓)", style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
                        }
                    }
                }

                // Performance Analytics Grid
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ResultMetricCard("ACCURACY", "${session.accuracyPercent}%", Color(0xFF10D978), Modifier.weight(1f))
                    ResultMetricCard("AVG TIME", "${"%.1f".format(avgSec)}s", NeonCyan, Modifier.weight(1f))
                    ResultMetricCard("MAX STREAK", "${session.bestStreak}", VictoryGold, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ResultMetricCard("CORRECT", "${session.correctCount}/${session.totalAttempted}", NeonCyan, Modifier.weight(1f))
                    ResultMetricCard("WRONG / SKIP", "${session.incorrectCount} / ${session.skippedCount}", Color(0xFFFF8096), Modifier.weight(1f))
                    ResultMetricCard("BANK SOLVED", "${profile.uniqueSolvedIds.size}/1000", VictoryGold, Modifier.weight(1f))
                }

                // Action Buttons
                Button(
                    onClick = onPlayAgain,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor, contentColor = SpaceBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("math_result_play_again"),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val shareText = "I scored ${session.score} points (${session.accuracyPercent}% accuracy, ${"%.1f".format(avgSec)}s avg) in MATH MASTER (${session.mode.title} - ${session.difficulty.label}) on Game Zone!"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Math Master Score"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHARE", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
                    }

                    OutlinedButton(
                        onClick = onBackToHub,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("math_result_home"),
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = PrismWhite, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MATH HUB", style = MaterialTheme.typography.labelLarge, color = PrismWhite)
                    }
                }

                // Detailed Color-Coded Answer & Step-by-Step Explanation Review Log
                if (session.answeredRecords.isNotEmpty()) {
                    Text(
                        text = "MY ANSWERS & SOLUTIONS (${session.answeredRecords.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismWhite,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        session.answeredRecords.forEachIndexed { idx, rec ->
                            val rowColor = if (rec.isCorrect) Color(0xFF10D978) else Color(0xFFFF3B5C)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassPanelSurface.copy(alpha = 0.85f))
                                    .border(1.dp, rowColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(rowColor.copy(alpha = 0.2f)),
                                        ) {
                                            Icon(
                                                imageVector = if (rec.isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                                                contentDescription = null,
                                                tint = rowColor,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${rec.bankId} • ${rec.category.title} • ${rec.difficulty.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistSilver,
                                        )
                                    }
                                    Text(
                                        text = if (rec.isCorrect) "+${rec.pointsEarned}" else "0",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = rowColor,
                                    )
                                }

                                Text(
                                    text = "${idx + 1}. ${rec.prompt}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrismWhite,
                                )
                                Text(
                                    text = if (rec.isCorrect) {
                                        "Ans: ${rec.correctAnswer} • ${"%.1f".format(rec.timeTakenMs / 1000.0)}s"
                                    } else {
                                        "Yours: ${rec.userAnswer} • Correct: ${rec.correctAnswer}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (rec.isCorrect) Color(0xFF7AF5B4) else Color(0xFFFF8096),
                                )
                                Text(
                                    text = rec.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSilver,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlassPanelSurface.copy(alpha = 0.85f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}
