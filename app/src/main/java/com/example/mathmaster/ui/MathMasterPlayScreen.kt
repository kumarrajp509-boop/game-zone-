package com.example.mathmaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Filter2
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathmaster.model.AnswerFeedback
import com.example.mathmaster.model.InputStyle
import com.example.mathmaster.model.MathGameMode
import com.example.mathmaster.model.MathSessionState
import com.example.mathmaster.model.MathSettings
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GlassElevatedSurface
import com.example.ui.theme.GlassPanelSurface
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SpaceBlack
import com.example.ui.theme.VictoryGold

private val EmeraldSuccess = Color(0xFF10D978)
private val CrimsonDanger = Color(0xFFFF3B5C)

@Composable
fun MathMasterPlayScreen(
    session: MathSessionState,
    settings: MathSettings,
    onSelectOption: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onKeypadInput: (String) -> Unit,
    onSubmitTyped: () -> Unit,
    onToggleInputStyle: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseHint: () -> Unit,
    onUseSkip: () -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onFinishPractice: () -> Unit,
    onTogglePracticeTimer: () -> Unit,
    onStartPlayer2Turn: () -> Unit,
    onReplay: () -> Unit,
    onExitHome: () -> Unit,
) {
    BackHandler {
        onTogglePause(!session.isPaused)
    }

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val theme = settings.themePreset
    val q = session.currentQuestion

    LaunchedEffect(session.feedback) {
        val fb = session.feedback ?: return@LaunchedEffect
        if (settings.vibrationEnabled) {
            haptic.performHapticFeedback(
                if (fb.isCorrect) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress,
            )
        }
    }

    val animatedScore by animateIntAsState(
        targetValue = session.score,
        animationSpec = tween(260),
        label = "math_score_counter",
    )

    val timerProgress = if (session.perQuestionTimerEnabled && session.maxQuestionTimerSeconds > 0) {
        (session.questionRemainingSeconds.toFloat() / session.maxQuestionTimerSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val smoothTimerProgress by animateFloatAsState(
        targetValue = timerProgress,
        animationSpec = tween(350),
        label = "math_timer_bar",
    )
    val smoothQuizProgress by animateFloatAsState(
        targetValue = session.quizProgressFraction,
        animationSpec = tween(300),
        label = "math_quiz_progress",
    )
    val timerColor by animateColorAsState(
        targetValue = when {
            !session.perQuestionTimerEnabled -> EmeraldSuccess
            session.questionRemainingSeconds <= 5 -> CrimsonDanger
            session.questionRemainingSeconds <= 10 -> VictoryGold
            else -> theme.primaryColor
        },
        animationSpec = tween(250),
        label = "timer_color",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom))),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Fixed Top HUD (always visible)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = { onTogglePause(true) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .testTag("math_pause_button"),
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause game", tint = PrismWhite)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val limitText = session.targetQuestionCount?.let { " / $it" } ?: ""
                        val pLabel = session.multiplayer?.let { "P${it.currentPlayerNumber} • " } ?: ""
                        Text(
                            text = "${pLabel}Q${session.questionNumber}$limitText",
                            style = MaterialTheme.typography.titleSmall,
                            color = PrismWhite,
                            modifier = Modifier.testTag("math_question_counter"),
                        )
                        Text(
                            text = "${session.mode.title} • ${q.difficulty.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.85f))
                            .border(1.dp, VictoryGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = animatedScore.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            color = VictoryGold,
                            modifier = Modifier.testTag("math_score_text"),
                        )
                        Text(
                            text = if (session.streak >= 2) "🔥 ${session.streak} ×${"%.2f".format(session.comboMultiplier)}" else "SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (session.streak >= 2) theme.primaryColor else MistSilver,
                        )
                    }
                }

                // Quiz Progress Bar (for 10 / 20 / 50 / 100 Q quizzes, Daily, AI, 2P)
                if (session.targetQuestionCount != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LinearProgressIndicator(
                            progress = { smoothQuizProgress },
                            color = theme.secondaryColor,
                            trackColor = GlassElevatedSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .testTag("math_quiz_progress_bar"),
                        )
                        Text(
                            text = "${session.correctCount}✓  ${session.incorrectCount}✗",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver,
                        )
                    }
                }

                // 20s Per-Question Countdown Timer Bar
                if (session.perQuestionTimerEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(18.dp))
                        LinearProgressIndicator(
                            progress = { smoothTimerProgress },
                            color = timerColor,
                            trackColor = GlassElevatedSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape),
                        )
                        Text(
                            text = "${session.questionRemainingSeconds}s / Q",
                            style = MaterialTheme.typography.labelLarge,
                            color = timerColor,
                            modifier = Modifier.testTag("math_timer_text"),
                        )
                        if (session.mode.totalTimeSeconds != null && session.maxTimerSeconds > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlassPanelSurface.copy(alpha = 0.85f))
                                    .border(1.dp, MistSilver.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "Sprint ${session.remainingSeconds}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (session.remainingSeconds <= 15) VictoryGold else MistSilver,
                                )
                            }
                        }
                    }
                }

                // Unlimited Practice Control Bar (20s/Q toggle + Finish)
                if (session.mode == MathGameMode.PRACTICE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Practice • ${session.correctCount}✓ ${session.incorrectCount}✗",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = onTogglePracticeTimer,
                                shape = RoundedCornerShape(10.dp),
                                color = if (session.perQuestionTimerEnabled) theme.primaryColor.copy(alpha = 0.2f) else GlassPanelSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (session.perQuestionTimerEnabled) theme.primaryColor else MistSilver.copy(alpha = 0.4f),
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .testTag("math_practice_timer_toggle"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(
                                        text = if (session.perQuestionTimerEnabled) "20s/Q: ON" else "20s/Q: OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (session.perQuestionTimerEnabled) theme.primaryColor else MistSilver,
                                    )
                                }
                            }
                            Surface(
                                onClick = onFinishPractice,
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldSuccess.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .testTag("math_finish_practice_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text("FINISH", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                }
                            }
                        }
                    }
                }

                // AI Opponent Live Race Bar
                session.aiRace?.let { ai ->
                    val qLimit = session.targetQuestionCount ?: 10
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassPanelSurface.copy(alpha = 0.78f))
                            .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.SmartToy, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${ai.aiName}: ${ai.aiSolvedCount}/$qLimit",
                                style = MaterialTheme.typography.labelMedium,
                                color = PrismWhite,
                            )
                        }
                        Text(
                            text = "AI Score: ${ai.aiScore}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonPurple,
                        )
                    }
                }
            }

            // Scrollable Center Stage: Question Card + Options + Instant Step-by-Step Explanation Card
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
            ) {
                val feedbackBorder = when {
                    session.feedback?.isCorrect == true -> EmeraldSuccess
                    session.feedback?.isCorrect == false -> CrimsonDanger
                    else -> theme.primaryColor
                }
                val cardBorderColor by animateColorAsState(feedbackBorder, tween(180), label = "q_border")

                // Floating 3D Glass Question Card
                AnimatedContent(
                    targetState = q.id,
                    transitionSpec = {
                        (fadeIn(tween(200)) + scaleIn(initialScale = 0.95f, animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                            .togetherWith(fadeOut(tween(140)))
                    },
                    label = "question_card_swap",
                    modifier = Modifier.fillMaxWidth(),
                ) { _ ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 165.dp)
                                .graphicsLayer {
                                    rotationX = 3f
                                    cameraDistance = 14f * density
                                }
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            GlassElevatedSurface.copy(alpha = 0.92f),
                                            DeepObsidian.copy(alpha = 0.96f),
                                            q.category.accentColor.copy(alpha = 0.16f),
                                        ),
                                    ),
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.linearGradient(listOf(cardBorderColor, theme.secondaryColor, cardBorderColor)),
                                    shape = RoundedCornerShape(26.dp),
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                        ) {
                            // Top Pills Row: Topic + Difficulty + Bank ID (MM0001)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(q.category.accentColor.copy(alpha = 0.18f))
                                        .border(1.dp, q.category.accentColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 9.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "${q.category.shortSymbol} ${q.category.title.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = q.category.accentColor,
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(q.difficulty.accentColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = q.difficulty.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = q.difficulty.accentColor,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SpaceBlack.copy(alpha = 0.6f))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = q.id,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistSilver,
                                            modifier = Modifier.testTag("math_question_id"),
                                        )
                                    }
                                }
                            }

                            // Crisp Adaptive Question Prompt (short math & Hindi/English word problems)
                            val fontSize = when {
                                q.prompt.length > 85 -> 17.sp
                                q.prompt.length > 50 -> 19.sp
                                q.prompt.length > 26 -> 22.sp
                                q.prompt.length > 14 -> 27.sp
                                else -> 34.sp
                            }
                            Text(
                                text = q.prompt,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = fontSize,
                                    lineHeight = fontSize * 1.32f,
                                ),
                                color = PrismWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("math_question_prompt"),
                            )

                            // Typed Answer Box when in Keyboard Mode
                            if (session.inputStyle == InputStyle.KEYBOARD_NUMPAD && q.supportsDirectNumpad) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .widthIn(min = 140.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SpaceBlack.copy(alpha = 0.72f))
                                        .border(1.5.dp, cardBorderColor, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = session.typedInput.ifEmpty { "Type answer…" },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (session.typedInput.isEmpty()) SlateDim else theme.primaryColor,
                                        modifier = Modifier.testTag("math_typed_answer_display"),
                                    )
                                }
                            }

                            // Revealed Hint (before answering)
                            if (session.feedback == null && session.lifelines.revealedHint != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(VictoryGold.copy(alpha = 0.14f))
                                        .border(1.dp, VictoryGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = session.lifelines.revealedHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VictoryGold,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 Clickable Answer Options OR Direct Numpad
                if (session.inputStyle == InputStyle.MCQ_4 || !q.supportsDirectNumpad || session.feedback != null) {
                    val opts = q.options
                    val tileColors = listOf(NeonCyan, NeonPurple, Color(0xFF38BDF8), VictoryGold)
                    val optionLetters = listOf("A", "B", "C", "D")
                    val useStackedLayout = opts.any { it.length > 14 }

                    if (useStackedLayout) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            opts.forEachIndexed { idx, opt ->
                                McqNeonTile3D(
                                    optionLetter = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                    text = opt,
                                    accent = tileColors[idx % tileColors.size],
                                    isEliminated = opt in session.lifelines.eliminatedOptions,
                                    feedback = session.feedback,
                                    correctAnswer = q.correctAnswer,
                                    compactHeight = true,
                                    onClick = { onSelectOption(opt) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("math_option_$idx"),
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                opts.take(2).forEachIndexed { idx, opt ->
                                    McqNeonTile3D(
                                        optionLetter = optionLetters[idx],
                                        text = opt,
                                        accent = tileColors[idx],
                                        isEliminated = opt in session.lifelines.eliminatedOptions,
                                        feedback = session.feedback,
                                        correctAnswer = q.correctAnswer,
                                        compactHeight = false,
                                        onClick = { onSelectOption(opt) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("math_option_$idx"),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                opts.drop(2).forEachIndexed { offset, opt ->
                                    val idx = offset + 2
                                    McqNeonTile3D(
                                        optionLetter = optionLetters[idx],
                                        text = opt,
                                        accent = tileColors[idx],
                                        isEliminated = opt in session.lifelines.eliminatedOptions,
                                        feedback = session.feedback,
                                        correctAnswer = q.correctAnswer,
                                        compactHeight = false,
                                        onClick = { onSelectOption(opt) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("math_option_$idx"),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    NeonMathKeypad(
                        accent = theme.primaryColor,
                        onKey = onKeypadInput,
                        onSubmit = onSubmitTyped,
                    )
                }

                // Instant Feedback + Correct Answer + Detailed Step-by-Step Explanation Card
                AnimatedVisibility(visible = session.feedback != null) {
                    val fb = session.feedback
                    if (fb != null) {
                        val accent = if (fb.isCorrect) EmeraldSuccess else CrimsonDanger
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(DeepObsidian.copy(alpha = 0.96f))
                                .border(1.8.dp, accent, RoundedCornerShape(20.dp))
                                .padding(16.dp)
                                .testTag("math_explanation_card"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.22f)),
                                    ) {
                                        Icon(
                                            imageVector = if (fb.isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = fb.message,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(EmeraldSuccess.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "Ans: ${fb.correctAnswer}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess,
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassPanelSurface.copy(alpha = 0.9f))
                                    .padding(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = theme.primaryColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "STEP-BY-STEP EXPLANATION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.primaryColor,
                                    )
                                    Text(
                                        text = fb.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PrismWhite,
                                        modifier = Modifier.testTag("math_explanation_text"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fixed Bottom Dock: NEXT QUESTION button after submission, OR Lifelines + Skip before submission
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .navigationBarsPadding(),
            ) {
                val fb = session.feedback
                if (fb != null) {
                    val isEnd = fb.isFinalQuestionOrEnd
                    val btnLabel = when {
                        session.mode == MathGameMode.MULTIPLAYER &&
                            session.multiplayer?.currentPlayerNumber == 1 && isEnd -> "HAND OFF TO PLAYER 2"
                        isEnd -> "VIEW QUIZ RESULTS"
                        else -> "NEXT QUESTION"
                    }
                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (fb.isCorrect) EmeraldSuccess else theme.primaryColor,
                            contentColor = SpaceBlack,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp)
                            .testTag("math_next_question_button"),
                    ) {
                        Text(btnLabel, style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LifelineButton(
                            label = "50/50",
                            badge = "${session.lifelines.fiftyFiftyLeft}",
                            icon = Icons.Filled.Filter2,
                            accent = NeonCyan,
                            enabled = session.inputStyle == InputStyle.MCQ_4 &&
                                session.lifelines.fiftyFiftyLeft > 0 &&
                                session.lifelines.eliminatedOptions.isEmpty(),
                            onClick = onUseFiftyFifty,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("math_lifeline_5050"),
                        )
                        LifelineButton(
                            label = "Hint",
                            badge = "${session.lifelines.hintLeft}",
                            icon = Icons.Filled.Lightbulb,
                            accent = VictoryGold,
                            enabled = session.lifelines.hintLeft > 0 && session.lifelines.revealedHint == null,
                            onClick = onUseHint,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("math_lifeline_hint"),
                        )
                        val skipBadge = if (session.mode == MathGameMode.SURVIVAL) "${session.lifelines.skipLeft}" else "∞"
                        val skipEnabled = session.mode != MathGameMode.SURVIVAL || session.lifelines.skipLeft > 0
                        LifelineButton(
                            label = "Skip",
                            badge = skipBadge,
                            icon = Icons.Filled.SkipNext,
                            accent = NeonPurple,
                            enabled = skipEnabled,
                            onClick = onUseSkip,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("math_skip_question_button"),
                        )
                        if (q.supportsDirectNumpad) {
                            Surface(
                                onClick = onToggleInputStyle,
                                shape = RoundedCornerShape(14.dp),
                                color = GlassElevatedSurface.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("math_toggle_input_style"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (session.inputStyle == InputStyle.MCQ_4) Icons.Filled.Dialpad else Icons.Filled.GridView,
                                        contentDescription = "Switch answer input mode",
                                        tint = theme.primaryColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (session.inputStyle == InputStyle.MCQ_4) "Keypad" else "4 MCQ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PrismWhite,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            MathPauseOverlay(
                onResume = { onTogglePause(false) },
                onReplay = onReplay,
                onExitHome = onExitHome,
            )
        }

        // Local 2-Player Multiplayer Handoff Screen
        if (session.multiplayer?.waitingForPlayer2Handoff == true) {
            val mp = session.multiplayer
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceBlack.copy(alpha = 0.90f)),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(DeepObsidian)
                        .border(2.dp, NeonCyan, RoundedCornerShape(26.dp))
                        .padding(24.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(44.dp))
                    Text("PLAYER 1 COMPLETE!", style = MaterialTheme.typography.headlineSmall, color = VictoryGold)
                    Text(
                        text = "Score: ${mp.player1Score} • Correct: ${mp.player1Correct}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCyan,
                    )
                    Text(
                        text = "Pass the phone to Player 2 to solve the exact same 10 bank problems!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSilver,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onStartPlayer2Turn,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("math_start_player2_button"),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("START PLAYER 2 TURN", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun McqNeonTile3D(
    optionLetter: String,
    text: String,
    accent: Color,
    isEliminated: Boolean,
    feedback: AnswerFeedback?,
    correctAnswer: String,
    compactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRightReveal = feedback != null && text == correctAnswer
    val isWrongChosen = feedback != null && !feedback.isCorrect && feedback.selectedOption == text

    val tileBorder = when {
        isRightReveal -> EmeraldSuccess
        isWrongChosen -> CrimsonDanger
        isEliminated -> SlateDim.copy(alpha = 0.25f)
        else -> accent.copy(alpha = 0.72f)
    }
    val tileFill = when {
        isRightReveal -> EmeraldSuccess.copy(alpha = 0.24f)
        isWrongChosen -> CrimsonDanger.copy(alpha = 0.24f)
        isEliminated -> SpaceBlack.copy(alpha = 0.45f)
        else -> GlassPanelSurface.copy(alpha = 0.90f)
    }

    val tileHeight = if (compactHeight) 56.dp else 68.dp

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(tileHeight)
                .clip(RoundedCornerShape(18.dp))
                .background(tileBorder.copy(alpha = if (isEliminated) 0.1f else 0.32f)),
        )
        Surface(
            onClick = onClick,
            enabled = !isEliminated && feedback == null,
            shape = RoundedCornerShape(18.dp),
            color = tileFill,
            border = BorderStroke(1.8.dp, tileBorder),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = tileHeight),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tileBorder.copy(alpha = 0.2f)),
                ) {
                    Text(
                        text = optionLetter,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isEliminated) SlateDim else tileBorder,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isEliminated) "—" else text,
                    style = if (text.length > 10) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = when {
                        isEliminated -> SlateDim.copy(alpha = 0.35f)
                        isRightReveal -> EmeraldSuccess
                        isWrongChosen -> CrimsonDanger
                        else -> PrismWhite
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NeonMathKeypad(
    accent: Color,
    onKey: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val rows = listOf(
        listOf("1", "2", "3", "4", "5"),
        listOf("6", "7", "8", "9", "0"),
        listOf("-", ".", "/", "BACK", "SUBMIT"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    val isSubmit = key == "SUBMIT"
                    val isBack = key == "BACK"
                    Surface(
                        onClick = { if (isSubmit) onSubmit() else onKey(key) },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSubmit -> EmeraldSuccess
                            isBack -> CrimsonDanger.copy(alpha = 0.22f)
                            else -> GlassPanelSurface.copy(alpha = 0.92f)
                        },
                        border = BorderStroke(
                            1.2.dp,
                            when {
                                isSubmit -> EmeraldSuccess
                                isBack -> CrimsonDanger.copy(alpha = 0.7f)
                                else -> accent.copy(alpha = 0.45f)
                            },
                        ),
                        modifier = Modifier
                            .weight(if (isSubmit) 1.35f else 1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("math_key_$key"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            when {
                                isBack -> Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Backspace",
                                    tint = CrimsonDanger,
                                    modifier = Modifier.size(20.dp),
                                )
                                isSubmit -> Text("ENTER", style = MaterialTheme.typography.labelLarge, color = SpaceBlack)
                                else -> Text(key, style = MaterialTheme.typography.titleLarge, color = PrismWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifelineButton(
    label: String,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) accent.copy(alpha = 0.14f) else GlassPanelSurface.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, if (enabled) accent.copy(alpha = 0.65f) else SlateDim.copy(alpha = 0.25f)),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accent else SlateDim,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "$label ($badge)",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) PrismWhite else SlateDim,
            )
        }
    }
}

@Composable
private fun MathPauseOverlay(
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onExitHome: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack.copy(alpha = 0.84f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(DeepObsidian)
                .border(1.5.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                .padding(22.dp),
        ) {
            Text("QUIZ PAUSED", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
            Text(
                text = "Your 20s timer and streak are safely paused.",
                style = MaterialTheme.typography.bodyMedium,
                color = MistSilver,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onResume,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("math_resume_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("RESUME", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onReplay,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RESTART QUIZ", style = MaterialTheme.typography.labelLarge, color = VictoryGold)
            }
            OutlinedButton(
                onClick = onExitHome,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonDanger.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("math_exit_home_button"),
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, tint = CrimsonDanger, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("EXIT TO MATH HUB", style = MaterialTheme.typography.labelLarge, color = CrimsonDanger)
            }
        }
    }
}
