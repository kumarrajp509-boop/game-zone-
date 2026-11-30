package com.example.arrowpuzzle.model

import androidx.compose.ui.graphics.Color

enum class ArrowDir(val dr: Int, val dc: Int) {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    val opposite: ArrowDir
        get() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
}

enum class ArrowDifficulty(
    val title: String,
    val shortLabel: String,
    val levelStart: Int,
    val levelEnd: Int,
    val accentHex: Long,
    val description: String,
) {
    EASY("Easy Mode", "Easy", 1, 150, 0xFF10B981, "5–15 arrows • Relaxed paths & helpful hints"),
    MODERATE("Moderate Mode", "Moderate", 151, 350, 0xFF3B82F6, "15–40 arrows • Strategic paths & animal silhouettes"),
    HARD("Hard Mode", "Hard", 351, 500, 0xFFEF4444, "40–100+ arrows • Intricate mazes & master silhouettes");

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun forLevel(level: Int): ArrowDifficulty = when {
            level <= 150 -> EASY
            level <= 350 -> MODERATE
            else -> HARD
        }
    }
}

enum class ArrowTier(
    val title: String,
    val startLevel: Int,
    val endLevel: Int,
    val badgeEmoji: String,
    val accentHex: Long,
) {
    BEGINNER_NINJA("Beginner Ninja", 1, 50, "🥋", 0xFF10B981),
    SMART_PLAYER("Smart Player", 51, 150, "⚡", 0xFF06B6D4),
    PUZZLE_EXPERT("Puzzle Expert", 151, 250, "🧩", 0xFF3B82F6),
    ARROW_MASTER("Arrow Master", 251, 350, "🎯", 0xFF8B5CF6),
    GRANDMASTER("Grandmaster", 351, 450, "🔥", 0xFFF59E0B),
    ULTIMATE_CHAMPION("Ultimate Champion", 451, 500, "👑", 0xFFEF4444);

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun forLevel(level: Int): ArrowTier =
            entries.firstOrNull { level in it.startLevel..it.endLevel } ?: ULTIMATE_CHAMPION
    }
}

enum class ArrowStyle(
    val title: String,
    val shortTitle: String,
    val badge: String,
) {
    CLASSIC_ESCAPE("Classic Arrow Escape", "Classic", "↗"),
    ANIMAL_SHAPE("Animal Shape Puzzle", "Animal", "🦁"),
    NUMBER_SHAPE("Number Shape Puzzle", "Number", "7"),
    ALPHABET_SHAPE("Alphabet Shape Puzzle", "Alphabet", "A"),
    GEOMETRIC_SHAPE("Geometric Shape Puzzle", "Geometry", "◆"),
    CIRCULAR("Circular Arrow Puzzle", "Circular", "◯"),
    SPIRAL("Spiral Arrow Puzzle", "Spiral", "🌀"),
    ZIGZAG("Zigzag Arrow Puzzle", "Zigzag", "⚡"),
    SYMMETRICAL("Symmetrical Arrow Puzzle", "Symmetry", "❖"),
    MULTI_LAYER("Multi-Layer Arrow Puzzle", "Multi-Layer", "◎"),
    HIDDEN_SHAPE("Hidden Shape Puzzle", "Hidden", "❓"),
    LARGE_MAZE("Large Maze Puzzle", "Maze", "⊞"),
    TIME_CHALLENGE("Time Challenge", "Timed", "⏱"),
    LIMITED_MOVES("Limited Mistake Challenge", "Strict", "❤"),
    REVERSE_DIRECTION("Reverse Direction Challenge", "Reverse", "⟲"),
    DAILY_SPECIAL("Daily Special Puzzle", "Daily", "📅"),
    BOSS_PUZZLE("Boss Puzzle Level", "Boss", "👑"),
}

enum class ArrowAnimal(
    val displayName: String,
    val emoji: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val fact: String,
) {
    LION("Lion", "🦁", 0xFFD97706, 0xFF92400E, 0xFFFBBF24, "King of the savanna with a golden mane"),
    TIGER("Tiger", "🐯", 0xFFEA580C, 0xFF1F2937, 0xFFFDBA74, "Apex striped hunter of the jungle"),
    ELEPHANT("Elephant", "🐘", 0xFF64748B, 0xFF475569, 0xFF38BDF8, "Gentle giant with extraordinary memory"),
    HORSE("Horse", "🐴", 0xFF9A3412, 0xFF7C3AED, 0xFFF59E0B, "Swift, noble runner with flowing mane"),
    DEER("Deer", "🦌", 0xFFB45309, 0xFF78350F, 0xFF34D399, "Graceful woodland sprinter with antlers"),
    DOG("Dog", "🐶", 0xFFC27803, 0xFF78350F, 0xFFEF4444, "Loyal, sharp-eared companion"),
    CAT("Cat", "🐱", 0xFF4B5563, 0xFFEC4899, 0xFF10B981, "Agile feline with laser-sharp focus"),
    RABBIT("Rabbit", "🐰", 0xFF8B5CF6, 0xFFEC4899, 0xFF38BDF8, "Quick-footed leaper with tall ears"),
    BUTTERFLY("Butterfly", "🦋", 0xFF7C3AED, 0xFFEC4899, 0xFF06B6D4, "Symmetrical winged wonder of nature"),
    EAGLE("Eagle", "🦅", 0xFF78350F, 0xFF1E293B, 0xFFF59E0B, "Soaring sky predator with razor vision"),
    PEACOCK("Peacock", "🦚", 0xFF0D9488, 0xFF2563EB, 0xFFF59E0B, "Radiant fanned plumage of emerald & sapphire"),
    PARROT("Parrot", "🦜", 0xFF16A34A, 0xFFEF4444, 0xFFFACC15, "Vibrant tropical mimic of the rainforest"),
    FISH("Fish", "🐠", 0xFF0284C7, 0xFFF97316, 0xFFFACC15, "Gliding reef swimmer in shimmering scales"),
    SHARK("Shark", "🦈", 0xFF334155, 0xFF0EA5E9, 0xFF64748B, "Streamlined apex navigator of the deep"),
    DOLPHIN("Dolphin", "🐬", 0xFF0284C7, 0xFF38BDF8, 0xFF6366F1, "Playful ocean genius leaping over waves"),
    TURTLE("Turtle", "🐢", 0xFF15803D, 0xFF65A30D, 0xFFD97706, "Armored voyager with geometric shell"),
    SNAKE("Snake", "🐍", 0xFF16A34A, 0xFF0F766E, 0xFFEF4444, "Coiled master of sinuous curves"),
    CROCODILE("Crocodile", "🐊", 0xFF166534, 0xFF4D7C0F, 0xFFF59E0B, "Ancient armored river stealth hunter"),
    DINOSAUR("Dinosaur", "🦕", 0xFF059669, 0xFF0D9488, 0xFFF59E0B, "Prehistoric towering titan of the Jurassic"),
    DRAGON("Dragon", "🐉", 0xFFDC2626, 0xFF7C3AED, 0xFFF59E0B, "Mythic winged guardian of fire & skies"),
    OWL("Owl", "🦉", 0xFF92400E, 0xFF4B5563, 0xFFF59E0B, "Wise nocturnal sentinel of the forest"),
    PENGUIN("Penguin", "🐧", 0xFF1E293B, 0xFF0284C7, 0xFFF97316, "Tuxedoed Antarctic torpedo swimmer"),
    MONKEY("Monkey", "🐒", 0xFFA16207, 0xFFD97706, 0xFFEF4444, "Clever canopy acrobat with curling tail"),
    PANDA("Panda", "🐼", 0xFF1F2937, 0xFF10B981, 0xFF64748B, "Iconic black-and-white bamboo guardian"),
    GIRAFFE("Giraffe", "🦒", 0xFFD97706, 0xFF78350F, 0xFFF59E0B, "Tallest scout on Earth reaching the treetops"),
    ZEBRA("Zebra", "🦓", 0xFF1F2937, 0xFF6366F1, 0xFF0EA5E9, "Dazzling striped sprinter of the plains"),
    FOX("Fox", "🦊", 0xFFEA580C, 0xFF9A3412, 0xFF1F2937, "Cunning forest strategist with bushy tail"),
    WOLF("Wolf", "🐺", 0xFF475569, 0xFF1E293B, 0xFF38BDF8, "Pack leader howling under moonlit skies"),
    BEAR("Bear", "🐻", 0xFF78350F, 0xFF92400E, 0xFFD97706, "Mighty mountain guardian of strength"),
    KANGAROO("Kangaroo", "🦘", 0xFFB45309, 0xFFD97706, 0xFFEF4444, "Spring-loaded outback champion jumper");

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentColor: Color get() = Color(accentHex)
}

enum class ArrowBoardTheme(
    val id: String,
    val title: String,
    val boardBgHex: Long,
    val screenBgTopHex: Long,
    val screenBgBottomHex: Long,
    val inkPrimaryHex: Long,
    val isDark: Boolean,
) {
    PURE_WHITE("pure_white", "Crisp Studio White", 0xFFFFFFFF, 0xFFF4F7FC, 0xFFE9EFFA, 0xFF111827, false),
    WARM_PARCHMENT("warm_parchment", "Warm Parchment", 0xFFFBF7EE, 0xFFF3EBDC, 0xFFEAE0CC, 0xFF4A3728, false),
    SOFT_LAVENDER("soft_lavender", "Soft Lavender", 0xFFF5F3FF, 0xFFEDE9FE, 0xFFE4E0FC, 0xFF2E1065, false),
    MIDNIGHT_DOJO("midnight_dojo", "Midnight Neon", 0xFF0A1024, 0xFF070C1D, 0xFF040712, 0xFFF8FAFC, true);

    val boardBg: Color get() = Color(boardBgHex)
    val screenTop: Color get() = Color(screenBgTopHex)
    val screenBottom: Color get() = Color(screenBgBottomHex)
    val inkPrimary: Color get() = Color(inkPrimaryHex)
}

data class GridPoint(val row: Int, val col: Int)

data class ArrowPiece(
    val id: Int,
    val cells: List<GridPoint>, // tail (index 0) .. head (last)
    val exitDir: ArrowDir,      // physical arrowhead direction at cells.last()
    val colorHex: Long,
    val isReverseMode: Boolean = false,
) {
    val head: GridPoint get() = cells.last()
    val tail: GridPoint get() = cells.first()

    /**
     * In normal mode, an arrow moves out from its head in [exitDir].
     * In Reverse Direction Challenge, it escapes out its tail opposite the first segment!
     */
    val activeMoveDir: ArrowDir
        get() = if (!isReverseMode) {
            exitDir
        } else if (cells.size >= 2) {
            val dr = cells[0].row - cells[1].row
            val dc = cells[0].col - cells[1].col
            ArrowDir.entries.firstOrNull { it.dr == dr && it.dc == dc } ?: exitDir.opposite
        } else {
            exitDir.opposite
        }

    val activeExitOrigin: GridPoint
        get() = if (!isReverseMode) head else tail
}

data class ArrowLevelSpec(
    val levelNumber: Int, // 1..500 (or 0 for Daily / -1 for Random)
    val difficulty: ArrowDifficulty,
    val tier: ArrowTier,
    val style: ArrowStyle,
    val animal: ArrowAnimal? = null,
    val shapeLabel: String,
    val gridWidth: Int,
    val gridHeight: Int,
    val targetArrowCount: Int,
    val timeLimitSeconds: Int? = null,
    val maxMistakes: Int = 5,
    val isReverseMode: Boolean = false,
    val isHiddenShape: Boolean = false,
    val seed: Long,
)

data class ArrowPuzzleBoard(
    val spec: ArrowLevelSpec,
    val arrows: List<ArrowPiece>,
    val primaryMask: Set<GridPoint>,
    val secondaryMask: Set<GridPoint>,
)

data class ArrowLevelRecord(
    val stars: Int = 0, // 1..3
    val bestSeconds: Int = 0,
    val bestScore: Int = 0,
)

data class ArrowSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val boardThemeId: String = ArrowBoardTheme.PURE_WHITE.id,
) {
    val boardTheme: ArrowBoardTheme
        get() = ArrowBoardTheme.entries.firstOrNull { it.id == boardThemeId } ?: ArrowBoardTheme.PURE_WHITE
}

data class ArrowAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val progress: Int,
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class ArrowProgressProfile(
    val highestUnlockedLevel: Int = 1,
    val levelRecords: Map<Int, ArrowLevelRecord> = emptyMap(),
    val totalScore: Int = 0,
    val coins: Int = 200,
    val hintsAvailable: Int = 10,
    val totalArrowsCleared: Int = 0,
    val perfectLevelsCount: Int = 0,
    val animalsCompleted: Set<String> = emptySet(),
    val dailyCompletedEpochDays: Set<Long> = emptySet(),
    val randomSolvedCount: Int = 0,
    val fastestClearSeconds: Int = 0,
) {
    val completedCount: Int get() = levelRecords.size
    val totalStars: Int get() = levelRecords.values.sumOf { it.stars }
    val completionPercent: Int get() = ((completedCount * 100f) / 500f).toInt().coerceIn(0, 100)
    val currentTier: ArrowTier get() = ArrowTier.forLevel(highestUnlockedLevel.coerceIn(1, 500))
}
