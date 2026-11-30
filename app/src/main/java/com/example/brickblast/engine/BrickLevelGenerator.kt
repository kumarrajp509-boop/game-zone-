package com.example.brickblast.engine

import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BrickDifficulty
import com.example.brickblast.model.BrickEntity
import com.example.brickblast.model.BrickGameMode
import com.example.brickblast.model.BrickKind
import com.example.brickblast.model.BrickLevelSpec
import com.example.brickblast.model.BrickPowerUp
import com.example.brickblast.model.BrickTier
import com.example.brickblast.model.PickupOrb
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic generator for ALL 500 unique Brick Blast levels plus Classic, Endless,
 * Time Attack, Survival, Challenge, Boss Battle, Daily Challenge, Tournament & Practice modes.
 */
object BrickLevelGenerator {

    fun generateLevel(levelNumber: Int): BrickLevelSpec {
        val lvl = levelNumber.coerceIn(1, 500)
        val diff = BrickDifficulty.forLevel(lvl)
        val tier = BrickTier.forLevel(lvl)
        val isBoss = lvl % 25 == 0
        val rng = Random(0x5B2C9A17L xor (lvl.toLong() * 2654435761L))

        val starterBalls = when (diff) {
            BrickDifficulty.EASY -> (10 + (lvl / 18)).coerceIn(10, 18)
            BrickDifficulty.MODERATE -> (16 + ((lvl - 150) / 14)).coerceIn(16, 30)
            BrickDifficulty.HARD -> (26 + ((lvl - 350) / 9)).coerceIn(26, 44)
        }

        val baseHp = when (diff) {
            BrickDifficulty.EASY -> (3 + (lvl / 9)).coerceIn(3, 20)
            BrickDifficulty.MODERATE -> (18 + ((lvl - 150) / 5)).coerceIn(18, 60)
            BrickDifficulty.HARD -> (48 + ((lvl - 350) / 2)).coerceIn(48, 130)
        }

        val bricks = mutableListOf<BrickEntity>()
        val pickups = mutableListOf<PickupOrb>()
        var nextId = 1

        if (isBoss) {
            // Epic Boss Fortress with 2x2 or 3x2 Boss Core + armored guards!
            val bossW = if (diff == BrickDifficulty.HARD) 3 else 2
            val bossCol = (BRICK_GRID_COLS - bossW) / 2
            val bossHp = baseHp * (if (diff == BrickDifficulty.HARD) 7 else 5)
            bricks.add(
                BrickEntity(
                    id = nextId++,
                    col = bossCol,
                    row = 1,
                    widthCells = bossW,
                    heightCells = 2,
                    hp = bossHp,
                    maxHp = bossHp,
                    kind = BrickKind.BOSS,
                ),
            )
            // Guard bricks around the boss
            for (r in 1..4) {
                for (c in 0 until BRICK_GRID_COLS) {
                    val insideBoss = r in 1..2 && c in bossCol until (bossCol + bossW)
                    if (insideBoss) continue
                    if (r == 4 && (c == 0 || c == BRICK_GRID_COLS - 1)) continue
                    if ((r + c + lvl) % 2 == 0 || r == 3) {
                        val kind = when {
                            r == 3 && (c == 1 || c == BRICK_GRID_COLS - 2) -> BrickKind.EXPLOSIVE
                            r == 4 && c == BRICK_GRID_COLS / 2 -> BrickKind.RAINBOW
                            r == 1 && (c == 0 || c == BRICK_GRID_COLS - 1) -> BrickKind.GOLDEN
                            r == 2 && (c == 1 || c == BRICK_GRID_COLS - 2) -> BrickKind.SHIELD
                            else -> BrickKind.HIGH_HEALTH
                        }
                        val hp = computeHpForKind(baseHp, kind, rng)
                        bricks.add(
                            BrickEntity(
                                id = nextId++,
                                col = c,
                                row = r,
                                hp = hp,
                                maxHp = hp,
                                kind = kind,
                                shieldHits = if (kind == BrickKind.SHIELD) 2 else 0,
                            ),
                        )
                    }
                }
            }
            pickups.add(PickupOrb(nextId++, 2, 5, bonusBalls = 3))
            pickups.add(PickupOrb(nextId++, BRICK_GRID_COLS - 3, 5, bonusBalls = 3, powerUp = BrickPowerUp.FIRE_BALL))
        } else {
            val patternIndex = (lvl - 1) % 12
            val maxRows = when (diff) {
                BrickDifficulty.EASY -> (3 + (lvl % 3)).coerceIn(3, 5)
                BrickDifficulty.MODERATE -> (5 + (lvl % 3)).coerceIn(5, 7)
                BrickDifficulty.HARD -> (6 + (lvl % 3)).coerceIn(6, 8)
            }

            val occupied = HashSet<Pair<Int, Int>>()
            for (r in 1..maxRows) {
                for (c in 0 until BRICK_GRID_COLS) {
                    if (!shouldPlaceInPattern(patternIndex, r, c, maxRows, lvl, rng)) continue
                    occupied.add(r to c)
                    val kind = chooseBrickKind(diff, r, c, lvl, rng)
                    val hp = computeHpForKind(baseHp, kind, rng)
                    bricks.add(
                        BrickEntity(
                            id = nextId++,
                            col = c,
                            row = r,
                            hp = hp,
                            maxHp = hp,
                            kind = kind,
                            frozenLayers = if (kind == BrickKind.FROZEN) 2 else 0,
                            shieldHits = if (kind == BrickKind.SHIELD) 2 else 0,
                            moveDir = if (c < BRICK_GRID_COLS / 2) 1 else -1,
                        ),
                    )
                }
            }

            // Guarantee at least 6 destructible target bricks per level
            if (bricks.count { it.isTargetBrick } < 6) {
                for (c in 1 until BRICK_GRID_COLS - 1) {
                    if ((2 to c) !in occupied) {
                        bricks.add(BrickEntity(nextId++, c, 2, hp = baseHp, maxHp = baseHp, kind = BrickKind.NORMAL))
                    }
                }
            }

            // Place 2-3 collectible extra-ball / booster orbs in open spaces
            val pickupCount = if (diff == BrickDifficulty.EASY) 3 else 2
            var placed = 0
            for (attempt in 0 until 24) {
                if (placed >= pickupCount) break
                val pr = rng.nextInt(2, (maxRows + 2).coerceAtMost(8))
                val pc = rng.nextInt(1, BRICK_GRID_COLS - 1)
                if ((pr to pc) !in occupied && pickups.none { it.row == pr && it.col == pc }) {
                    val bonusPower = if (placed == 0 && lvl % 3 == 0) {
                        BrickPowerUp.entries[lvl % BrickPowerUp.entries.size]
                    } else {
                        null
                    }
                    pickups.add(PickupOrb(nextId++, pc, pr, bonusBalls = if (diff == BrickDifficulty.EASY) 2 else 1, powerUp = bonusPower))
                    placed++
                }
            }
        }

        val targetScore = bricks.filter { it.isTargetBrick }.sumOf { it.maxHp * 12 }
        return BrickLevelSpec(
            levelNumber = lvl,
            mode = BrickGameMode.LEVEL,
            difficulty = diff,
            tier = tier,
            title = if (isBoss) "👑 Boss Level $lvl" else "Level $lvl • ${tier.title}",
            starterBalls = starterBalls,
            targetScore = targetScore.coerceAtLeast(300),
            shotLimit = null,
            timeLimitSeconds = null,
            isEndlessDescending = false,
            initialBricks = bricks,
            initialPickups = pickups,
        )
    }

    fun generateForMode(mode: BrickGameMode, difficulty: BrickDifficulty, seed: Long = System.nanoTime()): BrickLevelSpec {
        val rng = Random(seed)
        return when (mode) {
            BrickGameMode.LEVEL -> generateLevel(1)
            BrickGameMode.CLASSIC, BrickGameMode.ENDLESS, BrickGameMode.SURVIVAL -> {
                val baseHp = when (difficulty) {
                    BrickDifficulty.EASY -> 4
                    BrickDifficulty.MODERATE -> 10
                    BrickDifficulty.HARD -> 20
                }
                val initial = buildEndlessWave(row = 1, wave = 1, baseHp = baseHp, startId = 1, rng = rng) +
                    buildEndlessWave(row = 2, wave = 2, baseHp = baseHp, startId = 20, rng = rng)
                BrickLevelSpec(
                    levelNumber = -1,
                    mode = mode,
                    difficulty = difficulty,
                    tier = BrickTier.forLevel(difficulty.startLevel),
                    title = "${mode.emoji} ${mode.title}",
                    starterBalls = if (mode == BrickGameMode.SURVIVAL) 8 else 12,
                    targetScore = 2000,
                    isEndlessDescending = true,
                    initialBricks = initial,
                    initialPickups = listOf(PickupOrb(99, 3, 3, bonusBalls = 2)),
                )
            }
            BrickGameMode.TIME_ATTACK -> {
                val base = generateLevel(difficulty.startLevel + 15)
                base.copy(
                    levelNumber = -1,
                    mode = BrickGameMode.TIME_ATTACK,
                    title = "⏱️ Time Attack (90s)",
                    starterBalls = base.starterBalls + 8,
                    timeLimitSeconds = 90,
                    isEndlessDescending = true,
                )
            }
            BrickGameMode.CHALLENGE -> {
                val base = generateLevel(difficulty.startLevel + 32)
                base.copy(
                    levelNumber = -1,
                    mode = BrickGameMode.CHALLENGE,
                    title = "🧩 Limited Shot Challenge",
                    starterBalls = base.starterBalls + 6,
                    shotLimit = 10,
                )
            }
            BrickGameMode.BOSS_BATTLE -> {
                val bossLvl = when (difficulty) {
                    BrickDifficulty.EASY -> 50
                    BrickDifficulty.MODERATE -> 250
                    BrickDifficulty.HARD -> 475
                }
                generateLevel(bossLvl).copy(
                    levelNumber = -1,
                    mode = BrickGameMode.BOSS_BATTLE,
                    title = "👑 Boss Battle (${difficulty.shortLabel})",
                )
            }
            BrickGameMode.DAILY_CHALLENGE -> {
                val epochDay = System.currentTimeMillis() / 86_400_000L
                val dailyLvl = 151 + ((epochDay % 190).toInt().let { if (it < 0) -it else it })
                generateLevel(dailyLvl).copy(
                    levelNumber = 0,
                    mode = BrickGameMode.DAILY_CHALLENGE,
                    title = "📅 Daily Challenge",
                )
            }
            BrickGameMode.TOURNAMENT -> {
                val base = generateLevel(difficulty.startLevel + 40)
                base.copy(
                    levelNumber = -1,
                    mode = BrickGameMode.TOURNAMENT,
                    title = "🏆 Tournament Cup",
                    isEndlessDescending = true,
                )
            }
            BrickGameMode.PRACTICE -> {
                val base = generateLevel(difficulty.startLevel + 4)
                base.copy(
                    levelNumber = -1,
                    mode = BrickGameMode.PRACTICE,
                    title = "🧘 Practice Arena",
                    starterBalls = 24,
                )
            }
        }
    }

    /**
     * Builds a fresh descending row of numbered/special bricks for Classic, Endless, Time Attack & Survival modes.
     */
    fun buildEndlessWave(
        row: Int,
        wave: Int,
        baseHp: Int,
        startId: Int,
        rng: Random,
    ): List<BrickEntity> {
        val list = mutableListOf<BrickEntity>()
        var id = startId
        val scaledHp = (baseHp + wave * 3).coerceAtLeast(2)
        for (c in 0 until BRICK_GRID_COLS) {
            if (rng.nextFloat() < 0.68f) {
                val kind = when (rng.nextInt(24)) {
                    0 -> BrickKind.EXPLOSIVE
                    1 -> BrickKind.RAINBOW
                    2 -> BrickKind.GOLDEN
                    3 -> BrickKind.MYSTERY
                    4 -> BrickKind.BONUS
                    5 -> BrickKind.MULTIPLIER
                    6 -> if (wave >= 3) BrickKind.FROZEN else BrickKind.NORMAL
                    7 -> if (wave >= 4) BrickKind.SHIELD else BrickKind.NORMAL
                    else -> BrickKind.NORMAL
                }
                val hp = computeHpForKind(scaledHp, kind, rng)
                list.add(
                    BrickEntity(
                        id = id++,
                        col = c,
                        row = row,
                        hp = hp,
                        maxHp = hp,
                        kind = kind,
                        frozenLayers = if (kind == BrickKind.FROZEN) 2 else 0,
                        shieldHits = if (kind == BrickKind.SHIELD) 1 else 0,
                    ),
                )
            }
        }
        if (list.isEmpty()) {
            list.add(BrickEntity(id++, rng.nextInt(BRICK_GRID_COLS), row, hp = scaledHp, maxHp = scaledHp, kind = BrickKind.NORMAL))
        }
        return list
    }

    private fun shouldPlaceInPattern(
        pattern: Int,
        r: Int,
        c: Int,
        maxRows: Int,
        lvl: Int,
        rng: Random,
    ): Boolean {
        val center = (BRICK_GRID_COLS - 1) / 2f
        val distC = abs(c - center)
        return when (pattern) {
            0 -> true // Full Fortress Wall
            1 -> (r + c) % 2 == 0 // Checkerboard
            2 -> distC <= (r + 0.6f) // Pyramid
            3 -> distC >= (maxRows - r) * 0.55f // Inverted V-Chevron
            4 -> c <= 2 || c >= BRICK_GRID_COLS - 3 // Twin Towers
            5 -> abs(r - (maxRows / 2f + 0.5f)) + distC <= 3.6f // Diamond Core
            6 -> r == 1 || r == maxRows || c == 0 || c == BRICK_GRID_COLS - 1 || (r == (maxRows + 1) / 2 && c in 2..5) // Hollow Vault
            7 -> c != (r + lvl) % BRICK_GRID_COLS && c != (BRICK_GRID_COLS - 1 - ((r + lvl) % BRICK_GRID_COLS)) // Diagonal Slashes
            8 -> (r % 2 == 1) || (c == 0 || c == BRICK_GRID_COLS - 1 || c == 3 || c == 4) // Ladder
            9 -> distC <= 1.6f || r == 1 || r == 2 // T-Fortress
            10 -> (c + r * 2 + lvl) % 3 != 0 // Staggered Pillars
            else -> rng.nextFloat() < 0.74f // Deterministic Organic Formation
        }
    }

    private fun chooseBrickKind(
        diff: BrickDifficulty,
        r: Int,
        c: Int,
        lvl: Int,
        rng: Random,
    ): BrickKind {
        val roll = rng.nextInt(100)
        return when (diff) {
            BrickDifficulty.EASY -> when {
                roll < 5 -> BrickKind.EXPLOSIVE
                roll < 9 -> BrickKind.BONUS
                roll < 13 -> BrickKind.GOLDEN
                roll < 16 -> BrickKind.MYSTERY
                roll < 19 -> BrickKind.RAINBOW
                roll < 22 && lvl > 30 -> BrickKind.MULTIPLIER
                else -> BrickKind.NORMAL
            }
            BrickDifficulty.MODERATE -> when {
                roll < 6 -> BrickKind.EXPLOSIVE
                roll < 10 -> BrickKind.RAINBOW
                roll < 15 -> BrickKind.FROZEN
                roll < 20 -> BrickKind.MOVING
                roll < 24 -> BrickKind.SHIELD
                roll < 28 -> BrickKind.HIGH_HEALTH
                roll < 32 -> BrickKind.MYSTERY
                roll < 36 -> BrickKind.BONUS
                roll < 39 -> BrickKind.MULTIPLIER
                roll < 43 -> BrickKind.GOLDEN
                roll < 46 && r in 2..4 && (c == 1 || c == BRICK_GRID_COLS - 2) -> BrickKind.STEEL
                else -> BrickKind.NORMAL
            }
            BrickDifficulty.HARD -> when {
                roll < 7 -> BrickKind.EXPLOSIVE
                roll < 11 -> BrickKind.RAINBOW
                roll < 18 -> BrickKind.HIGH_HEALTH
                roll < 24 -> BrickKind.FROZEN
                roll < 30 -> BrickKind.SHIELD
                roll < 36 -> BrickKind.MOVING
                roll < 40 -> BrickKind.MYSTERY
                roll < 44 -> BrickKind.GOLDEN
                roll < 47 -> BrickKind.MULTIPLIER
                roll < 50 -> BrickKind.BONUS
                roll < 56 && r in 2..5 && (c == 1 || c == BRICK_GRID_COLS - 2) -> BrickKind.STEEL
                else -> BrickKind.NORMAL
            }
        }
    }

    private fun computeHpForKind(baseHp: Int, kind: BrickKind, rng: Random): Int {
        val jitter = rng.nextInt(-2, 4)
        return when (kind) {
            BrickKind.STEEL -> 999
            BrickKind.HIGH_HEALTH -> ((baseHp * 2.2f).toInt() + jitter).coerceAtLeast(4)
            BrickKind.GOLDEN -> ((baseHp * 1.4f).toInt() + jitter).coerceAtLeast(3)
            BrickKind.BONUS, BrickKind.MYSTERY -> (baseHp * 0.7f).toInt().coerceAtLeast(2)
            else -> (baseHp + jitter).coerceAtLeast(2)
        }
    }
}
