package com.example.cubemaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.cubemaster.model.CubeAchievement
import com.example.cubemaster.model.CubeAppMode
import com.example.cubemaster.model.CubeCatalog
import com.example.cubemaster.model.CubeEntry
import com.example.cubemaster.model.CubeLearnFilter
import com.example.cubemaster.model.CubeLevelTier
import com.example.cubemaster.model.CubeMasterUiState
import com.example.cubemaster.model.CubeQuestionType
import com.example.cubemaster.model.CubeQuizHistoryItem
import kotlinx.coroutines.delay

internal object CubePalette {
    val BgTop = Color(0xFF060916)
    val BgMid = Color(0xFF0C122E)
    val BgBottom = Color(0xFF170D33)
    val GlassCard = Color(0xD9111A3A)
    val GlassElevated = Color(0xF017234B)
    val NeonCyan = Color(0xFF00E5FF)
    val NeonPurple = Color(0xFFB366FF)
    val NeonBlue = Color(0xFF3E8BFF)
    val NeonGreen = Color(0xFF2EE58D)
    val NeonGold = Color(0xFFFFCA3A)
    val NeonRed = Color(0xFFFF4B6E)
    val TextPrimary = Color(0xFFF5F8FF)
    val TextSecondary = Color(0xFF9FB2DA)
    val TrackBg = Color(0xFF1C274B)
    val BorderSubtle = Color(0x554D88FF)
}

/** Glowing isometric neon cube & mathematical formulas artwork for the Game Zone Home Screen card. */
@Composable
fun CubeMasterHubHeroArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF0A1030), Color(0xFF23104F), Color(0xFF08223C)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
            )
            // Soft neon halo behind central isometric cube
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x66B366FF), Color(0x2200E5FF), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = h * 0.72f,
                ),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = h * 0.72f,
            )

            // Isometric 3D wireframe cube
            val cx = w * 0.5f
            val cy = h * 0.46f
            val r = minOf(w, h) * 0.30f
            val dx = r * 0.866f
            val dy = r * 0.5f

            val top = Offset(cx, cy - r)
            val topRight = Offset(cx + dx, cy - dy)
            val bottomRight = Offset(cx + dx, cy + dy)
            val bottom = Offset(cx, cy + r)
            val bottomLeft = Offset(cx - dx, cy + dy)
            val topLeft = Offset(cx - dx, cy - dy)
            val center = Offset(cx, cy)

            val topFace = Path().apply {
                moveTo(top.x, top.y)
                lineTo(topRight.x, topRight.y)
                lineTo(center.x, center.y)
                lineTo(topLeft.x, topLeft.y)
                close()
            }
            val leftFace = Path().apply {
                moveTo(topLeft.x, topLeft.y)
                lineTo(center.x, center.y)
                lineTo(bottom.x, bottom.y)
                lineTo(bottomLeft.x, bottomLeft.y)
                close()
            }
            val rightFace = Path().apply {
                moveTo(center.x, center.y)
                lineTo(topRight.x, topRight.y)
                lineTo(bottomRight.x, bottomRight.y)
                lineTo(bottom.x, bottom.y)
                close()
            }

            drawPath(topFace, Color(0x4400E5FF))
            drawPath(leftFace, Color(0x443E8BFF))
            drawPath(rightFace, Color(0x55B366FF))

            val outline = Stroke(width = 2.4f)
            drawPath(topFace, Color(0xFF00E5FF), style = outline)
            drawPath(leftFace, Color(0xFF5FA8FF), style = outline)
            drawPath(rightFace, Color(0xFFD58BFF), style = outline)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("12³", color = CubePalette.NeonCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("1728", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("15³", color = Color(0xFFFFD86B), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Text("3375", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("100³", color = Color(0xFFE3A6FF), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("1M", color = CubePalette.NeonGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun CubeMasterScreen(
    uiState: CubeMasterUiState,
    onBackToHub: () -> Unit,
    onSelectMode: (CubeAppMode) -> Unit,
    onSelectLearnFilter: (CubeLearnFilter) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenNumberDetail: (Int) -> Unit,
    onCloseNumberDetail: () -> Unit,
    onStepDetailNumber: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleLearned: (Int) -> Unit,
    onContinueLearning: () -> Unit,
    onClaimDailyLogin: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectPracticeTier: (CubeLevelTier?) -> Unit,
    onSubmitPracticeAnswer: (Int) -> Unit,
    onNextPracticeQuestion: () -> Unit,
    onResetPractice: () -> Unit,
    onSelectQuizCount: (Int) -> Unit,
    onSelectQuizTimeLimit: (Int) -> Unit,
    onSelectQuizQuestionType: (CubeQuestionType) -> Unit,
    onSelectQuizTierFilter: (CubeLevelTier?) -> Unit,
    onStartQuiz: () -> Unit,
    onStartDailyQuiz: () -> Unit,
    onSelectExamTier: (CubeLevelTier) -> Unit,
    onStartExam: (CubeLevelTier) -> Unit,
    onSelectSessionOption: (Int) -> Unit,
    onNextSessionQuestion: () -> Unit,
    onPrevExamQuestion: () -> Unit,
    onJumpExamQuestion: (Int) -> Unit,
    onToggleMarkReview: () -> Unit,
    onSubmitExam: () -> Unit,
    onToggleSessionPause: () -> Unit,
    onExitSession: () -> Unit,
    onOpenAnswerReview: () -> Unit,
    onCloseAnswerReview: () -> Unit,
    onRetryQuiz: () -> Unit,
    onNewQuiz: () -> Unit,
    onBackToCubeHome: () -> Unit,
    onShowToast: (String) -> Unit,
    onClearToast: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var showAchievementsDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showAchievementsDialog -> showAchievementsDialog = false
            showHistoryDialog -> showHistoryDialog = false
            uiState.detailNumber != null -> onCloseNumberDetail()
            uiState.showingAnswerReview -> onCloseAnswerReview()
            uiState.latestResult != null -> onBackToCubeHome()
            uiState.activeSession != null && !uiState.activeSession.isPaused -> onToggleSessionPause()
            uiState.activeSession != null -> onExitSession()
            uiState.activeMode != CubeAppMode.LEARN -> onSelectMode(CubeAppMode.LEARN)
            else -> onBackToHub()
        }
    }

    val toast = uiState.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2300L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CubePalette.BgTop, CubePalette.BgMid, CubePalette.BgBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Top Gaming Header
            CubeTopHeader(
                uiState = uiState,
                onBack = {
                    when {
                        uiState.showingAnswerReview -> onCloseAnswerReview()
                        uiState.latestResult != null -> onBackToCubeHome()
                        uiState.activeSession != null -> onExitSession()
                        else -> onBackToHub()
                    }
                },
                onClaimDailyLogin = onClaimDailyLogin,
                onOpenAchievements = { showAchievementsDialog = true },
                onOpenHistory = { showHistoryDialog = true },
                onToggleSound = onToggleSound,
            )

            // 4-Mode Selector (hidden while actively in a timed quiz/exam or viewing result/review)
            if (uiState.activeSession == null && uiState.latestResult == null) {
                CubeModeTabRow(
                    activeMode = uiState.activeMode,
                    onSelectMode = onSelectMode,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            // Main Body Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    uiState.showingAnswerReview && uiState.latestResult != null -> {
                        CubeAnswerReviewScreen(
                            result = uiState.latestResult,
                            onBackToResult = onCloseAnswerReview,
                        )
                    }

                    uiState.latestResult != null -> {
                        CubeQuizResultScreen(
                            result = uiState.latestResult,
                            onReviewAnswers = onOpenAnswerReview,
                            onRetryQuiz = onRetryQuiz,
                            onNewQuiz = onNewQuiz,
                            onBackToHome = onBackToCubeHome,
                        )
                    }

                    uiState.activeSession != null -> {
                        if (uiState.activeSession.isExam) {
                            CubeExamArenaView(
                                session = uiState.activeSession,
                                onSelectOption = onSelectSessionOption,
                                onPrevQuestion = onPrevExamQuestion,
                                onNextQuestion = onNextSessionQuestion,
                                onJumpQuestion = onJumpExamQuestion,
                                onToggleMarkReview = onToggleMarkReview,
                                onSubmitExam = onSubmitExam,
                                onTogglePause = onToggleSessionPause,
                                onExit = onExitSession,
                            )
                        } else {
                            CubeQuizArenaView(
                                session = uiState.activeSession,
                                onSelectOption = onSelectSessionOption,
                                onNextQuestion = onNextSessionQuestion,
                                onTogglePause = onToggleSessionPause,
                                onExit = onExitSession,
                            )
                        }
                    }

                    else -> {
                        AnimatedContent(
                            targetState = uiState.activeMode,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "cubeModeAnim",
                        ) { mode ->
                            when (mode) {
                                CubeAppMode.LEARN -> CubeLearnModeView(
                                    uiState = uiState,
                                    onSelectFilter = onSelectLearnFilter,
                                    onUpdateSearch = onUpdateSearch,
                                    onOpenDetail = onOpenNumberDetail,
                                    onToggleFavorite = onToggleFavorite,
                                    onContinueLearning = onContinueLearning,
                                    onStartDailyQuiz = onStartDailyQuiz,
                                    onClaimDailyLogin = onClaimDailyLogin,
                                )

                                CubeAppMode.PRACTICE -> CubePracticeModeView(
                                    practice = uiState.practice,
                                    onSelectTier = onSelectPracticeTier,
                                    onSubmitAnswer = onSubmitPracticeAnswer,
                                    onNextQuestion = onNextPracticeQuestion,
                                    onResetPractice = onResetPractice,
                                )

                                CubeAppMode.QUIZ -> CubeQuizSetupView(
                                    uiState = uiState,
                                    onSelectCount = onSelectQuizCount,
                                    onSelectTime = onSelectQuizTimeLimit,
                                    onSelectType = onSelectQuizQuestionType,
                                    onSelectTier = onSelectQuizTierFilter,
                                    onStartQuiz = onStartQuiz,
                                    onStartDailyQuiz = onStartDailyQuiz,
                                )

                                CubeAppMode.EXAM -> CubeExamSetupView(
                                    uiState = uiState,
                                    onSelectTier = onSelectExamTier,
                                    onStartExam = onStartExam,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Number Detail Popup Dialog
        val detailNum = uiState.detailNumber
        if (detailNum != null) {
            val entry = CubeCatalog.entryFor(detailNum)
            CubeNumberDetailDialog(
                entry = entry,
                isFavorite = detailNum in uiState.profile.favoriteNumbers,
                isLearned = detailNum in uiState.profile.learnedNumbers,
                onDismiss = onCloseNumberDetail,
                onPrevious = { onStepDetailNumber(-1) },
                onNext = { onStepDetailNumber(1) },
                onToggleFavorite = { onToggleFavorite(detailNum) },
                onToggleLearned = { onToggleLearned(detailNum) },
                onCopyFormula = {
                    clipboard.setText(AnnotatedString(entry.fullEquation))
                    onShowToast("Copied: ${entry.fullEquation}")
                },
                onCopyAnswer = {
                    clipboard.setText(AnnotatedString(entry.answerText))
                    onShowToast("Copied answer: ${entry.answerText}")
                },
            )
        }

        if (showAchievementsDialog) {
            CubeAchievementsDialog(
                achievements = uiState.profile.buildAchievements(),
                xp = uiState.profile.totalXp,
                level = uiState.profile.playerLevel,
                streak = uiState.profile.quizStreak,
                onDismiss = { showAchievementsDialog = false },
            )
        }

        if (showHistoryDialog) {
            CubeHistoryDialog(
                history = uiState.profile.history,
                onDismiss = { showHistoryDialog = false },
            )
        }

        // Toast Banner
        if (toast != null) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 18.dp, start = 18.dp, end = 18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CubePalette.GlassElevated,
                    border = BorderStroke(1.2.dp, CubePalette.NeonCyan),
                    shadowElevation = 8.dp,
                ) {
                    Text(
                        text = toast,
                        style = MaterialTheme.typography.labelLarge,
                        color = CubePalette.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CubeTopHeader(
    uiState: CubeMasterUiState,
    onBack: () -> Unit,
    onClaimDailyLogin: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("cube_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = CubePalette.TextPrimary,
                )
            }
            Column {
                Text(
                    text = "CUBE MASTER",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = CubePalette.TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = "Lv.${uiState.profile.playerLevel} • ${uiState.profile.totalXp} XP • ${uiState.profile.learnedPercent}/100",
                    style = MaterialTheme.typography.labelSmall,
                    color = CubePalette.NeonCyan,
                    maxLines = 1,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (uiState.canClaimDailyLogin) {
                IconButton(
                    onClick = onClaimDailyLogin,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("cube_daily_gift_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Claim Daily Login Reward",
                        tint = CubePalette.NeonGold,
                    )
                }
            }
            IconButton(
                onClick = onOpenAchievements,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("cube_achievements_btn"),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Achievements",
                    tint = CubePalette.NeonPurple,
                )
            }
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("cube_history_btn"),
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = "Quiz History",
                    tint = CubePalette.NeonCyan,
                )
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("cube_mute_btn"),
            ) {
                Icon(
                    imageVector = if (uiState.settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (uiState.settings.soundEnabled) "Mute Sound" else "Enable Sound",
                    tint = if (uiState.settings.soundEnabled) CubePalette.NeonGreen else CubePalette.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun CubeModeTabRow(
    activeMode: CubeAppMode,
    onSelectMode: (CubeAppMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CubePalette.GlassCard)
            .border(1.dp, CubePalette.BorderSubtle, RoundedCornerShape(16.dp))
            .padding(4.dp),
    ) {
        CubeAppMode.entries.forEach { mode ->
            val selected = mode == activeMode
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(CubePalette.NeonBlue, CubePalette.NeonPurple))
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        },
                    )
                    .clickable { onSelectMode(mode) }
                    .testTag("cube_tab_${mode.name.lowercase()}"),
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    color = if (selected) Color.White else CubePalette.TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CubeLearnModeView(
    uiState: CubeMasterUiState,
    onSelectFilter: (CubeLearnFilter) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onContinueLearning: () -> Unit,
    onStartDailyQuiz: () -> Unit,
    onClaimDailyLogin: () -> Unit,
) {
    val filtered = remember(uiState.learnFilter, uiState.searchQuery, uiState.profile.favoriteNumbers) {
        val base = when (uiState.learnFilter) {
            CubeLearnFilter.ALL -> CubeCatalog.allEntries
            CubeLearnFilter.BEGINNER -> CubeCatalog.allEntries.filter { it.tier == CubeLevelTier.BEGINNER }
            CubeLearnFilter.EASY -> CubeCatalog.allEntries.filter { it.tier == CubeLevelTier.EASY }
            CubeLearnFilter.MEDIUM -> CubeCatalog.allEntries.filter { it.tier == CubeLevelTier.MEDIUM }
            CubeLearnFilter.HARD -> CubeCatalog.allEntries.filter { it.tier == CubeLevelTier.HARD }
            CubeLearnFilter.EXPERT -> CubeCatalog.allEntries.filter { it.tier == CubeLevelTier.EXPERT }
            CubeLearnFilter.FAVORITES -> CubeCatalog.allEntries.filter { it.number in uiState.profile.favoriteNumbers }
        }
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) base
        else base.filter {
            it.number.toString().contains(q) ||
                it.cube.toString().contains(q) ||
                it.formattedCube.contains(q, ignoreCase = true)
        }
    }
    val rows = remember(filtered) { filtered.chunked(4) }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Mastery + Daily Quiz + Continue Card
        item(key = "cube_learn_hero") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CubePalette.GlassCard,
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(CubePalette.NeonCyan, CubePalette.NeonPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Master Cubes 1³ to 100³",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = CubePalette.TextPrimary,
                            )
                            Text(
                                text = "Learned ${uiState.profile.learnedPercent}/100 • Best Score ${uiState.profile.bestScore} • Streak ${uiState.profile.quizStreak}🔥",
                                style = MaterialTheme.typography.bodySmall,
                                color = CubePalette.TextSecondary,
                            )
                        }
                        if (uiState.canClaimDailyLogin) {
                            Surface(
                                onClick = onClaimDailyLogin,
                                shape = RoundedCornerShape(10.dp),
                                color = CubePalette.NeonGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, CubePalette.NeonGold),
                            ) {
                                Text(
                                    text = "🎁 +XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CubePalette.NeonGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (uiState.profile.learnedPercent / 100f).coerceIn(0f, 1f) },
                        color = CubePalette.NeonCyan,
                        trackColor = CubePalette.TrackBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onContinueLearning,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("cube_continue_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Learn ${uiState.profile.nextRecommendedNumber}³",
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onStartDailyQuiz,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, CubePalette.NeonGold),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("cube_daily_quiz_btn"),
                        ) {
                            Text(
                                text = if (uiState.isDailyQuizCompletedToday) "✓ Daily Done" else "⚡ Daily Quiz",
                                color = CubePalette.NeonGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item(key = "cube_search_bar") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CubePalette.GlassCard)
                    .border(1.dp, CubePalette.BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search cubes", tint = CubePalette.NeonCyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.searchQuery.isEmpty()) {
                        Text(
                            text = "Search number (1–100) or cube answer (e.g. 3375)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CubePalette.TextSecondary.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onUpdateSearch,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = CubePalette.TextPrimary),
                        cursorBrush = SolidColor(CubePalette.NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cube_search_input"),
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = CubePalette.TextSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onUpdateSearch("") },
                    )
                }
            }
        }

        // Filter Chips
        item(key = "cube_filter_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
            ) {
                items(CubeLearnFilter.entries, key = { it.name }) { filter ->
                    val active = uiState.learnFilter == filter
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) CubePalette.NeonPurple.copy(alpha = 0.28f) else CubePalette.GlassCard,
                        border = BorderStroke(
                            1.dp,
                            if (active) CubePalette.NeonCyan else CubePalette.BorderSubtle,
                        ),
                        modifier = Modifier.testTag("cube_filter_${filter.name.lowercase()}"),
                    ) {
                        Text(
                            text = if (filter == CubeLearnFilter.FAVORITES) "❤️ ${filter.label} (${uiState.profile.favoriteNumbers.size})" else filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) CubePalette.TextPrimary else CubePalette.TextSecondary,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        if (rows.isEmpty()) {
            item(key = "cube_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CubePalette.GlassCard,
                    border = BorderStroke(1.dp, CubePalette.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("🧊", fontSize = 32.sp)
                        Text(
                            text = if (uiState.learnFilter == CubeLearnFilter.FAVORITES) "No favorite cubes yet" else "No matching cubes found",
                            style = MaterialTheme.typography.titleSmall,
                            color = CubePalette.TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Tap any number card to view its full formula, copy it, or save it as a favorite.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CubePalette.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(rows.size, key = { "cube_row_${rows[it].first().number}" }) { rowIndex ->
                val row = rows[rowIndex]
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                ) {
                    row.forEach { entry ->
                        CubeGridCard(
                            entry = entry,
                            isFavorite = entry.number in uiState.profile.favoriteNumbers,
                            isLearned = entry.number in uiState.profile.learnedNumbers,
                            onClick = { onOpenDetail(entry.number) },
                            onToggleFav = { onToggleFavorite(entry.number) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(4 - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CubeGridCard(
    entry: CubeEntry,
    isFavorite: Boolean,
    isLearned: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CubePalette.GlassCard,
        border = BorderStroke(
            width = if (isLearned) 1.3.dp else 1.dp,
            color = if (isLearned) entry.tier.accentColor.copy(alpha = 0.85f) else CubePalette.BorderSubtle,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 82.dp)
            .testTag("cube_card_${entry.number}"),
    ) {
        Box(modifier = Modifier.padding(6.dp)) {
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = CubePalette.NeonRed,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(13.dp)
                        .clickable(onClick = onToggleFav),
                )
            }
            if (isLearned) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Learned",
                    tint = CubePalette.NeonGreen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(13.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 2.dp),
            ) {
                Text(
                    text = "${entry.number}³",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = entry.tier.accentColor,
                    maxLines = 1,
                )
                Text(
                    text = entry.answerText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (entry.cube >= 100_000L) 10.sp else 11.sp,
                    ),
                    color = CubePalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.number}×${entry.number}×${entry.number}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = CubePalette.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CubeNumberDetailDialog(
    entry: CubeEntry,
    isFavorite: Boolean,
    isLearned: Boolean,
    onDismiss: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onCopyFormula: () -> Unit,
    onCopyAnswer: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CubePalette.GlassElevated,
            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(CubePalette.NeonCyan, CubePalette.NeonPurple))),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = entry.tier.accentColor.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "${entry.tier.title} (${entry.tier.rangeLabel})",
                            style = MaterialTheme.typography.labelSmall,
                            color = entry.tier.accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("cube_detail_fav_btn"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle Favorite",
                                tint = if (isFavorite) CubePalette.NeonRed else CubePalette.TextSecondary,
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("cube_detail_close_btn"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = CubePalette.TextPrimary)
                        }
                    }
                }

                // Core Mathematical Display
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CubePalette.BgTop.copy(alpha = 0.72f))
                        .border(1.dp, entry.tier.accentColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        text = "Number: ${entry.number}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CubePalette.TextSecondary,
                    )
                    Text(
                        text = "${entry.number}³ = ${entry.multiplicationText}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CubePalette.NeonCyan,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = entry.formattedCube,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CubePalette.NeonGold,
                        textAlign = TextAlign.Center,
                    )
                }

                // Step-by-step calculation box
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CubePalette.TrackBg.copy(alpha = 0.65f))
                        .padding(12.dp),
                ) {
                    Text(
                        text = "Step-by-Step Calculation",
                        style = MaterialTheme.typography.labelMedium,
                        color = CubePalette.NeonPurple,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = entry.buildStepByStepSolution(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CubePalette.TextPrimary,
                    )
                }

                // Copy Formula & Copy Answer
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCopyFormula,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CubePalette.NeonCyan),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("cube_copy_formula_btn"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CubePalette.NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy Formula", color = CubePalette.NeonCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onCopyAnswer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CubePalette.NeonGold),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("cube_copy_answer_btn"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CubePalette.NeonGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy Answer", color = CubePalette.NeonGold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                // Learned toggle
                Surface(
                    onClick = onToggleLearned,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLearned) CubePalette.NeonGreen.copy(alpha = 0.2f) else CubePalette.TrackBg,
                    border = BorderStroke(1.dp, if (isLearned) CubePalette.NeonGreen else CubePalette.BorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isLearned) CubePalette.NeonGreen else CubePalette.TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isLearned) "Marked as Learned" else "Mark as Learned",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLearned) CubePalette.NeonGreen else CubePalette.TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Previous / Next Navigation
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onPrevious,
                        enabled = entry.number > 1,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CubePalette.TrackBg),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("cube_detail_prev_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Previous", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onNext,
                        enabled = entry.number < 100,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CubePalette.NeonBlue),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("cube_detail_next_btn"),
                    ) {
                        Text("Next", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CubeAchievementsDialog(
    achievements: List<CubeAchievement>,
    xp: Int,
    level: Int,
    streak: Int,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CubePalette.GlassElevated,
            border = BorderStroke(1.3.dp, CubePalette.NeonPurple),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text("🏅 Achievement Badges", style = MaterialTheme.typography.titleMedium, color = CubePalette.NeonGold, fontWeight = FontWeight.ExtraBold)
                        Text("Level $level • $xp XP • Quiz Streak $streak🔥", style = MaterialTheme.typography.labelSmall, color = CubePalette.TextSecondary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = CubePalette.TextPrimary)
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp),
                ) {
                    items(achievements, key = { it.id }) { ach ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (ach.isUnlocked) CubePalette.NeonGreen.copy(alpha = 0.14f) else CubePalette.TrackBg)
                                .border(
                                    1.dp,
                                    if (ach.isUnlocked) CubePalette.NeonGreen else CubePalette.BorderSubtle,
                                    RoundedCornerShape(14.dp),
                                )
                                .padding(10.dp),
                        ) {
                            Text(ach.emoji, fontSize = 24.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall, color = CubePalette.TextPrimary, fontWeight = FontWeight.Bold)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = CubePalette.TextSecondary)
                            }
                            Text(
                                text = if (ach.isUnlocked) "✓" else "${ach.current}/${ach.target}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ach.isUnlocked) CubePalette.NeonGreen else CubePalette.NeonCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CubeHistoryDialog(
    history: List<CubeQuizHistoryItem>,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CubePalette.GlassElevated,
            border = BorderStroke(1.3.dp, CubePalette.NeonCyan),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("📜 Quiz & Exam History", style = MaterialTheme.typography.titleMedium, color = CubePalette.NeonCyan, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = CubePalette.TextPrimary)
                    }
                }
                if (history.isEmpty()) {
                    Text(
                        text = "Complete your first Cube Quiz or Exam Test to record your history here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CubePalette.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(340.dp),
                    ) {
                        items(history, key = { it.id }) { item ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CubePalette.TrackBg)
                                    .padding(10.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.labelLarge, color = CubePalette.TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(item.dateLabel, style = MaterialTheme.typography.labelSmall, color = CubePalette.TextSecondary)
                                }
                                Text(
                                    text = "Score: ${item.score} • ${item.correctCount}/${item.totalQuestions} (${item.accuracyPercent}%) • ${item.timeTakenSec}s • +${item.xpEarned} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CubePalette.NeonGold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
