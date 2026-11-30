package com.example.cubemaster.model

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

enum class CubeLevelTier(
    val tierIndex: Int,
    val title: String,
    val range: IntRange,
    val rangeLabel: String,
    val accentColor: Color,
) {
    BEGINNER(0, "Beginner", 1..20, "1–20", Color(0xFF2EE58D)),
    EASY(1, "Easy", 21..40, "21–40", Color(0xFF00E5FF)),
    MEDIUM(2, "Medium", 41..60, "41–60", Color(0xFF4D96FF)),
    HARD(3, "Hard", 61..80, "61–80", Color(0xFFB388FF)),
    EXPERT(4, "Expert", 81..100, "81–100", Color(0xFFFF6EC7));

    fun nextTier(): CubeLevelTier? = entries.getOrNull(tierIndex + 1)

    companion object {
        fun forNumber(n: Int): CubeLevelTier =
            entries.firstOrNull { n in it.range } ?: BEGINNER

        fun fromIndex(idx: Int): CubeLevelTier =
            entries.getOrNull(idx.coerceIn(0, entries.lastIndex)) ?: BEGINNER
    }
}

enum class CubeAppMode(val label: String) {
    LEARN("Learn"),
    PRACTICE("Practice"),
    QUIZ("Quiz"),
    EXAM("Exam"),
}

enum class CubeLearnFilter(val label: String) {
    ALL("All 1–100"),
    BEGINNER("1–20"),
    EASY("21–40"),
    MEDIUM("41–60"),
    HARD("61–80"),
    EXPERT("81–100"),
    FAVORITES("Favorites"),
}

enum class CubeQuestionType(val label: String, val shortLabel: String) {
    FIND_CUBE("Find the Cube", "Find n³"),
    IDENTIFY_CUBE_VALUE("Identify Cube Value", "Cube Value"),
    FIND_MISSING_NUMBER("Find Missing Number", "Missing ?³"),
    MATCH_NUMBER_CUBE("Match Number & Cube", "Match Pair"),
    IDENTIFY_INCORRECT("Find Incorrect Equation", "Spot Error"),
    RANDOM_MIXED("Random Mixed", "Mixed All"),
}

data class CubeEntry(
    val number: Int,
    val cube: Long,
    val tier: CubeLevelTier,
) {
    val square: Long get() = number.toLong() * number.toLong()
    val formattedCube: String get() = formatCubeNumber(cube)
    val formulaShort: String get() = "$number³ = $cube"
    val multiplicationText: String get() = "$number × $number × $number"
    val fullEquation: String get() = "$number³ = $number × $number × $number = $cube"
    val answerText: String get() = cube.toString()

    fun buildStepByStepSolution(): String {
        val step1 = "Step 1: Multiply $number × $number = $square"
        val step2 = "Step 2: Multiply $square × $number = $cube"
        val trick = when {
            number == 100 -> "Tip: 100³ = (10²)³ = 10⁶ → 1 followed by 6 zeros (1,000,000)."
            number % 10 == 0 -> {
                val d = number / 10
                "Tip: ${d}³ = ${d.toLong() * d * d}, then append 000 → $cube."
            }
            number > 10 -> {
                val a = (number / 10) * 10L
                val b = (number % 10).toLong()
                val a3 = a * a * a
                val mid1 = 3L * a * a * b
                val mid2 = 3L * a * b * b
                val b3 = b * b * b
                "Algebraic check: ($a + $b)³ = $a3 + $mid1 + $mid2 + $b3 = $cube."
            }
            else -> "Formula: $number³ = $number × $number × $number = $cube."
        }
        return "$fullEquation\n$step1\n$step2\n$trick"
    }
}

fun formatCubeNumber(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

object CubeCatalog {
    /** Exact mathematically computed cubes for 1..100 using n * n * n. */
    val allEntries: List<CubeEntry> = (1..100).map { n ->
        val nLong = n.toLong()
        CubeEntry(
            number = n,
            cube = nLong * nLong * nLong,
            tier = CubeLevelTier.forNumber(n),
        )
    }

    fun entryFor(number: Int): CubeEntry =
        allEntries[(number - 1).coerceIn(0, 99)]

    fun cubeOf(number: Int): Long {
        val n = number.toLong()
        return n * n * n
    }
}

data class CubeQuestion(
    val id: String,
    val signature: String,
    val type: CubeQuestionType,
    val targetNumber: Int,
    val prompt: String,
    val highlightExpression: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctAnswerText: String,
    val formulaText: String,
    val stepByStepExplanation: String,
)

object CubeQuestionGenerator {

    private val concreteTypes = listOf(
        CubeQuestionType.FIND_CUBE,
        CubeQuestionType.IDENTIFY_CUBE_VALUE,
        CubeQuestionType.FIND_MISSING_NUMBER,
        CubeQuestionType.MATCH_NUMBER_CUBE,
        CubeQuestionType.IDENTIFY_INCORRECT,
    )

    fun createQuestion(
        number: Int,
        requestedType: CubeQuestionType = CubeQuestionType.FIND_CUBE,
        rng: Random = Random.Default,
        idPrefix: String = "cq",
    ): CubeQuestion {
        val safeNum = number.coerceIn(1, 100)
        val concrete = if (requestedType == CubeQuestionType.RANDOM_MIXED) {
            concreteTypes[rng.nextInt(concreteTypes.size)]
        } else {
            requestedType
        }
        val q = when (concrete) {
            CubeQuestionType.FIND_CUBE -> buildFindCubeQuestion(safeNum, rng, idPrefix)
            CubeQuestionType.IDENTIFY_CUBE_VALUE -> buildIdentifyCubeValueQuestion(safeNum, rng, idPrefix)
            CubeQuestionType.FIND_MISSING_NUMBER -> buildFindMissingNumberQuestion(safeNum, rng, idPrefix)
            CubeQuestionType.MATCH_NUMBER_CUBE -> buildMatchNumberCubeQuestion(safeNum, rng, idPrefix)
            CubeQuestionType.IDENTIFY_INCORRECT -> buildIdentifyIncorrectQuestion(safeNum, rng, idPrefix)
            CubeQuestionType.RANDOM_MIXED -> buildFindCubeQuestion(safeNum, rng, idPrefix)
        }
        return validateQuestion(q)
    }

    private fun buildFindCubeQuestion(n: Int, rng: Random, idPrefix: String): CubeQuestion {
        val entry = CubeCatalog.entryFor(n)
        val correct = entry.cube
        val distractors = generateNumericCubeDistractors(n, correct, rng)
        val rawOptions = (distractors + correct).shuffled(rng)
        val correctIdx = rawOptions.indexOf(correct)
        val formattedOptions = rawOptions.map { it.toString() }
        return CubeQuestion(
            id = "${idPrefix}_fc_${n}_${rng.nextInt(100000)}",
            signature = "FIND_CUBE:$n",
            type = CubeQuestionType.FIND_CUBE,
            targetNumber = n,
            prompt = "Find the cube of $n",
            highlightExpression = "$n³ = ?",
            options = formattedOptions,
            correctIndex = correctIdx,
            correctAnswerText = correct.toString(),
            formulaText = entry.fullEquation,
            stepByStepExplanation = entry.buildStepByStepSolution(),
        )
    }

    private fun buildIdentifyCubeValueQuestion(n: Int, rng: Random, idPrefix: String): CubeQuestion {
        val entry = CubeCatalog.entryFor(n)
        val correct = entry.cube
        val distractors = generateNumericCubeDistractors(n, correct, rng)
        val rawOptions = (distractors + correct).shuffled(rng)
        val correctIdx = rawOptions.indexOf(correct)
        val formattedOptions = rawOptions.map { formatCubeNumber(it) }
        return CubeQuestion(
            id = "${idPrefix}_iv_${n}_${rng.nextInt(100000)}",
            signature = "IDENTIFY_CUBE_VALUE:$n",
            type = CubeQuestionType.IDENTIFY_CUBE_VALUE,
            targetNumber = n,
            prompt = "Identify the exact cube value of $n × $n × $n",
            highlightExpression = "$n × $n × $n",
            options = formattedOptions,
            correctIndex = correctIdx,
            correctAnswerText = formatCubeNumber(correct),
            formulaText = entry.fullEquation,
            stepByStepExplanation = entry.buildStepByStepSolution(),
        )
    }

    private fun buildFindMissingNumberQuestion(n: Int, rng: Random, idPrefix: String): CubeQuestion {
        val entry = CubeCatalog.entryFor(n)
        val distractors = LinkedHashSet<Int>()
        val nearOffsets = listOf(-3, -2, -1, 1, 2, 3, -10, 10, -4, 4, 5, -5).shuffled(rng)
        for (d in nearOffsets) {
            if (distractors.size >= 3) break
            val cand = n + d
            if (cand in 1..100 && cand != n) distractors.add(cand)
        }
        var fb = 1
        while (distractors.size < 3) {
            if (fb != n) distractors.add(fb)
            fb++
        }
        val rawOptions = (distractors.take(3) + n).shuffled(rng)
        val correctIdx = rawOptions.indexOf(n)
        return CubeQuestion(
            id = "${idPrefix}_fm_${n}_${rng.nextInt(100000)}",
            signature = "FIND_MISSING_NUMBER:$n",
            type = CubeQuestionType.FIND_MISSING_NUMBER,
            targetNumber = n,
            prompt = "Find the missing base number",
            highlightExpression = "?³ = ${entry.cube}",
            options = rawOptions.map { it.toString() },
            correctIndex = correctIdx,
            correctAnswerText = n.toString(),
            formulaText = entry.fullEquation,
            stepByStepExplanation = "Since ${entry.fullEquation}, the cube root of ${entry.cube} is $n.\n${entry.buildStepByStepSolution()}",
        )
    }

    private fun buildMatchNumberCubeQuestion(n: Int, rng: Random, idPrefix: String): CubeQuestion {
        val entry = CubeCatalog.entryFor(n)
        val correctEq = "$n³ = ${entry.cube}"
        val wrongPairs = LinkedHashSet<String>()
        val neighborBases = buildList {
            for (delta in listOf(-3, -2, -1, 1, 2, 3, 4, -4, 5, -5)) {
                val b = n + delta
                if (b in 1..100 && b != n) add(b)
            }
        }.shuffled(rng)

        for (base in neighborBases) {
            if (wrongPairs.size >= 3) break
            val realCube = CubeCatalog.cubeOf(base)
            val wrongCube = generateNumericCubeDistractors(base, realCube, rng).first()
            val eq = "$base³ = $wrongCube"
            if (eq != correctEq) wrongPairs.add(eq)
        }
        var fallbackBase = if (n < 97) n + 1 else 2
        while (wrongPairs.size < 3) {
            val realCube = CubeCatalog.cubeOf(fallbackBase)
            val eq = "$fallbackBase³ = ${realCube + 10L}"
            if (eq != correctEq) wrongPairs.add(eq)
            fallbackBase = (fallbackBase % 99) + 1
        }

        val options = (wrongPairs.take(3) + correctEq).shuffled(rng)
        val correctIdx = options.indexOf(correctEq)
        return CubeQuestion(
            id = "${idPrefix}_mc_${n}_${rng.nextInt(100000)}",
            signature = "MATCH_NUMBER_CUBE:$n",
            type = CubeQuestionType.MATCH_NUMBER_CUBE,
            targetNumber = n,
            prompt = "Match the number with its exact cube",
            highlightExpression = "Pick the true cube pair",
            options = options,
            correctIndex = correctIdx,
            correctAnswerText = correctEq,
            formulaText = entry.fullEquation,
            stepByStepExplanation = "Only $correctEq is mathematically accurate.\n${entry.buildStepByStepSolution()}",
        )
    }

    private fun buildIdentifyIncorrectQuestion(n: Int, rng: Random, idPrefix: String): CubeQuestion {
        val entry = CubeCatalog.entryFor(n)
        val realCube = entry.cube
        val wrongCube = generateNumericCubeDistractors(n, realCube, rng).first()
        val incorrectEq = "$n³ = $wrongCube"

        // Pick 3 distinct true equations from nearby numbers in 1..100
        val trueBases = LinkedHashSet<Int>()
        val tierPool = entry.tier.range.filter { it != n }.shuffled(rng)
        for (b in tierPool) {
            if (trueBases.size >= 3) break
            trueBases.add(b)
        }
        var fb = 1
        while (trueBases.size < 3) {
            if (fb != n) trueBases.add(fb)
            fb++
        }
        val trueEquations = trueBases.map { b -> "$b³ = ${CubeCatalog.cubeOf(b)}" }
        val options = (trueEquations + incorrectEq).shuffled(rng)
        val correctIdx = options.indexOf(incorrectEq)

        return CubeQuestion(
            id = "${idPrefix}_ie_${n}_${rng.nextInt(100000)}",
            signature = "IDENTIFY_INCORRECT:$n",
            type = CubeQuestionType.IDENTIFY_INCORRECT,
            targetNumber = n,
            prompt = "Identify the INCORRECT cube equation",
            highlightExpression = "Spot the false equation",
            options = options,
            correctIndex = correctIdx,
            correctAnswerText = incorrectEq,
            formulaText = entry.fullEquation,
            stepByStepExplanation = "$incorrectEq is FALSE because the true value is ${entry.cube}.\n${entry.buildStepByStepSolution()}",
        )
    }

    private fun generateNumericCubeDistractors(n: Int, correct: Long, rng: Random): List<Long> {
        val set = LinkedHashSet<Long>()
        val candidates = buildList {
            if (n > 1) add(CubeCatalog.cubeOf(n - 1))
            if (n < 100) add(CubeCatalog.cubeOf(n + 1))
            if (n > 2) add(CubeCatalog.cubeOf(n - 2))
            if (n < 99) add(CubeCatalog.cubeOf(n + 2))
            // Plausible digit-nearby perturbations (same last digit or tens/hundreds off)
            val stepSmall = when {
                correct < 100L -> 2L
                correct < 1000L -> 10L
                correct < 10_000L -> 100L
                correct < 100_000L -> 1000L
                else -> 10_000L
            }
            add(correct + stepSmall)
            if (correct > stepSmall) add(correct - stepSmall)
            add(correct + stepSmall * 2L)
            if (correct > stepSmall * 2L) add(correct - stepSmall * 2L)
            add(correct + n.toLong() * n.toLong())
            if (correct > n.toLong() * n.toLong()) add(correct - n.toLong() * n.toLong())
            add(correct + 10L)
            if (correct > 10L) add(correct - 10L)
            add(n.toLong() * n.toLong()) // common mistake: n² instead of n³
            add(n.toLong() * 3L) // common mistake: n × 3
            add(correct + 3L)
            if (correct > 3L) add(correct - 3L)
        }.filter { it > 0L && it != correct }.distinct().shuffled(rng)

        for (cand in candidates) {
            if (set.size >= 3) break
            set.add(cand)
        }
        var fallback = correct + 7L
        while (set.size < 3) {
            if (fallback > 0L && fallback != correct) set.add(fallback)
            fallback += 7L
        }
        return set.take(3)
    }

    /**
     * Builds a guaranteed non-repeating deck of [count] validated questions.
     * Never repeats the same question within a quiz.
     */
    fun buildQuizDeck(
        range: IntRange,
        count: Int,
        questionType: CubeQuestionType,
        seed: Long = System.nanoTime(),
    ): List<CubeQuestion> {
        val rng = Random(seed)
        val pool = range.toList()
        val result = mutableListOf<CubeQuestion>()
        val usedSignatures = HashSet<String>()

        if (questionType != CubeQuestionType.RANDOM_MIXED) {
            // Prioritize distinct numbers in range; if count > pool.size, expand cleanly to other numbers in 1..100
            val primaryPool = pool.shuffled(rng)
            val extendedPool = ((1..100).toList() - pool.toSet()).shuffled(rng)
            val allNumbers = primaryPool + extendedPool
            for (num in allNumbers) {
                if (result.size >= count) break
                val q = createQuestion(num, questionType, rng, idPrefix = "q${result.size}")
                if (usedSignatures.add(q.signature)) {
                    result.add(q)
                }
            }
        } else {
            // Mix across all 5 concrete types while maximizing unique numbers first
            val shuffledNums = pool.shuffled(rng)
            val pairs = mutableListOf<Pair<Int, CubeQuestionType>>()
            // Pass 1: each number in range once with rotating/random type
            shuffledNums.forEachIndexed { idx, num ->
                val t = concreteTypes[(idx + rng.nextInt(concreteTypes.size)) % concreteTypes.size]
                pairs.add(num to t)
            }
            // Pass 2 (only needed if count > range.size, e.g., 50Q on a 20-number tier): different types on same range
            if (pairs.size < count) {
                for (t in concreteTypes.shuffled(rng)) {
                    for (num in pool.shuffled(rng)) {
                        if (pairs.size >= count * 2) break
                        pairs.add(num to t)
                    }
                }
            }
            for ((num, t) in pairs) {
                if (result.size >= count) break
                val q = createQuestion(num, t, rng, idPrefix = "q${result.size}")
                if (usedSignatures.add(q.signature)) {
                    result.add(q)
                }
            }
        }
        return result
    }

    fun buildDailyQuizDeck(todayDateKey: String): List<CubeQuestion> {
        val seed = todayDateKey.hashCode().toLong() * 53L + 13337L
        val rng = Random(seed)
        // 3 unique questions from each of the 5 tiers = 15 mixed daily questions
        val result = mutableListOf<CubeQuestion>()
        val usedSigs = HashSet<String>()
        CubeLevelTier.entries.forEachIndexed { tierIdx, tier ->
            val picked = tier.range.toList().shuffled(rng).take(3)
            picked.forEachIndexed { itemIdx, n ->
                val type = concreteTypes[(tierIdx + itemIdx) % concreteTypes.size]
                val q = createQuestion(n, type, rng, idPrefix = "daily_${result.size}")
                if (usedSigs.add(q.signature)) {
                    result.add(q)
                }
            }
        }
        return result.shuffled(rng)
    }

    fun validateQuestion(q: CubeQuestion): CubeQuestion {
        require(q.options.size == 4) { "Question ${q.id} must have exactly 4 options" }
        require(q.options.distinct().size == 4) { "Question ${q.id} has duplicate options: ${q.options}" }
        require(q.correctIndex in 0..3) { "Question ${q.id} has invalid correctIndex: ${q.correctIndex}" }

        if (q.type == CubeQuestionType.IDENTIFY_INCORRECT) {
            var falseCount = 0
            q.options.forEachIndexed { idx, eq ->
                val parts = eq.split("³ = ")
                val base = parts.getOrNull(0)?.trim()?.toIntOrNull()
                val shown = parts.getOrNull(1)?.trim()?.toLongOrNull()
                val isTrue = base != null && shown != null && CubeCatalog.cubeOf(base) == shown
                if (!isTrue) {
                    falseCount++
                    require(idx == q.correctIndex) { "False equation at $idx does not match correctIndex ${q.correctIndex}" }
                }
            }
            require(falseCount == 1) { "IDENTIFY_INCORRECT must have exactly 1 false equation, found $falseCount" }
        }
        return q
    }
}

data class CubePracticeState(
    val selectedTier: CubeLevelTier? = null,
    val currentQuestion: CubeQuestion = CubeQuestionGenerator.createQuestion(12, CubeQuestionType.FIND_CUBE),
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

enum class CubeSessionKind {
    QUIZ_CHALLENGE,
    DAILY_QUIZ,
    EXAM_TEST,
}

data class CubeAnswerRecord(
    val question: CubeQuestion,
    val selectedOptionIndex: Int?, // null = unattempted or timed out
    val isCorrect: Boolean,
    val isTimedOut: Boolean = false,
) {
    val isUnattempted: Boolean get() = selectedOptionIndex == null
    val selectedOptionText: String
        get() = when {
            selectedOptionIndex != null -> question.options.getOrNull(selectedOptionIndex) ?: "Not Attempted"
            isTimedOut -> "Timed Out"
            else -> "Not Attempted"
        }
}

data class CubeQuizSession(
    val kind: CubeSessionKind,
    val title: String,
    val tier: CubeLevelTier? = null,
    val questionType: CubeQuestionType = CubeQuestionType.RANDOM_MIXED,
    val secondsPerQuestion: Int = 15,
    val totalExamSeconds: Int = 300,
    val questions: List<CubeQuestion>,
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 15,
    val elapsedSeconds: Int = 0,
    /** Selected option index per question index (used in both Exam and Quiz). */
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val timedOutIndices: Set<Int> = emptySet(),
    val markedForReview: Set<Int> = emptySet(),
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
) {
    val currentQuestion: CubeQuestion? get() = questions.getOrNull(currentIndex)
    val isExam: Boolean get() = kind == CubeSessionKind.EXAM_TEST
    val currentSelectedOption: Int? get() = selectedAnswers[currentIndex]
    val isCurrentTimedOut: Boolean get() = currentIndex in timedOutIndices
    val isCurrentRevealedInQuiz: Boolean get() = !isExam && (currentSelectedOption != null || isCurrentTimedOut)
    val answeredCount: Int get() = selectedAnswers.size
}

data class CubeQuizResult(
    val kind: CubeSessionKind,
    val title: String,
    val tier: CubeLevelTier?,
    val questionType: CubeQuestionType,
    val secondsPerQuestion: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val unattemptedCount: Int,
    val totalScore: Int,
    val accuracyPercent: Int,
    val totalTimeTakenSec: Int,
    val bestScore: Int,
    val xpEarned: Int,
    val unlockedNextTier: CubeLevelTier? = null,
    val passedExam: Boolean = false,
    val records: List<CubeAnswerRecord>,
)

data class CubeQuizHistoryItem(
    val id: Long,
    val dateLabel: String,
    val title: String,
    val score: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val accuracyPercent: Int,
    val timeTakenSec: Int,
    val xpEarned: Int,
)

data class CubeAchievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val current: Int,
    val target: Int,
) {
    val isUnlocked: Boolean get() = current >= target
}

data class CubeMasterProfile(
    val learnedNumbers: Set<Int> = emptySet(),
    val favoriteNumbers: Set<Int> = emptySet(),
    val lastStudiedNumber: Int = 1,
    val unlockedTierIndex: Int = 0, // 0 = Beginner unlocked initially; pass Exam to unlock next!
    val completedTierIndices: Set<Int> = emptySet(),
    val totalXp: Int = 0,
    val bestScore: Int = 0,
    val bestAccuracy: Int = 0,
    val totalQuizzesCompleted: Int = 0,
    val totalCorrect: Int = 0,
    val totalAttempted: Int = 0,
    val quizStreak: Int = 0,
    val bestQuizStreak: Int = 0,
    val dailyLoginStreak: Int = 0,
    val lastDailyLoginDate: String = "",
    val completedDailyQuizDates: Set<String> = emptySet(),
    val history: List<CubeQuizHistoryItem> = emptyList(),
) {
    val playerLevel: Int get() = (totalXp / 500) + 1
    val learnedPercent: Int get() = learnedNumbers.size.coerceIn(0, 100)
    val nextRecommendedNumber: Int
        get() = (1..100).firstOrNull { it !in learnedNumbers } ?: lastStudiedNumber.coerceIn(1, 100)

    fun isTierUnlocked(tier: CubeLevelTier): Boolean = tier.tierIndex <= unlockedTierIndex

    fun buildAchievements(): List<CubeAchievement> = listOf(
        CubeAchievement("first_cube", "Cube Explorer", "Learn your first 10 cubes", "🧊", learnedNumbers.size.coerceAtMost(10), 10),
        CubeAchievement("half_century", "Cube Scholar", "Learn 50 cubes from 1 to 100", "📘", learnedNumbers.size.coerceAtMost(50), 50),
        CubeAchievement("century_cube", "Cube Grandmaster", "Learn all 100 cubes (1³–100³)", "👑", learnedNumbers.size.coerceAtMost(100), 100),
        CubeAchievement("first_quiz", "Quiz Challenger", "Complete your first Cube Quiz", "⚡", totalQuizzesCompleted.coerceAtMost(1), 1),
        CubeAchievement("sharpshooter", "Precision Mind", "Score 90%+ accuracy in a quiz", "🎯", bestAccuracy.coerceAtMost(90), 90),
        CubeAchievement("streak_3", "Hot Streak", "Reach a 3-quiz winning streak", "🔥", bestQuizStreak.coerceAtMost(3), 3),
        CubeAchievement("exam_pass", "Exam Conqueror", "Pass any Exam Test level", "🏆", completedTierIndices.size.coerceAtMost(1), 1),
        CubeAchievement("all_tiers", "5-Tier Legend", "Unlock all 5 difficulty levels", "🌟", (unlockedTierIndex + 1).coerceAtMost(5), 5),
    )
}

object CubeGradingEngine {
    const val EXAM_PASS_ACCURACY = 60

    fun evaluateSession(
        session: CubeQuizSession,
        previousBestScore: Int,
        currentUnlockedTierIndex: Int,
    ): CubeQuizResult {
        var correct = 0
        var wrong = 0
        var unattempted = 0
        val records = session.questions.mapIndexed { idx, q ->
            val chosen = session.selectedAnswers[idx]
            val timedOut = idx in session.timedOutIndices
            when {
                chosen == null -> {
                    unattempted++
                    CubeAnswerRecord(q, null, isCorrect = false, isTimedOut = timedOut)
                }
                chosen == q.correctIndex -> {
                    correct++
                    CubeAnswerRecord(q, chosen, isCorrect = true, isTimedOut = false)
                }
                else -> {
                    wrong++
                    CubeAnswerRecord(q, chosen, isCorrect = false, isTimedOut = false)
                }
            }
        }
        val total = session.questions.size
        val accuracy = if (total == 0) 0 else ((correct * 100f) / total).toInt()
        val timeBonus = if (correct > 0 && accuracy >= 70) (correct * 2) else 0
        val totalScore = (correct * 10) + timeBonus
        val xpEarned = (correct * 8) + if (accuracy >= 80) 40 else if (accuracy >= 60) 20 else 5

        val passedExam = session.isExam && accuracy >= EXAM_PASS_ACCURACY
        val unlockedNext = if (passedExam && session.tier != null) {
            val next = session.tier.nextTier()
            if (next != null && next.tierIndex > currentUnlockedTierIndex) next else null
        } else {
            null
        }

        return CubeQuizResult(
            kind = session.kind,
            title = session.title,
            tier = session.tier,
            questionType = session.questionType,
            secondsPerQuestion = session.secondsPerQuestion,
            totalQuestions = total,
            correctCount = correct,
            wrongCount = wrong,
            unattemptedCount = unattempted,
            totalScore = totalScore,
            accuracyPercent = accuracy,
            totalTimeTakenSec = session.elapsedSeconds.coerceAtLeast(1),
            bestScore = maxOf(previousBestScore, totalScore),
            xpEarned = xpEarned,
            unlockedNextTier = unlockedNext,
            passedExam = passedExam,
            records = records,
        )
    }
}

data class CubeMasterSettings(
    val soundEnabled: Boolean = true,
)

data class CubeMasterUiState(
    val isLoaded: Boolean = false,
    val activeMode: CubeAppMode = CubeAppMode.LEARN,
    val learnFilter: CubeLearnFilter = CubeLearnFilter.ALL,
    val searchQuery: String = "",
    val detailNumber: Int? = null,
    // Quiz Challenge config
    val quizCount: Int = 10,
    val quizTimeLimitSec: Int = 15,
    val quizQuestionType: CubeQuestionType = CubeQuestionType.RANDOM_MIXED,
    val quizTierFilter: CubeLevelTier? = null, // null = All 1..100
    // Exam config
    val selectedExamTier: CubeLevelTier = CubeLevelTier.BEGINNER,
    // Runtime states
    val practice: CubePracticeState = CubePracticeState(),
    val activeSession: CubeQuizSession? = null,
    val latestResult: CubeQuizResult? = null,
    val showingAnswerReview: Boolean = false,
    val profile: CubeMasterProfile = CubeMasterProfile(),
    val settings: CubeMasterSettings = CubeMasterSettings(),
    val todayDateKey: String = "",
    val toastMessage: String? = null,
) {
    val canClaimDailyLogin: Boolean
        get() = todayDateKey.isNotBlank() && profile.lastDailyLoginDate != todayDateKey

    val isDailyQuizCompletedToday: Boolean
        get() = todayDateKey.isNotBlank() && todayDateKey in profile.completedDailyQuizDates
}
