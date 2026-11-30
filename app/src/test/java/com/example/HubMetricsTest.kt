package com.example

import com.example.hub.HubGameCategory
import com.example.hub.HubGameId
import com.example.hub.HubMetricsCalculator
import com.example.hub.HubPersistedState
import com.example.hub.HubUiState
import com.example.performance.HubSummarySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HubMetricsTest {

    @Test
    fun allTenGamesArePresentAndCategorized() {
        assertEquals(10, HubGameId.entries.size)
        for (cat in HubGameCategory.entries) {
            if (cat == HubGameCategory.ALL) continue
            val matches = HubGameId.entries.filter { cat in it.categories }
            assertTrue("Category ${cat.label} must contain at least 1 game", matches.isNotEmpty())
        }
        val sqCard = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.SQUARE_MASTER,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("START LEARNING", sqCard.ctaLabel)

        val cubeCard = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.CUBE_MASTER,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("CUBE MASTER", cubeCard.id.title)
        assertEquals("Learn Cubes 1 to 100", cubeCard.id.shortDescription)
        assertEquals("NEW", cubeCard.id.promoBadge)
        assertEquals("PLAY NOW", cubeCard.ctaLabel)
    }

    @Test
    fun playerLevelAndXpScaleStrictlyFromRealProgress() {
        val freshSummary = HubSummarySnapshot()
        val freshPersisted = HubPersistedState()
        val baseXp = HubMetricsCalculator.computeTotalXp(freshSummary, freshPersisted)
        assertEquals(0, baseXp)
        assertEquals(1, HubMetricsCalculator.computePlayerLevel(baseXp))

        val activeSummary = HubSummarySnapshot(
            puzzle2048UnlockedLevel = 11, // 10 * 35 = 350 XP
            scienceCompletedLevels = 10, // 10 * 40 = 400 XP
            ninjaPlayedCount = 10, // 10 * 30 = 300 XP
        )
        val activePersisted = HubPersistedState(hubXp = 250)
        val totalXp = HubMetricsCalculator.computeTotalXp(activeSummary, activePersisted)
        assertEquals(1300, totalXp)
        assertEquals(2, HubMetricsCalculator.computePlayerLevel(totalXp))
        assertEquals(300, HubMetricsCalculator.computeXpInCurrentLevel(totalXp))
    }

    @Test
    fun dailyMissionsReflectRealDailyActions() {
        val today = "2026-11-29"
        val idle = HubUiState(todayDateKey = today, persisted = HubPersistedState())
        val idleMissions = HubMetricsCalculator.buildDailyMissions(idle)
        assertTrue(idleMissions.none { it.isClaimable })

        val active = HubUiState(
            todayDateKey = today,
            persisted = HubPersistedState(
                lastDailyRewardDate = today,
                gamesPlayedTodayDate = today,
                gamesPlayedTodayIds = listOf(HubGameId.PUZZLE_2048.name, HubGameId.SCIENCE_MASTER.name),
                launchesTodayCount = 3,
            ),
        )
        val activeMissions = HubMetricsCalculator.buildDailyMissions(active)
        assertEquals(4, activeMissions.count { it.isClaimable })
        assertFalse(active.isDailyRewardAvailable())
    }
}
