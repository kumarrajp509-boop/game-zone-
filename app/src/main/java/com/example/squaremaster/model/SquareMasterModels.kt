package com.example.squaremaster.model

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class SquareLevelTier(
    val title: String,
    val range: IntRange,
    val rangeLabel: String,
    val accentColor: Color,
) {
    BEGINNER("Beginner", 1..20, "1–20", Color(0xFF2EE58D)),
    EASY("Easy", 21..40, "21–40", Color(0xFF00E5FF)),
    MEDIUM("Medium", 41..60, "41–60", Color(0xFF4D96FF)),
    HARD("Hard", 61..80, "61–80", Color(0xFFB388FF)),
    EXPERT("Expert", 81..100, "81–100", Color(0xFFFF6EC7));

    companion object {
        fun forNumber(n: Int): SquareLevelTier =
            entries.firstOrNull { n in it.range } ?: BEGINNER
    }
}

enum class SquareLearnFilter(val label: String) {
    ALL("All 1–100"),
    BEGINNER("1–20"),
    EASY("21–40"),
    MEDIUM("41–60"),
    HARD("61–80"),
    EXPERT("81–100"),
    FAVORITES("Favorites"),
}

enum class SquareAppTab(val label: String) {
    LEARN("Learn"),
    PRACTICE("Practice"),
    TEST("Test"),
}

data class SquareEntry(
    val number: Int,
    val square: Int,
    val tier: SquareLevelTier,
) {
    val formulaText: String get() = "$number² = $square"
    val multiplicationText: String get() = "$number × $number"
    val fullCopySquareText: String get() = "$number² = $number × $number = $square"
    val answerText: String get() = square.toString()

    fun buildExplanation(): String {
        val base = "$number² = $number × $number = $square."
        val trick = when {
            number == 100 -> "Shortcut: 100 × 100 adds two zeros twice → 10,000."
            number % 10 == 0 -> {
                val d = number / 10
                "Shortcut: ${d}² = ${d * d}, then append 00 → $square."
            }
            number % 10 == 5 && number > 5 -> {
                val a = number / 10
                "Ending-in-5 Trick: $a × ${a + 1} = ${a * (a + 1)}, then append 25 → $square."
            }
            number in 90..99 -> {
                val diff = 100 - number
                "Near-100 Trick: ($number − $diff) = ${number - diff}, and $diff² = ${diff * diff} → $square."
            }
            number in 41..59 -> {
                val diff = number - 50
                val left = 25 + diff
                val right = diff * diff
                val sign = if (diff >= 0) "+ $diff" else "− ${-diff}"
                "Near-50 Trick: (25 $sign) = $left and (${kotlin.math.abs(diff)})² = $right → $square."
            }
            number > 10 -> {
                val tens = (number / 10) * 10
                val ones = number % 10
                "Split Trick: ($tens + $ones)² = ${tens * tens} + ${2 * tens * ones} + ${ones * ones} = $square."
            }
            else -> "Multiply $number by itself: $number × $number = $square."
        }
        return "$base\n$trick"
    }
}

object SquareCatalog {
    /** Exact, mathematically generated 1 to 100 square table with zero missing or duplicate numbers. */
    val allEntries: List<SquareEntry> = (1..100).map { n ->
        SquareEntry(
            number = n,
            square = n * n,
            tier = SquareLevelTier.forNumber(n),
        )
    }

    fun entryFor(number: Int): SquareEntry =
        allEntries[(number - 1).coerceIn(0, 99)]
}

data class SquareQuestion(
    val id: String,
    val entry: SquareEntry,
    val options: List<Int>,
    val correctIndex: Int,
)

object SquareQuestionGenerator {

    fun createQuestion(
        number: Int,
        rng: Random = Random.Default,
        idPrefix: String = "sq",
    ): SquareQuestion {
        val entry = SquareCatalog.entryFor(number)
        val correct = entry.square
        val distractors = LinkedHashSet<Int>()

        val candidates = buildList {
            if (number > 1) add((number - 1) * (number - 1))
            if (number < 100) add((number + 1) * (number + 1))
            if (number > 2) add((number - 2) * (number - 2))
            if (number < 99) add((number + 2) * (number + 2))
            add(correct + 10)
            add((correct - 10).coerceAtLeast(1))
            add(correct + 20)
            add((correct - 20).coerceAtLeast(1))
            add(correct + number)
            add((correct - number).coerceAtLeast(1))
            add(correct + 100)
            if (correct > 100) add(correct - 100)
            add(number * 2)
            add(correct + 2)
            add((correct - 2).coerceAtLeast(1))
        }.filter { it > 0 && it != correct }.distinct().shuffled(rng)

        for (c in candidates) {
            if (distractors.size >= 3) break
            distractors.add(c)
        }
        var fallback = correct + 3
        while (distractors.size < 3) {
            if (fallback != correct && fallback > 0) distractors.add(fallback)
            fallback += 3
        }

        val allOptions = (distractors.take(3) + correct).shuffled(rng)
        val correctIdx = allOptions.indexOf(correct)
        return SquareQuestion(
            id = "${idPrefix}_${number}_${rng.nextInt(100000)}",
            entry = entry,
            options = allOptions,
            correctIndex = correctIdx,
        )
    }

    fun buildQuestionDeck(
        range: IntRange,
        count: Int,
        seed: Long = System.nanoTime(),
    ): List<SquareQuestion> {
        val rng = Random(seed)
        val pool = range.toList()
        val chosenNumbers = mutableListOf<Int>()
        while (chosenNumbers.size < count) {
            chosenNumbers.addAll(pool.shuffled(rng))
        }
        return chosenNumbers.take(count).mapIndexed { idx, num ->
            createQuestion(number = num, rng = rng, idPrefix = "q$idx")
        }
    }

    fun buildDailyChallengeDeck(todayDateKey: String): List<SquareQuestion> {
        val seed = todayDateKey.hashCode().toLong() * 41L + 9973L
        val rng = Random(seed)
        // Pick 3 numbers from each of the 5 tiers = balanced 15-question daily square challenge
        val numbers = SquareLevelTier.entries.flatMap { tier ->
            tier.range.toList().shuffled(rng).take(3)
        }.shuffled(rng)
        return numbers.mapIndexed { idx, n ->
            createQuestion(number = n, rng = rng, idPrefix = "daily_$idx")
        }
    }
}

data class SquarePracticeState(
    val selectedTier: SquareLevelTier? = null, // null = All 1..100
    val currentQuestion: SquareQuestion = SquareQuestionGenerator.createQuestion(12),
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val streak: Int = 0,
    val bestRunStreak: Int = 0,
    val correctCount: Int = 0,
    val totalAnswered: Int = 0,
) {
    val isRevealed: Boolean get() = selectedOptionIndex != null
    val accuracyPercent: Int
        get() = if (totalAnswered <= 0) 0 else ((correctCount * 100f) / totalAnswered).toInt()
}

data class SquareTestAnswerRecord(
    val question: SquareQuestion,
    val selectedOptionIndex: Int?, // null = timed out
    val isCorrect: Boolean,
    val isTimedOut: Boolean,
)

data class SquareTestState(
    val isDailyChallenge: Boolean = false,
    val title: String = "Square Test",
    val questionCount: Int = 10,
    val selectedTier: SquareLevelTier? = null,
    val questions: List<SquareQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 15,
    val selectedOptionIndex: Int? = null,
    val isTimedOut: Boolean = false,
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val timedOutCount: Int = 0,
    val records: List<SquareTestAnswerRecord> = emptyList(),
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
) {
    val currentQuestion: SquareQuestion? get() = questions.getOrNull(currentIndex)
    val isRevealed: Boolean get() = selectedOptionIndex != null || isTimedOut
    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100f) / questions.size).toInt()
}

data class SquareMasterSettings(
    val soundEnabled: Boolean = true,
    val isDarkMode: Boolean = true,
)

data class SquareMasterProfile(
    val learnedNumbers: Set<Int> = emptySet(),
    val favoriteNumbers: Set<Int> = emptySet(),
    val lastStudiedNumber: Int = 1,
    val practiceBestScore: Int = 0,
    val testBestScore: Int = 0,
    val testBestAccuracy: Int = 0,
    val totalCorrect: Int = 0,
    val totalAttempted: Int = 0,
    val completedDailyDates: Set<String> = emptySet(),
    val dailyStreak: Int = 0,
) {
    val learnedPercent: Int get() = learnedNumbers.size.coerceIn(0, 100)
    val nextRecommendedNumber: Int
        get() = (1..100).firstOrNull { it !in learnedNumbers } ?: lastStudiedNumber.coerceIn(1, 100)
}

data class SquareMasterUiState(
    val isLoaded: Boolean = false,
    val activeTab: SquareAppTab = SquareAppTab.LEARN,
    val learnFilter: SquareLearnFilter = SquareLearnFilter.ALL,
    val searchQuery: String = "",
    val detailNumber: Int? = null,
    val selectedTestLength: Int = 10,
    val selectedTestTier: SquareLevelTier? = null,
    val profile: SquareMasterProfile = SquareMasterProfile(),
    val settings: SquareMasterSettings = SquareMasterSettings(),
    val practice: SquarePracticeState = SquarePracticeState(),
    val activeTest: SquareTestState? = null,
    val todayDateKey: String = "",
    val toastMessage: String? = null,
) {
    val isDailyCompletedToday: Boolean
        get() = todayDateKey.isNotBlank() && todayDateKey in profile.completedDailyDates
}
