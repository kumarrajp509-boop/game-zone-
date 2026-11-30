package com.example.brickblast.model

import androidx.compose.ui.graphics.Color

const val BRICK_GRID_COLS = 8
const val BRICK_GRID_ROWS = 11 // rows 0..9 playfield, row 10 = danger line

enum class BrickDifficulty(
    val title: String,
    val shortLabel: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentHex: Long,
    val description: String,
) {
    EASY("Easy Mode", "Easy", 1, 150, 0xFF10D978, "Low HP bricks • Extra balls & generous boosters"),
    MODERATE("Moderate Mode", "Moderate", 151, 350, 0xFF38BDF8, "Moving & frozen bricks • Strategic multi-bounce angles"),
    HARD("Hard Mode", "Hard", 351, 500, 0xFFFF3B5C, "High-HP fortresses • Steel obstacles & Boss cores");

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun forLevel(level: Int): BrickDifficulty = when {
            level <= 150 -> EASY
            level <= 350 -> MODERATE
            else -> HARD
        }
    }
}

enum class BrickTier(
    val title: String,
    val startLevel: Int,
    val endLevel: Int,
    val emoji: String,
    val accentHex: Long,
) {
    BEGINNER("Beginner", 1, 50, "⚡", 0xFF10D978),
    EASY("Easy", 51, 150, "🌟", 0xFF00E5FF),
    INTERMEDIATE("Intermediate", 151, 250, "🔥", 0xFF38BDF8),
    ADVANCED("Advanced", 251, 350, "💎", 0xFFC048FF),
    EXPERT("Expert", 351, 450, "⚔️", 0xFFFF7A59),
    MASTER("Master", 451, 500, "👑", 0xFFFFD54F);

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun forLevel(level: Int): BrickTier =
            entries.firstOrNull { level in it.startLevel..it.endLevel } ?: MASTER
    }
}

enum class BrickKind(val badge: String, val label: String) {
    NORMAL("", "Normal"),
    HIGH_HEALTH("🛡️", "Armored"),
    RAINBOW("🌈", "Rainbow"),
    EXPLOSIVE("💣", "Bomb"),
    FROZEN("❄️", "Frozen"),
    MOVING("⇄", "Moving"),
    STEEL("⚙️", "Steel"),
    MYSTERY("?", "Mystery"),
    BONUS("+★", "Bonus"),
    MULTIPLIER("×2", "Multiplier"),
    SHIELD("🔰", "Shield"),
    GOLDEN("🪙", "Golden"),
    BOSS("👑", "Boss"),
}

enum class BrickPowerUp(
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val coinCost: Int,
    val accentHex: Long,
    val description: String,
) {
    MULTI_BALL("Multi Ball", "+5 Balls", "⚪", 35, 0xFF00E5FF, "Add +5 extra balls to your volley"),
    FIRE_BALL("Fire Ball", "Fire", "🔥", 45, 0xFFFF6B35, "2× damage + fiery splash burn"),
    LASER_BALL("Laser Ball", "Laser", "⚡", 50, 0xFFE040FB, "Sweeps plasma lasers across rows & cols"),
    BOMB("Bomb", "Bomb", "💣", 50, 0xFFFF3B5C, "Blasts lowest brick cluster in 3×3 radius"),
    MEGA_BALL("Mega Ball", "Mega", "🟣", 55, 0xFFC048FF, "Giant balls deal 3× damage & break Steel"),
    SLOW_MOTION("Slow Motion", "Slow", "🐢", 25, 0xFF38BDF8, "Slows balls to 0.55× for crisp control"),
    EXTRA_LIFE("Extra Life", "Life", "❤️", 60, 0xFFEF4444, "Auto-clears bottom 2 rows if endangered"),
    BALL_MAGNET("Ball Magnet", "Magnet", "🧲", 30, 0xFF10D978, "Instantly collects all bonus orbs on board"),
    DOUBLE_DAMAGE("Double Damage", "2× Dmg", "⚔️", 45, 0xFFFFD54F, "Doubles every ball hit for this shot"),
    RAINBOW_BLAST("Rainbow Blast", "Rainbow", "🌈", 75, 0xFFF472B6, "Prismatic wave damages EVERY brick"),
}

enum class BrickGameMode(
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val subtitle: String,
    val accentHex: Long,
) {
    LEVEL("Level Mode", "Levels", "🗺️", "500 unique handcrafted & progressive stages", 0xFF00E5FF),
    CLASSIC("Classic Mode", "Classic", "🎯", "Endless descending rows — survive & climb!", 0xFF38BDF8),
    ENDLESS("Endless Mode", "Endless", "∞", "Infinite escalating waves with combo multipliers", 0xFFC048FF),
    TIME_ATTACK("Time Attack", "Timed", "⏱️", "90-second adrenaline score blitz", 0xFFFF7A59),
    SURVIVAL("Survival Mode", "Survival", "☠️", "High pressure, zero extra lives, 2× coins", 0xFFFF3B5C),
    CHALLENGE("Challenge Mode", "Challenge", "🧩", "Clear a fortress in limited shots", 0xFFFFD54F),
    BOSS_BATTLE("Boss Battle", "Boss", "👑", "Defeat the mega 3×2 armored Boss Core", 0xFFE040FB),
    DAILY_CHALLENGE("Daily Challenge", "Daily", "📅", "Today's seeded fortress for 2× rewards", 0xFF10D978),
    TOURNAMENT("Tournament Mode", "Cup", "🏆", "5-wave Championship Cup for Hall of Fame", 0xFFF59E0B),
    PRACTICE("Practice Mode", "Practice", "🧘", "Relaxed play with extra balls & no pressure", 0xFF2DD4BF);

    val accentColor: Color get() = Color(accentHex)
}

enum class BrickBallSkin(
    val id: String,
    val title: String,
    val coreHex: Long,
    val trailHex: Long,
    val coinCost: Int,
) {
    NEON_PLASMA("neon_plasma", "Neon Plasma", 0xFFFFFFFF, 0xFFC048FF, 0),
    SOLAR_GOLD("solar_gold", "Solar Gold", 0xFFFFF3B0, 0xFFFFB703, 150),
    INFERNO_FIRE("inferno_fire", "Inferno Fire", 0xFFFFE5D9, 0xFFFF3B5C, 250),
    FROST_CRYSTAL("frost_crystal", "Frost Crystal", 0xFFE0F7FA, 0xFF00E5FF, 250),
    EMERALD_VENOM("emerald_venom", "Emerald Venom", 0xFFD8F3DC, 0xFF10D978, 300),
    GALAXY_PRISM("galaxy_prism", "Galaxy Prism", 0xFFFDE2FF, 0xFFE040FB, 450);

    val coreColor: Color get() = Color(coreHex)
    val trailColor: Color get() = Color(trailHex)
}

enum class BrickArenaTheme(
    val id: String,
    val title: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val boardHex: Long,
    val borderHex: Long,
    val coinCost: Int,
) {
    SPACE_INDIGO("space_indigo", "Space Indigo", 0xFF1B2B65, 0xFF0D1433, 0xFF111834, 0xFF38BDF8, 0),
    CYBER_VIOLET("cyber_violet", "Cyber Violet", 0xFF26124A, 0xFF0B051B, 0xFF13092A, 0xFFE040FB, 200),
    INFERNO_FORGE("inferno_forge", "Inferno Forge", 0xFF3A121C, 0xFF13060A, 0xFF1E0A10, 0xFFFF6B35, 300),
    EMERALD_MATRIX("emerald_matrix", "Emerald Matrix", 0xFF082E26, 0xFF031210, 0xFF071E19, 0xFF10D978, 350);

    val bgTop: Color get() = Color(bgTopHex)
    val bgBottom: Color get() = Color(bgBottomHex)
    val boardColor: Color get() = Color(boardHex)
    val borderColor: Color get() = Color(borderHex)
}

data class BrickEntity(
    val id: Int,
    val col: Int,
    val row: Int,
    val widthCells: Int = 1,
    val heightCells: Int = 1,
    val hp: Int,
    val maxHp: Int,
    val kind: BrickKind = BrickKind.NORMAL,
    val frozenLayers: Int = 0, // >0 for FROZEN bricks until cracked
    val shieldHits: Int = 0,   // >0 for SHIELD bricks
    val moveDir: Int = 1,      // +1 / -1 for MOVING bricks
    val hitFlash: Float = 0f,  // 0..1 impact glow
) {
    val isIndestructible: Boolean get() = kind == BrickKind.STEEL
    val isTargetBrick: Boolean get() = kind != BrickKind.STEEL
}

data class BallEntity(
    val id: Int,
    val x: Float,      // 0..BRICK_GRID_COLS
    val y: Float,      // 0..BRICK_GRID_ROWS
    val vx: Float,
    val vy: Float,
    val radius: Float = 0.16f,
    val trail: List<Pair<Float, Float>> = emptyList(),
)

data class PickupOrb(
    val id: Int,
    val col: Int,
    val row: Int,
    val bonusBalls: Int = 1,
    val powerUp: BrickPowerUp? = null,
)

data class ParticleFx(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val colorHex: Long,
    val life: Float, // 1f -> 0f
    val size: Float = 0.12f,
)

data class LaserFx(
    val isHorizontal: Boolean,
    val index: Float, // row or col center
    val colorHex: Long,
    val life: Float = 1f,
)

data class BrickLevelSpec(
    val levelNumber: Int, // 1..500 (or 0 for Daily, -1 for Endless/Classic/Custom)
    val mode: BrickGameMode,
    val difficulty: BrickDifficulty,
    val tier: BrickTier,
    val title: String,
    val starterBalls: Int,
    val targetScore: Int,
    val shotLimit: Int? = null,
    val timeLimitSeconds: Int? = null,
    val isEndlessDescending: Boolean = false,
    val initialBricks: List<BrickEntity>,
    val initialPickups: List<PickupOrb>,
)

data class BrickLevelRecord(
    val stars: Int = 0,
    val bestScore: Int = 0,
)

data class BrickRunEntry(
    val label: String,
    val mode: BrickGameMode,
    val score: Int,
    val bricksDestroyed: Int,
)

data class BrickSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val selectedBallSkinId: String = BrickBallSkin.NEON_PLASMA.id,
    val selectedThemeId: String = BrickArenaTheme.SPACE_INDIGO.id,
) {
    val ballSkin: BrickBallSkin
        get() = BrickBallSkin.entries.firstOrNull { it.id == selectedBallSkinId } ?: BrickBallSkin.NEON_PLASMA
    val theme: BrickArenaTheme
        get() = BrickArenaTheme.entries.firstOrNull { it.id == selectedThemeId } ?: BrickArenaTheme.SPACE_INDIGO
}

data class BrickAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val progress: Int,
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class BrickProfile(
    val highestUnlockedLevel: Int = 1,
    val levelRecords: Map<Int, BrickLevelRecord> = emptyMap(),
    val bestScore: Int = 0,
    val coins: Int = 300,
    val totalBricksDestroyed: Int = 0,
    val bossesDefeated: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val dailyChallengesWon: Int = 0,
    val unlockedSkinIds: Set<String> = setOf(BrickBallSkin.NEON_PLASMA.id),
    val unlockedThemeIds: Set<String> = setOf(BrickArenaTheme.SPACE_INDIGO.id),
    val powerUpInventory: Map<BrickPowerUp, Int> = mapOf(
        BrickPowerUp.MULTI_BALL to 3,
        BrickPowerUp.FIRE_BALL to 2,
        BrickPowerUp.LASER_BALL to 2,
        BrickPowerUp.BOMB to 2,
        BrickPowerUp.MEGA_BALL to 2,
        BrickPowerUp.SLOW_MOTION to 3,
        BrickPowerUp.EXTRA_LIFE to 2,
        BrickPowerUp.BALL_MAGNET to 3,
        BrickPowerUp.DOUBLE_DAMAGE to 2,
        BrickPowerUp.RAINBOW_BLAST to 1,
    ),
    val highScores: List<BrickRunEntry> = emptyList(),
) {
    val completedLevelsCount: Int get() = levelRecords.size
    val totalStars: Int get() = levelRecords.values.sumOf { it.stars }
    val currentTier: BrickTier get() = BrickTier.forLevel(highestUnlockedLevel.coerceIn(1, 500))
}
