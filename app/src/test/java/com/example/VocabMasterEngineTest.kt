package com.example

import com.example.vocabmaster.model.VocabAnswerRecord
import com.example.vocabmaster.model.VocabDifficulty
import com.example.vocabmaster.model.VocabQuestion
import com.example.vocabmaster.model.VocabQuizEngine
import com.example.vocabmaster.model.VocabQuizMode
import com.example.vocabmaster.model.VocabQuizSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class VocabMasterEngineTest {

    private fun samplePool(count: Int = 60): List<VocabQuestion> = (1..count).map { i ->
        val diff = when {
            i <= 20 -> VocabDifficulty.EASY
            i <= 40 -> VocabDifficulty.MODERATE
            else -> VocabDifficulty.HARD
        }
        val topic = when (i % 3) {
            0 -> "Synonyms"
            1 -> "Antonyms"
            else -> "Word Meaning"
        }
        VocabQuestion(
            id = i,
            level = ((i - 1) / 25) + 1,
            difficulty = diff,
            topic = topic,
            examTag = "SSC CGL",
            word = "Word$i",
            pronunciation = "/word-$i/",
            hindi = "अर्थ $i",
            synonyms = listOf("Syn$i"),
            antonyms = listOf("Ant$i"),
            example = "Example sentence for Word$i.",
            question = "Choose the synonym of 'Word$i'.",
            options = listOf("Syn$i", "WrongA$i", "WrongB$i", "WrongC$i"),
            correctIndex = 0,
            answer = "Syn$i",
            explanation = "Word$i का हिंदी अर्थ 'अर्थ $i' है।",
            timeLimitSeconds = 15,
        )
    }

    @Test
    fun bundled500WordJsonAsset_hasExact500UniqueWordsAndDifficultyCounts() {
        val assetFile = File("src/main/assets/vocabulary_master_500.json").takeIf { it.exists() }
            ?: File("app/src/main/assets/vocabulary_master_500.json")
        assertTrue("vocabulary_master_500.json must exist", assetFile.exists())
        val text = assetFile.readText(Charsets.UTF_8)

        val wordMatches = Regex("\"word\":\\s*\"([^\"]+)\"").findAll(text).map { it.groupValues[1].lowercase() }.toList()
        assertEquals("Expected exactly 500 questions in asset", 500, wordMatches.size)
        assertEquals("Expected zero duplicate words", 500, wordMatches.distinct().size)

        val easyCount = Regex("\"difficulty\":\\s*\"Easy\"").findAll(text).count()
        val moderateCount = Regex("\"difficulty\":\\s*\"Moderate\"").findAll(text).count()
        val hardCount = Regex("\"difficulty\":\\s*\"Hard\"").findAll(text).count()
        assertEquals(150, easyCount)
        assertEquals(200, moderateCount)
        assertEquals(150, hardCount)
    }

    @Test
    fun selectNonRepeatingQuestions_returnsExactUnique25Questions() {
        val pool = samplePool(60)
        val picked = VocabQuizEngine.selectNonRepeatingQuestions(pool, 25, Random(42))
        assertEquals(25, picked.size)
        assertEquals(25, picked.map { it.id }.distinct().size)
    }

    @Test
    fun dailyChallengeAndDaily20Words_areDeterministicPerDate() {
        val pool = samplePool(60)
        val day1A = VocabQuizEngine.selectDailyChallengeQuestions(pool, "2026-12-01", 25)
        val day1B = VocabQuizEngine.selectDailyChallengeQuestions(pool, "2026-12-01", 25)
        val day2 = VocabQuizEngine.selectDailyChallengeQuestions(pool, "2026-12-02", 25)

        assertEquals(day1A.map { it.id }, day1B.map { it.id })
        assertTrue(day1A.map { it.id } != day2.map { it.id })

        val daily20 = VocabQuizEngine.selectDailyNewWords(pool, "2026-12-01", 20)
        assertEquals(20, daily20.size)
        assertEquals(20, daily20.map { it.word.lowercase() }.distinct().size)
    }

    @Test
    fun computeSummary_calculatesAccuracyScoreNegativeMarkingAndWeakTopics() {
        val qs = samplePool(4)
        // q0 (Antonyms): correct, q1 (Word Meaning): incorrect, q2 (Synonyms): skipped, q3 (Antonyms): correct
        val answers = mapOf(
            qs[0].id to VocabAnswerRecord(qs[0].id, 0, isCorrect = true, timeSpentSec = 5),
            qs[1].id to VocabAnswerRecord(qs[1].id, 2, isCorrect = false, timeSpentSec = 8),
            qs[2].id to VocabAnswerRecord(qs[2].id, null, isCorrect = false, timeSpentSec = 15, timedOut = true),
            qs[3].id to VocabAnswerRecord(qs[3].id, 0, isCorrect = true, timeSpentSec = 6),
        )
        val session = VocabQuizSession(
            mode = VocabQuizMode.SSC_EXAM,
            title = "SSC Exam",
            subtitle = "Test",
            questions = qs,
            answers = answers,
            totalElapsedSec = 34,
            negativeMarking = true,
            isFinished = true,
        )

        val summary = session.buildSummary()
        assertEquals(4, summary.totalQuestions)
        assertEquals(2, summary.correctCount)
        assertEquals(1, summary.incorrectCount)
        assertEquals(1, summary.skippedCount)
        assertEquals(50, summary.accuracyPercent)
        // +2*2 - 0.5*1 = 3.5 out of 8.0
        assertEquals(3.5, summary.totalScore, 0.001)
        assertEquals(8.0, summary.maxScore, 0.001)
        assertEquals(2, summary.wrongItems.size)
        assertTrue(summary.weakTopics.contains("Word Meaning"))
        assertTrue(summary.weakTopics.contains("Synonyms"))
        assertFalse(summary.weakTopics.contains("Antonyms"))
    }

    @Test
    fun validator_rejectsMalformedOrDuplicateOptions() {
        assertTrue(
            VocabQuizEngine.isValidQuestionCandidate(
                word = "Abandon",
                questionText = "Choose synonym",
                options = listOf("forsake", "retain", "delay", "ignore"),
                correctIndex = 0,
                hindi = "त्याग देना",
            ),
        )
        // Duplicate option
        assertFalse(
            VocabQuizEngine.isValidQuestionCandidate(
                word = "Abandon",
                questionText = "Choose synonym",
                options = listOf("forsake", "Forsake", "delay", "ignore"),
                correctIndex = 0,
                hindi = "त्याग देना",
            ),
        )
        // Missing Hindi meaning
        assertFalse(
            VocabQuizEngine.isValidQuestionCandidate(
                word = "Abandon",
                questionText = "Choose synonym",
                options = listOf("forsake", "retain", "delay", "ignore"),
                correctIndex = 0,
                hindi = "  ",
            ),
        )
        // Out-of-range answer index
        assertFalse(
            VocabQuizEngine.isValidQuestionCandidate(
                word = "Abandon",
                questionText = "Choose synonym",
                options = listOf("forsake", "retain", "delay", "ignore"),
                correctIndex = 4,
                hindi = "त्याग देना",
            ),
        )
    }
}
