package com.example

import com.example.brickblast.engine.BrickLevelGenerator
import com.example.brickblast.engine.BrickPhysicsEngine
import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BRICK_GRID_ROWS
import com.example.brickblast.model.BallEntity
import com.example.brickblast.model.BrickDifficulty
import com.example.brickblast.model.BrickEntity
import com.example.brickblast.model.BrickGameMode
import com.example.brickblast.model.BrickKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BrickBlast500LevelsTest {

    @Test
    fun all500LevelsAreValidInBoundsNonOverlappingAndCoverAll13BrickTypes() {
        val seenKinds = mutableSetOf<BrickKind>()
        val signatures = mutableSetOf<String>()

        for (lvl in 1..500) {
            val spec = BrickLevelGenerator.generateLevel(lvl)
            assertEquals("Level number mismatch", lvl, spec.levelNumber)
            assertTrue("Level $lvl must have starter balls >= 10", spec.starterBalls >= 10)

            val targetCount = spec.initialBricks.count { it.isTargetBrick }
            assertTrue("Level $lvl must have >= 6 target bricks, had $targetCount", targetCount >= 6)

            // Verify every cell is in bounds and no two bricks overlap
            val occupied = HashSet<Pair<Int, Int>>()
            for (b in spec.initialBricks) {
                seenKinds.add(b.kind)
                assertTrue("Brick HP must be > 0 at level $lvl", b.hp > 0)
                for (dr in 0 until b.heightCells) {
                    for (dc in 0 until b.widthCells) {
                        val r = b.row + dr
                        val c = b.col + dc
                        assertTrue("Col out of bounds ($c) at lvl $lvl", c in 0 until BRICK_GRID_COLS)
                        assertTrue("Row out of bounds ($r) at lvl $lvl", r in 1 until BRICK_GRID_ROWS - 1)
                        assertTrue("Overlap detected at ($r,$c) in lvl $lvl", occupied.add(r to c))
                    }
                }
            }

            // Boss every 25th level
            if (lvl % 25 == 0) {
                assertTrue("Level $lvl must contain a BOSS brick", spec.initialBricks.any { it.kind == BrickKind.BOSS })
            }

            signatures.add(spec.initialBricks.joinToString("|") { "${it.col},${it.row},${it.kind.ordinal},${it.hp}" })
        }

        // All 13 brick kinds must appear across the 500 levels
        assertEquals("All 13 brick kinds should appear across 500 levels", BrickKind.entries.toSet(), seenKinds)
        // High layout uniqueness
        assertTrue("Expected >= 490 unique level configs across 500 levels, got ${signatures.size}", signatures.size >= 490)
    }

    @Test
    fun all10GameModesGeneratePlayableSpecs() {
        for (mode in BrickGameMode.entries) {
            val spec = BrickLevelGenerator.generateForMode(mode, BrickDifficulty.MODERATE, seed = 42L)
            assertTrue("Mode $mode must have initial bricks", spec.initialBricks.isNotEmpty())
            assertTrue("Mode $mode must have starter balls > 0", spec.starterBalls > 0)
        }
    }

    @Test
    fun physicsEngineDamagesBricksBouncesAndReturnsBallsWithoutGettingStuck() {
        val brick = BrickEntity(id = 1, col = 3, row = 4, hp = 3, maxHp = 3, kind = BrickKind.NORMAL)
        val trajectory = BrickPhysicsEngine.computeAimTrajectory(
            startX = 3.5f,
            startY = BrickPhysicsEngine.LAUNCH_Y,
            dirX = 0.05f,
            dirY = -1f,
            bricks = listOf(brick),
        )
        assertTrue("Trajectory should contain >= 2 points", trajectory.size >= 2)

        var balls = listOf(
            BallEntity(id = 1, x = 3.5f, y = 6.0f, vx = 0.2f, vy = -BrickPhysicsEngine.BASE_BALL_SPEED),
        )
        var bricks = listOf(brick)
        var totalDamage = 0
        var landedX: Float? = null

        // Simulate up to 240 frames (4 seconds)
        for (frame in 0 until 240) {
            val res = BrickPhysicsEngine.stepPhysics(
                balls = balls,
                bricks = bricks,
                pickups = emptyList(),
                dtSeconds = 0.016f,
                speedMultiplier = 1f,
                damagePerHit = 1,
                isFireBall = false,
                isMegaBall = false,
            )
            balls = res.balls
            bricks = res.bricks
            totalDamage += res.scoreDelta
            if (res.firstLandedX != null) landedX = res.firstLandedX
            for (b in balls) {
                assertTrue("Anti-stuck guard violated: vy too flat", abs(b.vy) >= 0.5f)
            }
            if (balls.isEmpty()) break
        }

        assertTrue("Ball must hit and damage the brick", totalDamage > 0)
        assertNotNull("Ball must return cleanly to bottom floor", landedX)
    }
}
