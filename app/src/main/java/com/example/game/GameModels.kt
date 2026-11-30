package com.example.game

enum class Player {
    X,
    O;

    fun opponent(): Player = if (this == X) O else X
}

enum class GameMode {
    VS_AI,
    TWO_PLAYER,
}

enum class AiDifficulty {
    NOVICE,
    TACTICAL,
    UNBEATABLE,
}

enum class RenderMode {
    HOLO_3D,
    LITE_2D,
}

enum class GameOutcome {
    IN_PROGRESS,
    WIN,
    DRAW,
}

data class WinLine(
    val startIndex: Int,
    val middleIndex: Int,
    val endIndex: Int,
    val winner: Player,
) {
    val indices: Set<Int> = setOf(startIndex, middleIndex, endIndex)
}

data class MoveEvent(
    val id: Long,
    val cellIndex: Int,
    val player: Player,
)

data class ScoreBoard(
    val xWins: Int = 0,
    val oWins: Int = 0,
    val draws: Int = 0,
)

data class GameUiState(
    val board: List<Player?> = List(9) { null },
    val currentPlayer: Player = Player.X,
    val outcome: GameOutcome = GameOutcome.IN_PROGRESS,
    val winLine: WinLine? = null,
    val scores: ScoreBoard = ScoreBoard(),
    val gameMode: GameMode = GameMode.VS_AI,
    val aiDifficulty: AiDifficulty = AiDifficulty.TACTICAL,
    val renderMode: RenderMode = RenderMode.HOLO_3D,
    val isAiThinking: Boolean = false,
    val gyroTiltEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val roundNumber: Int = 1,
    val lastMoveEvent: MoveEvent? = null,
    val victoryBurstId: Long = 0L,
    val boardResetId: Long = 0L,
) {
    val isGameOver: Boolean
        get() = outcome != GameOutcome.IN_PROGRESS
}

object BoardRules {
    val winningTriples: List<Triple<Int, Int, Int>> = listOf(
        Triple(0, 1, 2),
        Triple(3, 4, 5),
        Triple(6, 7, 8),
        Triple(0, 3, 6),
        Triple(1, 4, 7),
        Triple(2, 5, 8),
        Triple(0, 4, 8),
        Triple(2, 4, 6),
    )

    val cellCoordinates: List<String> = listOf(
        "A1", "A2", "A3",
        "B1", "B2", "B3",
        "C1", "C2", "C3",
    )

    fun detectWinLine(board: List<Player?>): WinLine? {
        for ((a, b, c) in winningTriples) {
            val mark = board[a]
            if (mark != null && mark == board[b] && mark == board[c]) {
                return WinLine(a, b, c, mark)
            }
        }
        return null
    }

    fun isBoardFull(board: List<Player?>): Boolean = board.none { it == null }
}
