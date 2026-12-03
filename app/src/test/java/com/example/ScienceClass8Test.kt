package com.example

import com.example.scienceclass8.ScienceClass8Engine
import com.example.scienceclass8.data.ScienceClass8Parser
import com.example.scienceclass8.model.Sci8Difficulty
import com.example.scienceclass8.model.Sci8Progress
import com.example.scienceclass8.model.Sci8Question
import com.example.scienceclass8.model.Sci8Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ScienceClass8Test {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate Android assets directory from ${File(".").absolutePath}")
    }

    private fun loadAllQuestionsFromAssets(): List<Sci8Question> {
        val assetsDir = resolveAssetsDir()
        val all = mutableListOf<Sci8Question>()
        for (subject in Sci8Subject.entries) {
            val file = File(assetsDir, subject.assetFile)
            assertTrue("Missing asset file: ${file.absolutePath}", file.exists())
            all.addAll(ScienceClass8Parser.parseSubjectJson(file.readText()))
        }
        return all
    }

    @Test
    fun databaseContains1440UniqueQuestionsAcrossAll24NcertChapters() {
        val all = loadAllQuestionsFromAssets()
        assertEquals(1440, all.size)

        val physics = all.filter { it.subject == Sci8Subject.PHYSICS }
        val chemistry = all.filter { it.subject == Sci8Subject.CHEMISTRY }
        val biology = all.filter { it.subject == Sci8Subject.BIOLOGY }
        assertEquals(480, physics.size)
        assertEquals(480, chemistry.size)
        assertEquals(480, biology.size)

        // Zero duplicate IDs and zero duplicate question strings
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.question.trim() }.toSet().size)

        // Exact NCERT Class 8 Hindi chapter titles required
        val expectedPhysicsChapters = setOf(
            "बल एवं दाब",
            "घर्षण",
            "ध्वनि",
            "प्रकाश",
            "विद्युत धारा के रासायनिक प्रभाव",
            "प्राकृतिक परिघटनाएँ",
            "गति एवं समय",
            "ऊर्जा के मूल सिद्धांत",
        )
        val expectedChemistryChapters = setOf(
            "पदार्थ एवं उसकी अवस्थाएँ",
            "धातु एवं अधातु",
            "कोयला एवं पेट्रोलियम",
            "दहन एवं ज्वाला",
            "कृत्रिम रेशे एवं प्लास्टिक",
            "दैनिक जीवन में रासायनिक परिवर्तन",
            "अम्ल, क्षार एवं लवण",
            "पर्यावरण एवं प्रदूषण",
        )
        val expectedBiologyChapters = setOf(
            "कोशिका",
            "सूक्ष्मजीव",
            "फसल उत्पादन एवं प्रबंधन",
            "पौधों एवं जन्तुओं का संरक्षण",
            "किशोरावस्था",
            "मानव शरीर के अंग एवं कार्य",
            "प्रजनन",
            "खाद्य संसाधन एवं पोषण",
        )

        assertEquals(expectedPhysicsChapters, physics.map { it.chapter }.toSet())
        assertEquals(expectedChemistryChapters, chemistry.map { it.chapter }.toSet())
        assertEquals(expectedBiologyChapters, biology.map { it.chapter }.toSet())

        // Each of the 24 chapters must have 60 questions = 20 Easy + 20 Medium + 20 Hard
        val byChapter = all.groupBy { it.chapterId }
        assertEquals(24, byChapter.size)
        byChapter.forEach { (chId, questions) ->
            assertEquals("Chapter $chId count", 60, questions.size)
            assertEquals("Chapter $chId EASY", 20, questions.count { it.difficulty == Sci8Difficulty.EASY })
            assertEquals("Chapter $chId MEDIUM", 20, questions.count { it.difficulty == Sci8Difficulty.MEDIUM })
            assertEquals("Chapter $chId HARD", 20, questions.count { it.difficulty == Sci8Difficulty.HARD })
        }

        // Validate structure of every single question
        all.forEach { q ->
            assertTrue("Blank question for ${q.id}", q.question.isNotBlank())
            assertEquals("4 options required for ${q.id}", 4, q.options.size)
            assertEquals("Distinct options required for ${q.id}", 4, q.options.map { it.trim() }.toSet().size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
            assertTrue("Blank topic for ${q.id}", q.topic.isNotBlank())
        }
    }

    @Test
    fun chapterLevelUnlockProgressionWorksProperly() {
        val chId = "phy_ch1"
        val initial = Sci8Progress()
        fun Sci8Progress.chapterUnlocked(diff: Sci8Difficulty): Boolean =
            (chapterProgress[chId] ?: com.example.scienceclass8.model.Sci8ChapterProgress(chId)).isUnlocked(diff)

        assertFalse(initial.chapterUnlocked(Sci8Difficulty.MEDIUM))
        assertFalse(initial.chapterUnlocked(Sci8Difficulty.HARD))
        assertTrue(initial.chapterUnlocked(Sci8Difficulty.EASY))

        // Failing (<40%) keeps Medium locked
        val (afterFail, failMsg) = ScienceClass8Engine.applyChapterLevelCompletion(
            progress = initial,
            chapterId = chId,
            difficulty = Sci8Difficulty.EASY,
            accuracyPercent = 35,
            score = 70,
        )
        assertNull(failMsg)
        assertFalse(afterFail.chapterUnlocked(Sci8Difficulty.MEDIUM))

        // Passing Easy (>=40%) unlocks Medium
        val (afterEasyPass, easyMsg) = ScienceClass8Engine.applyChapterLevelCompletion(
            progress = afterFail,
            chapterId = chId,
            difficulty = Sci8Difficulty.EASY,
            accuracyPercent = 60,
            score = 120,
        )
        assertNotNull(easyMsg)
        assertTrue(afterEasyPass.chapterUnlocked(Sci8Difficulty.MEDIUM))
        assertFalse(afterEasyPass.chapterUnlocked(Sci8Difficulty.HARD))

        // Passing Medium unlocks Hard
        val (afterMedPass, medMsg) = ScienceClass8Engine.applyChapterLevelCompletion(
            progress = afterEasyPass,
            chapterId = chId,
            difficulty = Sci8Difficulty.MEDIUM,
            accuracyPercent = 75,
            score = 150,
        )
        assertNotNull(medMsg)
        assertTrue(afterMedPass.chapterUnlocked(Sci8Difficulty.HARD))
        assertEquals(2, afterMedPass.totalCompletedLevels)
    }

    @Test
    fun dailyChallengeIsDeterministicAndBalancedAcrossAllThreeSubjects() {
        val all = loadAllQuestionsFromAssets()
        val day1A = ScienceClass8Engine.selectDailyChallengeQuestions(all, "2026-12-02")
        val day1B = ScienceClass8Engine.selectDailyChallengeQuestions(all, "2026-12-02")
        val day2 = ScienceClass8Engine.selectDailyChallengeQuestions(all, "2026-12-03")

        assertEquals(20, day1A.size)
        assertEquals(20, day1A.map { it.id }.toSet().size)
        assertEquals(day1A.map { it.id }, day1B.map { it.id })
        assertTrue(day1A.map { it.id } != day2.map { it.id })

        assertEquals(7, day1A.count { it.subject == Sci8Subject.PHYSICS })
        assertEquals(7, day1A.count { it.subject == Sci8Subject.CHEMISTRY })
        assertEquals(6, day1A.count { it.subject == Sci8Subject.BIOLOGY })
    }

    @Test
    fun hindiSearchAndDurationFormattingWork() {
        val all = loadAllQuestionsFromAssets()
        val cellHits = ScienceClass8Engine.searchQuestions(all, "कोशिका", Sci8Subject.BIOLOGY)
        assertTrue("Expected Biology search hits for कोशिका", cellHits.isNotEmpty())
        assertTrue(cellHits.all { it.subject == Sci8Subject.BIOLOGY })

        val forceHits = ScienceClass8Engine.searchQuestions(all, "बल", Sci8Subject.PHYSICS)
        assertTrue("Expected Physics search hits for बल", forceHits.isNotEmpty())

        assertEquals("45 सेकंड", ScienceClass8Engine.formatDurationHindi(45))
        assertEquals("2 मि. 15 से.", ScienceClass8Engine.formatDurationHindi(135))
    }
}
