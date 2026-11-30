package com.example.mathmaster

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathmaster.audio.MathSoundEngine
import com.example.mathmaster.data.MathLocalStorage
import com.example.mathmaster.data.MathPersistedBundle
import com.example.mathmaster.data.MathQuestionBankRepository
import com.example.mathmaster.engine.MathQuestionGenerator
import com.example.mathmaster.model.AiRaceState
import com.example.mathmaster.model.AnswerFeedback
import com.example.mathmaster.model.AnsweredRecord
import com.example.mathmaster.model.InputStyle
import com.example.mathmaster.model.LifelineState
import com.example.mathmaster.model.MATH_PER_QUESTION_SECONDS
import com.example.mathmaster.model.MathAchievement
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathGameMode
import com.example.mathmaster.model.MathProfile
import com.example.mathmaster.model.MathQuestion
import com.example.mathmaster.model.MathQuizLength
import com.example.mathmaster.model.MathRunRecord
import com.example.mathmaster.model.MathSessionState
import com.example.mathmaster.model.MathSettings
import com.example.mathmaster.model.MathThemePreset
import com.example.mathmaster.model.MultiplayerTurnSummary
import com.example.mathmaster.model.TopicStat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlin.random.Random

data class MathMasterUiState(
    val profile: MathProfile = MathProfile(),
    val settings: MathSettings = MathSettings(),
    val achievements: List<MathAchievement> = emptyList(),
    val topRuns: List<MathRunRecord> = emptyList(),
    val selectedCategory: MathCategory = MathCategory.MIXED,
    val selectedDifficulty: MathDifficulty = MathDifficulty.EASY,
    val selectedQuizLength: MathQuizLength = MathQuizLength.Q10,
    val totalBankQuestions: Int = 1000,
    val difficultyBankCounts: Map<MathDifficulty, Int> = mapOf(
        MathDifficulty.EASY to 350,
        MathDifficulty.MODERATE to 350,
        MathDifficulty.HARD to 300,
    ),
    val topicBankCounts: Map<MathCategory, Int> = emptyMap(),
    val isBankLoaded: Boolean = false,
    val activeSession: MathSessionState? = null,
    val dailyRewardBanner: String? = null,
)

class MathMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = MathLocalStorage(application)
    val soundEngine = MathSoundEngine()

    private var questionBank: MathQuestionBankRepository? = null

    private val _uiState = MutableStateFlow(MathMasterUiState())
    val uiState: StateFlow<MathMasterUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var aiRaceJob: Job? = null
    private var sessionDeck: List<MathQuestion> = emptyList()
    private var deckCursor: Int = 0
    private var lastLaunchedMode: MathGameMode = MathGameMode.QUIZ_CHALLENGE

    init {
        viewModelScope.launch {
            val bundle = storage.load()
            soundEngine.enabled = bundle.settings.soundEnabled
            _uiState.update {
                it.copy(
                    profile = bundle.profile,
                    settings = bundle.settings,
                    topRuns = bundle.topRuns,
                    achievements = storage.computeAchievements(bundle.profile),
                )
            }
        }
        viewModelScope.launch {
            val repo = withContext(Dispatchers.IO) {
                runCatching { MathQuestionBankRepository.loadFromAssets(getApplication()) }.getOrNull()
            }
            if (repo != null) {
                questionBank = repo
                val diffCounts = MathDifficulty.entries.associateWith { repo.countForDifficulty(it) }
                val topicCounts = MathCategory.entries.associateWith { repo.countForCategory(it) }
                _uiState.update {
                    it.copy(
                        totalBankQuestions = repo.totalCount,
                        difficultyBankCounts = diffCounts,
                        topicBankCounts = topicCounts,
                        isBankLoaded = true,
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAllLoops()
        soundEngine.release()
    }

    fun pauseOnBackground() {
        _uiState.update { st ->
            val active = st.activeSession ?: return@update st
            if (active.isFinished || active.isPaused) st else st.copy(activeSession = active.copy(isPaused = true))
        }
    }

    fun selectCategory(category: MathCategory) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDifficulty(difficulty: MathDifficulty) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun selectQuizLength(length: MathQuizLength) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedQuizLength = length) }
    }

    fun startMode(
        mode: MathGameMode,
        categoryOverride: MathCategory? = null,
        difficultyOverride: MathDifficulty? = null,
        quizLengthOverride: MathQuizLength? = null,
    ) {
        soundEngine.playTap()
        stopAllLoops()
        lastLaunchedMode = mode

        // Ensure question bank is synchronously available if user taps immediately on cold boot
        val repo = questionBank ?: runCatching {
            MathQuestionBankRepository.loadFromAssets(getApplication()).also { questionBank = it }
        }.getOrNull()

        val currentUi = _uiState.value
        val category = when {
            mode == MathGameMode.MIXED_CHALLENGE -> MathCategory.MIXED
            mode == MathGameMode.DAILY_CHALLENGE -> MathCategory.MIXED
            categoryOverride != null -> categoryOverride
            else -> currentUi.selectedCategory
        }
        val difficulty = difficultyOverride ?: currentUi.selectedDifficulty
        val quizLength = quizLengthOverride ?: currentUi.selectedQuizLength

        val targetQuestionCount: Int? = when {
            mode.usesSelectedQuizLength -> quizLength.questionCount
            else -> mode.questionLimit
        }

        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        val seed = when (mode) {
            MathGameMode.DAILY_CHALLENGE -> todayEpochDay * 7919L + difficulty.ordinal * 31L
            else -> System.nanoTime()
        }

        // Build non-repeating shuffled deck from the 1,000-question JSON database
        sessionDeck = repo?.buildSessionDeck(
            category = category,
            difficulty = difficulty,
            requestedCount = targetQuestionCount?.let { it + 25 } ?: repo.totalCount,
            seed = seed,
        ).orEmpty()
        deckCursor = 0

        val firstQuestion = drawNextQuestionFromDeck(category, difficulty)
        val totalSprintSeconds = mode.totalTimeSeconds ?: 0
        val perQSeconds = MATH_PER_QUESTION_SECONDS

        // If the first question has non-numeric text answer (e.g. Hindi ratio/units), default cleanly to MCQ_4
        val initialInputStyle = if (firstQuestion.supportsDirectNumpad) {
            currentUi.settings.defaultInputStyle
        } else {
            InputStyle.MCQ_4
        }

        val session = MathSessionState(
            mode = mode,
            category = category,
            difficulty = difficulty,
            inputStyle = initialInputStyle,
            currentQuestion = firstQuestion,
            questionNumber = 1,
            targetQuestionCount = targetQuestionCount,
            remainingSeconds = totalSprintSeconds,
            maxTimerSeconds = totalSprintSeconds,
            questionRemainingSeconds = perQSeconds,
            maxQuestionTimerSeconds = perQSeconds,
            perQuestionTimerEnabled = mode.usesPerQuestionTimer,
            questionStartedAtMs = System.currentTimeMillis(),
            lifelines = LifelineState(
                fiftyFiftyLeft = if (mode == MathGameMode.PRACTICE) 10 else 3,
                hintLeft = if (mode == MathGameMode.PRACTICE) 15 else 5,
                skipLeft = if (mode == MathGameMode.SURVIVAL) 2 else 99,
            ),
            multiplayer = if (mode == MathGameMode.MULTIPLAYER) MultiplayerTurnSummary() else null,
            aiRace = if (mode == MathGameMode.AI_CHALLENGE) {
                AiRaceState(aiName = "${difficulty.label} Bot")
            } else {
                null
            },
        )

        _uiState.update { it.copy(activeSession = session) }
        startTimerLoop()
        if (mode == MathGameMode.AI_CHALLENGE) {
            startAiOpponentRace(difficulty, targetQuestionCount ?: 10)
        }
    }

    fun replayCurrentMode() {
        val current = _uiState.value.activeSession
        if (current != null) {
            startMode(current.mode, current.category, current.difficulty)
        } else {
            startMode(lastLaunchedMode)
        }
    }

    fun exitSessionToHome() {
        soundEngine.playTap()
        stopAllLoops()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun finishSessionNow() {
        val s = _uiState.value.activeSession ?: return
        if (!s.isFinished) {
            completeSession()
        }
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playTap()
        updateSession { s ->
            if (s.isFinished) s else s.copy(isPaused = paused)
        }
    }

    fun toggleInputStyle() {
        soundEngine.playTap()
        updateSession { s ->
            val next = if (s.inputStyle == InputStyle.MCQ_4) InputStyle.KEYBOARD_NUMPAD else InputStyle.MCQ_4
            s.copy(inputStyle = next, typedInput = "")
        }
    }

    fun togglePracticeQuestionTimer() {
        soundEngine.playTap()
        updateSession { s ->
            if (s.mode != MathGameMode.PRACTICE || s.isFinished) {
                s
            } else {
                val enable = !s.perQuestionTimerEnabled
                s.copy(
                    perQuestionTimerEnabled = enable,
                    questionRemainingSeconds = MATH_PER_QUESTION_SECONDS,
                    maxQuestionTimerSeconds = MATH_PER_QUESTION_SECONDS,
                )
            }
        }
    }

    fun onKeypadInput(token: String) {
        val session = _uiState.value.activeSession ?: return
        if (session.isPaused || session.isFinished || session.feedback != null) return
        soundEngine.playTap()
        updateSession { s ->
            val updated = when (token) {
                "BACK" -> s.typedInput.dropLast(1)
                "CLEAR" -> ""
                "-" -> if (s.typedInput.isEmpty()) "-" else s.typedInput
                "." -> if ('.' in s.typedInput || '/' in s.typedInput) s.typedInput else s.typedInput + "."
                "/" -> if ('/' in s.typedInput || '.' in s.typedInput || s.typedInput.isEmpty()) s.typedInput else s.typedInput + "/"
                else -> if (s.typedInput.length < 12) s.typedInput + token else s.typedInput
            }
            s.copy(typedInput = updated)
        }
    }

    fun submitTypedAnswer() {
        val session = _uiState.value.activeSession ?: return
        if (session.typedInput.isBlank()) return
        submitAnswer(session.typedInput)
    }

    fun submitAnswer(rawSelection: String) {
        val session = _uiState.value.activeSession ?: return
        if (session.isPaused || session.isFinished || session.feedback != null) return
        if (session.multiplayer?.waitingForPlayer2Handoff == true) return

        val q = session.currentQuestion
        val now = System.currentTimeMillis()
        val solveMs = (now - session.questionStartedAtMs).coerceAtLeast(150L)
        val isTimeout = rawSelection == "TIMEOUT"
        val isCorrect = !isTimeout && MathQuestionGenerator.isAnswerEquivalent(rawSelection, q.correctAnswer)

        val nextStreak = if (isCorrect) session.streak + 1 else 0
        val nextBestStreak = maxOf(session.bestStreak, nextStreak)
        val nextCombo = (1.0f + (nextStreak / 3) * 0.25f).coerceAtMost(4.0f)

        val fastBonus = if (isCorrect) {
            when {
                solveMs <= 3000L -> 45
                solveMs <= 6000L -> 25
                solveMs <= 10000L -> 10
                else -> 0
            }
        } else {
            0
        }

        val pointsDelta = if (isCorrect) {
            ((100f * q.difficulty.scoreMultiplier * nextCombo) + fastBonus).roundToInt()
        } else {
            0
        }

        if (isCorrect) {
            soundEngine.playCorrect(nextStreak)
        } else {
            soundEngine.playWrong()
        }

        val record = AnsweredRecord(
            bankId = q.id,
            prompt = q.prompt,
            category = q.category,
            difficulty = q.difficulty,
            userAnswer = if (isTimeout) "Time Up" else rawSelection.trim(),
            correctAnswer = q.correctAnswer,
            isCorrect = isCorrect,
            wasSkipped = false,
            timeTakenMs = solveMs,
            pointsEarned = pointsDelta,
            explanation = q.explanation,
        )

        val isEndAfterThis = (session.mode == MathGameMode.SURVIVAL && !isCorrect) ||
            (session.targetQuestionCount != null && session.questionNumber >= session.targetQuestionCount)

        val feedbackMsg = when {
            isCorrect && fastBonus >= 45 -> "LIGHTNING FAST! +$pointsDelta"
            isCorrect && nextStreak >= 3 -> "COMBO ×${"%.2f".format(nextCombo)}! +$pointsDelta"
            isCorrect -> "CORRECT! +$pointsDelta"
            isTimeout -> "TIME'S UP (20s)!"
            else -> "WRONG ANSWER"
        }

        val prevSummary = "${if (isCorrect) "✓" else "✗"} ${q.id}: ${q.correctAnswer}"

        updateSession { s ->
            s.copy(
                score = s.score + pointsDelta,
                streak = nextStreak,
                bestStreak = nextBestStreak,
                comboMultiplier = nextCombo,
                correctCount = s.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = s.incorrectCount + if (isCorrect) 0 else 1,
                fastBonusTotal = s.fastBonusTotal + fastBonus,
                previousQuestionSummary = prevSummary,
                answeredRecords = s.answeredRecords + record,
                feedback = AnswerFeedback(
                    selectedOption = rawSelection.trim(),
                    isCorrect = isCorrect,
                    pointsDelta = pointsDelta,
                    fastBonus = fastBonus,
                    message = feedbackMsg,
                    correctAnswer = q.correctAnswer,
                    explanation = q.explanation,
                    isFinalQuestionOrEnd = isEndAfterThis,
                ),
            )
        }
    }

    /**
     * Triggered by the explicit "NEXT QUESTION →" / "VIEW RESULTS" button after the player
     * sees instant feedback, correct answer, and step-by-step explanation.
     */
    fun proceedToNextQuestion() {
        val snap = _uiState.value.activeSession ?: return
        val fb = snap.feedback ?: return
        if (snap.isFinished) return

        soundEngine.playTap()

        // Survival ends on wrong/timeout
        if (snap.mode == MathGameMode.SURVIVAL && !fb.isCorrect) {
            completeSession()
            return
        }

        val limit = snap.targetQuestionCount
        if (limit != null && snap.questionNumber >= limit) {
            handleEndOfQuestionSet(snap)
        } else {
            advanceToNextQuestion(snap)
        }
    }

    fun useFiftyFifty() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isFinished || s.feedback != null) return
        if (s.lifelines.fiftyFiftyLeft <= 0 || s.lifelines.eliminatedOptions.isNotEmpty()) return

        soundEngine.playLifeline()
        val wrongOptions = s.currentQuestion.options.filter { it != s.currentQuestion.correctAnswer }
        val toRemove = wrongOptions.shuffled().take(2).toSet()
        updateSession {
            it.copy(
                lifelines = it.lifelines.copy(
                    fiftyFiftyLeft = it.lifelines.fiftyFiftyLeft - 1,
                    eliminatedOptions = toRemove,
                ),
            )
        }
    }

    fun useHint() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isFinished || s.feedback != null) return
        if (s.lifelines.hintLeft <= 0 || s.lifelines.revealedHint != null) return

        soundEngine.playLifeline()
        updateSession {
            it.copy(
                lifelines = it.lifelines.copy(
                    hintLeft = it.lifelines.hintLeft - 1,
                    revealedHint = it.currentQuestion.hint,
                ),
            )
        }
    }

    fun useSkip() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isFinished || s.feedback != null) return
        if (s.mode == MathGameMode.SURVIVAL && s.lifelines.skipLeft <= 0) return

        soundEngine.playLifeline()
        val skippedQ = s.currentQuestion
        val limit = s.targetQuestionCount
        val nextNum = s.questionNumber + 1

        if (limit != null && nextNum > limit) {
            updateSession { it.copy(skippedCount = it.skippedCount + 1) }
            handleEndOfQuestionSet(_uiState.value.activeSession ?: s)
            return
        }

        val nextQ = drawNextQuestionFromDeck(s.category, s.difficulty)
        val nextInputStyle = if (!nextQ.supportsDirectNumpad) InputStyle.MCQ_4 else s.inputStyle
        val nextSkipCount = if (s.mode == MathGameMode.SURVIVAL) {
            (s.lifelines.skipLeft - 1).coerceAtLeast(0)
        } else {
            s.lifelines.skipLeft
        }

        updateSession {
            it.copy(
                currentQuestion = nextQ,
                inputStyle = nextInputStyle,
                previousQuestionSummary = "⏭ Skipped ${skippedQ.id}",
                questionNumber = nextNum,
                skippedCount = it.skippedCount + 1,
                typedInput = "",
                questionStartedAtMs = System.currentTimeMillis(),
                questionRemainingSeconds = MATH_PER_QUESTION_SECONDS,
                lifelines = it.lifelines.copy(
                    skipLeft = nextSkipCount,
                    eliminatedOptions = emptySet(),
                    revealedHint = null,
                ),
            )
        }
    }

    fun startMultiplayerPlayer2Turn() {
        val s = _uiState.value.activeSession ?: return
        val mp = s.multiplayer ?: return
        if (!mp.waitingForPlayer2Handoff) return
        soundEngine.playTap()

        // Reset deck cursor to 0 so Player 2 faces the EXACT same questions as Player 1!
        deckCursor = 0
        val firstQ = drawNextQuestionFromDeck(s.category, s.difficulty)
        val totalSprintSeconds = s.mode.totalTimeSeconds ?: 0
        updateSession {
            it.copy(
                currentQuestion = firstQ,
                inputStyle = if (firstQ.supportsDirectNumpad) _uiState.value.settings.defaultInputStyle else InputStyle.MCQ_4,
                previousQuestionSummary = null,
                questionNumber = 1,
                score = 0,
                streak = 0,
                bestStreak = 0,
                comboMultiplier = 1f,
                correctCount = 0,
                incorrectCount = 0,
                skippedCount = 0,
                fastBonusTotal = 0,
                remainingSeconds = totalSprintSeconds,
                maxTimerSeconds = totalSprintSeconds,
                questionRemainingSeconds = MATH_PER_QUESTION_SECONDS,
                maxQuestionTimerSeconds = MATH_PER_QUESTION_SECONDS,
                questionStartedAtMs = System.currentTimeMillis(),
                typedInput = "",
                feedback = null,
                answeredRecords = emptyList(),
                lifelines = LifelineState(),
                multiplayer = mp.copy(
                    currentPlayerNumber = 2,
                    waitingForPlayer2Handoff = false,
                ),
            )
        }
        startTimerLoop()
    }

    // ---- Rewards & Settings ----

    fun claimDailyLoginReward() {
        val today = System.currentTimeMillis() / 86_400_000L
        val prof = _uiState.value.profile
        if (prof.lastDailyLoginEpochDay >= today) return

        soundEngine.playFinishFanfare()
        val isConsecutive = prof.lastDailyLoginEpochDay == today - 1
        val nextStreak = if (isConsecutive) (prof.dailyLoginStreak % 7) + 1 else 1
        val coinsWon = 60 + nextStreak * 35
        val xpWon = 30 + nextStreak * 15

        val updated = prof.copy(
            coins = prof.coins + coinsWon,
            xp = prof.xp + xpWon,
            dailyLoginStreak = nextStreak,
            lastDailyLoginEpochDay = today,
        )
        _uiState.update {
            it.copy(
                profile = updated,
                achievements = storage.computeAchievements(updated),
                dailyRewardBanner = "Day $nextStreak Bonus: +$coinsWon Coins & +$xpWon XP!",
            )
        }
        persistBundle()
    }

    fun clearDailyBanner() {
        _uiState.update { it.copy(dailyRewardBanner = null) }
    }

    fun updateSettings(newSettings: MathSettings) {
        soundEngine.enabled = newSettings.soundEnabled
        _uiState.update { it.copy(settings = newSettings) }
        persistBundle()
    }

    fun selectTheme(preset: MathThemePreset) {
        soundEngine.playTap()
        updateSettings(_uiState.value.settings.copy(themePreset = preset))
    }

    // ---- Internal Engine Loops ----

    private fun advanceToNextQuestion(snap: MathSessionState) {
        val nextNum = snap.questionNumber + 1
        val nextQ = drawNextQuestionFromDeck(snap.category, snap.difficulty)
        val nextInputStyle = if (!nextQ.supportsDirectNumpad) InputStyle.MCQ_4 else snap.inputStyle
        updateSession { s ->
            s.copy(
                currentQuestion = nextQ,
                inputStyle = nextInputStyle,
                questionNumber = nextNum,
                typedInput = "",
                feedback = null,
                questionStartedAtMs = System.currentTimeMillis(),
                questionRemainingSeconds = MATH_PER_QUESTION_SECONDS,
                lifelines = s.lifelines.copy(
                    eliminatedOptions = emptySet(),
                    revealedHint = null,
                ),
            )
        }
    }

    private fun drawNextQuestionFromDeck(category: MathCategory, difficulty: MathDifficulty): MathQuestion {
        if (deckCursor < sessionDeck.size) {
            return sessionDeck[deckCursor++]
        }
        // Exhausted current deck cycle (e.g. long unlimited practice) -> build fresh reshuffled deck
        val repo = questionBank
        if (repo != null && repo.totalCount > 0) {
            sessionDeck = repo.buildSessionDeck(
                category = category,
                difficulty = difficulty,
                requestedCount = repo.totalCount,
                seed = System.nanoTime(),
            )
            deckCursor = 0
            if (sessionDeck.isNotEmpty()) {
                return sessionDeck[deckCursor++]
            }
        }
        return MathQuestionGenerator.generateFallback(category, difficulty)
    }

    private fun handleEndOfQuestionSet(snap: MathSessionState) {
        val mp = snap.multiplayer
        if (snap.mode == MathGameMode.MULTIPLAYER && mp != null && mp.currentPlayerNumber == 1) {
            timerJob?.cancel()
            updateSession { s ->
                s.copy(
                    feedback = null,
                    multiplayer = mp.copy(
                        player1Score = s.score,
                        player1Correct = s.correctCount,
                        player1AvgMs = s.avgSolveMs,
                        waitingForPlayer2Handoff = true,
                    ),
                )
            }
        } else {
            completeSession()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value.activeSession ?: break
                if (s.isFinished) break
                if (s.isPaused || s.feedback != null || s.multiplayer?.waitingForPlayer2Handoff == true) {
                    continue
                }

                val hasTotalTimer = s.mode.totalTimeSeconds != null && s.maxTimerSeconds > 0
                val hasQuestionTimer = s.perQuestionTimerEnabled

                if (!hasTotalTimer && !hasQuestionTimer) {
                    updateSession { it.copy(elapsedMs = it.elapsedMs + 1000L) }
                    continue
                }

                val nextQRem = if (hasQuestionTimer) (s.questionRemainingSeconds - 1).coerceAtLeast(0) else s.questionRemainingSeconds
                val nextTotalRem = if (hasTotalTimer) (s.remainingSeconds - 1).coerceAtLeast(0) else s.remainingSeconds

                if ((hasQuestionTimer && nextQRem in 1..5) || (hasTotalTimer && nextTotalRem in 1..5)) {
                    soundEngine.playTimerWarn()
                }

                updateSession {
                    it.copy(
                        questionRemainingSeconds = nextQRem,
                        remainingSeconds = nextTotalRem,
                        elapsedMs = it.elapsedMs + 1000L,
                    )
                }

                if (hasTotalTimer && nextTotalRem == 0) {
                    handleEndOfQuestionSet(_uiState.value.activeSession ?: s)
                    break
                } else if (hasQuestionTimer && nextQRem == 0) {
                    submitAnswer("TIMEOUT")
                }
            }
        }
    }

    private fun startAiOpponentRace(difficulty: MathDifficulty, totalQuestions: Int) {
        aiRaceJob?.cancel()
        aiRaceJob = viewModelScope.launch {
            var solved = 0
            while (solved < totalQuestions) {
                val waitMs = Random.nextLong(difficulty.aiMinSolveMs, difficulty.aiMaxSolveMs)
                delay(waitMs)
                val s = _uiState.value.activeSession ?: break
                if (s.isFinished) break
                if (s.isPaused) continue

                solved++
                val aiRight = Random.nextFloat() < difficulty.aiAccuracy
                val aiPoints = if (aiRight) (105f * difficulty.scoreMultiplier).roundToInt() else 0
                updateSession { cur ->
                    val race = cur.aiRace ?: return@updateSession cur
                    cur.copy(
                        aiRace = race.copy(
                            aiSolvedCount = solved,
                            aiCorrectCount = race.aiCorrectCount + if (aiRight) 1 else 0,
                            aiScore = race.aiScore + aiPoints,
                        ),
                    )
                }
            }
        }
    }

    private fun completeSession() {
        stopAllLoops()
        val snap = _uiState.value.activeSession ?: return
        if (snap.isFinished) return
        soundEngine.playFinishFanfare()

        val xpEarned = (snap.correctCount * 15 + snap.bestStreak * 8 + (snap.score / 40)).coerceAtLeast(15)
        val coinsEarned = (snap.correctCount * 6 + snap.bestStreak * 4).coerceAtLeast(10)
        val oldProfile = _uiState.value.profile
        val isNewBest = snap.score > oldProfile.highestScore && snap.score > 0
        val aiWon = snap.aiRace != null && snap.score >= snap.aiRace.aiScore
        val today = System.currentTimeMillis() / 86_400_000L

        // Merge topic-wise accuracy statistics (all 25 topics)
        val mergedTopics = oldProfile.topicStats.toMutableMap()
        // Merge difficulty-wise accuracy statistics (Easy / Moderate / Hard)
        val mergedDifficulties = oldProfile.difficultyStats.toMutableMap()
        // Track unique solved IDs from the 1,000-question bank
        val mergedUniqueSolved = oldProfile.uniqueSolvedIds.toMutableSet()

        snap.answeredRecords.forEach { rec ->
            val prevTopic = mergedTopics[rec.category] ?: TopicStat()
            mergedTopics[rec.category] = TopicStat(
                attempted = prevTopic.attempted + 1,
                correct = prevTopic.correct + if (rec.isCorrect) 1 else 0,
            )

            val prevDiff = mergedDifficulties[rec.difficulty] ?: TopicStat()
            mergedDifficulties[rec.difficulty] = TopicStat(
                attempted = prevDiff.attempted + 1,
                correct = prevDiff.correct + if (rec.isCorrect) 1 else 0,
            )

            if (rec.isCorrect && rec.bankId.startsWith("MM")) {
                mergedUniqueSolved.add(rec.bankId)
            }
        }

        val sessionSolveMs = snap.answeredRecords.sumOf { it.timeTakenMs }
        val updatedProfile = oldProfile.copy(
            totalGamesPlayed = oldProfile.totalGamesPlayed + 1,
            totalCorrect = oldProfile.totalCorrect + snap.correctCount,
            totalIncorrect = oldProfile.totalIncorrect + snap.incorrectCount,
            totalSolveTimeMs = oldProfile.totalSolveTimeMs + sessionSolveMs,
            highestScore = maxOf(oldProfile.highestScore, snap.score),
            bestStreak = maxOf(oldProfile.bestStreak, snap.bestStreak),
            xp = oldProfile.xp + xpEarned,
            coins = oldProfile.coins + coinsEarned,
            lastDailyChallengeEpochDay = if (snap.mode == MathGameMode.DAILY_CHALLENGE) today else oldProfile.lastDailyChallengeEpochDay,
            dailyChallengesCompleted = oldProfile.dailyChallengesCompleted + if (snap.mode == MathGameMode.DAILY_CHALLENGE) 1 else 0,
            aiWinsCount = oldProfile.aiWinsCount + if (aiWon) 1 else 0,
            topicStats = mergedTopics,
            difficultyStats = mergedDifficulties,
            uniqueSolvedIds = mergedUniqueSolved,
        )

        val runRecord = MathRunRecord(
            id = "run_${System.currentTimeMillis()}",
            timestampMillis = System.currentTimeMillis(),
            mode = snap.mode,
            difficulty = snap.difficulty,
            category = snap.category,
            score = snap.score,
            correctCount = snap.correctCount,
            totalAttempted = snap.totalAttempted,
            bestStreak = snap.bestStreak,
            avgSolveMs = snap.avgSolveMs,
        )

        val updatedTopRuns = (_uiState.value.topRuns + runRecord)
            .sortedByDescending { it.score }
            .take(25)

        val finishedSession = snap.copy(
            isFinished = true,
            isPaused = false,
            feedback = null,
            xpEarned = xpEarned,
            coinsEarned = coinsEarned,
            isNewPersonalBest = isNewBest,
        )

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                topRuns = updatedTopRuns,
                achievements = storage.computeAchievements(updatedProfile),
                activeSession = finishedSession,
            )
        }
        persistBundle()
    }

    private fun stopAllLoops() {
        timerJob?.cancel()
        aiRaceJob?.cancel()
    }

    private fun updateSession(transform: (MathSessionState) -> MathSessionState) {
        _uiState.update { ui ->
            val cur = ui.activeSession ?: return@update ui
            ui.copy(activeSession = transform(cur))
        }
    }

    private fun persistBundle() {
        val snap = _uiState.value
        viewModelScope.launch {
            storage.save(
                MathPersistedBundle(
                    profile = snap.profile,
                    settings = snap.settings,
                    topRuns = snap.topRuns,
                ),
            )
        }
    }
}
