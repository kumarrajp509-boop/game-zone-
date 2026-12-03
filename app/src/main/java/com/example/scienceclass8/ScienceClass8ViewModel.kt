package com.example.scienceclass8

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.scienceclass8.data.ScienceClass8Parser
import com.example.scienceclass8.data.ScienceClass8Repository
import com.example.scienceclass8.model.Sci8AnswerRecord
import com.example.scienceclass8.model.Sci8Difficulty
import com.example.scienceclass8.model.Sci8Question
import com.example.scienceclass8.model.Sci8QuizMode
import com.example.scienceclass8.model.Sci8QuizSession
import com.example.scienceclass8.model.Sci8Subject
import com.example.scienceclass8.model.Sci8Tab
import com.example.scienceclass8.model.Sci8UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScienceClass8ViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScienceClass8Repository(application.applicationContext)

    private val _uiState = MutableStateFlow(Sci8UiState(todayDateKey = currentDateKey()))
    val uiState: StateFlow<Sci8UiState> = _uiState.asStateFlow()

    private var allQuestions: List<Sci8Question> = emptyList()
    private var questionsById: Map<String, Sci8Question> = emptyMap()
    private var timerJob: Job? = null

    init {
        loadDatabaseAndProgress()
    }

    private fun loadDatabaseAndProgress() {
        viewModelScope.launch {
            runCatching {
                val loaded = repository.loadAllQuestions()
                val savedProgress = repository.loadProgress()
                allQuestions = loaded
                questionsById = loaded.associateBy { it.id }
                val chaptersMap = ScienceClass8Parser.buildChapterMetadata(loaded)
                val defaultRevChapter = chaptersMap[Sci8Subject.PHYSICS]?.firstOrNull()?.chapterId
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        totalQuestionsCount = loaded.size,
                        chaptersBySubject = chaptersMap,
                        revisionChapterId = defaultRevChapter,
                        progress = savedProgress,
                        todayDateKey = currentDateKey(),
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "प्रश्न डेटाबेस लोड करने में समस्या आई: ${err.message ?: "अज्ञात त्रुटि"}",
                    )
                }
            }
        }
    }

    fun selectTab(tab: Sci8Tab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectSubject(subject: Sci8Subject, jumpToChapters: Boolean = false) {
        _uiState.update {
            it.copy(
                selectedSubject = subject,
                activeTab = if (jumpToChapters) Sci8Tab.CHAPTERS else it.activeTab,
            )
        }
    }

    fun selectRevisionSubject(subject: Sci8Subject) {
        val firstCh = _uiState.value.chaptersBySubject[subject]?.firstOrNull()?.chapterId
        _uiState.update {
            it.copy(
                revisionSubject = subject,
                revisionChapterId = firstCh,
            )
        }
    }

    fun selectRevisionChapter(chapterId: String) {
        _uiState.update { it.copy(revisionChapterId = chapterId) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSearchSubjectFilter(subject: Sci8Subject?) {
        _uiState.update { it.copy(searchSubjectFilter = subject) }
    }

    fun toggleDarkMode() {
        val updated = _uiState.value.progress.copy(isDarkMode = !_uiState.value.progress.isDarkMode)
        _uiState.update { it.copy(progress = updated) }
        persistProgress(updated)
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun toggleBookmark(questionId: String) {
        val current = _uiState.value.progress
        val nextSet = current.bookmarkedIds.toMutableSet()
        val added = if (questionId in nextSet) {
            nextSet.remove(questionId)
            false
        } else {
            nextSet.add(questionId)
            true
        }
        val updated = current.copy(bookmarkedIds = nextSet)
        _uiState.update {
            it.copy(
                progress = updated,
                snackbarMessage = if (added) "प्रश्न बुकमार्क में जोड़ा गया" else "बुकमार्क से हटाया गया",
            )
        }
        persistProgress(updated)
    }

    fun getQuestionsForChapter(chapterId: String?): List<Sci8Question> {
        if (chapterId == null) return emptyList()
        return allQuestions.filter { it.chapterId == chapterId }
    }

    fun getBookmarkedQuestions(): List<Sci8Question> {
        val ids = _uiState.value.progress.bookmarkedIds
        return ids.mapNotNull { questionsById[it] }
    }

    fun getWrongQuestions(): List<Sci8Question> {
        val ids = _uiState.value.progress.wrongQuestionIds
        return ids.mapNotNull { questionsById[it] }
    }

    fun getFilteredSearchQuestions(): List<Sci8Question> {
        val state = _uiState.value
        return ScienceClass8Engine.searchQuestions(
            allQuestions = allQuestions,
            query = state.searchQuery,
            subjectFilter = state.searchSubjectFilter,
        ).take(80)
    }

    fun startChapterLevelQuiz(chapterId: String, chapterName: String, subject: Sci8Subject, difficulty: Sci8Difficulty) {
        val cp = _uiState.value.progress.chapterProgress[chapterId]
        val unlocked = cp?.isUnlocked(difficulty) ?: (difficulty == Sci8Difficulty.EASY)
        if (!unlocked) {
            val req = if (difficulty == Sci8Difficulty.MEDIUM) "स्तर 1 (आसान)" else "स्तर 2 (मध्यम)"
            _uiState.update {
                it.copy(snackbarMessage = "पहले $req को कम से कम ${ScienceClass8Engine.UNLOCK_PASS_PERCENT}% अंकों से पूरा करें")
            }
            return
        }
        val questions = ScienceClass8Engine.selectChapterLevelQuestions(allQuestions, chapterId, difficulty)
        if (questions.isEmpty()) return
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.CHAPTER_LEVEL,
                titleHindi = "$chapterName • ${difficulty.labelHindi}",
                subject = subject,
                chapterId = chapterId,
                difficulty = difficulty,
                questions = questions,
            ),
        )
    }

    fun startPracticeMode(subject: Sci8Subject? = null, chapterId: String? = null) {
        val pool = if (chapterId != null) {
            allQuestions.filter { it.chapterId == chapterId }.shuffled().take(Sci8QuizSession.QUESTIONS_PER_QUIZ)
        } else {
            ScienceClass8Engine.selectSubjectQuestions(allQuestions, subject)
        }
        if (pool.isEmpty()) return
        val label = when {
            chapterId != null -> "${pool.first().chapter} • अभ्यास"
            subject != null -> "${subject.titleHindi} • अभ्यास"
            else -> "संपूर्ण विज्ञान • अभ्यास मोड"
        }
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.PRACTICE,
                titleHindi = label,
                subject = subject,
                chapterId = chapterId,
                difficulty = null,
                questions = pool,
            ),
        )
    }

    fun startExamMode(subject: Sci8Subject? = null) {
        val pool = ScienceClass8Engine.selectSubjectQuestions(allQuestions, subject)
        if (pool.isEmpty()) return
        val title = if (subject != null) "${subject.titleHindi} • परीक्षा मोड" else "कक्षा 8 विज्ञान • परीक्षा मोड"
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.EXAM,
                titleHindi = title,
                subject = subject,
                chapterId = null,
                difficulty = null,
                questions = pool,
            ),
        )
    }

    fun startDailyChallenge() {
        val dateKey = currentDateKey()
        val questions = ScienceClass8Engine.selectDailyChallengeQuestions(allQuestions, dateKey)
        if (questions.isEmpty()) return
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.DAILY_CHALLENGE,
                titleHindi = "दैनिक विज्ञान चुनौती",
                subject = null,
                chapterId = null,
                difficulty = null,
                questions = questions,
            ),
        )
    }

    fun startBookmarkPractice() {
        val qs = getBookmarkedQuestions().shuffled().take(Sci8QuizSession.QUESTIONS_PER_QUIZ)
        if (qs.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "अभी कोई बुकमार्क किया गया प्रश्न नहीं है") }
            return
        }
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.BOOKMARK_PRACTICE,
                titleHindi = "बुकमार्क प्रश्नों का अभ्यास",
                subject = null,
                chapterId = null,
                difficulty = null,
                questions = qs,
            ),
        )
    }

    fun startWrongQuestionsPractice() {
        val qs = getWrongQuestions().shuffled().take(Sci8QuizSession.QUESTIONS_PER_QUIZ)
        if (qs.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "बधाई हो! अभी कोई गलत प्रश्न शेष नहीं है") }
            return
        }
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.WRONG_PRACTICE,
                titleHindi = "गलत प्रश्नों का पुनः अभ्यास",
                subject = null,
                chapterId = null,
                difficulty = null,
                questions = qs,
            ),
        )
    }

    fun retryWrongFromLastSession() {
        val session = _uiState.value.activeQuiz ?: return
        val wrongQs = session.answers.filter { !it.isCorrect }.map { it.question }
        if (wrongQs.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "इस क्विज़ में आपके सभी उत्तर सही थे!") }
            return
        }
        launchSession(
            Sci8QuizSession(
                mode = Sci8QuizMode.WRONG_PRACTICE,
                titleHindi = "गलत प्रश्नों का अभ्यास (${wrongQs.size})",
                subject = session.subject,
                chapterId = session.chapterId,
                difficulty = session.difficulty,
                questions = wrongQs.shuffled(),
            ),
        )
    }

    fun retrySameQuiz() {
        val session = _uiState.value.activeQuiz ?: return
        launchSession(
            Sci8QuizSession(
                mode = session.mode,
                titleHindi = session.titleHindi,
                subject = session.subject,
                chapterId = session.chapterId,
                difficulty = session.difficulty,
                questions = session.questions.shuffled(),
            ),
        )
    }

    private fun launchSession(session: Sci8QuizSession) {
        stopTimer()
        _uiState.update {
            it.copy(
                activeQuiz = session,
                reviewWrongOnly = false,
            )
        }
        startTimerLoop()
    }

    fun selectOption(optionIndex: Int) {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished || session.isAnswerLocked || session.isPaused) return
        val q = session.currentQuestion ?: return
        val isCorrect = optionIndex == q.correctIndex
        val spent = if (session.mode.isTimed) {
            (Sci8QuizSession.QUESTION_TIME_LIMIT_SEC - session.remainingSec).coerceIn(1, Sci8QuizSession.QUESTION_TIME_LIMIT_SEC)
        } else {
            1
        }
        val record = Sci8AnswerRecord(
            question = q,
            selectedIndex = optionIndex,
            isCorrect = isCorrect,
            timeSpentSec = spent,
        )
        _uiState.update { state ->
            val active = state.activeQuiz ?: return@update state
            state.copy(
                activeQuiz = active.copy(
                    selectedOption = optionIndex,
                    isAnswerLocked = true,
                    isTimedOut = false,
                    answers = active.answers + record,
                ),
            )
        }
    }

    fun nextQuestion() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished || !session.isAnswerLocked) return
        val nextIdx = session.currentIndex + 1
        if (nextIdx >= session.questions.size) {
            finishQuizSession()
        } else {
            _uiState.update { state ->
                val active = state.activeQuiz ?: return@update state
                state.copy(
                    activeQuiz = active.copy(
                        currentIndex = nextIdx,
                        selectedOption = null,
                        isAnswerLocked = false,
                        isTimedOut = false,
                        remainingSec = Sci8QuizSession.QUESTION_TIME_LIMIT_SEC,
                    ),
                )
            }
        }
    }

    fun togglePause() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished) return
        _uiState.update { state ->
            val active = state.activeQuiz ?: return@update state
            state.copy(activeQuiz = active.copy(isPaused = !active.isPaused))
        }
    }

    fun pauseOnBackground() {
        val session = _uiState.value.activeQuiz ?: return
        if (!session.isFinished && !session.isPaused) {
            _uiState.update { state ->
                val active = state.activeQuiz ?: return@update state
                state.copy(activeQuiz = active.copy(isPaused = true))
            }
        }
    }

    fun setReviewWrongOnly(wrongOnly: Boolean) {
        _uiState.update { it.copy(reviewWrongOnly = wrongOnly) }
    }

    fun exitQuiz() {
        stopTimer()
        _uiState.update { it.copy(activeQuiz = null, reviewWrongOnly = false) }
    }

    private fun startTimerLoop() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeQuiz ?: break
                if (session.isFinished) break
                if (session.isPaused) continue

                if (session.isAnswerLocked) {
                    continue
                }

                val nextElapsed = session.totalElapsedSec + 1
                if (!session.mode.isTimed) {
                    _uiState.update { st ->
                        val active = st.activeQuiz ?: return@update st
                        st.copy(activeQuiz = active.copy(totalElapsedSec = nextElapsed))
                    }
                    continue
                }

                val nextRem = session.remainingSec - 1
                if (nextRem <= 0) {
                    // Auto-submit on 20-second timeout
                    val q = session.currentQuestion
                    if (q != null) {
                        val timeoutRecord = Sci8AnswerRecord(
                            question = q,
                            selectedIndex = null,
                            isCorrect = false,
                            timeSpentSec = Sci8QuizSession.QUESTION_TIME_LIMIT_SEC,
                        )
                        _uiState.update { st ->
                            val active = st.activeQuiz ?: return@update st
                            st.copy(
                                activeQuiz = active.copy(
                                    remainingSec = 0,
                                    totalElapsedSec = nextElapsed,
                                    isAnswerLocked = true,
                                    isTimedOut = true,
                                    selectedOption = null,
                                    answers = active.answers + timeoutRecord,
                                ),
                            )
                        }
                    }
                } else {
                    _uiState.update { st ->
                        val active = st.activeQuiz ?: return@update st
                        st.copy(
                            activeQuiz = active.copy(
                                remainingSec = nextRem,
                                totalElapsedSec = nextElapsed,
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun finishQuizSession() {
        stopTimer()
        val state = _uiState.value
        val session = state.activeQuiz ?: return
        var nextProgress = state.progress

        // Update wrong question set: add missed, remove mastered
        val wrongSet = nextProgress.wrongQuestionIds.toMutableSet()
        for (ans in session.answers) {
            if (ans.isCorrect) {
                wrongSet.remove(ans.question.id)
            } else {
                wrongSet.add(ans.question.id)
            }
        }

        val accuracy = session.accuracyPercent
        val earnedScore = session.earnedScore
        var newlyUnlockedMsg: String? = null

        if (session.mode == Sci8QuizMode.CHAPTER_LEVEL && session.chapterId != null && session.difficulty != null) {
            val (updatedProg, unlockMsg) = ScienceClass8Engine.applyChapterLevelCompletion(
                progress = nextProgress,
                chapterId = session.chapterId,
                difficulty = session.difficulty,
                accuracyPercent = accuracy,
                score = earnedScore,
            )
            nextProgress = updatedProg
            newlyUnlockedMsg = unlockMsg
        }

        var dailyDate = nextProgress.lastDailyDate
        var dailyStreak = nextProgress.dailyStreak
        var dailyBest = nextProgress.dailyBestScore
        if (session.mode == Sci8QuizMode.DAILY_CHALLENGE) {
            val today = currentDateKey()
            if (dailyDate != today) {
                dailyStreak += 1
                dailyDate = today
            }
            dailyBest = maxOf(dailyBest, earnedScore)
        }

        nextProgress = nextProgress.copy(
            wrongQuestionIds = wrongSet,
            totalAttempted = nextProgress.totalAttempted + session.answers.size,
            totalCorrect = nextProgress.totalCorrect + session.correctCount,
            totalScore = nextProgress.totalScore + earnedScore,
            bestAccuracy = maxOf(nextProgress.bestAccuracy, accuracy),
            quizzesCompleted = nextProgress.quizzesCompleted + 1,
            lastDailyDate = dailyDate,
            dailyStreak = dailyStreak,
            dailyBestScore = dailyBest,
        )

        _uiState.update {
            it.copy(
                progress = nextProgress,
                activeQuiz = session.copy(
                    isFinished = true,
                    newlyUnlockedLevelHindi = newlyUnlockedMsg,
                ),
            )
        }
        persistProgress(nextProgress)
    }

    private fun persistProgress(progress: com.example.scienceclass8.model.Sci8Progress) {
        viewModelScope.launch {
            runCatching { repository.saveProgress(progress) }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }

    private fun currentDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
