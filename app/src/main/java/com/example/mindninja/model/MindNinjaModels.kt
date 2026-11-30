package com.example.mindninja.model

import androidx.compose.ui.graphics.Color

enum class NinjaDifficulty(
    val levelNumber: Int,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val scoreMultiplier: Float,
    val baseQuestionSeconds: Int,
    val memoryShowMs: Long,
    val aiAccuracy: Float,
    val aiMinMs: Long,
    val aiMaxMs: Long,
    val accentHex: Long,
) {
    BEGINNER(1, "Beginner – Easy", "Beginner", "Gentle brain warm-up", 1.0f, 25, 4200L, 0.65f, 4800L, 7400L, 0xFF10D978),
    EASY(2, "Easy", "Easy", "Everyday sharp thinking", 1.25f, 22, 3500L, 0.74f, 4000L, 6400L, 0xFF00E5FF),
    MODERATE(3, "Moderate", "Moderate", "Competitive mental agility", 1.6f, 20, 2900L, 0.83f, 3200L, 5200L, 0xFF38BDF8),
    HARD(4, "Hard", "Hard", "High-intensity mastery", 2.1f, 17, 2300L, 0.90f, 2500L, 4200L, 0xFFC048FF),
    NINJA_MASTER(5, "Ninja Master – Extreme", "Master", "Extreme grandmaster speed", 3.0f, 14, 1800L, 0.95f, 1900L, 3300L, 0xFFFF3B5C);

    val accentColor: Color get() = Color(accentHex)
}

enum class NinjaCategory(
    val code: String,
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val accentHex: Long,
) {
    MEMORY("A", "Memory Games", "Memory", "🧠", 0xFF00E5FF),
    IQ_LOGIC("B", "IQ & Logical Reasoning", "IQ & Logic", "⚡", 0xFFC048FF),
    MATHEMATICS("C", "Mathematics Games", "Maths", "∑", 0xFF38BDF8),
    PUZZLES("D", "Puzzle Games", "Puzzles", "🧩", 0xFFFFB74D),
    VISUAL("E", "Visual Intelligence", "Visual", "👁", 0xFFE040FB),
    FOCUS("F", "Focus & Concentration", "Focus", "🎯", 0xFFFF3B5C),
    WORD_LANGUAGE("G", "Word & Language", "Words", "Aa", 0xFF10D978),
    SCIENCE_GK("H", "Science & GK", "Science", "🔬", 0xFF2DD4BF),
    SPECIAL_NINJA("I", "Special Ninja Challenges", "Ninja", "🥷", 0xFFFFD54F);

    val accentColor: Color get() = Color(accentHex)
}

enum class NinjaEngineKind {
    MEMORIZE_RECALL,     // Two-phase Memorize -> Recall (Number, Picture, Color, Word, Flash, Face, Object, Reverse, Short/Long-term)
    CARD_MATCHING,       // Interactive flip-card grid (#6)
    MEMORY_GRID,         // Interactive glowing tile recall matrix (#5, #12)
    SEQUENCE_SIMON,      // Interactive audio+visual Simon sequence (#7, #11)
    QUIZ_CHALLENGE,      // Standard 4-option validated Q&A (IQ, Math, Word, Science/GK, Special)
    VISUAL_CANVAS_QUIZ,  // Live geometric Canvas graphic + 4 options (Shapes, Mirror, Rotation, Pattern, Completion, Color shade)
    VISUAL_GRID_TAP,     // Interactive tap-the-difference / hidden-object matrix (#68, #69)
    REACTION_TEST,       // Millisecond green-flash reflex tester (#76)
    STROOP_ARENA,        // Ink vs Word interference & color switching (#79, #82)
    TARGET_ARENA,        // Live moving targets / quick tap / sequence tap / distraction (#77, #78, #80, #81, #83, #84, #85)
    SUDOKU_BOARD,        // Real 4x4 & 6x6 playable Sudoku (#51)
    SLIDING_BOARD,       // Real 3x3 & 4x4 playable sliding number puzzle (#54, #55)
    WATER_SORT_BOARD,    // Real playable neon liquid sort tubes (#57)
    HANOI_BOARD,         // Real playable Tower of Hanoi (#64)
    MAZE_BOARD,          // Real procedural DFS Neon Maze (#60)
    WORD_SEARCH_BOARD,   // Real playable letter grid Word Search (#62)
    CONNECT_DOTS_BOARD,  // Real playable numbered constellation dots (#63)
    BLOCK_PUZZLE_BOARD,  // Real playable 6x6 polyomino block clear board (#58)
    RUBIK_SLICE_BOARD,   // Real playable 3x3 row/column color shifter (#65)
}

data class NinjaActivity(
    val number: Int,
    val id: String,
    val title: String,
    val category: NinjaCategory,
    val engine: NinjaEngineKind,
    val iconTag: String,
    val tagline: String,
)

enum class NinjaGameMode(
    val title: String,
    val subtitle: String,
    val roundLimit: Int?,
    val totalTimeSeconds: Int? = null,
    val usesPerQuestionTimer: Boolean = true,
) {
    SINGLE_PLAYER("Single Player", "Classic 10-round brain training", 10, null, true),
    TWO_PLAYER_LOCAL("2P Local Duel", "Pass & Play head-to-head battle", 8, null, true),
    VS_COMPUTER("Player vs AI", "Outscore the Cyber Ninja AI", 10, null, true),
    TIMED_CHALLENGE("Timed Blitz", "60-second adrenaline rush", null, 60, true),
    ENDLESS("Endless Mode", "Unlimited rounds across bank", null, null, false),
    DAILY_CHALLENGE("Daily Challenge", "Today's seeded Ninja mission", 12, null, true),
    WEEKLY_TOURNAMENT("Weekly Cup", "15-round weekly championship", 15, null, true),
    PRACTICE("Practice Mode", "No pressure, learn at your pace", null, null, false),
    SURVIVAL("Survival Mode", "One wrong move ends the run", null, null, true),
    CHAMPIONSHIP("Championship", "12-round escalating difficulty", 12, null, true),
    RANDOM_CHALLENGE("Random Mix", "Surprise activity every session", 10, null, true),
}

enum class NinjaRank(
    val title: String,
    val minXp: Int,
    val badgeEmoji: String,
    val accentHex: Long,
) {
    BEGINNER_NINJA("Beginner Ninja", 0, "🥋", 0xFF94A3B8),
    SMART_NINJA("Smart Ninja", 500, "⚡", 0xFF10D978),
    PRO_NINJA("Pro Ninja", 1500, "🌀", 0xFF00E5FF),
    ELITE_NINJA("Elite Ninja", 3500, "🔮", 0xFF38BDF8),
    MASTER_NINJA("Master Ninja", 7000, "⚔️", 0xFFC048FF),
    GRANDMASTER("Grandmaster", 12000, "🔥", 0xFFFF3B5C),
    BRAIN_LEGEND("Brain Legend", 20000, "💎", 0xFFE040FB),
    ULTIMATE_NINJA("Ultimate Ninja", 35000, "👑", 0xFFFFD54F);

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun forXp(xp: Int): NinjaRank = entries.lastOrNull { xp >= it.minXp } ?: BEGINNER_NINJA

        fun nextRank(current: NinjaRank): NinjaRank? =
            entries.getOrNull(current.ordinal + 1)
    }
}

enum class NinjaThemePreset(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentRedHex: Long,
    val goldHex: Long,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val coinCost: Int,
) {
    CYBER_DOJO("cyber_dojo", "Cyber Dojo", 0xFF00E5FF, 0xFFC048FF, 0xFFFF3B5C, 0xFFFFD54F, 0xFF070E24, 0xFF03050C, 0),
    CRIMSON_SHADOW("crimson_shadow", "Crimson Shadow", 0xFFFF3B5C, 0xFFFFB74D, 0xFF00E5FF, 0xFFFFD54F, 0xFF1D0712, 0xFF070306, 250),
    ROYAL_PLASMA("royal_plasma", "Royal Plasma", 0xFFE040FB, 0xFF38BDF8, 0xFFFF3B5C, 0xFFFFD54F, 0xFF14082A, 0xFF04020B, 400),
    GOLDEN_SHOGUN("golden_shogun", "Golden Shogun", 0xFFFFD54F, 0xFFFF6B6B, 0xFF00E5FF, 0xFFFFD54F, 0xFF1E1408, 0xFF080503, 600);

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentRed: Color get() = Color(accentRedHex)
    val goldColor: Color get() = Color(goldHex)
    val bgTop: Color get() = Color(bgTopHex)
    val bgBottom: Color get() = Color(bgBottomHex)
}

enum class NinjaAvatarSkin(
    val id: String,
    val title: String,
    val suitHex: Long,
    val visorHex: Long,
    val auraHex: Long,
    val headbandHex: Long,
    val diamondCost: Int,
) {
    SHADOW_CYAN("shadow_cyan", "Cyber Shadow", 0xFF10192D, 0xFF00E5FF, 0xFF00E5FF, 0xFFFF3B5C, 0),
    NEON_PHANTOM("neon_phantom", "Neon Phantom", 0xFF1B1035, 0xFFE040FB, 0xFFC048FF, 0xFF00E5FF, 15),
    CRIMSON_BLADE("crimson_blade", "Crimson Blade", 0xFF280D16, 0xFFFF3B5C, 0xFFFF6B6B, 0xFFFFD54F, 30),
    GOLDEN_EMPEROR("golden_emperor", "Golden Emperor", 0xFF251D0A, 0xFFFFD54F, 0xFFFFB74D, 0xFF00E5FF, 50),
    EMERALD_SAGE("emerald_sage", "Emerald Sage", 0xFF09241B, 0xFF10D978, 0xFF2DD4BF, 0xFFFFD54F, 25);

    val suitColor: Color get() = Color(suitHex)
    val visorColor: Color get() = Color(visorHex)
    val auraColor: Color get() = Color(auraHex)
    val headbandColor: Color get() = Color(headbandHex)
}

data class VisualSpec(
    val kind: String, // SHAPE, COLOR_SHADE, MIRROR_GRID, ROTATE_GRID, PATTERN_GRID, COMPLETION_GRID, SPATIAL_CUBE
    val primaryData: List<Int> = emptyList(),
    val secondaryData: List<Int> = emptyList(),
    val primaryColorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFFC048FF,
    val angleDegrees: Int = 0,
    val shapeSides: Int = 4,
    val label: String = "",
)

data class MemoryStimulus(
    val header: String,
    val items: List<String>,
    val colorHexes: List<Long> = emptyList(),
    val displayMillis: Long = 3200L,
)

data class NinjaQuestion(
    val id: String,
    val activityId: String,
    val category: NinjaCategory,
    val difficulty: NinjaDifficulty,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val hint: String,
    val points: Int,
    val timeLimitSeconds: Int,
    val visualSpec: VisualSpec? = null,
    val memoryStimulus: MemoryStimulus? = null,
)

data class NinjaAnswerFeedback(
    val selectedAnswer: String,
    val isCorrect: Boolean,
    val correctAnswer: String,
    val explanation: String,
    val pointsEarned: Int,
    val message: String,
    val isSessionEnding: Boolean = false,
)

data class NinjaAnsweredRecord(
    val prompt: String,
    val category: NinjaCategory,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val explanation: String,
    val pointsEarned: Int,
    val timeTakenMs: Long,
)

data class NinjaCategoryStat(
    val attempted: Int = 0,
    val correct: Int = 0,
    val bestScore: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (attempted == 0) 0 else ((correct * 100f) / attempted).toInt()
}

data class NinjaRunRecord(
    val id: String,
    val timestampMillis: Long,
    val activityTitle: String,
    val category: NinjaCategory,
    val difficulty: NinjaDifficulty,
    val mode: NinjaGameMode,
    val score: Int,
    val accuracyPercent: Int,
    val correctCount: Int,
    val totalCount: Int,
)

data class NinjaAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val progress: Int,
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class NinjaSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val selectedThemeId: String = NinjaThemePreset.CYBER_DOJO.id,
    val selectedSkinId: String = NinjaAvatarSkin.SHADOW_CYAN.id,
) {
    val themePreset: NinjaThemePreset
        get() = NinjaThemePreset.entries.firstOrNull { it.id == selectedThemeId } ?: NinjaThemePreset.CYBER_DOJO
    val avatarSkin: NinjaAvatarSkin
        get() = NinjaAvatarSkin.entries.firstOrNull { it.id == selectedSkinId } ?: NinjaAvatarSkin.SHADOW_CYAN
}

data class NinjaProfile(
    val totalGamesPlayed: Int = 0,
    val totalCorrect: Int = 0,
    val totalIncorrect: Int = 0,
    val xp: Int = 0,
    val coins: Int = 150,
    val diamonds: Int = 10,
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyLoginEpochDay: Long = -1L,
    val lastDailyChallengeEpochDay: Long = -1L,
    val weeklyBestScore: Int = 0,
    val lastWeeklyEpochWeek: Long = -1L,
    val bossesDefeated: Int = 0,
    val aiWins: Int = 0,
    val unlockedThemeIds: Set<String> = setOf(NinjaThemePreset.CYBER_DOJO.id),
    val unlockedSkinIds: Set<String> = setOf(NinjaAvatarSkin.SHADOW_CYAN.id),
    val playedActivityIds: Set<String> = emptySet(),
    val categoryStats: Map<NinjaCategory, NinjaCategoryStat> = emptyMap(),
) {
    val rank: NinjaRank get() = NinjaRank.forXp(xp)
    val nextRank: NinjaRank? get() = NinjaRank.nextRank(rank)
    val rankProgressFraction: Float
        get() {
            val next = nextRank ?: return 1f
            val span = (next.minXp - rank.minXp).coerceAtLeast(1)
            return ((xp - rank.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    val level: Int get() = (xp / 300) + 1
    val totalAnswered: Int get() = totalCorrect + totalIncorrect
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
    val brainTrainingProgressPercent: Int
        get() = ((playedActivityIds.size * 100f) / MindNinjaCatalog.allActivities.size.toFloat()).toInt().coerceIn(0, 100)
}

data class NinjaMultiplayerState(
    val currentPlayer: Int = 1,
    val player1Score: Int = 0,
    val player1Correct: Int = 0,
    val waitingForHandoff: Boolean = false,
)

data class NinjaAiState(
    val aiName: String = "Shadow Bot",
    val aiScore: Int = 0,
    val aiSolved: Int = 0,
    val aiCorrect: Int = 0,
)

data class BossBattleState(
    val bossName: String = "Cyber Shogun X",
    val maxHp: Int = 100,
    val currentHp: Int = 100,
    val playerHearts: Int = 3,
)

/**
 * Complete catalog of ALL 115 Mind Ninja activities across Categories A through I.
 * Every single activity maps directly to a real, interactive, playable game engine.
 */
object MindNinjaCatalog {
    val allActivities: List<NinjaActivity> = listOf(
        // A. MEMORY GAMES (1-15)
        NinjaActivity(1, "number_memory", "Number Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "123", "Flash-memorize growing digit strings"),
        NinjaActivity(2, "picture_memory", "Picture Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "🖼️", "Recall flashed picture icon sets"),
        NinjaActivity(3, "color_memory", "Color Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "🎨", "Remember exact neon color sequences"),
        NinjaActivity(4, "word_memory", "Word Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "Aa", "Recall flashed vocabulary lists"),
        NinjaActivity(5, "pattern_memory", "Pattern Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORY_GRID, "⊞", "Tap the exact glowing matrix cells"),
        NinjaActivity(6, "card_matching", "Card Matching", NinjaCategory.MEMORY, NinjaEngineKind.CARD_MATCHING, "🃏", "Flip & match neon symbol pairs"),
        NinjaActivity(7, "sequence_memory", "Sequence Memory", NinjaCategory.MEMORY, NinjaEngineKind.SEQUENCE_SIMON, "◉", "Repeat expanding neon pad sequences"),
        NinjaActivity(8, "flash_memory", "Flash Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "⚡", "Ultra-fast blink recall codes"),
        NinjaActivity(9, "face_memory", "Face Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "👤", "Match character faces with names"),
        NinjaActivity(10, "object_memory", "Object Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "📦", "Spot which object changed or appeared"),
        NinjaActivity(11, "sound_memory", "Sound Memory", NinjaCategory.MEMORY, NinjaEngineKind.SEQUENCE_SIMON, "🔊", "Listen & replay musical tone sequences"),
        NinjaActivity(12, "position_memory", "Position Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORY_GRID, "📍", "Recall spatial cell coordinates"),
        NinjaActivity(13, "reverse_memory", "Reverse Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "⇄", "Recall flashed sequences backwards"),
        NinjaActivity(14, "short_term_memory", "Short-Term Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "⏱", "Rapid working-memory recall"),
        NinjaActivity(15, "long_term_memory", "Long-Term Memory", NinjaCategory.MEMORY, NinjaEngineKind.MEMORIZE_RECALL, "🏛", "Multi-detail associative recall"),

        // B. IQ & LOGICAL REASONING (16-30)
        NinjaActivity(16, "iq_test", "IQ Test", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "IQ", "Multi-domain intelligence problems"),
        NinjaActivity(17, "logical_reasoning", "Logical Reasoning", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "⚖", "Deduction & critical logic"),
        NinjaActivity(18, "number_series", "Number Series", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "2,4…", "Crack mathematical progression rules"),
        NinjaActivity(19, "letter_series", "Letter Series", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "A,C…", "Decode alphabetical step patterns"),
        NinjaActivity(20, "missing_number", "Missing Number", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "?", "Solve numeric grid & triplet puzzles"),
        NinjaActivity(21, "odd_one_out", "Odd One Out", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "≠", "Spot the single rule-breaker"),
        NinjaActivity(22, "analogy_test", "Analogy Test", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "A:B", "Complete conceptual analogies"),
        NinjaActivity(23, "coding_decoding", "Coding-Decoding", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "🔐", "Crack letter & number ciphers"),
        NinjaActivity(24, "blood_relation", "Blood Relation Puzzle", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "👪", "Trace family tree relationships"),
        NinjaActivity(25, "direction_test", "Direction Test", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "🧭", "Track compass turns & displacement"),
        NinjaActivity(26, "calendar_puzzle", "Calendar Puzzle", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "📅", "Calculate weekdays & leap cycles"),
        NinjaActivity(27, "clock_reasoning", "Clock Reasoning", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "🕒", "Compute exact clock hand angles"),
        NinjaActivity(28, "mathematical_logic", "Mathematical Logic", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "∀∃", "Symbolic & boolean reasoning"),
        NinjaActivity(29, "statement_conclusion", "Statement & Conclusion", NinjaCategory.IQ_LOGIC, NinjaEngineKind.QUIZ_CHALLENGE, "⊢", "Evaluate valid syllogisms"),
        NinjaActivity(30, "figure_reasoning", "Figure Reasoning", NinjaCategory.IQ_LOGIC, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "◈", "Visual matrix logic deduction"),

        // C. MATHEMATICS GAMES (31-50)
        NinjaActivity(31, "addition_challenge", "Addition Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "+", "Fast multi-digit addition"),
        NinjaActivity(32, "subtraction_challenge", "Subtraction Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "−", "Rapid mental subtraction"),
        NinjaActivity(33, "multiplication_challenge", "Multiplication Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "×", "Turbo product calculations"),
        NinjaActivity(34, "division_challenge", "Division Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "÷", "Exact integer & quotient drills"),
        NinjaActivity(35, "percentage_challenge", "Percentage Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "%", "Percent of values & changes"),
        NinjaActivity(36, "fraction_challenge", "Fraction Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "a/b", "Simplified fraction operations"),
        NinjaActivity(37, "decimal_challenge", "Decimal Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "0.5", "Precision decimal arithmetic"),
        NinjaActivity(38, "square_and_cube", "Square and Cube", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "x³", "Powers of 2 and 3 mastery"),
        NinjaActivity(39, "square_root", "Square Root", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "√x", "Instant square root recognition"),
        NinjaActivity(40, "bodmas_challenge", "BODMAS Challenge", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "()", "Strict order-of-operations drills"),
        NinjaActivity(41, "mental_maths", "Mental Maths", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "🧠", "Multi-step mental calculations"),
        NinjaActivity(42, "rapid_calculation", "Rapid Calculation", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "⚡", "High-speed mixed arithmetic"),
        NinjaActivity(43, "missing_operator", "Missing Operator", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "+−", "Find the operator that balances"),
        NinjaActivity(44, "math_puzzle", "Math Puzzle", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "x=?", "Solve algebraic & logic equations"),
        NinjaActivity(45, "number_comparison", "Number Comparison", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "<>", "Spot the largest expression fast"),
        NinjaActivity(46, "multiplication_tables", "Multiplication Tables", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "12×", "Times tables up to 30×20"),
        NinjaActivity(47, "profit_and_loss", "Profit and Loss", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "₹%", "CP, SP & profit/loss mastery"),
        NinjaActivity(48, "ratio_and_proportion", "Ratio and Proportion", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "a:b", "Split totals & solve proportions"),
        NinjaActivity(49, "simple_interest", "Simple Interest", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "SI", "Principal, rate & time interest"),
        NinjaActivity(50, "compound_interest", "Compound Interest", NinjaCategory.MATHEMATICS, NinjaEngineKind.QUIZ_CHALLENGE, "CI", "Compounded growth calculations"),

        // D. PUZZLE GAMES (51-65)
        NinjaActivity(51, "sudoku", "Sudoku", NinjaCategory.PUZZLES, NinjaEngineKind.SUDOKU_BOARD, "9⊞", "Playable 4×4 & 6×6 logic grid"),
        NinjaActivity(52, "crossword_puzzle", "Crossword Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.QUIZ_CHALLENGE, "⊞A", "Solve cryptic & classic word clues"),
        NinjaActivity(53, "jigsaw_puzzle", "Jigsaw Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.SLIDING_BOARD, "🧩", "Assemble scrambled mosaic tiles"),
        NinjaActivity(54, "sliding_puzzle", "Sliding Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.SLIDING_BOARD, "◫", "Classic 3×3 & 4×4 tile slider"),
        NinjaActivity(55, "number_puzzle", "Number Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.SLIDING_BOARD, "15", "Order the numbered neon matrix"),
        NinjaActivity(56, "matchstick_puzzle", "Matchstick Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.QUIZ_CHALLENGE, "🔥", "Fix equations by moving 1 stick"),
        NinjaActivity(57, "water_sort_puzzle", "Water Sort Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.WATER_SORT_BOARD, "🧪", "Pour & sort vibrant neon liquids"),
        NinjaActivity(58, "block_puzzle", "Block Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.BLOCK_PUZZLE_BOARD, "🧱", "Fit polyomino blocks & clear lines"),
        NinjaActivity(59, "tangram_puzzle", "Tangram Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "△", "Geometric dissection & area logic"),
        NinjaActivity(60, "maze_challenge", "Maze Challenge", NinjaCategory.PUZZLES, NinjaEngineKind.MAZE_BOARD, "🌀", "Navigate procedural neon labyrinths"),
        NinjaActivity(61, "chess_puzzle", "Chess Puzzle", NinjaCategory.PUZZLES, NinjaEngineKind.QUIZ_CHALLENGE, "♞", "Mate-in-1, forks & chess tactics"),
        NinjaActivity(62, "word_search", "Word Search", NinjaCategory.PUZZLES, NinjaEngineKind.WORD_SEARCH_BOARD, "🔎", "Find hidden words in letter grids"),
        NinjaActivity(63, "connect_the_dots", "Connect the Dots", NinjaCategory.PUZZLES, NinjaEngineKind.CONNECT_DOTS_BOARD, "✦", "Link numbered nodes in order"),
        NinjaActivity(64, "tower_of_hanoi", "Tower of Hanoi", NinjaCategory.PUZZLES, NinjaEngineKind.HANOI_BOARD, "🗼", "Transfer stacked discs to peg 3"),
        NinjaActivity(65, "rubiks_cube", "Rubik's Cube Challenge", NinjaCategory.PUZZLES, NinjaEngineKind.RUBIK_SLICE_BOARD, "🧊", "Shift rows & columns to align colors"),

        // E. VISUAL INTELLIGENCE (66-75)
        NinjaActivity(66, "shape_recognition", "Shape Recognition", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "⬡", "Identify polygons & geometric forms"),
        NinjaActivity(67, "color_recognition", "Color Recognition", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "🌈", "Detect subtle hue & shade matches"),
        NinjaActivity(68, "find_the_difference", "Find the Difference", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_GRID_TAP, "👀", "Tap the odd cell in the symbol grid"),
        NinjaActivity(69, "find_hidden_objects", "Find Hidden Objects", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_GRID_TAP, "🔍", "Spot hidden target icons quickly"),
        NinjaActivity(70, "pattern_recognition", "Pattern Recognition", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "❖", "Predict the next visual matrix"),
        NinjaActivity(71, "mirror_image", "Mirror Image", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "🪞", "Identify horizontal/vertical reflections"),
        NinjaActivity(72, "rotation_challenge", "Rotation Challenge", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "↻", "Mentally rotate 90°/180°/270° grids"),
        NinjaActivity(73, "image_completion", "Image Completion", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "◰", "Find the missing symmetric tile"),
        NinjaActivity(74, "spatial_awareness", "Spatial Awareness", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "🧊", "3D cube count & folded views"),
        NinjaActivity(75, "shape_matching", "Shape Matching", NinjaCategory.VISUAL, NinjaEngineKind.VISUAL_CANVAS_QUIZ, "◇", "Match exact composite silhouettes"),

        // F. FOCUS & CONCENTRATION (76-85)
        NinjaActivity(76, "reaction_time_test", "Reaction Time Test", NinjaCategory.FOCUS, NinjaEngineKind.REACTION_TEST, "⚡", "Millisecond green-flash reflex test"),
        NinjaActivity(77, "focus_challenge", "Focus Challenge", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "🎯", "Lock onto target orbs, ignore decoys"),
        NinjaActivity(78, "target_tracking", "Target Tracking", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "📡", "Tap moving high-speed neon targets"),
        NinjaActivity(79, "stroop_test", "Stroop Test", NinjaCategory.FOCUS, NinjaEngineKind.STROOP_ARENA, "🎨", "Pick the INK color, resist the word"),
        NinjaActivity(80, "attention_test", "Attention Test", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "👁", "Tap only exact matching target badges"),
        NinjaActivity(81, "quick_tap_challenge", "Quick Tap Challenge", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "👆", "Lightning-fast multi-target blitz"),
        NinjaActivity(82, "color_switching", "Color Switching", NinjaCategory.FOCUS, NinjaEngineKind.STROOP_ARENA, "🔀", "Adapt live between Word & Ink rules"),
        NinjaActivity(83, "distraction_test", "Distraction Test", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "🛡", "Strike gold targets amid red decoys"),
        NinjaActivity(84, "follow_the_sequence", "Follow the Sequence", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "1→9", "Tap numbered nodes 1 to N in order"),
        NinjaActivity(85, "moving_object_tracking", "Moving Object Tracking", NinjaCategory.FOCUS, NinjaEngineKind.TARGET_ARENA, "🛸", "Track drifting targets across space"),

        // G. WORD & LANGUAGE GAMES (86-95)
        NinjaActivity(86, "word_scramble", "Word Scramble", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "🔀", "Unscramble jumbled letters fast"),
        NinjaActivity(87, "spelling_challenge", "Spelling Challenge", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "✓Ab", "Spot the accurately spelled word"),
        NinjaActivity(88, "vocabulary_test", "Vocabulary Test", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "📖", "Master crisp word definitions"),
        NinjaActivity(89, "synonyms_antonyms", "Synonyms & Antonyms", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "⇄", "Match closest & opposite meanings"),
        NinjaActivity(90, "missing_letters", "Missing Letters", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "A_C", "Complete words with missing blanks"),
        NinjaActivity(91, "word_formation", "Word Formation", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "🧱", "Build valid words from letter pools"),
        NinjaActivity(92, "anagram_challenge", "Anagram Challenge", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "♻", "Discover true letter-rearrangements"),
        NinjaActivity(93, "guess_the_word", "Guess the Word", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "💡", "Solve sharp word riddles & clues"),
        NinjaActivity(94, "sentence_formation", "Sentence Formation", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "✍", "Pick grammatically flawless sentences"),
        NinjaActivity(95, "english_quiz", "English Quiz", NinjaCategory.WORD_LANGUAGE, NinjaEngineKind.QUIZ_CHALLENGE, "🎓", "Idioms, tenses, grammar & usage"),

        // H. SCIENCE & GENERAL KNOWLEDGE (96-105)
        NinjaActivity(96, "science_quiz", "Science Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🔬", "Core scientific principles & facts"),
        NinjaActivity(97, "physics_challenge", "Physics Challenge", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "⚛", "Forces, light, energy & cosmos"),
        NinjaActivity(98, "chemistry_quiz", "Chemistry Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "⚗", "Elements, formulas & reactions"),
        NinjaActivity(99, "biology_quiz", "Biology Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🧬", "Human body, cells & nature"),
        NinjaActivity(100, "general_knowledge", "General Knowledge", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🌐", "Essential world & India GK"),
        NinjaActivity(101, "geography_quiz", "Geography Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🗺", "Capitals, rivers, peaks & oceans"),
        NinjaActivity(102, "history_quiz", "History Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🏛", "Civilizations, empires & milestones"),
        NinjaActivity(103, "computer_knowledge", "Computer Knowledge", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "💻", "Hardware, OS, networks & AI"),
        NinjaActivity(104, "world_facts", "World Facts", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🌍", "Records, wonders & global trivia"),
        NinjaActivity(105, "brain_science_quiz", "Brain Science Quiz", NinjaCategory.SCIENCE_GK, NinjaEngineKind.QUIZ_CHALLENGE, "🧠", "Neuroscience, neurons & cognition"),

        // I. SPECIAL NINJA CHALLENGES (106-115)
        NinjaActivity(106, "ninja_survival", "Ninja Survival Challenge", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "☠", "1 wrong answer ends the streak"),
        NinjaActivity(107, "ultimate_brain_battle", "Ultimate Brain Battle", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "⚔", "All-category race vs Cyber Sensei"),
        NinjaActivity(108, "sixty_second_challenge", "60-Second Challenge", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "⏱", "60s non-stop brain blitz"),
        NinjaActivity(109, "impossible_puzzle", "Impossible Puzzle", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "💀", "Ninja Master extreme logic traps"),
        NinjaActivity(110, "master_memory_challenge", "Master Memory Challenge", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.MEMORIZE_RECALL, "👁", "Extreme multi-item memory gauntlet"),
        NinjaActivity(111, "speed_calculation", "Speed Calculation", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "🚀", "Rapid-fire mental math sprint"),
        NinjaActivity(112, "ultimate_iq_challenge", "Ultimate IQ Challenge", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "💎", "15-question IQ & logic benchmark"),
        NinjaActivity(113, "daily_ninja_mission", "Daily Ninja Mission", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "📅", "Seeded daily mission for 2× rewards"),
        NinjaActivity(114, "endless_brain_mode", "Endless Brain Mode", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "∞", "Infinite cross-category brain flow"),
        NinjaActivity(115, "boss_level_challenge", "Boss Level Challenge", NinjaCategory.SPECIAL_NINJA, NinjaEngineKind.QUIZ_CHALLENGE, "👹", "Defeat Cyber Shogun X with precision"),
    )

    val byId: Map<String, NinjaActivity> = allActivities.associateBy { it.id }

    fun activitiesForCategory(category: NinjaCategory): List<NinjaActivity> =
        allActivities.filter { it.category == category }
}
