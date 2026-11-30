package com.example

import com.example.sciencemaster.data.ScienceQuestionRepository
import com.example.sciencemaster.model.ScienceDifficultyTier
import com.example.sciencemaster.model.ScienceSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class ScienceMasterDatabaseTest {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets/science_master"),
            File("app/src/main/assets/science_master"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate science_master assets directory from ${File(".").absolutePath}")
    }

    @Test
    fun all4500QuestionsAcross150LevelsAreValidAndBalanced() {
        val assetsDir = resolveAssetsDir()
        val seenIds = HashSet<String>(4500)
        var totalPhysics = 0
        var totalChemistry = 0
        var totalBiology = 0

        for (lvl in 1..ScienceQuestionRepository.TOTAL_LEVELS) {
            val fileName = String.format(Locale.US, "level_%03d.json", lvl)
            val file = File(assetsDir, fileName)
            assertTrue("Missing level asset $fileName", file.exists())

            val questions = ScienceQuestionRepository.parseLevelJson(file.readText(Charsets.UTF_8))
            assertEquals("Level $lvl must have exactly 30 questions", 30, questions.size)

            val expectedTier = ScienceDifficultyTier.forLevel(lvl)
            var p = 0
            var c = 0
            var b = 0

            for (q in questions) {
                assertTrue("Duplicate question ID ${q.id}", seenIds.add(q.id))
                assertEquals("Level mismatch on ${q.id}", lvl, q.level)
                assertEquals("Tier mismatch on ${q.id}", expectedTier, q.difficulty)
                assertEquals("Timer must be 15s on ${q.id}", 15, q.timeSeconds)
                assertTrue("Question blank on ${q.id}", q.question.isNotBlank())
                assertTrue("Hindi solution blank on ${q.id}", q.solutionHi.isNotBlank())
                assertEquals("Must have exactly 4 options on ${q.id}", 4, q.options.size)
                assertTrue("All 4 options must be non-empty on ${q.id}", q.options.all { it.isNotBlank() })
                assertTrue("correctIndex out of bounds on ${q.id}", q.correctIndex in 0..3)
                val expectedLetter = listOf("A", "B", "C", "D")[q.correctIndex]
                assertEquals("correctOption mismatch on ${q.id}", expectedLetter, q.correctOption)
                assertEquals("correctAnswer mismatch on ${q.id}", q.options[q.correctIndex], q.correctAnswer)

                when (q.subject) {
                    ScienceSubject.PHYSICS -> p++
                    ScienceSubject.CHEMISTRY -> c++
                    ScienceSubject.BIOLOGY -> b++
                }
            }

            assertEquals("Level $lvl must have 10 Physics questions", 10, p)
            assertEquals("Level $lvl must have 10 Chemistry questions", 10, c)
            assertEquals("Level $lvl must have 10 Biology questions", 10, b)

            totalPhysics += p
            totalChemistry += c
            totalBiology += b
        }

        assertEquals(4500, seenIds.size)
        assertEquals(1500, totalPhysics)
        assertEquals(1500, totalChemistry)
        assertEquals(1500, totalBiology)
    }

    @Test
    fun manifestMatchesDatabaseStructure() {
        val assetsDir = resolveAssetsDir()
        val manifestFile = File(assetsDir, "manifest.json")
        assertTrue("manifest.json must exist", manifestFile.exists())
        val text = manifestFile.readText(Charsets.UTF_8)
        assertTrue(text.contains("\"totalQuestions\":4500"))
        assertTrue(text.contains("\"totalLevels\":150"))
        assertTrue(text.contains("\"questionsPerLevel\":30"))
        assertTrue(text.contains("\"timePerQuestionSeconds\":15"))
    }
}
