package com.example.periodictable.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.periodictable.model.ChemQuizDifficulty
import com.example.periodictable.model.ChemQuizSession
import com.example.periodictable.model.ChemQuizTopic
import com.example.periodictable.model.ElementCategory
import com.example.periodictable.model.PeriodicLanguage
import com.example.periodictable.model.PeriodicMasterTab
import com.example.periodictable.model.PeriodicPropertyFilter
import com.example.periodictable.model.PeriodicTableUiState
import kotlinx.coroutines.delay

@Composable
fun PeriodicTableMasterScreen(
    uiState: PeriodicTableUiState,
    onBackToHub: () -> Unit,
    onSelectTab: (PeriodicMasterTab) -> Unit,
    onSelectCategory: (ElementCategory?) -> Unit,
    onSelectPropertyFilter: (PeriodicPropertyFilter) -> Unit,
    onUpdateSearch: (String) -> Unit,
    onToggleGridOrList: () -> Unit,
    onAdjustZoom: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onSelectSpotlight: (Int) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onCloseDetail: () -> Unit,
    onStepDetail: (Int) -> Unit,
    onCompareElement: (Int) -> Unit,
    onSetCompareElements: (Int, Int) -> Unit,
    onSwapCompare: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleRevised: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onCycleLanguage: () -> Unit,
    onFlipRevisionCard: () -> Unit,
    onStepRevisionCard: (Int, Int) -> Unit,
    onToggleRevisionFavorites: () -> Unit,
    onSelectQuizDifficulty: (ChemQuizDifficulty) -> Unit,
    onSelectQuizTopic: (ChemQuizTopic) -> Unit,
    onStartQuiz: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onSelectQuizOption: (Int) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onToggleQuizPause: () -> Unit,
    onToggleWrongReview: () -> Unit,
    onRetryQuiz: () -> Unit,
    onExitQuiz: () -> Unit,
    onClearToast: () -> Unit,
) {
    val colors = periodicColors(uiState.progress.isDarkMode)
    val lang = uiState.progress.language

    // 1. Active Quiz or Result Fullscreen Mode
    val activeQuiz = uiState.activeQuiz
    if (activeQuiz != null) {
        if (activeQuiz.isFinished) {
            PeriodicQuizResultScreen(
                session = activeQuiz,
                lang = lang,
                colors = colors,
                onToggleWrongReview = onToggleWrongReview,
                onRetry = onRetryQuiz,
                onExit = onExitQuiz,
            )
        } else {
            PeriodicQuizPlayScreen(
                session = activeQuiz,
                lang = lang,
                colors = colors,
                onSelectOption = onSelectQuizOption,
                onNext = onNextQuizQuestion,
                onTogglePause = onToggleQuizPause,
                onExit = onExitQuiz,
            )
        }
        return
    }

    // 2. Fullscreen Element 23-Point Detail Page
    val detailEl = uiState.detailElement
    if (detailEl != null) {
        PeriodicElementDetailScreen(
            element = detailEl,
            lang = lang,
            isFavorite = detailEl.atomicNumber in uiState.progress.favoriteElements,
            isRevised = detailEl.atomicNumber in uiState.progress.revisedElements,
            colors = colors,
            onBack = onCloseDetail,
            onStepElement = onStepDetail,
            onToggleFavorite = { onToggleFavorite(detailEl.atomicNumber) },
            onToggleRevised = { onToggleRevised(detailEl.atomicNumber) },
            onCycleLanguage = onCycleLanguage,
            onCompareWithAnother = { onCompareElement(detailEl.atomicNumber) },
        )
        return
    }

    // 3. Main 4-Tab Periodic Table Master Dashboard
    BackHandler(onBack = onBackToHub)

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2000L)
            onClearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface.copy(alpha = 0.92f))
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier.testTag("pt_back_to_hub"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Game Zone",
                            tint = colors.textPrimary,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PERIODIC TABLE MASTER",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = colors.accentCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (lang == PeriodicLanguage.HINDI) "सभी 118 रासायनिक तत्व • हिंदी + English" else "All 118 Elements • Offline Bilingual Lab",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                    }

                    // Bilingual EN / हिंदी / Both Toggle Pill
                    Surface(
                        onClick = onCycleLanguage,
                        shape = RoundedCornerShape(10.dp),
                        color = colors.chipBg,
                        border = BorderStroke(1.dp, colors.accentCyan.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("pt_lang_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = "Language", tint = colors.accentCyan, modifier = Modifier.size(15.dp))
                            Text(
                                text = lang.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.textPrimary,
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("pt_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (uiState.progress.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle Dark/Light Mode",
                            tint = colors.accentGold,
                        )
                    }
                }
            },
            bottomBar = {
                PeriodicBottomNavBar(
                    activeTab = uiState.activeTab,
                    lang = lang,
                    colors = colors,
                    onSelectTab = onSelectTab,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!uiState.isLoaded) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = colors.accentCyan)
                            Text("Loading 118 Chemical Elements...", color = colors.textSecondary)
                        }
                    }
                } else {
                    when (uiState.activeTab) {
                        PeriodicMasterTab.TABLE -> PeriodicTableExplorerTab(
                            uiState = uiState,
                            colors = colors,
                            onUpdateSearch = onUpdateSearch,
                            onSelectCategory = onSelectCategory,
                            onSelectPropertyFilter = onSelectPropertyFilter,
                            onToggleGridOrList = onToggleGridOrList,
                            onAdjustZoom = onAdjustZoom,
                            onResetZoom = onResetZoom,
                            onSelectSpotlight = onSelectSpotlight,
                            onOpenDetail = onOpenDetail,
                            onToggleFavorite = onToggleFavorite,
                            onCompareElement = onCompareElement,
                        )

                        PeriodicMasterTab.COMPARE -> PeriodicCompareTab(
                            uiState = uiState,
                            colors = colors,
                            onSetCompareElements = onSetCompareElements,
                            onSwapCompare = onSwapCompare,
                            onOpenDetail = onOpenDetail,
                        )

                        PeriodicMasterTab.REVISION -> PeriodicRevisionAndExamTab(
                            uiState = uiState,
                            colors = colors,
                            onFlipCard = onFlipRevisionCard,
                            onStepCard = onStepRevisionCard,
                            onToggleFavoritesOnly = onToggleRevisionFavorites,
                            onToggleRevised = onToggleRevised,
                            onOpenDetail = onOpenDetail,
                        )

                        PeriodicMasterTab.QUIZ -> PeriodicQuizSetupTab(
                            uiState = uiState,
                            colors = colors,
                            onSelectDifficulty = onSelectQuizDifficulty,
                            onSelectTopic = onSelectQuizTopic,
                            onStartQuiz = onStartQuiz,
                            onStartDaily = onStartDailyChallenge,
                        )
                    }
                }
            }
        }

        // Toast Feedback Banner
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 60.dp),
        ) {
            uiState.toastMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.2.dp, colors.accentCyan),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodicBottomNavBar(
    activeTab: PeriodicMasterTab,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onSelectTab: (PeriodicMasterTab) -> Unit,
) {
    Surface(
        color = colors.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, colors.borderSubtle.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            PeriodicMasterTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon: ImageVector = when (tab) {
                    PeriodicMasterTab.TABLE -> Icons.Filled.GridOn
                    PeriodicMasterTab.COMPARE -> Icons.Filled.CompareArrows
                    PeriodicMasterTab.REVISION -> Icons.Filled.School
                    PeriodicMasterTab.QUIZ -> Icons.Filled.Quiz
                }
                val tint = if (selected) colors.accentCyan else colors.textSecondary
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.accentCyan.copy(alpha = 0.16f) else Color.Transparent)
                        .border(if (selected) 1.dp else 0.dp, if (selected) colors.accentCyan.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag("pt_tab_${tab.name.lowercase()}"),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(icon, contentDescription = tab.labelEn, tint = tint, modifier = Modifier.size(21.dp))
                        Text(
                            text = if (lang == PeriodicLanguage.HINDI) tab.labelHi else tab.labelEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            ),
                            color = tint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodicQuizSetupTab(
    uiState: PeriodicTableUiState,
    colors: PeriodicThemeColors,
    onSelectDifficulty: (ChemQuizDifficulty) -> Unit,
    onSelectTopic: (ChemQuizTopic) -> Unit,
    onStartQuiz: () -> Unit,
    onStartDaily: () -> Unit,
) {
    val lang = uiState.progress.language
    val p = uiState.progress

    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Daily Chemistry Challenge Banner
        item(key = "quiz_daily") {
            Surface(
                onClick = onStartDaily,
                shape = RoundedCornerShape(20.dp),
                color = colors.glassCard,
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(colors.accentGold, colors.accentPurple))),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pt_quiz_daily_btn"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.accentGold.copy(alpha = 0.2f)),
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.accentGold, modifier = Modifier.size(30.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == PeriodicLanguage.HINDI) "दैनिक रसायन चुनौती (15 प्रश्न)" else "Daily Chemistry Challenge (15Q)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.accentGold,
                        )
                        Text(
                            text = if (uiState.isDailyCompletedToday) {
                                "Completed Today! Best: ${p.dailyChallengeBestScore} pts • Play Again"
                            } else {
                                "15s timer per question • Fresh mixed SSC chemistry set today!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Start Daily Challenge", tint = colors.accentGold, modifier = Modifier.size(28.dp))
                }
            }
        }

        // 2. Quiz Performance Summary
        item(key = "quiz_stats") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuizStatBox("Best Score", "${p.quizBestScore}", colors.accentCyan, colors, Modifier.weight(1f))
                QuizStatBox("Best Accuracy", "${p.quizBestAccuracy}%", colors.accentGreen, colors, Modifier.weight(1f))
                QuizStatBox("Quizzes", "${p.quizzesCompleted}", colors.accentPurple, colors, Modifier.weight(1f))
            }
        }

        // 3. Difficulty Selector (Easy / Moderate / Hard)
        item(key = "quiz_difficulty") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) "कठिनाई स्तर चुनें" else "Select Difficulty Level",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary,
                )
                ChemQuizDifficulty.entries.forEach { diff ->
                    val selected = diff == uiState.selectedQuizDifficulty
                    Surface(
                        onClick = { onSelectDifficulty(diff) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) diff.accent.copy(alpha = 0.2f) else colors.glassCard,
                        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) diff.accent else colors.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pt_quiz_diff_${diff.name.lowercase()}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${diff.labelEn} (${diff.labelHi}) • ${diff.questionCount} Questions • 15s Timer",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) diff.accent else colors.textPrimary,
                                )
                                Text(diff.subtitleEn, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            if (selected) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = diff.accent)
                            }
                        }
                    }
                }
            }
        }

        // 4. Question Type / Topic Selector
        item(key = "quiz_topics") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) "प्रश्न का प्रकार चुनें" else "Select Question Category",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChemQuizTopic.entries.forEach { topic ->
                        val selected = topic == uiState.selectedQuizTopic
                        Surface(
                            onClick = { onSelectTopic(topic) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.accentCyan.copy(alpha = 0.22f) else colors.chipBg,
                            border = BorderStroke(1.dp, if (selected) colors.accentCyan else colors.borderSubtle),
                            modifier = Modifier.testTag("pt_quiz_topic_${topic.name.lowercase()}"),
                        ) {
                            Text(
                                text = if (lang == PeriodicLanguage.HINDI) topic.labelHi else topic.labelEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium),
                                color = if (selected) colors.accentCyan else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        // 5. Start Chemistry Quiz CTA
        item(key = "quiz_start_cta") {
            Button(
                onClick = onStartQuiz,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentGreen,
                    contentColor = Color(0xFF03210F),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("pt_start_quiz_btn"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == PeriodicLanguage.HINDI) {
                        "केमिस्ट्री क्विज़ शुरू करें (${uiState.selectedQuizDifficulty.questionCount} प्रश्न)"
                    } else {
                        "START CHEMISTRY QUIZ (${uiState.selectedQuizDifficulty.questionCount} QUESTIONS)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}

@Composable
private fun QuizStatBox(
    label: String,
    value: String,
    accent: Color,
    colors: PeriodicThemeColors,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.glassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        }
    }
}

@Composable
private fun PeriodicQuizPlayScreen(
    session: ChemQuizSession,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onTogglePause: () -> Unit,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onTogglePause)
    val q = session.currentQuestion ?: return
    val timerColor = when {
        session.remainingSeconds <= 4 -> colors.accentRed
        session.remainingSeconds <= 8 -> colors.accentGold
        else -> colors.accentCyan
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface.copy(alpha = 0.92f))
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    IconButton(onClick = onExit, modifier = Modifier.testTag("pt_quiz_exit")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Quiz", tint = colors.textPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == PeriodicLanguage.HINDI) session.titleHi else session.titleEn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = "Q ${session.currentIndex + 1} / ${session.questions.size} • Score ${session.scorePoints}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accentCyan,
                        )
                    }
                    IconButton(onClick = onTogglePause, modifier = Modifier.testTag("pt_quiz_pause")) {
                        Icon(
                            imageVector = if (session.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = "Pause",
                            tint = colors.accentGold,
                        )
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = innerPadding.calculateTopPadding() + 10.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                // 15-Second Countdown Timer Bar
                item(key = "q_timer") {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MiniBadge(q.topic.labelEn, colors.accentPurple)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${session.remainingSeconds}s",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = timerColor,
                                )
                            }
                        }
                        val frac = (session.remainingSeconds.toFloat() / session.secondsPerQuestion.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.chipBg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(timerColor),
                            )
                        }
                    }
                }

                // Bilingual Question Card
                item(key = "q_prompt") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.glassCard,
                        border = BorderStroke(1.3.dp, colors.accentCyan.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            if (lang != PeriodicLanguage.HINDI) {
                                Text(
                                    text = q.promptEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 24.sp),
                                    color = colors.textPrimary,
                                )
                            }
                            if (lang != PeriodicLanguage.ENGLISH) {
                                Text(
                                    text = q.promptHi,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
                                    color = if (lang == PeriodicLanguage.HINDI) colors.textPrimary else colors.accentCyan,
                                )
                            }
                        }
                    }
                }

                // 4 Options (A, B, C, D)
                val letters = listOf("A", "B", "C", "D")
                itemsIndexed(q.options, key = { idx, _ -> "opt_${q.id}_$idx" }) { idx, optionText ->
                    val isSelected = session.selectedOptionIndex == idx
                    val isCorrectOpt = idx == q.correctIndex
                    val borderColor = when {
                        !session.isAnswered -> colors.borderSubtle
                        isCorrectOpt -> colors.accentGreen
                        isSelected && !isCorrectOpt -> colors.accentRed
                        else -> colors.borderSubtle.copy(alpha = 0.4f)
                    }
                    val bgColor = when {
                        !session.isAnswered -> colors.glassCard
                        isCorrectOpt -> colors.accentGreen.copy(alpha = 0.2f)
                        isSelected && !isCorrectOpt -> colors.accentRed.copy(alpha = 0.2f)
                        else -> colors.glassCard.copy(alpha = 0.6f)
                    }

                    Surface(
                        onClick = { onSelectOption(idx) },
                        enabled = !session.isAnswered && !session.isPaused,
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(if (session.isAnswered && (isCorrectOpt || isSelected)) 1.8.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp)
                            .testTag("pt_quiz_opt_$idx"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(borderColor.copy(alpha = 0.25f)),
                            ) {
                                Text(letters[idx], fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (session.isAnswered && isCorrectOpt) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = colors.accentGreen)
                            } else if (session.isAnswered && isSelected && !isCorrectOpt) {
                                Icon(Icons.Filled.Cancel, contentDescription = "Incorrect", tint = colors.accentRed)
                            }
                        }
                    }
                }

                // Post-Answer Feedback + Bilingual Explanation + Next Button
                if (session.isAnswered) {
                    item(key = "q_feedback") {
                        val wasCorrect = session.selectedOptionIndex == q.correctIndex
                        val bannerAccent = if (wasCorrect) colors.accentGreen else colors.accentRed
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bannerAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.2.dp, bannerAccent),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Text(
                                    text = when {
                                        wasCorrect -> "✓ Correct! (+10 pts)"
                                        session.isTimedOut -> "⏱ Time Up! Correct: ${q.options[q.correctIndex]}"
                                        else -> "✗ Incorrect • Correct: ${q.options[q.correctIndex]}"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = bannerAccent,
                                )
                                if (lang != PeriodicLanguage.HINDI) {
                                    Text(q.explanationEn, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                                }
                                if (lang != PeriodicLanguage.ENGLISH) {
                                    Text(q.explanationHi, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                }
                            }
                        }
                    }

                    item(key = "q_next_btn") {
                        Button(
                            onClick = onNext,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentCyan, contentColor = Color(0xFF031524)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("pt_quiz_next"),
                        ) {
                            Text(
                                text = if (session.currentIndex + 1 >= session.questions.size) "VIEW RESULTS" else "NEXT QUESTION",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }

        // Pause Overlay
        if (session.isPaused) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface,
                    border = BorderStroke(1.5.dp, colors.accentCyan),
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .padding(16.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Text("Quiz Paused", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary, fontWeight = FontWeight.ExtraBold)
                        Button(
                            onClick = onTogglePause,
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Resume Quiz", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Exit to Quiz Hub", color = colors.accentRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodicQuizResultScreen(
    session: ChemQuizSession,
    lang: PeriodicLanguage,
    colors: PeriodicThemeColors,
    onToggleWrongReview: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onExit)
    val wrong = session.wrongRecords

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            item(key = "res_hero") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.glassCard,
                    border = BorderStroke(1.8.dp, Brush.horizontalGradient(listOf(colors.accentGold, colors.accentCyan))),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = colors.accentGold, modifier = Modifier.size(52.dp))
                        Text(
                            text = if (session.percentage >= 80) "Chemistry Champion!" else if (session.percentage >= 50) "Great Effort!" else "Keep Practicing!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.accentGold,
                        )
                        Text(
                            text = "${session.percentage}%",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            QuizStatBox("Score", "${session.scorePoints}", colors.accentCyan, colors, Modifier.weight(1f))
                            QuizStatBox("Correct", "${session.correctCount}/${session.questions.size}", colors.accentGreen, colors, Modifier.weight(1f))
                            QuizStatBox("Wrong", "${wrong.size}", colors.accentRed, colors, Modifier.weight(1f))
                        }
                    }
                }
            }

            if (wrong.isNotEmpty()) {
                item(key = "res_wrong_toggle") {
                    OutlinedButton(
                        onClick = onToggleWrongReview,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, colors.accentRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pt_result_review_wrong"),
                    ) {
                        Text(
                            text = if (session.showWrongReview) "Hide Wrong Answer Review" else "Review Wrong Answers (${wrong.size})",
                            color = colors.accentRed,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                if (session.showWrongReview) {
                    itemsIndexed(wrong, key = { idx, r -> "wrong_${r.question.id}_$idx" }) { idx, rec ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.glassCard,
                            border = BorderStroke(1.dp, colors.accentRed.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Text(
                                    text = "${idx + 1}. ${if (lang == PeriodicLanguage.HINDI) rec.question.promptHi else rec.question.promptEn}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Your answer: ${rec.selectedIndex?.let { rec.question.options.getOrNull(it) } ?: "Timed out"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.accentRed,
                                )
                                Text(
                                    text = "Correct: ${rec.question.options[rec.question.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.accentGreen,
                                )
                                Text(
                                    text = if (lang == PeriodicLanguage.HINDI) rec.question.explanationHi else rec.question.explanationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "res_actions") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accentGreen, contentColor = Color(0xFF03210F)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("pt_result_retry"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Again", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onExit,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("pt_result_back"),
                    ) {
                        Text("Quiz Hub", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
