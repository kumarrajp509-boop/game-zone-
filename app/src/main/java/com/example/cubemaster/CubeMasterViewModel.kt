package com.example.cubemaster

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cubemaster.audio.CubeSoundEngine
import com.example.cubemaster.data.CubeMasterSaveData
import com.example.cubemaster.data.CubeMasterStorage
import com.example.cubemaster.model.CubeAppMode
import com.example.cubemaster.model.CubeGradingEngine
import com.example.cubemaster.model.CubeLearnFilter
import com.example.cubemaster.model.CubeLevelTier
import com.example.cubemaster.model.CubeMasterUiState
import com.example.cubemaster.model.CubePracticeState
import com.example.cubemaster.model.CubeQuestionGenerator
import com.example.cubemaster.model.CubeQuestionType
import com.example.cubemaster.model.CubeQuizHistoryItem
import com.example.cubemaster.model.CubeQuizSession
import com.example.cubemaster.model.CubeSessionKind
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CubeMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val storage = CubeMasterStorage(appContext)
    val soundEngine = CubeSoundEngine(appContext)

    private val _uiState = MutableStateFlow(
        CubeMasterUiState(
            todayDateKey = todayKey(),
            practice = CubePracticeState(
                currentQuestion = CubeQuestionGenerator.createQuestion(
                    number = (1..20).random(),
                    requestedType = CubeQuestionType.FIND_CUBE,
                ),
            ),
        ),
    )
    val uiState: StateFlow<CubeMasterUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = storage.load()
            soundEngine.soundEnabled = loaded.settings.soundEnabled
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    profile = loaded.profile,
                    settings = loaded.settings,
                )
            }
        }
    }

    // ---------- NAVIGATION & GENERAL ----------

    fun selectMode(mode: CubeAppMode) {
        soundEngine.playTap()
        pauseTimerIfRunning()
        _uiState.update {
            it.copy(
                activeMode = mode,
                showingAnswerReview = false,
            )
        }
    }

    fun selectLearnFilter(filter: CubeLearnFilter) {
        soundEngine.playTap()
        _uiState.update { it.copy(learnFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openNumberDetail(number: Int) {
        val safeNum = number.coerceIn(1, 100)
        soundEngine.playTap()
        _uiState.update { st ->
            st.copy(
                detailNumber = safeNum,
                profile = st.profile.copy(
                    lastStudiedNumber = safeNum,
                    learnedNumbers = st.profile.learnedNumbers + safeNum,
                ),
            )
        }
        persistAsync()
    }

    fun closeNumberDetail() {
        soundEngine.playTap()
        _uiState.update { it.copy(detailNumber = null) }
    }

    fun stepDetailNumber(delta: Int) {
        val cur = _uiState.value.detailNumber ?: return
        val next = (cur + delta).coerceIn(1, 100)
        if (next != cur) openNumberDetail(next)
    }

    fun toggleFavorite(number: Int) {
        val safeNum = number.coerceIn(1, 100)
        soundEngine.playTap()
        _uiState.update { st ->
            val favs = st.profile.favoriteNumbers.toMutableSet()
            val added = if (safeNum in favs) {
                favs.remove(safeNum)
                false
            } else {
                favs.add(safeNum)
                true
            }
            st.copy(
                profile = st.profile.copy(favoriteNumbers = favs),
                toastMessage = if (added) "Saved $safeNum³ to Favorites" else "Removed $safeNum³ from Favorites",
            )
        }
        persistAsync()
    }

    fun toggleLearned(number: Int) {
        val safeNum = number.coerceIn(1, 100)
        soundEngine.playTap()
        _uiState.update { st ->
            val learned = st.profile.learnedNumbers.toMutableSet()
            if (safeNum in learned) learned.remove(safeNum) else learned.add(safeNum)
            st.copy(profile = st.profile.copy(learnedNumbers = learned))
        }
        persistAsync()
    }

    fun continueLearning() {
        openNumberDetail(_uiState.value.profile.nextRecommendedNumber)
    }

    fun claimDailyLoginReward() {
        val st = _uiState.value
        val today = todayKey()
        if (st.profile.lastDailyLoginDate == today) return
        soundEngine.playVictory()
        val nextStreak = st.profile.dailyLoginStreak + 1
        val xpBonus = 50 + (nextStreak.coerceAtMost(7) * 10)
        _uiState.update { cur ->
            cur.copy(
                todayDateKey = today,
                profile = cur.profile.copy(
                    lastDailyLoginDate = today,
                    dailyLoginStreak = nextStreak,
                    totalXp = cur.profile.totalXp + xpBonus,
                ),
                toastMessage = "Daily Reward Claimed! +$xpBonus XP (Day $nextStreak)",
            )
        }
        persistAsync()
    }

    fun toggleSound() {
        val next = !_uiState.value.settings.soundEnabled
        soundEngine.soundEnabled = next
        if (next) soundEngine.playTap()
        _uiState.update { it.copy(settings = it.settings.copy(soundEnabled = next)) }
        persistAsync()
    }

    fun showToast(msg: String) {
        soundEngine.playTap()
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---------- MODE 2: PRACTICE ----------

    fun selectPracticeTier(tier: CubeLevelTier?) {
        soundEngine.playTap()
        val range = tier?.range ?: (1..100)
        val q = CubeQuestionGenerator.createQuestion(range.random(), CubeQuestionType.FIND_CUBE)
        _uiState.update {
            it.copy(
                practice = it.practice.copy(
                    selectedTier = tier,
                    currentQuestion = q,
                    selectedOptionIndex = null,
                ),
            )
        }
    }

    fun submitPracticeAnswer(optionIndex: Int) {
        val p = _uiState.value.practice
        if (p.isRevealed || optionIndex !in 0..3) return
        val isCorrect = optionIndex == p.currentQuestion.correctIndex
        if (isCorrect) soundEngine.playCorrect() else soundEngine.playWrong()

        val nextScore = p.score + if (isCorrect) 10 else 0
        val nextStreak = if (isCorrect) p.streak + 1 else 0
        val target = p.currentQuestion.targetNumber

        _uiState.update { cur ->
            val prof = cur.profile
            cur.copy(
                profile = prof.copy(
                    totalCorrect = prof.totalCorrect + if (isCorrect) 1 else 0,
                    totalAttempted = prof.totalAttempted + 1,
                    totalXp = prof.totalXp + if (isCorrect) 5 else 1,
                    bestScore = maxOf(prof.bestScore, nextScore),
                    learnedNumbers = if (isCorrect) prof.learnedNumbers + target else prof.learnedNumbers,
                    lastStudiedNumber = target,
                ),
                practice = p.copy(
                    selectedOptionIndex = optionIndex,
                    score = nextScore,
                    streak = nextStreak,
                    bestRunStreak = maxOf(p.bestRunStreak, nextStreak),
                    correctCount = p.correctCount + if (isCorrect) 1 else 0,
                    totalAnswered = p.totalAnswered + 1,
                ),
            )
        }
        persistAsync()
    }

    fun nextPracticeQuestion() {
        soundEngine.playTap()
        val p = _uiState.value.practice
        val range = p.selectedTier?.range ?: (1..100)
        var nextNum = range.random()
        if (range.first != range.last && nextNum == p.currentQuestion.targetNumber) {
            nextNum = if (nextNum < range.last) nextNum + 1 else range.first
        }
        val q = CubeQuestionGenerator.createQuestion(nextNum, CubeQuestionType.RANDOM_MIXED)
        _uiState.update {
            it.copy(
                practice = p.copy(
                    currentQuestion = q,
                    selectedOptionIndex = null,
                ),
            )
        }
    }

    fun resetPracticeSession() {
        soundEngine.playTap()
        val tier = _uiState.value.practice.selectedTier
        val range = tier?.range ?: (1..100)
        _uiState.update {
            it.copy(
                practice = CubePracticeState(
                    selectedTier = tier,
                    currentQuestion = CubeQuestionGenerator.createQuestion(range.random(), CubeQuestionType.FIND_CUBE),
                ),
            )
        }
    }

    // ---------- MODE 3: QUIZ CHALLENGE & DAILY QUIZ ----------

    fun selectQuizCount(count: Int) {
        soundEngine.playTap()
        _uiState.update { it.copy(quizCount = count) }
    }

    fun selectQuizTimeLimit(sec: Int) {
        soundEngine.playTap()
        _uiState.update { it.copy(quizTimeLimitSec = sec) }
    }

    fun selectQuizQuestionType(type: CubeQuestionType) {
        soundEngine.playTap()
        _uiState.update { it.copy(quizQuestionType = type) }
    }

    fun selectQuizTierFilter(tier: CubeLevelTier?) {
        soundEngine.playTap()
        _uiState.update { it.copy(quizTierFilter = tier) }
    }

    fun startQuizChallenge() {
        val st = _uiState.value
        val range = st.quizTierFilter?.range ?: (1..100)
        val questions = CubeQuestionGenerator.buildQuizDeck(
            range = range,
            count = st.quizCount,
            questionType = st.quizQuestionType,
        )
        val tierLabel = st.quizTierFilter?.title ?: "1–100"
        launchSession(
            CubeQuizSession(
                kind = CubeSessionKind.QUIZ_CHALLENGE,
                title = "Cube Quiz • $tierLabel (${questions.size}Q)",
                tier = st.quizTierFilter,
                questionType = st.quizQuestionType,
                secondsPerQuestion = st.quizTimeLimitSec,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = st.quizTimeLimitSec,
            ),
            targetMode = CubeAppMode.QUIZ,
        )
    }

    fun startDailyQuizChallenge() {
        val today = todayKey()
        val questions = CubeQuestionGenerator.buildDailyQuizDeck(today)
        launchSession(
            CubeQuizSession(
                kind = CubeSessionKind.DAILY_QUIZ,
                title = "Daily Cube Quiz (15Q)",
                tier = null,
                questionType = CubeQuestionType.RANDOM_MIXED,
                secondsPerQuestion = 15,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = 15,
            ),
            targetMode = CubeAppMode.QUIZ,
        )
    }

    // ---------- MODE 4: EXAM TEST ----------

    fun selectExamTier(tier: CubeLevelTier) {
        if (!_uiState.value.profile.isTierUnlocked(tier)) {
            soundEngine.playWrong()
            val prevName = CubeLevelTier.fromIndex(tier.tierIndex - 1).title
            _uiState.update { it.copy(toastMessage = "Pass $prevName Exam (60%+) to unlock ${tier.title}!") }
            return
        }
        soundEngine.playTap()
        _uiState.update { it.copy(selectedExamTier = tier) }
    }

    fun startExamTest(tier: CubeLevelTier = _uiState.value.selectedExamTier) {
        if (!_uiState.value.profile.isTierUnlocked(tier)) {
            soundEngine.playWrong()
            return
        }
        val questions = CubeQuestionGenerator.buildQuizDeck(
            range = tier.range,
            count = 20,
            questionType = CubeQuestionType.RANDOM_MIXED,
        )
        val examDurationSec = 240 + (tier.tierIndex * 30) // 4m..6m based on tier difficulty
        launchSession(
            CubeQuizSession(
                kind = CubeSessionKind.EXAM_TEST,
                title = "${tier.title} Exam (${tier.rangeLabel})",
                tier = tier,
                questionType = CubeQuestionType.RANDOM_MIXED,
                secondsPerQuestion = 15,
                totalExamSeconds = examDurationSec,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = examDurationSec,
            ),
            targetMode = CubeAppMode.EXAM,
        )
    }

    private fun launchSession(session: CubeQuizSession, targetMode: CubeAppMode) {
        soundEngine.playTap()
        stopTimer()
        _uiState.update {
            it.copy(
                activeMode = targetMode,
                activeSession = session,
                latestResult = null,
                showingAnswerReview = false,
            )
        }
        startSessionTimer()
    }

    // ---------- ACTIVE QUIZ & EXAM ACTIONS ----------

    fun selectAnswerOption(optionIndex: Int) {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished || session.isPaused || optionIndex !in 0..3) return
        val q = session.currentQuestion ?: return

        if (session.isExam) {
            // In Exam mode: allow choosing/changing option freely without immediate reveal
            soundEngine.playTap()
            _uiState.update { st ->
                val s = st.activeSession ?: return@update st
                st.copy(
                    activeSession = s.copy(
                        selectedAnswers = s.selectedAnswers + (s.currentIndex to optionIndex),
                    ),
                )
            }
        } else {
            // In Quiz Challenge / Daily Quiz: lock answer & reveal instant feedback
            if (session.isCurrentRevealedInQuiz) return
            stopTimer()
            val isCorrect = optionIndex == q.correctIndex
            if (isCorrect) soundEngine.playCorrect() else soundEngine.playWrong()
            _uiState.update { st ->
                val s = st.activeSession ?: return@update st
                st.copy(
                    activeSession = s.copy(
                        selectedAnswers = s.selectedAnswers + (s.currentIndex to optionIndex),
                    ),
                )
            }
        }
    }

    fun nextQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        soundEngine.playTap()

        if (session.isExam) {
            if (session.currentIndex < session.questions.lastIndex) {
                _uiState.update { st ->
                    st.copy(activeSession = session.copy(currentIndex = session.currentIndex + 1))
                }
            }
        } else {
            stopTimer()
            val nextIdx = session.currentIndex + 1
            if (nextIdx >= session.questions.size) {
                finishAndGradeSession(session)
                return
            }
            _uiState.update { st ->
                st.copy(
                    activeSession = session.copy(
                        currentIndex = nextIdx,
                        remainingSeconds = session.secondsPerQuestion,
                    ),
                )
            }
            startSessionTimer()
        }
    }

    fun previousExamQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (!session.isExam || session.isFinished || session.currentIndex <= 0) return
        soundEngine.playTap()
        _uiState.update {
            it.copy(activeSession = session.copy(currentIndex = session.currentIndex - 1))
        }
    }

    fun jumpToExamQuestion(index: Int) {
        val session = _uiState.value.activeSession ?: return
        if (!session.isExam || session.isFinished) return
        val safe = index.coerceIn(0, session.questions.lastIndex)
        soundEngine.playTap()
        _uiState.update { it.copy(activeSession = session.copy(currentIndex = safe)) }
    }

    fun toggleMarkForReview() {
        val session = _uiState.value.activeSession ?: return
        if (!session.isExam || session.isFinished) return
        soundEngine.playTap()
        val idx = session.currentIndex
        val nextMarked = session.markedForReview.toMutableSet()
        if (idx in nextMarked) nextMarked.remove(idx) else nextMarked.add(idx)
        _uiState.update { it.copy(activeSession = session.copy(markedForReview = nextMarked)) }
    }

    fun submitExamTest() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        finishAndGradeSession(session)
    }

    fun toggleSessionPause() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        soundEngine.playTap()
        val nextPaused = !session.isPaused
        _uiState.update { it.copy(activeSession = session.copy(isPaused = nextPaused)) }
        if (nextPaused) {
            stopTimer()
        } else if (session.isExam || !session.isCurrentRevealedInQuiz) {
            startSessionTimer()
        }
    }

    fun exitActiveSessionToModeSetup() {
        soundEngine.playTap()
        stopTimer()
        _uiState.update {
            it.copy(
                activeSession = null,
                latestResult = null,
                showingAnswerReview = false,
            )
        }
    }

    // ---------- RESULT & REVIEW ACTIONS ----------

    fun openAnswerReview() {
        soundEngine.playTap()
        _uiState.update { it.copy(showingAnswerReview = true) }
    }

    fun closeAnswerReview() {
        soundEngine.playTap()
        _uiState.update { it.copy(showingAnswerReview = false) }
    }

    fun retryLastQuizOrExam() {
        val res = _uiState.value.latestResult ?: return
        when (res.kind) {
            CubeSessionKind.DAILY_QUIZ -> startDailyQuizChallenge()
            CubeSessionKind.EXAM_TEST -> startExamTest(res.tier ?: _uiState.value.selectedExamTier)
            CubeSessionKind.QUIZ_CHALLENGE -> {
                _uiState.update {
                    it.copy(
                        quizCount = res.totalQuestions,
                        quizTimeLimitSec = res.secondsPerQuestion,
                        quizQuestionType = res.questionType,
                        quizTierFilter = res.tier,
                    )
                }
                startQuizChallenge()
            }
        }
    }

    fun startNewQuizFromResult() {
        val res = _uiState.value.latestResult
        val targetMode = if (res?.kind == CubeSessionKind.EXAM_TEST) CubeAppMode.EXAM else CubeAppMode.QUIZ
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                activeMode = targetMode,
                activeSession = null,
                latestResult = null,
                showingAnswerReview = false,
            )
        }
    }

    fun backToCubeHomeFromResult() {
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                activeMode = CubeAppMode.LEARN,
                activeSession = null,
                latestResult = null,
                showingAnswerReview = false,
            )
        }
    }

    // ---------- GRADING & TIMER ----------

    private fun finishAndGradeSession(session: CubeQuizSession) {
        stopTimer()
        soundEngine.playVictory()
        val prevProfile = _uiState.value.profile
        val result = CubeGradingEngine.evaluateSession(
            session = session,
            previousBestScore = prevProfile.bestScore,
            currentUnlockedTierIndex = prevProfile.unlockedTierIndex,
        )

        val today = todayKey()
        val masteredNumbers = result.records
            .filter { it.isCorrect }
            .map { it.question.targetNumber }
            .toSet()

        val nextUnlocked = if (result.unlockedNextTier != null) {
            maxOf(prevProfile.unlockedTierIndex, result.unlockedNextTier.tierIndex)
        } else {
            prevProfile.unlockedTierIndex
        }
        val nextCompletedTiers = if (result.passedExam && result.tier != null) {
            prevProfile.completedTierIndices + result.tier.tierIndex
        } else {
            prevProfile.completedTierIndices
        }
        val nextDailyDates = if (result.kind == CubeSessionKind.DAILY_QUIZ) {
            prevProfile.completedDailyQuizDates + today
        } else {
            prevProfile.completedDailyQuizDates
        }
        val passedStreak = result.accuracyPercent >= 60
        val nextStreak = if (passedStreak) prevProfile.quizStreak + 1 else 0
        val historyEntry = CubeQuizHistoryItem(
            id = System.currentTimeMillis(),
            dateLabel = today,
            title = result.title,
            score = result.totalScore,
            correctCount = result.correctCount,
            totalQuestions = result.totalQuestions,
            accuracyPercent = result.accuracyPercent,
            timeTakenSec = result.totalTimeTakenSec,
            xpEarned = result.xpEarned,
        )

        _uiState.update { st ->
            st.copy(
                todayDateKey = today,
                activeSession = null,
                latestResult = result,
                showingAnswerReview = false,
                selectedExamTier = result.unlockedNextTier ?: st.selectedExamTier,
                profile = prevProfile.copy(
                    learnedNumbers = prevProfile.learnedNumbers + masteredNumbers,
                    unlockedTierIndex = nextUnlocked,
                    completedTierIndices = nextCompletedTiers,
                    totalXp = prevProfile.totalXp + result.xpEarned,
                    bestScore = maxOf(prevProfile.bestScore, result.totalScore),
                    bestAccuracy = maxOf(prevProfile.bestAccuracy, result.accuracyPercent),
                    totalQuizzesCompleted = prevProfile.totalQuizzesCompleted + 1,
                    totalCorrect = prevProfile.totalCorrect + result.correctCount,
                    totalAttempted = prevProfile.totalAttempted + (result.correctCount + result.wrongCount),
                    quizStreak = nextStreak,
                    bestQuizStreak = maxOf(prevProfile.bestQuizStreak, nextStreak),
                    completedDailyQuizDates = nextDailyDates,
                    history = (listOf(historyEntry) + prevProfile.history).take(40),
                ),
            )
        }
        persistAsync()
    }

    private fun startSessionTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val latest = _uiState.value.activeSession ?: break
                if (latest.isFinished || latest.isPaused) break
                if (!latest.isExam && latest.isCurrentRevealedInQuiz) break

                val nextRemaining = (latest.remainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = latest.elapsedSeconds + 1

                if (nextRemaining <= 0) {
                    if (latest.isExam) {
                        val expired = latest.copy(remainingSeconds = 0, elapsedSeconds = nextElapsed)
                        finishAndGradeSession(expired)
                        break
                    } else {
                        // Quiz question timed out
                        soundEngine.playWrong()
                        _uiState.update { st ->
                            val cur = st.activeSession ?: return@update st
                            st.copy(
                                activeSession = cur.copy(
                                    remainingSeconds = 0,
                                    elapsedSeconds = nextElapsed,
                                    timedOutIndices = cur.timedOutIndices + cur.currentIndex,
                                ),
                            )
                        }
                        break
                    }
                } else {
                    if ((!latest.isExam && nextRemaining <= 5) || (latest.isExam && nextRemaining <= 10)) {
                        soundEngine.playTimerTick()
                    }
                    _uiState.update { st ->
                        val cur = st.activeSession ?: return@update st
                        if (cur.isPaused || cur.isFinished) st
                        else st.copy(
                            activeSession = cur.copy(
                                remainingSeconds = nextRemaining,
                                elapsedSeconds = nextElapsed,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun pauseOnBackground() {
        pauseTimerIfRunning()
    }

    private fun pauseTimerIfRunning() {
        val session = _uiState.value.activeSession ?: return
        if (!session.isFinished && !session.isPaused) {
            stopTimer()
            _uiState.update { it.copy(activeSession = session.copy(isPaused = true)) }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun persistAsync() {
        val cur = _uiState.value
        viewModelScope.launch {
            storage.save(CubeMasterSaveData(profile = cur.profile, settings = cur.settings))
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        soundEngine.release()
    }

    companion object {
        private fun todayKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
