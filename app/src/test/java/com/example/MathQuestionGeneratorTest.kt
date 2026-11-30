package com.example

import com.example.mathmaster.engine.MathQuestionGenerator
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathQuestionGeneratorTest {

    @Test
    fun fallbackGeneratorProducesValidFourOptionQuestions() {
        val rng = Random(20261129L)
        for (category in MathCategory.entries) {
            for (difficulty in MathDifficulty.entries) {
                val q = MathQuestionGenerator.generateFallback(category, difficulty, rng)
                assertTrue(q.prompt.isNotBlank())
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.toSet().size)
                assertEquals(q.correctAnswer, q.options[q.correctOptionIndex])
                assertTrue(q.hint.isNotBlank())
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun answerEquivalenceHandlesIntegersDecimalsFractionsHindiAndSymbols() {
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("42", "42"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent(" 42 ", "42"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("12.50", "12.5"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("12.5", "12.500"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("2/4", "1/2"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("0.5", "1/2"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("-15", "-15"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("−15", "-15"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("₹250", "250"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("25%", "25"))
        assertTrue(MathQuestionGenerator.isAnswerEquivalent("171 और 228", "171 और 228"))
        assertFalse(MathQuestionGenerator.isAnswerEquivalent("12.4", "12.5"))
        assertFalse(MathQuestionGenerator.isAnswerEquivalent("1/3", "1/2"))
        assertFalse(MathQuestionGenerator.isAnswerEquivalent("", "5"))
        assertFalse(MathQuestionGenerator.isAnswerEquivalent("abc", "5"))
    }
}
