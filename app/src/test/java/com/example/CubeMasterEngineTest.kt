package com.example

import com.example.cubemaster.model.CubeCatalog
import com.example.cubemaster.model.CubeGradingEngine
import com.example.cubemaster.model.CubeLevelTier
import com.example.cubemaster.model.CubeQuestionGenerator
import com.example.cubemaster.model.CubeQuestionType
import com.example.cubemaster.model.CubeQuizSession
import com.example.cubemaster.model.CubeSessionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CubeMasterEngineTest {

    @Test
    fun catalogHasAll100CubesWithExactMathematicalAccuracy() {
        val all = CubeCatalog.allEntries
        assertEquals(100, all.size)
        assertEquals((1..100).toList(), all.map { it.number })

        for (n in 1..100) {
            val expected = n.toLong() * n.toLong() * n.toLong()
            val entry = CubeCatalog.entryFor(n)
            assertEquals(n, entry.number)
            assertEquals(expected, entry.cube)
            assertEquals("$n³ = $n × $n × $n = $expected", entry.fullEquation)
            assertTrue(entry.buildStepByStepSolution().contains(expected.toString()))
        }

        // Key spot checks
        assertEquals(1L, CubeCatalog.cubeOf(1))
        assertEquals(1728L, CubeCatalog.cubeOf(12))
        assertEquals(3375L, CubeCatalog.cubeOf(15))
        assertEquals(1_000_000L, CubeCatalog.cubeOf(100))
    }

    @Test
    fun allSixQuestionTypesGenerateFourUniqueValidOptionsAcross1To100() {
        val rng = Random(2026L)
        for (qType in CubeQuestionType.entries) {
            for (n in 1..100) {
                val q = CubeQuestionGenerator.createQuestion(n, qType, rng)
                assertEquals("Must have 4 options for $qType ($n)", 4, q.options.size)
                assertEquals("Options must be unique for $qType ($n)", 4, q.options.distinct().size)
                assertTrue(q.correctIndex in 0..3)
                assertEquals(q.options[q.correctIndex], q.correctAnswerText)
            }
        }
    }

    @Test
    fun quizDecksNeverRepeatQuestionsForAllSupportedCounts() {
        for (count in listOf(10, 20, 30, 50)) {
            for (qType in CubeQuestionType.entries) {
                val deck = CubeQuestionGenerator.buildQuizDeck(1..100, count, qType, seed = 77L + count)
                assertEquals(count, deck.size)
                assertEquals(
                    "Repeated questions found in $count-question $qType deck",
                    count,
                    deck.map { it.signature }.distinct().size,
                )
            }
        }
    }

    @Test
    fun dailyQuizIsDeterministicAndCoversAllFiveTiers() {
        val day1 = CubeQuestionGenerator.buildDailyQuizDeck("2026-11-29")
        val day2 = CubeQuestionGenerator.buildDailyQuizDeck("2026-11-29")
        assertEquals(15, day1.size)
        assertEquals(day1.map { it.signature }, day2.map { it.signature })
        assertEquals(15, day1.map { it.signature }.distinct().size)
        for (tier in CubeLevelTier.entries) {
            assertEquals(3, day1.count { CubeLevelTier.forNumber(it.targetNumber) == tier })
        }
    }

    @Test
    fun examGradingCalculatesAllMetricsAndUnlocksNextTierOnPass() {
        val deck = CubeQuestionGenerator.buildQuizDeck(
            range = CubeLevelTier.BEGINNER.range,
            count = 10,
            questionType = CubeQuestionType.RANDOM_MIXED,
            seed = 1234L,
        )
        // Answer 7 correctly, 2 wrongly, leave 1 unattempted => 70% accuracy (>= 60% pass)
        val answers = mutableMapOf<Int, Int>()
        for (i in 0 until 7) answers[i] = deck[i].correctIndex
        for (i in 7 until 9) answers[i] = (deck[i].correctIndex + 1) % 4

        val session = CubeQuizSession(
            kind = CubeSessionKind.EXAM_TEST,
            title = "Beginner Exam",
            tier = CubeLevelTier.BEGINNER,
            questions = deck,
            selectedAnswers = answers,
            elapsedSeconds = 95,
        )
        val passResult = CubeGradingEngine.evaluateSession(session, previousBestScore = 50, currentUnlockedTierIndex = 0)
        assertEquals(10, passResult.totalQuestions)
        assertEquals(7, passResult.correctCount)
        assertEquals(2, passResult.wrongCount)
        assertEquals(1, passResult.unattemptedCount)
        assertEquals(70, passResult.accuracyPercent)
        assertEquals(95, passResult.totalTimeTakenSec)
        assertTrue(passResult.passedExam)
        assertNotNull(passResult.unlockedNextTier)
        assertEquals(CubeLevelTier.EASY, passResult.unlockedNextTier)
        assertTrue(passResult.xpEarned > 0)

        // Failing exam (30% accuracy) must NOT unlock next tier
        val failAnswers = (0 until 3).associateWith { deck[it].correctIndex }
        val failSession = session.copy(selectedAnswers = failAnswers)
        val failResult = CubeGradingEngine.evaluateSession(failSession, previousBestScore = 50, currentUnlockedTierIndex = 0)
        assertEquals(30, failResult.accuracyPercent)
        assertNull(failResult.unlockedNextTier)
    }
}
