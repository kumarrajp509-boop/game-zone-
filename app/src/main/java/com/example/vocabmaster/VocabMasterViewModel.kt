package com.example.vocabmaster

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vocabmaster.data.VocabPronouncer
import com.example.vocabmaster.data.VocabRepository
import com.example.vocabmaster.model.VocabAnswerRecord
import com.example.vocabmaster.model.VocabDailyActivity
import com.example.vocabmaster.model.VocabDifficulty
import com.example.vocabmaster.model.VocabImportProgress
import com.example.vocabmaster.model.VocabLearnFilter
import com.example.vocabmaster.model.VocabProgressState
import com.example.vocabmaster.model.VocabQuestion
import com.example.vocabmaster.model.VocabQuizEngine
import com.example.vocabmaster.model.VocabQuizMode
import com.example.vocabmaster.model.VocabQuizSession
import com.example.vocabmaster.model.VocabTab
import com.example.vocabmaster.model.VocabTopicPerformance
import com.example.vocabmaster.model.VocabUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class VocabMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VocabRepository(application.applicationContext)
    private val pronouncer = VocabPronouncer(application.applicationContext)

    private val _uiState = MutableStateFlow(
        VocabUiState(todayDateKey = VocabRepository.todayDateKey()),
    )
    val uiState: StateFlow<VocabUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var lastQuizStarter: (() -> Unit)? = null

    init {
        viewModelScope.launch {
            runCatching {
                val db = repository.loadDatabase()
                val loadedProgress = repository.loadProgress()
                val today = VocabRepository.todayDateKey()
                val updatedStreakProgress = updateStreakForToday(loadedProgress, today)
                if (updatedStreakProgress != loadedProgress) {
                    repository.saveProgress(updatedStreakProgress)
                }
                _uiState.update {
                    it.copy(
                        isLoaded = true,
                        loadError = null,
                        allQuestions = db.allQuestions,
                        builtInCount = db.builtInCount,
                        importedPacks = db.importedPacks,
                        progress = updatedStreakProgress,
                        todayDateKey = today,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoaded = true,
                        loadError = "Unable to load vocabulary database: ${err.message ?: "Unknown error"}",
                    )
                }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        pronouncer.shutdown()
        super.onCleared()
    }

    // ---------- NAVIGATION & UI FILTERS ----------

    fun selectTab(tab: VocabTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query.take(40)) }
    }

    fun selectLearnFilter(filter: VocabLearnFilter) {
        _uiState.update { it.copy(learnFilter = filter) }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        val next = !currentlyDark
        updateProgressAndSave { it.copy(darkModeOverride = next) }
    }

    fun speakWord(word: String) {
        pronouncer.speak(word)
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---------- BOOKMARKS & MY VOCABULARY ----------

    fun toggleBookmark(questionId: Int) {
        var added = false
        updateProgressAndSave { cur ->
            val next = cur.bookmarkedQuestionIds.toMutableSet()
            if (questionId in next) {
                next.remove(questionId)
            } else {
                next.add(questionId)
                added = true
            }
            cur.copy(bookmarkedQuestionIds = next)
        }
        showToast(if (added) "Question bookmarked!" else "Removed from bookmarks.")
    }

    fun toggleSaveToMyVocab(word: String) {
        val key = word.trim().lowercase(Locale.US)
        if (key.isEmpty()) return
        var added = false
        updateProgressAndSave { cur ->
            val next = cur.savedVocabWords.toMutableSet()
            if (key in next) {
                next.remove(key)
            } else {
                next.add(key)
                added = true
            }
            cur.copy(savedVocabWords = next)
        }
        showToast(if (added) "'$word' saved to My Vocabulary!" else "'$word' removed from My Vocabulary.")
    }

    // ---------- QUIZ LAUNCHERS ----------

    fun startLevelQuiz(levelNumber: Int) {
        val qs = VocabQuizEngine.selectLevelQuestions(_uiState.value.allQuestions, levelNumber, shuffle = true)
        if (qs.isEmpty()) {
            showToast("No questions available for Level $levelNumber yet.")
            return
        }
        val diff = qs.first().difficulty
        lastQuizStarter = { startLevelQuiz(levelNumber) }
        launchSession(
            mode = VocabQuizMode.LEVEL_WISE,
            title = "Level $levelNumber Quiz",
            subtitle = "${diff.label} (${diff.badgeHindi}) • ${qs.size} Questions",
            levelNumber = levelNumber,
            questions = qs,
        )
    }

    fun startRandomQuiz(count: Int = VocabQuizEngine.DEFAULT_QUIZ_SIZE, timed: Boolean = true) {
        val qs = VocabQuizEngine.selectNonRepeatingQuestions(_uiState.value.allQuestions, count)
        if (qs.isEmpty()) return
        lastQuizStarter = { startRandomQuiz(count, timed) }
        launchSession(
            mode = if (timed) VocabQuizMode.RANDOM_25 else VocabQuizMode.PRACTICE,
            title = if (timed) "Random $count Quiz" else "Practice Mode",
            subtitle = if (timed) "Mixed SSC Vocabulary • 15s Timer" else "Untimed Learning Practice",
            questions = qs,
            timerEnabled = timed,
        )
    }

    fun startDailyChallenge() {
        val today = _uiState.value.todayDateKey.ifBlank { VocabRepository.todayDateKey() }
        val qs = VocabQuizEngine.selectDailyChallengeQuestions(
            _uiState.value.allQuestions,
            dateKey = today,
            count = VocabQuizEngine.DEFAULT_QUIZ_SIZE,
        )
        if (qs.isEmpty()) return
        lastQuizStarter = { startDailyChallenge() }
        launchSession(
            mode = VocabQuizMode.DAILY_CHALLENGE,
            title = "Daily Vocabulary Challenge",
            subtitle = "$today • 25 Curated SSC Questions",
            questions = qs,
            timerEnabled = true,
        )
    }

    fun startDifficultyQuiz(difficulty: VocabDifficulty) {
        val pool = _uiState.value.allQuestions.filter { it.difficulty == difficulty }
        val qs = VocabQuizEngine.selectNonRepeatingQuestions(pool, VocabQuizEngine.DEFAULT_QUIZ_SIZE)
        if (qs.isEmpty()) {
            showToast("No ${difficulty.label} questions found.")
            return
        }
        lastQuizStarter = { startDifficultyQuiz(difficulty) }
        launchSession(
            mode = VocabQuizMode.DIFFICULTY_WISE,
            title = "${difficulty.label} Vocabulary Quiz",
            subtitle = "${difficulty.badgeHindi} Tier • ${qs.size} Questions",
            questions = qs,
            timerEnabled = true,
        )
    }

    fun startTopicQuiz(topicKey: String, topicLabel: String) {
        val pool = if (topicKey == "All") {
            _uiState.value.allQuestions
        } else {
            _uiState.value.allQuestions.filter { it.topic.equals(topicKey, ignoreCase = true) }
        }
        val effectivePool = if (pool.isNotEmpty()) pool else _uiState.value.allQuestions
        val qs = VocabQuizEngine.selectNonRepeatingQuestions(effectivePool, VocabQuizEngine.DEFAULT_QUIZ_SIZE)
        if (qs.isEmpty()) return
        val note = if (pool.isEmpty()) "Mixed Practice (import a $topicLabel JSON pack to expand!)" else "${qs.size} Questions • 15s Timer"
        lastQuizStarter = { startTopicQuiz(topicKey, topicLabel) }
        launchSession(
            mode = VocabQuizMode.TOPIC_WISE,
            title = "$topicLabel Quiz",
            subtitle = note,
            questions = qs,
            timerEnabled = true,
        )
    }

    fun startSscExamMode() {
        val qs = VocabQuizEngine.selectNonRepeatingQuestions(_uiState.value.allQuestions, VocabQuizEngine.DEFAULT_QUIZ_SIZE)
        if (qs.isEmpty()) return
        lastQuizStarter = { startSscExamMode() }
        launchSession(
            mode = VocabQuizMode.SSC_EXAM,
            title = "SSC CGL Pattern Exam",
            subtitle = "25 Questions • +2 Correct / -0.5 Wrong • 15s Timer",
            questions = qs,
            timerEnabled = true,
            negativeMarking = true,
        )
    }

    fun startRetryWrongQuestions(specificQuestions: List<VocabQuestion>? = null) {
        val pool = specificQuestions ?: run {
            val wrongIds = _uiState.value.progress.wrongQuestionIds
            _uiState.value.allQuestions.filter { it.id in wrongIds }
        }
        if (pool.isEmpty()) {
            showToast("Great job! You have no wrong questions pending revision.")
            return
        }
        val qs = VocabQuizEngine.selectNonRepeatingQuestions(pool, VocabQuizEngine.DEFAULT_QUIZ_SIZE)
        lastQuizStarter = { startRetryWrongQuestions(qs) }
        launchSession(
            mode = VocabQuizMode.RETRY_WRONG,
            title = "Revision • Retry Wrong",
            subtitle = "${qs.size} Missed Questions • Master Your Weak Words",
            questions = qs,
            timerEnabled = false,
        )
    }

    fun retryLastQuiz() {
        lastQuizStarter?.invoke() ?: startRandomQuiz()
    }

    private fun launchSession(
        mode: VocabQuizMode,
        title: String,
        subtitle: String,
        questions: List<VocabQuestion>,
        levelNumber: Int? = null,
        timerEnabled: Boolean = mode.usesTimerByDefault,
        negativeMarking: Boolean = mode.negativeMarking,
    ) {
        timerJob?.cancel()
        val firstTime = questions.firstOrNull()?.timeLimitSeconds ?: VocabQuizEngine.QUESTION_TIME_SEC
        _uiState.update {
            it.copy(
                activeSession = VocabQuizSession(
                    mode = mode,
                    title = title,
                    subtitle = subtitle,
                    levelNumber = levelNumber,
                    questions = questions,
                    currentIndex = 0,
                    remainingSeconds = firstTime,
                    isTimerEnabled = timerEnabled,
                    negativeMarking = negativeMarking,
                ),
            )
        }
        if (timerEnabled) startQuestionTimer()
    }

    // ---------- QUIZ PLAYBACK & NAVIGATION ----------

    fun selectAnswerOption(optionIndex: Int) {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished || session.isPaused) return
        val question = session.currentQuestion ?: return
        if (session.answers.containsKey(question.id)) return // already answered

        val isCorrect = optionIndex == question.correctIndex
        val spent = (question.timeLimitSeconds - session.remainingSeconds).coerceAtLeast(1)
        val record = VocabAnswerRecord(
            questionId = question.id,
            selectedIndex = optionIndex,
            isCorrect = isCorrect,
            timeSpentSec = spent,
            timedOut = false,
        )

        val updatedAnswers = session.answers + (question.id to record)
        _uiState.update {
            it.copy(
                activeSession = session.copy(
                    answers = updatedAnswers,
                ),
            )
        }
        recordSingleAnswerInProgress(question, isCorrect)
    }

    fun nextQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return

        // If user clicks Next without selecting an answer, mark as skipped so summary counts it cleanly
        var updatedAnswers = session.answers
        val curQ = session.currentQuestion
        if (curQ != null && !updatedAnswers.containsKey(curQ.id)) {
            val spent = (curQ.timeLimitSeconds - session.remainingSeconds).coerceAtLeast(0)
            updatedAnswers = updatedAnswers + (
                curQ.id to VocabAnswerRecord(
                    questionId = curQ.id,
                    selectedIndex = null,
                    isCorrect = false,
                    timeSpentSec = spent,
                    timedOut = false,
                )
            )
        }

        if (session.currentIndex + 1 >= session.questions.size) {
            finishSession(session.copy(answers = updatedAnswers))
        } else {
            val nextIdx = session.currentIndex + 1
            val nextQ = session.questions[nextIdx]
            val alreadyAnswered = updatedAnswers.containsKey(nextQ.id)
            _uiState.update {
                it.copy(
                    activeSession = session.copy(
                        answers = updatedAnswers,
                        currentIndex = nextIdx,
                        remainingSeconds = if (alreadyAnswered) 0 else nextQ.timeLimitSeconds,
                    ),
                )
            }
            if (session.isTimerEnabled && !alreadyAnswered) {
                startQuestionTimer()
            }
        }
    }

    fun previousQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished || session.currentIndex <= 0) return
        val prevIdx = session.currentIndex - 1
        val prevQ = session.questions[prevIdx]
        val alreadyAnswered = session.answers.containsKey(prevQ.id)
        _uiState.update {
            it.copy(
                activeSession = session.copy(
                    currentIndex = prevIdx,
                    remainingSeconds = if (alreadyAnswered) 0 else prevQ.timeLimitSeconds,
                ),
            )
        }
        if (session.isTimerEnabled && !alreadyAnswered) {
            startQuestionTimer()
        }
    }

    fun togglePause() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        val nextPaused = !session.isPaused
        _uiState.update { it.copy(activeSession = session.copy(isPaused = nextPaused)) }
        if (nextPaused) {
            timerJob?.cancel()
        } else if (session.isTimerEnabled && !session.isCurrentAnswered) {
            startQuestionTimer()
        }
    }

    fun pauseOnBackground() {
        val session = _uiState.value.activeSession ?: return
        if (!session.isFinished && !session.isPaused) {
            timerJob?.cancel()
            _uiState.update { it.copy(activeSession = session.copy(isPaused = true)) }
        }
    }

    fun toggleReviewWrongAnswers(show: Boolean) {
        val session = _uiState.value.activeSession ?: return
        _uiState.update { it.copy(activeSession = session.copy(showingReviewWrong = show)) }
    }

    fun exitActiveSession() {
        timerJob?.cancel()
        _uiState.update { it.copy(activeSession = null) }
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeSession ?: break
                if (session.isFinished || session.isPaused) break
                val q = session.currentQuestion ?: break
                if (session.answers.containsKey(q.id)) {
                    // Still track elapsed time only while actively answering; stop ticking once answered
                    break
                }
                val nextRemaining = (session.remainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = session.totalElapsedSec + 1
                if (nextRemaining <= 0) {
                    // Auto-submit on timeout!
                    val timeoutRecord = VocabAnswerRecord(
                        questionId = q.id,
                        selectedIndex = null,
                        isCorrect = false,
                        timeSpentSec = q.timeLimitSeconds,
                        timedOut = true,
                    )
                    val updatedAnswers = session.answers + (q.id to timeoutRecord)
                    recordSingleAnswerInProgress(q, isCorrect = false)
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                answers = updatedAnswers,
                                remainingSeconds = 0,
                                totalElapsedSec = nextElapsed,
                            ),
                        )
                    }
                    break
                } else {
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                remainingSeconds = nextRemaining,
                                totalElapsedSec = nextElapsed,
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun finishSession(session: VocabQuizSession) {
        timerJob?.cancel()
        val finished = session.copy(isFinished = true, isPaused = false)
        val summary = finished.buildSummary()
        val scoreInt = summary.totalScore.roundToInt()

        updateProgressAndSave { cur ->
            val updatedLevels = cur.completedLevelScores.toMutableMap()
            finished.levelNumber?.let { lv ->
                val prevBest = updatedLevels[lv] ?: 0
                updatedLevels[lv] = maxOf(prevBest, summary.accuracyPercent)
            }
            val isDaily = finished.mode == VocabQuizMode.DAILY_CHALLENGE
            val today = _uiState.value.todayDateKey.ifBlank { VocabRepository.todayDateKey() }

            cur.copy(
                bestScore = maxOf(cur.bestScore, scoreInt),
                bestAccuracy = maxOf(cur.bestAccuracy, summary.accuracyPercent),
                completedLevelScores = updatedLevels,
                lastDailyChallengeDate = if (isDaily) today else cur.lastDailyChallengeDate,
                dailyChallengeBestScore = if (isDaily) maxOf(cur.dailyChallengeBestScore, scoreInt) else cur.dailyChallengeBestScore,
            )
        }

        _uiState.update { it.copy(activeSession = finished) }
    }

    private fun recordSingleAnswerInProgress(question: VocabQuestion, isCorrect: Boolean) {
        val today = _uiState.value.todayDateKey.ifBlank { VocabRepository.todayDateKey() }
        updateProgressAndSave { cur ->
            val wrongNext = cur.wrongQuestionIds.toMutableSet()
            if (isCorrect) {
                wrongNext.remove(question.id)
            } else {
                wrongNext.add(question.id)
            }

            val topicMap = cur.topicStats.toMutableMap()
            val prevTopic = topicMap[question.topic] ?: VocabTopicPerformance(question.topic)
            topicMap[question.topic] = prevTopic.copy(
                attempted = prevTopic.attempted + 1,
                correct = prevTopic.correct + if (isCorrect) 1 else 0,
            )

            val dailyMap = cur.dailyActivity.toMutableMap()
            val prevDay = dailyMap[today] ?: VocabDailyActivity(today)
            dailyMap[today] = prevDay.copy(
                attempted = prevDay.attempted + 1,
                correct = prevDay.correct + if (isCorrect) 1 else 0,
            )

            cur.copy(
                totalAttempted = cur.totalAttempted + 1,
                totalCorrect = cur.totalCorrect + if (isCorrect) 1 else 0,
                wrongQuestionIds = wrongNext,
                topicStats = topicMap,
                dailyActivity = dailyMap,
            )
        }
    }

    // ---------- JSON DATABASE IMPORT / MANAGEMENT ----------

    fun importJsonFile(uri: Uri) {
        if (_uiState.value.importProgress.isImporting) return
        _uiState.update {
            it.copy(
                importProgress = VocabImportProgress(
                    isImporting = true,
                    progressFraction = 0.05f,
                    statusText = "Starting JSON validation...",
                ),
            )
        }
        viewModelScope.launch {
            val result = repository.importJsonPackFromUri(
                uri = uri,
                existingQuestions = _uiState.value.allQuestions,
                onProgress = { frac, text ->
                    _uiState.update {
                        it.copy(
                            importProgress = VocabImportProgress(
                                isImporting = true,
                                progressFraction = frac,
                                statusText = text,
                            ),
                        )
                    }
                },
            )
            if (result.success) {
                val refreshed = repository.loadDatabase()
                _uiState.update {
                    it.copy(
                        allQuestions = refreshed.allQuestions,
                        builtInCount = refreshed.builtInCount,
                        importedPacks = refreshed.importedPacks,
                        importProgress = VocabImportProgress(),
                        toastMessage = result.message,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        importProgress = VocabImportProgress(),
                        toastMessage = result.message,
                    )
                }
            }
        }
    }

    fun deleteImportedPack(fileName: String) {
        viewModelScope.launch {
            val removed = repository.removeImportedPack(fileName)
            if (removed) {
                val refreshed = repository.loadDatabase()
                _uiState.update {
                    it.copy(
                        allQuestions = refreshed.allQuestions,
                        builtInCount = refreshed.builtInCount,
                        importedPacks = refreshed.importedPacks,
                        toastMessage = "Removed imported pack '$fileName'.",
                    )
                }
            }
        }
    }

    // ---------- HELPERS ----------

    private fun updateProgressAndSave(transform: (VocabProgressState) -> VocabProgressState) {
        var nextState: VocabProgressState? = null
        _uiState.update { st ->
            val updated = transform(st.progress)
            nextState = updated
            st.copy(progress = updated)
        }
        nextState?.let { snap ->
            viewModelScope.launch { repository.saveProgress(snap) }
        }
    }

    private fun updateStreakForToday(progress: VocabProgressState, today: String): VocabProgressState {
        if (progress.lastActiveDate == today) return progress
        if (progress.lastActiveDate.isBlank()) {
            return progress.copy(dailyStreak = 1, lastActiveDate = today)
        }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val isConsecutive = runCatching {
            val prevDate = fmt.parse(progress.lastActiveDate) ?: return@runCatching false
            val cal = Calendar.getInstance().apply {
                time = prevDate
                add(Calendar.DAY_OF_YEAR, 1)
            }
            fmt.format(cal.time) == today
        }.getOrDefault(false)

        return progress.copy(
            dailyStreak = if (isConsecutive) progress.dailyStreak + 1 else 1,
            lastActiveDate = today,
        )
    }
}
