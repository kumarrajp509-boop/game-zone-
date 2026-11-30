package com.example.arrowpuzzle

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.arrowpuzzle.audio.ArrowSoundEngine
import com.example.arrowpuzzle.data.ArrowLocalStorage
import com.example.arrowpuzzle.data.ArrowPersistedBundle
import com.example.arrowpuzzle.engine.ArrowPuzzleGenerator
import com.example.arrowpuzzle.model.ArrowAchievement
import com.example.arrowpuzzle.model.ArrowAnimal
import com.example.arrowpuzzle.model.ArrowBoardTheme
import com.example.arrowpuzzle.model.ArrowDifficulty
import com.example.arrowpuzzle.model.ArrowLevelRecord
import com.example.arrowpuzzle.model.ArrowLevelSpec
import com.example.arrowpuzzle.model.ArrowPiece
import com.example.arrowpuzzle.model.ArrowProgressProfile
import com.example.arrowpuzzle.model.ArrowPuzzleBoard
import com.example.arrowpuzzle.model.ArrowSettings
import com.example.arrowpuzzle.model.ArrowStyle
import com.example.performance.PerformanceConfigHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SlidingOutArrow(
    val piece: ArrowPiece,
    val progress: Float = 0f, // 0f -> 1f glide out
)

data class BlockedBumpState(
    val arrowId: Int,
    val progress: Float = 0f, // 0f -> 1f bump & return
)

data class ArrowSessionState(
    val board: ArrowPuzzleBoard,
    val remainingArrows: List<ArrowPiece>,
    val undoStack: List<ArrowPiece> = emptyList(),
    val slidingOut: List<SlidingOutArrow> = emptyList(),
    val blockedBump: BlockedBumpState? = null,
    val hintedArrowId: Int? = null,
    val movesMade: Int = 0,
    val mistakes: Int = 0,
    val comboCount: Int = 0,
    val hintsUsedInLevel: Int = 0,
    val elapsedSeconds: Int = 0,
    val timeLeftSeconds: Int? = null,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val isFailed: Boolean = false,
    val failReason: String? = null,
    val starsEarned: Int = 0,
    val scoreEarned: Int = 0,
    val coinsEarned: Int = 0,
) {
    val totalArrows: Int get() = board.arrows.size
    val clearedArrows: Int get() = (totalArrows - remainingArrows.size).coerceAtLeast(0)
    val progressFraction: Float
        get() = if (totalArrows == 0) 1f else (clearedArrows.toFloat() / totalArrows.toFloat()).coerceIn(0f, 1f)
    val heartsLeft: Int get() = (board.spec.maxMistakes - mistakes).coerceAtLeast(0)
}

enum class ArrowHomeTab {
    EASY,
    MODERATE,
    HARD,
    ANIMALS,
    STYLES,
}

data class ArrowPuzzleUiState(
    val profile: ArrowProgressProfile = ArrowProgressProfile(),
    val settings: ArrowSettings = ArrowSettings(),
    val achievements: List<ArrowAchievement> = emptyList(),
    val selectedTab: ArrowHomeTab = ArrowHomeTab.EASY,
    val activeSession: ArrowSessionState? = null,
    val toastMessage: String? = null,
)

class ArrowPuzzleViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = ArrowLocalStorage(application)
    val soundEngine = ArrowSoundEngine()

    private val _uiState = MutableStateFlow(ArrowPuzzleUiState())
    val uiState: StateFlow<ArrowPuzzleUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var animLoopJob: Job? = null

    init {
        viewModelScope.launch {
            val bundle = storage.load()
            soundEngine.soundEnabled = bundle.settings.soundEnabled
            soundEngine.musicEnabled = bundle.settings.musicEnabled
            _uiState.update {
                it.copy(
                    profile = bundle.profile,
                    settings = bundle.settings,
                    achievements = storage.computeAchievements(bundle.profile),
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopLoops()
        soundEngine.release()
    }

    fun pauseOnBackground() {
        soundEngine.stopAll()
        animLoopJob?.cancel()
        updateSession { if (it.isCompleted || it.isFailed) it else it.copy(isPaused = true) }
    }

    // ---- Navigation & Level Launchers ----

    fun selectHomeTab(tab: ArrowHomeTab) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun startLevel(levelNumber: Int) {
        val lvl = levelNumber.coerceIn(1, 500)
        val spec = ArrowPuzzleGenerator.specForLevel(lvl)
        launchSpec(spec)
    }

    fun startNextUnlockedLevel() {
        val next = _uiState.value.profile.highestUnlockedLevel.coerceIn(1, 500)
        startLevel(next)
    }

    fun startDailySpecial() {
        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        launchSpec(ArrowPuzzleGenerator.dailySpecialSpec(todayEpoch))
    }

    fun startAnimalLevel(animal: ArrowAnimal, difficulty: ArrowDifficulty = ArrowDifficulty.MODERATE) {
        val seed = (animal.ordinal + 1) * 99991L + difficulty.ordinal * 7919L + System.currentTimeMillis() / 10_000L
        launchSpec(ArrowPuzzleGenerator.customSpec(difficulty, ArrowStyle.ANIMAL_SHAPE, animal, seed))
    }

    fun startStyleChallenge(style: ArrowStyle, difficulty: ArrowDifficulty = ArrowDifficulty.MODERATE) {
        launchSpec(ArrowPuzzleGenerator.customSpec(difficulty, style, null, System.nanoTime()))
    }

    fun startRandomPuzzle(difficulty: ArrowDifficulty) {
        val styles = listOf(
            ArrowStyle.CLASSIC_ESCAPE,
            ArrowStyle.ANIMAL_SHAPE,
            ArrowStyle.GEOMETRIC_SHAPE,
            ArrowStyle.SPIRAL,
            ArrowStyle.SYMMETRICAL,
            ArrowStyle.ZIGZAG,
            ArrowStyle.CIRCULAR,
        )
        val style = styles[(System.nanoTime() % styles.size).toInt().let { if (it < 0) -it else it }]
        launchSpec(ArrowPuzzleGenerator.customSpec(difficulty, style, null, System.nanoTime()))
    }

    private fun launchSpec(spec: ArrowLevelSpec) {
        soundEngine.playTap()
        stopLoops()
        val board = ArrowPuzzleGenerator.generateBoard(spec)
        val session = ArrowSessionState(
            board = board,
            remainingArrows = board.arrows,
            timeLeftSeconds = spec.timeLimitSeconds,
        )
        _uiState.update { it.copy(activeSession = session, toastMessage = null) }
        startTimerLoop()
    }

    fun exitToMap() {
        soundEngine.playTap()
        stopLoops()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun restartCurrentLevel() {
        val cur = _uiState.value.activeSession ?: return
        soundEngine.playTap()
        stopLoops()
        val board = cur.board
        _uiState.update {
            it.copy(
                activeSession = ArrowSessionState(
                    board = board,
                    remainingArrows = board.arrows,
                    timeLeftSeconds = board.spec.timeLimitSeconds,
                ),
            )
        }
        startTimerLoop()
    }

    fun proceedToNextLevel() {
        val cur = _uiState.value.activeSession ?: return
        val lvl = cur.board.spec.levelNumber
        if (lvl in 1..499) {
            startLevel(lvl + 1)
        } else if (lvl == -1) {
            startRandomPuzzle(cur.board.spec.difficulty)
        } else {
            exitToMap()
        }
    }

    fun togglePause(paused: Boolean) {
        soundEngine.playTap()
        updateSession { if (it.isCompleted || it.isFailed) it else it.copy(isPaused = paused) }
    }

    // ---- Core Gameplay: Tap, Undo, Hint, Skip ----

    fun onArrowTapped(arrowId: Int) {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isCompleted || s.isFailed) return
        val tapped = s.remainingArrows.firstOrNull { it.id == arrowId } ?: return
        val spec = s.board.spec

        val isFree = ArrowPuzzleGenerator.isArrowFree(
            arrow = tapped,
            remainingArrows = s.remainingArrows,
            gridW = spec.gridWidth,
            gridH = spec.gridHeight,
        )

        if (isFree) {
            val nextRemaining = s.remainingArrows.filter { it.id != arrowId }
            val nextCombo = s.comboCount + 1
            soundEngine.playSlideOut(nextCombo)
            vibrateLight()

            updateSession { cur ->
                cur.copy(
                    remainingArrows = nextRemaining,
                    undoStack = cur.undoStack + tapped,
                    slidingOut = cur.slidingOut + SlidingOutArrow(tapped, 0f),
                    hintedArrowId = if (cur.hintedArrowId == arrowId) null else cur.hintedArrowId,
                    movesMade = cur.movesMade + 1,
                    comboCount = nextCombo,
                    blockedBump = null,
                )
            }
            ensureAnimLoopRunning()

            if (nextRemaining.isEmpty()) {
                handleLevelCompleted()
            }
        } else {
            soundEngine.playBlocked()
            vibrateError()
            val nextMistakes = s.mistakes + 1
            val outOfHearts = nextMistakes >= spec.maxMistakes
            updateSession { cur ->
                cur.copy(
                    mistakes = nextMistakes,
                    comboCount = 0,
                    blockedBump = BlockedBumpState(arrowId = arrowId, progress = 0f),
                    isFailed = outOfHearts,
                    failReason = if (outOfHearts) "Out of hearts! Study the outer clear paths and try again." else null,
                )
            }
            ensureAnimLoopRunning()
            if (outOfHearts) {
                timerJob?.cancel()
            }
        }
    }

    fun onUndoTap() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isCompleted || s.isFailed || s.undoStack.isEmpty()) return
        soundEngine.playUndo()
        val lastRemoved = s.undoStack.last()
        updateSession { cur ->
            cur.copy(
                remainingArrows = cur.remainingArrows + lastRemoved,
                undoStack = cur.undoStack.dropLast(1),
                slidingOut = cur.slidingOut.filter { it.piece.id != lastRemoved.id },
                hintedArrowId = null,
                comboCount = 0,
            )
        }
    }

    fun onHintTap() {
        val s = _uiState.value.activeSession ?: return
        if (s.isPaused || s.isCompleted || s.isFailed) return
        val profile = _uiState.value.profile
        val isEasyFreeHint = s.board.spec.difficulty == ArrowDifficulty.EASY && s.hintsUsedInLevel == 0

        if (!isEasyFreeHint && profile.hintsAvailable <= 0) {
            if (profile.coins >= 40) {
                // Auto-purchase hint pack seamlessly with earned coins
                val updated = profile.copy(coins = profile.coins - 40, hintsAvailable = profile.hintsAvailable + 1)
                _uiState.update { it.copy(profile = updated, toastMessage = "Used 40 🪙 for an extra Hint!") }
                persist()
            } else {
                _uiState.update { it.copy(toastMessage = "Need 40 🪙 coins for a hint — complete levels to earn more!") }
                return
            }
        }

        val validId = ArrowPuzzleGenerator.findHintArrowId(
            remainingArrows = s.remainingArrows,
            gridW = s.board.spec.gridWidth,
            gridH = s.board.spec.gridHeight,
        ) ?: return

        soundEngine.playHint()
        if (!isEasyFreeHint) {
            _uiState.update { ui ->
                ui.copy(profile = ui.profile.copy(hintsAvailable = (ui.profile.hintsAvailable - 1).coerceAtLeast(0)))
            }
            persist()
        }
        updateSession { cur ->
            cur.copy(
                hintedArrowId = validId,
                hintsUsedInLevel = cur.hintsUsedInLevel + 1,
            )
        }
    }

    fun onSkipLevelWithCoins() {
        val s = _uiState.value.activeSession ?: return
        val lvl = s.board.spec.levelNumber
        if (lvl !in 1..499) return
        val p = _uiState.value.profile
        val skipCost = 60
        if (p.coins < skipCost) {
            _uiState.update { it.copy(toastMessage = "Skipping requires $skipCost 🪙 coins (you have ${p.coins} 🪙).") }
            return
        }
        soundEngine.playTap()
        val updated = p.copy(
            coins = p.coins - skipCost,
            highestUnlockedLevel = maxOf(p.highestUnlockedLevel, (lvl + 1).coerceAtMost(500)),
        )
        _uiState.update { it.copy(profile = updated, achievements = storage.computeAchievements(updated)) }
        persist()
        startLevel(lvl + 1)
    }

    fun buyHintPack() {
        val p = _uiState.value.profile
        if (p.coins < 50) {
            _uiState.update { it.copy(toastMessage = "Need 50 🪙 coins to get +3 Hints!") }
            return
        }
        soundEngine.playHint()
        val updated = p.copy(coins = p.coins - 50, hintsAvailable = p.hintsAvailable + 3)
        _uiState.update { it.copy(profile = updated, toastMessage = "+3 Hints added!") }
        persist()
    }

    fun updateSettings(newSettings: ArrowSettings) {
        soundEngine.soundEnabled = newSettings.soundEnabled
        soundEngine.musicEnabled = newSettings.musicEnabled
        _uiState.update { it.copy(settings = newSettings) }
        persist()
    }

    fun selectBoardTheme(theme: ArrowBoardTheme) {
        soundEngine.playTap()
        updateSettings(_uiState.value.settings.copy(boardThemeId = theme.id))
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---- Completion & Loops ----

    private fun handleLevelCompleted() {
        timerJob?.cancel()
        val s = _uiState.value.activeSession ?: return
        if (s.isCompleted) return
        soundEngine.playVictory()

        val spec = s.board.spec
        val stars = when {
            s.mistakes == 0 && s.hintsUsedInLevel == 0 -> 3
            s.mistakes <= 1 -> 2
            else -> 1
        }
        val basePts = spec.targetArrowCount * 25 + when (spec.difficulty) {
            ArrowDifficulty.EASY -> 100
            ArrowDifficulty.MODERATE -> 220
            ArrowDifficulty.HARD -> 400
        }
        val speedBonus = (180 - s.elapsedSeconds).coerceIn(0, 150)
        val perfectBonus = if (stars == 3) 120 else 0
        val scoreEarned = basePts + speedBonus + perfectBonus
        val coinsEarned = (20 + stars * 12 + if (spec.style == ArrowStyle.BOSS_PUZZLE) 40 else 0)
        val hintBonus = if (spec.levelNumber % 10 == 0 && spec.levelNumber > 0) 1 else 0

        val oldP = _uiState.value.profile
        val nextRecords = oldP.levelRecords.toMutableMap()
        if (spec.levelNumber in 1..500) {
            val prev = nextRecords[spec.levelNumber]
            nextRecords[spec.levelNumber] = ArrowLevelRecord(
                stars = maxOf(prev?.stars ?: 0, stars),
                bestSeconds = if (prev == null || prev.bestSeconds == 0) s.elapsedSeconds else minOf(prev.bestSeconds, s.elapsedSeconds),
                bestScore = maxOf(prev?.bestScore ?: 0, scoreEarned),
            )
        }

        val nextUnlocked = if (spec.levelNumber in 1..499) {
            maxOf(oldP.highestUnlockedLevel, spec.levelNumber + 1)
        } else {
            oldP.highestUnlockedLevel
        }

        val nextAnimals = if (spec.animal != null) oldP.animalsCompleted + spec.animal.name else oldP.animalsCompleted
        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        val nextDaily = if (spec.style == ArrowStyle.DAILY_SPECIAL) oldP.dailyCompletedEpochDays + todayEpoch else oldP.dailyCompletedEpochDays
        val nextFastest = if (oldP.fastestClearSeconds == 0) s.elapsedSeconds else minOf(oldP.fastestClearSeconds, s.elapsedSeconds.coerceAtLeast(1))

        val updatedProfile = oldP.copy(
            highestUnlockedLevel = nextUnlocked.coerceIn(1, 500),
            levelRecords = nextRecords,
            totalScore = oldP.totalScore + scoreEarned,
            coins = oldP.coins + coinsEarned,
            hintsAvailable = oldP.hintsAvailable + hintBonus,
            totalArrowsCleared = oldP.totalArrowsCleared + s.totalArrows,
            perfectLevelsCount = oldP.perfectLevelsCount + if (stars == 3) 1 else 0,
            animalsCompleted = nextAnimals,
            dailyCompletedEpochDays = nextDaily,
            randomSolvedCount = oldP.randomSolvedCount + if (spec.levelNumber == -1) 1 else 0,
            fastestClearSeconds = nextFastest,
        )

        _uiState.update { ui ->
            ui.copy(
                profile = updatedProfile,
                achievements = storage.computeAchievements(updatedProfile),
                activeSession = s.copy(
                    isCompleted = true,
                    starsEarned = stars,
                    scoreEarned = scoreEarned,
                    coinsEarned = coinsEarned,
                    hintedArrowId = null,
                ),
            )
        }
        persist()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value.activeSession ?: break
                if (s.isCompleted || s.isFailed) break
                if (s.isPaused) continue

                val nextLeft = s.timeLeftSeconds?.let { (it - 1).coerceAtLeast(0) }
                val timedOut = nextLeft != null && nextLeft == 0
                updateSession { cur ->
                    cur.copy(
                        elapsedSeconds = cur.elapsedSeconds + 1,
                        timeLeftSeconds = nextLeft,
                        isFailed = cur.isFailed || timedOut,
                        failReason = if (timedOut) "Time's up! Tap Retry to beat the clock." else cur.failReason,
                    )
                }
                if (timedOut) {
                    soundEngine.playBlocked()
                    break
                }
            }
        }
    }

    private fun ensureAnimLoopRunning() {
        if (animLoopJob?.isActive == true) return
        animLoopJob = viewModelScope.launch {
            while (isActive) {
                val perf = PerformanceConfigHolder.current
                delay(perf.targetFrameDelayMs)
                val s = _uiState.value.activeSession ?: break
                if (s.slidingOut.isEmpty() && s.blockedBump == null) break

                val stepScale = perf.targetFrameDelayMs / 16f
                val nextSlides = s.slidingOut.mapNotNull { item ->
                    val np = item.progress + 0.085f * stepScale
                    if (np >= 1f) null else item.copy(progress = np)
                }
                val nextBump = s.blockedBump?.let { b ->
                    val np = b.progress + 0.14f * stepScale
                    if (np >= 1f) null else b.copy(progress = np)
                }
                updateSession { cur ->
                    cur.copy(slidingOut = nextSlides, blockedBump = nextBump)
                }
                if (nextSlides.isEmpty() && nextBump == null) break
            }
        }
    }

    private fun stopLoops() {
        timerJob?.cancel()
        animLoopJob?.cancel()
    }

    private fun updateSession(transform: (ArrowSessionState) -> ArrowSessionState) {
        _uiState.update { ui ->
            val cur = ui.activeSession ?: return@update ui
            ui.copy(activeSession = transform(cur))
        }
    }

    private fun persist() {
        val snap = _uiState.value
        viewModelScope.launch {
            storage.save(ArrowPersistedBundle(snap.profile, snap.settings))
        }
    }

    private fun vibrateLight() {
        if (!_uiState.value.settings.vibrationEnabled || !PerformanceConfigHolder.current.vibrationEnabled) return
        vibrateMs(14L)
    }

    private fun vibrateError() {
        if (!_uiState.value.settings.vibrationEnabled) return
        vibrateMs(42L)
    }

    @Suppress("DEPRECATION")
    private fun vibrateMs(ms: Long) {
        try {
            val app = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                val vib = app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vib?.vibrate(ms)
                }
            }
        } catch (_: Throwable) {
            // Safe fallback on devices without vibrator
        }
    }
}
