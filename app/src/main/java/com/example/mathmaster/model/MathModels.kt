package com.example.mathmaster.model

import androidx.compose.ui.graphics.Color

const val MATH_PER_QUESTION_SECONDS = 20

enum class MathCategory(
    val title: String,
    val jsonTopicName: String,
    val shortSymbol: String,
    val accentHex: Long,
    val isExamTopic: Boolean = false,
) {
    ADDITION("Addition", "Addition", "+", 0xFF00E5FF),
    SUBTRACTION("Subtraction", "Subtraction", "−", 0xFF38BDF8),
    MULTIPLICATION("Multiplication", "Multiplication", "×", 0xFFC048FF),
    DIVISION("Division", "Division", "÷", 0xFFE040FB),
    PERCENTAGE("Percentage", "Percentage", "%", 0xFFFFC928, isExamTopic = true),
    PROFIT_LOSS("Profit & Loss", "Profit and Loss", "₹%", 0xFFFB7185, isExamTopic = true),
    RATIO_PROPORTION("Ratio & Proportion", "Ratio and Proportion", "a:b", 0xFFFBBF24, isExamTopic = true),
    AVERAGE("Average", "Average", "x̄", 0xFF2DD4BF, isExamTopic = true),
    SIMPLE_INTEREST("Simple Interest", "Simple Interest", "SI", 0xFF818CF8, isExamTopic = true),
    COMPOUND_INTEREST("Compound Interest", "Compound Interest", "CI", 0xFFC084FC, isExamTopic = true),
    HCF("HCF", "HCF", "HCF", 0xFF34D399, isExamTopic = true),
    LCM("LCM", "LCM", "LCM", 0xFF22D3EE, isExamTopic = true),
    FRACTIONS("Fractions", "Fractions", "a/b", 0xFF60A5FA, isExamTopic = true),
    DECIMALS("Decimals", "Decimals", "0.5", 0xFF38BDF8),
    ALGEBRA("Algebra", "Algebra", "x+y", 0xFFA78BFA, isExamTopic = true),
    GEOMETRY("Geometry", "Geometry", "△○", 0xFFF472B6, isExamTopic = true),
    MENSURATION("Mensuration", "Mensuration", "Area", 0xFFFB923C, isExamTopic = true),
    SPEED_TIME_DISTANCE("Speed Time Distance", "Speed Time Distance", "km/h", 0xFF00E5FF, isExamTopic = true),
    TIME_WORK("Time & Work", "Time and Work", "W/T", 0xFF10D978, isExamTopic = true),
    NUMBER_SERIES("Number Series", "Number Series", "1,2…", 0xFF38BDF8, isExamTopic = true),
    PROBABILITY("Probability", "Probability", "P(E)", 0xFFC048FF, isExamTopic = true),
    TRIGONOMETRY("Trigonometry", "Trigonometry", "sinθ", 0xFFE879F9, isExamTopic = true),
    BODMAS("BODMAS", "BODMAS", "( )", 0xFF10D978, isExamTopic = true),
    AGE_PROBLEMS("Age Problems", "Age Problems", "Age", 0xFFFFB74D, isExamTopic = true),
    DATA_INTERPRETATION("Data Interpretation", "Data Interpretation", "DI", 0xFF2DD4BF, isExamTopic = true),
    MIXED("Mixed (All 25)", "Mixed", "∑", 0xFFFFD54F, isExamTopic = true);

    val accentColor: Color get() = Color(accentHex)

    companion object {
        val concreteCategories: List<MathCategory> = entries.filter { it != MIXED }
        val examCategories: List<MathCategory> = entries.filter { it.isExamTopic && it != MIXED }

        private val byJsonTopic: Map<String, MathCategory> =
            concreteCategories.associateBy { it.jsonTopicName.lowercase() }

        fun fromJsonTopic(topic: String): MathCategory? =
            byJsonTopic[topic.trim().lowercase()]
    }
}

enum class MathDifficulty(
    val label: String,
    val jsonDifficultyName: String,
    val subtitle: String,
    val expectedQuestionCount: Int,
    val scoreMultiplier: Float,
    val perQuestionSeconds: Int,
    val aiMinSolveMs: Long,
    val aiMaxSolveMs: Long,
    val aiAccuracy: Float,
    val accentHex: Long,
) {
    EASY(
        label = "Easy",
        jsonDifficultyName = "Easy",
        subtitle = "350 Qs • Basic calculations",
        expectedQuestionCount = 350,
        scoreMultiplier = 1.0f,
        perQuestionSeconds = MATH_PER_QUESTION_SECONDS,
        aiMinSolveMs = 4200L,
        aiMaxSolveMs = 6800L,
        aiAccuracy = 0.74f,
        accentHex = 0xFF10D978,
    ),
    MODERATE(
        label = "Moderate",
        jsonDifficultyName = "Moderate",
        subtitle = "350 Qs • Competitive exam level",
        expectedQuestionCount = 350,
        scoreMultiplier = 1.5f,
        perQuestionSeconds = MATH_PER_QUESTION_SECONDS,
        aiMinSolveMs = 3100L,
        aiMaxSolveMs = 5200L,
        aiAccuracy = 0.85f,
        accentHex = 0xFF00E5FF,
    ),
    HARD(
        label = "Hard",
        jsonDifficultyName = "Hard",
        subtitle = "300 Qs • Advanced & logical",
        expectedQuestionCount = 300,
        scoreMultiplier = 2.25f,
        perQuestionSeconds = MATH_PER_QUESTION_SECONDS,
        aiMinSolveMs = 2200L,
        aiMaxSolveMs = 4100L,
        aiAccuracy = 0.92f,
        accentHex = 0xFFC048FF,
    );

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun fromJsonDifficulty(raw: String): MathDifficulty? = when (raw.trim().lowercase()) {
            "easy" -> EASY
            "moderate", "medium" -> MODERATE
            "hard" -> HARD
            else -> null
        }
    }
}

enum class MathQuizLength(
    val questionCount: Int,
    val label: String,
) {
    Q10(10, "10 Qs"),
    Q20(20, "20 Qs"),
    Q50(50, "50 Qs"),
    Q100(100, "100 Qs"),
}

enum class MathGameMode(
    val title: String,
    val subtitle: String,
    val questionLimit: Int?, // null = uses selected quiz length or unlimited
    val usesSelectedQuizLength: Boolean = false,
    val totalTimeSeconds: Int? = null,
    val usesPerQuestionTimer: Boolean = true,
) {
    QUIZ_CHALLENGE(
        title = "Question Quiz",
        subtitle = "10 / 20 / 50 / 100 Qs • 20s/Q",
        questionLimit = null,
        usesSelectedQuizLength = true,
        usesPerQuestionTimer = true,
    ),
    MIXED_CHALLENGE(
        title = "Mixed Math",
        subtitle = "All 25 topics mixed • 20s/Q",
        questionLimit = null,
        usesSelectedQuizLength = true,
        usesPerQuestionTimer = true,
    ),
    SPEED_CALCULATION(
        title = "Speed Challenge",
        subtitle = "20s/Q • 90s rapid sprint",
        questionLimit = null,
        usesSelectedQuizLength = false,
        totalTimeSeconds = 90,
        usesPerQuestionTimer = true,
    ),
    PRACTICE(
        title = "Unlimited Practice",
        subtitle = "1000 Q bank • optional 20s/Q",
        questionLimit = null,
        usesSelectedQuizLength = false,
        usesPerQuestionTimer = false,
    ),
    DAILY_CHALLENGE(
        title = "Daily Challenge",
        subtitle = "15 daily bank Qs • 20s/Q",
        questionLimit = 15,
        usesSelectedQuizLength = false,
        usesPerQuestionTimer = true,
    ),
    SURVIVAL(
        title = "Survival Mode",
        subtitle = "20s/Q • 1 mistake ends run",
        questionLimit = null,
        usesSelectedQuizLength = false,
        usesPerQuestionTimer = true,
    ),
    AI_CHALLENGE(
        title = "AI Challenge",
        subtitle = "10-Q race vs AI Bot • 20s/Q",
        questionLimit = 10,
        usesSelectedQuizLength = false,
        usesPerQuestionTimer = true,
    ),
    MULTIPLAYER(
        title = "Multiplayer 2P",
        subtitle = "10-Q 2P duel • 20s/Q",
        questionLimit = 10,
        usesSelectedQuizLength = false,
        usesPerQuestionTimer = true,
    ),
}

enum class InputStyle {
    MCQ_4,
    KEYBOARD_NUMPAD,
}

enum class MathThemePreset(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val bgTopHex: Long,
    val bgBottomHex: Long,
) {
    NEON_CYBER("Neon Cyber", 0xFF00E5FF, 0xFFC048FF, 0xFF071026, 0xFF03050B),
    PLASMA_VIOLET("Plasma Violet", 0xFFE040FB, 0xFF38BDF8, 0xFF140928, 0xFF05030D),
    EMERALD_MATRIX("Emerald Matrix", 0xFF10D978, 0xFF00E5FF, 0xFF051C16, 0xFF020807),
    SOLAR_GOLD("Solar Gold", 0xFFFFD54F, 0xFFFF6B6B, 0xFF1E1409, 0xFF080503);

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val bgTop: Color get() = Color(bgTopHex)
    val bgBottom: Color get() = Color(bgBottomHex)
}

data class MathQuestion(
    val id: String,
    val category: MathCategory,
    val difficulty: MathDifficulty,
    val prompt: String,
    val subLabel: String = "",
    val correctAnswer: String,
    val options: List<String>,
    val correctOptionIndex: Int = options.indexOf(correctAnswer).coerceAtLeast(0),
    val hint: String,
    val explanation: String,
) {
    val supportsDirectNumpad: Boolean
        get() = correctAnswer.trim().matches(Regex("^-?[0-9]+([./][0-9]+)?$"))
}

data class AnsweredRecord(
    val bankId: String,
    val prompt: String,
    val category: MathCategory,
    val difficulty: MathDifficulty,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val wasSkipped: Boolean = false,
    val timeTakenMs: Long,
    val pointsEarned: Int,
    val explanation: String,
)

data class LifelineState(
    val fiftyFiftyLeft: Int = 3,
    val hintLeft: Int = 5,
    val skipLeft: Int = 5,
    val eliminatedOptions: Set<String> = emptySet(),
    val revealedHint: String? = null,
)

data class TopicStat(
    val attempted: Int = 0,
    val correct: Int = 0,
) {
    val wrong: Int get() = (attempted - correct).coerceAtLeast(0)
    val accuracyPercent: Int
        get() = if (attempted == 0) 0 else ((correct * 100f) / attempted).toInt()
}

data class MathRunRecord(
    val id: String,
    val timestampMillis: Long,
    val mode: MathGameMode,
    val difficulty: MathDifficulty,
    val category: MathCategory,
    val score: Int,
    val correctCount: Int,
    val totalAttempted: Int,
    val bestStreak: Int,
    val avgSolveMs: Long,
)

data class MathAchievement(
    val id: String,
    val title: String,
    val description: String,
    val badgeEmoji: String,
    val target: Int,
    val progress: Int,
) {
    val isUnlocked: Boolean get() = progress >= target
}

data class MathSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val defaultInputStyle: InputStyle = InputStyle.MCQ_4,
    val themePreset: MathThemePreset = MathThemePreset.NEON_CYBER,
)

data class MathProfile(
    val totalGamesPlayed: Int = 0,
    val totalCorrect: Int = 0,
    val totalIncorrect: Int = 0,
    val totalSolveTimeMs: Long = 0L,
    val highestScore: Int = 0,
    val bestStreak: Int = 0,
    val xp: Int = 0,
    val coins: Int = 100,
    val dailyLoginStreak: Int = 0,
    val lastDailyLoginEpochDay: Long = -1L,
    val lastDailyChallengeEpochDay: Long = -1L,
    val dailyChallengesCompleted: Int = 0,
    val aiWinsCount: Int = 0,
    val topicStats: Map<MathCategory, TopicStat> = emptyMap(),
    val difficultyStats: Map<MathDifficulty, TopicStat> = emptyMap(),
    val uniqueSolvedIds: Set<String> = emptySet(),
) {
    val level: Int get() = (xp / 250) + 1
    val xpIntoLevel: Int get() = xp % 250
    val xpPerLevel: Int get() = 250
    val totalAnswered: Int get() = totalCorrect + totalIncorrect
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
    val avgSolveSeconds: Double
        get() = if (totalAnswered == 0) 0.0 else (totalSolveTimeMs.toDouble() / totalAnswered) / 1000.0

    fun strongestTopic(): Pair<MathCategory, TopicStat>? =
        topicStats.entries
            .filter { it.key != MathCategory.MIXED && it.value.attempted >= 2 }
            .maxByOrNull { it.value.accuracyPercent * 1000 + it.value.correct }
            ?.toPair()

    fun weakestTopic(): Pair<MathCategory, TopicStat>? =
        topicStats.entries
            .filter { it.key != MathCategory.MIXED && it.value.attempted >= 2 }
            .minByOrNull { it.value.accuracyPercent * 1000 - it.value.attempted }
            ?.toPair()
}

data class AnswerFeedback(
    val selectedOption: String,
    val isCorrect: Boolean,
    val pointsDelta: Int,
    val fastBonus: Int,
    val message: String,
    val correctAnswer: String,
    val explanation: String,
    val isFinalQuestionOrEnd: Boolean = false,
)

data class MultiplayerTurnSummary(
    val player1Score: Int = 0,
    val player1Correct: Int = 0,
    val player1AvgMs: Long = 0L,
    val currentPlayerNumber: Int = 1,
    val waitingForPlayer2Handoff: Boolean = false,
)

data class AiRaceState(
    val aiName: String = "Quantum AI",
    val aiScore: Int = 0,
    val aiSolvedCount: Int = 0,
    val aiCorrectCount: Int = 0,
)

data class MathSessionState(
    val mode: MathGameMode,
    val category: MathCategory,
    val difficulty: MathDifficulty,
    val inputStyle: InputStyle,
    val currentQuestion: MathQuestion,
    val previousQuestionSummary: String? = null,
    val questionNumber: Int = 1,
    val targetQuestionCount: Int? = null, // e.g., 10, 20, 50, 100, or null for unlimited
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val comboMultiplier: Float = 1.0f,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val skippedCount: Int = 0,
    val fastBonusTotal: Int = 0,
    val remainingSeconds: Int = 0,
    val maxTimerSeconds: Int = 0,
    val questionRemainingSeconds: Int = MATH_PER_QUESTION_SECONDS,
    val maxQuestionTimerSeconds: Int = MATH_PER_QUESTION_SECONDS,
    val perQuestionTimerEnabled: Boolean = true,
    val elapsedMs: Long = 0L,
    val questionStartedAtMs: Long = System.currentTimeMillis(),
    val typedInput: String = "",
    val lifelines: LifelineState = LifelineState(),
    val feedback: AnswerFeedback? = null,
    val answeredRecords: List<AnsweredRecord> = emptyList(),
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val isNewPersonalBest: Boolean = false,
    val multiplayer: MultiplayerTurnSummary? = null,
    val aiRace: AiRaceState? = null,
) {
    val totalAttempted: Int get() = correctCount + incorrectCount
    val accuracyPercent: Int
        get() = if (totalAttempted == 0) 0 else ((correctCount * 100f) / totalAttempted).toInt()
    val avgSolveMs: Long
        get() = if (answeredRecords.isEmpty()) 0L else answeredRecords.map { it.timeTakenMs }.average().toLong()
    val quizProgressFraction: Float
        get() = targetQuestionCount?.let { target ->
            if (target <= 0) 0f else (questionNumber.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        } ?: 0f
}
