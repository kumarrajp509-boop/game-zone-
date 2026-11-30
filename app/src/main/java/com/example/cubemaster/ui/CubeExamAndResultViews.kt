package com.example.cubemaster.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.cubemaster.model.CubeAnswerRecord
import com.example.cubemaster.model.CubeGradingEngine
import com.example.cubemaster.model.CubeLevelTier
import com.example.cubemaster.model.CubeMasterUiState
import com.example.cubemaster.model.CubeQuizResult
import com.example.cubemaster.model.CubeQuizSession

private val examLetters = listOf("A", "B", "C", "D")

@Composable
internal fun CubeExamSetupView(
    uiState: CubeMasterUiState,
    onSelectTier: (CubeLevelTier) -> Unit,
    onStartExam: (CubeLevelTier) -> Unit,
) {
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "exam_header") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CubePalette.GlassCard,
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(CubePalette.NeonPurple, CubePalette.NeonCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🎓 Examination Mode (5 Levels)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CubePalette.TextPrimary,
                    )
                    Text(
                        text = "20 random non-repeating questions • Countdown clock • Question Navigator • Mark for Review • Score ${CubeGradingEngine.EXAM_PASS_ACCURACY}%+ to unlock the next level!",
                        style = MaterialTheme.typography.bodySmall,
                        color = CubePalette.TextSecondary,
                    )
                }
            }
        }

        items(CubeLevelTier.entries.size, key = { CubeLevelTier.entries[it].name }) { idx ->
            val tier = CubeLevelTier.entries[idx]
            val unlocked = uiState.profile.isTierUnlocked(tier)
            val completed = tier.tierIndex in uiState.profile.completedTierIndices
            val selected = uiState.selectedExamTier == tier

            Surface(
                onClick = { onSelectTier(tier) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected && unlocked) tier.accentColor.copy(alpha = 0.16f) else CubePalette.GlassCard,
                border = BorderStroke(
                    width = if (selected && unlocked) 1.6.dp else 1.dp,
                    color = when {
                        !unlocked -> CubePalette.BorderSubtle.copy(alpha = 0.4f)
                        selected -> tier.accentColor
                        completed -> CubePalette.NeonGreen.copy(alpha = 0.7f)
                        else -> CubePalette.BorderSubtle
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("cube_exam_tier_${tier.name.lowercase()}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (unlocked) tier.accentColor.copy(alpha = 0.22f) else CubePalette.TrackBg),
                    ) {
                        if (!unlocked) {
                            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = CubePalette.TextSecondary)
                        } else if (completed) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Passed", tint = CubePalette.NeonGreen)
                        } else {
                            Text("L${tier.tierIndex + 1}", color = tier.accentColor, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tier.title} Level (${tier.rangeLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (unlocked) CubePalette.TextPrimary else CubePalette.TextSecondary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                !unlocked -> "Pass ${CubeLevelTier.fromIndex(tier.tierIndex - 1).title} Exam to unlock"
                                completed -> "✓ Level Passed • Replay anytime for higher XP"
                                else -> "20 Questions • ${4 + tier.tierIndex / 2}–${5 + tier.tierIndex / 2} min Exam"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (completed) CubePalette.NeonGreen else CubePalette.TextSecondary,
                        )
                    }

                    if (unlocked) {
                        Button(
                            onClick = { onStartExam(tier) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = tier.accentColor, contentColor = Color(0xFF06101F)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 42.dp)
                                .testTag("cube_start_exam_${tier.name.lowercase()}"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("START", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CubeExamArenaView(
    session: CubeQuizSession,
    onSelectOption: (Int) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onJumpQuestion: (Int) -> Unit,
    onToggleMarkReview: () -> Unit,
    onSubmitExam: () -> Unit,
    onTogglePause: () -> Unit,
    onExit: () -> Unit,
) {
    val question = session.currentQuestion ?: return
    val isMarked = session.currentIndex in session.markedForReview
    var showSubmitConfirm by remember { mutableStateOf(false) }

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timeLabel = "%02d:%02d".format(mins, secs)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Exam Top Info Bar
            item(key = "exam_arena_header") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text(session.title, style = MaterialTheme.typography.labelLarge, color = CubePalette.NeonPurple, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Q${session.currentIndex + 1}/${session.questions.size} • Answered ${session.answeredCount}/${session.questions.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CubePalette.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (session.remainingSeconds <= 30) CubePalette.NeonRed.copy(alpha = 0.25f) else CubePalette.GlassCard,
                                border = BorderStroke(1.2.dp, if (session.remainingSeconds <= 30) CubePalette.NeonRed else CubePalette.NeonCyan),
                            ) {
                                Text(
                                    text = "⏱ $timeLabel",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (session.remainingSeconds <= 30) CubePalette.NeonRed else CubePalette.NeonCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            IconButton(
                                onClick = onTogglePause,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CubePalette.GlassCard),
                            ) {
                                Icon(Icons.Filled.Pause, contentDescription = "Pause Exam", tint = CubePalette.TextPrimary)
                            }
                        }
                    }

                    // Question Navigator Palette
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(session.questions.size) { idx ->
                            val isCurrent = idx == session.currentIndex
                            val isAnswered = idx in session.selectedAnswers
                            val marked = idx in session.markedForReview
                            val bg = when {
                                marked -> CubePalette.NeonGold.copy(alpha = 0.28f)
                                isAnswered -> CubePalette.NeonGreen.copy(alpha = 0.28f)
                                else -> CubePalette.TrackBg
                            }
                            val border = when {
                                isCurrent -> CubePalette.NeonCyan
                                marked -> CubePalette.NeonGold
                                isAnswered -> CubePalette.NeonGreen
                                else -> CubePalette.BorderSubtle
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .border(if (isCurrent) 2.dp else 1.dp, border, RoundedCornerShape(10.dp))
                                    .clickable { onJumpQuestion(idx) }
                                    .testTag("cube_exam_nav_$idx"),
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CubePalette.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (session.answeredCount.toFloat() / session.questions.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = CubePalette.NeonGreen,
                        trackColor = CubePalette.TrackBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }
            }

            // Question + 4 Options
            item(key = "exam_arena_question") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    CubeQuestionPromptCard(question = question)

                    val selected = session.currentSelectedOption
                    question.options.forEachIndexed { idx, optText ->
                        CubeOptionButton(
                            letter = examLetters[idx],
                            text = optText,
                            state = if (selected == idx) CubeOptionVisualState.SELECTED else CubeOptionVisualState.IDLE,
                            onClick = { onSelectOption(idx) },
                            testTag = "cube_exam_opt_$idx",
                        )
                    }

                    // Mark for Review + Submit Row
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onToggleMarkReview,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, if (isMarked) CubePalette.NeonGold else CubePalette.BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("cube_exam_mark_review_btn"),
                        ) {
                            Icon(
                                imageVector = if (isMarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isMarked) CubePalette.NeonGold else CubePalette.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isMarked) "Marked" else "Mark Review",
                                color = if (isMarked) CubePalette.NeonGold else CubePalette.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }

                        Button(
                            onClick = { showSubmitConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonGreen, contentColor = Color(0xFF00210D)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("cube_exam_submit_btn"),
                        ) {
                            Text("SUBMIT TEST", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }

                    // Previous / Next Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onPrevQuestion,
                            enabled = session.currentIndex > 0,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CubePalette.TrackBg),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cube_exam_prev_btn"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Previous", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onNextQuestion,
                            enabled = session.currentIndex < session.questions.lastIndex,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cube_exam_next_btn"),
                        ) {
                            Text("Next", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        if (showSubmitConfirm) {
            val unattempted = session.questions.size - session.answeredCount
            AlertDialog(
                onDismissRequest = { showSubmitConfirm = false },
                containerColor = CubePalette.GlassElevated,
                title = { Text("Submit Exam Test?", color = CubePalette.TextPrimary, fontWeight = FontWeight.ExtraBold) },
                text = {
                    Text(
                        text = "Answered: ${session.answeredCount}/${session.questions.size}\nUnattempted: $unattempted\nMarked for Review: ${session.markedForReview.size}\n\nSubmit now to calculate your final result?",
                        color = CubePalette.TextSecondary,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSubmitConfirm = false
                            onSubmitExam()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonGreen, contentColor = Color(0xFF00210D)),
                    ) {
                        Text("Submit Now", fontWeight = FontWeight.ExtraBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSubmitConfirm = false }) {
                        Text("Continue Exam", color = CubePalette.NeonCyan)
                    }
                },
            )
        }

        if (session.isPaused) {
            CubePauseOverlay(
                title = "Exam Paused",
                onResume = onTogglePause,
                onExit = onExit,
            )
        }
    }
}

@Composable
internal fun CubeQuizResultScreen(
    result: CubeQuizResult,
    onReviewAnswers: () -> Unit,
    onRetryQuiz: () -> Unit,
    onNewQuiz: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val timeStr = if (result.totalTimeTakenSec >= 60) {
        "${result.totalTimeTakenSec / 60}m ${result.totalTimeTakenSec % 60}s"
    } else {
        "${result.totalTimeTakenSec}s"
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "result_hero") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CubePalette.GlassElevated,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(CubePalette.NeonGold, CubePalette.NeonCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(18.dp),
                ) {
                    Text(
                        text = if (result.accuracyPercent >= 80) "🏆 Outstanding!" else if (result.accuracyPercent >= 60) "🎉 Well Done!" else "💪 Keep Practicing!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = CubePalette.NeonGold,
                    )
                    Text(
                        text = result.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CubePalette.TextSecondary,
                    )
                    if (result.unlockedNextTier != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CubePalette.NeonGreen.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, CubePalette.NeonGreen),
                        ) {
                            Text(
                                text = "🔓 Unlocked ${result.unlockedNextTier.title} Level (${result.unlockedNextTier.rangeLabel})!",
                                style = MaterialTheme.typography.labelLarge,
                                color = CubePalette.NeonGreen,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // All 9 required metrics cleanly laid out in 3x3 stat grid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CubeMiniStatTile("Total Qs", "${result.totalQuestions}", CubePalette.NeonCyan, Modifier.weight(1f))
                        CubeMiniStatTile("Correct", "${result.correctCount}", CubePalette.NeonGreen, Modifier.weight(1f))
                        CubeMiniStatTile("Wrong", "${result.wrongCount}", CubePalette.NeonRed, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CubeMiniStatTile("Unattempted", "${result.unattemptedCount}", CubePalette.TextSecondary, Modifier.weight(1f))
                        CubeMiniStatTile("Total Score", "${result.totalScore}", CubePalette.NeonGold, Modifier.weight(1f))
                        CubeMiniStatTile("Accuracy", "${result.accuracyPercent}%", CubePalette.NeonPurple, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CubeMiniStatTile("Time Taken", timeStr, CubePalette.NeonCyan, Modifier.weight(1f))
                        CubeMiniStatTile("Best Score", "${result.bestScore}", CubePalette.NeonGold, Modifier.weight(1f))
                        CubeMiniStatTile("XP Earned", "+${result.xpEarned} XP", CubePalette.NeonGreen, Modifier.weight(1f))
                    }
                }
            }
        }

        // All 4 required action buttons
        item(key = "result_actions") {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Button(
                    onClick = onReviewAnswers,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("cube_result_review_btn"),
                ) {
                    Text("REVIEW ANSWERS & SOLUTIONS", fontWeight = FontWeight.ExtraBold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onRetryQuiz,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("cube_result_retry_btn"),
                    ) {
                        Text("Retry Quiz", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onNewQuiz,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, CubePalette.NeonCyan),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("cube_result_new_btn"),
                    ) {
                        Text("New Quiz", color = CubePalette.NeonCyan, fontWeight = FontWeight.ExtraBold)
                    }
                }

                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CubePalette.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cube_result_home_btn"),
                ) {
                    Text("Back to Home", color = CubePalette.TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun CubeAnswerReviewScreen(
    result: CubeQuizResult,
    onBackToResult: () -> Unit,
) {
    var filterMode by remember { mutableStateOf(0) } // 0 = All, 1 = Wrong/Unattempted, 2 = Correct
    val filteredRecords = remember(result.records, filterMode) {
        when (filterMode) {
            1 -> result.records.filter { !it.isCorrect }
            2 -> result.records.filter { it.isCorrect }
            else -> result.records
        }
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "review_top") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Detailed Answer Solutions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CubePalette.TextPrimary,
                    )
                    TextButton(onClick = onBackToResult) {
                        Text("Back to Score", color = CubePalette.NeonCyan, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CubeChipPill("All (${result.records.size})", filterMode == 0, CubePalette.NeonCyan) { filterMode = 0 }
                    CubeChipPill("Wrong/Skipped (${result.wrongCount + result.unattemptedCount})", filterMode == 1, CubePalette.NeonRed) { filterMode = 1 }
                    CubeChipPill("Correct (${result.correctCount})", filterMode == 2, CubePalette.NeonGreen) { filterMode = 2 }
                }
            }
        }

        itemsIndexed(filteredRecords, key = { idx, r -> "rev_${idx}_${r.question.id}" }) { index, record ->
            CubeAnswerReviewCard(index = index + 1, record = record)
        }
    }
}

@Composable
private fun CubeAnswerReviewCard(
    index: Int,
    record: CubeAnswerRecord,
) {
    val statusColor = when {
        record.isCorrect -> CubePalette.NeonGreen
        record.isUnattempted -> CubePalette.NeonGold
        else -> CubePalette.NeonRed
    }
    val statusLabel = when {
        record.isCorrect -> "✓ CORRECT"
        record.isTimedOut -> "⏱ TIMED OUT"
        record.isUnattempted -> "• UNATTEMPTED"
        else -> "✕ WRONG"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CubePalette.GlassCard,
        border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Q$index • ${record.question.prompt}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CubePalette.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Text(
                text = record.question.highlightExpression,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = CubePalette.NeonCyan,
            )

            Text(
                text = "Your Answer: ${record.selectedOptionText}",
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Correct Answer: ${record.question.correctAnswerText}",
                style = MaterialTheme.typography.bodySmall,
                color = CubePalette.NeonGreen,
                fontWeight = FontWeight.Bold,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CubePalette.TrackBg.copy(alpha = 0.75f))
                    .padding(10.dp),
            ) {
                Text(
                    text = "Formula: ${record.question.formulaText}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CubePalette.NeonGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = record.question.stepByStepExplanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CubePalette.TextPrimary,
                )
            }
        }
    }
}
