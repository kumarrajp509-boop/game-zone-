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
    fun allFourteenGamesArePresentAndCategorized() {
        assertEquals(14, HubGameId.entries.size)
        for (cat in HubGameCategory.entries) {
            if (cat == HubGameCategory.ALL) continue
            val matches = HubGameId.entries.filter { cat in it.categories }
            assertTrue("Category ${cat.label} must contain at least 1 game", matches.isNotEmpty())
        }
        val sci9Card = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.SCIENCE_CLASS_9,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("Science – Class 9", sci9Card.id.title)
        assertEquals("NEW", sci9Card.id.promoBadge)
        assertEquals("OPEN BOOK", sci9Card.ctaLabel)
        assertEquals("12+3 NCERT Ch", sci9Card.statSummary)

        val sci8Card = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.SCIENCE_CLASS_8,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("Science – Class 8", sci8Card.id.title)
        assertEquals("NEW", sci8Card.id.promoBadge)
        assertEquals("START", sci8Card.ctaLabel)
        assertEquals("1,440 Hindi Qs", sci8Card.statSummary)

        val periodicCard = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.PERIODIC_TABLE_MASTER,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("PERIODIC TABLE MASTER", periodicCard.id.title)
        assertEquals("Learn All 118 Elements", periodicCard.id.shortDescription)
        assertEquals("NEW", periodicCard.id.promoBadge)

        val vocabCard = HubMetricsCalculator.buildGameCardModel(
            id = HubGameId.VOCABULARY_MASTER,
            summary = HubSummarySnapshot(),
            favorites = emptySet(),
        )
        assertEquals("Vocabulary Master", vocabCard.id.title)
        assertEquals("NEW", vocabCard.id.promoBadge)
        assertEquals("PLAY NOW", vocabCard.ctaLabel)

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
            scienceClass8CompletedLevels = 2, // 2 * 35 = 70 XP
            scienceClass8TotalScore = 450, // 450 / 15 = 30 XP
            scienceClass9CompletedChapters = 2, // 2 * 50 = 100 XP
            scienceClass9TotalScore = 300, // 300 / 15 = 20 XP
        )
        val activePersisted = HubPersistedState(hubXp = 250)
        val totalXp = HubMetricsCalculator.computeTotalXp(activeSummary, activePersisted)
        assertEquals(1520, totalXp)
        assertEquals(2, HubMetricsCalculator.computePlayerLevel(totalXp))
        assertEquals(520, HubMetricsCalculator.computeXpInCurrentLevel(totalXp))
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
