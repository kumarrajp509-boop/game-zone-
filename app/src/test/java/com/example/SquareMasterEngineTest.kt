package com.example

import com.example.squaremaster.model.SquareCatalog
import com.example.squaremaster.model.SquareLevelTier
import com.example.squaremaster.model.SquareQuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SquareMasterEngineTest {

    @Test
    fun catalogContainsAll100SquaresWithExactMathematicalValues() {
        val entries = SquareCatalog.allEntries
        assertEquals(100, entries.size)
        assertEquals((1..100).toList(), entries.map { it.number })

        for (n in 1..100) {
            val entry = SquareCatalog.entryFor(n)
            assertEquals(n, entry.number)
            assertEquals(n * n, entry.square)
            assertEquals("$n² = ${n * n}", entry.formulaText)
            assertEquals("$n × $n", entry.multiplicationText)
            assertTrue(entry.buildExplanation().contains((n * n).toString()))
        }

        // Spot-check key prompt examples
        assertEquals(1, SquareCatalog.entryFor(1).square)
        assertEquals(4, SquareCatalog.entryFor(2).square)
        assertEquals(9, SquareCatalog.entryFor(3).square)
        assertEquals(16, SquareCatalog.entryFor(4).square)
        assertEquals(625, SquareCatalog.entryFor(25).square)
        assertEquals(10000, SquareCatalog.entryFor(100).square)
    }

    @Test
    fun fiveDifficultyTiersPartitionOneThroughHundredCleanly() {
        assertEquals(5, SquareLevelTier.entries.size)
        val covered = SquareLevelTier.entries.flatMap { it.range.toList() }
        assertEquals(100, covered.size)
        assertEquals((1..100).toSet(), covered.toSet())
        assertEquals(SquareLevelTier.BEGINNER, SquareLevelTier.forNumber(1))
        assertEquals(SquareLevelTier.EASY, SquareLevelTier.forNumber(25))
        assertEquals(SquareLevelTier.MEDIUM, SquareLevelTier.forNumber(50))
        assertEquals(SquareLevelTier.HARD, SquareLevelTier.forNumber(75))
        assertEquals(SquareLevelTier.EXPERT, SquareLevelTier.forNumber(100))
    }

    @Test
    fun questionGeneratorProducesFourUniquePositiveOptionsWithExactCorrectAnswer() {
        val rng = Random(42L)
        for (n in 1..100) {
            val q = SquareQuestionGenerator.createQuestion(number = n, rng = rng)
            assertEquals(4, q.options.size)
            assertEquals("Duplicate options for $n²", 4, q.options.distinct().size)
            assertTrue("All options must be positive for $n²", q.options.all { it > 0 })
            assertTrue(q.correctIndex in 0..3)
            assertEquals(n * n, q.options[q.correctIndex])
        }
    }

    @Test
    fun testDecksAndDailyChallengeBuildExactRequestedCounts() {
        for (len in listOf(10, 20, 50)) {
            val deck = SquareQuestionGenerator.buildQuestionDeck(1..100, len, seed = 99L)
            assertEquals(len, deck.size)
            assertTrue(deck.all { it.options.size == 4 && it.options[it.correctIndex] == it.entry.square })
        }

        val dailyA = SquareQuestionGenerator.buildDailyChallengeDeck("2026-11-29")
        val dailyB = SquareQuestionGenerator.buildDailyChallengeDeck("2026-11-29")
        assertEquals(15, dailyA.size)
        assertEquals(dailyA.map { it.entry.number }, dailyB.map { it.entry.number })
        // Ensures balanced coverage across all 5 tiers (3 per tier)
        for (tier in SquareLevelTier.entries) {
            assertEquals(3, dailyA.count { it.entry.tier == tier })
        }
    }
}
