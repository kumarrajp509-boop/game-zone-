package com.example.puzzle2048

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.puzzle2048.audio.Puzzle2048SoundEngine
import com.example.puzzle2048.data.Puzzle2048Storage
import com.example.puzzle2048.engine.DailyChallenge2048Catalog
import com.example.puzzle2048.engine.Puzzle2048AchievementCatalog
import com.example.puzzle2048.engine.Puzzle2048Engine
import com.example.puzzle2048.engine.Puzzle2048LevelCatalog
import com.example.puzzle2048.model.ActiveGame2048
import com.example.puzzle2048.model.BoardSnapshot2048
import com.example.puzzle2048.model.Direction2048
import com.example.puzzle2048.model.GameMode2048
import com.example.puzzle2048.model.LevelDefinition2048
import com.example.puzzle2048.model.Puzzle2048Settings
import com.example.puzzle2048.model.Puzzle2048Stats
import com.example.puzzle2048.model.Puzzle2048UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Puzzle2048ViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = Puzzle2048Storage(application.applicationContext)
    val soundEngine = Puzzle2048SoundEngine(application.applicationContext)

    private val _uiState = MutableStateFlow(
        Puzzle2048UiState(todayDaily = DailyChallenge2048Catalog.todaySpec()),
    )
    val uiState: StateFlow<Puzzle2048UiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var saveJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = storage.load()
            val today = DailyChallenge2048Catalog.todaySpec()
            val initialGame = loaded.savedGame ?: buildFreshGame(
                mode = GameMode2048.CLASSIC,
                stats = loaded.stats,
            )
            val achievements = Puzzle2048AchievementCatalog.evaluate(loaded.stats)

            soundEngine.soundEnabled = loaded.settings.soundEnabled
            soundEngine.vibrationEnabled = loaded.settings.vibrationEnabled

            withContext(Dispatchers.Main) {
                _uiState.value = Puzzle2048UiState(
                    isLoaded = true,
                    game = initialGame,
                    settings = loaded.settings,
                    stats = loaded.stats,
                    achievements = achievements,
                    todayDaily = today,
                )
                soundEngine.syncMusicState(loaded.settings.musicEnabled, appForeground = true)
                syncTimerLoop()
            }
        }
    }

    fun onSwipe(direction: Direction2048) {
        val current = _uiState.value
        if (!current.isLoaded) return
        val game = current.game
        if (game.isPaused || game.isGameOver || game.show2048Celebration || game.isObjectiveCompleted) return

        val outcome = Puzzle2048Engine.applyMove(
            currentTiles = game.tiles,
            gridSize = game.gridSize,
            direction = direction,
            startingNextTileId = game.nextTileId,
        )

        if (!outcome.moved) {
            // Invalid move: do nothing (no spawn, no undo push)
            return
        }

        val snapshot = BoardSnapshot2048(
            tiles = game.tiles.map { it.copy(fromRow = it.row, fromCol = it.col, isNew = false, isMerged = false) },
            score = game.score,
            moves = game.moves,
            timeLeftSeconds = game.timeLeftSeconds,
        )
        val nextUndoStack = (game.undoStack + snapshot).takeLast(ActiveGame2048.MAX_FREE_UNDOS)

        val newScore = game.score + outcome.scoreGained
        val newMoves = game.moves + 1
        val newBestForMode = maxOf(game.bestScore, newScore)

        // Bonus seconds in Time Attack on big merges (128+)
        val updatedTimeLeft = if (game.mode == GameMode2048.TIME_ATTACK && game.timeLeftSeconds != null) {
            val bonus = if (outcome.maxMergedValue >= 128) 3 else 0
            (game.timeLeftSeconds + bonus).coerceAtMost(180)
        } else {
            game.timeLeftSeconds
        }

        // Check 2048 milestone win
        val justWon2048 = !game.hasWon2048 && outcome.highestTileOnBoard >= 2048
        val show2048Popup = justWon2048 && game.mode != GameMode2048.ENDLESS && game.mode != GameMode2048.CHALLENGE && game.mode != GameMode2048.DAILY

        // Check Challenge Level / Daily Objective completion
        val levelDef = game.levelDef
        val dailySpec = game.dailySpec
        val levelMetNow = levelDef != null &&
            !game.isObjectiveCompleted &&
            outcome.highestTileOnBoard >= levelDef.targetTile &&
            newScore >= levelDef.targetScore
        val dailyMetNow = dailySpec != null &&
            !game.isObjectiveCompleted &&
            outcome.highestTileOnBoard >= dailySpec.targetTile &&
            newScore >= dailySpec.targetScore

        val objectiveCompleted = game.isObjectiveCompleted || levelMetNow || dailyMetNow

        // Check move limit or board-full game over
        val outOfMovesLimit = levelDef?.maxMoves != null && newMoves >= levelDef.maxMoves && !objectiveCompleted
        val noValidMoves = !outcome.hasValidMovesRemaining && !objectiveCompleted
        val isGameOver = outOfMovesLimit || noValidMoves
        val overReason = when {
            outOfMovesLimit -> "Move limit (${levelDef?.maxMoves}) reached"
            else -> "No valid moves remaining"
        }

        // Update stats & achievements
        var stats = current.stats
        val updatedModeBests = stats.bestScoresByMode.toMutableMap().apply {
            this[game.mode] = maxOf(this[game.mode] ?: 0, newScore)
        }
        val updatedCompletedLevels = stats.completedLevels.toMutableSet()
        var highestUnlockedLevel = stats.highestUnlockedLevel
        val updatedLevelBests = stats.levelBestScores.toMutableMap()
        if (levelDef != null) {
            updatedLevelBests[levelDef.levelNumber] = maxOf(updatedLevelBests[levelDef.levelNumber] ?: 0, newScore)
            if (levelMetNow) {
                updatedCompletedLevels.add(levelDef.levelNumber)
                highestUnlockedLevel = maxOf(highestUnlockedLevel, (levelDef.levelNumber + 1).coerceAtMost(100))
            }
        }

        val updatedDailyDates = stats.completedDailyDates.toMutableSet()
        var updatedStreak = stats.dailyStreak
        if (dailySpec != null && dailyMetNow && dailySpec.dateKey !in updatedDailyDates) {
            updatedDailyDates.add(dailySpec.dateKey)
            updatedStreak += 1
        }

        stats = stats.copy(
            bestScoresByMode = updatedModeBests,
            overallBestScore = maxOf(stats.overallBestScore, newScore),
            highestTileEver = maxOf(stats.highestTileEver, outcome.highestTileOnBoard),
            totalWins2048 = stats.totalWins2048 + if (justWon2048) 1 else 0,
            totalMoves = stats.totalMoves + 1,
            totalMerges = stats.totalMerges + outcome.mergeCount,
            highestUnlockedLevel = highestUnlockedLevel,
            completedLevels = updatedCompletedLevels,
            levelBestScores = updatedLevelBests,
            completedDailyDates = updatedDailyDates,
            dailyStreak = updatedStreak,
        )

        val evaluatedAchievements = Puzzle2048AchievementCatalog.evaluate(stats)
        val newlyUnlockedIds = evaluatedAchievements.filter { it.unlocked }.map { it.id }.toSet()
        val firstNewAchievement = evaluatedAchievements.firstOrNull { it.unlocked && it.id !in stats.unlockedAchievementIds }
        stats = stats.copy(unlockedAchievementIds = stats.unlockedAchievementIds + newlyUnlockedIds)

        val toast = when {
            justWon2048 && game.mode == GameMode2048.ENDLESS -> "👑 2048 Forged! Keep pushing to 4096!"
            levelMetNow -> "🏆 Level ${levelDef?.levelNumber} Cleared!"
            dailyMetNow -> "🌟 Daily Challenge Complete! Streak: $updatedStreak"
            firstNewAchievement != null -> "${firstNewAchievement.iconEmoji} Unlocked: ${firstNewAchievement.title}"
            game.mode == GameMode2048.TIME_ATTACK && outcome.maxMergedValue >= 128 -> "⚡ +3s Time Bonus!"
            else -> null
        }

        // Play crisp responsive sound & tactile haptic feedback for every move and merge
        when {
            justWon2048 || levelMetNow || dailyMetNow -> soundEngine.play2048Fanfare()
            isGameOver -> soundEngine.playGameOver()
            outcome.mergeCount > 0 -> soundEngine.playMerge(outcome.maxMergedValue, outcome.mergeCount)
            else -> soundEngine.playSwipe()
        }

        val nextGame = game.copy(
            tiles = outcome.tiles,
            score = newScore,
            bestScore = newBestForMode,
            moves = newMoves,
            undoStack = nextUndoStack,
            timeLeftSeconds = updatedTimeLeft,
            hasWon2048 = game.hasWon2048 || justWon2048,
            isObjectiveCompleted = objectiveCompleted,
            isGameOver = isGameOver,
            gameOverReason = overReason,
            lastMoveDeltaScore = outcome.scoreGained,
            moveAnimToken = game.moveAnimToken + 1L,
            show2048Celebration = show2048Popup,
            highestTileOnBoard = outcome.highestTileOnBoard,
            nextTileId = outcome.nextTileId,
        )

        _uiState.update {
            it.copy(
                game = nextGame,
                stats = stats,
                achievements = evaluatedAchievements,
                toastMessage = toast ?: it.toastMessage,
            )
        }

        if (isGameOver || objectiveCompleted || show2048Popup) {
            stopTimerLoop()
        }
        persistNow()
    }

    fun onUndo() {
        val current = _uiState.value
        val game = current.game
        if (game.undosLeft <= 0 || game.undoStack.isEmpty()) {
            _uiState.update { it.copy(toastMessage = "No free undos remaining in this game") }
            return
        }
        val prev = game.undoStack.last()
        val remainingStack = game.undoStack.dropLast(1)
        soundEngine.playUndo()

        val restored = game.copy(
            tiles = prev.tiles,
            score = prev.score,
            moves = prev.moves,
            timeLeftSeconds = prev.timeLeftSeconds ?: game.timeLeftSeconds,
            undosLeft = game.undosLeft - 1,
            undoStack = remainingStack,
            isGameOver = false,
            isPaused = false,
            show2048Celebration = false,
            lastMoveDeltaScore = 0,
            moveAnimToken = game.moveAnimToken + 1L,
            highestTileOnBoard = prev.tiles.maxOfOrNull { it.value } ?: 2,
        )

        _uiState.update {
            it.copy(
                game = restored,
                toastMessage = "Undo used (${restored.undosLeft} left)",
            )
        }
        syncTimerLoop()
        persistNow()
    }

    fun continueAfterWin() {
        soundEngine.playTap()
        _uiState.update { state ->
            state.copy(
                game = state.game.copy(
                    show2048Celebration = false,
                    continuedAfterWin = true,
                ),
            )
        }
        syncTimerLoop()
        persistNow()
    }

    fun restartCurrentGame() {
        val current = _uiState.value
        val g = current.game
        soundEngine.playTap()
        val stats = current.stats.copy(totalGamesPlayed = current.stats.totalGamesPlayed + 1)
        val fresh = buildFreshGame(
            mode = g.mode,
            stats = stats,
            levelDef = g.levelDef,
            dailySpec = g.dailySpec,
        )
        _uiState.update {
            it.copy(
                game = fresh,
                stats = stats,
                toastMessage = "Fresh board ready!",
            )
        }
        syncTimerLoop()
        persistNow()
    }

    fun startMode(mode: GameMode2048) {
        soundEngine.playTap()
        val current = _uiState.value
        val stats = current.stats.copy(totalGamesPlayed = current.stats.totalGamesPlayed + 1)
        val fresh = when (mode) {
            GameMode2048.CHALLENGE -> {
                val lvl = Puzzle2048LevelCatalog.getLevel(stats.highestUnlockedLevel)
                buildFreshGame(mode = GameMode2048.CHALLENGE, stats = stats, levelDef = lvl)
            }
            GameMode2048.DAILY -> {
                val today = DailyChallenge2048Catalog.todaySpec()
                buildFreshGame(mode = GameMode2048.DAILY, stats = stats, dailySpec = today)
            }
            else -> buildFreshGame(mode = mode, stats = stats)
        }
        _uiState.update {
            it.copy(
                game = fresh,
                stats = stats,
                toastMessage = "${mode.title} started!",
            )
        }
        syncTimerLoop()
        persistNow()
    }

    fun startChallengeLevel(levelNumber: Int) {
        val current = _uiState.value
        val unlockedMax = current.stats.highestUnlockedLevel
        if (levelNumber > unlockedMax) {
            _uiState.update { it.copy(toastMessage = "Clear Level ${levelNumber - 1} to unlock!") }
            return
        }
        soundEngine.playTap()
        val def = Puzzle2048LevelCatalog.getLevel(levelNumber)
        val stats = current.stats.copy(totalGamesPlayed = current.stats.totalGamesPlayed + 1)
        val fresh = buildFreshGame(mode = GameMode2048.CHALLENGE, stats = stats, levelDef = def)
        _uiState.update {
            it.copy(
                game = fresh,
                stats = stats,
                toastMessage = "Level ${def.levelNumber}: ${def.objectiveSummary}",
            )
        }
        syncTimerLoop()
        persistNow()
    }

    fun startNextChallengeLevel() {
        val currentLvl = _uiState.value.game.levelDef?.levelNumber ?: 1
        val nextLvl = (currentLvl + 1).coerceAtMost(100)
        startChallengeLevel(nextLvl)
    }

    fun startDailyChallenge() {
        startMode(GameMode2048.DAILY)
    }

    fun togglePause() {
        val current = _uiState.value
        val game = current.game
        if (game.isGameOver || game.show2048Celebration || game.isObjectiveCompleted) return
        soundEngine.playTap()
        val nextPaused = !game.isPaused
        _uiState.update { it.copy(game = it.game.copy(isPaused = nextPaused)) }
        if (nextPaused) {
            stopTimerLoop()
            soundEngine.pauseMusic()
        } else {
            syncTimerLoop()
            soundEngine.resumeMusicIfEnabled()
        }
    }

    fun pauseOnBackground() {
        stopTimerLoop()
        soundEngine.pauseMusic()
        val state = _uiState.value
        if (state.isLoaded) {
            if (!state.game.isGameOver && !state.game.isObjectiveCompleted && state.game.timeLeftSeconds != null) {
                _uiState.update { it.copy(game = it.game.copy(isPaused = true)) }
            }
            persistImmediateSyncSnapshot()
        }
    }

    fun resumeOnForeground() {
        val state = _uiState.value
        if (state.isLoaded && !state.game.isPaused) {
            soundEngine.resumeMusicIfEnabled()
            syncTimerLoop()
        }
    }

    fun updateSettings(transform: (Puzzle2048Settings) -> Puzzle2048Settings) {
        val next = transform(_uiState.value.settings)
        soundEngine.soundEnabled = next.soundEnabled
        soundEngine.vibrationEnabled = next.vibrationEnabled
        soundEngine.syncMusicState(next.musicEnabled, appForeground = !_uiState.value.game.isPaused)
        if (next.soundEnabled) soundEngine.playTap()
        _uiState.update { it.copy(settings = next) }
        persistNow()
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun buildFreshGame(
        mode: GameMode2048,
        stats: Puzzle2048Stats,
        levelDef: LevelDefinition2048? = null,
        dailySpec: com.example.puzzle2048.model.DailyChallengeSpec2048? = null,
    ): ActiveGame2048 {
        val gridSize = levelDef?.gridSize ?: mode.defaultGridSize
        val seed = levelDef?.seed ?: dailySpec?.seed
        val (tiles, nextId) = Puzzle2048Engine.createInitialBoard(gridSize = gridSize, seed = seed)
        val timeLimit = when {
            mode == GameMode2048.TIME_ATTACK -> 120
            levelDef?.timeLimitSeconds != null -> levelDef.timeLimitSeconds
            else -> null
        }
        return ActiveGame2048(
            mode = mode,
            gridSize = gridSize,
            levelDef = levelDef,
            dailySpec = dailySpec,
            tiles = tiles,
            score = 0,
            bestScore = stats.bestFor(mode),
            moves = 0,
            undosLeft = ActiveGame2048.MAX_FREE_UNDOS,
            undoStack = emptyList(),
            timeLeftSeconds = timeLimit,
            hasWon2048 = false,
            continuedAfterWin = false,
            isObjectiveCompleted = false,
            isGameOver = false,
            isPaused = false,
            lastMoveDeltaScore = 0,
            moveAnimToken = System.nanoTime(),
            show2048Celebration = false,
            highestTileOnBoard = tiles.maxOfOrNull { it.value } ?: 2,
            nextTileId = nextId,
        )
    }

    private fun syncTimerLoop() {
        val g = _uiState.value.game
        val needsTimer = g.timeLeftSeconds != null &&
            g.timeLeftSeconds > 0 &&
            !g.isPaused &&
            !g.isGameOver &&
            !g.isObjectiveCompleted &&
            !g.show2048Celebration

        if (!needsTimer) {
            stopTimerLoop()
            return
        }
        if (timerJob?.isActive == true) return

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val cur = _uiState.value.game
                val left = cur.timeLeftSeconds
                if (left == null || cur.isPaused || cur.isGameOver || cur.isObjectiveCompleted || cur.show2048Celebration) {
                    break
                }
                val nextLeft = (left - 1).coerceAtLeast(0)
                if (nextLeft <= 0) {
                    soundEngine.playGameOver()
                    _uiState.update { state ->
                        state.copy(
                            game = state.game.copy(
                                timeLeftSeconds = 0,
                                isGameOver = true,
                                gameOverReason = "Time's up!",
                            ),
                        )
                    }
                    persistNow()
                    break
                } else {
                    _uiState.update { state ->
                        state.copy(game = state.game.copy(timeLeftSeconds = nextLeft))
                    }
                }
            }
        }
    }

    private fun stopTimerLoop() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun persistNow() {
        val snapshot = _uiState.value
        if (!snapshot.isLoaded) return
        saveJob?.cancel()
        saveJob = viewModelScope.launch(Dispatchers.IO) {
            storage.save(snapshot.settings, snapshot.stats, snapshot.game)
        }
    }

    private fun persistImmediateSyncSnapshot() {
        val snapshot = _uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            storage.save(snapshot.settings, snapshot.stats, snapshot.game)
        }
    }

    override fun onCleared() {
        stopTimerLoop()
        soundEngine.release()
        super.onCleared()
    }
}
