package com.example.squaremaster

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.squaremaster.audio.SquareSoundEngine
import com.example.squaremaster.data.SquareMasterSaveData
import com.example.squaremaster.data.SquareMasterStorage
import com.example.squaremaster.model.SquareAppTab
import com.example.squaremaster.model.SquareLearnFilter
import com.example.squaremaster.model.SquareLevelTier
import com.example.squaremaster.model.SquareMasterUiState
import com.example.squaremaster.model.SquarePracticeState
import com.example.squaremaster.model.SquareQuestionGenerator
import com.example.squaremaster.model.SquareTestAnswerRecord
import com.example.squaremaster.model.SquareTestState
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

class SquareMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val storage = SquareMasterStorage(appContext)
    val soundEngine = SquareSoundEngine(appContext)

    private val _uiState = MutableStateFlow(
        SquareMasterUiState(
            todayDateKey = todayKey(),
            practice = SquarePracticeState(
                currentQuestion = SquareQuestionGenerator.createQuestion((1..20).random()),
            ),
        ),
    )
    val uiState: StateFlow<SquareMasterUiState> = _uiState.asStateFlow()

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

    fun selectTab(tab: SquareAppTab) {
        soundEngine.playTap()
        if (tab != SquareAppTab.TEST) {
            pauseTestTimerIfRunning()
        }
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectLearnFilter(filter: SquareLearnFilter) {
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
            val updatedProfile = st.profile.copy(
                lastStudiedNumber = safeNum,
                learnedNumbers = st.profile.learnedNumbers + safeNum,
            )
            st.copy(detailNumber = safeNum, profile = updatedProfile)
        }
        persistAsync()
    }

    fun closeNumberDetail() {
        soundEngine.playTap()
        _uiState.update { it.copy(detailNumber = null) }
    }

    fun stepDetailNumber(delta: Int) {
        val current = _uiState.value.detailNumber ?: return
        val next = (current + delta).coerceIn(1, 100)
        if (next != current) {
            openNumberDetail(next)
        }
    }

    fun toggleFavorite(number: Int) {
        val safeNum = number.coerceIn(1, 100)
        soundEngine.playTap()
        _uiState.update { st ->
            val nextFavs = st.profile.favoriteNumbers.toMutableSet()
            val added = if (safeNum in nextFavs) {
                nextFavs.remove(safeNum)
                false
            } else {
                nextFavs.add(safeNum)
                true
            }
            st.copy(
                profile = st.profile.copy(favoriteNumbers = nextFavs),
                toastMessage = if (added) "Added $safeNum² to Favorites" else "Removed $safeNum² from Favorites",
            )
        }
        persistAsync()
    }

    fun toggleLearned(number: Int) {
        val safeNum = number.coerceIn(1, 100)
        soundEngine.playTap()
        _uiState.update { st ->
            val nextLearned = st.profile.learnedNumbers.toMutableSet()
            if (safeNum in nextLearned) nextLearned.remove(safeNum) else nextLearned.add(safeNum)
            st.copy(profile = st.profile.copy(learnedNumbers = nextLearned))
        }
        persistAsync()
    }

    fun continueLearning() {
        val nextNum = _uiState.value.profile.nextRecommendedNumber
        openNumberDetail(nextNum)
    }

    fun showToast(message: String) {
        soundEngine.playTap()
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun toggleSound() {
        val nextEnabled = !_uiState.value.settings.soundEnabled
        soundEngine.soundEnabled = nextEnabled
        if (nextEnabled) soundEngine.playTap()
        _uiState.update { it.copy(settings = it.settings.copy(soundEnabled = nextEnabled)) }
        persistAsync()
    }

    fun toggleDarkMode() {
        soundEngine.playTap()
        _uiState.update { it.copy(settings = it.settings.copy(isDarkMode = !it.settings.isDarkMode)) }
        persistAsync()
    }

    // ---------- PRACTICE MODE ----------

    fun selectPracticeTier(tier: SquareLevelTier?) {
        soundEngine.playTap()
        val range = tier?.range ?: (1..100)
        val q = SquareQuestionGenerator.createQuestion(range.random())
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
        val st = _uiState.value
        val p = st.practice
        if (p.isRevealed || optionIndex !in 0..3) return
        val isCorrect = optionIndex == p.currentQuestion.correctIndex
        if (isCorrect) soundEngine.playCorrect() else soundEngine.playWrong()

        val nextScore = p.score + if (isCorrect) 10 else 0
        val nextStreak = if (isCorrect) p.streak + 1 else 0
        val nextBestStreak = maxOf(p.bestRunStreak, nextStreak)
        val num = p.currentQuestion.entry.number

        _uiState.update { cur ->
            val updatedProfile = cur.profile.copy(
                practiceBestScore = maxOf(cur.profile.practiceBestScore, nextScore),
                totalCorrect = cur.profile.totalCorrect + if (isCorrect) 1 else 0,
                totalAttempted = cur.profile.totalAttempted + 1,
                learnedNumbers = if (isCorrect) cur.profile.learnedNumbers + num else cur.profile.learnedNumbers,
                lastStudiedNumber = num,
            )
            cur.copy(
                profile = updatedProfile,
                practice = p.copy(
                    selectedOptionIndex = optionIndex,
                    score = nextScore,
                    streak = nextStreak,
                    bestRunStreak = nextBestStreak,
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
        if (range.first != range.last && nextNum == p.currentQuestion.entry.number) {
            nextNum = if (nextNum < range.last) nextNum + 1 else range.first
        }
        _uiState.update {
            it.copy(
                practice = p.copy(
                    currentQuestion = SquareQuestionGenerator.createQuestion(nextNum),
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
                practice = SquarePracticeState(
                    selectedTier = tier,
                    currentQuestion = SquareQuestionGenerator.createQuestion(range.random()),
                ),
            )
        }
    }

    // ---------- TEST MODE & DAILY SQUARE CHALLENGE ----------

    fun selectTestLength(length: Int) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedTestLength = length.coerceIn(10, 50)) }
    }

    fun selectTestTier(tier: SquareLevelTier?) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedTestTier = tier) }
    }

    fun startTestMode() {
        soundEngine.playTap()
        val st = _uiState.value
        val range = st.selectedTestTier?.range ?: (1..100)
        val count = st.selectedTestLength
        val questions = SquareQuestionGenerator.buildQuestionDeck(range = range, count = count)
        val title = if (st.selectedTestTier == null) {
            "Square Test ($count Qs)"
        } else {
            "${st.selectedTestTier.title} Test ($count Qs)"
        }
        launchTimedTest(
            SquareTestState(
                isDailyChallenge = false,
                title = title,
                questionCount = questions.size,
                selectedTier = st.selectedTestTier,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = SECONDS_PER_QUESTION,
            ),
        )
    }

    fun startDailySquareChallenge() {
        soundEngine.playTap()
        val today = todayKey()
        val questions = SquareQuestionGenerator.buildDailyChallengeDeck(today)
        launchTimedTest(
            SquareTestState(
                isDailyChallenge = true,
                title = "Daily Square Challenge",
                questionCount = questions.size,
                selectedTier = null,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = SECONDS_PER_QUESTION,
            ),
        )
    }

    private fun launchTimedTest(testState: SquareTestState) {
        stopTimer()
        _uiState.update {
            it.copy(
                activeTab = SquareAppTab.TEST,
                activeTest = testState,
            )
        }
        startTestTimer()
    }

    fun submitTestAnswer(optionIndex: Int) {
        val test = _uiState.value.activeTest ?: return
        if (test.isFinished || test.isPaused || test.isRevealed) return
        val q = test.currentQuestion ?: return
        if (optionIndex !in 0..3) return

        stopTimer()
        val isCorrect = optionIndex == q.correctIndex
        if (isCorrect) soundEngine.playCorrect() else soundEngine.playWrong()

        val record = SquareTestAnswerRecord(
            question = q,
            selectedOptionIndex = optionIndex,
            isCorrect = isCorrect,
            isTimedOut = false,
        )
        val updatedTest = test.copy(
            selectedOptionIndex = optionIndex,
            isTimedOut = false,
            score = test.score + if (isCorrect) 10 else 0,
            correctCount = test.correctCount + if (isCorrect) 1 else 0,
            wrongCount = test.wrongCount + if (isCorrect) 0 else 1,
            records = test.records + record,
        )
        _uiState.update { st ->
            val p = st.profile
            st.copy(
                activeTest = updatedTest,
                profile = p.copy(
                    totalCorrect = p.totalCorrect + if (isCorrect) 1 else 0,
                    totalAttempted = p.totalAttempted + 1,
                    learnedNumbers = if (isCorrect) p.learnedNumbers + q.entry.number else p.learnedNumbers,
                ),
            )
        }
    }

    private fun handleTestTimeout() {
        val test = _uiState.value.activeTest ?: return
        if (test.isFinished || test.isPaused || test.isRevealed) return
        val q = test.currentQuestion ?: return

        stopTimer()
        soundEngine.playWrong()

        val record = SquareTestAnswerRecord(
            question = q,
            selectedOptionIndex = null,
            isCorrect = false,
            isTimedOut = true,
        )
        val updatedTest = test.copy(
            remainingSeconds = 0,
            selectedOptionIndex = null,
            isTimedOut = true,
            timedOutCount = test.timedOutCount + 1,
            records = test.records + record,
        )
        _uiState.update { st ->
            st.copy(
                activeTest = updatedTest,
                profile = st.profile.copy(totalAttempted = st.profile.totalAttempted + 1),
            )
        }
    }

    fun nextTestQuestion() {
        val test = _uiState.value.activeTest ?: return
        if (test.isFinished) return
        soundEngine.playTap()
        stopTimer()

        val nextIdx = test.currentIndex + 1
        if (nextIdx >= test.questions.size) {
            finishTest(test)
            return
        }

        _uiState.update {
            it.copy(
                activeTest = test.copy(
                    currentIndex = nextIdx,
                    remainingSeconds = SECONDS_PER_QUESTION,
                    selectedOptionIndex = null,
                    isTimedOut = false,
                ),
            )
        }
        startTestTimer()
    }

    private fun finishTest(test: SquareTestState) {
        stopTimer()
        soundEngine.playVictory()
        val accuracy = test.accuracyPercent
        val today = todayKey()

        _uiState.update { st ->
            val prev = st.profile
            val nextDailyDates = prev.completedDailyDates.toMutableSet()
            var nextDailyStreak = prev.dailyStreak
            if (test.isDailyChallenge && today !in nextDailyDates) {
                nextDailyDates += today
                nextDailyStreak += 1
            }
            st.copy(
                todayDateKey = today,
                activeTest = test.copy(isFinished = true, isPaused = false),
                profile = prev.copy(
                    testBestScore = maxOf(prev.testBestScore, test.score),
                    testBestAccuracy = maxOf(prev.testBestAccuracy, accuracy),
                    completedDailyDates = nextDailyDates,
                    dailyStreak = nextDailyStreak,
                ),
            )
        }
        persistAsync()
    }

    fun toggleTestPause() {
        val test = _uiState.value.activeTest ?: return
        if (test.isFinished) return
        soundEngine.playTap()
        val nextPaused = !test.isPaused
        _uiState.update { it.copy(activeTest = test.copy(isPaused = nextPaused)) }
        if (nextPaused) {
            stopTimer()
        } else if (!test.isRevealed) {
            startTestTimer()
        }
    }

    fun exitActiveTest() {
        soundEngine.playTap()
        stopTimer()
        _uiState.update { it.copy(activeTest = null) }
        persistAsync()
    }

    fun pauseOnBackground() {
        pauseTestTimerIfRunning()
    }

    private fun pauseTestTimerIfRunning() {
        val test = _uiState.value.activeTest ?: return
        if (!test.isFinished && !test.isPaused) {
            stopTimer()
            _uiState.update { it.copy(activeTest = test.copy(isPaused = true)) }
        }
    }

    private fun startTestTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val latest = _uiState.value.activeTest ?: break
                if (latest.isFinished || latest.isPaused || latest.isRevealed) break
                val nextSec = (latest.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSec <= 0) {
                    handleTestTimeout()
                    break
                } else {
                    if (nextSec <= 5) soundEngine.playTimerTick()
                    _uiState.update { st ->
                        val cur = st.activeTest ?: return@update st
                        if (cur.isRevealed || cur.isPaused || cur.isFinished) st
                        else st.copy(activeTest = cur.copy(remainingSeconds = nextSec))
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun persistAsync() {
        val cur = _uiState.value
        viewModelScope.launch {
            storage.save(SquareMasterSaveData(profile = cur.profile, settings = cur.settings))
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        soundEngine.release()
    }

    companion object {
        const val SECONDS_PER_QUESTION = 15

        private fun todayKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
