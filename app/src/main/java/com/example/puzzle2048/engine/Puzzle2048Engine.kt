package com.example.puzzle2048.engine

import com.example.puzzle2048.model.Achievement2048
import com.example.puzzle2048.model.DailyChallengeSpec2048
import com.example.puzzle2048.model.Direction2048
import com.example.puzzle2048.model.LevelDefinition2048
import com.example.puzzle2048.model.LevelTier2048
import com.example.puzzle2048.model.Puzzle2048Stats
import com.example.puzzle2048.model.Tile2048
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class MoveOutcome2048(
    val moved: Boolean,
    val tiles: List<Tile2048>,
    val scoreGained: Int,
    val mergeCount: Int,
    val maxMergedValue: Int,
    val reached2048Now: Boolean,
    val highestTileOnBoard: Int,
    val hasValidMovesRemaining: Boolean,
    val nextTileId: Long,
)

/**
 * Pure, allocation-lean 2048 puzzle physics and rule engine.
 * Guarantees:
 * - No duplicate tiles at the same coordinate after any move.
 * - Each tile merges at most once per swipe ([2,2,2,2] -> [4,4], [4,2,2] -> [4,4]).
 * - Invalid moves produce moved=false and never spawn a tile.
 * - Accurate tracking of fromRow/fromCol -> row/col for 60 FPS GPU-accelerated interpolation.
 */
object Puzzle2048Engine {

    fun createInitialBoard(
        gridSize: Int,
        seed: Long? = null,
        startingBonusTiles: Int = 0,
    ): Pair<List<Tile2048>, Long> {
        val rng = if (seed != null) Random(seed) else Random.Default
        var nextId = 1L
        val tiles = mutableListOf<Tile2048>()
        val initialCount = 2 + startingBonusTiles.coerceIn(0, 2)
        repeat(initialCount) {
            val spawned = spawnRandomTile(tiles, gridSize, nextId, rng)
            if (spawned != null) {
                tiles.add(spawned)
                nextId++
            }
        }
        return tiles to nextId
    }

    fun applyMove(
        currentTiles: List<Tile2048>,
        gridSize: Int,
        direction: Direction2048,
        startingNextTileId: Long,
        rng: Random = Random.Default,
    ): MoveOutcome2048 {
        val grid = Array(gridSize) { arrayOfNulls<Tile2048>(gridSize) }
        for (tile in currentTiles) {
            if (tile.row in 0 until gridSize && tile.col in 0 until gridSize) {
                grid[tile.row][tile.col] = tile
            }
        }

        var nextId = startingNextTileId.coerceAtLeast((currentTiles.maxOfOrNull { it.id } ?: 0L) + 1L)
        val resultTiles = ArrayList<Tile2048>(currentTiles.size + 1)
        var moved = false
        var scoreGained = 0
        var mergeCount = 0
        var maxMergedValue = 0

        for (line in 0 until gridSize) {
            // Collect non-null tiles along the swipe direction starting from the destination edge
            val ordered = ArrayList<Tile2048>(gridSize)
            for (step in 0 until gridSize) {
                val (r, c) = coordFor(direction, line, step, gridSize)
                val tile = grid[r][c]
                if (tile != null) ordered.add(tile)
            }

            var writeStep = 0
            var i = 0
            while (i < ordered.size) {
                val first = ordered[i]
                val (destR, destC) = coordFor(direction, line, writeStep, gridSize)

                if (i + 1 < ordered.size && ordered[i + 1].value == first.value) {
                    val second = ordered[i + 1]
                    val mergedVal = first.value * 2
                    scoreGained += mergedVal
                    mergeCount++
                    if (mergedVal > maxMergedValue) maxMergedValue = mergedVal
                    moved = true

                    // Animate from the moving tile (second) into the destination cell
                    resultTiles.add(
                        Tile2048(
                            id = nextId++,
                            value = mergedVal,
                            row = destR,
                            col = destC,
                            fromRow = second.row,
                            fromCol = second.col,
                            isNew = false,
                            isMerged = true,
                        ),
                    )
                    i += 2
                } else {
                    if (first.row != destR || first.col != destC) {
                        moved = true
                    }
                    resultTiles.add(
                        Tile2048(
                            id = first.id,
                            value = first.value,
                            row = destR,
                            col = destC,
                            fromRow = first.row,
                            fromCol = first.col,
                            isNew = false,
                            isMerged = false,
                        ),
                    )
                    i += 1
                }
                writeStep++
            }
        }

        if (!moved) {
            val maxVal = currentTiles.maxOfOrNull { it.value } ?: 0
            return MoveOutcome2048(
                moved = false,
                tiles = currentTiles,
                scoreGained = 0,
                mergeCount = 0,
                maxMergedValue = 0,
                reached2048Now = false,
                highestTileOnBoard = maxVal,
                hasValidMovesRemaining = hasValidMoves(currentTiles, gridSize),
                nextTileId = nextId,
            )
        }

        // Spawn exactly one new tile (2 with 90% chance, 4 with 10% chance)
        val spawned = spawnRandomTile(resultTiles, gridSize, nextId, rng)
        if (spawned != null) {
            resultTiles.add(spawned)
            nextId++
        }

        val highest = resultTiles.maxOfOrNull { it.value } ?: 0
        val reached2048Now = maxMergedValue >= 2048
        val canContinue = hasValidMoves(resultTiles, gridSize)

        return MoveOutcome2048(
            moved = true,
            tiles = resultTiles,
            scoreGained = scoreGained,
            mergeCount = mergeCount,
            maxMergedValue = maxMergedValue,
            reached2048Now = reached2048Now,
            highestTileOnBoard = highest,
            hasValidMovesRemaining = canContinue,
            nextTileId = nextId,
        )
    }

    fun hasValidMoves(tiles: List<Tile2048>, gridSize: Int): Boolean {
        if (tiles.size < gridSize * gridSize) return true
        val values = Array(gridSize) { IntArray(gridSize) }
        for (tile in tiles) {
            if (tile.row in 0 until gridSize && tile.col in 0 until gridSize) {
                values[tile.row][tile.col] = tile.value
            }
        }
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val v = values[r][c]
                if (v == 0) return true
                if (r + 1 < gridSize && values[r + 1][c] == v) return true
                if (c + 1 < gridSize && values[r][c + 1] == v) return true
            }
        }
        return false
    }

    private fun spawnRandomTile(
        existing: List<Tile2048>,
        gridSize: Int,
        tileId: Long,
        rng: Random,
    ): Tile2048? {
        val occupied = BooleanArray(gridSize * gridSize)
        for (t in existing) {
            if (t.row in 0 until gridSize && t.col in 0 until gridSize) {
                occupied[t.row * gridSize + t.col] = true
            }
        }
        val emptyCells = IntArray(gridSize * gridSize)
        var emptyCount = 0
        for (idx in occupied.indices) {
            if (!occupied[idx]) {
                emptyCells[emptyCount++] = idx
            }
        }
        if (emptyCount == 0) return null
        val chosen = emptyCells[rng.nextInt(emptyCount)]
        val r = chosen / gridSize
        val c = chosen % gridSize
        val value = if (rng.nextFloat() < 0.90f) 2 else 4
        return Tile2048(
            id = tileId,
            value = value,
            row = r,
            col = c,
            fromRow = r,
            fromCol = c,
            isNew = true,
            isMerged = false,
        )
    }

    private fun coordFor(
        direction: Direction2048,
        line: Int,
        step: Int,
        gridSize: Int,
    ): Pair<Int, Int> = when (direction) {
        Direction2048.LEFT -> line to step
        Direction2048.RIGHT -> line to (gridSize - 1 - step)
        Direction2048.UP -> step to line
        Direction2048.DOWN -> (gridSize - 1 - step) to line
    }
}

/**
 * 100 handcrafted progressive levels spanning:
 * - 1..20: Beginner
 * - 21..40: Easy
 * - 41..60: Medium
 * - 61..80: Hard
 * - 81..100: Expert
 */
object Puzzle2048LevelCatalog {

    val allLevels: List<LevelDefinition2048> by lazy {
        (1..100).map { num -> buildLevel(num) }
    }

    fun getLevel(levelNumber: Int): LevelDefinition2048 =
        allLevels[(levelNumber.coerceIn(1, 100)) - 1]

    fun levelsForTier(tier: LevelTier2048): List<LevelDefinition2048> =
        allLevels.filter { it.tier == tier }

    private fun buildLevel(n: Int): LevelDefinition2048 {
        val tier = LevelTier2048.entries.first { n in it.levelRange }
        val pos = n - tier.levelRange.first // 0..19 within tier

        return when (tier) {
            LevelTier2048.BEGINNER -> {
                val targetTile = when {
                    pos < 5 -> 32
                    pos < 12 -> 64
                    else -> 128
                }
                val targetScore = 180 + pos * 75
                val gridSize = if (pos in listOf(4, 9, 14)) 3 else 4
                val maxMoves = if (pos % 4 == 3) 45 + (pos * 2) else null
                LevelDefinition2048(
                    levelNumber = n,
                    tier = tier,
                    title = "Spark #$n",
                    gridSize = gridSize,
                    targetTile = targetTile,
                    targetScore = targetScore,
                    maxMoves = maxMoves,
                    timeLimitSeconds = null,
                    seed = 204800L + n * 31L,
                )
            }

            LevelTier2048.EASY -> {
                val targetTile = when {
                    pos < 7 -> 128
                    pos < 15 -> 256
                    else -> 256
                }
                val targetScore = 1400 + pos * 160
                val gridSize = when {
                    pos % 6 == 2 -> 3
                    pos % 6 == 5 -> 5
                    else -> 4
                }
                val maxMoves = if (pos % 5 == 2) 85 + pos * 2 else null
                val timeLimit = if (pos % 5 == 4) 150 - (pos / 4) * 5 else null
                LevelDefinition2048(
                    levelNumber = n,
                    tier = tier,
                    title = "Flow #$n",
                    gridSize = gridSize,
                    targetTile = targetTile,
                    targetScore = targetScore,
                    maxMoves = maxMoves,
                    timeLimitSeconds = timeLimit,
                    seed = 204800L + n * 47L,
                )
            }

            LevelTier2048.MEDIUM -> {
                val targetTile = when {
                    pos < 8 -> 256
                    else -> 512
                }
                val targetScore = 3600 + pos * 280
                val gridSize = when {
                    pos % 7 == 3 -> 5
                    else -> 4
                }
                val maxMoves = if (pos % 4 == 1) 140 + pos * 3 else null
                val timeLimit = if (pos % 4 == 3) 180 - (pos / 5) * 10 else null
                LevelDefinition2048(
                    levelNumber = n,
                    tier = tier,
                    title = "Prism #$n",
                    gridSize = gridSize,
                    targetTile = targetTile,
                    targetScore = targetScore,
                    maxMoves = maxMoves,
                    timeLimitSeconds = timeLimit,
                    seed = 204800L + n * 73L,
                )
            }

            LevelTier2048.HARD -> {
                val targetTile = when {
                    pos < 10 -> 512
                    else -> 1024
                }
                val targetScore = 7800 + pos * 460
                val gridSize = if (pos % 5 == 4) 5 else 4
                val maxMoves = if (pos % 3 == 1) 240 + pos * 4 else null
                val timeLimit = if (pos % 3 == 2) 220 - (pos / 5) * 8 else null
                LevelDefinition2048(
                    levelNumber = n,
                    tier = tier,
                    title = "Vortex #$n",
                    gridSize = gridSize,
                    targetTile = targetTile,
                    targetScore = targetScore,
                    maxMoves = maxMoves,
                    timeLimitSeconds = timeLimit,
                    seed = 204800L + n * 101L,
                )
            }

            LevelTier2048.EXPERT -> {
                val targetTile = when {
                    pos < 8 -> 1024
                    pos < 18 -> 2048
                    else -> 4096
                }
                val targetScore = 15500 + pos * 950
                val gridSize = if (pos >= 18 || pos % 4 == 3) 5 else 4
                val maxMoves = if (pos % 4 == 1) 420 + pos * 8 else null
                val timeLimit = if (pos % 4 == 2) 260 else null
                LevelDefinition2048(
                    levelNumber = n,
                    tier = tier,
                    title = if (n == 100) "Grandmaster Crown" else "Apex #$n",
                    gridSize = gridSize,
                    targetTile = targetTile,
                    targetScore = targetScore,
                    maxMoves = maxMoves,
                    timeLimitSeconds = timeLimit,
                    seed = 204800L + n * 137L,
                )
            }
        }
    }
}

object DailyChallenge2048Catalog {
    fun todaySpec(nowMs: Long = System.currentTimeMillis()): DailyChallengeSpec2048 {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dateKey = fmt.format(Date(nowMs))
        val hash = dateKey.fold(1125899906842597L) { acc, ch -> acc * 31L + ch.code }
        val rng = Random(hash)
        val targetTiles = intArrayOf(256, 512, 512, 1024)
        val targetTile = targetTiles[rng.nextInt(targetTiles.size)]
        val targetScore = when (targetTile) {
            256 -> 2600
            512 -> 5200
            else -> 10500
        }
        val names = listOf("Solar Shift", "Neon Cascade", "Prism Pulse", "Golden Matrix", "Cosmic Fold", "Velocity Grid")
        val title = names[(hash.toInt() and Int.MAX_VALUE) % names.size]
        return DailyChallengeSpec2048(
            dateKey = dateKey,
            title = title,
            targetTile = targetTile,
            targetScore = targetScore,
            seed = hash,
        )
    }
}

object Puzzle2048AchievementCatalog {
    fun evaluate(stats: Puzzle2048Stats): List<Achievement2048> {
        val unlocked = stats.unlockedAchievementIds
        return listOf(
            Achievement2048(
                id = "first_merge",
                title = "First Fusion",
                description = "Complete your very first tile merge.",
                iconEmoji = "✨",
                unlocked = "first_merge" in unlocked || stats.totalMerges >= 1,
            ),
            Achievement2048(
                id = "tile_128",
                title = "Momentum Builder",
                description = "Forge a 128 tile on any board.",
                iconEmoji = "⚡",
                unlocked = "tile_128" in unlocked || stats.highestTileEver >= 128,
            ),
            Achievement2048(
                id = "tile_512",
                title = "Crystal Strategist",
                description = "Reach the radiant 512 tile.",
                iconEmoji = "💎",
                unlocked = "tile_512" in unlocked || stats.highestTileEver >= 512,
            ),
            Achievement2048(
                id = "tile_1024",
                title = "Threshold Breaker",
                description = "Create a 1024 tile.",
                iconEmoji = "🔥",
                unlocked = "tile_1024" in unlocked || stats.highestTileEver >= 1024,
            ),
            Achievement2048(
                id = "tile_2048",
                title = "2048 Puzzle Master",
                description = "Reach the legendary 2048 tile!",
                iconEmoji = "👑",
                unlocked = "tile_2048" in unlocked || stats.highestTileEver >= 2048 || stats.totalWins2048 >= 1,
            ),
            Achievement2048(
                id = "tile_4096",
                title = "Beyond Infinity",
                description = "Continue past 2048 and forge a 4096 tile.",
                iconEmoji = "🌌",
                unlocked = "tile_4096" in unlocked || stats.highestTileEver >= 4096,
            ),
            Achievement2048(
                id = "score_10k",
                title = "10K High Roller",
                description = "Reach 10,000 points in a single game.",
                iconEmoji = "🏆",
                unlocked = "score_10k" in unlocked || stats.overallBestScore >= 10_000,
            ),
            Achievement2048(
                id = "score_25k",
                title = "Grand Scorer",
                description = "Reach 25,000 points in a single game.",
                iconEmoji = "🌟",
                unlocked = "score_25k" in unlocked || stats.overallBestScore >= 25_000,
            ),
            Achievement2048(
                id = "levels_10",
                title = "Challenger Rising",
                description = "Complete 10 levels in Challenge Mode.",
                iconEmoji = "🎯",
                unlocked = "levels_10" in unlocked || stats.completedLevels.size >= 10,
            ),
            Achievement2048(
                id = "levels_50",
                title = "Halfway Legend",
                description = "Complete 50 levels in Challenge Mode.",
                iconEmoji = "🛡️",
                unlocked = "levels_50" in unlocked || stats.completedLevels.size >= 50,
            ),
            Achievement2048(
                id = "levels_100",
                title = "100-Level Immortal",
                description = "Conquer all 100 progressive levels.",
                iconEmoji = "🏅",
                unlocked = "levels_100" in unlocked || stats.completedLevels.size >= 100,
            ),
            Achievement2048(
                id = "daily_hero",
                title = "Daily Devotee",
                description = "Complete a Daily Challenge board.",
                iconEmoji = "📅",
                unlocked = "daily_hero" in unlocked || stats.completedDailyDates.isNotEmpty(),
            ),
        )
    }
}
