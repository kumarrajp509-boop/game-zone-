package com.example.scienceclass9

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.scienceclass9.data.ScienceClass9Repository
import com.example.scienceclass9.model.Sci9AnswerRecord
import com.example.scienceclass9.model.Sci9Progress
import com.example.scienceclass9.model.Sci9QuizItem
import com.example.scienceclass9.model.Sci9QuizSession
import com.example.scienceclass9.model.Sci9ReaderSection
import com.example.scienceclass9.model.Sci9Subject
import com.example.scienceclass9.model.Sci9Tab
import com.example.scienceclass9.model.Sci9UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScienceClass9ViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScienceClass9Repository(application.applicationContext)

    private val _uiState = MutableStateFlow(Sci9UiState())
    val uiState: StateFlow<Sci9UiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadBookDatabase()
    }

    private fun loadBookDatabase() {
        viewModelScope.launch {
            runCatching {
                val chapters = repository.loadAllChapters()
                val progress = repository.loadProgress()
                val checklists = chapters.associate { it.id to ScienceClass9Engine.evaluateChapterChecklist(it) }
                val report = ScienceClass9Engine.buildCompletionReport(chapters, checklists)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = null,
                        chapters = chapters,
                        checklistsByChapter = checklists,
                        completionReport = report,
                        revisionChapterId = chapters.firstOrNull { c -> !c.isArchived }?.id,
                        progress = progress,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = "कक्षा 9 विज्ञान पुस्तक लोड करने में त्रुटि: ${err.message ?: "अज्ञात"}",
                    )
                }
            }
        }
    }

    fun selectTab(tab: Sci9Tab) {
        _uiState.update { it.copy(activeTab = tab, openedChapterId = null) }
    }

    fun selectSubjectFilter(subject: Sci9Subject?) {
        _uiState.update { it.copy(selectedSubjectFilter = subject) }
    }

    fun toggleArchivedVisibility() {
        _uiState.update { it.copy(showArchivedSection = !it.showArchivedSection) }
    }

    fun openChapter(chapterId: String, section: Sci9ReaderSection = Sci9ReaderSection.OVERVIEW) {
        _uiState.update {
            it.copy(
                openedChapterId = chapterId,
                activeReaderSection = section,
                hideDiagramLabelsForPractice = false,
            )
        }
    }

    fun closeChapter() {
        _uiState.update { it.copy(openedChapterId = null) }
    }

    fun selectReaderSection(section: Sci9ReaderSection) {
        _uiState.update { it.copy(activeReaderSection = section) }
    }

    fun toggleDiagramLabelPractice() {
        _uiState.update { it.copy(hideDiagramLabelsForPractice = !it.hideDiagramLabelsForPractice) }
    }

    fun toggleChapterCompleted(chapterId: String) {
        val current = _uiState.value.progress
        val nextSet = current.completedChapterIds.toMutableSet()
        val msg = if (chapterId in nextSet) {
            nextSet.remove(chapterId)
            "अध्याय को अपूर्ण चिह्नित किया गया।"
        } else {
            nextSet.add(chapterId)
            "शाबाश! अध्याय पूर्ण रूप से पढ़ा हुआ चिह्नित किया गया।"
        }
        updateAndSaveProgress(current.copy(completedChapterIds = nextSet), msg)
    }

    fun toggleChapterBookmark(chapterId: String) {
        val current = _uiState.value.progress
        val nextSet = current.bookmarkedChapterIds.toMutableSet()
        val msg = if (chapterId in nextSet) {
            nextSet.remove(chapterId)
            "अध्याय बुकमार्क से हटाया गया।"
        } else {
            nextSet.add(chapterId)
            "अध्याय बुकमार्क में सहेजा गया।"
        }
        updateAndSaveProgress(current.copy(bookmarkedChapterIds = nextSet), msg)
    }

    fun toggleQuestionBookmark(questionId: String) {
        val current = _uiState.value.progress
        val nextSet = current.bookmarkedQuestionIds.toMutableSet()
        val msg = if (questionId in nextSet) {
            nextSet.remove(questionId)
            "प्रश्न बुकमार्क से हटाया गया।"
        } else {
            nextSet.add(questionId)
            "प्रश्न बुकमार्क में सहेजा गया।"
        }
        updateAndSaveProgress(current.copy(bookmarkedQuestionIds = nextSet), msg)
    }

    fun selectRevisionChapter(chapterId: String) {
        _uiState.update { it.copy(revisionChapterId = chapterId) }
    }

    fun updateSearchQuery(query: String) {
        val hits = ScienceClass9Engine.searchBook(_uiState.value.chapters, query)
        _uiState.update { it.copy(searchQuery = query, searchHits = hits) }
    }

    fun toggleDarkMode() {
        val current = _uiState.value.progress
        updateAndSaveProgress(current.copy(isDarkMode = !current.isDarkMode))
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // --- Interactive Quiz Engine (Chapter / Subject / Full-Book / A-R / Wrong Retry) ---

    fun startChapterQuiz(chapterId: String) {
        val ch = _uiState.value.chapters.firstOrNull { it.id == chapterId } ?: return
        val items = ScienceClass9Engine.selectQuizQuestions(
            chapters = _uiState.value.chapters,
            chapterId = chapterId,
            maxCount = 20,
        )
        launchQuizSession(title = "अध्याय ${ch.chapterNumber} टेस्ट: ${ch.title}", items = items, chapterId = ch.id, subject = ch.subject)
    }

    fun startSubjectQuiz(subject: Sci9Subject?) {
        val items = ScienceClass9Engine.selectQuizQuestions(
            chapters = _uiState.value.chapters,
            subject = subject,
            maxCount = 20,
        )
        val title = if (subject == null) "संपूर्ण कक्षा 9 विज्ञान मेगा टेस्ट" else "${subject.titleHindi} विषय टेस्ट"
        launchQuizSession(title = title, items = items, subject = subject)
    }

    fun startAssertionReasonDrill() {
        val items = ScienceClass9Engine.selectQuizQuestions(
            chapters = _uiState.value.chapters,
            assertionReasonOnly = true,
            maxCount = 15,
        )
        launchQuizSession(title = "अभिकथन-कारण (Assertion-Reason) टेस्ट", items = items)
    }

    fun startWrongQuestionsQuiz() {
        val wrongIds = _uiState.value.progress.wrongQuestionIds
        val allItems = ScienceClass9Engine.extractQuizItems(_uiState.value.chapters)
        val items = allItems.filter { it.id in wrongIds }.shuffled()
        if (items.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "कोई गलत प्रश्न शेष नहीं है—आपका अभ्यास शानदार है!") }
            return
        }
        launchQuizSession(title = "गलत प्रश्नों का पुनः अभ्यास", items = items)
    }

    private fun launchQuizSession(
        title: String,
        items: List<Sci9QuizItem>,
        chapterId: String? = null,
        subject: Sci9Subject? = null,
    ) {
        if (items.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "इस श्रेणी में प्रश्न उपलब्ध नहीं हैं।") }
            return
        }
        stopTimer()
        _uiState.update {
            it.copy(
                activeQuiz = Sci9QuizSession(
                    titleHindi = title,
                    chapterId = chapterId,
                    subject = subject,
                    items = items,
                    secondsRemaining = Sci9QuizSession.SECONDS_PER_QUESTION,
                ),
            )
        }
        startQuestionTimer()
    }

    fun selectQuizOption(optionIndex: Int) {
        val session = _uiState.value.activeQuiz ?: return
        if (session.isFinished || session.isCurrentAnswered || session.isPaused) return
        val item = session.currentItem ?: return
        stopTimer()
        val spent = (Sci9QuizSession.SECONDS_PER_QUESTION - session.secondsRemaining).coerceAtLeast(1)
        val record = Sci9AnswerRecord(
            item = item,
            selectedIndex = optionIndex,
            timedOut = false,
            timeSpentSec = spent,
        )
        _uiState.update {
            it.copy(
                activeQuiz = session.copy(
                    selectedOptionIndex = optionIndex,
                    isCurrentAnswered = true,
                    answers = session.answers + record,
                    totalTimeSpentSec = session.totalTimeSpentSec + spent,
                ),
            )
        }
    }

    fun nextQuizQuestion() {
        val session = _uiState.value.activeQuiz ?: return
        if (!session.isCurrentAnswered) return
        val nextIdx = session.currentIndex + 1
        if (nextIdx >= session.items.size) {
            finishQuizSession(session)
        } else {
            _uiState.update {
                it.copy(
                    activeQuiz = session.copy(
                        currentIndex = nextIdx,
                        selectedOptionIndex = null,
                        isCurrentAnswered = false,
                        secondsRemaining = Sci9QuizSession.SECONDS_PER_QUESTION,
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
        if (nowPaused) stopTimer()
        _uiState.update { it.copy(activeQuiz = session.copy(isPaused = nowPaused)) }
        if (!nowPaused && !session.isCurrentAnswered) {
            startQuestionTimer()
        }
    }

    fun pauseOnBackground() {
        val session = _uiState.value.activeQuiz ?: return
        if (!session.isFinished && !session.isPaused) {
            stopTimer()
            _uiState.update { it.copy(activeQuiz = session.copy(isPaused = true)) }
        }
    }

    fun exitQuiz() {
        stopTimer()
        _uiState.update { it.copy(activeQuiz = null) }
    }

    fun retryWrongFromLastQuiz() {
        val session = _uiState.value.activeQuiz ?: return
        val wrongItems = session.answers.filter { !it.isCorrect }.map { it.item }
        if (wrongItems.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "सभी उत्तर सही थे—पुनः अभ्यास की आवश्यकता नहीं!") }
            return
        }
        launchQuizSession(title = "गलत प्रश्नों का पुनः प्रयास", items = wrongItems.shuffled())
    }

    private fun startQuestionTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeQuiz ?: break
                if (session.isFinished || session.isCurrentAnswered || session.isPaused) break
                val nextSec = session.secondsRemaining - 1
                if (nextSec <= 0) {
                    val item = session.currentItem ?: break
                    val record = Sci9AnswerRecord(
                        item = item,
                        selectedIndex = null,
                        timedOut = true,
                        timeSpentSec = Sci9QuizSession.SECONDS_PER_QUESTION,
                    )
                    _uiState.update {
                        it.copy(
                            activeQuiz = session.copy(
                                secondsRemaining = 0,
                                isCurrentAnswered = true,
                                selectedOptionIndex = null,
                                answers = session.answers + record,
                                totalTimeSpentSec = session.totalTimeSpentSec + Sci9QuizSession.SECONDS_PER_QUESTION,
                            ),
                        )
                    }
                    break
                } else {
                    _uiState.update {
                        it.copy(activeQuiz = session.copy(secondsRemaining = nextSec))
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun finishQuizSession(session: Sci9QuizSession) {
        stopTimer()
        val finished = session.copy(isFinished = true)
        val cur = _uiState.value.progress
        val nextWrong = cur.wrongQuestionIds.toMutableSet()
        finished.answers.forEach { rec ->
            if (rec.isCorrect) nextWrong.remove(rec.item.id) else nextWrong.add(rec.item.id)
        }
        val updatedCompletedChapters = cur.completedChapterIds.toMutableSet()
        if (finished.chapterId != null && finished.accuracyPercent >= 60) {
            updatedCompletedChapters.add(finished.chapterId)
        }
        val nextProgress = cur.copy(
            completedChapterIds = updatedCompletedChapters,
            wrongQuestionIds = nextWrong,
            quizzesCompleted = cur.quizzesCompleted + 1,
            totalAttempted = cur.totalAttempted + finished.answers.size,
            totalCorrect = cur.totalCorrect + finished.correctCount,
            bestAccuracy = maxOf(cur.bestAccuracy, finished.accuracyPercent),
            totalScore = cur.totalScore + finished.score,
        )
        _uiState.update { it.copy(activeQuiz = finished, progress = nextProgress) }
        viewModelScope.launch { repository.saveProgress(nextProgress) }
    }

    private fun updateAndSaveProgress(next: Sci9Progress, message: String? = null) {
        _uiState.update { it.copy(progress = next, snackbarMessage = message ?: it.snackbarMessage) }
        viewModelScope.launch { repository.saveProgress(next) }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
