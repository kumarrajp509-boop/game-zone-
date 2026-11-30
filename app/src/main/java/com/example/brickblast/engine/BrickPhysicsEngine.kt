package com.example.brickblast.engine

import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BRICK_GRID_ROWS
import com.example.brickblast.model.BallEntity
import com.example.brickblast.model.BrickEntity
import com.example.brickblast.model.BrickKind
import com.example.brickblast.model.BrickPowerUp
import com.example.brickblast.model.LaserFx
import com.example.brickblast.model.ParticleFx
import com.example.brickblast.model.PickupOrb
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class PhysicsStepResult(
    val balls: List<BallEntity>,
    val bricks: List<BrickEntity>,
    val pickups: List<PickupOrb>,
    val newParticles: List<ParticleFx>,
    val newLasers: List<LaserFx>,
    val firstLandedX: Float?,
    val scoreDelta: Int,
    val coinsDelta: Int,
    val bonusBallsCollected: Int,
    val bricksBrokenCount: Int,
    val bossesBrokenCount: Int,
    val grantedPowerUp: BrickPowerUp?,
    val triggeredScreenShake: Boolean,
    val hitSoundTriggered: Boolean,
    val explosionSoundTriggered: Boolean,
)

/**
 * Pure, deterministic, sub-stepped Continuous Collision Detection (CCD) 60 FPS brick-breaker physics engine.
 * Guarantees accurate wall/brick bouncing, anti-stuck horizontal escape, and all 13 brick behaviors.
 */
object BrickPhysicsEngine {

    const val LAUNCH_Y = BRICK_GRID_ROWS - 0.32f
    const val BASE_BALL_SPEED = 11.8f // grid units per second

    /**
     * Computes a crisp dotted aim trajectory preview with 1 wall or brick reflection!
     */
    fun computeAimTrajectory(
        startX: Float,
        startY: Float,
        dirX: Float,
        dirY: Float,
        bricks: List<BrickEntity>,
        maxLength: Float = 11.5f,
    ): List<Pair<Float, Float>> {
        val mag = hypot(dirX, dirY).coerceAtLeast(0.001f)
        var vx = dirX / mag
        var vy = dirY / mag
        if (vy > -0.18f) {
            vy = -0.18f
            val n = hypot(vx, vy)
            vx /= n; vy /= n
        }

        val pts = mutableListOf(startX to startY)
        var x = startX
        var y = startY
        var bounced = false
        val step = 0.08f
        var traveled = 0f
        val r = 0.16f

        while (traveled < maxLength) {
            x += vx * step
            y += vy * step
            traveled += step

            // Wall check
            if (x <= r) {
                x = r
                pts.add(x to y)
                if (bounced) break
                vx = abs(vx)
                bounced = true
                continue
            } else if (x >= BRICK_GRID_COLS - r) {
                x = BRICK_GRID_COLS - r
                pts.add(x to y)
                if (bounced) break
                vx = -abs(vx)
                bounced = true
                continue
            }
            if (y <= r) {
                y = r
                pts.add(x to y)
                if (bounced) break
                vy = abs(vy)
                bounced = true
                continue
            }

            // Brick collision check
            val hitBrick = bricks.firstOrNull { b ->
                val left = b.col + 0.05f
                val right = b.col + b.widthCells - 0.05f
                val top = b.row + 0.05f
                val bottom = b.row + b.heightCells - 0.05f
                val cx = x.coerceIn(left, right)
                val cy = y.coerceIn(top, bottom)
                hypot(x - cx, y - cy) <= r
            }
            if (hitBrick != null) {
                pts.add(x to y)
                if (bounced) break
                val left = hitBrick.col + 0.05f
                val right = hitBrick.col + hitBrick.widthCells - 0.05f
                val top = hitBrick.row + 0.05f
                val bottom = hitBrick.row + hitBrick.heightCells - 0.05f
                val cx = x.coerceIn(left, right)
                val cy = y.coerceIn(top, bottom)
                if (abs(x - cx) > abs(y - cy)) vx = -vx else vy = -vy
                bounced = true
            }
        }
        pts.add(x to y)
        return pts
    }

    /**
     * Advances all active balls by [dtSeconds] with sub-stepped collision detection so balls never tunnel or get stuck.
     */
    fun stepPhysics(
        balls: List<BallEntity>,
        bricks: List<BrickEntity>,
        pickups: List<PickupOrb>,
        dtSeconds: Float,
        speedMultiplier: Float,
        damagePerHit: Int,
        isFireBall: Boolean,
        isMegaBall: Boolean,
        rng: Random = Random.Default,
    ): PhysicsStepResult {
        val activeBricks = bricks.map {
            if (it.hitFlash > 0f) it.copy(hitFlash = (it.hitFlash - dtSeconds * 5f).coerceAtLeast(0f)) else it
        }.toMutableList()
        val activePickups = pickups.toMutableList()
        val nextBalls = mutableListOf<BallEntity>()
        val particles = mutableListOf<ParticleFx>()
        val lasers = mutableListOf<LaserFx>()

        var firstLandedX: Float? = null
        var scoreDelta = 0
        var coinsDelta = 0
        var bonusBallsCollected = 0
        var bricksBroken = 0
        var bossesBroken = 0
        var grantedPowerUp: BrickPowerUp? = null
        var screenShake = false
        var hitSound = false
        var boomSound = false

        val subSteps = (3 * speedMultiplier).toInt().coerceIn(3, 8)
        val subDt = (dtSeconds * speedMultiplier) / subSteps

        fun applyDamageToBrickAtIndex(idx: Int, dmg: Int, piercing: Boolean) {
            if (idx !in activeBricks.indices) return
            val b = activeBricks[idx]
            if (b.isIndestructible && !piercing) {
                activeBricks[idx] = b.copy(hitFlash = 1f)
                return
            }
            if (b.shieldHits > 0 && !piercing) {
                activeBricks[idx] = b.copy(shieldHits = b.shieldHits - 1, hitFlash = 1f)
                scoreDelta += 15
                return
            }
            if (b.frozenLayers > 0) {
                val melt = if (isFireBall || piercing) b.frozenLayers else 1
                activeBricks[idx] = b.copy(frozenLayers = (b.frozenLayers - melt).coerceAtLeast(0), hitFlash = 1f)
                scoreDelta += 20
                return
            }

            val actualDmg = if (b.kind == BrickKind.FROZEN && isFireBall) dmg * 2 else dmg
            val newHp = b.hp - actualDmg
            scoreDelta += actualDmg * 12
            if (newHp > 0) {
                activeBricks[idx] = b.copy(hp = newHp, hitFlash = 1f)
                return
            }

            // Brick destroyed!
            activeBricks.removeAt(idx)
            bricksBroken++
            if (b.kind == BrickKind.BOSS) bossesBroken++

            val bx = b.col + b.widthCells * 0.5f
            val by = b.row + b.heightCells * 0.5f
            val burstCol = colorHexForBrick(b)
            repeat(if (b.kind == BrickKind.BOSS) 16 else 7) {
                val ang = rng.nextFloat() * (Math.PI.toFloat() * 2f)
                val spd = 1.6f + rng.nextFloat() * 3.8f
                particles.add(ParticleFx(bx, by, cos(ang) * spd, sin(ang) * spd, burstCol, 1f, 0.13f))
            }

            // Unique behavior per BrickKind!
            when (b.kind) {
                BrickKind.EXPLOSIVE -> {
                    screenShake = true
                    boomSound = true
                    // 3x3 Area blast!
                    val neighbors = activeBricks.indices.filter { j ->
                        val nb = activeBricks[j]
                        abs(nb.col - b.col) <= 1 && abs(nb.row - b.row) <= 1
                    }.reversed()
                    for (j in neighbors) applyDamageToBrickAtIndex(j, (b.maxHp / 2).coerceAtLeast(8), piercing = true)
                }
                BrickKind.RAINBOW -> {
                    screenShake = true
                    boomSound = true
                    lasers.add(LaserFx(true, by, 0xFFE040FB))
                    lasers.add(LaserFx(false, bx, 0xFF00E5FF))
                    val cross = activeBricks.indices.filter { j ->
                        val nb = activeBricks[j]
                        nb.row == b.row || nb.col == b.col
                    }.reversed()
                    for (j in cross) applyDamageToBrickAtIndex(j, (b.maxHp / 2).coerceAtLeast(6), piercing = true)
                }
                BrickKind.GOLDEN -> {
                    coinsDelta += 25
                    scoreDelta += 150
                }
                BrickKind.BONUS -> {
                    bonusBallsCollected += 3
                    scoreDelta += 150
                }
                BrickKind.MYSTERY -> {
                    coinsDelta += 15
                    grantedPowerUp = BrickPowerUp.entries[rng.nextInt(BrickPowerUp.entries.size)]
                }
                BrickKind.MULTIPLIER -> {
                    scoreDelta += 250
                    bonusBallsCollected += 1
                }
                BrickKind.BOSS -> {
                    screenShake = true
                    boomSound = true
                    coinsDelta += 80
                    scoreDelta += 1000
                }
                else -> Unit
            }
        }

        for (ball in balls) {
            var x = ball.x
            var y = ball.y
            var vx = ball.vx
            var vy = ball.vy
            val r = if (isMegaBall) 0.23f else ball.radius
            var landed = false

            for (s in 0 until subSteps) {
                x += vx * subDt
                y += vy * subDt

                // 1. Left / Right / Top Wall reflections
                if (x < r) {
                    x = r
                    vx = abs(vx)
                } else if (x > BRICK_GRID_COLS - r) {
                    x = BRICK_GRID_COLS - r
                    vx = -abs(vx)
                }
                if (y < r) {
                    y = r
                    vy = abs(vy)
                }

                // 2. Bottom Floor Return
                if (y >= LAUNCH_Y) {
                    if (firstLandedX == null) {
                        firstLandedX = x.coerceIn(0.6f, BRICK_GRID_COLS - 0.6f)
                    }
                    landed = true
                    break
                }

                // 3. Pickup Orbs collection (+1 / +2 balls / power-ups)
                val pIter = activePickups.iterator()
                while (pIter.hasNext()) {
                    val orb = pIter.next()
                    val ox = orb.col + 0.5f
                    val oy = orb.row + 0.5f
                    if (hypot(x - ox, y - oy) <= r + 0.30f) {
                        bonusBallsCollected += orb.bonusBalls
                        if (orb.powerUp != null) grantedPowerUp = orb.powerUp
                        scoreDelta += 50
                        particles.add(ParticleFx(ox, oy, 0f, -2f, 0xFF10D978, 1f, 0.16f))
                        pIter.remove()
                    }
                }

                // 4. Brick Circle-vs-AABB collision
                var hitIdx = -1
                var hitCx = 0f
                var hitCy = 0f
                var hitDist = Float.MAX_VALUE

                for (i in activeBricks.indices) {
                    val b = activeBricks[i]
                    val left = b.col + 0.04f
                    val right = b.col + b.widthCells - 0.04f
                    val top = b.row + 0.04f
                    val bottom = b.row + b.heightCells - 0.04f
                    val cx = x.coerceIn(left, right)
                    val cy = y.coerceIn(top, bottom)
                    val d = hypot(x - cx, y - cy)
                    if (d <= r && d < hitDist) {
                        hitDist = d
                        hitIdx = i
                        hitCx = cx
                        hitCy = cy
                    }
                }

                if (hitIdx >= 0) {
                    hitSound = true
                    val dx = x - hitCx
                    val dy = y - hitCy
                    if (abs(dx) > abs(dy)) {
                        vx = if (dx >= 0f) abs(vx) else -abs(vx)
                        x += if (dx >= 0f) (r - hitDist + 0.01f) else -(r - hitDist + 0.01f)
                    } else {
                        vy = if (dy >= 0f) abs(vy) else -abs(vy)
                        y += if (dy >= 0f) (r - hitDist + 0.01f) else -(r - hitDist + 0.01f)
                    }

                    // Anti-stuck guarantee: ensure minimum vertical component so balls NEVER loop horizontally!
                    val spd = hypot(vx, vy).coerceAtLeast(BASE_BALL_SPEED)
                    if (abs(vy) < spd * 0.16f) {
                        vy = if (vy >= 0f) spd * 0.19f else -spd * 0.19f
                        val renorm = hypot(vx, vy)
                        vx = (vx / renorm) * spd
                        vy = (vy / renorm) * spd
                    }

                    val targetBrick = activeBricks[hitIdx]
                    applyDamageToBrickAtIndex(hitIdx, damagePerHit, piercing = isMegaBall)

                    // Fire Ball splash damages adjacent bricks slightly!
                    if (isFireBall) {
                        val splashIndices = activeBricks.indices.filter { j ->
                            val nb = activeBricks[j]
                            abs(nb.col - targetBrick.col) <= 1 && abs(nb.row - targetBrick.row) <= 1 && nb.id != targetBrick.id
                        }.reversed()
                        for (j in splashIndices.take(2)) {
                            applyDamageToBrickAtIndex(j, 1, piercing = false)
                        }
                    }
                }
            }

            if (!landed) {
                val nextTrail = (ball.trail + (x to y)).takeLast(6)
                nextBalls.add(ball.copy(x = x, y = y, vx = vx, vy = vy, radius = r, trail = nextTrail))
            }
        }

        return PhysicsStepResult(
            balls = nextBalls,
            bricks = activeBricks,
            pickups = activePickups,
            newParticles = particles,
            newLasers = lasers,
            firstLandedX = firstLandedX,
            scoreDelta = scoreDelta,
            coinsDelta = coinsDelta,
            bonusBallsCollected = bonusBallsCollected,
            bricksBrokenCount = bricksBroken,
            bossesBrokenCount = bossesBroken,
            grantedPowerUp = grantedPowerUp,
            triggeredScreenShake = screenShake,
            hitSoundTriggered = hitSound,
            explosionSoundTriggered = boomSound,
        )
    }

    /**
     * Advances Moving Bricks sideways and descends rows by 1 cell after a turn ends.
     * Returns (updatedBricks, updatedPickups, reachedDangerLine).
     */
    fun advanceEndOfTurn(
        bricks: List<BrickEntity>,
        pickups: List<PickupOrb>,
        descendRows: Boolean,
    ): Triple<List<BrickEntity>, List<PickupOrb>, Boolean> {
        val occupied = HashSet<Pair<Int, Int>>()
        bricks.forEach { b ->
            for (dr in 0 until b.heightCells) {
                for (dc in 0 until b.widthCells) occupied.add((b.row + dr) to (b.col + dc))
            }
        }

        // Slide MOVING bricks horizontally into adjacent empty cells
        val movedBricks = bricks.map { b ->
            if (b.kind != BrickKind.MOVING) {
                b
            } else {
                val targetCol = b.col + b.moveDir
                val canSlide = targetCol in 0 until BRICK_GRID_COLS && (b.row to targetCol) !in occupied
                if (canSlide) {
                    occupied.remove(b.row to b.col)
                    occupied.add(b.row to targetCol)
                    b.copy(col = targetCol)
                } else {
                    val revDir = -b.moveDir
                    val revCol = b.col + revDir
                    if (revCol in 0 until BRICK_GRID_COLS && (b.row to revCol) !in occupied) {
                        occupied.remove(b.row to b.col)
                        occupied.add(b.row to revCol)
                        b.copy(col = revCol, moveDir = revDir)
                    } else {
                        b.copy(moveDir = revDir)
                    }
                }
            }
        }

        val finalBricks = if (descendRows) movedBricks.map { it.copy(row = it.row + 1) } else movedBricks
        val finalPickups = if (descendRows) {
            pickups.map { it.copy(row = it.row + 1) }.filter { it.row < BRICK_GRID_ROWS - 1 }
        } else {
            pickups
        }

        val dangerReached = finalBricks.any { it.isTargetBrick && (it.row + it.heightCells) >= BRICK_GRID_ROWS - 1 }
        return Triple(finalBricks, finalPickups, dangerReached)
    }

    fun colorHexForBrick(b: BrickEntity): Long = when (b.kind) {
        BrickKind.EXPLOSIVE -> 0xFFFF3B5C
        BrickKind.RAINBOW -> 0xFFE040FB
        BrickKind.FROZEN -> 0xFF38BDF8
        BrickKind.MOVING -> 0xFF2DD4BF
        BrickKind.STEEL -> 0xFF64748B
        BrickKind.MYSTERY -> 0xFFA855F7
        BrickKind.BONUS -> 0xFF10D978
        BrickKind.MULTIPLIER -> 0xFFF472B6
        BrickKind.SHIELD -> 0xFF60A5FA
        BrickKind.GOLDEN -> 0xFFFFD54F
        BrickKind.BOSS -> 0xFFFF2E63
        BrickKind.HIGH_HEALTH -> 0xFFC048FF
        BrickKind.NORMAL -> when {
            b.hp <= 8 -> 0xFF00E5FF
            b.hp <= 20 -> 0xFF10D978
            b.hp <= 40 -> 0xFFFFD54F
            b.hp <= 75 -> 0xFFFF7A59
            b.hp <= 120 -> 0xFFE040FB
            else -> 0xFFFF3B5C
        }
    }
}
