package com.example.brickblast

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.brickblast.audio.BrickSoundEngine
import com.example.brickblast.data.BrickLocalStorage
import com.example.brickblast.engine.BrickLevelGenerator
import com.example.brickblast.engine.BrickPhysicsEngine
import com.example.brickblast.model.BRICK_GRID_COLS
import com.example.brickblast.model.BRICK_GRID_ROWS
import com.example.brickblast.model.BallEntity
import com.example.brickblast.model.BrickAchievement
import com.example.brickblast.model.BrickArenaTheme
import com.example.brickblast.model.BrickBallSkin
import com.example.brickblast.model.BrickDifficulty
import com.example.brickblast.model.BrickEntity
import com.example.brickblast.model.BrickGameMode
import com.example.brickblast.model.BrickLevelRecord
import com.example.brickblast.model.BrickLevelSpec
import com.example.brickblast.model.BrickPowerUp
import com.example.brickblast.model.BrickProfile
import com.example.brickblast.model.BrickRunEntry
import com.example.brickblast.model.BrickSettings
import com.example.brickblast.model.LaserFx
import com.example.brickblast.model.ParticleFx
import com.example.brickblast.model.PickupOrb
import com.example.performance.PerformanceConfigHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class BrickSessionState(
    val spec: BrickLevelSpec,
    val bricks: List<BrickEntity>,
    val balls: List<BallEntity> = emptyList(),
    val pickups: List<PickupOrb> = emptyList(),
    val particles: List<ParticleFx> = emptyList(),
    val lasers: List<LaserFx> = emptyList(),
    val launcherX: Float = BRICK_GRID_COLS / 2f,
    val nextLauncherX: Float? = null,
    val ballCount: Int = 10,
    val pendingBallsToAdd: Int = 0,
    val ballsQueuedToSpawn: Int = 0,
    val spawnDirX: Float = 0f,
    val spawnDirY: Float = -1f,
    val isAiming: Boolean = false,
    val aimDirX: Float = 0f,
    val aimDirY: Float = -1f,
    val aimTrajectory: List<Pair<Float, Float>> = emptyList(),
    val isShooting: Boolean = false,
    val fastForwardMultiplier: Float = 1f,
    val fireBallActive: Boolean = false,
    val megaBallActive: Boolean = false,
    val slowMotionActive: Boolean = false,
    val doubleDamageActive: Boolean = false,
    val extraLifeArmed: Boolean = false,
    val score: Int = 0,
    val coinsEarned: Int = 0,
    val bricksDestroyed: Int = 0,
    val bossesDestroyed: Int = 0,
    val totalBallsUsed: Int = 0,
    val shotsTaken: Int = 0,
    val waveNumber: Int = 1,
    val timeLeftSeconds: Int? = null,
    val comboCount: Int = 0,
    val screenShake: Float = 0f,
    val isPaused: Boolean = false,
    val isVictory: Boolean = false,
    val isGameOver: Boolean = false,
    val starsEarned: Int = 0,
    val failReason: String? = null,
    val bannerMessage: String? = null,
) {
    val remainingTargetBricks: Int get() = bricks.count { it.isTargetBrick }
    val initialTargetCount: Int get() = spec.initialBricks.count { it.isTargetBrick }.coerceAtLeast(1)
    val clearProgress: Float
        get() = if (spec.isEndlessDescending) {
            (score.toFloat() / spec.targetScore.coerceAtLeast(1)).coerceIn(0f, 1f)
        } else {
            (1f - remainingTargetBricks.toFloat() / initialTargetCount.toFloat()).coerceIn(0f, 1f)
        }
}

data class BrickBlastUiState(
    val profile: BrickProfile = BrickProfile(),
    val settings: BrickSettings = BrickSettings(),
    val selectedDifficulty: BrickDifficulty = BrickDifficulty.EASY,
    val achievements: List<BrickAchievement> = emptyList(),
    val activeSession: BrickSessionState? = null,
    val toastMessage: String? = null,
) {
    val canClaimDailyReward: Boolean
        get() {
            val today = System.currentTimeMillis() / 86_400_000L
            return profile.lastDailyClaimEpochDay != today
        }
}

class BrickBlastViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = BrickLocalStorage(application)
    val soundEngine = BrickSoundEngine(application)

    private val _uiState = MutableStateFlow(BrickBlastUiState())
    val uiState: StateFlow<BrickBlastUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var nextDynamicId = 10_000
    private var spawnAccumulatorSec = 0f
    private var timerAccumulatorSec = 0f
    private var bannerClearSec = 0f

    init {
        viewModelScope.launch {
            val (profile, settings) = withContext(Dispatchers.IO) { storage.load() }
            soundEngine.soundEnabled = settings.soundEnabled
            soundEngine.vibrationEnabled = settings.vibrationEnabled
            _uiState.update {
                it.copy(
                    profile = profile,
                    settings = settings,
                    selectedDifficulty = BrickDifficulty.forLevel(profile.highestUnlockedLevel),
                    achievements = BrickLocalStorage.computeAchievements(profile),
                )
            }
        }
    }

    private fun saveAsync(profile: BrickProfile, settings: BrickSettings) {
        viewModelScope.launch(Dispatchers.IO) {
            storage.save(profile, settings)
        }
    }

    fun selectDifficulty(diff: BrickDifficulty) {
        soundEngine.playTap()
        _uiState.update { it.copy(selectedDifficulty = diff) }
    }

    fun startLevel(levelNumber: Int) {
        val lvl = levelNumber.coerceIn(1, 500)
        soundEngine.playTap()
        launchSpec(BrickLevelGenerator.generateLevel(lvl))
    }

    fun continueHighestLevel() {
        startLevel(_uiState.value.profile.highestUnlockedLevel)
    }

    fun startMode(mode: BrickGameMode, difficulty: BrickDifficulty = _uiState.value.selectedDifficulty) {
        soundEngine.playTap()
        if (mode == BrickGameMode.LEVEL) {
            continueHighestLevel()
            return
        }
        launchSpec(BrickLevelGenerator.generateForMode(mode, difficulty))
    }

    private fun launchSpec(spec: BrickLevelSpec) {
        gameLoopJob?.cancel()
        spawnAccumulatorSec = 0f
        timerAccumulatorSec = 0f
        bannerClearSec = 0f
        nextDynamicId = 10_000

        val session = BrickSessionState(
            spec = spec,
            bricks = spec.initialBricks,
            pickups = spec.initialPickups,
            launcherX = BRICK_GRID_COLS / 2f,
            ballCount = spec.starterBalls,
            timeLeftSeconds = spec.timeLimitSeconds,
            extraLifeArmed = spec.mode == BrickGameMode.PRACTICE,
        )
        _uiState.update { it.copy(activeSession = session, toastMessage = null) }
        if (spec.timeLimitSeconds != null) {
            ensureGameLoopRunning()
        }
    }

    private fun needsActiveTick(s: BrickSessionState): Boolean =
        !s.isPaused && !s.isVictory && !s.isGameOver && (
            s.isShooting ||
                s.particles.isNotEmpty() ||
                s.lasers.isNotEmpty() ||
                s.screenShake > 0f ||
                s.timeLeftSeconds != null ||
                s.bannerMessage != null ||
                s.bricks.any { it.hitFlash > 0f }
            )

    private fun ensureGameLoopRunning() {
        if (gameLoopJob?.isActive == true) return
        gameLoopJob = viewModelScope.launch {
            var lastTimeNs = System.nanoTime()
            while (isActive) {
                val perf = PerformanceConfigHolder.current
                delay(perf.targetFrameDelayMs)
                val nowNs = System.nanoTime()
                val rawDt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.004f, 0.045f)
                lastTimeNs = nowNs

                val current = _uiState.value.activeSession ?: break
                if (!needsActiveTick(current)) break

                tickSession(rawDt)
            }
        }
    }

    fun pauseOnBackground() {
        gameLoopJob?.cancel()
        _uiState.update { st ->
            val s = st.activeSession ?: return@update st
            if (s.isVictory || s.isGameOver) st else st.copy(activeSession = s.copy(isPaused = true))
        }
    }

    private fun tickSession(dt: Float) {
        val current = _uiState.value.activeSession ?: return
        var session = current

        // Clear floating banner message after 2.4s
        if (session.bannerMessage != null) {
            bannerClearSec += dt
            if (bannerClearSec >= 2.4f) {
                bannerClearSec = 0f
                session = session.copy(bannerMessage = null)
            }
        }

        // Countdown timer for Time Attack
        if (session.timeLeftSeconds != null) {
            timerAccumulatorSec += dt
            if (timerAccumulatorSec >= 1f) {
                timerAccumulatorSec -= 1f
                val nextSec = (session.timeLeftSeconds - 1).coerceAtLeast(0)
                session = session.copy(timeLeftSeconds = nextSec)
                if (nextSec == 0) {
                    finishSession(session, victory = session.score >= 1000, failReason = "Time's Up!")
                    return
                }
            }
        }

        // Decay particles, lasers, and screen shake even between shots
        val decayedParticles = session.particles.mapNotNull { p ->
            val nl = p.life - dt * 2.2f
            if (nl <= 0f) null else p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, life = nl)
        }
        val decayedLasers = session.lasers.mapNotNull { l ->
            val nl = l.life - dt * 3.0f
            if (nl <= 0f) null else l.copy(life = nl)
        }
        val decayedShake = (session.screenShake - dt * 4.5f).coerceAtLeast(0f)

        if (!session.isShooting) {
            val bricksDecayed = session.bricks.map { b ->
                if (b.hitFlash > 0f) b.copy(hitFlash = (b.hitFlash - dt * 5f).coerceAtLeast(0f)) else b
            }
            if (decayedParticles.size != session.particles.size ||
                decayedLasers.size != session.lasers.size ||
                decayedShake != session.screenShake ||
                bricksDecayed != session.bricks ||
                session != current
            ) {
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            bricks = bricksDecayed,
                            particles = decayedParticles,
                            lasers = decayedLasers,
                            screenShake = decayedShake,
                        ),
                    )
                }
            }
            return
        }

        // Effective speed multiplier (Fast-forward vs Slow Motion)
        val effectiveSpeed = when {
            session.slowMotionActive -> 0.55f
            else -> session.fastForwardMultiplier
        }

        // 1. Spawn queued balls smoothly along shot direction
        var balls = session.balls
        var queued = session.ballsQueuedToSpawn
        var totalUsed = session.totalBallsUsed
        if (queued > 0) {
            val spawnInterval = (0.058f / effectiveSpeed).coerceIn(0.018f, 0.11f)
            spawnAccumulatorSec += dt
            while (queued > 0 && spawnAccumulatorSec >= spawnInterval) {
                spawnAccumulatorSec -= spawnInterval
                val speed = BrickPhysicsEngine.BASE_BALL_SPEED
                balls = balls + BallEntity(
                    id = nextDynamicId++,
                    x = session.launcherX,
                    y = BrickPhysicsEngine.LAUNCH_Y - 0.05f,
                    vx = session.spawnDirX * speed,
                    vy = session.spawnDirY * speed,
                    radius = if (session.megaBallActive) 0.23f else 0.16f,
                )
                queued--
                totalUsed++
            }
        }

        // 2. Step physics
        val damage = computeDamagePerHit(session)
        val step = BrickPhysicsEngine.stepPhysics(
            balls = balls,
            bricks = session.bricks,
            pickups = session.pickups,
            dtSeconds = dt,
            speedMultiplier = effectiveSpeed,
            damagePerHit = damage,
            isFireBall = session.fireBallActive,
            isMegaBall = session.megaBallActive,
        )

        if (step.explosionSoundTriggered) {
            soundEngine.playExplosion()
        } else if (step.bricksBrokenCount > 0) {
            soundEngine.playBrickBreak()
        } else if (step.hitSoundTriggered) {
            soundEngine.playBounce(session.comboCount)
        }
        if (step.bonusBallsCollected > 0 || step.grantedPowerUp != null) {
            soundEngine.playPickup()
        }

        // Grant mystery/orb power-up to player's inventory immediately!
        if (step.grantedPowerUp != null) {
            grantPowerUpToProfile(step.grantedPowerUp)
        }

        val perf = PerformanceConfigHolder.current
        val combo = if (step.hitSoundTriggered || step.bricksBrokenCount > 0) {
            session.comboCount + step.bricksBrokenCount.coerceAtLeast(1)
        } else {
            session.comboCount
        }
        val comboBonus = if (step.bricksBrokenCount > 0 && combo >= 5) step.bricksBrokenCount * 15 else 0
        val nextLauncher = session.nextLauncherX ?: step.firstLandedX
        val maxParticles = perf.maxParticles
        val newParticles = if (maxParticles <= 0) emptyList() else (decayedParticles + step.newParticles).takeLast(maxParticles)
        val newLasers = (decayedLasers + step.newLasers).takeLast(14)
        val newShake = if (step.triggeredScreenShake && perf.enableScreenShake) 1f else decayedShake
        val banner = when {
            step.grantedPowerUp != null -> "🎁 Mystery Bonus: +1 ${step.grantedPowerUp.title}!"
            else -> session.bannerMessage
        }
        if (step.grantedPowerUp != null) bannerClearSec = 0f

        var updated = session.copy(
            bricks = step.bricks,
            balls = step.balls,
            pickups = step.pickups,
            particles = newParticles,
            lasers = newLasers,
            nextLauncherX = nextLauncher,
            pendingBallsToAdd = session.pendingBallsToAdd + step.bonusBallsCollected,
            ballsQueuedToSpawn = queued,
            score = session.score + step.scoreDelta + comboBonus,
            coinsEarned = session.coinsEarned + step.coinsDelta + (step.bricksBrokenCount * if (session.spec.mode == BrickGameMode.SURVIVAL) 2 else 1),
            bricksDestroyed = session.bricksDestroyed + step.bricksBrokenCount,
            bossesDestroyed = session.bossesDestroyed + step.bossesBrokenCount,
            totalBallsUsed = totalUsed,
            comboCount = combo,
            screenShake = newShake,
            bannerMessage = banner,
        )

        // Check mid-volley victory (for non-endless stages when all target bricks are destroyed)
        if (!updated.spec.isEndlessDescending && updated.bricks.none { it.isTargetBrick }) {
            finishSession(updated.copy(balls = emptyList(), ballsQueuedToSpawn = 0, isShooting = false), victory = true)
            return
        }

        // 3. Check end-of-volley (all balls returned to floor)
        if (updated.balls.isEmpty() && updated.ballsQueuedToSpawn == 0) {
            handleEndOfVolley(updated)
        } else {
            _uiState.update { it.copy(activeSession = updated) }
        }
    }

    private fun handleEndOfVolley(session: BrickSessionState) {
        val nextX = session.nextLauncherX ?: session.launcherX
        val nextBallCount = (session.ballCount + session.pendingBallsToAdd).coerceAtMost(99)

        // Tournament completes after 5 surviving waves with high score!
        val nextWave = session.waveNumber + 1
        if (session.spec.mode == BrickGameMode.TOURNAMENT && nextWave > 6 && session.bricks.count { it.isTargetBrick } <= 12) {
            finishSession(session.copy(isShooting = false, ballCount = nextBallCount), victory = true)
            return
        }

        // Advance Moving Bricks & descend rows
        val shouldDescend = session.spec.mode != BrickGameMode.PRACTICE
        val (movedBricks, movedPickups, dangerReached) = BrickPhysicsEngine.advanceEndOfTurn(
            bricks = session.bricks,
            pickups = session.pickups,
            descendRows = shouldDescend,
        )

        var bricksAfterTurn = movedBricks
        var pickupsAfterTurn = movedPickups
        var extraLifeArmed = session.extraLifeArmed
        var banner = session.bannerMessage
        var particles = session.particles
        var shake = session.screenShake

        // Spawn fresh top row in Classic, Endless, Time Attack, Survival & Tournament modes
        if (session.spec.isEndlessDescending) {
            val baseHp = when (session.spec.difficulty) {
                BrickDifficulty.EASY -> 4
                BrickDifficulty.MODERATE -> 10
                BrickDifficulty.HARD -> 20
            }
            val newWaveBricks = BrickLevelGenerator.buildEndlessWave(
                row = 1,
                wave = nextWave,
                baseHp = baseHp,
                startId = nextDynamicId,
                rng = Random.Default,
            )
            nextDynamicId += 25
            bricksAfterTurn = newWaveBricks + bricksAfterTurn
            // Add an extra ball pickup every wave
            val freeCol = (0 until BRICK_GRID_COLS).firstOrNull { c -> newWaveBricks.none { it.col == c } }
            if (freeCol != null) {
                pickupsAfterTurn = pickupsAfterTurn + PickupOrb(nextDynamicId++, freeCol, 1, bonusBalls = 1)
            }
        }

        // Extra Life automatic rescue when a brick reaches the bottom danger line!
        var actuallyDead = dangerReached
        if (dangerReached && extraLifeArmed && session.spec.mode != BrickGameMode.SURVIVAL) {
            extraLifeArmed = false
            actuallyDead = false
            soundEngine.playExplosion()
            shake = 1f
            banner = "❤️ Extra Life Activated! Bottom 2 rows cleared!"
            bannerClearSec = 0f
            val rescued = bricksAfterTurn.filter { (it.row + it.heightCells) < BRICK_GRID_ROWS - 2 }
            val blasted = bricksAfterTurn.filter { (it.row + it.heightCells) >= BRICK_GRID_ROWS - 2 }
            val fx = blasted.map { b ->
                ParticleFx(b.col + 0.5f, b.row + 0.5f, 0f, -2.5f, 0xFFFF3B5C, 1f, 0.16f)
            }
            bricksAfterTurn = rescued
            particles = (particles + fx).takeLast(70)
        }

        val ready = session.copy(
            bricks = bricksAfterTurn,
            pickups = pickupsAfterTurn,
            particles = particles,
            launcherX = nextX.coerceIn(0.6f, BRICK_GRID_COLS - 0.6f),
            nextLauncherX = null,
            ballCount = nextBallCount,
            pendingBallsToAdd = 0,
            isShooting = false,
            fastForwardMultiplier = 1f,
            fireBallActive = false,
            megaBallActive = false,
            slowMotionActive = false,
            doubleDamageActive = false,
            extraLifeArmed = extraLifeArmed,
            waveNumber = nextWave,
            comboCount = 0,
            screenShake = shake,
            bannerMessage = banner,
        )

        if (actuallyDead) {
            finishSession(ready, victory = false, failReason = "Bricks crossed the Danger Line!")
            return
        }

        // Check limited shots in Challenge Mode
        val limit = ready.spec.shotLimit
        if (limit != null && ready.shotsTaken >= limit && ready.bricks.any { it.isTargetBrick }) {
            finishSession(ready, victory = false, failReason = "Out of Shots ($limit/$limit)!")
            return
        }

        _uiState.update { it.copy(activeSession = ready) }
    }

    private fun computeDamagePerHit(s: BrickSessionState): Int {
        var dmg = 1
        if (s.fireBallActive) dmg *= 2
        if (s.megaBallActive) dmg *= 3
        if (s.doubleDamageActive) dmg *= 2
        return dmg.coerceAtLeast(1)
    }

    fun onAimUpdate(dirX: Float, dirY: Float) {
        val s = _uiState.value.activeSession ?: return
        if (s.isShooting || s.isPaused || s.isVictory || s.isGameOver) return

        val mag = hypot(dirX, dirY)
        if (mag < 0.05f) return
        var nx = dirX / mag
        var ny = dirY / mag
        if (ny > -0.18f) {
            ny = -0.18f
            val n = hypot(nx, ny)
            nx /= n; ny /= n
        }
        val trajectory = BrickPhysicsEngine.computeAimTrajectory(
            startX = s.launcherX,
            startY = BrickPhysicsEngine.LAUNCH_Y,
            dirX = nx,
            dirY = ny,
            bricks = s.bricks,
        )
        _uiState.update {
            it.copy(
                activeSession = s.copy(
                    isAiming = true,
                    aimDirX = nx,
                    aimDirY = ny,
                    aimTrajectory = trajectory,
                ),
            )
        }
    }

    fun onAimCancel() {
        val s = _uiState.value.activeSession ?: return
        if (!s.isAiming) return
        _uiState.update { it.copy(activeSession = s.copy(isAiming = false, aimTrajectory = emptyList())) }
    }

    fun onReleaseShoot() {
        val s = _uiState.value.activeSession ?: return
        if (s.isShooting || s.isPaused || s.isVictory || s.isGameOver || !s.isAiming) return

        soundEngine.playTap()
        spawnAccumulatorSec = 1f // spawn first ball immediately
        _uiState.update {
            it.copy(
                activeSession = s.copy(
                    isAiming = false,
                    aimTrajectory = emptyList(),
                    isShooting = true,
                    ballsQueuedToSpawn = s.ballCount,
                    spawnDirX = s.aimDirX,
                    spawnDirY = s.aimDirY,
                    shotsTaken = s.shotsTaken + 1,
                    nextLauncherX = null,
                ),
            )
        }
        ensureGameLoopRunning()
    }

    fun onToggleFastForward() {
        val s = _uiState.value.activeSession ?: return
        if (!s.isShooting) return
        soundEngine.playTap()
        val next = when {
            s.fastForwardMultiplier < 1.5f -> 2.2f
            s.fastForwardMultiplier < 2.6f -> 3.4f
            else -> 1f
        }
        _uiState.update { it.copy(activeSession = s.copy(fastForwardMultiplier = next, slowMotionActive = false)) }
    }

    fun onRecallAllBalls() {
        val s = _uiState.value.activeSession ?: return
        if (!s.isShooting) return
        soundEngine.playTap()
        handleEndOfVolley(s.copy(balls = emptyList(), ballsQueuedToSpawn = 0))
    }

    /**
     * Activates any of the 10 Power-Ups immediately (uses owned stock, or buys using Coins!).
     */
    fun onActivatePowerUp(powerUp: BrickPowerUp) {
        val state = _uiState.value
        val s = state.activeSession ?: return
        if (s.isPaused || s.isVictory || s.isGameOver) return

        val owned = state.profile.powerUpInventory[powerUp] ?: 0
        var updatedProfile = state.profile
        if (owned > 0) {
            val inv = updatedProfile.powerUpInventory.toMutableMap()
            inv[powerUp] = owned - 1
            updatedProfile = updatedProfile.copy(powerUpInventory = inv)
        } else if (updatedProfile.coins >= powerUp.coinCost) {
            updatedProfile = updatedProfile.copy(coins = updatedProfile.coins - powerUp.coinCost)
        } else {
            _uiState.update { it.copy(toastMessage = "Need ${powerUp.coinCost} 🪙 for ${powerUp.title}") }
            return
        }

        saveAsync(updatedProfile, state.settings)
        bannerClearSec = 0f

        var nextSession = s
        when (powerUp) {
            BrickPowerUp.MULTI_BALL -> {
                soundEngine.playPickup()
                nextSession = s.copy(
                    ballCount = (s.ballCount + 5).coerceAtMost(99),
                    ballsQueuedToSpawn = if (s.isShooting) s.ballsQueuedToSpawn + 5 else s.ballsQueuedToSpawn,
                    bannerMessage = "⚪ Multi Ball! +5 Balls Added!",
                )
            }
            BrickPowerUp.FIRE_BALL -> {
                soundEngine.playLaser()
                nextSession = s.copy(fireBallActive = true, bannerMessage = "🔥 Fire Ball Armed! 2× Damage + Burn Splash")
            }
            BrickPowerUp.MEGA_BALL -> {
                soundEngine.playLaser()
                nextSession = s.copy(megaBallActive = true, bannerMessage = "🟣 Mega Ball Armed! 3× Damage & Steel Piercing")
            }
            BrickPowerUp.SLOW_MOTION -> {
                soundEngine.playTap()
                nextSession = s.copy(slowMotionActive = true, fastForwardMultiplier = 1f, bannerMessage = "🐢 Slow Motion Active!")
            }
            BrickPowerUp.EXTRA_LIFE -> {
                soundEngine.playPickup()
                nextSession = s.copy(extraLifeArmed = true, bannerMessage = "❤️ Extra Life Shield Armed!")
            }
            BrickPowerUp.DOUBLE_DAMAGE -> {
                soundEngine.playLaser()
                nextSession = s.copy(doubleDamageActive = true, bannerMessage = "⚔️ Double Damage Active!")
            }
            BrickPowerUp.BALL_MAGNET -> {
                soundEngine.playPickup()
                val collectedBalls = s.pickups.sumOf { it.bonusBalls }.coerceAtLeast(2)
                nextSession = s.copy(
                    pickups = emptyList(),
                    ballCount = (s.ballCount + collectedBalls).coerceAtMost(99),
                    score = s.score + collectedBalls * 60,
                    bannerMessage = "🧲 Ball Magnet Collected +$collectedBalls Balls!",
                )
            }
            BrickPowerUp.LASER_BALL -> {
                soundEngine.playLaser()
                val lowestRow = s.bricks.maxOfOrNull { it.row } ?: 2
                val targetCol = s.bricks.firstOrNull { it.row == lowestRow }?.col ?: (BRICK_GRID_COLS / 2)
                val dmg = ((s.bricks.maxOfOrNull { it.hp } ?: 20) * 0.45f).toInt().coerceAtLeast(15)
                nextSession = applyBoardAreaBlast(
                    s,
                    predicate = { b -> b.row == lowestRow || b.col == targetCol },
                    damage = dmg,
                    lasers = listOf(
                        LaserFx(true, lowestRow + 0.5f, 0xFFE040FB),
                        LaserFx(false, targetCol + 0.5f, 0xFF00E5FF),
                    ),
                    banner = "⚡ Plasma Laser Swept Row & Column!",
                )
            }
            BrickPowerUp.BOMB -> {
                soundEngine.playExplosion()
                val target = s.bricks.maxByOrNull { it.row }
                val cx = target?.col ?: (BRICK_GRID_COLS / 2)
                val cy = target?.row ?: 3
                val dmg = ((target?.maxHp ?: 30) * 0.75f).toInt().coerceAtLeast(25)
                nextSession = applyBoardAreaBlast(
                    s,
                    predicate = { b -> abs(b.col - cx) <= 1 && abs(b.row - cy) <= 1 },
                    damage = dmg,
                    lasers = emptyList(),
                    banner = "💣 Mega Bomb Detonated 3×3 Cluster!",
                )
            }
            BrickPowerUp.RAINBOW_BLAST -> {
                soundEngine.playExplosion()
                val dmg = ((s.bricks.maxOfOrNull { it.maxHp } ?: 25) * 0.40f).toInt().coerceAtLeast(18)
                nextSession = applyBoardAreaBlast(
                    s,
                    predicate = { true },
                    damage = dmg,
                    lasers = listOf(
                        LaserFx(true, 2.5f, 0xFFF472B6),
                        LaserFx(true, 5.5f, 0xFF00E5FF),
                        LaserFx(false, 3.5f, 0xFFFFD54F),
                    ),
                    banner = "🌈 Rainbow Blast Struck Every Brick!",
                )
            }
        }

        _uiState.update { it.copy(profile = updatedProfile, activeSession = nextSession) }
        ensureGameLoopRunning()

        if (!nextSession.spec.isEndlessDescending && nextSession.bricks.none { it.isTargetBrick }) {
            finishSession(nextSession.copy(balls = emptyList(), ballsQueuedToSpawn = 0, isShooting = false), victory = true)
        }
    }

    private fun applyBoardAreaBlast(
        s: BrickSessionState,
        predicate: (BrickEntity) -> Boolean,
        damage: Int,
        lasers: List<LaserFx>,
        banner: String,
    ): BrickSessionState {
        val remaining = mutableListOf<BrickEntity>()
        val fx = s.particles.toMutableList()
        var broken = 0
        var bosses = 0
        var scoreGain = 0
        var coinGain = 0
        for (b in s.bricks) {
            if (predicate(b)) {
                val newHp = b.hp - damage
                scoreGain += damage * 10
                if (newHp <= 0) {
                    broken++
                    if (b.kind == com.example.brickblast.model.BrickKind.BOSS) bosses++
                    if (b.kind == com.example.brickblast.model.BrickKind.GOLDEN) coinGain += 25
                    val colHex = BrickPhysicsEngine.colorHexForBrick(b)
                    repeat(5) { idx ->
                        val ang = idx * 1.25f
                        fx.add(ParticleFx(b.col + 0.5f, b.row + 0.5f, cos(ang) * 3f, sin(ang) * 3f, colHex, 1f, 0.14f))
                    }
                } else {
                    remaining.add(b.copy(hp = newHp, frozenLayers = 0, shieldHits = 0, hitFlash = 1f))
                }
            } else {
                remaining.add(b)
            }
        }
        return s.copy(
            bricks = remaining,
            particles = fx.takeLast(70),
            lasers = (s.lasers + lasers).takeLast(14),
            score = s.score + scoreGain,
            coinsEarned = s.coinsEarned + coinGain + broken * 2,
            bricksDestroyed = s.bricksDestroyed + broken,
            bossesDestroyed = s.bossesDestroyed + bosses,
            screenShake = 1f,
            bannerMessage = banner,
        )
    }

    private fun finishSession(session: BrickSessionState, victory: Boolean, failReason: String? = null) {
        if (victory) soundEngine.playVictory() else soundEngine.playGameOver()

        val stars = if (!victory) {
            0
        } else {
            when {
                session.shotsTaken <= 8 || session.score >= session.spec.targetScore -> 3
                session.shotsTaken <= 16 -> 2
                else -> 1
            }
        }
        val modeMultiplier = if (session.spec.mode == BrickGameMode.DAILY_CHALLENGE || session.spec.mode == BrickGameMode.SURVIVAL) 2 else 1
        val completionCoins = if (victory) (25 + stars * 15) * modeMultiplier else (session.bricksDestroyed / 2).coerceAtLeast(5)
        val totalCoins = session.coinsEarned + completionCoins
        val finalScore = session.score + if (victory) stars * 250 else 0

        val curProfile = _uiState.value.profile
        val nextRecords = curProfile.levelRecords.toMutableMap()
        var nextHighest = curProfile.highestUnlockedLevel
        if (victory && session.spec.mode == BrickGameMode.LEVEL && session.spec.levelNumber in 1..500) {
            val lvl = session.spec.levelNumber
            val prev = nextRecords[lvl]
            nextRecords[lvl] = BrickLevelRecord(
                stars = maxOf(prev?.stars ?: 0, stars),
                bestScore = maxOf(prev?.bestScore ?: 0, finalScore),
            )
            if (lvl >= nextHighest && lvl < 500) {
                nextHighest = lvl + 1
            }
        }

        val runEntry = BrickRunEntry(
            label = session.spec.title,
            mode = session.spec.mode,
            score = finalScore,
            bricksDestroyed = session.bricksDestroyed,
        )
        val nextHighScores = (curProfile.highScores + runEntry)
            .sortedByDescending { it.score }
            .take(20)

        val updatedProfile = curProfile.copy(
            highestUnlockedLevel = nextHighest,
            levelRecords = nextRecords,
            bestScore = maxOf(curProfile.bestScore, finalScore),
            coins = curProfile.coins + totalCoins,
            totalBricksDestroyed = curProfile.totalBricksDestroyed + session.bricksDestroyed,
            bossesDefeated = curProfile.bossesDefeated + session.bossesDestroyed,
            dailyChallengesWon = curProfile.dailyChallengesWon + if (victory && session.spec.mode == BrickGameMode.DAILY_CHALLENGE) 1 else 0,
            highScores = nextHighScores,
        )
        saveAsync(updatedProfile, _uiState.value.settings)

        val completedSession = session.copy(
            isShooting = false,
            isAiming = false,
            balls = emptyList(),
            ballsQueuedToSpawn = 0,
            score = finalScore,
            coinsEarned = totalCoins,
            isVictory = victory,
            isGameOver = !victory,
            starsEarned = stars,
            failReason = failReason,
        )

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                achievements = BrickLocalStorage.computeAchievements(updatedProfile),
                activeSession = completedSession,
            )
        }
    }

    private fun grantPowerUpToProfile(powerUp: BrickPowerUp) {
        val state = _uiState.value
        val inv = state.profile.powerUpInventory.toMutableMap()
        inv[powerUp] = (inv[powerUp] ?: 0) + 1
        val nextProfile = state.profile.copy(powerUpInventory = inv)
        saveAsync(nextProfile, state.settings)
        _uiState.update { it.copy(profile = nextProfile) }
    }

    fun onTogglePause(paused: Boolean) {
        soundEngine.playTap()
        _uiState.update { st ->
            st.copy(activeSession = st.activeSession?.copy(isPaused = paused))
        }
        if (!paused) ensureGameLoopRunning()
    }

    fun onRestart() {
        val spec = _uiState.value.activeSession?.spec ?: return
        soundEngine.playTap()
        if (spec.mode == BrickGameMode.LEVEL && spec.levelNumber in 1..500) {
            startLevel(spec.levelNumber)
        } else {
            startMode(spec.mode, spec.difficulty)
        }
    }

    fun onNextLevel() {
        val spec = _uiState.value.activeSession?.spec ?: return
        soundEngine.playTap()
        if (spec.mode == BrickGameMode.LEVEL && spec.levelNumber in 1..499) {
            startLevel(spec.levelNumber + 1)
        } else {
            startMode(spec.mode, spec.difficulty)
        }
    }

    fun onExitToHome() {
        gameLoopJob?.cancel()
        soundEngine.playTap()
        _uiState.update { it.copy(activeSession = null) }
    }

    fun claimDailyReward() {
        val state = _uiState.value
        val today = System.currentTimeMillis() / 86_400_000L
        if (state.profile.lastDailyClaimEpochDay == today) {
            _uiState.update { it.copy(toastMessage = "Today's Daily Reward is already claimed!") }
            return
        }
        soundEngine.playVictory()
        val nextStreak = if (state.profile.lastDailyClaimEpochDay == today - 1L) state.profile.dailyStreak + 1 else 1
        val bonusCoins = 100 + (nextStreak.coerceAtMost(7) * 25)
        val bonusPower = BrickPowerUp.entries[nextStreak % BrickPowerUp.entries.size]
        val inv = state.profile.powerUpInventory.toMutableMap()
        inv[bonusPower] = (inv[bonusPower] ?: 0) + 2

        val updated = state.profile.copy(
            coins = state.profile.coins + bonusCoins,
            dailyStreak = nextStreak,
            lastDailyClaimEpochDay = today,
            powerUpInventory = inv,
        )
        saveAsync(updated, state.settings)
        _uiState.update {
            it.copy(
                profile = updated,
                achievements = BrickLocalStorage.computeAchievements(updated),
                toastMessage = "🎁 Day $nextStreak Reward: +$bonusCoins 🪙 & +2 ${bonusPower.title}!",
            )
        }
    }

    fun selectOrBuyBallSkin(skin: BrickBallSkin) {
        val state = _uiState.value
        val owned = skin.id in state.profile.unlockedSkinIds
        if (owned) {
            soundEngine.playTap()
            val nextSettings = state.settings.copy(selectedBallSkinId = skin.id)
            saveAsync(state.profile, nextSettings)
            _uiState.update { it.copy(settings = nextSettings, toastMessage = "Equipped ${skin.title} Ball!") }
            return
        }
        if (state.profile.coins < skin.coinCost) {
            _uiState.update { it.copy(toastMessage = "Need ${skin.coinCost} 🪙 to unlock ${skin.title}") }
            return
        }
        soundEngine.playVictory()
        val nextProfile = state.profile.copy(
            coins = state.profile.coins - skin.coinCost,
            unlockedSkinIds = state.profile.unlockedSkinIds + skin.id,
        )
        val nextSettings = state.settings.copy(selectedBallSkinId = skin.id)
        saveAsync(nextProfile, nextSettings)
        _uiState.update {
            it.copy(
                profile = nextProfile,
                settings = nextSettings,
                achievements = BrickLocalStorage.computeAchievements(nextProfile),
                toastMessage = "Unlocked & Equipped ${skin.title}!",
            )
        }
    }

    fun selectOrBuyTheme(theme: BrickArenaTheme) {
        val state = _uiState.value
        val owned = theme.id in state.profile.unlockedThemeIds
        if (owned) {
            soundEngine.playTap()
            val nextSettings = state.settings.copy(selectedThemeId = theme.id)
            saveAsync(state.profile, nextSettings)
            _uiState.update { it.copy(settings = nextSettings, toastMessage = "Arena set to ${theme.title}!") }
            return
        }
        if (state.profile.coins < theme.coinCost) {
            _uiState.update { it.copy(toastMessage = "Need ${theme.coinCost} 🪙 to unlock ${theme.title}") }
            return
        }
        soundEngine.playVictory()
        val nextProfile = state.profile.copy(
            coins = state.profile.coins - theme.coinCost,
            unlockedThemeIds = state.profile.unlockedThemeIds + theme.id,
        )
        val nextSettings = state.settings.copy(selectedThemeId = theme.id)
        saveAsync(nextProfile, nextSettings)
        _uiState.update {
            it.copy(
                profile = nextProfile,
                settings = nextSettings,
                toastMessage = "Unlocked ${theme.title} Arena!",
            )
        }
    }

    fun updateSettings(newSettings: BrickSettings) {
        soundEngine.soundEnabled = newSettings.soundEnabled
        soundEngine.vibrationEnabled = newSettings.vibrationEnabled
        soundEngine.playTap()
        saveAsync(_uiState.value.profile, newSettings)
        _uiState.update { it.copy(settings = newSettings) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        gameLoopJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }
}
