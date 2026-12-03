package com.example.scienceclass9.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.scienceclass9.ScienceClass9ViewModel
import com.example.scienceclass9.model.Sci9ReaderSection
import com.example.scienceclass9.model.Sci9Tab

@Composable
fun ScienceClass9BookScreen(
    initialTab: Sci9Tab = Sci9Tab.BOOK,
    onBackToHub: () -> Unit,
    viewModel: ScienceClass9ViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = remember(state.progress.isDarkMode) { sci9Palette(state.progress.isDarkMode) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialTab) {
        viewModel.selectTab(initialTab)
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseOnBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Active Timed Quiz or Result renders full-screen
    val activeQuiz = state.activeQuiz
    if (activeQuiz != null) {
        if (activeQuiz.isFinished) {
            Sci9QuizResultScreen(
                session = activeQuiz,
                palette = palette,
                onRetryWrong = viewModel::retryWrongFromLastQuiz,
                onDone = viewModel::exitQuiz,
            )
        } else {
            Sci9QuizPlayScreen(
                session = activeQuiz,
                bookmarkedQuestionIds = state.progress.bookmarkedQuestionIds,
                palette = palette,
                onSelectOption = viewModel::selectQuizOption,
                onNext = viewModel::nextQuizQuestion,
                onTogglePause = viewModel::toggleQuizPause,
                onToggleBookmark = viewModel::toggleQuestionBookmark,
                onExit = viewModel::exitQuiz,
            )
        }
        return
    }

    // Hierarchical Back navigation: Chapter Reader -> Book Tab -> Game Zone Hub
    BackHandler {
        when {
            state.openedChapterId != null -> viewModel.closeChapter()
            state.activeTab != Sci9Tab.BOOK -> viewModel.selectTab(Sci9Tab.BOOK)
            else -> onBackToHub()
        }
    }

    val openedChapter = state.openedChapter

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = palette.navBarBg,
                    border = BorderStroke(0.8.dp, palette.cardBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        IconButton(
                            onClick = {
                                if (openedChapter != null) viewModel.closeChapter() else onBackToHub()
                            },
                            modifier = Modifier
                                .defaultMinSize(48.dp, 48.dp)
                                .testTag("sci9_top_back_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस जाएँ",
                                tint = palette.textPrimary,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = openedChapter?.title ?: "Science – Class 9",
                                color = palette.textPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = openedChapter?.let {
                                    "${it.subject.titleHindi} • ${it.englishTitle}"
                                } ?: "NCERT कक्षा 9 संपूर्ण डिजिटल पुस्तक",
                                color = palette.accentPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (openedChapter != null) {
                            val isBm = openedChapter.id in state.progress.bookmarkedChapterIds
                            IconButton(
                                onClick = { viewModel.toggleChapterBookmark(openedChapter.id) },
                                modifier = Modifier
                                    .defaultMinSize(48.dp, 48.dp)
                                    .testTag("sci9_reader_bookmark_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isBm) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "अध्याय बुकमार्क",
                                    tint = if (isBm) palette.warning else palette.textSecondary,
                                )
                            }
                        }

                        IconButton(
                            onClick = viewModel::toggleDarkMode,
                            modifier = Modifier
                                .defaultMinSize(48.dp, 48.dp)
                                .testTag("sci9_theme_toggle_btn"),
                        ) {
                            Icon(
                                imageVector = if (state.progress.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "डार्क या लाइट मोड बदलें",
                                tint = palette.warning,
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (openedChapter == null) {
                    Sci9BottomNavigationBar(
                        activeTab = state.activeTab,
                        palette = palette,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when {
                    state.isLoading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            CircularProgressIndicator(color = palette.accentPrimary)
                            Text(
                                text = "NCERT कक्षा 9 विज्ञान पुस्तक लोड हो रही है...",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }

                    state.loadError != null -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                        ) {
                            Text(
                                text = state.loadError ?: "त्रुटि",
                                color = palette.error,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    openedChapter != null -> {
                        Sci9ChapterReaderScreen(
                            chapter = openedChapter,
                            checklist = state.checklistsByChapter[openedChapter.id],
                            activeSection = state.activeReaderSection,
                            hideDiagramLabels = state.hideDiagramLabelsForPractice,
                            isChapterCompleted = openedChapter.id in state.progress.completedChapterIds,
                            bookmarkedQuestionIds = state.progress.bookmarkedQuestionIds,
                            palette = palette,
                            onSelectSection = viewModel::selectReaderSection,
                            onToggleHideLabels = viewModel::toggleDiagramLabelPractice,
                            onToggleChapterCompleted = { viewModel.toggleChapterCompleted(openedChapter.id) },
                            onToggleQuestionBookmark = viewModel::toggleQuestionBookmark,
                            onStartChapterQuiz = { viewModel.startChapterQuiz(openedChapter.id) },
                        )
                    }

                    else -> {
                        when (state.activeTab) {
                            Sci9Tab.BOOK -> Sci9BookLibraryTab(
                                state = state,
                                palette = palette,
                                onSelectSubjectFilter = viewModel::selectSubjectFilter,
                                onToggleArchived = viewModel::toggleArchivedVisibility,
                                onOpenChapter = { chId -> viewModel.openChapter(chId) },
                                onStartChapterQuiz = viewModel::startChapterQuiz,
                                onToggleBookmark = viewModel::toggleChapterBookmark,
                            )

                            Sci9Tab.QUIZ -> Sci9QuizHubTab(
                                state = state,
                                palette = palette,
                                onStartFullBookTest = { viewModel.startSubjectQuiz(null) },
                                onStartSubjectTest = { subj -> viewModel.startSubjectQuiz(subj) },
                                onStartAssertionReason = viewModel::startAssertionReasonDrill,
                                onStartWrongRetry = viewModel::startWrongQuestionsQuiz,
                                onStartChapterQuiz = viewModel::startChapterQuiz,
                            )

                            Sci9Tab.REVISION -> Sci9RevisionTab(
                                state = state,
                                palette = palette,
                                onSelectChapter = viewModel::selectRevisionChapter,
                                onOpenFullChapter = { chId -> viewModel.openChapter(chId) },
                            )

                            Sci9Tab.SEARCH -> Sci9SearchTab(
                                state = state,
                                palette = palette,
                                onUpdateQuery = viewModel::updateSearchQuery,
                                onOpenHit = { hit -> viewModel.openChapter(hit.chapterId, hit.targetSection) },
                            )

                            Sci9Tab.REPORT -> Sci9CompletionReportTab(
                                state = state,
                                palette = palette,
                                onOpenChapterChecklist = { chId ->
                                    viewModel.openChapter(chId, Sci9ReaderSection.SUMMARY_CHECK)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Sci9BottomNavigationBar(
    activeTab: Sci9Tab,
    palette: Sci9Palette,
    onSelectTab: (Sci9Tab) -> Unit,
) {
    Surface(
        color = palette.navBarBg,
        border = BorderStroke(0.8.dp, palette.cardBorder.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            Sci9Tab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon: ImageVector = when (tab) {
                    Sci9Tab.BOOK -> Icons.Filled.MenuBook
                    Sci9Tab.QUIZ -> Icons.Filled.Quiz
                    Sci9Tab.REVISION -> Icons.Filled.AutoStories
                    Sci9Tab.SEARCH -> Icons.Filled.Search
                    Sci9Tab.REPORT -> Icons.Filled.Assessment
                }
                val tint = if (selected) palette.accentPrimary else palette.textSecondary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) palette.accentPrimary.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 5.dp)
                        .testTag("sci9_nav_${tab.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.labelHindi,
                        tint = tint,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = tab.labelHindi,
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
