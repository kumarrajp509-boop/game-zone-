package com.example.puzzle2048.model

enum class Direction2048 {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

enum class GameMode2048(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val defaultGridSize: Int,
    val badge: String,
) {
    CLASSIC(
        title = "Classic 2048",
        shortTitle = "Classic",
        subtitle = "Standard 4×4 grid • Reach 2048 & keep playing",
        defaultGridSize = 4,
        badge = "4×4",
    ),
    MINI(
        title = "Mini 2048",
        shortTitle = "Mini",
        subtitle = "Compact 3×3 tactical grid • Tight strategy",
        defaultGridSize = 3,
        badge = "3×3",
    ),
    BIG(
        title = "Big 2048",
        shortTitle = "Big",
        subtitle = "Massive 5×5 arena • Mega chains & huge scores",
        defaultGridSize = 5,
        badge = "5×5",
    ),
    CHALLENGE(
        title = "100-Level Challenge",
        shortTitle = "Levels",
        subtitle = "100 progressive levels from Beginner to Expert",
        defaultGridSize = 4,
        badge = "100 LV",
    ),
    TIME_ATTACK(
        title = "Time Attack",
        shortTitle = "Blitz",
        subtitle = "120s countdown • Score fast (+3s on 128+ merges)",
        defaultGridSize = 4,
        badge = "2:00",
    ),
    ENDLESS(
        title = "Endless Mode",
        shortTitle = "Endless",
        subtitle = "Unstoppable 4×4 run beyond 2048, 4096 & 8192",
        defaultGridSize = 4,
        badge = "∞",
    ),
    DAILY(
        title = "Daily Challenge",
        shortTitle = "Daily",
        subtitle = "Fresh seeded board every day • Build your streak",
        defaultGridSize = 4,
        badge = "DAILY",
    ),
}

enum class LevelTier2048(
    val title: String,
    val levelRange: IntRange,
    val accentHex: Long,
) {
    BEGINNER("Beginner", 1..20, 0xFF10B981),
    EASY("Easy", 21..40, 0xFF06B6D4),
    MEDIUM("Medium", 41..60, 0xFFF59E0B),
    HARD("Hard", 61..80, 0xFFEC4899),
    EXPERT("Expert", 81..100, 0xFFA855F7),
}

data class LevelDefinition2048(
    val levelNumber: Int,
    val tier: LevelTier2048,
    val title: String,
    val gridSize: Int,
    val targetTile: Int,
    val targetScore: Int,
    val maxMoves: Int? = null,
    val timeLimitSeconds: Int? = null,
    val seed: Long,
) {
    val objectiveSummary: String
        get() = buildString {
            append("Tile $targetTile & ${targetScore} pts")
            if (maxMoves != null) append(" • ≤$maxMoves moves")
            if (timeLimitSeconds != null) append(" • ${timeLimitSeconds}s")
        }
}

data class Tile2048(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val fromRow: Int = row,
    val fromCol: Int = col,
    val isNew: Boolean = false,
    val isMerged: Boolean = false,
)

data class BoardSnapshot2048(
    val tiles: List<Tile2048>,
    val score: Int,
    val moves: Int,
    val timeLeftSeconds: Int?,
)

data class Puzzle2048Settings(
    val isDarkMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
)

data class Achievement2048(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val unlocked: Boolean = false,
)

data class Puzzle2048Stats(
    val bestScoresByMode: Map<GameMode2048, Int> = emptyMap(),
    val overallBestScore: Int = 0,
    val highestTileEver: Int = 0,
    val totalGamesPlayed: Int = 0,
    val totalWins2048: Int = 0,
    val totalMoves: Int = 0,
    val totalMerges: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val completedDailyDates: Set<String> = emptySet(),
    val dailyStreak: Int = 0,
    val unlockedAchievementIds: Set<String> = emptySet(),
) {
    fun bestFor(mode: GameMode2048): Int = bestScoresByMode[mode] ?: 0
}

data class DailyChallengeSpec2048(
    val dateKey: String,
    val title: String,
    val targetTile: Int,
    val targetScore: Int,
    val seed: Long,
)

data class ActiveGame2048(
    val mode: GameMode2048 = GameMode2048.CLASSIC,
    val gridSize: Int = 4,
    val levelDef: LevelDefinition2048? = null,
    val dailySpec: DailyChallengeSpec2048? = null,
    val tiles: List<Tile2048> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val moves: Int = 0,
    val undosLeft: Int = MAX_FREE_UNDOS,
    val undoStack: List<BoardSnapshot2048> = emptyList(),
    val timeLeftSeconds: Int? = null,
    val hasWon2048: Boolean = false,
    val continuedAfterWin: Boolean = false,
    val isObjectiveCompleted: Boolean = false,
    val isGameOver: Boolean = false,
    val gameOverReason: String = "No valid moves remaining",
    val isPaused: Boolean = false,
    val lastMoveDeltaScore: Int = 0,
    val moveAnimToken: Long = 0L,
    val show2048Celebration: Boolean = false,
    val highestTileOnBoard: Int = 2,
    val nextTileId: Long = 1L,
) {
    companion object {
        const val MAX_FREE_UNDOS = 3
    }
}

data class Puzzle2048UiState(
    val isLoaded: Boolean = false,
    val game: ActiveGame2048 = ActiveGame2048(),
    val settings: Puzzle2048Settings = Puzzle2048Settings(),
    val stats: Puzzle2048Stats = Puzzle2048Stats(),
    val achievements: List<Achievement2048> = emptyList(),
    val todayDaily: DailyChallengeSpec2048? = null,
    val toastMessage: String? = null,
)
