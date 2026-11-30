package com.example.sciencemaster.model

import androidx.compose.ui.graphics.Color

enum class ScienceSubject(
    val key: String,
    val hindiName: String,
    val shortHindi: String,
    val emoji: String,
    val accentColor: Color,
    val containerTint: Color,
) {
    PHYSICS(
        key = "Physics",
        hindiName = "भौतिक विज्ञान",
        shortHindi = "भौतिकी",
        emoji = "⚛️",
        accentColor = Color(0xFF00E5FF),
        containerTint = Color(0xFF0A2A3B),
    ),
    CHEMISTRY(
        key = "Chemistry",
        hindiName = "रसायन विज्ञान",
        shortHindi = "रसायन",
        emoji = "🧪",
        accentColor = Color(0xFFFF6EC7),
        containerTint = Color(0xFF331431),
    ),
    BIOLOGY(
        key = "Biology",
        hindiName = "जीव विज्ञान",
        shortHindi = "जीव विज्ञान",
        emoji = "🧬",
        accentColor = Color(0xFF3DFF9C),
        containerTint = Color(0xFF0C3024),
    );

    companion object {
        fun fromKey(key: String): ScienceSubject = when (key.trim().lowercase()) {
            "physics" -> PHYSICS
            "chemistry" -> CHEMISTRY
            "biology" -> BIOLOGY
            else -> PHYSICS
        }
    }
}

enum class ScienceDifficultyTier(
    val key: String,
    val hindiLabel: String,
    val levelRange: IntRange,
    val subtitleHi: String,
    val accentColor: Color,
) {
    EASY(
        key = "Easy",
        hindiLabel = "आसान",
        levelRange = 1..30,
        subtitleHi = "मूलभूत विज्ञान एवं दैनिक अवधारणाएँ",
        accentColor = Color(0xFF3DFF9C),
    ),
    EASY_MODERATE(
        key = "Easy-Moderate",
        hindiLabel = "आसान-मध्यम",
        levelRange = 31..60,
        subtitleHi = "महत्वपूर्ण तथ्य एवं वैज्ञानिक अनुप्रयोग",
        accentColor = Color(0xFF00E5FF),
    ),
    MODERATE(
        key = "Moderate",
        hindiLabel = "मध्यम",
        levelRange = 61..90,
        subtitleHi = "अवधारणात्मक एवं प्रतियोगी प्रश्न",
        accentColor = Color(0xFFFFD54F),
    ),
    HARD(
        key = "Hard",
        hindiLabel = "कठिन",
        levelRange = 91..120,
        subtitleHi = "गहन वैज्ञानिक विश्लेषण एवं समीकरण",
        accentColor = Color(0xFFFF8A4C),
    ),
    EXPERT(
        key = "Expert",
        hindiLabel = "विशेषज्ञ",
        levelRange = 121..150,
        subtitleHi = "मास्टर स्तर एवं उन्नत विज्ञान चुनौती",
        accentColor = Color(0xFFFF4D8D),
    );

    companion object {
        fun forLevel(level: Int): ScienceDifficultyTier =
            entries.firstOrNull { level in it.levelRange } ?: EASY

        fun fromKey(key: String): ScienceDifficultyTier =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: EASY
    }
}

enum class ScienceGameMode(
    val titleHi: String,
    val subtitleHi: String,
    val emoji: String,
    val accentColor: Color,
    val questionCount: Int,
    val hasTimer: Boolean,
    val timePerQuestionSec: Int = 15,
    val isEndless: Boolean = false,
    val isLevelCampaign: Boolean = false,
) {
    LEVEL_CAMPAIGN(
        titleHi = "150 लेवल अभियान",
        subtitleHi = "हर लेवल में 30 प्रश्न (10 भौतिकी + 10 रसायन + 10 जीव)",
        emoji = "🗺️",
        accentColor = Color(0xFF00E5FF),
        questionCount = 30,
        hasTimer = true,
        isLevelCampaign = true,
    ),
    PHYSICS_QUIZ(
        titleHi = "भौतिक विज्ञान क्विज़",
        subtitleHi = "1,500 भौतिकी प्रश्नों से विशेष अभ्यास",
        emoji = "⚛️",
        accentColor = Color(0xFF00E5FF),
        questionCount = 20,
        hasTimer = true,
    ),
    CHEMISTRY_QUIZ(
        titleHi = "रसायन विज्ञान क्विज़",
        subtitleHi = "1,500 रसायन विज्ञान प्रश्नों की चुनौती",
        emoji = "🧪",
        accentColor = Color(0xFFFF6EC7),
        questionCount = 20,
        hasTimer = true,
    ),
    BIOLOGY_QUIZ(
        titleHi = "जीव विज्ञान क्विज़",
        subtitleHi = "1,500 जीव विज्ञान प्रश्नों का संग्रह",
        emoji = "🧬",
        accentColor = Color(0xFF3DFF9C),
        questionCount = 20,
        hasTimer = true,
    ),
    MIXED_SCIENCE(
        titleHi = "मिश्रित विज्ञान क्विज़",
        subtitleHi = "तीनों विषयों के चुनिंदा रैंडम प्रश्न",
        emoji = "🔬",
        accentColor = Color(0xFFB388FF),
        questionCount = 30,
        hasTimer = true,
    ),
    DAILY_CHALLENGE(
        titleHi = "दैनिक विज्ञान चुनौती",
        subtitleHi = "आज के 15 विशेष प्रश्न • बोनस अंक जीतें",
        emoji = "📅",
        accentColor = Color(0xFFFFD54F),
        questionCount = 15,
        hasTimer = true,
    ),
    SPEED_15S(
        titleHi = "15 सेकंड स्पीड क्विज़",
        subtitleHi = "तेज़ गति • लगातार सही उत्तर पर स्पीड बोनस",
        emoji = "⚡",
        accentColor = Color(0xFFFF8A4C),
        questionCount = 15,
        hasTimer = true,
    ),
    PRACTICE_MODE(
        titleHi = "अभ्यास मोड",
        subtitleHi = "बिना समय सीमा के आराम से सीखें और समझें",
        emoji = "📖",
        accentColor = Color(0xFF64FFDA),
        questionCount = 20,
        hasTimer = false,
    ),
    EXAM_CHALLENGE(
        titleHi = "परीक्षा चुनौती मोड",
        subtitleHi = "पूर्ण 30 प्रश्नों का वास्तविक परीक्षा सिमुलेशन",
        emoji = "🎓",
        accentColor = Color(0xFFFF5252),
        questionCount = 30,
        hasTimer = true,
    ),
    ENDLESS_SCIENCE(
        titleHi = "अनंत विज्ञान मोड",
        subtitleHi = "एक भी गलती होने तक लगातार खेलते रहें",
        emoji = "♾️",
        accentColor = Color(0xFFE040FB),
        questionCount = 30,
        hasTimer = true,
        isEndless = true,
    );

    companion object {
        val specialModes: List<ScienceGameMode> = listOf(
            PHYSICS_QUIZ,
            CHEMISTRY_QUIZ,
            BIOLOGY_QUIZ,
            MIXED_SCIENCE,
            DAILY_CHALLENGE,
            SPEED_15S,
            PRACTICE_MODE,
            EXAM_CHALLENGE,
            ENDLESS_SCIENCE,
        )
    }
}

data class ScienceQuestion(
    val id: String,
    val level: Int,
    val difficulty: ScienceDifficultyTier,
    val subject: ScienceSubject,
    val subjectHi: String,
    val topic: String,
    val timeSeconds: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctOption: String,
    val correctAnswer: String,
    val solutionHi: String,
) {
    fun scienceTipHi(): String = when (subject) {
        ScienceSubject.PHYSICS -> "विज्ञान टिप: भौतिकी में इकाई (SI मात्रक) और नियम को याद रखने से प्रश्न तुरंत हल होते हैं।"
        ScienceSubject.CHEMISTRY -> "विज्ञान टिप: तत्वों के संकेत, pH मान और रासायनिक सूत्र नियमित दोहराने से सटीकता बढ़ती है।"
        ScienceSubject.BIOLOGY -> "विज्ञान टिप: कोशिका, अंग तंत्र और वैज्ञानिक नामों को चित्र के रूप में याद करना सबसे आसान होता है।"
    }
}

data class ScienceAchievement(
    val id: String,
    val titleHi: String,
    val descriptionHi: String,
    val emoji: String,
    val unlocked: Boolean,
    val progressText: String,
)

data class ScienceMasterSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val autoAdvanceAfterSolution: Boolean = true,
    val autoAdvanceDelaySec: Int = 4,
)

data class ScienceMasterProfile(
    val unlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val totalScore: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val totalTimedOut: Int = 0,
    val physicsCorrect: Int = 0,
    val chemistryCorrect: Int = 0,
    val biologyCorrect: Int = 0,
    val bestStreak: Int = 0,
    val bestEndlessScore: Int = 0,
    val completedDailyDates: Set<String> = emptySet(),
    val dailyStreak: Int = 0,
    val unlockedAchievementIds: Set<String> = emptySet(),
) {
    val totalAttempted: Int
        get() = totalCorrect + totalWrong + totalTimedOut

    val accuracyPercent: Int
        get() = if (totalAttempted <= 0) 0 else ((totalCorrect * 100f) / totalAttempted).toInt()

    val rankTitleHi: String
        get() = when {
            completedLevels.size >= 120 -> "विज्ञान महागुरु"
            completedLevels.size >= 90 -> "वरिष्ठ वैज्ञानिक"
            completedLevels.size >= 60 -> "विज्ञान विशेषज्ञ"
            completedLevels.size >= 30 -> "प्रयोगशाला मास्टर"
            completedLevels.size >= 10 -> "विज्ञान साधक"
            else -> "नवोदित वैज्ञानिक"
        }
}

data class ScienceQuizSession(
    val mode: ScienceGameMode,
    val levelNumber: Int? = null,
    val titleHi: String,
    val questions: List<ScienceQuestion>,
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 15,
    val totalSecondsPerQuestion: Int = 15,
    val selectedOptionIndex: Int? = null,
    val isTimedOut: Boolean = false,
    val autoAdvanceRemainingSec: Int = 0,
    val score: Int = 0,
    val bonusScore: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val timedOutCount: Int = 0,
    val currentStreak: Int = 0,
    val maxSessionStreak: Int = 0,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val levelUnlockedNext: Int? = null,
    val isNewLevelRecord: Boolean = false,
    val newlyUnlockedBadges: List<String> = emptyList(),
) {
    val currentQuestion: ScienceQuestion?
        get() = questions.getOrNull(currentIndex)

    val isRevealed: Boolean
        get() = selectedOptionIndex != null || isTimedOut

    val answeredCount: Int
        get() = correctCount + wrongCount + timedOutCount

    val accuracyPercent: Int
        get() = if (answeredCount <= 0) 0 else ((correctCount * 100f) / answeredCount).toInt()

    val totalDisplayQuestions: Int
        get() = questions.size

    val finalTotalScore: Int
        get() = score + bonusScore
}

data class ScienceMasterUiState(
    val isLoaded: Boolean = false,
    val isLoadingSession: Boolean = false,
    val selectedTier: ScienceDifficultyTier = ScienceDifficultyTier.EASY,
    val profile: ScienceMasterProfile = ScienceMasterProfile(),
    val settings: ScienceMasterSettings = ScienceMasterSettings(),
    val activeSession: ScienceQuizSession? = null,
    val todayDateKey: String = "",
    val toastMessage: String? = null,
    val achievements: List<ScienceAchievement> = emptyList(),
)
