package com.example

import com.example.mathmaster.data.MathQuestionBankRepository
import com.example.mathmaster.engine.MathQuestionGenerator
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MathQuestionBankTest {

    private fun loadBundledRepository(): MathQuestionBankRepository {
        val candidates = listOf(
            File("src/main/assets/${MathQuestionBankRepository.ASSET_FILENAME}"),
            File("app/src/main/assets/${MathQuestionBankRepository.ASSET_FILENAME}"),
        )
        val assetFile = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate ${MathQuestionBankRepository.ASSET_FILENAME} from ${File(".").absolutePath}")
        val parsed = MathQuestionBankRepository.parseFromJsonString(assetFile.readText(Charsets.UTF_8))
        return MathQuestionBankRepository(parsed)
    }

    @Test
    fun all1000QuestionsParseWithExactTopicAndDifficultyDistributionAndValidAnswers() {
        val repo = loadBundledRepository()

        // 1. Total count == 1,000
        assertEquals("Expected exactly 1000 questions in bundled bank", 1000, repo.totalCount)

        // 2. Exact difficulty counts: Easy 350, Moderate 350, Hard 300
        assertEquals(350, repo.countForDifficulty(MathDifficulty.EASY))
        assertEquals(350, repo.countForDifficulty(MathDifficulty.MODERATE))
        assertEquals(300, repo.countForDifficulty(MathDifficulty.HARD))

        // 3. All 25 concrete categories present with exactly 40 questions each
        assertEquals(25, MathCategory.concreteCategories.size)
        for (cat in MathCategory.concreteCategories) {
            assertEquals("Expected 40 questions for ${cat.title}", 40, repo.countForCategory(cat))
        }

        // 4. Every single one of the 1,000 questions has unique ID, 4 options, exact matching correctAnswer, and explanation
        val ids = HashSet<String>()
        for (q in repo.allQuestions) {
            assertTrue("Duplicate ID ${q.id}", ids.add(q.id))
            assertTrue("Blank prompt for ${q.id}", q.prompt.isNotBlank())
            assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
            assertEquals("Must have 4 options for ${q.id}", 4, q.options.size)
            assertTrue("Valid correctOptionIndex for ${q.id}", q.correctOptionIndex in 0..3)
            assertEquals(
                "Answer key mismatch for ${q.id}",
                q.correctAnswer,
                q.options[q.correctOptionIndex],
            )
            assertTrue(
                "Answer evaluator must accept canonical answer for ${q.id}",
                MathQuestionGenerator.isAnswerEquivalent(q.options[q.correctOptionIndex], q.correctAnswer),
            )
        }
        assertEquals(1000, ids.size)
    }

    @Test
    fun sessionDecksHaveZeroDuplicatesFor10_20_50_100QuestionQuizzes() {
        val repo = loadBundledRepository()
        for (count in listOf(10, 20, 50, 100)) {
            for (diff in MathDifficulty.entries) {
                val mixedDeck = repo.buildSessionDeck(
                    category = MathCategory.MIXED,
                    difficulty = diff,
                    requestedCount = count,
                    seed = 2026L + count + diff.ordinal,
                )
                assertEquals(count, mixedDeck.size)
                assertEquals("Duplicate IDs found in Mixed $diff $count-Q deck", count, mixedDeck.map { it.id }.toSet().size)
                assertTrue("All Mixed $diff questions should match difficulty $diff", mixedDeck.all { it.difficulty == diff })

                // Single topic quiz up to 100 Qs also must never repeat questions
                val topicDeck = repo.buildSessionDeck(
                    category = MathCategory.PERCENTAGE,
                    difficulty = diff,
                    requestedCount = count,
                    seed = 9001L + count + diff.ordinal,
                )
                assertEquals(count, topicDeck.size)
                assertEquals("Duplicate IDs found in Topic $diff $count-Q deck", count, topicDeck.map { it.id }.toSet().size)
            }
        }
    }

    @Test
    fun dailyChallengeSeedProducesDeterministicQuestionOrder() {
        val repo = loadBundledRepository()
        val a = repo.buildSessionDeck(MathCategory.MIXED, MathDifficulty.MODERATE, 15, seed = 20789L * 7919L)
        val b = repo.buildSessionDeck(MathCategory.MIXED, MathDifficulty.MODERATE, 15, seed = 20789L * 7919L)
        assertEquals(15, a.size)
        assertEquals(a.map { it.id }, b.map { it.id })
    }
}
