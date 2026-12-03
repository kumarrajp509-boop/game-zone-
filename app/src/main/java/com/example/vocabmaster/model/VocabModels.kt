package com.example.vocabmaster.model

import kotlin.math.roundToInt
import kotlin.random.Random

enum class VocabDifficulty(val label: String, val badgeHindi: String, val levelRange: IntRange) {
    EASY("Easy", "आसान", 1..6),
    MODERATE("Moderate", "मध्यम", 7..14),
    HARD("Hard", "कठिन", 15..20);

    companion object {
        fun fromRaw(raw: String): VocabDifficulty = when (raw.trim().lowercase()) {
            "easy", "beginner" -> EASY
            "hard", "difficult", "advanced" -> HARD
            else -> MODERATE
        }
    }
}

enum class VocabTopic(val key: String, val label: String, val emoji: String) {
    ALL("All", "Practice All", "📚"),
    SYNONYMS("Synonyms", "Synonyms", "🔗"),
    ANTONYMS("Antonyms", "Antonyms", "🔄"),
    WORD_MEANING("Word Meaning", "Word Meaning", "🇮🇳"),
    PYQ("PYQ", "SSC CGL PYQ", "🏛️"),
    CORRECT_SPELLING("Correct Spelling", "Correct Spelling", "✍️"),
    ONE_WORD("One Word Substitution", "One Word Sub.", "🎯"),
    IDIOMS("Idioms & Phrases", "Idioms & Phrases", "💬"),
    PHRASAL_VERBS("Phrasal Verbs", "Phrasal Verbs", "⚡");

    companion object {
        fun normalizeTopicName(raw: String): String {
            val clean = raw.trim().lowercase()
            return when {
                clean.contains("synonym") -> SYNONYMS.key
                clean.contains("antonym") -> ANTONYMS.key
                clean.contains("spell") -> CORRECT_SPELLING.key
                clean.contains("one word") -> ONE_WORD.key
                clean.contains("idiom") || clean.contains("phrase") -> IDIOMS.key
                clean.contains("phrasal") -> PHRASAL_VERBS.key
                clean.contains("pyq") || clean.contains("previous") -> PYQ.key
                clean.contains("hindi") || clean.contains("meaning") || clean.contains("word") -> WORD_MEANING.key
                else -> WORD_MEANING.key
            }
        }
    }
}

enum class VocabQuizMode(val label: String, val usesTimerByDefault: Boolean, val negativeMarking: Boolean = false) {
    LEVEL_WISE("Level Quiz", true),
    RANDOM_25("Random 25", true),
    DAILY_CHALLENGE("Daily Challenge", true),
    TOPIC_WISE("Topic Quiz", true),
    DIFFICULTY_WISE("Difficulty Quiz", true),
    SSC_EXAM("SSC CGL Exam", true, negativeMarking = true),
    PRACTICE("Practice Mode", false),
    RETRY_WRONG("Retry Wrong", false),
}

enum class VocabTab(val label: String) {
    HOME("Home"),
    LEVELS("Levels"),
    LEARN("Learn"),
    PROGRESS("Progress"),
}

enum class VocabLearnFilter(val label: String) {
    ALL("All Words"),
    DAILY_20("Daily 20"),
    MY_VOCAB("My Vocab"),
    BOOKMARKS("Bookmarks"),
    EASY("Easy"),
    MODERATE("Moderate"),
    HARD("Hard"),
}

data class VocabQuestion(
    val id: Int,
    val level: Int,
    val difficulty: VocabDifficulty,
    val topic: String,
    val examTag: String,
    val word: String,
    val pronunciation: String,
    val hindi: String,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val example: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val answer: String,
    val explanation: String,
    val timeLimitSeconds: Int = 15,
    val sourcePack: String = "built_in",
)

data class VocabAnswerRecord(
    val questionId: Int,
    val selectedIndex: Int?, // null means skipped / timed out
    val isCorrect: Boolean,
    val timeSpentSec: Int,
    val timedOut: Boolean = false,
)

data class VocabQuizSession(
    val mode: VocabQuizMode,
    val title: String,
    val subtitle: String,
    val levelNumber: Int? = null,
    val questions: List<VocabQuestion>,
    val currentIndex: Int = 0,
    val answers: Map<Int, VocabAnswerRecord> = emptyMap(),
    val remainingSeconds: Int = 15,
    val isTimerEnabled: Boolean = true,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val totalElapsedSec: Int = 0,
    val negativeMarking: Boolean = false,
    val showingReviewWrong: Boolean = false,
) {
    val currentQuestion: VocabQuestion?
        get() = questions.getOrNull(currentIndex)

    val currentAnswer: VocabAnswerRecord?
        get() = currentQuestion?.let { answers[it.id] }

    val isCurrentAnswered: Boolean
        get() = currentAnswer != null

    fun buildSummary(): VocabQuizSummary = VocabQuizEngine.computeSummary(this)
}

data class VocabQuizSummary(
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val accuracyPercent: Int,
    val totalScore: Double,
    val maxScore: Double,
    val timeTakenSec: Int,
    val weakTopics: List<String>,
    val wrongItems: List<Pair<VocabQuestion, VocabAnswerRecord?>>,
)

data class VocabTopicPerformance(
    val topic: String,
    val attempted: Int = 0,
    val correct: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (attempted <= 0) 0 else ((correct * 100.0) / attempted).roundToInt().coerceIn(0, 100)
}

data class VocabDailyActivity(
    val dateKey: String, // yyyy-MM-dd
    val attempted: Int = 0,
    val correct: Int = 0,
)

data class VocabProgressState(
    val totalAttempted: Int = 0,
    val totalCorrect: Int = 0,
    val bestScore: Int = 0,
    val bestAccuracy: Int = 0,
    val dailyStreak: Int = 1,
    val lastActiveDate: String = "",
    val lastDailyChallengeDate: String = "",
    val dailyChallengeBestScore: Int = 0,
    val completedLevelScores: Map<Int, Int> = emptyMap(), // level -> best accuracy %
    val bookmarkedQuestionIds: Set<Int> = emptySet(),
    val savedVocabWords: Set<String> = emptySet(), // lowercase word keys
    val wrongQuestionIds: Set<Int> = emptySet(),
    val topicStats: Map<String, VocabTopicPerformance> = emptyMap(),
    val dailyActivity: Map<String, VocabDailyActivity> = emptyMap(),
    val darkModeOverride: Boolean? = null,
) {
    val overallAccuracy: Int
        get() = if (totalAttempted <= 0) 0 else ((totalCorrect * 100.0) / totalAttempted).roundToInt().coerceIn(0, 100)
}

data class VocabImportProgress(
    val isImporting: Boolean = false,
    val progressFraction: Float = 0f,
    val statusText: String = "",
)

data class VocabImportedPackInfo(
    val fileName: String,
    val questionCount: Int,
)

data class VocabUiState(
    val isLoaded: Boolean = false,
    val loadError: String? = null,
    val activeTab: VocabTab = VocabTab.HOME,
    val allQuestions: List<VocabQuestion> = emptyList(),
    val builtInCount: Int = 0,
    val importedPacks: List<VocabImportedPackInfo> = emptyList(),
    val progress: VocabProgressState = VocabProgressState(),
    val searchQuery: String = "",
    val learnFilter: VocabLearnFilter = VocabLearnFilter.ALL,
    val todayDateKey: String = "",
    val activeSession: VocabQuizSession? = null,
    val importProgress: VocabImportProgress = VocabImportProgress(),
    val toastMessage: String? = null,
) {
    val totalAvailableQuestions: Int get() = allQuestions.size
    val easyCount: Int get() = allQuestions.count { it.difficulty == VocabDifficulty.EASY }
    val moderateCount: Int get() = allQuestions.count { it.difficulty == VocabDifficulty.MODERATE }
    val hardCount: Int get() = allQuestions.count { it.difficulty == VocabDifficulty.HARD }
}

/**
 * Pure-Kotlin quiz engine helpers for deterministic Daily sets, non-repeating test assembly,
 * scoring, weak-topic detection, and import validation.
 */
object VocabQuizEngine {
    const val DEFAULT_QUIZ_SIZE = 25
    const val DAILY_NEW_WORDS_COUNT = 20
    const val QUESTION_TIME_SEC = 15

    fun selectNonRepeatingQuestions(
        pool: List<VocabQuestion>,
        count: Int = DEFAULT_QUIZ_SIZE,
        random: Random = Random.Default,
    ): List<VocabQuestion> {
        if (pool.isEmpty()) return emptyList()
        val distinct = pool.distinctBy { it.id }
        return distinct.shuffled(random).take(count.coerceAtMost(distinct.size))
    }

    fun selectLevelQuestions(
        allQuestions: List<VocabQuestion>,
        levelNumber: Int,
        shuffle: Boolean = true,
        random: Random = Random.Default,
    ): List<VocabQuestion> {
        val levelItems = allQuestions.filter { it.level == levelNumber }.distinctBy { it.id }
        return if (shuffle) levelItems.shuffled(random) else levelItems
    }

    fun selectDailyChallengeQuestions(
        allQuestions: List<VocabQuestion>,
        dateKey: String,
        count: Int = DEFAULT_QUIZ_SIZE,
    ): List<VocabQuestion> {
        if (allQuestions.isEmpty()) return emptyList()
        val seed = dateKey.hashCode().toLong() * 31L + 7919L
        return allQuestions.distinctBy { it.id }.shuffled(Random(seed)).take(count.coerceAtMost(allQuestions.size))
    }

    fun selectDailyNewWords(
        allQuestions: List<VocabQuestion>,
        dateKey: String,
        count: Int = DAILY_NEW_WORDS_COUNT,
    ): List<VocabQuestion> {
        if (allQuestions.isEmpty()) return emptyList()
        val seed = dateKey.hashCode().toLong() * 17L + 104729L
        return allQuestions.distinctBy { it.word.lowercase() }
            .shuffled(Random(seed))
            .take(count.coerceAtMost(allQuestions.size))
    }

    fun computeSummary(session: VocabQuizSession): VocabQuizSummary {
        val total = session.questions.size
        var correct = 0
        var incorrect = 0
        var skipped = 0
        val topicAttempts = mutableMapOf<String, Int>()
        val topicCorrect = mutableMapOf<String, Int>()
        val wrongItems = mutableListOf<Pair<VocabQuestion, VocabAnswerRecord?>>()

        session.questions.forEach { q ->
            val rec = session.answers[q.id]
            topicAttempts[q.topic] = (topicAttempts[q.topic] ?: 0) + 1
            when {
                rec == null || rec.selectedIndex == null -> {
                    skipped++
                    wrongItems += q to rec
                }
                rec.isCorrect -> {
                    correct++
                    topicCorrect[q.topic] = (topicCorrect[q.topic] ?: 0) + 1
                }
                else -> {
                    incorrect++
                    wrongItems += q to rec
                }
            }
        }

        val accuracy = if (total == 0) 0 else ((correct * 100.0) / total).roundToInt().coerceIn(0, 100)
        val totalScore = if (session.negativeMarking) {
            (correct * 2.0 - incorrect * 0.5).coerceAtLeast(0.0)
        } else {
            correct * 4.0
        }
        val maxScore = if (session.negativeMarking) total * 2.0 else total * 4.0

        val weakTopics = topicAttempts.entries
            .map { (topic, att) ->
                val corr = topicCorrect[topic] ?: 0
                val acc = if (att > 0) (corr * 100.0 / att) else 100.0
                topic to acc
            }
            .filter { it.second < 70.0 }
            .sortedBy { it.second }
            .map { it.first }

        return VocabQuizSummary(
            totalQuestions = total,
            correctCount = correct,
            incorrectCount = incorrect,
            skippedCount = skipped,
            accuracyPercent = accuracy,
            totalScore = totalScore,
            maxScore = maxScore,
            timeTakenSec = session.totalElapsedSec,
            weakTopics = weakTopics,
            wrongItems = wrongItems,
        )
    }

    fun isValidQuestionCandidate(
        word: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        hindi: String,
    ): Boolean {
        if (word.isBlank() || questionText.isBlank() || hindi.isBlank()) return false
        if (options.size != 4) return false
        if (options.any { it.isBlank() }) return false
        if (options.map { it.trim().lowercase() }.distinct().size != 4) return false
        if (correctIndex !in 0..3) return false
        return true
    }
}
