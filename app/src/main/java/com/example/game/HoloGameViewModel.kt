package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HoloGameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiMoveJob: Job? = null
    private var nextEventId: Long = 1L

    fun onCellTapped(index: Int) {
        val current = _uiState.value
        if (index !in 0..8) return
        if (current.isGameOver || current.isAiThinking) return
        if (current.board[index] != null) return
        if (current.gameMode == GameMode.VS_AI && current.currentPlayer == Player.O) return

        applyMove(index, current.currentPlayer)
    }

    private fun applyMove(index: Int, player: Player) {
        val current = _uiState.value
        if (current.board[index] != null || current.isGameOver) return

        val updatedBoard = current.board.toMutableList().apply { this[index] = player }
        val moveEvent = MoveEvent(
            id = nextEventId++,
            cellIndex = index,
            player = player,
        )

        val winLine = BoardRules.detectWinLine(updatedBoard)
        if (winLine != null) {
            val updatedScores = when (winLine.winner) {
                Player.X -> current.scores.copy(xWins = current.scores.xWins + 1)
                Player.O -> current.scores.copy(oWins = current.scores.oWins + 1)
            }
            _uiState.update {
                it.copy(
                    board = updatedBoard,
                    outcome = GameOutcome.WIN,
                    winLine = winLine,
                    scores = updatedScores,
                    isAiThinking = false,
                    lastMoveEvent = moveEvent,
                    victoryBurstId = nextEventId++,
                )
            }
            return
        }

        if (BoardRules.isBoardFull(updatedBoard)) {
            _uiState.update {
                it.copy(
                    board = updatedBoard,
                    outcome = GameOutcome.DRAW,
                    winLine = null,
                    scores = it.scores.copy(draws = it.scores.draws + 1),
                    isAiThinking = false,
                    lastMoveEvent = moveEvent,
                )
            }
            return
        }

        val nextPlayer = player.opponent()
        val shouldAiMove = current.gameMode == GameMode.VS_AI && nextPlayer == Player.O

        _uiState.update {
            it.copy(
                board = updatedBoard,
                currentPlayer = nextPlayer,
                isAiThinking = shouldAiMove,
                lastMoveEvent = moveEvent,
            )
        }

        if (shouldAiMove) {
            scheduleAiMove()
        }
    }

    private fun scheduleAiMove() {
        aiMoveJob?.cancel()
        aiMoveJob = viewModelScope.launch {
            delay(460L)
            val snapshot = _uiState.value
            if (snapshot.isGameOver || snapshot.gameMode != GameMode.VS_AI || snapshot.currentPlayer != Player.O) {
                return@launch
            }
            val chosenCell = MinimaxAi.chooseMove(
                board = snapshot.board,
                aiPlayer = Player.O,
                difficulty = snapshot.aiDifficulty,
            )
            if (chosenCell != null) {
                applyMove(chosenCell, Player.O)
            } else {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }

    fun startNewRound() {
        aiMoveJob?.cancel()
        _uiState.update { state ->
            state.copy(
                board = List(9) { null },
                currentPlayer = Player.X,
                outcome = GameOutcome.IN_PROGRESS,
                winLine = null,
                isAiThinking = false,
                roundNumber = state.roundNumber + 1,
                lastMoveEvent = null,
                boardResetId = nextEventId++,
            )
        }
    }

    fun resetScoresAndBoard() {
        aiMoveJob?.cancel()
        _uiState.update { state ->
            state.copy(
                board = List(9) { null },
                currentPlayer = Player.X,
                outcome = GameOutcome.IN_PROGRESS,
                winLine = null,
                scores = ScoreBoard(),
                isAiThinking = false,
                roundNumber = 1,
                lastMoveEvent = null,
                boardResetId = nextEventId++,
            )
        }
    }

    fun setGameMode(mode: GameMode) {
        if (_uiState.value.gameMode == mode) return
        aiMoveJob?.cancel()
        _uiState.update { state ->
            state.copy(
                gameMode = mode,
                board = List(9) { null },
                currentPlayer = Player.X,
                outcome = GameOutcome.IN_PROGRESS,
                winLine = null,
                scores = ScoreBoard(),
                isAiThinking = false,
                roundNumber = 1,
                lastMoveEvent = null,
                boardResetId = nextEventId++,
            )
        }
    }

    fun setAiDifficulty(difficulty: AiDifficulty) {
        if (_uiState.value.aiDifficulty == difficulty) return
        _uiState.update { it.copy(aiDifficulty = difficulty) }
    }

    fun cycleAiDifficulty() {
        val next = when (_uiState.value.aiDifficulty) {
            AiDifficulty.NOVICE -> AiDifficulty.TACTICAL
            AiDifficulty.TACTICAL -> AiDifficulty.UNBEATABLE
            AiDifficulty.UNBEATABLE -> AiDifficulty.NOVICE
        }
        setAiDifficulty(next)
    }

    fun toggleRenderMode() {
        _uiState.update { state ->
            val next = if (state.renderMode == RenderMode.HOLO_3D) {
                RenderMode.LITE_2D
            } else {
                RenderMode.HOLO_3D
            }
            state.copy(renderMode = next)
        }
    }

    fun setRenderMode(mode: RenderMode) {
        _uiState.update { it.copy(renderMode = mode) }
    }

    fun setGyroTiltEnabled(enabled: Boolean) {
        _uiState.update { it.copy(gyroTiltEnabled = enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }
}
