package com.example.scienceclass8.model

import androidx.compose.ui.graphics.Color

enum class Sci8Subject(
    val id: String,
    val titleHindi: String,
    val subtitleHindi: String,
    val shortHindi: String,
    val assetFile: String,
    val accentColor: Color,
    val tileBgColor: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
) {
    PHYSICS(
        id = "PHYSICS",
        titleHindi = "भौतिक विज्ञान",
        subtitleHindi = "बल, घर्षण, ध्वनि, प्रकाश, ऊर्जा • 8 अध्याय",
        shortHindi = "भौतिक",
        assetFile = "science_class8/physics_400.json",
        accentColor = Color(0xFF38BDF8),
        tileBgColor = Color(0xFF1D4ED8),
        gradientStart = Color(0xFF0EA5E9),
        gradientEnd = Color(0xFF2563EB),
    ),
    CHEMISTRY(
        id = "CHEMISTRY",
        titleHindi = "रसायन विज्ञान",
        subtitleHindi = "पदार्थ, धातु, दहन, अम्ल-क्षार, पर्यावरण • 8 अध्याय",
        shortHindi = "रसायन",
        assetFile = "science_class8/chemistry_400.json",
        accentColor = Color(0xFFFB7185),
        tileBgColor = Color(0xFFBE123C),
        gradientStart = Color(0xFFF43F5E),
        gradientEnd = Color(0xFFE11D48),
    ),
    BIOLOGY(
        id = "BIOLOGY",
        titleHindi = "जीव विज्ञान",
        subtitleHindi = "कोशिका, सूक्ष्मजीव, फसल, शरीर, प्रजनन • 8 अध्याय",
        shortHindi = "जीव",
        assetFile = "science_class8/biology_400.json",
        accentColor = Color(0xFF34D399),
        tileBgColor = Color(0xFF047857),
        gradientStart = Color(0xFF10B981),
        gradientEnd = Color(0xFF059669),
    );

    companion object {
        fun fromId(raw: String): Sci8Subject =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: PHYSICS
    }
}

enum class Sci8Difficulty(
    val key: String,
    val levelNumber: Int,
    val labelHindi: String,
    val badgeHindi: String,
    val dotColor: Color,
) {
    EASY("Easy", 1, "आसान", "स्तर 1 • आसान", Color(0xFF22C55E)),
    MEDIUM("Medium", 2, "मध्यम", "स्तर 2 • मध्यम", Color(0xFFFACC15)),
    HARD("Hard", 3, "कठिन", "स्तर 3 • कठिन", Color(0xFFEF4444));

    companion object {
        fun fromKey(raw: String): Sci8Difficulty =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: EASY
    }
}

enum class Sci8QuizMode(
    val titleHindi: String,
    val isTimed: Boolean,
    val showInstantExplanation: Boolean,
) {
    CHAPTER_LEVEL("अध्याय स्तर क्विज़", true, true),
    PRACTICE("अभ्यास मोड", false, true),
    EXAM("परीक्षा मोड", true, false),
    DAILY_CHALLENGE("दैनिक विज्ञान चुनौती", true, true),
    BOOKMARK_PRACTICE("बुकमार्क अभ्यास", false, true),
    WRONG_PRACTICE("गलत प्रश्नों का अभ्यास", false, true),
}

enum class Sci8Tab(val labelHindi: String) {
    HOME("होम"),
    CHAPTERS("अध्याय"),
    REVISION("रिवीजन"),
    BOOKMARKS("बुकमार्क"),
    SEARCH("खोजें"),
}

data class Sci8Question(
    val id: String,
    val subject: Sci8Subject,
    val chapterId: String,
    val chapter: String,
    val topic: String,
    val difficulty: Sci8Difficulty,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class Sci8ChapterMeta(
    val chapterId: String,
    val subject: Sci8Subject,
    val chapterName: String,
    val totalQuestions: Int,
    val easyCount: Int,
    val mediumCount: Int,
    val hardCount: Int,
)

data class Sci8ChapterProgress(
    val chapterId: String,
    val easyCompleted: Boolean = false,
    val mediumCompleted: Boolean = false,
    val hardCompleted: Boolean = false,
    val easyBestScore: Int = 0,
    val mediumBestScore: Int = 0,
    val hardBestScore: Int = 0,
) {
    val completedLevelsCount: Int
        get() = (if (easyCompleted) 1 else 0) +
            (if (mediumCompleted) 1 else 0) +
            (if (hardCompleted) 1 else 0)

    fun isUnlocked(difficulty: Sci8Difficulty): Boolean = when (difficulty) {
        Sci8Difficulty.EASY -> true
        Sci8Difficulty.MEDIUM -> easyCompleted
        Sci8Difficulty.HARD -> easyCompleted && mediumCompleted
    }

    fun isCompleted(difficulty: Sci8Difficulty): Boolean = when (difficulty) {
        Sci8Difficulty.EASY -> easyCompleted
        Sci8Difficulty.MEDIUM -> mediumCompleted
        Sci8Difficulty.HARD -> hardCompleted
    }

    fun bestScore(difficulty: Sci8Difficulty): Int = when (difficulty) {
        Sci8Difficulty.EASY -> easyBestScore
        Sci8Difficulty.MEDIUM -> mediumBestScore
        Sci8Difficulty.HARD -> hardBestScore
    }
}

data class Sci8Progress(
    val chapterProgress: Map<String, Sci8ChapterProgress> = emptyMap(),
    val bookmarkedIds: Set<String> = emptySet(),
    val wrongQuestionIds: Set<String> = emptySet(),
    val totalAttempted: Int = 0,
    val totalCorrect: Int = 0,
    val totalScore: Int = 0,
    val bestAccuracy: Int = 0,
    val quizzesCompleted: Int = 0,
    val lastDailyDate: String = "",
    val dailyStreak: Int = 0,
    val dailyBestScore: Int = 0,
    val isDarkMode: Boolean = true,
) {
    val totalCompletedLevels: Int
        get() = chapterProgress.values.sumOf { it.completedLevelsCount }

    val overallAccuracy: Int
        get() = if (totalAttempted <= 0) 0 else ((totalCorrect * 100) / totalAttempted).coerceIn(0, 100)
}

data class Sci8AnswerRecord(
    val question: Sci8Question,
    val selectedIndex: Int?, // null = timed out / skipped
    val isCorrect: Boolean,
    val timeSpentSec: Int,
)

data class Sci8QuizSession(
    val mode: Sci8QuizMode,
    val titleHindi: String,
    val subject: Sci8Subject?,
    val chapterId: String?,
    val difficulty: Sci8Difficulty?,
    val questions: List<Sci8Question>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val isAnswerLocked: Boolean = false,
    val isTimedOut: Boolean = false,
    val remainingSec: Int = QUESTION_TIME_LIMIT_SEC,
    val totalElapsedSec: Int = 0,
    val isPaused: Boolean = false,
    val answers: List<Sci8AnswerRecord> = emptyList(),
    val isFinished: Boolean = false,
    val newlyUnlockedLevelHindi: String? = null,
) {
    val currentQuestion: Sci8Question? get() = questions.getOrNull(currentIndex)
    val correctCount: Int get() = answers.count { it.isCorrect }
    val wrongCount: Int get() = answers.count { !it.isCorrect }
    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100) / questions.size).coerceIn(0, 100)
    val earnedScore: Int get() = correctCount * 10

    companion object {
        const val QUESTION_TIME_LIMIT_SEC = 20
        const val QUESTIONS_PER_QUIZ = 20
    }
}

data class Sci8UiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activeTab: Sci8Tab = Sci8Tab.HOME,
    val selectedSubject: Sci8Subject = Sci8Subject.PHYSICS,
    val revisionSubject: Sci8Subject = Sci8Subject.PHYSICS,
    val revisionChapterId: String? = null,
    val searchQuery: String = "",
    val searchSubjectFilter: Sci8Subject? = null,
    val totalQuestionsCount: Int = 0,
    val chaptersBySubject: Map<Sci8Subject, List<Sci8ChapterMeta>> = emptyMap(),
    val progress: Sci8Progress = Sci8Progress(),
    val todayDateKey: String = "",
    val activeQuiz: Sci8QuizSession? = null,
    val reviewWrongOnly: Boolean = false,
    val snackbarMessage: String? = null,
) {
    fun isDailyDoneToday(): Boolean =
        todayDateKey.isNotBlank() && progress.lastDailyDate == todayDateKey
}
