package com.example.vocabmaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vocabmaster.model.VocabProgressState
import com.example.vocabmaster.model.VocabQuestion
import com.example.vocabmaster.model.VocabQuizSession
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabMasterQuizScreen(
    session: VocabQuizSession,
    progress: VocabProgressState,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onToggleSaveWord: (String) -> Unit,
    onExitQuiz: () -> Unit,
) {
    val palette = rememberVocabPalette(progress.darkModeOverride)
    val question = session.currentQuestion ?: return
    val answerRecord = session.currentAnswer
    val isAnswered = answerRecord != null
    val isBookmarked = question.id in progress.bookmarkedQuestionIds
    val isSaved = question.word.lowercase(Locale.US) in progress.savedVocabWords
    val diffColor = difficultyColor(question.difficulty, palette)

    BackHandler { onExitQuiz() }

    val timerFraction by animateFloatAsState(
        targetValue = if (session.isTimerEnabled && question.timeLimitSeconds > 0) {
            (session.remainingSeconds.toFloat() / question.timeLimitSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            1f
        },
        animationSpec = tween(250),
        label = "vocabTimerFraction",
    )
    val timerColor = when {
        !session.isTimerEnabled -> palette.accentGreen
        session.remainingSeconds <= 5 -> palette.accentRed
        session.remainingSeconds <= 9 -> palette.accentGold
        else -> palette.accentCyan
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // 1. Top Quiz Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                IconButton(
                    onClick = onExitQuiz,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.card)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .testTag("vocab_quiz_exit_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Quiz", tint = palette.textPrimary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "Question ${session.currentIndex + 1} / ${session.questions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (session.isTimerEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(timerColor.copy(alpha = 0.18f))
                                .border(1.2.dp, timerColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                .testTag("vocab_quiz_timer"),
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${session.remainingSeconds}s",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = timerColor,
                            )
                        }
                    }

                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.card)
                            .testTag("vocab_quiz_pause_btn"),
                    ) {
                        Icon(
                            imageVector = if (session.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = "Pause Quiz",
                            tint = palette.textPrimary,
                        )
                    }
                }
            }

            // Progress & Timer bar
            LinearProgressIndicator(
                progress = { if (session.isTimerEnabled) timerFraction else (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                color = timerColor,
                trackColor = palette.track,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 16.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            // 2. Scrollable Question & Options Body
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                // Question Spotlight Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.3.dp, Brush.horizontalGradient(listOf(palette.accentCyan, palette.accentPurple))),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillTag(question.topic, palette.accentCyan)
                                PillTag(question.difficulty.label, diffColor)
                                PillTag(question.examTag, palette.accentPurple)
                            }
                            Row {
                                IconButton(
                                    onClick = { onToggleSaveWord(question.word) },
                                    modifier = Modifier.size(40.dp).testTag("vocab_quiz_save_word"),
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Save Word to My Vocabulary",
                                        tint = if (isSaved) palette.accentGold else palette.textSecondary,
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(question.id) },
                                    modifier = Modifier.size(40.dp).testTag("vocab_quiz_bookmark"),
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Bookmark Question",
                                        tint = if (isBookmarked) palette.accentPurple else palette.textSecondary,
                                    )
                                }
                            }
                        }

                        // Word + Pronunciation + Speak Button (hidden only on spelling questions until answered)
                        val hideWordBeforeAnswer = question.topic.equals("Correct Spelling", ignoreCase = true) && !isAnswered
                        if (!hideWordBeforeAnswer) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.track.copy(alpha = 0.7f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = question.word,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = palette.accentGold,
                                    )
                                    Text(
                                        text = question.pronunciation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.accentCyan,
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakWord(question.word) },
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentCyan.copy(alpha = 0.2f))
                                        .testTag("vocab_quiz_speak_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Pronounce ${question.word}",
                                        tint = palette.accentCyan,
                                    )
                                }
                            }
                        }

                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                        )
                    }
                }

                // 4 Multiple-Choice Options (A, B, C, D)
                val labels = listOf("A", "B", "C", "D")
                question.options.forEachIndexed { idx, optText ->
                    val isSelected = answerRecord?.selectedIndex == idx
                    val isCorrectOption = idx == question.correctIndex

                    val borderColor = when {
                        !isAnswered -> palette.border
                        isCorrectOption -> palette.accentGreen
                        isSelected -> palette.accentRed
                        else -> palette.border.copy(alpha = 0.5f)
                    }
                    val bgColor = when {
                        !isAnswered -> palette.card
                        isCorrectOption -> palette.accentGreen.copy(alpha = 0.2f)
                        isSelected -> palette.accentRed.copy(alpha = 0.2f)
                        else -> palette.card.copy(alpha = 0.7f)
                    }

                    Surface(
                        onClick = { if (!isAnswered) onSelectOption(idx) },
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isAnswered && (isCorrectOption || isSelected)) 2.dp else 1.2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("vocab_option_$idx"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isAnswered && isCorrectOption -> palette.accentGreen
                                            isAnswered && isSelected -> palette.accentRed
                                            else -> palette.track
                                        },
                                    ),
                            ) {
                                Text(
                                    text = labels.getOrElse(idx) { "?" },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isAnswered && (isCorrectOption || isSelected)) Color.White else palette.textPrimary,
                                )
                            }

                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f),
                            )

                            if (isAnswered && isCorrectOption) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = palette.accentGreen)
                            } else if (isAnswered && isSelected && !isCorrectOption) {
                                Icon(Icons.Filled.Cancel, contentDescription = "Incorrect", tint = palette.accentRed)
                            }
                        }
                    }
                }

                // Post-Answer Hindi Meaning, Synonyms/Antonyms & Detailed Hindi Explanation Card
                AnimatedVisibility(visible = isAnswered) {
                    val rec = answerRecord
                    val statusBannerColor = when {
                        rec?.isCorrect == true -> palette.accentGreen
                        rec?.timedOut == true -> palette.accentGold
                        else -> palette.accentRed
                    }
                    val statusHeadline = when {
                        rec?.isCorrect == true -> "Correct Answer! (+${if (session.negativeMarking) "2" else "4"} pts)"
                        rec?.timedOut == true -> "Time's Up! Auto-Submitted"
                        rec?.selectedIndex == null -> "Skipped"
                        else -> "Incorrect • Correct Answer: ${question.answer}"
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardElevated,
                        border = BorderStroke(1.5.dp, statusBannerColor),
                        modifier = Modifier.fillMaxWidth().testTag("vocab_explanation_card"),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                            Text(statusHeadline, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = statusBannerColor)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accentGold.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = "हिंदी अर्थ (${question.word}): ${question.hindi}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = palette.textPrimary,
                                )
                            }
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                question.synonyms.forEach { s -> PillTag("Syn: $s", palette.accentGreen) }
                                question.antonyms.forEach { a -> PillTag("Ant: $a", palette.accentRed) }
                            }
                        }
                    }
                }
            }

            // 3. Bottom Previous / Next Navigation Bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                OutlinedButton(
                    onClick = onPreviousQuestion,
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, if (session.currentIndex > 0) palette.accentCyan else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("vocab_prev_question_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Previous", fontWeight = FontWeight.Bold)
                }

                val isLast = session.currentIndex + 1 >= session.questions.size
                Button(
                    onClick = onNextQuestion,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAnswered) palette.accentGreen else palette.accentCyan,
                        contentColor = Color(0xFF041428),
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("vocab_next_question_btn"),
                ) {
                    Text(
                        text = when {
                            isLast -> "Finish Quiz"
                            isAnswered -> "Next Question"
                            else -> "Skip / Next"
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD9050814)),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.5.dp, palette.accentCyan),
                    modifier = Modifier.padding(24.dp).widthIn(max = 360.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(22.dp),
                    ) {
                        Text("Quiz Paused", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                        Text("Timer is safely paused. Resume anytime!", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, textAlign = TextAlign.Center)
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041428)),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Resume Quiz", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onExitQuiz,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                        ) {
                            Text("Exit to Vocabulary Home", color = palette.accentRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VocabMasterResultScreen(
    session: VocabQuizSession,
    progress: VocabProgressState,
    onRetryQuiz: () -> Unit,
    onRetryWrongQuestions: (List<VocabQuestion>) -> Unit,
    onToggleReviewWrong: (Boolean) -> Unit,
    onSpeakWord: (String) -> Unit,
    onBackToVocabHome: () -> Unit,
) {
    val palette = rememberVocabPalette(progress.darkModeOverride)
    val summary = remember(session) { session.buildSummary() }
    val wrongQuestionsOnly = remember(summary) { summary.wrongItems.map { it.first } }

    BackHandler {
        if (session.showingReviewWrong) onToggleReviewWrong(false) else onBackToVocabHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        if (session.showingReviewWrong) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                ) {
                    IconButton(
                        onClick = { onToggleReviewWrong(false) },
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(palette.card),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Result", tint = palette.textPrimary)
                    }
                    Column {
                        Text("Review Wrong & Skipped Answers", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                        Text("${summary.wrongItems.size} item(s) with Hindi meaning & explanation", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }

                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(summary.wrongItems, key = { _, pair -> "wrong_${pair.first.id}" }) { index, (q, rec) ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.card,
                            border = BorderStroke(1.2.dp, palette.accentRed.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("${index + 1}. ${q.word} (${q.hindi})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.accentGold)
                                    IconButton(onClick = { onSpeakWord(q.word) }, modifier = Modifier.size(40.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak ${q.word}", tint = palette.accentCyan)
                                    }
                                }
                                Text(q.question, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                                val yourPick = rec?.selectedIndex?.let { q.options.getOrNull(it) } ?: if (rec?.timedOut == true) "Time Expired" else "Skipped"
                                Text("Your Answer: $yourPick", style = MaterialTheme.typography.labelMedium, color = palette.accentRed)
                                Text("Correct Answer: ${q.answer}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = palette.accentGreen)
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "res_hero") {
                    val grade = when {
                        summary.accuracyPercent >= 90 -> "Vocabulary Legend!"
                        summary.accuracyPercent >= 75 -> "SSC Topper Pace!"
                        summary.accuracyPercent >= 50 -> "Solid Progress!"
                        else -> "Keep Practicing!"
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.cardElevated,
                        border = BorderStroke(1.6.dp, Brush.horizontalGradient(listOf(palette.accentCyan, palette.accentPurple, palette.accentGold))),
                        modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(20.dp),
                        ) {
                            Text(session.title, style = MaterialTheme.typography.labelLarge, color = palette.accentCyan, fontWeight = FontWeight.Bold)
                            Text("${summary.accuracyPercent}%", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.accentGold)
                            Text(grade, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                            Text(
                                text = "Score: ${formatScore(summary.totalScore)} / ${formatScore(summary.maxScore)} • Time: ${formatDuration(summary.timeTakenSec)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }

                item(key = "res_grid") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                        ResultStatCard("Total", "${summary.totalQuestions}", palette.accentCyan, palette, Modifier.weight(1f))
                        ResultStatCard("Correct", "${summary.correctCount}", palette.accentGreen, palette, Modifier.weight(1f))
                        ResultStatCard("Wrong", "${summary.incorrectCount}", palette.accentRed, palette, Modifier.weight(1f))
                        ResultStatCard("Skipped", "${summary.skippedCount}", palette.accentGold, palette, Modifier.weight(1f))
                    }
                }

                if (summary.weakTopics.isNotEmpty()) {
                    item(key = "res_weak") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.accentRed.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                                Text("Weak Vocabulary Topics to Improve", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.accentRed)
                                Text(summary.weakTopics.joinToString(" • "), style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            }
                        }
                    }
                }

                item(key = "res_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)) {
                        if (wrongQuestionsOnly.isNotEmpty()) {
                            Button(
                                onClick = { onToggleReviewWrong(true) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("vocab_review_wrong_btn"),
                            ) {
                                Text("Review Wrong Answers (${wrongQuestionsOnly.size})", fontWeight = FontWeight.ExtraBold)
                            }

                            OutlinedButton(
                                onClick = { onRetryWrongQuestions(wrongQuestionsOnly) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.3.dp, palette.accentRed),
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("vocab_retry_wrong_btn"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.accentRed, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Wrong Questions", color = palette.accentRed, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onRetryQuiz,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041428)),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp).testTag("vocab_retry_quiz_btn"),
                            ) {
                                Text("Retry Quiz", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = onBackToVocabHome,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, palette.border),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp).testTag("vocab_result_home_btn"),
                            ) {
                                Text("Vocab Home", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
private fun ResultStatCard(
    label: String,
    value: String,
    accent: Color,
    palette: VocabPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

private fun formatScore(score: Double): String =
    if (score % 1.0 == 0.0) score.toInt().toString() else String.format(Locale.US, "%.1f", score)

private fun formatDuration(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}
