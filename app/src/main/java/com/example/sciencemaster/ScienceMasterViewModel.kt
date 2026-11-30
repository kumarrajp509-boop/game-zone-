package com.example.sciencemaster

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sciencemaster.audio.ScienceSoundEngine
import com.example.sciencemaster.data.ScienceMasterSaveData
import com.example.sciencemaster.data.ScienceMasterStorage
import com.example.sciencemaster.data.ScienceQuestionRepository
import com.example.sciencemaster.model.ScienceAchievement
import com.example.sciencemaster.model.ScienceDifficultyTier
import com.example.sciencemaster.model.ScienceGameMode
import com.example.sciencemaster.model.ScienceMasterProfile
import com.example.sciencemaster.model.ScienceMasterSettings
import com.example.sciencemaster.model.ScienceMasterUiState
import com.example.sciencemaster.model.ScienceQuizSession
import com.example.sciencemaster.model.ScienceSubject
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

class ScienceMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ScienceQuestionRepository(appContext)
    private val storage = ScienceMasterStorage(appContext)
    val soundEngine = ScienceSoundEngine(appContext)

    private val _uiState = MutableStateFlow(
        ScienceMasterUiState(todayDateKey = currentDateKey()),
    )
    val uiState: StateFlow<ScienceMasterUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var autoAdvanceJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = storage.load()
            soundEngine.soundEnabled = loaded.settings.soundEnabled
            soundEngine.vibrationEnabled = loaded.settings.vibrationEnabled
            val unlockedTier = ScienceDifficultyTier.forLevel(loaded.profile.unlockedLevel)
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    selectedTier = unlockedTier,
                    profile = loaded.profile,
                    settings = loaded.settings,
                    achievements = buildAchievements(loaded.profile),
                )
            }
            // Pre-cache current unlocked level asynchronously so first play tap is instant
            runCatching { repository.loadLevel(loaded.profile.unlockedLevel) }
        }
    }

    fun selectTier(tier: ScienceDifficultyTier) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedTier = tier) }
    }

    fun startCurrentUnlockedLevel() {
        startLevel(_uiState.value.profile.unlockedLevel)
    }

    fun startLevel(levelNumber: Int) {
        val profile = _uiState.value.profile
        val safeLevel = levelNumber.coerceIn(1, ScienceQuestionRepository.TOTAL_LEVELS)
        if (safeLevel > profile.unlockedLevel) {
            soundEngine.playWrong()
            _uiState.update {
                it.copy(toastMessage = "लेवल $safeLevel अनलॉक करने के लिए पहले लेवल ${safeLevel - 1} पूरा करें।")
            }
            return
        }
        soundEngine.playTap()
        stopTimers()
        _uiState.update { it.copy(isLoadingSession = true, toastMessage = null) }

        viewModelScope.launch {
            val questions = runCatching { repository.loadLevel(safeLevel) }.getOrDefault(emptyList())
            if (questions.isEmpty()) {
                _uiState.update {
                    it.copy(isLoadingSession = false, toastMessage = "लेवल $safeLevel लोड करने में समस्या आई।")
                }
                return@launch
            }
            val tier = ScienceDifficultyTier.forLevel(safeLevel)
            val session = ScienceQuizSession(
                mode = ScienceGameMode.LEVEL_CAMPAIGN,
                levelNumber = safeLevel,
                titleHi = "लेवल $safeLevel • ${tier.hindiLabel}",
                questions = questions,
                currentIndex = 0,
                remainingSeconds = questions.first().timeSeconds,
                totalSecondsPerQuestion = questions.first().timeSeconds,
            )
            _uiState.update { it.copy(isLoadingSession = false, activeSession = session) }
            startQuestionTimerIfNeeded()
            // Proactively cache the next level in background for zero-delay progression
            launch { repository.preloadNextLevel(safeLevel) }
        }
    }

    fun startSpecialMode(mode: ScienceGameMode) {
        if (mode == ScienceGameMode.LEVEL_CAMPAIGN) {
            startCurrentUnlockedLevel()
            return
        }
        soundEngine.playTap()
        stopTimers()
        val state = _uiState.value
        _uiState.update { it.copy(isLoadingSession = true, toastMessage = null) }

        viewModelScope.launch {
            val questions = runCatching {
                repository.buildModeDeck(
                    mode = mode,
                    unlockedLevel = state.profile.unlockedLevel,
                    todayDateKey = state.todayDateKey,
                    selectedTier = state.selectedTier,
                )
            }.getOrDefault(emptyList())

            if (questions.isEmpty()) {
                _uiState.update {
                    it.copy(isLoadingSession = false, toastMessage = "प्रश्न लोड करने में समस्या आई। कृपया पुनः प्रयास करें।")
                }
                return@launch
            }

            val timePerQ = if (mode.hasTimer) mode.timePerQuestionSec else 0
            val session = ScienceQuizSession(
                mode = mode,
                levelNumber = null,
                titleHi = mode.titleHi,
                questions = questions,
                currentIndex = 0,
                remainingSeconds = timePerQ,
                totalSecondsPerQuestion = timePerQ,
            )
            _uiState.update { it.copy(isLoadingSession = false, activeSession = session) }
            startQuestionTimerIfNeeded()
        }
    }

    fun selectOption(optionIndex: Int) {
        val currentState = _uiState.value
        val session = currentState.activeSession ?: return
        if (session.isFinished || session.isPaused || session.isRevealed) return
        val question = session.currentQuestion ?: return
        if (optionIndex !in 0..3) return

        stopTimers()
        val isCorrect = optionIndex == question.correctIndex
        val speedBonus = if (isCorrect && session.mode == ScienceGameMode.SPEED_15S && session.remainingSeconds >= 10) {
            5
        } else {
            0
        }
        val pointsEarned = if (isCorrect) POINTS_PER_CORRECT + speedBonus else 0
        val nextStreak = if (isCorrect) session.currentStreak + 1 else 0
        val nextMaxStreak = maxOf(session.maxSessionStreak, nextStreak)

        if (isCorrect) soundEngine.playCorrect() else soundEngine.playWrong()

        val updatedSession = session.copy(
            selectedOptionIndex = optionIndex,
            isTimedOut = false,
            score = session.score + pointsEarned,
            correctCount = session.correctCount + if (isCorrect) 1 else 0,
            wrongCount = session.wrongCount + if (isCorrect) 0 else 1,
            currentStreak = nextStreak,
            maxSessionStreak = nextMaxStreak,
        )
        _uiState.update { it.copy(activeSession = updatedSession) }
        recordAnswerIntoProfile(question.subject, isCorrect = isCorrect, isTimeout = false, streak = nextMaxStreak)
        scheduleAutoAdvanceIfApplicable(updatedSession, endedByEndlessMistake = session.mode.isEndless && !isCorrect)
    }

    private fun handleTimeExpired() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished || session.isPaused || session.isRevealed) return
        val question = session.currentQuestion ?: return

        stopTimers()
        soundEngine.playWrong()

        val updatedSession = session.copy(
            remainingSeconds = 0,
            selectedOptionIndex = null,
            isTimedOut = true,
            timedOutCount = session.timedOutCount + 1,
            currentStreak = 0,
        )
        _uiState.update { it.copy(activeSession = updatedSession) }
        recordAnswerIntoProfile(question.subject, isCorrect = false, isTimeout = true, streak = session.maxSessionStreak)
        scheduleAutoAdvanceIfApplicable(updatedSession, endedByEndlessMistake = session.mode.isEndless)
    }

    fun proceedToNextQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        stopTimers()
        soundEngine.playTap()

        // Endless mode ends immediately once the player gets one wrong or times out
        val question = session.currentQuestion
        val wasWrongOrTimeout = session.isTimedOut ||
            (session.selectedOptionIndex != null && question != null && session.selectedOptionIndex != question.correctIndex)

        if (session.mode.isEndless && wasWrongOrTimeout) {
            completeSession(session)
            return
        }

        val nextIndex = session.currentIndex + 1
        if (nextIndex >= session.questions.size) {
            if (session.mode.isEndless) {
                viewModelScope.launch {
                    val more = repository.loadEndlessBatch(
                        excludeIds = session.questions.map { it.id }.toSet(),
                        batchSize = 20,
                    )
                    if (more.isEmpty()) {
                        completeSession(session)
                    } else {
                        val extended = session.copy(
                            questions = session.questions + more,
                            currentIndex = nextIndex,
                            remainingSeconds = if (session.mode.hasTimer) session.mode.timePerQuestionSec else 0,
                            totalSecondsPerQuestion = if (session.mode.hasTimer) session.mode.timePerQuestionSec else 0,
                            selectedOptionIndex = null,
                            isTimedOut = false,
                            autoAdvanceRemainingSec = 0,
                        )
                        _uiState.update { it.copy(activeSession = extended) }
                        startQuestionTimerIfNeeded()
                    }
                }
            } else {
                completeSession(session)
            }
            return
        }

        val nextQuestion = session.questions[nextIndex]
        val nextDuration = if (session.mode.hasTimer) nextQuestion.timeSeconds else 0
        val advanced = session.copy(
            currentIndex = nextIndex,
            remainingSeconds = nextDuration,
            totalSecondsPerQuestion = nextDuration,
            selectedOptionIndex = null,
            isTimedOut = false,
            autoAdvanceRemainingSec = 0,
        )
        _uiState.update { it.copy(activeSession = advanced) }
        startQuestionTimerIfNeeded()

        // For Endless mode, prefetch more questions seamlessly when approaching end of loaded buffer
        if (session.mode.isEndless && session.questions.size - nextIndex <= 4) {
            viewModelScope.launch {
                val existingIds = _uiState.value.activeSession?.questions?.map { it.id }?.toSet().orEmpty()
                val more = repository.loadEndlessBatch(excludeIds = existingIds, batchSize = 20)
                if (more.isNotEmpty()) {
                    _uiState.update { st ->
                        val cur = st.activeSession ?: return@update st
                        if (!cur.mode.isEndless || cur.isFinished) st
                        else st.copy(activeSession = cur.copy(questions = cur.questions + more))
                    }
                }
            }
        }
    }

    fun togglePause() {
        val session = _uiState.value.activeSession ?: return
        if (session.isFinished) return
        soundEngine.playTap()
        val nowPaused = !session.isPaused
        _uiState.update { it.copy(activeSession = session.copy(isPaused = nowPaused)) }
        if (nowPaused) {
            stopTimers()
        } else {
            if (!session.isRevealed) {
                startQuestionTimerIfNeeded()
            } else if (_uiState.value.settings.autoAdvanceAfterSolution && session.autoAdvanceRemainingSec > 0) {
                scheduleAutoAdvanceIfApplicable(session.copy(isPaused = false), endedByEndlessMistake = false)
            }
        }
    }

    fun pauseOnBackground() {
        val session = _uiState.value.activeSession ?: return
        if (!session.isFinished && !session.isPaused) {
            stopTimers()
            _uiState.update { it.copy(activeSession = session.copy(isPaused = true)) }
        }
    }

    fun restartActiveSession() {
        val session = _uiState.value.activeSession ?: return
        if (session.levelNumber != null) {
            startLevel(session.levelNumber)
        } else {
            startSpecialMode(session.mode)
        }
    }

    fun startNextLevelAfterVictory() {
        val session = _uiState.value.activeSession ?: return
        val nextLevel = (session.levelNumber ?: _uiState.value.profile.unlockedLevel) + 1
        if (nextLevel <= ScienceQuestionRepository.TOTAL_LEVELS) {
            startLevel(nextLevel)
        } else {
            exitToHome()
        }
    }

    fun exitToHome() {
        stopTimers()
        soundEngine.playTap()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun updateSettings(transform: (ScienceMasterSettings) -> ScienceMasterSettings) {
        val nextSettings = transform(_uiState.value.settings)
        soundEngine.soundEnabled = nextSettings.soundEnabled
        soundEngine.vibrationEnabled = nextSettings.vibrationEnabled
        _uiState.update { it.copy(settings = nextSettings) }
        persistCurrentData()
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun startQuestionTimerIfNeeded() {
        timerJob?.cancel()
        val session = _uiState.value.activeSession ?: return
        if (!session.mode.hasTimer || session.isFinished || session.isPaused || session.isRevealed) return

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val latest = _uiState.value.activeSession ?: break
                if (latest.isFinished || latest.isPaused || latest.isRevealed || !latest.mode.hasTimer) break
                val nextSec = (latest.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSec <= 0) {
                    handleTimeExpired()
                    break
                } else {
                    if (nextSec <= 5) {
                        soundEngine.playTimerTick()
                    }
                    _uiState.update { st ->
                        val cur = st.activeSession ?: return@update st
                        if (cur.isRevealed || cur.isPaused || cur.isFinished) st
                        else st.copy(activeSession = cur.copy(remainingSeconds = nextSec))
                    }
                }
            }
        }
    }

    private fun scheduleAutoAdvanceIfApplicable(session: ScienceQuizSession, endedByEndlessMistake: Boolean) {
        autoAdvanceJob?.cancel()
        val settings = _uiState.value.settings
        // In Practice mode or when auto-advance is off, let the user read at their own pace
        if (!settings.autoAdvanceAfterSolution || session.mode == ScienceGameMode.PRACTICE_MODE) {
            _uiState.update { st ->
                val cur = st.activeSession ?: return@update st
                st.copy(activeSession = cur.copy(autoAdvanceRemainingSec = 0))
            }
            return
        }
        val waitSec = if (endedByEndlessMistake) 3 else settings.autoAdvanceDelaySec.coerceIn(2, 8)
        _uiState.update { st ->
            val cur = st.activeSession ?: return@update st
            st.copy(activeSession = cur.copy(autoAdvanceRemainingSec = waitSec))
        }
        autoAdvanceJob = viewModelScope.launch {
            var left = waitSec
            while (isActive && left > 0) {
                delay(1000L)
                val latest = _uiState.value.activeSession ?: return@launch
                if (latest.isPaused || latest.isFinished || !latest.isRevealed) return@launch
                left -= 1
                _uiState.update { st ->
                    val cur = st.activeSession ?: return@update st
                    st.copy(activeSession = cur.copy(autoAdvanceRemainingSec = left))
                }
            }
            val finalCheck = _uiState.value.activeSession
            if (finalCheck != null && finalCheck.isRevealed && !finalCheck.isPaused && !finalCheck.isFinished) {
                proceedToNextQuestion()
            }
        }
    }

    private fun recordAnswerIntoProfile(
        subject: ScienceSubject,
        isCorrect: Boolean,
        isTimeout: Boolean,
        streak: Int,
    ) {
        _uiState.update { st ->
            val p = st.profile
            val updated = p.copy(
                totalCorrect = p.totalCorrect + if (isCorrect) 1 else 0,
                totalWrong = p.totalWrong + if (!isCorrect && !isTimeout) 1 else 0,
                totalTimedOut = p.totalTimedOut + if (isTimeout) 1 else 0,
                physicsCorrect = p.physicsCorrect + if (isCorrect && subject == ScienceSubject.PHYSICS) 1 else 0,
                chemistryCorrect = p.chemistryCorrect + if (isCorrect && subject == ScienceSubject.CHEMISTRY) 1 else 0,
                biologyCorrect = p.biologyCorrect + if (isCorrect && subject == ScienceSubject.BIOLOGY) 1 else 0,
                bestStreak = maxOf(p.bestStreak, streak),
            )
            st.copy(profile = updated, achievements = buildAchievements(updated))
        }
    }

    private fun completeSession(session: ScienceQuizSession) {
        stopTimers()
        soundEngine.playLevelVictory()

        val accuracy = session.accuracyPercent
        val completionBonus = when {
            session.mode == ScienceGameMode.PRACTICE_MODE -> 0
            session.mode.isEndless -> (session.correctCount / 5) * 20
            accuracy >= 90 -> 100
            accuracy >= 60 -> 50
            session.correctCount > 0 -> 25
            else -> 0
        }
        val finalSessionScore = session.score + completionBonus

        val state = _uiState.value
        val prevProfile = state.profile
        var unlockedNextLevel: Int? = null
        var isNewRecord = false

        val nextCompletedLevels = prevProfile.completedLevels.toMutableSet()
        val nextBestScores = prevProfile.levelBestScores.toMutableMap()
        var nextUnlockedLevel = prevProfile.unlockedLevel

        if (session.mode == ScienceGameMode.LEVEL_CAMPAIGN && session.levelNumber != null) {
            val lvl = session.levelNumber
            nextCompletedLevels += lvl
            val oldBest = nextBestScores[lvl] ?: 0
            if (finalSessionScore > oldBest) {
                nextBestScores[lvl] = finalSessionScore
                isNewRecord = true
            }
            if (lvl >= nextUnlockedLevel && lvl < ScienceQuestionRepository.TOTAL_LEVELS) {
                nextUnlockedLevel = lvl + 1
                unlockedNextLevel = nextUnlockedLevel
            }
        }

        val nextDailyDates = prevProfile.completedDailyDates.toMutableSet()
        var nextDailyStreak = prevProfile.dailyStreak
        if (session.mode == ScienceGameMode.DAILY_CHALLENGE && state.todayDateKey !in nextDailyDates) {
            nextDailyDates += state.todayDateKey
            nextDailyStreak += 1
        }

        val nextEndlessBest = if (session.mode.isEndless) {
            maxOf(prevProfile.bestEndlessScore, finalSessionScore)
        } else {
            prevProfile.bestEndlessScore
        }

        val candidateProfile = prevProfile.copy(
            unlockedLevel = nextUnlockedLevel,
            completedLevels = nextCompletedLevels,
            levelBestScores = nextBestScores,
            totalScore = prevProfile.totalScore + finalSessionScore,
            bestStreak = maxOf(prevProfile.bestStreak, session.maxSessionStreak),
            bestEndlessScore = nextEndlessBest,
            completedDailyDates = nextDailyDates,
            dailyStreak = nextDailyStreak,
        )

        val evaluatedBadges = buildAchievements(candidateProfile)
        val newlyUnlockedIds = evaluatedBadges
            .filter { it.unlocked && it.id !in prevProfile.unlockedAchievementIds }
            .map { it.id }
        val newlyUnlockedTitles = evaluatedBadges
            .filter { it.id in newlyUnlockedIds }
            .map { "${it.emoji} ${it.titleHi}" }

        val finalProfile = candidateProfile.copy(
            unlockedAchievementIds = prevProfile.unlockedAchievementIds + newlyUnlockedIds,
        )

        val finishedSession = session.copy(
            bonusScore = completionBonus,
            isFinished = true,
            isPaused = false,
            autoAdvanceRemainingSec = 0,
            levelUnlockedNext = unlockedNextLevel,
            isNewLevelRecord = isNewRecord,
            newlyUnlockedBadges = newlyUnlockedTitles,
        )

        _uiState.update {
            it.copy(
                profile = finalProfile,
                activeSession = finishedSession,
                achievements = buildAchievements(finalProfile),
                selectedTier = ScienceDifficultyTier.forLevel(finalProfile.unlockedLevel),
            )
        }
        persistCurrentData()
    }

    private fun persistCurrentData() {
        val current = _uiState.value
        viewModelScope.launch {
            storage.save(ScienceMasterSaveData(profile = current.profile, settings = current.settings))
        }
    }

    private fun stopTimers() {
        timerJob?.cancel()
        timerJob = null
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimers()
        soundEngine.release()
        repository.clearCache()
    }

    private fun buildAchievements(p: ScienceMasterProfile): List<ScienceAchievement> = listOf(
        ScienceAchievement(
            id = "first_level",
            titleHi = "प्रथम प्रयोग",
            descriptionHi = "पहला विज्ञान लेवल पूरा करें",
            emoji = "🧪",
            unlocked = p.completedLevels.isNotEmpty(),
            progressText = "${p.completedLevels.size.coerceAtMost(1)}/1",
        ),
        ScienceAchievement(
            id = "tier_easy_master",
            titleHi = "आसान स्तर विजेता",
            descriptionHi = "10 विज्ञान लेवल पूरे करें",
            emoji = "🌟",
            unlocked = p.completedLevels.size >= 10,
            progressText = "${p.completedLevels.size.coerceAtMost(10)}/10",
        ),
        ScienceAchievement(
            id = "half_century",
            titleHi = "विज्ञान शतकवीर",
            descriptionHi = "50 लेवल पूरे करें",
            emoji = "🏆",
            unlocked = p.completedLevels.size >= 50,
            progressText = "${p.completedLevels.size.coerceAtMost(50)}/50",
        ),
        ScienceAchievement(
            id = "grand_scientist",
            titleHi = "150 लेवल महागुरु",
            descriptionHi = "सभी 150 विज्ञान लेवल पूरे करें",
            emoji = "👑",
            unlocked = p.completedLevels.size >= 150,
            progressText = "${p.completedLevels.size}/150",
        ),
        ScienceAchievement(
            id = "physics_pro",
            titleHi = "भौतिकी विशेषज्ञ",
            descriptionHi = "भौतिक विज्ञान के 50 सही उत्तर दें",
            emoji = "⚛️",
            unlocked = p.physicsCorrect >= 50,
            progressText = "${p.physicsCorrect.coerceAtMost(50)}/50",
        ),
        ScienceAchievement(
            id = "chemistry_pro",
            titleHi = "रसायन जादूगर",
            descriptionHi = "रसायन विज्ञान के 50 सही उत्तर दें",
            emoji = "⚗️",
            unlocked = p.chemistryCorrect >= 50,
            progressText = "${p.chemistryCorrect.coerceAtMost(50)}/50",
        ),
        ScienceAchievement(
            id = "biology_pro",
            titleHi = "जीव विज्ञान गुरु",
            descriptionHi = "जीव विज्ञान के 50 सही उत्तर दें",
            emoji = "🧬",
            unlocked = p.biologyCorrect >= 50,
            progressText = "${p.biologyCorrect.coerceAtMost(50)}/50",
        ),
        ScienceAchievement(
            id = "streak_10",
            titleHi = "अजेय स्ट्रीक",
            descriptionHi = "लगातार 10 सही उत्तर दें",
            emoji = "🔥",
            unlocked = p.bestStreak >= 10,
            progressText = "${p.bestStreak.coerceAtMost(10)}/10",
        ),
        ScienceAchievement(
            id = "daily_scholar",
            titleHi = "नियमित वैज्ञानिक",
            descriptionHi = "दैनिक विज्ञान चुनौती पूरी करें",
            emoji = "📅",
            unlocked = p.completedDailyDates.isNotEmpty(),
            progressText = "${p.completedDailyDates.size.coerceAtMost(1)}/1",
        ),
        ScienceAchievement(
            id = "score_1000",
            titleHi = "ज्ञान भंडार",
            descriptionHi = "कुल 1,000 अंक अर्जित करें",
            emoji = "💎",
            unlocked = p.totalScore >= 1000,
            progressText = "${p.totalScore.coerceAtMost(1000)}/1000",
        ),
    )

    companion object {
        private const val POINTS_PER_CORRECT = 10

        private fun currentDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
