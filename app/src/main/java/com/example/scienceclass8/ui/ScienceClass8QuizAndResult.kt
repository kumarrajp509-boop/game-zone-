package com.example.scienceclass8.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scienceclass8.ScienceClass8Engine
import com.example.scienceclass8.model.Sci8AnswerRecord
import com.example.scienceclass8.model.Sci8QuizSession

private val OPTION_LABELS = listOf("A", "B", "C", "D")

@Composable
fun Sci8QuizPlayScreen(
    session: Sci8QuizSession,
    isBookmarked: Boolean,
    palette: Sci8Palette,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePause: () -> Unit,
    onExitQuiz: () -> Unit,
) {
    BackHandler { onExitQuiz() }

    val question = session.currentQuestion ?: return
    val isLast = session.currentIndex >= session.questions.lastIndex
    val timerFraction by animateFloatAsState(
        targetValue = if (session.mode.isTimed) {
            (session.remainingSec.toFloat() / Sci8QuizSession.QUESTION_TIME_LIMIT_SEC.toFloat()).coerceIn(0f, 1f)
        } else {
            1f
        },
        animationSpec = tween(durationMillis = 300),
        label = "sci8_timer_anim",
    )
    val timerColor = when {
        !session.mode.isTimed -> palette.success
        session.remainingSec <= 5 -> palette.error
        session.remainingSec <= 10 -> palette.warning
        else -> palette.accentPrimary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("sci8_quiz_play_screen"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onExitQuiz,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sci8_quiz_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "क्विज़ बंद करें",
                        tint = palette.textPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.titleHindi,
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${session.mode.titleHindi} • ${question.subject.titleHindi}",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { onToggleBookmark(question.id) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sci8_quiz_bookmark_btn"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "बुकमार्क हटाएँ" else "बुकमार्क जोड़ें",
                        tint = if (isBookmarked) palette.accentGold else palette.textSecondary,
                    )
                }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sci8_quiz_pause_btn"),
                ) {
                    Icon(
                        imageVector = if (session.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (session.isPaused) "जारी रखें" else "रोकें",
                        tint = palette.textPrimary,
                    )
                }
            }

            // Progress & Timer Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "प्रश्न ${session.currentIndex + 1} / ${session.questions.size}",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = timerColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, timerColor.copy(alpha = 0.6f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "समय",
                                tint = timerColor,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (session.mode.isTimed) "${session.remainingSec} सेकंड" else "बिना समय सीमा",
                                color = timerColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { timerFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = timerColor,
                    trackColor = palette.cardBorder.copy(alpha = 0.45f),
                )
            }

            // Scrollable Question + Options + Explanation body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Question Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.2.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = question.subject.accentColor.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = question.chapter,
                                    color = question.subject.accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = question.difficulty.dotColor.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = question.difficulty.labelHindi,
                                    color = question.difficulty.dotColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = question.question,
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp,
                            modifier = Modifier.testTag("sci8_question_text"),
                        )
                        if (question.topic.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "विषय-बिंदु: ${question.topic}",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                // 4 Pill Options with A/B/C/D circular badges (inspired by reference image 1)
                question.options.forEachIndexed { idx, optText ->
                    val showFeedback = session.isAnswerLocked && session.mode.showInstantExplanation
                    val isSelected = session.selectedOption == idx
                    val isCorrectOpt = idx == question.correctIndex

                    val containerColor = when {
                        showFeedback && isCorrectOpt -> palette.success.copy(alpha = 0.18f)
                        showFeedback && isSelected && !isCorrectOpt -> palette.error.copy(alpha = 0.18f)
                        !showFeedback && session.isAnswerLocked && isSelected -> palette.accentPrimary.copy(alpha = 0.18f)
                        else -> palette.optionIdleBg
                    }
                    val borderColor = when {
                        showFeedback && isCorrectOpt -> palette.success
                        showFeedback && isSelected && !isCorrectOpt -> palette.error
                        !showFeedback && session.isAnswerLocked && isSelected -> palette.accentPrimary
                        else -> palette.optionIdleBorder
                    }
                    val badgeBg = when {
                        showFeedback && isCorrectOpt -> palette.success
                        showFeedback && isSelected && !isCorrectOpt -> palette.error
                        !showFeedback && session.isAnswerLocked && isSelected -> palette.accentPrimary
                        else -> palette.cardElevated
                    }
                    val badgeTextColor = when {
                        (showFeedback && (isCorrectOpt || isSelected)) || (!showFeedback && session.isAnswerLocked && isSelected) -> Color.White
                        else -> palette.accentPrimary
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(containerColor)
                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                            .clickable(enabled = !session.isAnswerLocked && !session.isPaused) {
                                onSelectOption(idx)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("sci8_option_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = OPTION_LABELS.getOrElse(idx) { "" },
                                color = badgeTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optText,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 21.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if (showFeedback && isCorrectOpt) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "सही उत्तर",
                                tint = palette.success,
                                modifier = Modifier.size(22.dp),
                            )
                        } else if (showFeedback && isSelected && !isCorrectOpt) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "गलत उत्तर",
                                tint = palette.error,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Timeout or Instant Hindi Explanation Card
                AnimatedVisibility(visible = session.isAnswerLocked) {
                    val correctAns = session.selectedOption == question.correctIndex
                    val statusColor = when {
                        !session.mode.showInstantExplanation -> palette.accentPrimary
                        session.isTimedOut -> palette.warning
                        correctAns -> palette.success
                        else -> palette.error
                    }
                    val statusHeadline = when {
                        !session.mode.showInstantExplanation && session.isTimedOut -> "समय समाप्त! उत्तर स्वतः सबमिट हो गया।"
                        !session.mode.showInstantExplanation -> "उत्तर दर्ज हो गया! विस्तृत व्याख्या परिणाम में देखें।"
                        session.isTimedOut -> "समय समाप्त! सही उत्तर: ${OPTION_LABELS[question.correctIndex]}"
                        correctAns -> "बिल्कुल सही उत्तर! (+10 अंक)"
                        else -> "गलत उत्तर! सही विकल्प: ${OPTION_LABELS[question.correctIndex]}"
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = statusColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sci8_explanation_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = "व्याख्या",
                                    tint = statusColor,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = statusHeadline,
                                    color = statusColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            if (session.mode.showInstantExplanation && question.explanation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "सरल व्याख्या: ${question.explanation}",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Next Question Button
            Surface(
                color = palette.navBarBg,
                border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = onNextQuestion,
                        enabled = session.isAnswerLocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = Color(0xFF0B1120),
                            disabledContainerColor = palette.cardElevated,
                            disabledContentColor = palette.textSecondary,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sci8_next_question_btn"),
                    ) {
                        Text(
                            text = if (isLast) "परिणाम देखें" else "अगला प्रश्न",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.2.dp, palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "क्विज़ रुका हुआ है",
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "आप जब चाहें वहीं से जारी रख सकते हैं।",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onTogglePause,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPrimary,
                                contentColor = Color(0xFF0B1120),
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sci8_resume_btn"),
                        ) {
                            Text("जारी रखें", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onExitQuiz,
                            border = BorderStroke(1.dp, palette.error),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("बाहर निकलें", color = palette.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Sci8ResultScreen(
    session: Sci8QuizSession,
    reviewWrongOnly: Boolean,
    palette: Sci8Palette,
    onToggleReviewFilter: (Boolean) -> Unit,
    onRetryWrong: () -> Unit,
    onRetrySame: () -> Unit,
    onDone: () -> Unit,
) {
    BackHandler { onDone() }

    val (perfTitle, perfAdvice) = ScienceClass8Engine.performanceAnalysisHindi(session.accuracyPercent)
    val filteredAnswers = if (reviewWrongOnly) {
        session.answers.filter { !it.isCorrect }
    } else {
        session.answers
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("sci8_result_screen"),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Celebratory Trophy Summary Card (inspired by reference image 1)
            item(key = "result_hero") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.5.dp, palette.accentGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFACC15), Color(0xFFD97706)),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "परिणाम ट्रॉफी",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(42.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = perfTitle,
                            color = palette.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${session.accuracyPercent}% सटीकता",
                            color = if (session.accuracyPercent >= 40) palette.success else palette.error,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = perfAdvice,
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp,
                        )

                        if (session.newlyUnlockedLevelHindi != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.success.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, palette.success),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = session.newlyUnlockedLevelHindi,
                                    color = palette.success,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 6 Required Result Metrics in 2x3 Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ResultMetricTile("कुल प्रश्न", "${session.questions.size}", palette.accentPrimary, palette, Modifier.weight(1f))
                            ResultMetricTile("सही उत्तर", "${session.correctCount}", palette.success, palette, Modifier.weight(1f))
                            ResultMetricTile("गलत उत्तर", "${session.wrongCount}", palette.error, palette, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ResultMetricTile("कुल अंक", "${session.earnedScore}", palette.accentGold, palette, Modifier.weight(1f))
                            ResultMetricTile("सटीकता", "${session.accuracyPercent}%", palette.success, palette, Modifier.weight(1f))
                            ResultMetricTile(
                                "लगा समय",
                                ScienceClass8Engine.formatDurationHindi(session.totalElapsedSec),
                                Color(0xFF38BDF8),
                                palette,
                                Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Action Buttons
            item(key = "result_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (session.wrongCount > 0) {
                        Button(
                            onClick = onRetryWrong,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.error,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sci8_retry_wrong_btn"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("गलत प्रश्न दोबारा अभ्यास करें (${session.wrongCount})", fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onRetrySame,
                            border = BorderStroke(1.2.dp, palette.accentPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sci8_retry_same_btn"),
                        ) {
                            Text("पुनः खेलें", color = palette.accentPrimary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onDone,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPrimary,
                                contentColor = Color(0xFF0B1120),
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sci8_result_done_btn"),
                        ) {
                            Text("मुख्य पृष्ठ", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Answer Review Header & Filter
            item(key = "review_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "उत्तरों की समीक्षा एवं व्याख्या",
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReviewFilterChip(
                            label = "सभी",
                            selected = !reviewWrongOnly,
                            palette = palette,
                            onClick = { onToggleReviewFilter(false) },
                        )
                        ReviewFilterChip(
                            label = "गलत (${session.wrongCount})",
                            selected = reviewWrongOnly,
                            palette = palette,
                            onClick = { onToggleReviewFilter(true) },
                        )
                    }
                }
            }

            itemsIndexed(filteredAnswers, key = { idx, rec -> "${rec.question.id}_$idx" }) { idx, record ->
                AnswerReviewCard(index = idx + 1, record = record, palette = palette)
            }

            item(key = "result_bottom_space") { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ResultMetricTile(
    label: String,
    value: String,
    accent: Color,
    palette: Sci8Palette,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReviewFilterChip(
    label: String,
    selected: Boolean,
    palette: Sci8Palette,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) palette.accentPrimary else palette.cardBg,
        border = BorderStroke(1.dp, if (selected) palette.accentPrimary else palette.cardBorder),
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF0B1120) else palette.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun AnswerReviewCard(
    index: Int,
    record: Sci8AnswerRecord,
    palette: Sci8Palette,
) {
    val q = record.question
    val borderColor = if (record.isCorrect) palette.success.copy(alpha = 0.6f) else palette.error.copy(alpha = 0.6f)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "प्रश्न $index • ${q.chapter}",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (record.isCorrect) "सही" else if (record.selectedIndex == null) "समय समाप्त" else "गलत",
                    color = if (record.isCorrect) palette.success else palette.error,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                text = q.question,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
            )
            if (!record.isCorrect && record.selectedIndex != null) {
                Text(
                    text = "आपका उत्तर: ${OPTION_LABELS[record.selectedIndex]}. ${q.options[record.selectedIndex]}",
                    color = palette.error,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = "सही उत्तर: ${OPTION_LABELS[q.correctIndex]}. ${q.options[q.correctIndex]}",
                color = palette.success,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            if (q.explanation.isNotBlank()) {
                Text(
                    text = "व्याख्या: ${q.explanation}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}
