package com.example

import com.example.periodictable.data.PeriodicTableParser
import com.example.periodictable.engine.ChemistryQuizGenerator
import com.example.periodictable.model.ChemQuizDifficulty
import com.example.periodictable.model.ChemQuizTopic
import com.example.periodictable.model.ElementCategory
import com.example.periodictable.model.PeriodicPropertyFilter
import com.example.periodictable.model.PhysicalState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PeriodicTableMasterTest {

    private fun loadElementsFromAssets(): List<com.example.periodictable.model.ChemicalElement> {
        val candidates = listOf(
            File("src/main/assets/periodic_table_118.json"),
            File("app/src/main/assets/periodic_table_118.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("periodic_table_118.json not found from cwd=${File(".").absolutePath}")
        return PeriodicTableParser.parseElementsJson(file.readText(Charsets.UTF_8))
    }

    @Test
    fun databaseContainsAll118VerifiedUniqueBilingualElements() {
        val elements = loadElementsFromAssets()
        assertEquals(118, elements.size)
        assertEquals((1..118).toList(), elements.map { it.atomicNumber })
        assertEquals(118, elements.map { it.symbol }.distinct().size)
        assertEquals(10, elements.map { it.category }.distinct().size)

        for (el in elements) {
            assertEquals("Shells must sum to Z for ${el.nameEn}", el.atomicNumber, el.shells.sum())
            assertTrue("Hindi name required for Z=${el.atomicNumber}", el.nameHi.isNotBlank())
            assertTrue("Hindi explanation required for Z=${el.atomicNumber}", el.whatIsItHi.length >= 20)
            assertTrue("Uses required for Z=${el.atomicNumber}", el.usesEn.isNotBlank() && el.usesHi.isNotBlank())
            assertTrue("SSC facts required for Z=${el.atomicNumber}", el.sscExamFactsEn.isNotBlank() && el.sscExamFactsHi.isNotBlank())
        }

        // Verify iconic scientific facts
        val liquids = elements.filter { it.physicalState == PhysicalState.LIQUID }.map { it.symbol }.toSet()
        assertEquals(setOf("Br", "Hg"), liquids)

        val oganesson = elements.last()
        assertEquals(118, oganesson.atomicNumber)
        assertEquals("Og", oganesson.symbol)
        assertTrue(oganesson.isMassEstimated)
        assertTrue(oganesson.uncertaintyNoteEn.isNotBlank())
    }

    @Test
    fun searchAndFiltersWorkAcrossEnglishHindiSymbolAndNumber() {
        val elements = loadElementsFromAssets()
        assertTrue(elements.any { it.matchesSearch("सोना") && it.symbol == "Au" })
        assertTrue(elements.any { it.matchesSearch("79") && it.symbol == "Au" })
        assertTrue(elements.any { it.matchesSearch("carbon") && it.atomicNumber == 6 })

        val nobleGases = elements.filter { it.category == ElementCategory.NOBLE_GAS }
        assertEquals(7, nobleGases.size)

        val synthetic = elements.filter { it.matchesPropertyFilter(PeriodicPropertyFilter.SYNTHETIC, emptySet()) }
        assertTrue("Must include synthetic elements like Tc, Pm, Am..Og", synthetic.size >= 24)
    }

    @Test
    fun chemistryQuizGeneratorProducesValidUniqueQuestionsAcrossAllModes() {
        val elements = loadElementsFromAssets()
        for (diff in ChemQuizDifficulty.entries) {
            for (topic in ChemQuizTopic.entries) {
                val qs = ChemistryQuizGenerator.generateQuiz(elements, diff, topic, seed = 42L)
                assertEquals("Question count for $diff/$topic", diff.questionCount, qs.size)
                qs.forEach { q ->
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.distinct().size)
                    assertTrue(q.correctIndex in 0..3)
                    assertTrue(q.promptEn.isNotBlank() && q.promptHi.isNotBlank())
                    assertTrue(q.explanationEn.isNotBlank() && q.explanationHi.isNotBlank())
                }
            }
        }

        // Daily challenge is deterministic for a given date
        val d1 = ChemistryQuizGenerator.generateDailyChallenge(elements, "2026-12-01")
        val d2 = ChemistryQuizGenerator.generateDailyChallenge(elements, "2026-12-01")
        assertEquals(15, d1.size)
        assertEquals(d1.map { it.id }, d2.map { it.id })
    }
}
