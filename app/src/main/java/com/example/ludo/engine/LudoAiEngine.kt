package com.example.ludo.engine

import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoDifficulty
import com.example.ludo.model.LudoToken
import kotlin.random.Random

/**
 * 4-tier Computer AI engine (Easy, Medium, Hard, Expert) that only selects legal moves.
 */
object LudoAiEngine {

    fun chooseTokenId(
        tokens: List<LudoToken>,
        aiColor: LudoColor,
        diceValue: Int,
        difficulty: LudoDifficulty,
    ): String? {
        val validIds = LudoRulesEngine.getValidTokenIds(tokens, aiColor, diceValue)
        if (validIds.isEmpty()) return null
        if (validIds.size == 1) return validIds.first()

        val candidates = tokens.filter { it.id in validIds }

        return when (difficulty) {
            LudoDifficulty.EASY -> candidates.random().id
            LudoDifficulty.MEDIUM -> chooseMedium(tokens, candidates, diceValue)
            LudoDifficulty.HARD -> chooseStrategic(tokens, candidates, diceValue, expertMode = false)
            LudoDifficulty.EXPERT -> chooseStrategic(tokens, candidates, diceValue, expertMode = true)
        }
    }

    private fun chooseMedium(
        allTokens: List<LudoToken>,
        candidates: List<LudoToken>,
        diceValue: Int,
    ): String {
        // 1. Finish home immediately if possible
        candidates.firstOrNull { !it.isInBase && it.progress + diceValue == LudoBoardGeometry.HOME_FINISH_PROGRESS }
            ?.let { return it.id }

        // 2. Capture opponent if available
        candidates.firstOrNull { canCapture(allTokens, it, diceValue) }
            ?.let { return it.id }

        // 3. Bring token out of base on 6 (75% preference)
        if (diceValue == 6) {
            candidates.firstOrNull { it.isInBase }?.let { baseToken ->
                if (Random.nextFloat() < 0.75f) return baseToken.id
            }
        }

        // 4. Advance furthest token 65% of the time, else random
        return if (Random.nextFloat() < 0.65f) {
            candidates.maxBy { it.progress }.id
        } else {
            candidates.random().id
        }
    }

    private fun chooseStrategic(
        allTokens: List<LudoToken>,
        candidates: List<LudoToken>,
        diceValue: Int,
        expertMode: Boolean,
    ): String {
        var bestToken = candidates.first()
        var bestScore = Float.NEGATIVE_INFINITY

        for (token in candidates) {
            val score = evaluateMove(allTokens, token, diceValue, expertMode)
            if (score > bestScore) {
                bestScore = score
                bestToken = token
            }
        }
        return bestToken.id
    }

    private fun evaluateMove(
        allTokens: List<LudoToken>,
        token: LudoToken,
        diceValue: Int,
        expertMode: Boolean,
    ): Float {
        var score = 0f
        val targetProgress = if (token.isInBase) 0 else token.progress + diceValue
        val currentTrack = token.globalTrackIndex()
        val targetTrack = if (targetProgress in 0..50) {
            (token.color.startTrackIndex + targetProgress) % 52
        } else {
            null
        }

        // 1. Entering final Home triangle (huge priority + grants extra turn!)
        if (targetProgress == LudoBoardGeometry.HOME_FINISH_PROGRESS) {
            score += 180f
        }

        // 2. Entering the safe colored home stretch (immune to capture!)
        if (token.isOnOuterTrack && targetProgress in 51..55) {
            score += 95f
        }

        // 3. Launching a token from base on a 6
        if (token.isInBase && diceValue == 6) {
            val activeOnBoard = allTokens.count { it.color == token.color && !it.isInBase && !it.isFinished }
            score += when {
                activeOnBoard == 0 -> 130f
                activeOnBoard == 1 -> 88f
                else -> 64f
            }
        }

        // 4. Capturing opponent token(s) on non-safe squares
        if (targetTrack != null && !LudoBoardGeometry.isSafeGlobalSquare(targetTrack)) {
            val victims = allTokens.filter {
                it.color != token.color && it.globalTrackIndex() == targetTrack
            }
            if (victims.isNotEmpty()) {
                val victimValue = victims.maxOf { it.progress }
                score += 135f + (victimValue * 1.4f)
            }
        }

        // 5. Landing on a safe Star / Start square
        if (LudoBoardGeometry.isSafeGlobalSquare(targetTrack)) {
            score += 58f
        }

        // 6. Penalty for leaving a safe square into danger
        if (LudoBoardGeometry.isSafeGlobalSquare(currentTrack) &&
            targetTrack != null &&
            !LudoBoardGeometry.isSafeGlobalSquare(targetTrack)
        ) {
            score -= 26f
        }

        // 7. Threat avoidance & escape lookahead (enhanced in Expert mode)
        val currentThreat = threatScoreAt(allTokens, token.color, currentTrack)
        val targetThreat = threatScoreAt(allTokens, token.color, targetTrack)

        if (currentThreat > 0f && targetThreat == 0f) {
            // Escaping active danger — high reward scaled by token progress!
            score += (if (expertMode) 74f else 48f) + token.progress * 0.9f
        }
        if (targetThreat > 0f) {
            // Risk of being captured at destination — heavier penalty for high-progress pieces
            val riskMultiplier = if (expertMode) 1.55f else 0.95f
            score -= (targetThreat * 38f + token.progress * 0.7f) * riskMultiplier
        }

        // 8. Expert stalking bonus: positioning 1..5 steps behind an unprotected opponent
        if (expertMode && targetTrack != null) {
            val preyAhead = countPreyAhead(allTokens, token.color, targetTrack)
            score += preyAhead * 18f
        }

        // 9. Steady forward progress preference + slight jitter so ties feel organic
        score += targetProgress * 0.55f + Random.nextFloat() * 3.5f

        return score
    }

    private fun canCapture(allTokens: List<LudoToken>, token: LudoToken, diceValue: Int): Boolean {
        val targetProgress = if (token.isInBase) 0 else token.progress + diceValue
        if (targetProgress !in 0..50) return false
        val targetTrack = (token.color.startTrackIndex + targetProgress) % 52
        if (LudoBoardGeometry.isSafeGlobalSquare(targetTrack)) return false
        return allTokens.any { it.color != token.color && it.globalTrackIndex() == targetTrack }
    }

    /** Counts how many opponents sit 1..6 steps behind [trackIndex], threatening capture. */
    private fun threatScoreAt(
        allTokens: List<LudoToken>,
        myColor: LudoColor,
        trackIndex: Int?,
    ): Float {
        if (trackIndex == null || LudoBoardGeometry.isSafeGlobalSquare(trackIndex)) return 0f
        var threat = 0f
        for (enemy in allTokens) {
            if (enemy.color == myColor) continue
            val enemyTrack = enemy.globalTrackIndex() ?: continue
            val dist = (trackIndex - enemyTrack + 52) % 52
            if (dist in 1..6) {
                // Verify enemy wouldn't enter their own home stretch before reaching trackIndex
                if (enemy.progress + dist <= 50) {
                    threat += if (dist in 2..5) 1.15f else 0.9f
                }
            }
        }
        return threat
    }

    private fun countPreyAhead(
        allTokens: List<LudoToken>,
        myColor: LudoColor,
        trackIndex: Int,
    ): Int {
        var count = 0
        for (enemy in allTokens) {
            if (enemy.color == myColor) continue
            val enemyTrack = enemy.globalTrackIndex() ?: continue
            if (LudoBoardGeometry.isSafeGlobalSquare(enemyTrack)) continue
            val dist = (enemyTrack - trackIndex + 52) % 52
            if (dist in 1..6) count++
        }
        return count
    }
}
