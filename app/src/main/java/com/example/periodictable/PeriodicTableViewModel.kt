package com.example.periodictable

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.periodictable.data.PeriodicTableRepository
import com.example.periodictable.engine.ChemistryQuizGenerator
import com.example.periodictable.model.ChemQuizAnswerRecord
import com.example.periodictable.model.ChemQuizDifficulty
import com.example.periodictable.model.ChemQuizSession
import com.example.periodictable.model.ChemQuizTopic
import com.example.periodictable.model.ElementCategory
import com.example.periodictable.model.PeriodicLanguage
import com.example.periodictable.model.PeriodicMasterTab
import com.example.periodictable.model.PeriodicPropertyFilter
import com.example.periodictable.model.PeriodicTableProgress
import com.example.periodictable.model.PeriodicTableUiState
import kotlinx.coroutines.Dispatchers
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

class PeriodicTableViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PeriodicTableRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PeriodicTableUiState(todayDateKey = todayKey()))
    val uiState: StateFlow<PeriodicTableUiState> = _uiState.asStateFlow()

    private var quizTimerJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val elements = repository.loadAllElements()
            val progress = repository.loadProgress()
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    elements = elements,
                    progress = progress,
                    todayDateKey = todayKey(),
                )
            }
        }
    }

    fun openTab(tab: PeriodicMasterTab) {
        if (tab != PeriodicMasterTab.QUIZ) {
            cancelTimer()
        }
        _uiState.update {
            it.copy(
                activeTab = tab,
                detailAtomicNumber = null,
            )
        }
    }

    fun selectCategory(category: ElementCategory?) {
        _uiState.update { cur ->
            val next = if (cur.selectedCategory == category) null else category
            cur.copy(selectedCategory = next)
        }
    }

    fun selectPropertyFilter(filter: PeriodicPropertyFilter) {
        _uiState.update { it.copy(selectedPropertyFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query.take(40)) }
    }

    fun toggleGridOrListMode() {
        _uiState.update { it.copy(isGridTableMode = !it.isGridTableMode) }
    }

    fun adjustTableZoom(delta: Float) {
        _uiState.update {
            it.copy(tableZoom = (it.tableZoom + delta).coerceIn(0.68f, 1.45f))
        }
    }

    fun resetTableZoom() {
        _uiState.update { it.copy(tableZoom = 1.0f) }
    }

    fun selectSpotlightElement(atomicNumber: Int) {
        _uiState.update { it.copy(spotlightAtomicNumber = atomicNumber.coerceIn(1, 118)) }
    }

    fun openElementDetail(atomicNumber: Int) {
        val clamped = atomicNumber.coerceIn(1, 118)
        _uiState.update {
            it.copy(
                spotlightAtomicNumber = clamped,
                detailAtomicNumber = clamped,
            )
        }
    }

    fun closeElementDetail() {
        _uiState.update { it.copy(detailAtomicNumber = null) }
    }

    fun stepDetailElement(delta: Int) {
        val current = _uiState.value.detailAtomicNumber ?: return
        val next = ((current - 1 + delta + 118) % 118) + 1
        _uiState.update {
            it.copy(
                spotlightAtomicNumber = next,
                detailAtomicNumber = next,
            )
        }
    }

    fun openCompareWithElement(atomicNumber: Int) {
        _uiState.update { cur ->
            val second = if (cur.compareSecondAtomicNumber == atomicNumber) {
                if (atomicNumber == 6) 8 else 6
            } else {
                cur.compareSecondAtomicNumber
            }
            cur.copy(
                activeTab = PeriodicMasterTab.COMPARE,
                detailAtomicNumber = null,
                compareFirstAtomicNumber = atomicNumber,
                compareSecondAtomicNumber = second,
            )
        }
    }

    fun setCompareElements(first: Int, second: Int) {
        _uiState.update {
            it.copy(
                compareFirstAtomicNumber = first.coerceIn(1, 118),
                compareSecondAtomicNumber = second.coerceIn(1, 118),
            )
        }
    }

    fun swapCompareElements() {
        _uiState.update {
            it.copy(
                compareFirstAtomicNumber = it.compareSecondAtomicNumber,
                compareSecondAtomicNumber = it.compareFirstAtomicNumber,
            )
        }
    }

    fun toggleFavorite(atomicNumber: Int) {
        val curProgress = _uiState.value.progress
        val nextFavs = if (atomicNumber in curProgress.favoriteElements) {
            curProgress.favoriteElements - atomicNumber
        } else {
            curProgress.favoriteElements + atomicNumber
        }
        val added = atomicNumber in nextFavs
        updateAndSaveProgress(
            next = curProgress.copy(favoriteElements = nextFavs),
            toast = if (added) "Added to Favourites ❤️" else "Removed from Favourites",
        )
    }

    fun toggleRevised(atomicNumber: Int) {
        val curProgress = _uiState.value.progress
        val nextRev = if (atomicNumber in curProgress.revisedElements) {
            curProgress.revisedElements - atomicNumber
        } else {
            curProgress.revisedElements + atomicNumber
        }
        val marked = atomicNumber in nextRev
        updateAndSaveProgress(
            next = curProgress.copy(revisedElements = nextRev),
            toast = if (marked) "Marked as Revised ✓ (${nextRev.size}/118)" else "Unmarked from Revised",
        )
    }

    fun toggleDarkMode() {
        val cur = _uiState.value.progress
        updateAndSaveProgress(cur.copy(isDarkMode = !cur.isDarkMode))
    }

    fun selectLanguage(lang: PeriodicLanguage) {
        val cur = _uiState.value.progress
        updateAndSaveProgress(cur.copy(language = lang))
    }

    fun cycleLanguage() {
        val curLang = _uiState.value.progress.language
        val entries = PeriodicLanguage.entries
        val next = entries[(curLang.ordinal + 1) % entries.size]
        selectLanguage(next)
    }

    // Revision Mode actions
    fun flipRevisionCard() {
        _uiState.update { it.copy(revisionFlipped = !it.revisionFlipped) }
    }

    fun stepRevisionCard(delta: Int, deckSize: Int) {
        if (deckSize <= 0) return
        _uiState.update { cur ->
            val nextIdx = (cur.revisionIndex + delta + deckSize) % deckSize
            cur.copy(revisionIndex = nextIdx, revisionFlipped = false)
        }
    }

    fun toggleRevisionFavoritesOnly() {
        _uiState.update {
            it.copy(
                revisionOnlyFavorites = !it.revisionOnlyFavorites,
                revisionIndex = 0,
                revisionFlipped = false,
            )
        }
    }

    // Quiz Setup & Execution
    fun selectQuizDifficulty(difficulty: ChemQuizDifficulty) {
        _uiState.update { it.copy(selectedQuizDifficulty = difficulty) }
    }

    fun selectQuizTopic(topic: ChemQuizTopic) {
        _uiState.update { it.copy(selectedQuizTopic = topic) }
    }

    fun startQuiz(
        difficulty: ChemQuizDifficulty = _uiState.value.selectedQuizDifficulty,
        topic: ChemQuizTopic = _uiState.value.selectedQuizTopic,
    ) {
        val elements = _uiState.value.elements
        if (elements.size < 4) return
        val questions = ChemistryQuizGenerator.generateQuiz(
            elements = elements,
            difficulty = difficulty,
            topic = topic,
            count = difficulty.questionCount,
        )
        if (questions.isEmpty()) return

        val session = ChemQuizSession(
            titleEn = "${difficulty.labelEn} • ${topic.labelEn}",
            titleHi = "${difficulty.labelHi} • ${topic.labelHi}",
            difficulty = difficulty,
            topic = topic,
            isDailyChallenge = false,
            questions = questions,
            currentIndex = 0,
            remainingSeconds = 15,
            secondsPerQuestion = 15,
        )
        _uiState.update {
            it.copy(
                activeTab = PeriodicMasterTab.QUIZ,
                detailAtomicNumber = null,
                activeQuiz = session,
            )
        }
        startQuestionTimer()
    }

    fun startDailyChallenge() {
        val state = _uiState.value
        if (state.elements.size < 4) return
        val date = todayKey()
        val questions = ChemistryQuizGenerator.generateDailyChallenge(state.elements, date)
        if (questions.isEmpty()) return

        val session = ChemQuizSession(
            titleEn = "Daily Chemistry Challenge",
            titleHi = "दैनिक रसायन विज्ञान चुनौती",
            difficulty = ChemQuizDifficulty.MODERATE,
            topic = ChemQuizTopic.MIXED,
            isDailyChallenge = true,
            questions = questions,
            currentIndex = 0,
            remainingSeconds = 15,
            secondsPerQuestion = 15,
        )
        _uiState.update {
            it.copy(
                activeTab = PeriodicMasterTab.QUIZ,
                detailAtomicNumber = null,
                todayDateKey = date,
                activeQuiz = session,
            )
        }
        startQuestionTimer()
    }

    fun selectQuizOption(optionIndex: Int) {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished || session.isAnswered || session.isPaused) return
        val q = session.currentQuestion ?: return
        cancelTimer()

        val isCorrect = optionIndex == q.correctIndex
        val spent = (session.secondsPerQuestion - session.remainingSeconds).coerceIn(1, session.secondsPerQuestion)
        val record = ChemQuizAnswerRecord(
            question = q,
            selectedIndex = optionIndex,
            isCorrect = isCorrect,
            timeSpentSec = spent,
        )
        _uiState.update { cur ->
            cur.copy(
                activeQuiz = session.copy(
                    selectedOptionIndex = optionIndex,
                    records = session.records + record,
                ),
            )
        }
    }

    fun nextQuizQuestion() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished || !session.isAnswered) return
        val nextIdx = session.currentIndex + 1
        if (nextIdx >= session.questions.size) {
            finishQuiz(session)
        } else {
            _uiState.update { cur ->
                cur.copy(
                    activeQuiz = session.copy(
                        currentIndex = nextIdx,
                        remainingSeconds = session.secondsPerQuestion,
                        selectedOptionIndex = null,
                        isTimedOut = false,
                    ),
                )
            }
            startQuestionTimer()
        }
    }

    fun toggleQuizPause() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished) return
        val nowPaused = !session.isPaused
        _uiState.update { it.copy(activeQuiz = session.copy(isPaused = nowPaused)) }
        if (nowPaused) {
            cancelTimer()
        } else if (!session.isAnswered) {
            startQuestionTimer()
        }
    }

    fun toggleWrongAnswerReview() {
        val session = _uiState.value.activeQuiz ?: return
        _uiState.update { it.copy(activeQuiz = session.copy(showWrongReview = !session.showWrongReview)) }
    }

    fun retryLastQuiz() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isDailyChallenge) {
            startDailyChallenge()
        } else {
            startQuiz(session.difficulty, session.topic)
        }
    }

    fun exitActiveQuiz() {
        cancelTimer()
        _uiState.update { it.copy(activeQuiz = null) }
    }

    fun pauseOnBackground() {
        val session = _uiState.value.activeQuiz
        if (session != null && !session.isFinished && !session.isPaused) {
            cancelTimer()
            _uiState.update { it.copy(activeQuiz = session.copy(isPaused = true)) }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun startQuestionTimer() {
        cancelTimer()
        quizTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeQuiz ?: break
                if (session.isFinished || session.isPaused || session.isAnswered) break
                val nextSec = session.remainingSeconds - 1
                if (nextSec <= 0) {
                    handleTimeout(session)
                    break
                } else {
                    _uiState.update { cur ->
                        val active = cur.activeQuiz ?: return@update cur
                        if (active.currentIndex != session.currentIndex || active.isAnswered) return@update cur
                        cur.copy(activeQuiz = active.copy(remainingSeconds = nextSec))
                    }
                }
            }
        }
    }

    private fun handleTimeout(session: ChemQuizSession) {
        val q = session.currentQuestion ?: return
        val record = ChemQuizAnswerRecord(
            question = q,
            selectedIndex = null,
            isCorrect = false,
            timeSpentSec = session.secondsPerQuestion,
        )
        _uiState.update { cur ->
            val active = cur.activeQuiz ?: return@update cur
            if (active.currentIndex != session.currentIndex || active.isAnswered) return@update cur
            cur.copy(
                activeQuiz = active.copy(
                    remainingSeconds = 0,
                    isTimedOut = true,
                    records = active.records + record,
                ),
            )
        }
    }

    private fun finishQuiz(session: ChemQuizSession) {
        cancelTimer()
        val finished = session.copy(isFinished = true)
        val curProgress = _uiState.value.progress
        val today = todayKey()
        val nextProgress = curProgress.copy(
            quizBestScore = maxOf(curProgress.quizBestScore, finished.scorePoints),
            quizBestAccuracy = maxOf(curProgress.quizBestAccuracy, finished.percentage),
            quizTotalCorrect = curProgress.quizTotalCorrect + finished.correctCount,
            quizTotalAttempted = curProgress.quizTotalAttempted + finished.questions.size,
            quizzesCompleted = curProgress.quizzesCompleted + 1,
            dailyChallengeDate = if (finished.isDailyChallenge) today else curProgress.dailyChallengeDate,
            dailyChallengeBestScore = if (finished.isDailyChallenge) {
                maxOf(curProgress.dailyChallengeBestScore, finished.scorePoints)
            } else {
                curProgress.dailyChallengeBestScore
            },
        )
        _uiState.update {
            it.copy(
                activeQuiz = finished,
                progress = nextProgress,
                todayDateKey = today,
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(nextProgress)
        }
    }

    private fun updateAndSaveProgress(
        next: PeriodicTableProgress,
        toast: String? = null,
    ) {
        _uiState.update {
            it.copy(
                progress = next,
                toastMessage = toast ?: it.toastMessage,
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(next)
        }
    }

    private fun cancelTimer() {
        quizTimerJob?.cancel()
        quizTimerJob = null
    }

    override fun onCleared() {
        cancelTimer()
        super.onCleared()
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
