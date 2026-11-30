package com.example.mindninja

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindninja.audio.MindNinjaSoundEngine
import com.example.mindninja.data.MindNinjaLocalStorage
import com.example.mindninja.data.MindNinjaPersistedBundle
import com.example.mindninja.engine.MindNinjaMathLogicEngine
import com.example.mindninja.engine.MindNinjaPuzzleEngines
import com.example.mindninja.model.BossBattleState
import com.example.mindninja.model.MindNinjaCatalog
import com.example.mindninja.model.NinjaAchievement
import com.example.mindninja.model.NinjaActivity
import com.example.mindninja.model.NinjaAiState
import com.example.mindninja.model.NinjaAnswerFeedback
import com.example.mindninja.model.NinjaAnsweredRecord
import com.example.mindninja.model.NinjaAvatarSkin
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaCategoryStat
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaEngineKind
import com.example.mindninja.model.NinjaGameMode
import com.example.mindninja.model.NinjaMultiplayerState
import com.example.mindninja.model.NinjaProfile
import com.example.mindninja.model.NinjaQuestion
import com.example.mindninja.model.NinjaRank
import com.example.mindninja.model.NinjaRunRecord
import com.example.mindninja.model.NinjaSettings
import com.example.mindninja.model.NinjaThemePreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class NinjaSessionState(
    val activity: NinjaActivity,
    val mode: NinjaGameMode,
    val difficulty: NinjaDifficulty,
    val roundNumber: Int = 1,
    val targetRounds: Int? = 10,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val questionSecondsLeft: Int = 20,
    val maxQuestionSeconds: Int = 20,
    val totalBlitzSecondsLeft: Int = 0,
    val hintsLeft: Int = 3,
    val revealedHint: String? = null,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val diamondsEarned: Int = 0,
    val newlyUnlockedAchievements: List<NinjaAchievement> = emptyList(),
    val rankBefore: NinjaRank = NinjaRank.BEGINNER_NINJA,
    val isNewBest: Boolean = false,

    // Quiz / Visual Canvas / Memorize-Recall
    val currentQuestion: NinjaQuestion? = null,
    val isMemorizePhase: Boolean = false,
    val memorizeProgress: Float = 1f,
    val feedback: NinjaAnswerFeedback? = null,
    val answeredRecords: List<NinjaAnsweredRecord> = emptyList(),

    // Mode Overlays
    val multiplayer: NinjaMultiplayerState? = null,
    val aiState: NinjaAiState? = null,
    val bossState: BossBattleState? = null,

    // Interactive Arcade & Board States
    val sudoku: MindNinjaPuzzleEngines.SudokuState? = null,
    val sliding: MindNinjaPuzzleEngines.SlidingPuzzleState? = null,
    val waterSort: MindNinjaPuzzleEngines.WaterSortState? = null,
    val hanoi: MindNinjaPuzzleEngines.HanoiState? = null,
    val maze: MindNinjaPuzzleEngines.MazeState? = null,
    val wordSearch: MindNinjaPuzzleEngines.WordSearchState? = null,
    val connectDots: MindNinjaPuzzleEngines.ConnectDotsState? = null,
    val blockPuzzle: MindNinjaPuzzleEngines.BlockPuzzleState? = null,
    val rubikSlice: MindNinjaPuzzleEngines.RubikSliceState? = null,
    val cardMatch: MindNinjaPuzzleEngines.CardMatchState? = null,
    val memoryGrid: MindNinjaPuzzleEngines.MemoryGridState? = null,
    val simon: MindNinjaPuzzleEngines.SimonState? = null,
    val visualGridTap: MindNinjaPuzzleEngines.VisualGridTapState? = null,
    val reactionTest: MindNinjaPuzzleEngines.ReactionTestState? = null,
    val stroopItem: MindNinjaPuzzleEngines.StroopItem? = null,
    val targetArena: MindNinjaPuzzleEngines.TargetArenaState? = null,
) {
    val totalAttempted: Int get() = correctCount + incorrectCount
    val accuracyPercent: Int
        get() = if (totalAttempted == 0) 100 else ((correctCount * 100f) / totalAttempted).toInt()
}

data class MindNinjaUiState(
    val profile: NinjaProfile = NinjaProfile(),
    val settings: NinjaSettings = NinjaSettings(),
    val achievements: List<NinjaAchievement> = emptyList(),
    val topRuns: List<NinjaRunRecord> = emptyList(),
    val selectedCategory: NinjaCategory = NinjaCategory.MEMORY,
    val selectedDifficulty: NinjaDifficulty = NinjaDifficulty.EASY,
    val selectedMode: NinjaGameMode = NinjaGameMode.SINGLE_PLAYER,
    val searchQuery: String = "",
    val dailyBanner: String? = null,
    val activeSession: NinjaSessionState? = null,
)

class MindNinjaViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = MindNinjaLocalStorage(application)
    val soundEngine = MindNinjaSoundEngine()

    private val _uiState = MutableStateFlow(MindNinjaUiState())
    val uiState: StateFlow<MindNinjaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var memorizeJob: Job? = null
    private var aiJob: Job? = null
    private var simonJob: Job? = null
    private var reactionJob: Job? = null
    private var arenaLoopJob: Job? = null
    private var cardFlipJob: Job? = null

    private val usedQuestionIds = LinkedHashSet<String>()
    private var sessionRng = Random(System.nanoTime())
    private var questionStartedMs = System.currentTimeMillis()
    private var twoPlayerSeed: Long = 0L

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
    }

    override fun onCleared() {
        super.onCleared()
        stopAllJobs()
        soundEngine.release()
    }

    fun pauseOnBackground() {
        _uiState.update { st ->
            val active = st.activeSession ?: return@update st
            if (active.isFinished || active.isPaused) st else st.copy(activeSession = active.copy(isPaused = true))
        }
    }

    // ---- Dashboard Selection ----

    fun selectCategory(category: NinjaCategory) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDifficulty(difficulty: NinjaDifficulty) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun selectMode(mode: NinjaGameMode) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // ---- Launch Any of the 115 Playable Activities ----

    fun launchActivity(
        activity: NinjaActivity,
        modeOverride: NinjaGameMode? = null,
        difficultyOverride: NinjaDifficulty? = null,
    ) {
        soundEngine.playTap()
        stopAllJobs()
        usedQuestionIds.clear()

        val ui = _uiState.value
        val difficulty = difficultyOverride ?: ui.selectedDifficulty
        val mode = modeOverride ?: resolveNaturalMode(activity, ui.selectedMode)

        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        val weekEpoch = todayEpoch / 7L
        val seed = when (mode) {
            NinjaGameMode.DAILY_CHALLENGE -> todayEpoch * 7919L + activity.number * 31L
            NinjaGameMode.WEEKLY_TOURNAMENT -> weekEpoch * 104729L + difficulty.ordinal * 17L
            else -> System.nanoTime()
        }
        twoPlayerSeed = seed
        sessionRng = Random(seed)

        val roundLimit = when {
            activity.id == "boss_level_challenge" -> null
            activity.id == "sixty_second_challenge" || mode == NinjaGameMode.TIMED_CHALLENGE -> null
            activity.id == "ninja_survival" || mode == NinjaGameMode.SURVIVAL -> null
            activity.id == "endless_brain_mode" || mode == NinjaGameMode.ENDLESS || mode == NinjaGameMode.PRACTICE -> null
            activity.id == "ultimate_iq_challenge" -> 15
            else -> mode.roundLimit ?: 10
        }
        val blitzSec = when {
            activity.id == "sixty_second_challenge" -> 60
            mode.totalTimeSeconds != null -> mode.totalTimeSeconds
            else -> 0
        }

        val baseSession = NinjaSessionState(
            activity = activity,
            mode = mode,
            difficulty = difficulty,
            roundNumber = 1,
            targetRounds = roundLimit,
            questionSecondsLeft = difficulty.baseQuestionSeconds,
            maxQuestionSeconds = difficulty.baseQuestionSeconds,
            totalBlitzSecondsLeft = blitzSec,
            rankBefore = ui.profile.rank,
            multiplayer = if (mode == NinjaGameMode.TWO_PLAYER_LOCAL) NinjaMultiplayerState() else null,
            aiState = if (mode == NinjaGameMode.VS_COMPUTER || activity.id == "ultimate_brain_battle") {
                NinjaAiState(aiName = "${difficulty.shortLabel} Sensei AI")
            } else {
                null
            },
            bossState = if (activity.id == "boss_level_challenge") {
                BossBattleState(bossName = "Cyber Shogun (${difficulty.shortLabel})", maxHp = 100, currentHp = 100, playerHearts = 3)
            } else {
                null
            },
        )

        val hydrated = hydrateEngineForSession(baseSession)
        _uiState.update { it.copy(activeSession = hydrated) }
        questionStartedMs = System.currentTimeMillis()
        startMainTimerLoop()

        if (hydrated.aiState != null) {
            startAiLoop(difficulty, roundLimit ?: 10)
        }
        if (hydrated.isMemorizePhase) {
            startMemorizeCountdown(hydrated.currentQuestion?.memoryStimulus?.displayMillis ?: difficulty.memoryShowMs)
        }
        if (hydrated.memoryGrid != null) {
            startMemoryGridFlash(difficulty.memoryShowMs)
        }
        if (hydrated.simon != null) {
            playSimonSequence()
        }
        if (hydrated.reactionTest != null) {
            scheduleReactionGreen()
        }
        if (hydrated.targetArena != null) {
            startTargetArenaLoop()
        }
    }

    fun launchRandomChallenge() {
        val pick = MindNinjaCatalog.allActivities[Random.nextInt(MindNinjaCatalog.allActivities.size)]
        launchActivity(pick, modeOverride = NinjaGameMode.RANDOM_CHALLENGE)
    }

    fun launchModeQuick(mode: NinjaGameMode) {
        val ui = _uiState.value
        val activity = when (mode) {
            NinjaGameMode.DAILY_CHALLENGE -> MindNinjaCatalog.byId["daily_ninja_mission"]!!
            NinjaGameMode.SURVIVAL -> MindNinjaCatalog.byId["ninja_survival"]!!
            NinjaGameMode.TIMED_CHALLENGE -> MindNinjaCatalog.byId["sixty_second_challenge"]!!
            NinjaGameMode.ENDLESS -> MindNinjaCatalog.byId["endless_brain_mode"]!!
            NinjaGameMode.VS_COMPUTER -> MindNinjaCatalog.byId["ultimate_brain_battle"]!!
            NinjaGameMode.RANDOM_CHALLENGE -> MindNinjaCatalog.allActivities[Random.nextInt(MindNinjaCatalog.allActivities.size)]
            else -> {
                val catActs = MindNinjaCatalog.activitiesForCategory(ui.selectedCategory)
                catActs.firstOrNull() ?: MindNinjaCatalog.allActivities.first()
            }
        }
        launchActivity(activity, modeOverride = mode)
    }

    fun launchNextChallenge() {
        val current = _uiState.value.activeSession ?: return
        val idx = MindNinjaCatalog.allActivities.indexOfFirst { it.id == current.activity.id }
        val nextAct = MindNinjaCatalog.allActivities[(idx + 1) % MindNinjaCatalog.allActivities.size]
        launchActivity(nextAct, modeOverride = current.mode, difficultyOverride = current.difficulty)
    }

    fun replayCurrentSession() {
        val current = _uiState.value.activeSession ?: return
        launchActivity(current.activity, modeOverride = current.mode, difficultyOverride = current.difficulty)
    }

    fun exitToDashboard() {
        soundEngine.playTap()
        stopAllJobs()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun finishSessionNow() {
        completeSession()
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playTap()
        updateSession { if (it.isFinished) it else it.copy(isPaused = paused) }
    }

    // ---- Quiz / Visual / Memory Recall Interactions ----

    fun skipMemorizeEarly() {
        memorizeJob?.cancel()
        questionStartedMs = System.currentTimeMillis()
        updateSession { it.copy(isMemorizePhase = false, memorizeProgress = 0f) }
    }

    fun useHint() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isFinished || s.hintsLeft <= 0) return

        // Board game smart hint for Sudoku!
        if (s.sudoku != null && !s.sudoku.isSolved) {
            val emptyIdx = s.sudoku.board.indexOfFirst { it == 0 }
            if (emptyIdx >= 0) {
                soundEngine.playTap()
                val nextBoard = s.sudoku.board.toMutableList()
                nextBoard[emptyIdx] = s.sudoku.solution[emptyIdx]
                val nextSud = s.sudoku.copy(board = nextBoard, hintsUsed = s.sudoku.hintsUsed + 1)
                updateSession { it.copy(sudoku = nextSud, hintsLeft = it.hintsLeft - 1) }
                if (nextSud.isSolved) finishBoardVictory(bonusPoints = 450)
            }
            return
        }

        val q = s.currentQuestion ?: return
        if (s.revealedHint != null || s.feedback != null) return
        soundEngine.playTap()
        updateSession { it.copy(hintsLeft = it.hintsLeft - 1, revealedHint = q.hint) }
    }

    fun submitQuizAnswer(answer: String) {
        val s = _uiState.value.activeSession ?: return
        val q = s.currentQuestion ?: return
        if (s.isPaused || s.isFinished || s.isMemorizePhase || s.feedback != null) return
        if (s.multiplayer?.waitingForHandoff == true) return

        val solveMs = (System.currentTimeMillis() - questionStartedMs).coerceAtLeast(150L)
        val isTimeout = answer == "TIMEOUT"
        val isCorrect = !isTimeout && answer.trim().equals(q.correctAnswer.trim(), ignoreCase = true)

        val nextStreak = if (isCorrect) s.streak + 1 else 0
        val nextBestStreak = maxOf(s.bestStreak, nextStreak)
        val speedBonus = if (isCorrect && solveMs < 4000L) 35 else if (isCorrect && solveMs < 7500L) 15 else 0
        val pts = if (isCorrect) (q.points + speedBonus + nextStreak * 12) else 0

        if (isCorrect) {
            if (s.bossState != null) soundEngine.playBossStrike() else soundEngine.playCorrect(nextStreak)
        } else {
            soundEngine.playWrong()
        }

        var nextBoss = s.bossState
        if (nextBoss != null) {
            nextBoss = if (isCorrect) {
                nextBoss.copy(currentHp = (nextBoss.currentHp - 20).coerceAtLeast(0))
            } else {
                nextBoss.copy(playerHearts = (nextBoss.playerHearts - 1).coerceAtLeast(0))
            }
        }

        val isSurvivalOver = (s.mode == NinjaGameMode.SURVIVAL || s.activity.id == "ninja_survival") && !isCorrect
        val isBossOver = nextBoss != null && (nextBoss.currentHp <= 0 || nextBoss.playerHearts <= 0)
        val isLastRound = s.targetRounds != null && s.roundNumber >= s.targetRounds
        val isEnding = isSurvivalOver || isBossOver || isLastRound

        val record = NinjaAnsweredRecord(
            prompt = q.prompt,
            category = q.category,
            userAnswer = if (isTimeout) "Time Up" else answer,
            correctAnswer = q.correctAnswer,
            isCorrect = isCorrect,
            explanation = q.explanation,
            pointsEarned = pts,
            timeTakenMs = solveMs,
        )

        val msg = when {
            isCorrect && nextBoss != null -> "CRITICAL HIT! -20 BOSS HP (+$pts)"
            isCorrect && nextStreak >= 3 -> "NINJA COMBO ×$nextStreak! (+$pts)"
            isCorrect -> "EXACT HIT! +$pts"
            isTimeout -> "TIME UP!"
            else -> "MISSED!"
        }

        updateSession { cur ->
            cur.copy(
                score = cur.score + pts,
                streak = nextStreak,
                bestStreak = nextBestStreak,
                correctCount = cur.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = cur.incorrectCount + if (isCorrect) 0 else 1,
                bossState = nextBoss,
                answeredRecords = cur.answeredRecords + record,
                feedback = NinjaAnswerFeedback(
                    selectedAnswer = answer,
                    isCorrect = isCorrect,
                    correctAnswer = q.correctAnswer,
                    explanation = q.explanation,
                    pointsEarned = pts,
                    message = msg,
                    isSessionEnding = isEnding,
                ),
            )
        }
    }

    fun proceedToNextRound() {
        val s = _uiState.value.activeSession ?: return
        val fb = s.feedback ?: return
        if (s.isFinished) return
        soundEngine.playTap()

        if (fb.isSessionEnding) {
            handleEndOfRunOrHandoff(s)
            return
        }

        val nextRound = s.roundNumber + 1
        // Championship escalates difficulty progressively every 3 rounds!
        val nextDiff = if (s.mode == NinjaGameMode.CHAMPIONSHIP) {
            val tier = ((nextRound - 1) / 3).coerceIn(0, NinjaDifficulty.entries.lastIndex)
            NinjaDifficulty.entries[tier]
        } else {
            s.difficulty
        }

        val nextQ = MindNinjaMathLogicEngine.generateQuestion(s.activity.id, nextDiff, sessionRng, usedQuestionIds)
        usedQuestionIds.add(nextQ.id)
        val hasMemory = nextQ.memoryStimulus != null

        updateSession {
            it.copy(
                difficulty = nextDiff,
                roundNumber = nextRound,
                currentQuestion = nextQ,
                isMemorizePhase = hasMemory,
                memorizeProgress = 1f,
                feedback = null,
                revealedHint = null,
                questionSecondsLeft = nextQ.timeLimitSeconds,
                maxQuestionSeconds = nextQ.timeLimitSeconds,
            )
        }
        questionStartedMs = System.currentTimeMillis()
        if (hasMemory) {
            startMemorizeCountdown(nextQ.memoryStimulus?.displayMillis ?: nextDiff.memoryShowMs)
        }
    }

    fun skipQuestion() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isFinished || s.feedback != null || s.currentQuestion == null) return
        soundEngine.playTap()
        val nextRound = s.roundNumber + 1
        if (s.targetRounds != null && nextRound > s.targetRounds) {
            handleEndOfRunOrHandoff(s)
            return
        }
        val nextQ = MindNinjaMathLogicEngine.generateQuestion(s.activity.id, s.difficulty, sessionRng, usedQuestionIds)
        usedQuestionIds.add(nextQ.id)
        val hasMemory = nextQ.memoryStimulus != null
        updateSession {
            it.copy(
                roundNumber = nextRound,
                currentQuestion = nextQ,
                isMemorizePhase = hasMemory,
                memorizeProgress = 1f,
                revealedHint = null,
                questionSecondsLeft = nextQ.timeLimitSeconds,
                maxQuestionSeconds = nextQ.timeLimitSeconds,
            )
        }
        questionStartedMs = System.currentTimeMillis()
        if (hasMemory) startMemorizeCountdown(nextQ.memoryStimulus?.displayMillis ?: s.difficulty.memoryShowMs)
    }

    fun startPlayer2Turn() {
        val s = _uiState.value.activeSession ?: return
        val mp = s.multiplayer ?: return
        if (!mp.waitingForHandoff) return
        soundEngine.playTap()
        usedQuestionIds.clear()
        sessionRng = Random(twoPlayerSeed) // Same exact questions for fair 2P battle!
        val reset = s.copy(
            roundNumber = 1,
            score = 0,
            streak = 0,
            bestStreak = 0,
            correctCount = 0,
            incorrectCount = 0,
            feedback = null,
            revealedHint = null,
            answeredRecords = emptyList(),
            multiplayer = mp.copy(currentPlayer = 2, waitingForHandoff = false),
        )
        val hydrated = hydrateEngineForSession(reset)
        _uiState.update { it.copy(activeSession = hydrated) }
        questionStartedMs = System.currentTimeMillis()
        startMainTimerLoop()
        if (hydrated.isMemorizePhase) startMemorizeCountdown(hydrated.currentQuestion?.memoryStimulus?.displayMillis ?: s.difficulty.memoryShowMs)
    }

    // ---- Tactile Board Game Handlers ----

    fun onSudokuSelectCell(index: Int) {
        updateSession { s ->
            val sud = s.sudoku ?: return@updateSession s
            if (index in sud.locked || sud.isSolved) return@updateSession s
            soundEngine.playTap()
            s.copy(sudoku = sud.copy(selectedCell = index))
        }
    }

    fun onSudokuEnterNumber(digit: Int) {
        val s = _uiState.value.activeSession ?: return
        val sud = s.sudoku ?: return
        val idx = sud.selectedCell ?: return
        if (idx in sud.locked || sud.isSolved) return
        val isCorrect = digit == 0 || digit == sud.solution[idx]
        val nextBoard = sud.board.toMutableList()
        nextBoard[idx] = digit
        val nextSud = sud.copy(
            board = nextBoard,
            mistakes = sud.mistakes + if (!isCorrect && digit != 0) 1 else 0,
        )
        if (isCorrect && digit != 0) soundEngine.playCorrect(1) else if (!isCorrect) soundEngine.playWrong() else soundEngine.playTap()
        updateSession {
            it.copy(
                sudoku = nextSud,
                score = it.score + if (isCorrect && digit != 0) 35 else 0,
                correctCount = it.correctCount + if (isCorrect && digit != 0) 1 else 0,
                incorrectCount = it.incorrectCount + if (!isCorrect && digit != 0) 1 else 0,
            )
        }
        if (nextSud.isSolved) finishBoardVictory(bonusPoints = (350 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onSlidingTileTap(index: Int) {
        val s = _uiState.value.activeSession ?: return
        val sl = s.sliding ?: return
        val next = MindNinjaPuzzleEngines.tapSlidingTile(sl, index)
        if (next === sl) return
        soundEngine.playTap()
        updateSession { it.copy(sliding = next, score = it.score + 10) }
        if (next.isSolved) finishBoardVictory(bonusPoints = (450 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onWaterTubeTap(tubeIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val ws = s.waterSort ?: return
        val next = MindNinjaPuzzleEngines.tapWaterTube(ws, tubeIdx)
        soundEngine.playTap()
        val poured = next.moves > ws.moves
        updateSession { it.copy(waterSort = next, score = it.score + if (poured) 25 else 0, correctCount = it.correctCount + if (poured) 1 else 0) }
        if (next.isSolved) finishBoardVictory(bonusPoints = (420 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onHanoiPegTap(pegIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val h = s.hanoi ?: return
        val next = MindNinjaPuzzleEngines.tapHanoiPeg(h, pegIdx)
        val moved = next.moves > h.moves
        if (moved) soundEngine.playCorrect(1) else soundEngine.playTap()
        updateSession { it.copy(hanoi = next, score = it.score + if (moved) 25 else 0, correctCount = it.correctCount + if (moved) 1 else 0) }
        if (next.isSolved) finishBoardVictory(bonusPoints = (500 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onMazeMove(dRow: Int, dCol: Int) {
        val s = _uiState.value.activeSession ?: return
        val m = s.maze ?: return
        val next = MindNinjaPuzzleEngines.moveMazePlayer(m, dRow, dCol)
        if (next === m) return
        soundEngine.playTap()
        updateSession { it.copy(maze = next, score = it.score + 5) }
        if (next.isSolved) finishBoardVictory(bonusPoints = (400 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onWordSearchCellTap(idx: Int) {
        val s = _uiState.value.activeSession ?: return
        val ws = s.wordSearch ?: return
        val next = MindNinjaPuzzleEngines.tapWordSearchCell(ws, idx)
        val foundNew = next.foundWords.size > ws.foundWords.size
        if (foundNew) soundEngine.playCorrect(next.foundWords.size) else soundEngine.playTap()
        updateSession {
            it.copy(
                wordSearch = next,
                score = it.score + if (foundNew) 140 else 0,
                correctCount = it.correctCount + if (foundNew) 1 else 0,
            )
        }
        if (next.isSolved) finishBoardVictory(bonusPoints = (350 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onConnectDotTap(nodeNumber: Int) {
        val s = _uiState.value.activeSession ?: return
        val cd = s.connectDots ?: return
        if (cd.isSolved) return
        if (nodeNumber == cd.nextExpected) {
            soundEngine.playCorrect(nodeNumber)
            val next = cd.copy(nextExpected = cd.nextExpected + 1)
            updateSession { it.copy(connectDots = next, score = it.score + 45, correctCount = it.correctCount + 1) }
            if (next.isSolved) finishBoardVictory(bonusPoints = (320 * s.difficulty.scoreMultiplier).roundToInt())
        } else {
            soundEngine.playWrong()
            updateSession { it.copy(incorrectCount = it.incorrectCount + 1) }
        }
    }

    fun onSelectBlockPiece(pieceId: Int) {
        soundEngine.playTap()
        updateSession { s -> s.copy(blockPuzzle = s.blockPuzzle?.copy(selectedPieceId = pieceId)) }
    }

    fun onPlaceBlockCell(row: Int, col: Int) {
        val s = _uiState.value.activeSession ?: return
        val bp = s.blockPuzzle ?: return
        val next = MindNinjaPuzzleEngines.placeBlockPiece(bp, row, col, sessionRng)
        if (next === bp) return
        val cleared = next.linesCleared > bp.linesCleared
        if (cleared) soundEngine.playCorrect(next.linesCleared) else soundEngine.playTap()
        updateSession {
            it.copy(
                blockPuzzle = next,
                score = next.boardScore,
                correctCount = it.correctCount + if (cleared) 1 else 0,
            )
        }
        if (next.isSolved) finishBoardVictory(bonusPoints = (420 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onRubikShift(isRow: Boolean, index: Int, dir: Int) {
        val s = _uiState.value.activeSession ?: return
        val rk = s.rubikSlice ?: return
        val next = if (isRow) MindNinjaPuzzleEngines.shiftRubikRow(rk, index, dir) else MindNinjaPuzzleEngines.shiftRubikCol(rk, index, dir)
        soundEngine.playTap()
        updateSession { it.copy(rubikSlice = next, score = it.score + 10) }
        if (next.isSolved) finishBoardVictory(bonusPoints = (460 * s.difficulty.scoreMultiplier).roundToInt())
    }

    fun onCardMatchTap(cardIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val cm = s.cardMatch ?: return
        val card = cm.cards.getOrNull(cardIdx) ?: return
        if (card.isFaceUp || card.isMatched) return
        val currentlyOpen = cm.cards.filter { it.isFaceUp && !it.isMatched }
        if (currentlyOpen.size >= 2) return

        soundEngine.playTap()
        val flipped = cm.cards.mapIndexed { i, c -> if (i == cardIdx) c.copy(isFaceUp = true) else c }
        val openAfter = flipped.filter { it.isFaceUp && !it.isMatched }
        if (openAfter.size == 2) {
            val a = openAfter[0]
            val b = openAfter[1]
            if (a.symbol == b.symbol) {
                soundEngine.playCorrect(cm.matchesFound + 1)
                val matched = flipped.map { if (it.id == a.id || it.id == b.id) it.copy(isMatched = true) else it }
                val nextCm = cm.copy(cards = matched, moves = cm.moves + 1, matchesFound = cm.matchesFound + 1)
                updateSession { it.copy(cardMatch = nextCm, score = it.score + 120, correctCount = it.correctCount + 1) }
                if (nextCm.isSolved) finishBoardVictory(bonusPoints = (350 * s.difficulty.scoreMultiplier).roundToInt())
            } else {
                val tempCm = cm.copy(cards = flipped, moves = cm.moves + 1)
                updateSession { it.copy(cardMatch = tempCm, incorrectCount = it.incorrectCount + 1) }
                cardFlipJob?.cancel()
                cardFlipJob = viewModelScope.launch {
                    delay(650L)
                    updateSession { cur ->
                        val curCm = cur.cardMatch ?: return@updateSession cur
                        val closed = curCm.cards.map { if (!it.isMatched) it.copy(isFaceUp = false) else it }
                        cur.copy(cardMatch = curCm.copy(cards = closed))
                    }
                }
            }
        } else {
            updateSession { it.copy(cardMatch = cm.copy(cards = flipped)) }
        }
    }

    fun onMemoryGridCellTap(cellIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val mg = s.memoryGrid ?: return
        if (mg.isShowingPattern || cellIdx in mg.tappedCells || cellIdx in mg.wrongCells) return

        if (cellIdx in mg.targetCells) {
            soundEngine.playCorrect(mg.tappedCells.size + 1)
            val next = mg.copy(tappedCells = mg.tappedCells + cellIdx)
            updateSession { it.copy(memoryGrid = next, score = it.score + 45, correctCount = it.correctCount + 1) }
            if (next.isRoundComplete) {
                if (next.round >= next.maxRounds) {
                    finishBoardVictory(bonusPoints = (300 * s.difficulty.scoreMultiplier).roundToInt())
                } else {
                    val nextRoundGrid = MindNinjaPuzzleEngines.createMemoryGridRound(s.difficulty, next.round + 1, sessionRng)
                    updateSession { it.copy(memoryGrid = nextRoundGrid, roundNumber = next.round + 1) }
                    startMemoryGridFlash(s.difficulty.memoryShowMs)
                }
            }
        } else {
            soundEngine.playWrong()
            updateSession { it.copy(memoryGrid = mg.copy(wrongCells = mg.wrongCells + cellIdx), incorrectCount = it.incorrectCount + 1) }
        }
    }

    fun onSimonPadTap(padIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val sm = s.simon ?: return
        if (sm.isPlayingSequence) return
        soundEngine.playPadTone(padIdx)

        val expected = sm.sequence.getOrNull(sm.inputIndex) ?: return
        if (padIdx == expected) {
            val nextIdx = sm.inputIndex + 1
            updateSession { it.copy(score = it.score + 40, correctCount = it.correctCount + 1, simon = sm.copy(inputIndex = nextIdx, activeFlashPad = padIdx)) }
            viewModelScope.launch {
                delay(160L)
                updateSession { cur -> cur.copy(simon = cur.simon?.copy(activeFlashPad = null)) }
            }
            if (nextIdx >= sm.sequence.size) {
                if (sm.round >= sm.maxRounds) {
                    finishBoardVictory(bonusPoints = (360 * s.difficulty.scoreMultiplier).roundToInt())
                } else {
                    val nextSm = MindNinjaPuzzleEngines.createSimonRound(s.difficulty, sm.round + 1, sm.soundFocused, sessionRng)
                    updateSession { it.copy(simon = nextSm, roundNumber = sm.round + 1) }
                    playSimonSequence()
                }
            }
        } else {
            soundEngine.playWrong()
            updateSession { it.copy(incorrectCount = it.incorrectCount + 1, simon = sm.copy(inputIndex = 0)) }
            playSimonSequence()
        }
    }

    fun onVisualGridTapCell(cellIdx: Int) {
        val s = _uiState.value.activeSession ?: return
        val vg = s.visualGridTap ?: return
        if (cellIdx in vg.foundIndices) return
        if (cellIdx in vg.targetIndices) {
            soundEngine.playCorrect(vg.foundIndices.size + 1)
            val next = vg.copy(foundIndices = vg.foundIndices + cellIdx)
            updateSession { it.copy(visualGridTap = next, score = it.score + 110, correctCount = it.correctCount + 1) }
            if (next.foundIndices.size >= next.targetIndices.size) {
                if (next.round >= next.maxRounds) {
                    finishBoardVictory(bonusPoints = (250 * s.difficulty.scoreMultiplier).roundToInt())
                } else {
                    val nextGrid = MindNinjaPuzzleEngines.createVisualGridTap(
                        s.difficulty, s.activity.id == "find_hidden_objects", next.round + 1, sessionRng,
                    )
                    updateSession { it.copy(visualGridTap = nextGrid, roundNumber = next.round + 1) }
                }
            }
        } else {
            soundEngine.playWrong()
            updateSession { it.copy(incorrectCount = it.incorrectCount + 1) }
        }
    }

    fun onReactionPadTap() {
        val s = _uiState.value.activeSession ?: return
        val rt = s.reactionTest ?: return
        when (rt.phase) {
            MindNinjaPuzzleEngines.ReactionPhase.WAITING_RED -> {
                reactionJob?.cancel()
                soundEngine.playWrong()
                updateSession { it.copy(reactionTest = rt.copy(phase = MindNinjaPuzzleEngines.ReactionPhase.TOO_EARLY), incorrectCount = it.incorrectCount + 1) }
                scheduleReactionGreen()
            }
            MindNinjaPuzzleEngines.ReactionPhase.READY_GREEN -> {
                val reactionMs = (System.currentTimeMillis() - rt.greenShownAtMs).coerceAtLeast(80L)
                soundEngine.playCorrect(rt.round)
                val pts = (450 - (reactionMs / 2).toInt()).coerceIn(60, 400)
                val updatedTimes = rt.reactionTimesMs + reactionMs
                val nextRt = rt.copy(
                    phase = MindNinjaPuzzleEngines.ReactionPhase.RESULT_SHOWN,
                    lastReactionMs = reactionMs,
                    reactionTimesMs = updatedTimes,
                )
                updateSession { it.copy(reactionTest = nextRt, score = it.score + pts, correctCount = it.correctCount + 1) }
                if (rt.round >= rt.maxRounds) {
                    viewModelScope.launch {
                        delay(700L)
                        finishBoardVictory(bonusPoints = 200)
                    }
                } else {
                    viewModelScope.launch {
                        delay(850L)
                        updateSession { cur ->
                            val curRt = cur.reactionTest ?: return@updateSession cur
                            cur.copy(
                                roundNumber = curRt.round + 1,
                                reactionTest = curRt.copy(round = curRt.round + 1, phase = MindNinjaPuzzleEngines.ReactionPhase.WAITING_RED),
                            )
                        }
                        scheduleReactionGreen()
                    }
                }
            }
            else -> Unit
        }
    }

    fun onStroopOptionTap(choice: String) {
        val s = _uiState.value.activeSession ?: return
        val item = s.stroopItem ?: return
        val isCorrect = choice == item.correctAnswer
        val pts = if (isCorrect) (110 * s.difficulty.scoreMultiplier).roundToInt() else 0
        if (isCorrect) soundEngine.playCorrect(s.streak + 1) else soundEngine.playWrong()

        val limit = s.targetRounds ?: 12
        val nextRound = s.roundNumber + 1
        val nextItem = MindNinjaPuzzleEngines.createStroopItem(s.difficulty, s.activity.id == "color_switching", sessionRng)
        updateSession {
            it.copy(
                score = it.score + pts,
                streak = if (isCorrect) it.streak + 1 else 0,
                bestStreak = maxOf(it.bestStreak, if (isCorrect) it.streak + 1 else 0),
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = it.incorrectCount + if (isCorrect) 0 else 1,
                roundNumber = nextRound,
                stroopItem = nextItem,
            )
        }
        if (nextRound > limit) completeSession()
    }

    fun onArenaOrbTap(orbId: Int) {
        val s = _uiState.value.activeSession ?: return
        val arena = s.targetArena ?: return
        val orb = arena.orbs.firstOrNull { it.id == orbId } ?: return
        if (orb.isHit) return

        val isSeq = arena.activityId == "follow_the_sequence"
        val validHit = if (isSeq) orb.sequenceNumber == arena.nextSequence else orb.isTarget

        if (validHit) {
            soundEngine.playCorrect(arena.hits + 1)
            val newHits = arena.hits + 1
            val updatedOrbs = arena.orbs.map { if (it.id == orbId) it.copy(isHit = true) else it }
            val allTargetsGone = updatedOrbs.none { it.isTarget && !it.isHit }
            val nextOrbs = if (!isSeq && allTargetsGone && newHits < arena.targetHitsGoal) {
                MindNinjaPuzzleEngines.spawnTargetWave(
                    arena.activityId,
                    arena.orbs.size,
                    0.012f + s.difficulty.ordinal * 0.006f,
                    arena.activityId in setOf("target_tracking", "moving_object_tracking", "distraction_test", "focus_challenge"),
                    sessionRng,
                )
            } else {
                updatedOrbs
            }
            val nextArena = arena.copy(
                orbs = nextOrbs,
                hits = newHits,
                nextSequence = if (isSeq) arena.nextSequence + 1 else arena.nextSequence,
            )
            updateSession { it.copy(targetArena = nextArena, score = it.score + (90 * s.difficulty.scoreMultiplier).roundToInt(), correctCount = it.correctCount + 1) }
            if (nextArena.hits >= nextArena.targetHitsGoal) {
                finishBoardVictory(bonusPoints = 220)
            }
        } else {
            soundEngine.playWrong()
            updateSession { it.copy(targetArena = arena.copy(wrongTaps = arena.wrongTaps + 1), incorrectCount = it.incorrectCount + 1) }
        }
    }

    // ---- Rewards, Dojo Customization & Settings ----

    fun claimDailyLoginReward() {
        val today = System.currentTimeMillis() / 86_400_000L
        val p = _uiState.value.profile
        if (p.lastDailyLoginEpochDay >= today) return
        soundEngine.playVictory()
        val consecutive = p.lastDailyLoginEpochDay == today - 1
        val streak = if (consecutive) (p.dailyStreak % 7) + 1 else 1
        val coins = 80 + streak * 40
        val diamonds = 3 + streak
        val xp = 60 + streak * 25
        val updated = p.copy(
            coins = p.coins + coins,
            diamonds = p.diamonds + diamonds,
            xp = p.xp + xp,
            dailyStreak = streak,
            lastDailyLoginEpochDay = today,
        )
        _uiState.update {
            it.copy(
                profile = updated,
                achievements = storage.computeAchievements(updated),
                dailyBanner = "Day $streak Ninja Reward: +$coins 🪙  +$diamonds 💎  +$xp XP!",
            )
        }
        persist()
    }

    fun selectOrBuyTheme(preset: NinjaThemePreset) {
        val ui = _uiState.value
        val p = ui.profile
        if (preset.id in p.unlockedThemeIds) {
            soundEngine.playTap()
            updateSettings(ui.settings.copy(selectedThemeId = preset.id))
        } else if (p.coins >= preset.coinCost) {
            soundEngine.playVictory()
            val updatedProfile = p.copy(
                coins = p.coins - preset.coinCost,
                unlockedThemeIds = p.unlockedThemeIds + preset.id,
            )
            _uiState.update {
                it.copy(
                    profile = updatedProfile,
                    settings = it.settings.copy(selectedThemeId = preset.id),
                )
            }
            persist()
        }
    }

    fun selectOrBuySkin(skin: NinjaAvatarSkin) {
        val ui = _uiState.value
        val p = ui.profile
        if (skin.id in p.unlockedSkinIds) {
            soundEngine.playTap()
            updateSettings(ui.settings.copy(selectedSkinId = skin.id))
        } else if (p.diamonds >= skin.diamondCost) {
            soundEngine.playVictory()
            val updatedProfile = p.copy(
                diamonds = p.diamonds - skin.diamondCost,
                unlockedSkinIds = p.unlockedSkinIds + skin.id,
            )
            _uiState.update {
                it.copy(
                    profile = updatedProfile,
                    settings = it.settings.copy(selectedSkinId = skin.id),
                )
            }
            persist()
        }
    }

    fun updateSettings(newSettings: NinjaSettings) {
        soundEngine.enabled = newSettings.soundEnabled
        _uiState.update { it.copy(settings = newSettings) }
        persist()
    }

    // ---- Internal Hydration & Loops ----

    private fun resolveNaturalMode(activity: NinjaActivity, preferred: NinjaGameMode): NinjaGameMode = when (activity.id) {
        "ninja_survival" -> NinjaGameMode.SURVIVAL
        "sixty_second_challenge" -> NinjaGameMode.TIMED_CHALLENGE
        "daily_ninja_mission" -> NinjaGameMode.DAILY_CHALLENGE
        "endless_brain_mode" -> NinjaGameMode.ENDLESS
        "ultimate_brain_battle" -> NinjaGameMode.VS_COMPUTER
        else -> preferred
    }

    private fun hydrateEngineForSession(base: NinjaSessionState): NinjaSessionState {
        val act = base.activity
        val diff = base.difficulty
        return when (act.engine) {
            NinjaEngineKind.QUIZ_CHALLENGE, NinjaEngineKind.VISUAL_CANVAS_QUIZ, NinjaEngineKind.MEMORIZE_RECALL -> {
                val q = MindNinjaMathLogicEngine.generateQuestion(act.id, diff, sessionRng, usedQuestionIds)
                usedQuestionIds.add(q.id)
                base.copy(
                    currentQuestion = q,
                    isMemorizePhase = q.memoryStimulus != null,
                    memorizeProgress = 1f,
                    questionSecondsLeft = q.timeLimitSeconds,
                    maxQuestionSeconds = q.timeLimitSeconds,
                )
            }
            NinjaEngineKind.SUDOKU_BOARD -> base.copy(sudoku = MindNinjaPuzzleEngines.createSudoku(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.SLIDING_BOARD -> base.copy(sliding = MindNinjaPuzzleEngines.createSlidingPuzzle(diff, act.id == "jigsaw_puzzle", sessionRng), targetRounds = null)
            NinjaEngineKind.WATER_SORT_BOARD -> base.copy(waterSort = MindNinjaPuzzleEngines.createWaterSort(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.HANOI_BOARD -> base.copy(hanoi = MindNinjaPuzzleEngines.createHanoi(diff), targetRounds = null)
            NinjaEngineKind.MAZE_BOARD -> base.copy(maze = MindNinjaPuzzleEngines.createMaze(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.WORD_SEARCH_BOARD -> base.copy(wordSearch = MindNinjaPuzzleEngines.createWordSearch(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.CONNECT_DOTS_BOARD -> base.copy(connectDots = MindNinjaPuzzleEngines.createConnectDots(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.BLOCK_PUZZLE_BOARD -> base.copy(blockPuzzle = MindNinjaPuzzleEngines.createBlockPuzzle(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.RUBIK_SLICE_BOARD -> base.copy(rubikSlice = MindNinjaPuzzleEngines.createRubikSlice(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.CARD_MATCHING -> base.copy(cardMatch = MindNinjaPuzzleEngines.createCardMatch(diff, sessionRng), targetRounds = null)
            NinjaEngineKind.MEMORY_GRID -> base.copy(memoryGrid = MindNinjaPuzzleEngines.createMemoryGridRound(diff, 1, sessionRng), targetRounds = 5)
            NinjaEngineKind.SEQUENCE_SIMON -> base.copy(simon = MindNinjaPuzzleEngines.createSimonRound(diff, 1, act.id == "sound_memory", sessionRng), targetRounds = 5)
            NinjaEngineKind.VISUAL_GRID_TAP -> base.copy(visualGridTap = MindNinjaPuzzleEngines.createVisualGridTap(diff, act.id == "find_hidden_objects", 1, sessionRng), targetRounds = 6)
            NinjaEngineKind.REACTION_TEST -> base.copy(reactionTest = MindNinjaPuzzleEngines.ReactionTestState(), targetRounds = 5)
            NinjaEngineKind.STROOP_ARENA -> base.copy(stroopItem = MindNinjaPuzzleEngines.createStroopItem(diff, act.id == "color_switching", sessionRng), targetRounds = 12)
            NinjaEngineKind.TARGET_ARENA -> base.copy(targetArena = MindNinjaPuzzleEngines.createTargetArena(act.id, diff, sessionRng), targetRounds = null)
        }
    }

    private fun startMemorizeCountdown(durationMs: Long) {
        memorizeJob?.cancel()
        memorizeJob = viewModelScope.launch {
            val steps = 24
            val stepMs = (durationMs / steps).coerceAtLeast(40L)
            for (i in steps downTo 1) {
                updateSession { it.copy(memorizeProgress = i.toFloat() / steps.toFloat()) }
                delay(stepMs)
            }
            questionStartedMs = System.currentTimeMillis()
            updateSession { it.copy(isMemorizePhase = false, memorizeProgress = 0f) }
        }
    }

    private fun startMemoryGridFlash(durationMs: Long) {
        memorizeJob?.cancel()
        memorizeJob = viewModelScope.launch {
            delay(durationMs)
            updateSession { s -> s.copy(memoryGrid = s.memoryGrid?.copy(isShowingPattern = false)) }
        }
    }

    private fun playSimonSequence() {
        simonJob?.cancel()
        simonJob = viewModelScope.launch {
            updateSession { s -> s.copy(simon = s.simon?.copy(isPlayingSequence = true, activeFlashPad = null)) }
            delay(500L)
            val seq = _uiState.value.activeSession?.simon?.sequence ?: return@launch
            for (pad in seq) {
                soundEngine.playPadTone(pad)
                updateSession { s -> s.copy(simon = s.simon?.copy(activeFlashPad = pad)) }
                delay(420L)
                updateSession { s -> s.copy(simon = s.simon?.copy(activeFlashPad = null)) }
                delay(180L)
            }
            updateSession { s -> s.copy(simon = s.simon?.copy(isPlayingSequence = false)) }
        }
    }

    private fun scheduleReactionGreen() {
        reactionJob?.cancel()
        reactionJob = viewModelScope.launch {
            val waitMs = Random.nextLong(1400L, 3600L)
            delay(waitMs)
            updateSession { s ->
                val rt = s.reactionTest ?: return@updateSession s
                s.copy(
                    reactionTest = rt.copy(
                        phase = MindNinjaPuzzleEngines.ReactionPhase.READY_GREEN,
                        greenShownAtMs = System.currentTimeMillis(),
                    ),
                )
            }
            soundEngine.playTap()
        }
    }

    private fun startTargetArenaLoop() {
        arenaLoopJob?.cancel()
        arenaLoopJob = viewModelScope.launch {
            var tickCount = 0
            while (true) {
                delay(50L)
                val s = _uiState.value.activeSession ?: break
                val arena = s.targetArena ?: break
                if (s.isFinished) break
                if (s.isPaused) continue

                tickCount++
                val movedOrbs = arena.orbs.map { orb ->
                    if (orb.isHit || (orb.vx == 0f && orb.vy == 0f)) {
                        orb
                    } else {
                        var nx = orb.xFrac + orb.vx
                        var ny = orb.yFrac + orb.vy
                        var nvx = orb.vx
                        var nvy = orb.vy
                        if (nx < 0.12f || nx > 0.88f) {
                            nvx = -nvx
                            nx = nx.coerceIn(0.12f, 0.88f)
                        }
                        if (ny < 0.12f || ny > 0.88f) {
                            nvy = -nvy
                            ny = ny.coerceIn(0.12f, 0.88f)
                        }
                        orb.copy(xFrac = nx, yFrac = ny, vx = nvx, vy = nvy)
                    }
                }
                val secDec = if (tickCount % 20 == 0) 1 else 0
                val nextSec = (arena.secondsLeft - secDec).coerceAtLeast(0)
                updateSession { it.copy(targetArena = arena.copy(orbs = movedOrbs, secondsLeft = nextSec)) }
                if (nextSec == 0) {
                    completeSession()
                    break
                }
            }
        }
    }

    private fun startMainTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value.activeSession ?: break
                if (s.isFinished) break
                if (s.isPaused || s.feedback != null || s.isMemorizePhase || s.multiplayer?.waitingForHandoff == true) continue

                val hasBlitz = s.totalBlitzSecondsLeft > 0
                val hasPerQ = s.currentQuestion != null && s.mode.usesPerQuestionTimer
                val nextQSec = if (hasPerQ) (s.questionSecondsLeft - 1).coerceAtLeast(0) else s.questionSecondsLeft
                val nextBlitz = if (hasBlitz) (s.totalBlitzSecondsLeft - 1).coerceAtLeast(0) else 0

                if ((hasPerQ && nextQSec in 1..4) || (hasBlitz && nextBlitz in 1..5)) {
                    soundEngine.playTimerWarn()
                }

                updateSession {
                    it.copy(
                        elapsedSeconds = it.elapsedSeconds + 1,
                        questionSecondsLeft = nextQSec,
                        totalBlitzSecondsLeft = nextBlitz,
                    )
                }

                if (hasBlitz && nextBlitz == 0) {
                    handleEndOfRunOrHandoff(_uiState.value.activeSession ?: s)
                    break
                } else if (hasPerQ && nextQSec == 0) {
                    submitQuizAnswer("TIMEOUT")
                }
            }
        }
    }

    private fun startAiLoop(diff: NinjaDifficulty, totalRounds: Int) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            var solved = 0
            while (solved < totalRounds) {
                delay(Random.nextLong(diff.aiMinMs, diff.aiMaxMs))
                val s = _uiState.value.activeSession ?: break
                if (s.isFinished) break
                if (s.isPaused) continue
                solved++
                val right = Random.nextFloat() < diff.aiAccuracy
                val pts = if (right) (110 * diff.scoreMultiplier).roundToInt() else 0
                updateSession { cur ->
                    val ai = cur.aiState ?: return@updateSession cur
                    cur.copy(
                        aiState = ai.copy(
                            aiSolved = solved,
                            aiCorrect = ai.aiCorrect + if (right) 1 else 0,
                            aiScore = ai.aiScore + pts,
                        ),
                    )
                }
            }
        }
    }

    private fun finishBoardVictory(bonusPoints: Int) {
        updateSession { it.copy(score = it.score + bonusPoints, correctCount = it.correctCount.coerceAtLeast(1)) }
        completeSession()
    }

    private fun handleEndOfRunOrHandoff(snap: NinjaSessionState) {
        val mp = snap.multiplayer
        if (snap.mode == NinjaGameMode.TWO_PLAYER_LOCAL && mp != null && mp.currentPlayer == 1) {
            timerJob?.cancel()
            updateSession {
                it.copy(
                    feedback = null,
                    multiplayer = mp.copy(
                        player1Score = it.score,
                        player1Correct = it.correctCount,
                        waitingForHandoff = true,
                    ),
                )
            }
        } else {
            completeSession()
        }
    }

    private fun completeSession() {
        stopAllJobs()
        val snap = _uiState.value.activeSession ?: return
        if (snap.isFinished) return
        soundEngine.playVictory()

        val oldProfile = _uiState.value.profile
        val oldUnlockedIds = storage.computeAchievements(oldProfile).filter { it.isUnlocked }.map { it.id }.toSet()

        val isDaily = snap.mode == NinjaGameMode.DAILY_CHALLENGE || snap.activity.id == "daily_ninja_mission"
        val rewardMult = if (isDaily) 2 else 1
        val xpEarned = ((snap.correctCount * 22 + snap.score / 25 + snap.bestStreak * 10).coerceAtLeast(30)) * rewardMult
        val coinsEarned = ((snap.correctCount * 10 + snap.score / 40).coerceAtLeast(15)) * rewardMult
        val bossWon = snap.bossState != null && snap.bossState.currentHp <= 0
        val aiWon = snap.aiState != null && snap.score >= snap.aiState.aiScore
        val diamondsEarned = (if (bossWon) 5 else 0) + (if (isDaily) 3 else 1) + (if (snap.accuracyPercent >= 85 && snap.correctCount >= 3) 2 else 0)

        val mergedCats = oldProfile.categoryStats.toMutableMap()
        val prevCat = mergedCats[snap.activity.category] ?: NinjaCategoryStat()
        mergedCats[snap.activity.category] = NinjaCategoryStat(
            attempted = prevCat.attempted + snap.totalAttempted.coerceAtLeast(1),
            correct = prevCat.correct + snap.correctCount,
            bestScore = maxOf(prevCat.bestScore, snap.score),
        )

        val today = System.currentTimeMillis() / 86_400_000L
        val thisWeek = today / 7L
        val isNewBest = snap.score > oldProfile.bestScore && snap.score > 0

        val updatedProfile = oldProfile.copy(
            totalGamesPlayed = oldProfile.totalGamesPlayed + 1,
            totalCorrect = oldProfile.totalCorrect + snap.correctCount,
            totalIncorrect = oldProfile.totalIncorrect + snap.incorrectCount,
            xp = oldProfile.xp + xpEarned,
            coins = oldProfile.coins + coinsEarned,
            diamonds = oldProfile.diamonds + diamondsEarned,
            bestScore = maxOf(oldProfile.bestScore, snap.score),
            bestStreak = maxOf(oldProfile.bestStreak, snap.bestStreak),
            lastDailyChallengeEpochDay = if (isDaily) today else oldProfile.lastDailyChallengeEpochDay,
            weeklyBestScore = if (snap.mode == NinjaGameMode.WEEKLY_TOURNAMENT) maxOf(oldProfile.weeklyBestScore, snap.score) else oldProfile.weeklyBestScore,
            lastWeeklyEpochWeek = if (snap.mode == NinjaGameMode.WEEKLY_TOURNAMENT) thisWeek else oldProfile.lastWeeklyEpochWeek,
            bossesDefeated = oldProfile.bossesDefeated + if (bossWon) 1 else 0,
            aiWins = oldProfile.aiWins + if (aiWon) 1 else 0,
            playedActivityIds = oldProfile.playedActivityIds + snap.activity.id,
            categoryStats = mergedCats,
        )

        val allNewAchs = storage.computeAchievements(updatedProfile)
        val newlyUnlocked = allNewAchs.filter { it.isUnlocked && it.id !in oldUnlockedIds }

        val runRecord = NinjaRunRecord(
            id = "mn_${System.currentTimeMillis()}",
            timestampMillis = System.currentTimeMillis(),
            activityTitle = snap.activity.title,
            category = snap.activity.category,
            difficulty = snap.difficulty,
            mode = snap.mode,
            score = snap.score,
            accuracyPercent = snap.accuracyPercent,
            correctCount = snap.correctCount,
            totalCount = snap.totalAttempted.coerceAtLeast(1),
        )

        val updatedRuns = (_uiState.value.topRuns + runRecord)
            .sortedByDescending { it.score }
            .take(30)

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                topRuns = updatedRuns,
                achievements = allNewAchs,
                activeSession = snap.copy(
                    isFinished = true,
                    isPaused = false,
                    feedback = null,
                    xpEarned = xpEarned,
                    coinsEarned = coinsEarned,
                    diamondsEarned = diamondsEarned,
                    newlyUnlockedAchievements = newlyUnlocked,
                    isNewBest = isNewBest,
                ),
            )
        }
        persist()
    }

    private fun stopAllJobs() {
        timerJob?.cancel()
        memorizeJob?.cancel()
        aiJob?.cancel()
        simonJob?.cancel()
        reactionJob?.cancel()
        arenaLoopJob?.cancel()
        cardFlipJob?.cancel()
    }

    private fun updateSession(transform: (NinjaSessionState) -> NinjaSessionState) {
        _uiState.update { ui ->
            val cur = ui.activeSession ?: return@update ui
            ui.copy(activeSession = transform(cur))
        }
    }

    private fun persist() {
        val snap = _uiState.value
        viewModelScope.launch {
            storage.save(MindNinjaPersistedBundle(snap.profile, snap.settings, snap.topRuns))
        }
    }
}
