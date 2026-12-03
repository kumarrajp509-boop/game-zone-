package com.example.scienceclass8.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.scienceclass8.ScienceClass8ViewModel
import com.example.scienceclass8.model.Sci8Question
import com.example.scienceclass8.model.Sci8Subject
import com.example.scienceclass8.model.Sci8Tab
import com.example.scienceclass8.model.Sci8UiState

@Composable
fun ScienceClass8MasterScreen(
    startInDailyChallenge: Boolean = false,
    onBackToHub: () -> Unit,
    viewModel: ScienceClass8ViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = remember(state.progress.isDarkMode) { sci8Palette(state.progress.isDarkMode) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause active quiz timer when app moves to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseOnBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Optional direct launch into Daily Science Challenge from Game Zone Home Card
    LaunchedEffect(startInDailyChallenge, state.isLoading) {
        if (startInDailyChallenge && !state.isLoading && state.activeQuiz == null && state.totalQuestionsCount > 0) {
            viewModel.startDailyChallenge()
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    // Active Quiz or Result takes full screen
    val activeQuiz = state.activeQuiz
    if (activeQuiz != null) {
        if (activeQuiz.isFinished) {
            Sci8ResultScreen(
                session = activeQuiz,
                reviewWrongOnly = state.reviewWrongOnly,
                palette = palette,
                onToggleReviewFilter = viewModel::setReviewWrongOnly,
                onRetryWrong = viewModel::retryWrongFromLastSession,
                onRetrySame = viewModel::retrySameQuiz,
                onDone = viewModel::exitQuiz,
            )
        } else {
            val currentQId = activeQuiz.currentQuestion?.id
            Sci8QuizPlayScreen(
                session = activeQuiz,
                isBookmarked = currentQId != null && currentQId in state.progress.bookmarkedIds,
                palette = palette,
                onSelectOption = viewModel::selectOption,
                onNextQuestion = viewModel::nextQuestion,
                onToggleBookmark = viewModel::toggleBookmark,
                onTogglePause = viewModel::togglePause,
                onExitQuiz = viewModel::exitQuiz,
            )
        }
        return
    }

    // Back handler inside tabs returns to Home tab first, then Game Zone Hub
    BackHandler {
        if (state.activeTab != Sci8Tab.HOME) {
            viewModel.selectTab(Sci8Tab.HOME)
        } else {
            onBackToHub()
        }
    }

    Scaffold(
        containerColor = palette.bgTop,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(
                color = palette.navBarBg,
                border = BorderStroke(0.8.dp, palette.cardBorder.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (state.activeTab != Sci8Tab.HOME) {
                                viewModel.selectTab(Sci8Tab.HOME)
                            } else {
                                onBackToHub()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sci8_back_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "वापस जाएँ",
                            tint = palette.textPrimary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SCIENCE MASTER – CLASS 8",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "कक्षा 8 हिंदी विज्ञान • NCERT 24 अध्याय",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    }
                    IconButton(
                        onClick = viewModel::toggleDarkMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sci8_theme_toggle_btn"),
                    ) {
                        Icon(
                            imageVector = if (state.progress.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (state.progress.isDarkMode) "लाइट मोड चालू करें" else "डार्क मोड चालू करें",
                            tint = palette.accentGold,
                        )
                    }
                }
            }
        },
        bottomBar = {
            Sci8BottomNavBar(
                activeTab = state.activeTab,
                bookmarkCount = state.progress.bookmarkedIds.size,
                palette = palette,
                onSelectTab = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(color = palette.accentPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "कक्षा 8 विज्ञान डेटाबेस लोड हो रहा है...",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "त्रुटि",
                        color = palette.error,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                }

                else -> {
                    when (state.activeTab) {
                        Sci8Tab.HOME -> Sci8HomeTab(
                            state = state,
                            palette = palette,
                            onOpenSubject = { sub -> viewModel.selectSubject(sub, jumpToChapters = true) },
                            onStartDailyChallenge = viewModel::startDailyChallenge,
                            onStartPractice = { viewModel.startPracticeMode() },
                            onStartExam = { viewModel.startExamMode() },
                            onStartWrongPractice = viewModel::startWrongQuestionsPractice,
                            onOpenTab = viewModel::selectTab,
                        )

                        Sci8Tab.CHAPTERS -> Sci8ChaptersTab(
                            state = state,
                            palette = palette,
                            onSelectSubject = { sub -> viewModel.selectSubject(sub, jumpToChapters = false) },
                            onStartLevel = { ch, diff ->
                                viewModel.startChapterLevelQuiz(
                                    chapterId = ch.chapterId,
                                    chapterName = ch.chapterName,
                                    subject = ch.subject,
                                    difficulty = diff,
                                )
                            },
                            onStartSubjectPractice = { sub -> viewModel.startPracticeMode(subject = sub) },
                            onStartSubjectExam = { sub -> viewModel.startExamMode(subject = sub) },
                        )

                        Sci8Tab.REVISION -> Sci8RevisionTab(
                            state = state,
                            questions = viewModel.getQuestionsForChapter(state.revisionChapterId),
                            palette = palette,
                            onSelectSubject = viewModel::selectRevisionSubject,
                            onSelectChapter = viewModel::selectRevisionChapter,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onPracticeChapter = { chId -> viewModel.startPracticeMode(chapterId = chId) },
                        )

                        Sci8Tab.BOOKMARKS -> Sci8BookmarksTab(
                            bookmarked = viewModel.getBookmarkedQuestions(),
                            palette = palette,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onStartBookmarkPractice = viewModel::startBookmarkPractice,
                        )

                        Sci8Tab.SEARCH -> Sci8SearchTab(
                            state = state,
                            results = viewModel.getFilteredSearchQuestions(),
                            palette = palette,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSelectSubjectFilter = viewModel::setSearchSubjectFilter,
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Sci8BottomNavBar(
    activeTab: Sci8Tab,
    bookmarkCount: Int,
    palette: Sci8Palette,
    onSelectTab: (Sci8Tab) -> Unit,
) {
    Surface(
        color = palette.navBarBg,
        border = BorderStroke(0.8.dp, palette.cardBorder.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Sci8Tab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon: ImageVector = when (tab) {
                    Sci8Tab.HOME -> Icons.Filled.Home
                    Sci8Tab.CHAPTERS -> Icons.Filled.School
                    Sci8Tab.REVISION -> Icons.AutoMirrored.Filled.MenuBook
                    Sci8Tab.BOOKMARKS -> Icons.Filled.Bookmark
                    Sci8Tab.SEARCH -> Icons.Filled.Search
                }
                val tint = if (selected) palette.accentPrimary else palette.textSecondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag("sci8_nav_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.labelHindi,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (tab == Sci8Tab.BOOKMARKS && bookmarkCount > 0) "${tab.labelHindi}($bookmarkCount)" else tab.labelHindi,
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun Sci8RevisionTab(
    state: Sci8UiState,
    questions: List<Sci8Question>,
    palette: Sci8Palette,
    onSelectSubject: (Sci8Subject) -> Unit,
    onSelectChapter: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onPracticeChapter: (String) -> Unit,
) {
    val chapters = state.chaptersBySubject[state.revisionSubject].orEmpty()
    val expandedIds = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sci8_revision_tab"),
    ) {
        // Subject pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sci8Subject.entries.forEach { sub ->
                val sel = sub == state.revisionSubject
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) sub.accentColor else palette.cardBg,
                    border = BorderStroke(1.dp, if (sel) sub.accentColor else palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clickable { onSelectSubject(sub) },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = sub.shortHindi,
                            color = if (sel) Color(0xFF0B1120) else palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Chapter horizontal chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(chapters, key = { it.chapterId }) { ch ->
                val sel = ch.chapterId == state.revisionChapterId
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (sel) palette.accentPrimary else palette.cardBg,
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.cardBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clickable { onSelectChapter(ch.chapterId) },
                ) {
                    Text(
                        text = ch.chapterName,
                        color = if (sel) Color(0xFF0B1120) else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Practice this chapter button
        state.revisionChapterId?.let { chId ->
            Button(
                onClick = { onPracticeChapter(chId) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.success,
                    contentColor = Color(0xFF0B1120),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(48.dp)
                    .testTag("sci8_revision_practice_btn"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("इस अध्याय का अभ्यास क्विज़ खेलें", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
                val isBookmarked = q.id in state.progress.bookmarkedIds
                val expanded = expandedIds[q.id] ?: true
                StudyQuestionCard(
                    number = idx + 1,
                    question = q,
                    isBookmarked = isBookmarked,
                    showExplanation = expanded,
                    palette = palette,
                    onToggleExpand = { expandedIds[q.id] = !expanded },
                    onToggleBookmark = { onToggleBookmark(q.id) },
                )
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun Sci8BookmarksTab(
    bookmarked: List<Sci8Question>,
    palette: Sci8Palette,
    onToggleBookmark: (String) -> Unit,
    onStartBookmarkPractice: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("sci8_bookmarks_tab"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "बुकमार्क किए गए प्रश्न (${bookmarked.size})",
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            if (bookmarked.isNotEmpty()) {
                Button(
                    onClick = onStartBookmarkPractice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentGold,
                        contentColor = Color(0xFF0B1120),
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("sci8_bookmark_quiz_btn"),
                ) {
                    Text("क्विज़ खेलें", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (bookmarked.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(52.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "अभी कोई प्रश्न बुकमार्क नहीं है",
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "क्विज़, रिवीजन या खोज में महत्वपूर्ण प्रश्नों को बुकमार्क करें।",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(bookmarked, key = { _, q -> q.id }) { idx, q ->
                    StudyQuestionCard(
                        number = idx + 1,
                        question = q,
                        isBookmarked = true,
                        showExplanation = true,
                        palette = palette,
                        onToggleExpand = {},
                        onToggleBookmark = { onToggleBookmark(q.id) },
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun Sci8SearchTab(
    state: Sci8UiState,
    results: List<Sci8Question>,
    palette: Sci8Palette,
    onQueryChange: (String) -> Unit,
    onSelectSubjectFilter: (Sci8Subject?) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("sci8_search_tab"),
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onQueryChange,
            placeholder = {
                Text("प्रश्न, अध्याय या विषय खोजें (जैसे बल, कोशिका, अम्ल)...", color = palette.textSecondary, fontSize = 13.sp)
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "खोजें", tint = palette.accentPrimary)
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "साफ़ करें", tint = palette.textSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                focusedBorderColor = palette.accentPrimary,
                unfocusedBorderColor = palette.cardBorder,
                focusedContainerColor = palette.cardBg,
                unfocusedContainerColor = palette.cardBg,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sci8_search_input"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subject filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "all") {
                val sel = state.searchSubjectFilter == null
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (sel) palette.accentPrimary else palette.cardBg,
                    border = BorderStroke(1.dp, if (sel) palette.accentPrimary else palette.cardBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clickable { onSelectSubjectFilter(null) },
                ) {
                    Text(
                        text = "सभी विषय",
                        color = if (sel) Color(0xFF0B1120) else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            items(Sci8Subject.entries, key = { it.id }) { sub ->
                val sel = state.searchSubjectFilter == sub
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (sel) sub.accentColor else palette.cardBg,
                    border = BorderStroke(1.dp, if (sel) sub.accentColor else palette.cardBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clickable { onSelectSubjectFilter(sub) },
                ) {
                    Text(
                        text = sub.titleHindi,
                        color = if (sel) Color(0xFF0B1120) else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "परिणाम: ${results.size} प्रश्न दिखाए जा रहे हैं",
            color = palette.textSecondary,
            fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(results, key = { _, q -> q.id }) { idx, q ->
                StudyQuestionCard(
                    number = idx + 1,
                    question = q,
                    isBookmarked = q.id in state.progress.bookmarkedIds,
                    showExplanation = true,
                    palette = palette,
                    onToggleExpand = {},
                    onToggleBookmark = { onToggleBookmark(q.id) },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun StudyQuestionCard(
    number: Int,
    question: Sci8Question,
    isBookmarked: Boolean,
    showExplanation: Boolean,
    palette: Sci8Palette,
    onToggleExpand: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "#$number • ${question.chapter} • ${question.difficulty.labelHindi}",
                    color = question.subject.accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "बुकमार्क हटाएँ" else "बुकमार्क जोड़ें",
                        tint = if (isBookmarked) palette.accentGold else palette.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = question.question,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.success.copy(alpha = 0.14f),
            ) {
                Text(
                    text = "उत्तर: ${question.options[question.correctIndex]}",
                    color = palette.success,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            if (showExplanation && question.explanation.isNotBlank()) {
                Text(
                    text = "व्याख्या: ${question.explanation}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}
