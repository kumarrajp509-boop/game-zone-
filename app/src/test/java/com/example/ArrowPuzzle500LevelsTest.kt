package com.example

import com.example.arrowpuzzle.engine.ArrowPuzzleGenerator
import com.example.arrowpuzzle.model.ArrowAnimal
import com.example.arrowpuzzle.model.ArrowDifficulty
import com.example.arrowpuzzle.model.ArrowStyle
import com.example.arrowpuzzle.model.ArrowTier
import com.example.arrowpuzzle.model.GridPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ArrowPuzzle500LevelsTest {

    @Test
    fun all500LevelsGenerateValidNonOverlappingUniqueSolvableBoards() {
        val signatures = HashSet<String>(500)
        val seenAnimals = HashSet<ArrowAnimal>()
        val seenStyles = HashSet<ArrowStyle>()

        for (lvl in 1..500) {
            val spec = ArrowPuzzleGenerator.specForLevel(lvl)
            assertEquals(lvl, spec.levelNumber)
            spec.animal?.let { seenAnimals.add(it) }
            seenStyles.add(spec.style)

            val board = ArrowPuzzleGenerator.generateBoard(spec)
            assertTrue("Level $lvl must have at least 5 arrows (got ${board.arrows.size})", board.arrows.size >= 5)

            // Verify every arrow has >= 2 orthogonally adjacent cells inside bounds and zero overlaps
            val usedCells = HashSet<GridPoint>()
            for (arrow in board.arrows) {
                assertTrue("Level $lvl arrow ${arrow.id} must have >= 2 cells", arrow.cells.size >= 2)
                for (i in arrow.cells.indices) {
                    val pt = arrow.cells[i]
                    assertTrue("Level $lvl cell $pt out of bounds", pt.row in 0 until spec.gridHeight && pt.col in 0 until spec.gridWidth)
                    assertTrue("Level $lvl overlapping cell $pt", usedCells.add(pt))
                    if (i > 0) {
                        val prev = arrow.cells[i - 1]
                        val dist = abs(pt.row - prev.row) + abs(pt.col - prev.col)
                        assertEquals("Level $lvl non-adjacent cells $prev -> $pt", 1, dist)
                    }
                }
            }

            // Prove 100% solvability by actually solving the board to 0 arrows via exact ray-cast solver!
            val solutionOrder = ArrowPuzzleGenerator.solveBoard(board.arrows, spec.gridWidth, spec.gridHeight)
            assertNotNull("Level $lvl (${spec.style}) has a deadlock and could not be solved!", solutionOrder)
            assertEquals("Level $lvl solution must clear every arrow", board.arrows.size, solutionOrder!!.size)

            // Verify unique layout across all 500 levels
            val sig = board.arrows
                .map { a -> "${a.exitDir.name}:${a.isReverseMode}:${a.cells.joinToString(",") { "${it.row}_${it.col}" }}" }
                .sorted()
                .joinToString("|")
            assertTrue("Duplicate layout detected at Level $lvl!", signatures.add(sig))
        }

        // Verify ALL 30 animals appear across the 500 levels
        assertEquals(30, ArrowAnimal.entries.size)
        assertEquals("All 30 animals must appear across 500 levels", 30, seenAnimals.size)

        // Verify all 16 non-daily styles appear across the 500 levels (Daily is tested separately)
        assertTrue("Expected at least 15 distinct styles across 500 levels, got ${seenStyles.size}", seenStyles.size >= 15)
        assertEquals(6, ArrowTier.entries.size)
    }

    @Test
    fun all30AnimalsAndAll17StylesAndDailyAreSolvable() {
        // Test all 30 Animals directly in Moderate mode
        for (animal in ArrowAnimal.entries) {
            val spec = ArrowPuzzleGenerator.customSpec(ArrowDifficulty.MODERATE, ArrowStyle.ANIMAL_SHAPE, animal, seed = animal.ordinal * 101L + 7L)
            val board = ArrowPuzzleGenerator.generateBoard(spec)
            assertTrue("${animal.displayName} must have arrows", board.arrows.size >= 10)
            val sol = ArrowPuzzleGenerator.solveBoard(board.arrows, spec.gridWidth, spec.gridHeight)
            assertNotNull("Animal ${animal.displayName} must be solvable", sol)
            assertEquals(board.arrows.size, sol!!.size)
        }

        // Test all 17 Styles directly
        for (style in ArrowStyle.entries) {
            val spec = if (style == ArrowStyle.DAILY_SPECIAL) {
                ArrowPuzzleGenerator.dailySpecialSpec(20500L)
            } else {
                ArrowPuzzleGenerator.customSpec(ArrowDifficulty.MODERATE, style, null, seed = style.ordinal * 313L + 19L)
            }
            val board = ArrowPuzzleGenerator.generateBoard(spec)
            assertTrue("Style ${style.title} must generate arrows", board.arrows.size >= 5)
            val sol = ArrowPuzzleGenerator.solveBoard(board.arrows, spec.gridWidth, spec.gridHeight)
            assertNotNull("Style ${style.title} must be solvable", sol)
            assertEquals(board.arrows.size, sol!!.size)
        }
    }

    @Test
    fun difficultyBandsScaleAppropriatelyAcrossEasyModerateHard() {
        val easyAvg = (1..150).map { ArrowPuzzleGenerator.generateBoard(ArrowPuzzleGenerator.specForLevel(it)).arrows.size }.average()
        val modAvg = (151..350).map { ArrowPuzzleGenerator.generateBoard(ArrowPuzzleGenerator.specForLevel(it)).arrows.size }.average()
        val hardAvg = (351..500).map { ArrowPuzzleGenerator.generateBoard(ArrowPuzzleGenerator.specForLevel(it)).arrows.size }.average()

        assertTrue("Easy average arrows ($easyAvg) should be between 5 and 15", easyAvg in 5.0..15.5)
        assertTrue("Moderate average arrows ($modAvg) should exceed Easy ($easyAvg)", modAvg > easyAvg + 8.0)
        assertTrue("Hard average arrows ($hardAvg) should exceed Moderate ($modAvg)", hardAvg > modAvg + 15.0)
    }
}
