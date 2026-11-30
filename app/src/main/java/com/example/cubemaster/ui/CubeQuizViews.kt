package com.example.cubemaster.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cubemaster.model.CubeLevelTier
import com.example.cubemaster.model.CubeMasterUiState
import com.example.cubemaster.model.CubePracticeState
import com.example.cubemaster.model.CubeQuestion
import com.example.cubemaster.model.CubeQuestionType
import com.example.cubemaster.model.CubeQuizSession

private val optionLetters = listOf("A", "B", "C", "D")

@Composable
internal fun CubePracticeModeView(
    practice: CubePracticeState,
    onSelectTier: (CubeLevelTier?) -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onResetPractice: () -> Unit,
) {
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Tier Filter Strip
        item(key = "practice_tiers") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                item {
                    CubeChipPill(
                        label = "All 1–100",
                        selected = practice.selectedTier == null,
                        accent = CubePalette.NeonCyan,
                        onClick = { onSelectTier(null) },
                    )
                }
                items(CubeLevelTier.entries, key = { it.name }) { tier ->
                    CubeChipPill(
                        label = "${tier.title} (${tier.rangeLabel})",
                        selected = practice.selectedTier == tier,
                        accent = tier.accentColor,
                        onClick = { onSelectTier(tier) },
                    )
                }
            }
        }

        // Live Score & Streak Header
        item(key = "practice_stats") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                CubeMiniStatTile("Score", "${practice.score}", CubePalette.NeonGold, Modifier.weight(1f))
                CubeMiniStatTile("Streak", "${practice.streak}🔥", CubePalette.NeonPurple, Modifier.weight(1f))
                CubeMiniStatTile("Accuracy", "${practice.accuracyPercent}%", CubePalette.NeonGreen, Modifier.weight(1f))
                Surface(
                    onClick = onResetPractice,
                    shape = RoundedCornerShape(14.dp),
                    color = CubePalette.GlassCard,
                    border = BorderStroke(1.dp, CubePalette.BorderSubtle),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reset Practice", tint = CubePalette.NeonCyan)
                    }
                }
            }
        }

        // Animated Question Card
        item(key = "practice_question_card") {
            AnimatedContent(
                targetState = practice.currentQuestion,
                transitionSpec = {
                    (slideInHorizontally { it / 4 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut(tween(140)))
                },
                label = "practiceQuestionAnim",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) { q ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CubeQuestionPromptCard(question = q)

                    q.options.forEachIndexed { idx, optText ->
                        CubeOptionButton(
                            letter = optionLetters[idx],
                            text = optText,
                            state = when {
                                !practice.isRevealed -> CubeOptionVisualState.IDLE
                                idx == q.correctIndex -> CubeOptionVisualState.CORRECT
                                idx == practice.selectedOptionIndex -> CubeOptionVisualState.WRONG
                                else -> CubeOptionVisualState.DIMMED
                            },
                            onClick = { onSubmitAnswer(idx) },
                            testTag = "cube_practice_opt_$idx",
                        )
                    }

                    if (practice.isRevealed) {
                        val isRight = practice.selectedOptionIndex == q.correctIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = (if (isRight) CubePalette.NeonGreen else CubePalette.NeonRed).copy(alpha = 0.14f),
                            border = BorderStroke(1.2.dp, if (isRight) CubePalette.NeonGreen else CubePalette.NeonRed),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Text(
                                    text = if (isRight) "✓ Correct! +10 pts" else "✕ Wrong • Correct Answer: ${q.correctAnswerText}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isRight) CubePalette.NeonGreen else CubePalette.NeonRed,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = q.stepByStepExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CubePalette.TextPrimary,
                                )
                            }
                        }

                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("cube_practice_next_btn"),
                        ) {
                            Text("NEXT QUESTION", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CubeQuizSetupView(
    uiState: CubeMasterUiState,
    onSelectCount: (Int) -> Unit,
    onSelectTime: (Int) -> Unit,
    onSelectType: (CubeQuestionType) -> Unit,
    onSelectTier: (CubeLevelTier?) -> Unit,
    onStartQuiz: () -> Unit,
    onStartDailyQuiz: () -> Unit,
) {
    val questionCounts = listOf(10, 20, 30, 50)
    val timeLimits = listOf(10, 15, 30)

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Daily Quiz Challenge Banner
        item(key = "quiz_daily_banner") {
            Surface(
                onClick = onStartDailyQuiz,
                shape = RoundedCornerShape(18.dp),
                color = CubePalette.GlassCard,
                border = BorderStroke(1.3.dp, Brush.horizontalGradient(listOf(CubePalette.NeonGold, CubePalette.NeonPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("cube_quiz_daily_card"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚡ Daily Quiz Challenge",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CubePalette.NeonGold,
                        )
                        Text(
                            text = "15 mixed questions across all 5 tiers • 15s timer • Bonus XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = CubePalette.TextSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CubePalette.NeonGold,
                    ) {
                        Text(
                            text = if (uiState.isDailyQuizCompletedToday) "REPLAY" else "START",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF1A0F00),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        // Quiz Challenge Configuration Card
        item(key = "quiz_config_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CubePalette.GlassCard,
                border = BorderStroke(1.2.dp, CubePalette.BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "Configure Quiz Challenge",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CubePalette.TextPrimary,
                    )

                    // 1. Question Count (10, 20, 30, 50)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Question Count", style = MaterialTheme.typography.labelMedium, color = CubePalette.NeonCyan, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            questionCounts.forEach { count ->
                                val picked = uiState.quizCount == count
                                Surface(
                                    onClick = { onSelectCount(count) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (picked) CubePalette.NeonBlue else CubePalette.TrackBg,
                                    border = BorderStroke(1.dp, if (picked) CubePalette.NeonCyan else CubePalette.BorderSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("cube_qcount_$count"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${count}Q", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Time Limit per Question (10s, 15s, 30s)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Time Per Question", style = MaterialTheme.typography.labelMedium, color = CubePalette.NeonCyan, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            timeLimits.forEach { sec ->
                                val picked = uiState.quizTimeLimitSec == sec
                                Surface(
                                    onClick = { onSelectTime(sec) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (picked) CubePalette.NeonPurple else CubePalette.TrackBg,
                                    border = BorderStroke(1.dp, if (picked) CubePalette.NeonCyan else CubePalette.BorderSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("cube_qtime_$sec"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${sec}s", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    // 3. Question Type (all 6 types!)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Question Type", style = MaterialTheme.typography.labelMedium, color = CubePalette.NeonCyan, fontWeight = FontWeight.Bold)
                        CubeQuestionType.entries.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { qType ->
                                    val picked = uiState.quizQuestionType == qType
                                    Surface(
                                        onClick = { onSelectType(qType) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (picked) CubePalette.NeonCyan.copy(alpha = 0.22f) else CubePalette.TrackBg,
                                        border = BorderStroke(1.dp, if (picked) CubePalette.NeonCyan else CubePalette.BorderSubtle),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .testTag("cube_qtype_${qType.name.lowercase()}"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                            Text(
                                                text = qType.shortLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (picked) CubePalette.NeonCyan else CubePalette.TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Number Range Tier
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Number Range", style = MaterialTheme.typography.labelMedium, color = CubePalette.NeonCyan, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                CubeChipPill(
                                    label = "All 1–100",
                                    selected = uiState.quizTierFilter == null,
                                    accent = CubePalette.NeonCyan,
                                    onClick = { onSelectTier(null) },
                                )
                            }
                            items(CubeLevelTier.entries, key = { it.name }) { tier ->
                                CubeChipPill(
                                    label = "${tier.title} (${tier.rangeLabel})",
                                    selected = uiState.quizTierFilter == tier,
                                    accent = tier.accentColor,
                                    onClick = { onSelectTier(tier) },
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onStartQuiz,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonGreen, contentColor = Color(0xFF00210D)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("cube_start_quiz_btn"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "START ${uiState.quizCount}-QUESTION QUIZ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CubeQuizArenaView(
    session: CubeQuizSession,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onExit: () -> Unit,
) {
    val question = session.currentQuestion ?: return
    val progress = ((session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    val timeFrac = (session.remainingSeconds.toFloat() / session.secondsPerQuestion.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedFrac by animateFloatAsState(targetValue = timeFrac, animationSpec = spring(), label = "quizTimer")

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top Status + Circular Timer + Pause
            item(key = "quiz_arena_header") {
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
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = CubePalette.NeonCyan,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Question ${session.currentIndex + 1} of ${session.questions.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CubePalette.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CubeCircularTimer(
                                seconds = session.remainingSeconds,
                                fraction = animatedFrac,
                                isUrgent = session.remainingSeconds <= 5,
                            )
                            IconButton(
                                onClick = onTogglePause,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CubePalette.GlassCard),
                            ) {
                                Icon(Icons.Filled.Pause, contentDescription = "Pause Quiz", tint = CubePalette.TextPrimary)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        color = CubePalette.NeonPurple,
                        trackColor = CubePalette.TrackBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }
            }

            // Animated Question + 4 Options (A, B, C, D)
            item(key = "quiz_arena_body") {
                AnimatedContent(
                    targetState = question,
                    transitionSpec = {
                        (slideInHorizontally { it / 3 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut(tween(140)))
                    },
                    label = "quizQuestionSlide",
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) { q ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CubeQuestionPromptCard(question = q)

                        val revealed = session.isCurrentRevealedInQuiz
                        val chosen = session.currentSelectedOption

                        q.options.forEachIndexed { idx, optText ->
                            CubeOptionButton(
                                letter = optionLetters[idx],
                                text = optText,
                                state = when {
                                    !revealed -> CubeOptionVisualState.IDLE
                                    idx == q.correctIndex -> CubeOptionVisualState.CORRECT
                                    idx == chosen -> CubeOptionVisualState.WRONG
                                    else -> CubeOptionVisualState.DIMMED
                                },
                                onClick = { onSelectOption(idx) },
                                testTag = "cube_quiz_opt_$idx",
                            )
                        }

                        if (revealed) {
                            val isCorrect = chosen == q.correctIndex
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = (if (isCorrect) CubePalette.NeonGreen else CubePalette.NeonRed).copy(alpha = 0.14f),
                                border = BorderStroke(1.2.dp, if (isCorrect) CubePalette.NeonGreen else CubePalette.NeonRed),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = when {
                                            isCorrect -> "✓ Correct!"
                                            session.isCurrentTimedOut -> "⏱ Time's Up! Correct Answer: ${q.correctAnswerText}"
                                            else -> "✕ Incorrect • Correct Answer: ${q.correctAnswerText}"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCorrect) CubePalette.NeonGreen else CubePalette.NeonRed,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = q.formulaText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CubePalette.NeonCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Button(
                                onClick = onNextQuestion,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("cube_quiz_next_btn"),
                            ) {
                                val isLast = session.currentIndex >= session.questions.lastIndex
                                Text(
                                    text = if (isLast) "VIEW RESULTS" else "NEXT QUESTION",
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (session.isPaused) {
            CubePauseOverlay(
                title = "Quiz Paused",
                onResume = onTogglePause,
                onExit = onExit,
            )
        }
    }
}

internal enum class CubeOptionVisualState {
    IDLE,
    SELECTED,
    CORRECT,
    WRONG,
    DIMMED,
}

@Composable
internal fun CubeQuestionPromptCard(question: CubeQuestion) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CubePalette.GlassCard,
        border = BorderStroke(1.3.dp, Brush.linearGradient(listOf(CubePalette.NeonCyan, CubePalette.NeonPurple))),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(18.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CubePalette.NeonPurple.copy(alpha = 0.24f),
            ) {
                Text(
                    text = question.type.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CubePalette.NeonCyan,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = CubePalette.TextSecondary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = question.highlightExpression,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = CubePalette.TextPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun CubeOptionButton(
    letter: String,
    text: String,
    state: CubeOptionVisualState,
    onClick: () -> Unit,
    testTag: String,
) {
    val bg = when (state) {
        CubeOptionVisualState.IDLE -> CubePalette.GlassCard
        CubeOptionVisualState.SELECTED -> CubePalette.NeonBlue.copy(alpha = 0.3f)
        CubeOptionVisualState.CORRECT -> CubePalette.NeonGreen.copy(alpha = 0.24f)
        CubeOptionVisualState.WRONG -> CubePalette.NeonRed.copy(alpha = 0.24f)
        CubeOptionVisualState.DIMMED -> CubePalette.GlassCard.copy(alpha = 0.5f)
    }
    val border = when (state) {
        CubeOptionVisualState.IDLE -> CubePalette.BorderSubtle
        CubeOptionVisualState.SELECTED -> CubePalette.NeonCyan
        CubeOptionVisualState.CORRECT -> CubePalette.NeonGreen
        CubeOptionVisualState.WRONG -> CubePalette.NeonRed
        CubeOptionVisualState.DIMMED -> CubePalette.BorderSubtle.copy(alpha = 0.35f)
    }
    val badgeBg = when (state) {
        CubeOptionVisualState.SELECTED -> CubePalette.NeonCyan
        CubeOptionVisualState.CORRECT -> CubePalette.NeonGreen
        CubeOptionVisualState.WRONG -> CubePalette.NeonRed
        else -> CubePalette.TrackBg
    }
    val badgeText = when (state) {
        CubeOptionVisualState.SELECTED, CubeOptionVisualState.CORRECT -> Color(0xFF001A0D)
        CubeOptionVisualState.WRONG -> Color.White
        else -> CubePalette.NeonCyan
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = bg,
        border = BorderStroke(1.3.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .testTag(testTag),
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
                    .background(badgeBg),
            ) {
                Text(letter, color = badgeText, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (state == CubeOptionVisualState.DIMMED) CubePalette.TextSecondary else CubePalette.TextPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun CubeCircularTimer(
    seconds: Int,
    fraction: Float,
    isUrgent: Boolean,
) {
    val ringColor = if (isUrgent) CubePalette.NeonRed else CubePalette.NeonCyan
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = CubePalette.TrackBg,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${seconds}s",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = ringColor,
        )
    }
}

@Composable
internal fun CubeChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.24f) else CubePalette.GlassCard,
        border = BorderStroke(1.dp, if (selected) accent else CubePalette.BorderSubtle),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else CubePalette.TextSecondary,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
internal fun CubeMiniStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CubePalette.GlassCard)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = CubePalette.TextSecondary)
    }
}

@Composable
internal fun CubePauseOverlay(
    title: String,
    onResume: () -> Unit,
    onExit: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC050814))
            .clickable(enabled = false) {},
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CubePalette.GlassElevated,
            border = BorderStroke(1.5.dp, CubePalette.NeonCyan),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(22.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = CubePalette.TextPrimary, fontWeight = FontWeight.ExtraBold)
                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonGreen, contentColor = Color(0xFF00210D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("RESUME", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onExit,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CubePalette.NeonRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("EXIT", color = CubePalette.NeonRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
