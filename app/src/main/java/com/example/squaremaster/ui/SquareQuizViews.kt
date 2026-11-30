package com.example.squaremaster.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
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
import com.example.squaremaster.SquareMasterViewModel
import com.example.squaremaster.model.SquareLevelTier
import com.example.squaremaster.model.SquareMasterProfile
import com.example.squaremaster.model.SquareMasterUiState
import com.example.squaremaster.model.SquarePracticeState
import com.example.squaremaster.model.SquareTestState

private val CorrectGreen = Color(0xFF2EE58D)
private val WrongRed = Color(0xFFFF4D6D)
private val Letters = listOf("A", "B", "C", "D")

@Composable
internal fun SquarePracticeModeBody(
    practice: SquarePracticeState,
    profile: SquareMasterProfile,
    palette: SquareThemeColors,
    onSelectTier: (SquareLevelTier?) -> Unit,
    onSubmitOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onReset: () -> Unit,
) {
    val q = practice.currentQuestion

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        // Level Tier Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            item {
                TierChip("All 1–100", practice.selectedTier == null, palette.accentCyan, palette) {
                    onSelectTier(null)
                }
            }
            items(SquareLevelTier.entries, key = { it.name }) { tier ->
                TierChip("${tier.title} (${tier.rangeLabel})", practice.selectedTier == tier, tier.accentColor, palette) {
                    onSelectTier(tier)
                }
            }
        }

        // Practice Score Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            ) {
                QuizMetric("Score", "${practice.score}", palette.accentGold, palette)
                QuizMetric("Streak", "${practice.streak}🔥", palette.accentCyan, palette)
                QuizMetric("Accuracy", "${practice.accuracyPercent}%", CorrectGreen, palette)
                QuizMetric("Best", "${profile.practiceBestScore}", palette.accentPurple, palette)
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.size(40.dp).testTag("square_practice_reset_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset Practice", tint = palette.textSecondary)
                }
            }
        }

        // Question Prompt Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.cardElevated,
            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(palette.accentCyan, palette.accentPurple))),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 22.dp, horizontal = 16.dp),
            ) {
                Text(
                    text = "${q.entry.tier.title.uppercase()} • ${q.entry.tier.rangeLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = q.entry.tier.accentColor,
                )
                Text(
                    text = "What is ${q.entry.number}² ?",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                )
                Text(
                    text = "${q.entry.number} × ${q.entry.number} = ?",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accentCyan,
                )
            }
        }

        // 4 Multiple Choice Options (2x2 clean grid)
        val optionRows = q.options.withIndex().toList().chunked(2)
        optionRows.forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                pair.forEach { (idx, value) ->
                    SquareOptionCard(
                        letter = Letters[idx],
                        value = value.toString(),
                        isRevealed = practice.isRevealed,
                        isSelected = practice.selectedOptionIndex == idx,
                        isCorrect = idx == q.correctIndex,
                        palette = palette,
                        onClick = { onSubmitOption(idx) },
                        testTag = "square_practice_option_$idx",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Correct Answer Explanation Card
        AnimatedVisibility(visible = practice.isRevealed) {
            val isCorrect = practice.selectedOptionIndex == q.correctIndex
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.4.dp, if (isCorrect) CorrectGreen else WrongRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = if (isCorrect) "✓ Correct! +10 Points" else "✗ Incorrect — Correct Answer: ${q.entry.square}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) CorrectGreen else WrongRed,
                    )
                    Text(
                        text = q.entry.buildExplanation(),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = palette.textPrimary,
                    )
                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("square_practice_next_button"),
                    ) {
                        Text("Next Question", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun SquareTestModeBody(
    uiState: SquareMasterUiState,
    palette: SquareThemeColors,
    onSelectLength: (Int) -> Unit,
    onSelectTier: (SquareLevelTier?) -> Unit,
    onStartTest: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onExitTest: () -> Unit,
) {
    val activeTest = uiState.activeTest
    when {
        activeTest == null -> SquareTestSetupView(
            uiState = uiState,
            palette = palette,
            onSelectLength = onSelectLength,
            onSelectTier = onSelectTier,
            onStartTest = onStartTest,
            onStartDailyChallenge = onStartDailyChallenge,
        )

        activeTest.isFinished -> SquareTestResultReviewView(
            test = activeTest,
            profile = uiState.profile,
            palette = palette,
            onRetake = {
                if (activeTest.isDailyChallenge) onStartDailyChallenge() else onStartTest()
            },
            onBackSetup = onExitTest,
        )

        else -> SquareTestActiveArena(
            test = activeTest,
            palette = palette,
            onSubmitAnswer = onSubmitAnswer,
            onNextQuestion = onNextQuestion,
            onTogglePause = onTogglePause,
            onExitTest = onExitTest,
        )
    }
}

@Composable
private fun SquareTestSetupView(
    uiState: SquareMasterUiState,
    palette: SquareThemeColors,
    onSelectLength: (Int) -> Unit,
    onSelectTier: (SquareLevelTier?) -> Unit,
    onStartTest: () -> Unit,
    onStartDailyChallenge: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(palette.accentCyan, palette.accentPurple))),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "Timed Square Test",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                )
                Text(
                    text = "15 seconds per question • Instant score, accuracy percentage, and complete answer review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )

                Text(
                    text = "Number of Questions",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.accentCyan,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(10, 20, 50).forEach { count ->
                        val selected = uiState.selectedTestLength == count
                        Surface(
                            onClick = { onSelectLength(count) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) palette.accentCyan else palette.cardElevated,
                            border = BorderStroke(1.2.dp, if (selected) palette.accentCyan else palette.borderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("square_test_len_$count"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$count Qs",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (selected) Color(0xFF041322) else palette.textPrimary,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Difficulty Level Range",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.accentPurple,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        TierChip("All 1–100", uiState.selectedTestTier == null, palette.accentCyan, palette) {
                            onSelectTier(null)
                        }
                    }
                    items(SquareLevelTier.entries, key = { it.name }) { tier ->
                        TierChip("${tier.title} (${tier.rangeLabel})", uiState.selectedTestTier == tier, tier.accentColor, palette) {
                            onSelectTier(tier)
                        }
                    }
                }

                Button(
                    onClick = onStartTest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("square_start_test_button"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "START ${uiState.selectedTestLength}-QUESTION TEST",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }

        // Daily Square Challenge Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.3.dp, palette.accentGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(34.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Square Challenge",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentGold,
                    )
                    Text(
                        text = "15 curated questions across all 5 tiers • Streak: ${uiState.profile.dailyStreak} day(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                Button(
                    onClick = onStartDailyChallenge,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold, contentColor = Color(0xFF1A0E00)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("square_start_daily_test_button"),
                ) {
                    Text(if (uiState.isDailyCompletedToday) "REPLAY" else "PLAY", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Best Test Stats
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.cardSurface,
            border = BorderStroke(1.dp, palette.borderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.padding(14.dp),
            ) {
                QuizMetric("Best Score", "${uiState.profile.testBestScore}", palette.accentGold, palette)
                QuizMetric("Best Accuracy", "${uiState.profile.testBestAccuracy}%", CorrectGreen, palette)
                QuizMetric("Total Solved", "${uiState.profile.totalCorrect}", palette.accentCyan, palette)
            }
        }
    }
}

@Composable
private fun SquareTestActiveArena(
    test: SquareTestState,
    palette: SquareThemeColors,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onExitTest: () -> Unit,
) {
    val q = test.currentQuestion ?: return
    val progress = (test.currentIndex + 1f) / test.questions.size.coerceAtLeast(1)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            // Test HUD Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Column {
                    Text(
                        text = test.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Question ${test.currentIndex + 1} / ${test.questions.size} • Score ${test.score}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accentCyan,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SquareCircularTimer(
                        remainingSeconds = test.remainingSeconds,
                        totalSeconds = SquareMasterViewModel.SECONDS_PER_QUESTION,
                        isRevealed = test.isRevealed,
                        palette = palette,
                    )
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                            .testTag("square_test_pause_button"),
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause Test", tint = palette.textPrimary)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = palette.accentCyan,
                trackColor = palette.trackBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            // Question Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(palette.accentCyan, palette.accentPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp),
                ) {
                    Text(
                        text = "Calculate the Square",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                    )
                    Text(
                        text = "${q.entry.number}² = ?",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "${q.entry.number} × ${q.entry.number}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accentCyan,
                    )
                }
            }

            // 4 Options Grid
            q.options.withIndex().toList().chunked(2).forEach { pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    pair.forEach { (idx, value) ->
                        SquareOptionCard(
                            letter = Letters[idx],
                            value = value.toString(),
                            isRevealed = test.isRevealed,
                            isSelected = test.selectedOptionIndex == idx,
                            isCorrect = idx == q.correctIndex,
                            palette = palette,
                            onClick = { onSubmitAnswer(idx) },
                            testTag = "square_test_option_$idx",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Instant Feedback + Next Button
            AnimatedVisibility(visible = test.isRevealed) {
                val isCorrect = test.selectedOptionIndex == q.correctIndex
                val statusText = when {
                    isCorrect -> "✓ Correct! ${q.entry.fullCopySquareText}"
                    test.isTimedOut -> "⏰ Time's Up! Answer: ${q.entry.fullCopySquareText}"
                    else -> "✗ Wrong! Correct Answer: ${q.entry.fullCopySquareText}"
                }
                val isLast = test.currentIndex >= test.questions.lastIndex

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.4.dp, if (isCorrect) CorrectGreen else WrongRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isCorrect) CorrectGreen else WrongRed,
                        )
                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("square_test_next_button"),
                        ) {
                            Text(if (isLast) "View Results & Review" else "Next Question", fontWeight = FontWeight.ExtraBold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Pause Dialog Overlay
        if (test.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.5.dp, palette.accentCyan),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 380.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Text("Test Paused", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Resume Test", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onExitTest,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.borderSubtle),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Exit Test", color = palette.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SquareTestResultReviewView(
    test: SquareTestState,
    profile: SquareMasterProfile,
    palette: SquareThemeColors,
    onRetake: () -> Unit,
    onBackSetup: () -> Unit,
) {
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "test_result_summary") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(palette.accentGold, palette.accentCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(18.dp),
                ) {
                    Text(if (test.accuracyPercent >= 70) "🏆" else "📊", fontSize = 44.sp)
                    Text(
                        text = "${test.title} Complete!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.accentGold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${test.score} Points",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        QuizMetric("Accuracy", "${test.accuracyPercent}%", palette.accentCyan, palette)
                        QuizMetric("Correct", "${test.correctCount}", CorrectGreen, palette)
                        QuizMetric("Wrong/Time", "${test.wrongCount + test.timedOutCount}", WrongRed, palette)
                        QuizMetric("Best", "${profile.testBestScore}", palette.accentGold, palette)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onRetake,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = Color(0xFF041322)),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("square_retake_test_button"),
                        ) {
                            Text("Retake Test", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = onBackSetup,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.borderSubtle),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("square_back_setup_button"),
                        ) {
                            Text("New Setup", color = palette.textPrimary)
                        }
                    }
                }
            }
        }

        item(key = "test_review_header") {
            Text(
                text = "Answer Review (${test.records.size} Questions)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            )
        }

        items(test.records.size, key = { "review_$it" }) { idx ->
            val rec = test.records[idx]
            val userAnsText = when {
                rec.isTimedOut -> "Timed Out"
                rec.selectedOptionIndex != null -> rec.question.options.getOrNull(rec.selectedOptionIndex)?.toString() ?: "-"
                else -> "-"
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, if (rec.isCorrect) CorrectGreen.copy(alpha = 0.65f) else WrongRed.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(
                        imageVector = if (rec.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = if (rec.isCorrect) "Correct" else "Incorrect",
                        tint = if (rec.isCorrect) CorrectGreen else WrongRed,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Q${idx + 1}. ${rec.question.entry.fullCopySquareText}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = if (rec.isCorrect) "Your Answer: $userAnsText ✓" else "Your Answer: $userAnsText • Correct: ${rec.question.entry.square}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (rec.isCorrect) CorrectGreen else WrongRed,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SquareOptionCard(
    letter: String,
    value: String,
    isRevealed: Boolean,
    isSelected: Boolean,
    isCorrect: Boolean,
    palette: SquareThemeColors,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = when {
            isRevealed && isCorrect -> CorrectGreen.copy(alpha = 0.22f)
            isRevealed && isSelected && !isCorrect -> WrongRed.copy(alpha = 0.22f)
            else -> palette.cardSurface
        },
        animationSpec = tween(200),
        label = "sqOptBg_$letter",
    )
    val border by animateColorAsState(
        targetValue = when {
            isRevealed && isCorrect -> CorrectGreen
            isRevealed && isSelected && !isCorrect -> WrongRed
            else -> palette.borderSubtle
        },
        animationSpec = tween(200),
        label = "sqOptBorder_$letter",
    )

    Surface(
        onClick = onClick,
        enabled = !isRevealed,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (isRevealed && (isCorrect || isSelected)) 2.dp else 1.dp, border),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isRevealed && isCorrect -> CorrectGreen
                            isRevealed && isSelected && !isCorrect -> WrongRed
                            else -> palette.accentBlue.copy(alpha = 0.22f)
                        },
                    ),
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isRevealed && (isCorrect || isSelected)) Color.Black else palette.accentCyan,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SquareCircularTimer(
    remainingSeconds: Int,
    totalSeconds: Int,
    isRevealed: Boolean,
    palette: SquareThemeColors,
) {
    val progress by animateFloatAsState(
        targetValue = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(280),
        label = "sqTimerArc",
    )
    val ringColor = when {
        isRevealed -> palette.textSecondary
        remainingSeconds <= 5 -> WrongRed
        remainingSeconds <= 9 -> palette.accentGold
        else -> palette.accentCyan
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(54.dp)
            .testTag("square_test_timer"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.trackBg,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${remainingSeconds}s",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = ringColor,
        )
    }
}

@Composable
private fun TierChip(
    label: String,
    selected: Boolean,
    accent: Color,
    palette: SquareThemeColors,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else palette.cardSurface,
        border = BorderStroke(1.dp, if (selected) accent else palette.borderSubtle),
        modifier = Modifier.defaultMinSize(minHeight = 38.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color(0xFF041322) else palette.textPrimary,
            )
        }
    }
}

@Composable
private fun QuizMetric(
    label: String,
    value: String,
    accent: Color,
    palette: SquareThemeColors,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}
