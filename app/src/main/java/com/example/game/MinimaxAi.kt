package com.example.game

import kotlin.random.Random

object MinimaxAi {

    fun chooseMove(
        board: List<Player?>,
        aiPlayer: Player,
        difficulty: AiDifficulty,
    ): Int? {
        val emptyCells = board.indices.filter { board[it] == null }
        if (emptyCells.isEmpty()) return null

        return when (difficulty) {
            AiDifficulty.NOVICE -> chooseNoviceMove(board, aiPlayer, emptyCells)
            AiDifficulty.TACTICAL -> chooseTacticalMove(board, aiPlayer, emptyCells)
            AiDifficulty.UNBEATABLE -> chooseOptimalMove(board, aiPlayer, emptyCells)
        }
    }

    private fun chooseNoviceMove(
        board: List<Player?>,
        aiPlayer: Player,
        emptyCells: List<Int>,
    ): Int {
        // Take an immediate win 70% of the time, otherwise pick an engaging random open slot
        findImmediateWin(board, aiPlayer)?.let { winCell ->
            if (Random.nextFloat() < 0.7f) return winCell
        }
        return emptyCells.random()
    }

    private fun chooseTacticalMove(
        board: List<Player?>,
        aiPlayer: Player,
        emptyCells: List<Int>,
    ): Int {
        // Always take an immediate win or block an immediate threat
        findImmediateWin(board, aiPlayer)?.let { return it }
        findImmediateWin(board, aiPlayer.opponent())?.let { return it }

        // 55% optimal minimax, 45% strategic preference (center/corners) for fun replayability
        return if (Random.nextFloat() < 0.55f) {
            chooseOptimalMove(board, aiPlayer, emptyCells)
        } else {
            val preferred = listOf(4, 0, 2, 6, 8).filter { it in emptyCells }
            if (preferred.isNotEmpty()) preferred.random() else emptyCells.random()
        }
    }

    private fun chooseOptimalMove(
        board: List<Player?>,
        aiPlayer: Player,
        emptyCells: List<Int>,
    ): Int {
        // Fast opening move if board is completely empty
        if (emptyCells.size == 9) return listOf(4, 0, 2, 6, 8).random()

        val mutable = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (cell in emptyCells) {
            mutable[cell] = aiPlayer
            val score = minimax(
                board = mutable,
                depth = 0,
                isMaximizing = false,
                aiPlayer = aiPlayer,
                alphaInitial = Int.MIN_VALUE,
                betaInitial = Int.MAX_VALUE,
            )
            mutable[cell] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(cell)
            } else if (score == bestScore) {
                bestMoves.add(cell)
            }
        }
        return bestMoves.random()
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        aiPlayer: Player,
        alphaInitial: Int,
        betaInitial: Int,
    ): Int {
        val winLine = BoardRules.detectWinLine(board)
        if (winLine != null) {
            return if (winLine.winner == aiPlayer) 10 - depth else depth - 10
        }
        if (BoardRules.isBoardFull(board)) return 0

        var alpha = alphaInitial
        var beta = betaInitial
        val humanPlayer = aiPlayer.opponent()

        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == null) {
                    board[i] = aiPlayer
                    val value = minimax(board, depth + 1, false, aiPlayer, alpha, beta)
                    board[i] = null
                    if (value > best) best = value
                    if (best > alpha) alpha = best
                    if (beta <= alpha) break
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == null) {
                    board[i] = humanPlayer
                    val value = minimax(board, depth + 1, true, aiPlayer, alpha, beta)
                    board[i] = null
                    if (value < best) best = value
                    if (best < beta) beta = best
                    if (beta <= alpha) break
                }
            }
            return best
        }
    }

    private fun findImmediateWin(board: List<Player?>, player: Player): Int? {
        for ((a, b, c) in BoardRules.winningTriples) {
            val cells = listOf(a to board[a], b to board[b], c to board[c])
            val playerCount = cells.count { it.second == player }
            val emptySlot = cells.firstOrNull { it.second == null }
            if (playerCount == 2 && emptySlot != null) {
                return emptySlot.first
            }
        }
        return null
    }
}
