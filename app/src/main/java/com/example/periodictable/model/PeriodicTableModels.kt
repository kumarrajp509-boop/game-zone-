package com.example.periodictable.model

import androidx.compose.ui.graphics.Color

enum class ElementCategory(
    val labelEn: String,
    val labelHi: String,
    val shortLabel: String,
    val neonColor: Color,
    val lightColor: Color,
) {
    ALKALI_METAL(
        labelEn = "Alkali Metals",
        labelHi = "क्षार धातुएँ",
        shortLabel = "Alkali",
        neonColor = Color(0xFFFF4D6D),
        lightColor = Color(0xFFD9264E),
    ),
    ALKALINE_EARTH_METAL(
        labelEn = "Alkaline Earth Metals",
        labelHi = "क्षारीय मृदा धातुएँ",
        shortLabel = "Alk. Earth",
        neonColor = Color(0xFFFF9F1C),
        lightColor = Color(0xFFD47400),
    ),
    TRANSITION_METAL(
        labelEn = "Transition Metals",
        labelHi = "संक्रमण धातुएँ",
        shortLabel = "Transition",
        neonColor = Color(0xFF28D7FF),
        lightColor = Color(0xFF007EA7),
    ),
    POST_TRANSITION_METAL(
        labelEn = "Post-Transition Metals",
        labelHi = "उत्तर-संक्रमण धातुएँ",
        shortLabel = "Post-Trans.",
        neonColor = Color(0xFF2EC4B6),
        lightColor = Color(0xFF0F8B7D),
    ),
    METALLOID(
        labelEn = "Metalloids",
        labelHi = "उपधातुएँ",
        shortLabel = "Metalloids",
        neonColor = Color(0xFFA78BFA),
        lightColor = Color(0xFF6D28D9),
    ),
    NON_METAL(
        labelEn = "Non-metals",
        labelHi = "अधातुएँ",
        shortLabel = "Non-metals",
        neonColor = Color(0xFF39FF14),
        lightColor = Color(0xFF15803D),
    ),
    HALOGEN(
        labelEn = "Halogens",
        labelHi = "हैलोजन",
        shortLabel = "Halogens",
        neonColor = Color(0xFFFFD60A),
        lightColor = Color(0xFFB45309),
    ),
    NOBLE_GAS(
        labelEn = "Noble Gases",
        labelHi = "अक्रिय गैसें",
        shortLabel = "Noble Gases",
        neonColor = Color(0xFFE040FB),
        lightColor = Color(0xFFA21CAF),
    ),
    LANTHANIDE(
        labelEn = "Lanthanides",
        labelHi = "लैंथेनाइड्स",
        shortLabel = "Lanthanides",
        neonColor = Color(0xFF38BDF8),
        lightColor = Color(0xFF0369A1),
    ),
    ACTINIDE(
        labelEn = "Actinides",
        labelHi = "एक्टिनाइड्स",
        shortLabel = "Actinides",
        neonColor = Color(0xFFFF6B9D),
        lightColor = Color(0xFFBE185D),
    );

    fun accent(isDark: Boolean): Color = if (isDark) neonColor else lightColor

    companion object {
        fun fromWire(value: String): ElementCategory =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: TRANSITION_METAL
    }
}

enum class ElementBroadClass(
    val labelEn: String,
    val labelHi: String,
    val color: Color,
) {
    METAL("Metal", "धातु", Color(0xFF28D7FF)),
    NON_METAL("Non-metal", "अधातु", Color(0xFF39FF14)),
    METALLOID("Metalloid", "उपधातु", Color(0xFFA78BFA));

    companion object {
        fun fromWire(value: String): ElementBroadClass =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: METAL
    }
}

enum class PhysicalState(
    val labelEn: String,
    val labelHi: String,
    val badge: String,
    val color: Color,
) {
    SOLID("Solid", "ठोस", "S", Color(0xFF60A5FA)),
    LIQUID("Liquid", "द्रव", "L", Color(0xFF2DD4BF)),
    GAS("Gas", "गैस", "G", Color(0xFFF472B6)),
    UNKNOWN_PREDICTED("Predicted / Unknown", "अनुमानित / अज्ञात", "?", Color(0xFFFBBF24));

    companion object {
        fun fromWire(value: String): PhysicalState =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: SOLID
    }
}

enum class ElementOccurrence(
    val labelEn: String,
    val labelHi: String,
    val isSynthetic: Boolean,
) {
    NATURAL("Natural", "प्राकृतिक", false),
    TRACE_NATURAL("Natural (Trace / Radioactive)", "प्राकृतिक (अल्प / रेडियोधर्मी)", false),
    SYNTHETIC("Synthetic (Man-made)", "कृत्रिम (मानव-निर्मित)", true);

    companion object {
        fun fromWire(value: String): ElementOccurrence =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) } ?: NATURAL
    }
}

enum class PeriodicLanguage(val label: String, val shortLabel: String) {
    BILINGUAL("EN + हिंदी", "Both"),
    HINDI("हिंदी", "हिंदी"),
    ENGLISH("English", "EN"),
}

enum class PeriodicPropertyFilter(
    val labelEn: String,
    val labelHi: String,
) {
    ALL("All (118)", "सभी (118)"),
    METALS("Metals", "धातु"),
    NON_METALS("Non-metals", "अधातु"),
    METALLOIDS("Metalloids", "उपधातु"),
    SOLID("Solid", "ठोस"),
    LIQUID("Liquid", "द्रव"),
    GAS("Gas", "गैस"),
    SYNTHETIC("Synthetic", "कृत्रिम"),
    FAVORITES("Favourites", "पसंदीदा"),
}

enum class PeriodicMasterTab(val labelEn: String, val labelHi: String) {
    TABLE("Table", "सारणी"),
    COMPARE("Compare", "तुलना"),
    REVISION("Revise & SSC", "रिवीजन"),
    QUIZ("Quiz", "क्विज़"),
}

data class ChemicalElement(
    val atomicNumber: Int,
    val symbol: String,
    val nameEn: String,
    val nameHi: String,
    val atomicMass: String,
    val isMassEstimated: Boolean,
    val category: ElementCategory,
    val broadClass: ElementBroadClass,
    val physicalState: PhysicalState,
    val occurrence: ElementOccurrence,
    val group: Int,
    val period: Int,
    val block: String,
    val gridRow: Int,
    val gridCol: Int,
    val electronConfiguration: String,
    val shells: List<Int>,
    val valency: String,
    val appearanceEn: String,
    val appearanceHi: String,
    val density: String,
    val meltingPoint: String,
    val boilingPoint: String,
    val discoveryYear: String,
    val discovererEn: String,
    val discovererHi: String,
    val whatIsItHi: String,
    val whatIsItEn: String,
    val usesEn: String,
    val usesHi: String,
    val dailyLifeEn: String,
    val dailyLifeHi: String,
    val chemicalPropertiesEn: String,
    val chemicalPropertiesHi: String,
    val importantFactsEn: String,
    val importantFactsHi: String,
    val sscExamFactsEn: String,
    val sscExamFactsHi: String,
    val uncertaintyNoteEn: String = "",
    val uncertaintyNoteHi: String = "",
) {
    fun displayName(lang: PeriodicLanguage): String = when (lang) {
        PeriodicLanguage.ENGLISH -> nameEn
        PeriodicLanguage.HINDI -> nameHi
        PeriodicLanguage.BILINGUAL -> "$nameEn ($nameHi)"
    }

    fun shortName(lang: PeriodicLanguage): String = when (lang) {
        PeriodicLanguage.HINDI -> nameHi.substringBefore(" (")
        else -> nameEn
    }

    fun matchesSearch(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return atomicNumber.toString() == q ||
            atomicNumber.toString().startsWith(q) ||
            symbol.lowercase().contains(q) ||
            nameEn.lowercase().contains(q) ||
            nameHi.lowercase().contains(q) ||
            category.labelEn.lowercase().contains(q) ||
            category.labelHi.lowercase().contains(q) ||
            block.lowercase() == q
    }

    fun matchesPropertyFilter(filter: PeriodicPropertyFilter, favorites: Set<Int>): Boolean = when (filter) {
        PeriodicPropertyFilter.ALL -> true
        PeriodicPropertyFilter.METALS -> broadClass == ElementBroadClass.METAL
        PeriodicPropertyFilter.NON_METALS -> broadClass == ElementBroadClass.NON_METAL
        PeriodicPropertyFilter.METALLOIDS -> broadClass == ElementBroadClass.METALLOID
        PeriodicPropertyFilter.SOLID -> physicalState == PhysicalState.SOLID
        PeriodicPropertyFilter.LIQUID -> physicalState == PhysicalState.LIQUID
        PeriodicPropertyFilter.GAS -> physicalState == PhysicalState.GAS
        PeriodicPropertyFilter.SYNTHETIC -> occurrence.isSynthetic
        PeriodicPropertyFilter.FAVORITES -> atomicNumber in favorites
    }
}

enum class ChemQuizDifficulty(
    val labelEn: String,
    val labelHi: String,
    val subtitleEn: String,
    val maxAtomicNumber: Int,
    val questionCount: Int,
    val accent: Color,
) {
    EASY("Easy", "आसान", "Elements 1–30 • Symbols, Names & Metals", 30, 10, Color(0xFF22C55E)),
    MODERATE("Moderate", "मध्यम", "Elements 1–86 • Atomic No., Uses & States", 86, 15, Color(0xFF38BDF8)),
    HARD("Hard", "कठिन", "All 118 Elements • Configs & SSC Exam Facts", 118, 20, Color(0xFFF43F5E)),
}

enum class ChemQuizTopic(
    val labelEn: String,
    val labelHi: String,
) {
    MIXED("All Mixed", "सभी मिश्रित"),
    ATOMIC_NUMBER("Atomic Number", "परमाणु संख्या"),
    SYMBOL("Element Symbol", "तत्व प्रतीक"),
    ELEMENT_NAME("Element Name", "तत्व का नाम"),
    CLASSIFICATION("Metal / Non-metal", "धातु / अधातु"),
    USES("Uses & Daily Life", "उपयोग आधारित"),
    ELECTRON_CONFIG("Electron Config", "इलेक्ट्रॉन विन्यास"),
}

data class ChemQuizQuestion(
    val id: String,
    val elementAtomicNumber: Int,
    val topic: ChemQuizTopic,
    val promptEn: String,
    val promptHi: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
)

data class ChemQuizAnswerRecord(
    val question: ChemQuizQuestion,
    val selectedIndex: Int?, // null if timed out
    val isCorrect: Boolean,
    val timeSpentSec: Int,
)

data class ChemQuizSession(
    val titleEn: String,
    val titleHi: String,
    val difficulty: ChemQuizDifficulty,
    val topic: ChemQuizTopic,
    val isDailyChallenge: Boolean,
    val questions: List<ChemQuizQuestion>,
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 15,
    val secondsPerQuestion: Int = 15,
    val selectedOptionIndex: Int? = null,
    val isTimedOut: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val showWrongReview: Boolean = false,
    val records: List<ChemQuizAnswerRecord> = emptyList(),
) {
    val currentQuestion: ChemQuizQuestion?
        get() = questions.getOrNull(currentIndex)

    val isAnswered: Boolean
        get() = selectedOptionIndex != null || isTimedOut

    val correctCount: Int
        get() = records.count { it.isCorrect }

    val wrongRecords: List<ChemQuizAnswerRecord>
        get() = records.filter { !it.isCorrect }

    val scorePoints: Int
        get() = (correctCount * 10)

    val percentage: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100) / questions.size).coerceIn(0, 100)
}

data class PeriodicExamHighlight(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val elementNumbers: List<Int>,
)

data class PeriodicTableProgress(
    val favoriteElements: Set<Int> = emptySet(),
    val revisedElements: Set<Int> = emptySet(),
    val quizBestScore: Int = 0,
    val quizBestAccuracy: Int = 0,
    val quizTotalCorrect: Int = 0,
    val quizTotalAttempted: Int = 0,
    val quizzesCompleted: Int = 0,
    val dailyChallengeDate: String = "",
    val dailyChallengeBestScore: Int = 0,
    val isDarkMode: Boolean = true,
    val language: PeriodicLanguage = PeriodicLanguage.BILINGUAL,
)

data class PeriodicTableUiState(
    val isLoaded: Boolean = false,
    val elements: List<ChemicalElement> = emptyList(),
    val activeTab: PeriodicMasterTab = PeriodicMasterTab.TABLE,
    val selectedCategory: ElementCategory? = null,
    val selectedPropertyFilter: PeriodicPropertyFilter = PeriodicPropertyFilter.ALL,
    val searchQuery: String = "",
    val isGridTableMode: Boolean = true,
    val tableZoom: Float = 1.0f,
    val spotlightAtomicNumber: Int = 6, // Carbon featured by default (matches sleek reference!)
    val detailAtomicNumber: Int? = null,
    val compareFirstAtomicNumber: Int = 11, // Sodium
    val compareSecondAtomicNumber: Int = 17, // Chlorine
    val revisionIndex: Int = 0,
    val revisionFlipped: Boolean = false,
    val revisionOnlyFavorites: Boolean = false,
    val selectedQuizDifficulty: ChemQuizDifficulty = ChemQuizDifficulty.EASY,
    val selectedQuizTopic: ChemQuizTopic = ChemQuizTopic.MIXED,
    val activeQuiz: ChemQuizSession? = null,
    val todayDateKey: String = "",
    val progress: PeriodicTableProgress = PeriodicTableProgress(),
    val toastMessage: String? = null,
) {
    val spotlightElement: ChemicalElement?
        get() = elements.firstOrNull { it.atomicNumber == spotlightAtomicNumber } ?: elements.firstOrNull()

    val detailElement: ChemicalElement?
        get() = detailAtomicNumber?.let { z -> elements.firstOrNull { it.atomicNumber == z } }

    val compareFirstElement: ChemicalElement?
        get() = elements.firstOrNull { it.atomicNumber == compareFirstAtomicNumber } ?: elements.firstOrNull()

    val compareSecondElement: ChemicalElement?
        get() = elements.firstOrNull { it.atomicNumber == compareSecondAtomicNumber } ?: elements.getOrNull(1)

    val isDailyCompletedToday: Boolean
        get() = todayDateKey.isNotBlank() && progress.dailyChallengeDate == todayDateKey
}
