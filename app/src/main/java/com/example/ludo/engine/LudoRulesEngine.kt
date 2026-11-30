package com.example.ludo.engine

import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoGameState
import com.example.ludo.model.LudoPlayerSeat
import com.example.ludo.model.LudoToken
import com.example.ludo.model.MatchSetupConfig
import com.example.ludo.model.PlayerType
import com.example.ludo.model.TurnPhase

data class MoveOutcome(
    val updatedTokens: List<LudoToken>,
    val capturedTokens: List<LudoToken>,
    val reachedHome: Boolean,
    val grantsBonusTurn: Boolean,
    val playerFinishedAllTokens: Boolean,
    val landingProgress: Int,
)

object LudoRulesEngine {

    fun createNewMatch(config: MatchSetupConfig): LudoGameState {
        val activeColors = when (config.playerCount) {
            2 -> listOf(LudoColor.RED, LudoColor.YELLOW) // Classic diagonal 2-player pairing
            3 -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW)
            else -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
        }

        val seats = LudoColor.entries.map { color ->
            val isActive = color in activeColors
            val defaultName = when (color) {
                LudoColor.RED -> "Player 1"
                LudoColor.GREEN -> "Green"
                LudoColor.YELLOW -> "Yellow"
                LudoColor.BLUE -> "Blue"
            }
            LudoPlayerSeat(
                color = color,
                name = config.seatNames[color]?.takeIf { it.isNotBlank() } ?: defaultName,
                type = config.seatTypes[color] ?: if (color == LudoColor.RED) PlayerType.HUMAN else PlayerType.COMPUTER,
                avatarIndex = when (color) {
                    LudoColor.RED -> 0
                    LudoColor.GREEN -> 1
                    LudoColor.YELLOW -> 2
                    LudoColor.BLUE -> 3
                },
                isActive = isActive,
            )
        }

        val tokens = activeColors.flatMap { color ->
            (0..3).map { index -> LudoToken(color = color, tokenIndex = index, progress = -1) }
        }

        val firstSeat = seats.first { it.isActive }
        return LudoGameState(
            seats = seats,
            tokens = tokens,
            currentTurnColor = firstSeat.color,
            phase = TurnPhase.WAITING_FOR_ROLL,
            diceValue = 6,
            consecutiveSixes = 0,
            validTokenIds = emptySet(),
            difficulty = config.difficulty,
            rankings = emptyList(),
            statusBanner = "${firstSeat.name}'s turn — Roll the dice!",
        )
    }

    /** Returns every legal token ID for [color] given [diceValue]. */
    fun getValidTokenIds(
        tokens: List<LudoToken>,
        color: LudoColor,
        diceValue: Int,
    ): Set<String> {
        if (diceValue !in 1..6) return emptySet()
        return tokens
            .asSequence()
            .filter { it.color == color && !it.isFinished }
            .filter { token ->
                if (token.isInBase) {
                    diceValue == 6
                } else {
                    token.progress + diceValue <= LudoBoardGeometry.HOME_FINISH_PROGRESS
                }
            }
            .map { it.id }
            .toSet()
    }

    /** Returns the sequential progress values a token hops through for a legal move. */
    fun buildStepPath(token: LudoToken, diceValue: Int): List<Int> {
        if (token.isInBase) {
            return if (diceValue == 6) listOf(0) else emptyList()
        }
        val target = token.progress + diceValue
        if (target > LudoBoardGeometry.HOME_FINISH_PROGRESS) return emptyList()
        return ((token.progress + 1)..target).toList()
    }

    /** Resolves landing captures, home finish, and bonus turns after a token reaches its target. */
    fun resolveLanding(
        tokens: List<LudoToken>,
        movedTokenId: String,
        diceValue: Int,
    ): MoveOutcome {
        val movedToken = tokens.first { it.id == movedTokenId }
        val targetProgress = if (movedToken.isInBase) 0 else movedToken.progress + diceValue
        val updatedMoved = movedToken.copy(progress = targetProgress)

        val landingGlobalIndex = updatedMoved.globalTrackIndex()
        val isSafe = LudoBoardGeometry.isSafeGlobalSquare(landingGlobalIndex)

        val captured = mutableListOf<LudoToken>()
        val nextTokens = tokens.map { token ->
            when {
                token.id == movedTokenId -> updatedMoved
                !isSafe && landingGlobalIndex != null &&
                    token.color != updatedMoved.color &&
                    token.globalTrackIndex() == landingGlobalIndex -> {
                    captured.add(token)
                    token.copy(progress = -1)
                }
                else -> token
            }
        }

        val reachedHome = targetProgress == LudoBoardGeometry.HOME_FINISH_PROGRESS
        val finishedAll = nextTokens
            .filter { it.color == updatedMoved.color }
            .all { it.isFinished }

        val grantsBonusTurn = !finishedAll && (diceValue == 6 || captured.isNotEmpty() || reachedHome)

        return MoveOutcome(
            updatedTokens = nextTokens,
            capturedTokens = captured,
            reachedHome = reachedHome,
            grantsBonusTurn = grantsBonusTurn,
            playerFinishedAllTokens = finishedAll,
            landingProgress = targetProgress,
        )
    }

    /** Finds the next active player clockwise who has not yet finished all 4 tokens. */
    fun nextTurnColor(
        seats: List<LudoPlayerSeat>,
        currentColor: LudoColor,
        rankings: List<LudoColor>,
    ): LudoColor {
        val ordered = seats.filter { it.isActive && it.color !in rankings }.map { it.color }
        if (ordered.isEmpty()) return currentColor
        val allOrder = LudoColor.entries
        val startIdx = allOrder.indexOf(currentColor)
        for (offset in 1..4) {
            val candidate = allOrder[(startIdx + offset) % 4]
            if (candidate in ordered) return candidate
        }
        return ordered.first()
    }

    /** Builds final podium ranking once the winner completes all 4 tokens. */
    fun buildFinalRankings(
        seats: List<LudoPlayerSeat>,
        tokens: List<LudoToken>,
        existingRankings: List<LudoColor>,
    ): List<LudoColor> {
        val remaining = seats
            .filter { it.isActive && it.color !in existingRankings }
            .sortedByDescending { seat ->
                val playerTokens = tokens.filter { it.color == seat.color }
                val finishedScore = playerTokens.count { it.isFinished } * 1000
                val progressScore = playerTokens.sumOf { it.progress.coerceAtLeast(0) }
                finishedScore + progressScore
            }
            .map { it.color }
        return existingRankings + remaining
    }
}
