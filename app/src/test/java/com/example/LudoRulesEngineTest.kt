package com.example

import com.example.ludo.engine.LudoAiEngine
import com.example.ludo.engine.LudoBoardGeometry
import com.example.ludo.engine.LudoRulesEngine
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoDifficulty
import com.example.ludo.model.LudoToken
import com.example.ludo.model.MatchSetupConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoRulesEngineTest {

    @Test
    fun `outer track has 52 distinct cells and 8 safe zones`() {
        assertEquals(52, LudoBoardGeometry.outerTrack.size)
        assertEquals(52, LudoBoardGeometry.outerTrack.toSet().size)
        assertEquals(8, LudoBoardGeometry.safeTrackIndices.size)
    }

    @Test
    fun `six is required to exit home base`() {
        val match = LudoRulesEngine.createNewMatch(MatchSetupConfig(playerCount = 4))
        assertTrue(LudoRulesEngine.getValidTokenIds(match.tokens, LudoColor.RED, 5).isEmpty())
        assertEquals(4, LudoRulesEngine.getValidTokenIds(match.tokens, LudoColor.RED, 6).size)
    }

    @Test
    fun `exact roll is required to enter final home crown`() {
        val tokens = listOf(
            LudoToken(LudoColor.RED, 0, progress = 54), // Needs 2 to reach 56
        )
        assertTrue(LudoRulesEngine.getValidTokenIds(tokens, LudoColor.RED, 3).isEmpty())
        assertEquals(setOf("RED_0"), LudoRulesEngine.getValidTokenIds(tokens, LudoColor.RED, 2))
    }

    @Test
    fun `capture sends opponent back to base on non-safe cell but not on safe star`() {
        // Non-safe cell: RED at progress 3 -> global index 3; GREEN at progress 42 -> (13+42)%52 = 3
        val nonSafeTokens = listOf(
            LudoToken(LudoColor.RED, 0, progress = 1),
            LudoToken(LudoColor.GREEN, 0, progress = 42),
        )
        val captureOutcome = LudoRulesEngine.resolveLanding(nonSafeTokens, "RED_0", 2)
        assertEquals(1, captureOutcome.capturedTokens.size)
        assertEquals(-1, captureOutcome.updatedTokens.first { it.id == "GREEN_0" }.progress)
        assertTrue(captureOutcome.grantsBonusTurn)

        // Safe star cell: global index 8 (RED progress 8; GREEN progress 47 -> (13+47)%52 = 8)
        val safeTokens = listOf(
            LudoToken(LudoColor.RED, 0, progress = 6),
            LudoToken(LudoColor.GREEN, 0, progress = 47),
        )
        val safeOutcome = LudoRulesEngine.resolveLanding(safeTokens, "RED_0", 2)
        assertTrue(safeOutcome.capturedTokens.isEmpty())
        assertEquals(47, safeOutcome.updatedTokens.first { it.id == "GREEN_0" }.progress)
        assertFalse(safeOutcome.grantsBonusTurn)
    }

    @Test
    fun `all AI difficulty tiers return valid legal moves`() {
        val tokens = listOf(
            LudoToken(LudoColor.GREEN, 0, progress = 10),
            LudoToken(LudoColor.GREEN, 1, progress = -1),
            LudoToken(LudoColor.RED, 0, progress = 27), // (0+27)%52 = 27; GREEN at 10 -> (13+10)=23, rolling 4 lands on 27!
        )
        for (diff in LudoDifficulty.entries) {
            val pick = LudoAiEngine.chooseTokenId(tokens, LudoColor.GREEN, 4, diff)
            assertNotNull(pick)
            assertEquals("GREEN_0", pick)
        }
    }
}
