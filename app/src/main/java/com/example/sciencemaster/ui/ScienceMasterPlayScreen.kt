package com.example.sciencemaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sciencemaster.data.ScienceQuestionRepository
import com.example.sciencemaster.model.ScienceGameMode
import com.example.sciencemaster.model.ScienceMasterProfile
import com.example.sciencemaster.model.ScienceQuizSession
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

private val CorrectGreen = Color(0xFF2EE58D)
private val WrongRed = Color(0xFFFF4F6D)
private val OptionLetters = listOf("A", "B", "C", "D")

@Composable
fun ScienceMasterPlayScreen(
    session: ScienceQuizSession,
    profile: ScienceMasterProfile,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToHome: () -> Unit,
) {
    BackHandler {
        if (session.isFinished) {
            onExitToHome()
        } else {
            onTogglePause()
        }
    }

    if (session.isFinished) {
        ScienceVictoryScreen(
            session = session,
            profile = profile,
            onNextLevel = onNextLevel,
            onReplay = onRestart,
            onBackHome = onExitToHome,
        )
        return
    }

    val question = session.currentQuestion ?: return
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071327), Color(0xFF0D1D3A), Color(0xFF161030)),
                ),
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassPanelSurface.copy(alpha = 0.85f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .testTag("science_play_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "क्विज़ रोकें या वापस जाएँ",
                        tint = PrismWhite,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                ) {
                    Text(
                        text = session.titleHi,
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = if (session.mode.isEndless) {
                            "प्रश्न #${session.currentIndex + 1} • स्ट्रीक ${session.currentStreak}🔥"
                        } else {
                            "प्रश्न ${session.currentIndex + 1} / ${session.totalDisplayQuestions} • सटीकता ${session.accuracyPercent}%"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VictoryGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "${session.score} अंक",
                            style = MaterialTheme.typography.labelLarge,
                            color = VictoryGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .testTag("science_pause_button"),
                    ) {
                        Icon(
                            Icons.Filled.Pause,
                            contentDescription = "क्विज़ रोकें",
                            tint = NeonCyan,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Linear Progress Bar
            val progressFraction = if (session.mode.isEndless) {
                ((session.currentIndex % 15) + 1) / 15f
            } else {
                (session.currentIndex + 1f) / session.totalDisplayQuestions.coerceAtLeast(1)
            }
            LinearProgressIndicator(
                progress = { progressFraction.coerceIn(0f, 1f) },
                color = question.subject.accentColor,
                trackColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Question + Options + Solution Body
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .verticalScroll(scrollState),
            ) {
                // Subject Chip + Circular 15-Second Countdown Timer Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = question.subject.containerTint,
                            border = BorderStroke(1.dp, question.subject.accentColor.copy(alpha = 0.65f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(question.subject.emoji, fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = question.subjectHi,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = question.subject.accentColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Text(
                            text = "विषय: ${question.topic} • स्तर: ${question.difficulty.hindiLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    CircularCountdownTimer(
                        hasTimer = session.mode.hasTimer,
                        remainingSeconds = session.remainingSeconds,
                        totalSeconds = session.totalSecondsPerQuestion.coerceAtLeast(1),
                        isRevealed = session.isRevealed,
                    )
                }

                // Hindi Question Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepObsidian.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, question.subject.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleMedium.copy(
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = PrismWhite,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    )
                }

                // 4 Multiple Choice Option Buttons (A, B, C, D)
                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = session.selectedOptionIndex == idx
                    val isCorrectOption = idx == question.correctIndex
                    val showFeedback = session.isRevealed

                    val targetBg by animateColorAsState(
                        targetValue = when {
                            showFeedback && isCorrectOption -> CorrectGreen.copy(alpha = 0.22f)
                            showFeedback && isSelected && !isCorrectOption -> WrongRed.copy(alpha = 0.24f)
                            else -> GlassPanelSurface.copy(alpha = 0.9f)
                        },
                        animationSpec = tween(220),
                        label = "optionBg_$idx",
                    )
                    val targetBorder by animateColorAsState(
                        targetValue = when {
                            showFeedback && isCorrectOption -> CorrectGreen
                            showFeedback && isSelected && !isCorrectOption -> WrongRed
                            else -> Color.White.copy(alpha = 0.16f)
                        },
                        animationSpec = tween(220),
                        label = "optionBorder_$idx",
                    )

                    Surface(
                        onClick = { onSelectOption(idx) },
                        enabled = !session.isRevealed && !session.isPaused,
                        shape = RoundedCornerShape(16.dp),
                        color = targetBg,
                        border = BorderStroke(if (showFeedback && (isCorrectOption || isSelected)) 2.dp else 1.dp, targetBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("science_option_$idx"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            showFeedback && isCorrectOption -> CorrectGreen
                                            showFeedback && isSelected && !isCorrectOption -> WrongRed
                                            else -> question.subject.accentColor.copy(alpha = 0.22f)
                                        },
                                    ),
                            ) {
                                Text(
                                    text = OptionLetters.getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (showFeedback && (isCorrectOption || isSelected)) SpaceBlack else question.subject.accentColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                color = PrismWhite,
                                modifier = Modifier.weight(1f),
                            )

                            if (showFeedback && isCorrectOption) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "सही उत्तर",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(22.dp),
                                )
                            } else if (showFeedback && isSelected && !isCorrectOption) {
                                Icon(
                                    Icons.Filled.Cancel,
                                    contentDescription = "गलत उत्तर",
                                    tint = WrongRed,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                // Post-Answer Hindi Solution & Explanation Card (NEVER shown before submission or timeout)
                AnimatedVisibility(
                    visible = session.isRevealed,
                    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                ) {
                    val answeredCorrectly = session.selectedOptionIndex == question.correctIndex
                    val statusColor = when {
                        answeredCorrectly -> CorrectGreen
                        session.isTimedOut -> VictoryGold
                        else -> WrongRed
                    }
                    val statusHeadline = when {
                        answeredCorrectly -> "🎉 बिल्कुल सही उत्तर! +10 अंक"
                        session.isTimedOut -> "⏰ समय समाप्त! (15 सेकंड पूरे) • 0 अंक"
                        else -> "❌ गलत उत्तर • 0 अंक"
                    }
                    val isLastOrEndlessEnd = (session.mode.isEndless && !answeredCorrectly) ||
                        (!session.mode.isEndless && session.currentIndex >= session.questions.lastIndex)

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = DeepObsidian.copy(alpha = 0.96f),
                        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("science_solution_card"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Text(
                                text = statusHeadline,
                                style = MaterialTheme.typography.titleSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CorrectGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "सही उत्तर: (${question.correctOption}) ${question.correctAnswer}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CorrectGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "सरल हिंदी व्याख्या:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = question.solutionHi,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = PrismWhite,
                                )
                            }

                            Text(
                                text = "💡 ${question.scienceTipHi()}",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = MistSilver,
                            )

                            Button(
                                onClick = onNextQuestion,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = SpaceBlack,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("science_next_question_button"),
                            ) {
                                val nextLabel = when {
                                    isLastOrEndlessEnd && session.autoAdvanceRemainingSec > 0 ->
                                        "परिणाम देखें (${session.autoAdvanceRemainingSec}s)"
                                    isLastOrEndlessEnd -> "परिणाम देखें"
                                    session.autoAdvanceRemainingSec > 0 ->
                                        "अगला प्रश्न (${session.autoAdvanceRemainingSec}s)"
                                    else -> "अगला प्रश्न"
                                }
                                Text(
                                    text = nextLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.78f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DeepObsidian,
                    border = BorderStroke(1.5.dp, NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 400.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text(
                            text = "⏸️ क्विज़ रुका हुआ है",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrismWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${session.titleHi} • स्कोर: ${session.score}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSilver,
                        )
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("science_resume_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("क्विज़ जारी रखें", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRestart,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, VictoryGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("science_restart_button"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = VictoryGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("पुनः प्रारंभ करें", color = VictoryGold)
                        }
                        OutlinedButton(
                            onClick = onExitToHome,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MistSilver.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("science_exit_to_home_button"),
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null, tint = PrismWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("विज्ञान होम पर जाएँ", color = PrismWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularCountdownTimer(
    hasTimer: Boolean,
    remainingSeconds: Int,
    totalSeconds: Int,
    isRevealed: Boolean,
) {
    if (!hasTimer) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF0C3024),
            border = BorderStroke(2.dp, Color(0xFF3DFF9C)),
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "∞",
                    fontSize = 26.sp,
                    color = Color(0xFF3DFF9C),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        return
    }

    val rawProgress = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "timerSweep",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            isRevealed -> MistSilver
            remainingSeconds <= 5 -> WrongRed
            remainingSeconds <= 9 -> VictoryGold
            else -> NeonCyan
        },
        animationSpec = tween(220),
        label = "timerColor",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(68.dp)
            .testTag("science_circular_timer"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 6.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = Color.White.copy(alpha = 0.14f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$remainingSeconds",
                style = MaterialTheme.typography.titleLarge,
                color = ringColor,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "सेकंड",
                fontSize = 9.sp,
                color = MistSilver,
            )
        }
    }
}

@Composable
private fun ScienceVictoryScreen(
    session: ScienceQuizSession,
    profile: ScienceMasterProfile,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onBackHome: () -> Unit,
) {
    val canAdvanceLevel = session.mode == ScienceGameMode.LEVEL_CAMPAIGN &&
        session.levelNumber != null &&
        session.levelNumber < ScienceQuestionRepository.TOTAL_LEVELS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF071327), Color(0xFF13163C), Color(0xFF1E0F35)))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 540.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (session.accuracyPercent >= 60) "🏆" else "🔬",
                fontSize = 58.sp,
            )
            Text(
                text = if (session.levelNumber != null) {
                    "लेवल ${session.levelNumber} पूर्ण!"
                } else {
                    "${session.mode.titleHi} पूर्ण!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = VictoryGold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = when {
                    session.accuracyPercent >= 90 -> "अद्भुत प्रदर्शन! आप सच्चे विज्ञान मास्टर हैं।"
                    session.accuracyPercent >= 60 -> "बहुत बढ़िया! आपकी वैज्ञानिक समझ लगातार निखर रही है।"
                    else -> "अच्छा प्रयास! हिंदी समाधान दोहराएँ और फिर से कोशिश करें।"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
                textAlign = TextAlign.Center,
            )

            // Score Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DeepObsidian.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(VictoryGold, NeonCyan))),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp),
                ) {
                    Text(
                        text = "${session.finalTotalScore} अंक",
                        style = MaterialTheme.typography.displaySmall,
                        color = VictoryGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (session.bonusScore > 0) {
                        Text(
                            text = "क्विज़ अंक: ${session.score} + लेवल पूर्ण बोनस: +${session.bonusScore}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CorrectGreen,
                        )
                    }
                    if (session.isNewLevelRecord) {
                        Text(
                            text = "⭐ इस लेवल का नया उच्चतम स्कोर!",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ResultStatBox("सही उत्तर", "${session.correctCount}", CorrectGreen, Modifier.weight(1f))
                        ResultStatBox("गलत / समय समाप्त", "${session.wrongCount + session.timedOutCount}", WrongRed, Modifier.weight(1f))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ResultStatBox("सटीकता", "${session.accuracyPercent}%", NeonCyan, Modifier.weight(1f))
                        ResultStatBox("सर्वश्रेष्ठ स्ट्रीक", "${session.maxSessionStreak}🔥", VictoryGold, Modifier.weight(1f))
                    }
                }
            }

            // Unlocked Next Level Callout
            if (session.levelUnlockedNext != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CorrectGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CorrectGreen),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "🔓 बधाई हो! लेवल ${session.levelUnlockedNext} अनलॉक हो गया है।",
                        style = MaterialTheme.typography.titleSmall,
                        color = CorrectGreen,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            // Newly Unlocked Badges
            if (session.newlyUnlockedBadges.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VictoryGold.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, VictoryGold),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "🎖️ नई उपलब्धि अनलॉक!",
                            style = MaterialTheme.typography.labelLarge,
                            color = VictoryGold,
                            fontWeight = FontWeight.Bold,
                        )
                        session.newlyUnlockedBadges.forEach { badgeTitle ->
                            Text(badgeTitle, style = MaterialTheme.typography.bodyMedium, color = PrismWhite)
                        }
                    }
                }
            }

            // Action Buttons
            if (canAdvanceLevel) {
                Button(
                    onClick = onNextLevel,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("science_victory_next_level_button"),
                ) {
                    Text(
                        text = "अगला लेवल खेलें (लेवल ${(session.levelNumber ?: 1) + 1})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, VictoryGold),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("science_victory_replay_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("फिर से खेलें", color = VictoryGold)
                }

                OutlinedButton(
                    onClick = onBackHome,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("science_victory_home_button"),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = PrismWhite, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("होम स्क्रीन", color = PrismWhite)
                }
            }

            Text(
                text = "कुल करियर स्कोर: ${profile.totalScore} • पूर्ण लेवल: ${profile.completedLevels.size}/150",
                style = MaterialTheme.typography.labelSmall,
                color = MistSilver,
            )
        }
    }
}

@Composable
private fun ResultStatBox(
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
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )
    }
}
