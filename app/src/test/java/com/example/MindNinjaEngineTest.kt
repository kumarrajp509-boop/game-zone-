package com.example

import com.example.mindninja.engine.MindNinjaMathLogicEngine
import com.example.mindninja.engine.MindNinjaPuzzleEngines
import com.example.mindninja.model.MindNinjaCatalog
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaEngineKind
import com.example.mindninja.model.NinjaRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MindNinjaEngineTest {

    @Test
    fun catalogHasExactly115UniqueActivitiesAcrossAll9Categories() {
        val all = MindNinjaCatalog.allActivities
        assertEquals(115, all.size)
        assertEquals((1..115).toList(), all.map { it.number })
        assertEquals(115, all.map { it.id }.toSet().size)

        NinjaCategory.entries.forEach { cat ->
            assertTrue("Category ${cat.title} must have activities", MindNinjaCatalog.activitiesForCategory(cat).isNotEmpty())
        }
        assertEquals(15, MindNinjaCatalog.activitiesForCategory(NinjaCategory.MEMORY).size)
        assertEquals(15, MindNinjaCatalog.activitiesForCategory(NinjaCategory.IQ_LOGIC).size)
        assertEquals(20, MindNinjaCatalog.activitiesForCategory(NinjaCategory.MATHEMATICS).size)
        assertEquals(15, MindNinjaCatalog.activitiesForCategory(NinjaCategory.PUZZLES).size)
        assertEquals(10, MindNinjaCatalog.activitiesForCategory(NinjaCategory.VISUAL).size)
        assertEquals(10, MindNinjaCatalog.activitiesForCategory(NinjaCategory.FOCUS).size)
        assertEquals(10, MindNinjaCatalog.activitiesForCategory(NinjaCategory.WORD_LANGUAGE).size)
        assertEquals(10, MindNinjaCatalog.activitiesForCategory(NinjaCategory.SCIENCE_GK).size)
        assertEquals(10, MindNinjaCatalog.activitiesForCategory(NinjaCategory.SPECIAL_NINJA).size)
    }

    @Test
    fun allQuizVisualAndMemoryActivitiesGenerateValid4OptionQuestionsAcrossAll5Difficulties() {
        val rng = Random(2026)
        val quizLike = MindNinjaCatalog.allActivities.filter {
            it.engine == NinjaEngineKind.QUIZ_CHALLENGE ||
                it.engine == NinjaEngineKind.VISUAL_CANVAS_QUIZ ||
                it.engine == NinjaEngineKind.MEMORIZE_RECALL
        }
        assertTrue(quizLike.size >= 85)

        for (act in quizLike) {
            for (diff in NinjaDifficulty.entries) {
                val q = MindNinjaMathLogicEngine.generateQuestion(act.id, diff, rng, emptySet())
                assertTrue("Activity ${act.id} [$diff] prompt blank", q.prompt.isNotBlank())
                assertEquals("Activity ${act.id} [$diff] must have 4 options: ${q.options}", 4, q.options.size)
                assertEquals("Activity ${act.id} [$diff] options must be distinct: ${q.options}", 4, q.options.distinct().size)
                assertTrue(
                    "Activity ${act.id} [$diff] answer '${q.correctAnswer}' missing from ${q.options}",
                    q.options.any { it.trim().equals(q.correctAnswer.trim(), ignoreCase = true) },
                )
                assertTrue("Activity ${act.id} [$diff] explanation blank", q.explanation.isNotBlank())
                if (act.engine == NinjaEngineKind.VISUAL_CANVAS_QUIZ) {
                    assertTrue("Visual activity ${act.id} must provide visualSpec", q.visualSpec != null)
                }
                if (act.engine == NinjaEngineKind.MEMORIZE_RECALL) {
                    assertTrue("Memory activity ${act.id} must provide memoryStimulus", q.memoryStimulus != null)
                }
            }
        }
    }

    @Test
    fun sudokuGeneratesValidLatinAndBoxSolutionsForAllDifficulties() {
        val rng = Random(42)
        for (diff in NinjaDifficulty.entries) {
            val s = MindNinjaPuzzleEngines.createSudoku(diff, rng)
            val n = s.size
            val expectedSet = (1..n).toSet()
            for (r in 0 until n) {
                val row = (0 until n).map { c -> s.solution[r * n + c] }.toSet()
                assertEquals("Sudoku row $r invalid for $diff", expectedSet, row)
            }
            for (c in 0 until n) {
                val col = (0 until n).map { r -> s.solution[r * n + c] }.toSet()
                assertEquals("Sudoku col $c invalid for $diff", expectedSet, col)
            }
            for (br in 0 until n step s.boxRows) {
                for (bc in 0 until n step s.boxCols) {
                    val box = mutableSetOf<Int>()
                    for (r in br until br + s.boxRows) {
                        for (c in bc until bc + s.boxCols) {
                            box.add(s.solution[r * n + c])
                        }
                    }
                    assertEquals("Sudoku box invalid for $diff", expectedSet, box)
                }
            }
            assertFalse("Sudoku must start unsolved with blanks", s.isSolved)
        }
    }

    @Test
    fun mazeIsAlwaysSolvableFromStartToGoalViaBfs() {
        val rng = Random(99)
        for (diff in NinjaDifficulty.entries) {
            val maze = MindNinjaPuzzleEngines.createMaze(diff, rng)
            val visited = Array(maze.size) { BooleanArray(maze.size) }
            val queue = ArrayDeque<Pair<Int, Int>>()
            queue.addLast(maze.playerRow to maze.playerCol)
            visited[maze.playerRow][maze.playerCol] = true
            val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
            while (queue.isNotEmpty()) {
                val (r, c) = queue.removeFirst()
                for ((dr, dc) in dirs) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until maze.size && nc in 0 until maze.size && !visited[nr][nc] && maze.grid[nr][nc] == 0) {
                        visited[nr][nc] = true
                        queue.addLast(nr to nc)
                    }
                }
            }
            assertTrue("Maze goal unreachable for $diff", visited[maze.goalRow][maze.goalCol])
        }
    }

    @Test
    fun tactilePuzzleEnginesEnforceAuthenticRules() {
        val rng = Random(123)

        // Sliding puzzle
        val sliding = MindNinjaPuzzleEngines.createSlidingPuzzle(NinjaDifficulty.EASY, false, rng)
        assertFalse(sliding.isSolved)
        val emptyIdx = sliding.tiles.indexOf(0)
        val neighborIdx = if (emptyIdx % sliding.gridSize > 0) emptyIdx - 1 else emptyIdx + 1
        val movedSlide = MindNinjaPuzzleEngines.tapSlidingTile(sliding, neighborIdx)
        assertEquals(1, movedSlide.moves)

        // Water Sort: 2 empty helper tubes + valid pour into empty tube
        val water = MindNinjaPuzzleEngines.createWaterSort(NinjaDifficulty.EASY, rng)
        val emptyTubeIdx = water.tubes.indexOfFirst { it.isEmpty() }
        assertTrue(emptyTubeIdx >= 0)
        val selWater = MindNinjaPuzzleEngines.tapWaterTube(water, 0)
        val pouredWater = MindNinjaPuzzleEngines.tapWaterTube(selWater, emptyTubeIdx)
        assertEquals(1, pouredWater.moves)
        assertTrue(pouredWater.tubes[emptyTubeIdx].isNotEmpty())

        // Tower of Hanoi: legal move & illegal move blocked
        val hanoi = MindNinjaPuzzleEngines.createHanoi(NinjaDifficulty.BEGINNER)
        val h1 = MindNinjaPuzzleEngines.tapHanoiPeg(MindNinjaPuzzleEngines.tapHanoiPeg(hanoi, 0), 2)
        assertEquals(1, h1.moves)
        // Trying to move disc 2 onto disc 1 (peg 2) must be rejected
        val hIllegal = MindNinjaPuzzleEngines.tapHanoiPeg(MindNinjaPuzzleEngines.tapHanoiPeg(h1, 0), 2)
        assertEquals(1, hIllegal.moves)

        // Word Search: every target word accurately matches grid characters
        val ws = MindNinjaPuzzleEngines.createWordSearch(NinjaDifficulty.MODERATE, rng)
        assertTrue(ws.targetWords.isNotEmpty())
        ws.wordCells.forEach { (word, cells) ->
            assertEquals(word.length, cells.size)
            val chars = cells.sorted().map { ws.letters[it] }.joinToString("")
            assertEquals(word, chars)
        }

        // Rubik Slice
        val rubik = MindNinjaPuzzleEngines.createRubikSlice(NinjaDifficulty.EASY, rng)
        assertFalse(rubik.isSolved)
        val shifted = MindNinjaPuzzleEngines.shiftRubikRow(rubik, 0, 1)
        assertEquals(1, shifted.moves)

        // Card Match, Block Puzzle, Stroop, Target Arena
        val cm = MindNinjaPuzzleEngines.createCardMatch(NinjaDifficulty.MODERATE, rng)
        assertEquals(cm.totalPairs * 2, cm.cards.size)

        val bp = MindNinjaPuzzleEngines.createBlockPuzzle(NinjaDifficulty.BEGINNER, rng)
        assertEquals(3, bp.tray.size)

        val stroop = MindNinjaPuzzleEngines.createStroopItem(NinjaDifficulty.HARD, false, rng)
        assertEquals(stroop.inkColorName, stroop.correctAnswer)

        val arena = MindNinjaPuzzleEngines.createTargetArena("follow_the_sequence", NinjaDifficulty.EASY, rng)
        assertTrue(arena.orbs.isNotEmpty())

        // 8 Ninja Ranks check
        assertEquals(8, NinjaRank.entries.size)
        assertEquals(NinjaRank.BEGINNER_NINJA, NinjaRank.forXp(0))
        assertEquals(NinjaRank.ULTIMATE_NINJA, NinjaRank.forXp(40000))
    }
}
