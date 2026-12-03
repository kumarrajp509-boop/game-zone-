package com.example

import com.example.scienceclass9.ScienceClass9Engine
import com.example.scienceclass9.data.ScienceClass9Parser
import com.example.scienceclass9.model.Sci9Chapter
import com.example.scienceclass9.model.Sci9Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ScienceClass9Test {

    private fun loadChaptersFromAssets(): List<Sci9Chapter> {
        val candidateRoots = listOf(
            File("src/main/assets"),
            File("app/src/main/assets"),
        )
        val assetsRoot = candidateRoots.firstOrNull { it.isDirectory }
            ?: error("Could not locate assets directory from ${File(".").absolutePath}")

        val all = ArrayList<Sci9Chapter>()
        for (rel in ScienceClass9Parser.ASSET_FILES) {
            val file = File(assetsRoot, rel)
            assertTrue("Missing asset JSON: ${file.path}", file.isFile)
            val chapters = ScienceClass9Parser.parsePartJson(file.readText())
            assertTrue("Parsed 0 chapters from $rel", chapters.isNotEmpty())
            all.addAll(chapters)
        }
        return all.sortedBy { it.chapterNumber }
    }

    @Test
    fun allFifteenChaptersLoadWithZeroDuplicatesAnd100PercentVerifiedChecklist() {
        val chapters = loadChaptersFromAssets()
        assertEquals("Expected 15 total chapters (12 active + 3 archived)", 15, chapters.size)

        val active = chapters.filter { !it.isArchived }
        val archived = chapters.filter { it.isArchived }
        assertEquals("Expected 12 active rationalized NCERT chapters", 12, active.size)
        assertEquals("Expected 3 archived extra NCERT chapters", 3, archived.size)

        assertEquals(4, active.count { it.subject == Sci9Subject.CHEMISTRY })
        assertEquals(3, active.count { it.subject == Sci9Subject.BIOLOGY })
        assertEquals(5, active.count { it.subject == Sci9Subject.PHYSICS })

        val globalQuestionIds = HashSet<String>()
        val checklists = chapters.associate { ch ->
            val chk = ScienceClass9Engine.evaluateChapterChecklist(ch)
            val failedDetails = chk.items.filter { !it.verified }.joinToString { "${it.labelHindi}: ${it.detail}" }
            assertEquals("Chapter ${ch.id} failed checklist items: $failedDetails", 11, chk.passedCount)
            assertEquals("Chapter ${ch.id} must be 100% verified", 100, chk.verifiedPercent)
            assertEquals("Chapter ${ch.id} must have 0 missing items", 0, chk.missingCount)
            assertTrue("Chapter ${ch.id} must be marked fully complete", chk.isFullyComplete)

            val chIds = ScienceClass9Engine.allQuestionIds(ch)
            for (qid in chIds) {
                assertTrue("Duplicate global Question ID found: $qid in chapter ${ch.id}", globalQuestionIds.add(qid))
            }
            ch.id to chk
        }

        val report = ScienceClass9Engine.buildCompletionReport(chapters, checklists)
        assertEquals(3, report.subjectReports.size)
        report.subjectReports.forEach { sr ->
            assertEquals("${sr.titleHindi} must be 100% verified", 100, sr.verifiedContentPercent)
            assertEquals("${sr.titleHindi} must have 0 missing items", 0, sr.missingContentCount)
            assertTrue(sr.totalTopics > 0)
            assertTrue(sr.totalSubtopics > 0)
            assertTrue(sr.totalDefinitions > 0)
            assertTrue(sr.totalExamples > 0)
            assertTrue(sr.totalDiagrams > 0)
            assertTrue(sr.totalInTextQuestions > 0)
            assertTrue(sr.totalExerciseQuestions > 0)
            assertTrue(sr.totalPracticeQuestions > 0)
        }
        assertEquals(100, report.archivedReport.verifiedContentPercent)
        assertEquals(0, report.archivedReport.missingContentCount)
        assertEquals(15, report.grandTotal.totalChapters)
        assertEquals(100, report.grandTotal.verifiedContentPercent)
        assertEquals(0, report.grandTotal.missingContentCount)
    }

    @Test
    fun quizSelectionAndFullTextSearchWorkAccurately() {
        val chapters = loadChaptersFromAssets()

        val fullQuiz = ScienceClass9Engine.selectQuizQuestions(chapters, maxCount = 20, random = Random(42))
        assertEquals(20, fullQuiz.size)
        assertEquals(20, fullQuiz.map { it.id }.toSet().size)
        fullQuiz.forEach { item ->
            assertEquals(4, item.options.size)
            assertTrue(item.correctIndex in 0..3)
            assertTrue(item.explanation.isNotBlank())
        }

        val arQuiz = ScienceClass9Engine.selectQuizQuestions(chapters, assertionReasonOnly = true, maxCount = 15, random = Random(7))
        assertEquals(15, arQuiz.size)
        assertTrue(arQuiz.all { it.isAssertionReason && it.subPrompt.isNotBlank() })

        val physicsQuiz = ScienceClass9Engine.selectQuizQuestions(chapters, subject = Sci9Subject.PHYSICS, maxCount = 15, random = Random(3))
        assertTrue(physicsQuiz.isNotEmpty())
        assertTrue(physicsQuiz.all { it.subject == Sci9Subject.PHYSICS })

        val newtonHits = ScienceClass9Engine.searchBook(chapters, "न्यूटन")
        assertTrue("Hindi search for न्यूटन should return hits", newtonHits.isNotEmpty())

        val cellHits = ScienceClass9Engine.searchBook(chapters, "Cell")
        assertTrue("English search for Cell should return hits", cellHits.isNotEmpty())
    }
}
