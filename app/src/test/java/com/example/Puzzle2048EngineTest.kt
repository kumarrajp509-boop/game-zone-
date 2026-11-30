package com.example

import com.example.puzzle2048.engine.DailyChallenge2048Catalog
import com.example.puzzle2048.engine.Puzzle2048AchievementCatalog
import com.example.puzzle2048.engine.Puzzle2048Engine
import com.example.puzzle2048.engine.Puzzle2048LevelCatalog
import com.example.puzzle2048.model.Direction2048
import com.example.puzzle2048.model.LevelTier2048
import com.example.puzzle2048.model.Puzzle2048Stats
import com.example.puzzle2048.model.Tile2048
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Puzzle2048EngineTest {

    private fun tile(id: Long, value: Int, row: Int, col: Int) =
        Tile2048(id = id, value = value, row = row, col = col)

    @Test
    fun initialBoardSpawnsTwoValidTilesAtDistinctCoords() {
        for (size in listOf(3, 4, 5)) {
            val (tiles, nextId) = Puzzle2048Engine.createInitialBoard(gridSize = size, seed = 42L)
            assertEquals(2, tiles.size)
            assertTrue(nextId >= 3L)
            assertEquals(2, tiles.map { it.row to it.col }.toSet().size)
            assertTrue(tiles.all { it.value == 2 || it.value == 4 })
            assertTrue(tiles.all { it.row in 0 until size && it.col in 0 until size })
        }
    }

    @Test
    fun mergeLeftDoesNotDoubleMergeFourTwos() {
        val board = listOf(
            tile(1, 2, 0, 0),
            tile(2, 2, 0, 1),
            tile(3, 2, 0, 2),
            tile(4, 2, 0, 3),
        )
        val out = Puzzle2048Engine.applyMove(board, 4, Direction2048.LEFT, 10L, Random(1))
        assertTrue(out.moved)
        assertEquals(8, out.scoreGained)
        assertEquals(2, out.mergeCount)

        // Merged row 0 should have [4, 4] at col 0 and col 1, plus 1 newly spawned tile elsewhere
        val nonNew = out.tiles.filter { !it.isNew }
        assertEquals(2, nonNew.size)
        assertEquals(listOf(4, 4), nonNew.sortedBy { it.col }.map { it.value })
        assertEquals(listOf(0, 1), nonNew.sortedBy { it.col }.map { it.col })
        assertEquals(out.tiles.size, out.tiles.map { it.row to it.col }.toSet().size)
    }

    @Test
    fun mergeRightAndPreventChainedMerge422() {
        // [4, 2, 2, _] swiped RIGHT -> [_, _, 4, 4], NOT [_, _, _, 8]
        val board = listOf(
            tile(1, 4, 1, 0),
            tile(2, 2, 1, 1),
            tile(3, 2, 1, 2),
        )
        val out = Puzzle2048Engine.applyMove(board, 4, Direction2048.RIGHT, 10L, Random(2))
        assertTrue(out.moved)
        assertEquals(4, out.scoreGained)
        val row1 = out.tiles.filter { !it.isNew && it.row == 1 }.sortedBy { it.col }
        assertEquals(listOf(2 to 4, 3 to 4), row1.map { it.col to it.value })
        assertEquals(out.tiles.size, out.tiles.map { it.row to it.col }.toSet().size)
    }

    @Test
    fun swipeUpAndDownWorkCorrectly() {
        val board = listOf(
            tile(1, 8, 2, 1),
            tile(2, 8, 3, 1),
        )
        val up = Puzzle2048Engine.applyMove(board, 4, Direction2048.UP, 10L, Random(3))
        assertTrue(up.moved)
        assertEquals(16, up.scoreGained)
        val mergedUp = up.tiles.first { it.isMerged }
        assertEquals(0, mergedUp.row)
        assertEquals(1, mergedUp.col)
        assertEquals(16, mergedUp.value)

        val down = Puzzle2048Engine.applyMove(board, 4, Direction2048.DOWN, 20L, Random(4))
        assertTrue(down.moved)
        assertEquals(16, down.scoreGained)
        val mergedDown = down.tiles.first { it.isMerged }
        assertEquals(3, mergedDown.row)
        assertEquals(1, mergedDown.col)
        assertEquals(16, mergedDown.value)
    }

    @Test
    fun invalidMoveDoesNotSpawnTileOrChangeBoard() {
        val board = listOf(
            tile(1, 2, 0, 0),
            tile(2, 4, 0, 1),
        )
        val up = Puzzle2048Engine.applyMove(board, 4, Direction2048.UP, 10L, Random(5))
        assertFalse(up.moved)
        assertEquals(0, up.scoreGained)
        assertEquals(board, up.tiles)

        val left = Puzzle2048Engine.applyMove(board, 4, Direction2048.LEFT, 10L, Random(5))
        assertFalse(left.moved)
        assertEquals(board, left.tiles)
    }

    @Test
    fun reaches2048WinDetectionWorks() {
        val board = listOf(
            tile(1, 1024, 0, 0),
            tile(2, 1024, 0, 1),
        )
        val out = Puzzle2048Engine.applyMove(board, 4, Direction2048.LEFT, 10L, Random(6))
        assertTrue(out.moved)
        assertTrue(out.reached2048Now)
        assertEquals(2048, out.highestTileOnBoard)
        assertEquals(2048, out.scoreGained)
    }

    @Test
    fun gameOverDetectionAccurateForFullBoards() {
        // 3x3 board with alternating values -> zero valid moves
        val locked3x3 = listOf(
            tile(1, 2, 0, 0), tile(2, 4, 0, 1), tile(3, 8, 0, 2),
            tile(4, 16, 1, 0), tile(5, 32, 1, 1), tile(6, 64, 1, 2),
            tile(7, 128, 2, 0), tile(8, 256, 2, 1), tile(9, 512, 2, 2),
        )
        assertFalse(Puzzle2048Engine.hasValidMoves(locked3x3, 3))

        // Change bottom-right cell to match its neighbor (256) -> valid move exists!
        val playable3x3 = locked3x3.dropLast(1) + tile(9, 256, 2, 2)
        assertTrue(Puzzle2048Engine.hasValidMoves(playable3x3, 3))
    }

    @Test
    fun hundredProgressiveLevelsSpanAllFiveTiersCleanly() {
        val levels = Puzzle2048LevelCatalog.allLevels
        assertEquals(100, levels.size)
        assertEquals(20, levels.count { it.tier == LevelTier2048.BEGINNER })
        assertEquals(20, levels.count { it.tier == LevelTier2048.EASY })
        assertEquals(20, levels.count { it.tier == LevelTier2048.MEDIUM })
        assertEquals(20, levels.count { it.tier == LevelTier2048.HARD })
        assertEquals(20, levels.count { it.tier == LevelTier2048.EXPERT })
        assertTrue(levels.all { it.gridSize in 3..5 && it.targetTile >= 32 && it.targetScore > 0 })
        assertEquals(4096, levels.last().targetTile)
    }

    @Test
    fun dailyChallengeAndAchievementsEvaluateDeterministically() {
        val dailyA = DailyChallenge2048Catalog.todaySpec(1_730_000_000_000L)
        val dailyB = DailyChallenge2048Catalog.todaySpec(1_730_000_000_000L)
        assertEquals(dailyA, dailyB)

        val stats = Puzzle2048Stats(
            overallBestScore = 26_000,
            highestTileEver = 4096,
            totalWins2048 = 2,
            totalMerges = 400,
            completedLevels = (1..50).toSet(),
            completedDailyDates = setOf(dailyA.dateKey),
        )
        val evaluated = Puzzle2048AchievementCatalog.evaluate(stats)
        assertTrue(evaluated.first { it.id == "tile_2048" }.unlocked)
        assertTrue(evaluated.first { it.id == "tile_4096" }.unlocked)
        assertTrue(evaluated.first { it.id == "levels_50" }.unlocked)
        assertTrue(evaluated.first { it.id == "daily_hero" }.unlocked)
        assertFalse(evaluated.first { it.id == "levels_100" }.unlocked)
    }
}
