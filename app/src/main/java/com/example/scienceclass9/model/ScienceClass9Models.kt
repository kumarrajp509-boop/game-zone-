package com.example.scienceclass9.model

enum class Sci9Subject(
    val titleHindi: String,
    val titleEnglish: String,
    val shortHindi: String,
) {
    PHYSICS("भौतिक विज्ञान", "Physics", "भौतिकी"),
    CHEMISTRY("रसायन विज्ञान", "Chemistry", "रसायन"),
    BIOLOGY("जीव विज्ञान", "Biology", "जीव विज्ञान");

    companion object {
        fun fromWire(value: String): Sci9Subject = when (value.uppercase()) {
            "PHYSICS" -> PHYSICS
            "CHEMISTRY" -> CHEMISTRY
            "BIOLOGY" -> BIOLOGY
            else -> PHYSICS
        }
    }
}

enum class Sci9Difficulty(val labelHindi: String) {
    EASY("सरल"),
    MEDIUM("मध्यम"),
    HARD("कठिन");

    companion object {
        fun fromWire(value: String): Sci9Difficulty = when (value.uppercase()) {
            "EASY" -> EASY
            "MEDIUM" -> MEDIUM
            "HARD" -> HARD
            else -> EASY
        }
    }
}

enum class Sci9Tab(val labelHindi: String) {
    BOOK("पुस्तक"),
    QUIZ("टेस्ट"),
    REVISION("रिवीजन"),
    SEARCH("खोजें"),
    REPORT("रिपोर्ट"),
}

enum class Sci9ReaderSection(val labelHindi: String) {
    OVERVIEW("अध्याय व टॉपिक्स"),
    CONCEPTS("परिभाषा, नियम व सूत्र"),
    LAB_DIAGRAMS("गतिविधि, तालिका व चित्र"),
    QUESTIONS("पाठगत, अभ्यास व आंकिक"),
    EXAM_BANK("लघु, दीर्घ, A-R व MCQ"),
    SUMMARY_CHECK("सारांश व सत्यापन"),
}

data class Sci9Subtopic(
    val code: String,
    val title: String,
    val content: String,
)

data class Sci9Topic(
    val code: String,
    val title: String,
    val summary: String,
    val subtopics: List<Sci9Subtopic>,
)

data class Sci9Definition(
    val term: String,
    val meaning: String,
)

data class Sci9Law(
    val name: String,
    val statement: String,
    val significance: String,
)

data class Sci9Formula(
    val title: String,
    val expression: String,
    val siUnit: String,
    val variables: String,
)

data class Sci9Example(
    val title: String,
    val problem: String,
    val solution: String,
)

data class Sci9Activity(
    val code: String,
    val title: String,
    val aim: String,
    val procedure: String,
    val observation: String,
    val conclusion: String,
)

data class Sci9Table(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

data class Sci9Diagram(
    val diagramKey: String,
    val title: String,
    val description: String,
    val labels: List<String>,
)

data class Sci9InTextQuestion(
    val id: String,
    val sectionTag: String,
    val question: String,
    val answer: String,
    val explanation: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9ExerciseQuestion(
    val id: String,
    val questionNo: String,
    val question: String,
    val answer: String,
    val explanation: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9NumericalQuestion(
    val id: String,
    val question: String,
    val given: String,
    val formula: String,
    val steps: List<String>,
    val finalAnswer: String,
    val unit: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9LongShortQuestion(
    val id: String,
    val question: String,
    val answer: String,
    val keyPoints: List<String>,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9ConceptualQuestion(
    val id: String,
    val question: String,
    val answer: String,
    val reasoning: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9AssertionReasonQuestion(
    val id: String,
    val assertion: String,
    val reason: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9McqQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topic: String,
    val difficulty: Sci9Difficulty,
)

data class Sci9Chapter(
    val id: String,
    val chapterNumber: Int,
    val subject: Sci9Subject,
    val isArchived: Boolean,
    val syllabusNote: String,
    val title: String,
    val englishTitle: String,
    val introduction: String,
    val topics: List<Sci9Topic>,
    val concepts: List<String>,
    val definitions: List<Sci9Definition>,
    val laws: List<Sci9Law>,
    val formulas: List<Sci9Formula>,
    val examples: List<Sci9Example>,
    val activities: List<Sci9Activity>,
    val keyFacts: List<String>,
    val tables: List<Sci9Table>,
    val diagrams: List<Sci9Diagram>,
    val inTextQuestions: List<Sci9InTextQuestion>,
    val exerciseQuestions: List<Sci9ExerciseQuestion>,
    val numericalQuestions: List<Sci9NumericalQuestion>,
    val shortQuestions: List<Sci9LongShortQuestion>,
    val longQuestions: List<Sci9LongShortQuestion>,
    val conceptualQuestions: List<Sci9ConceptualQuestion>,
    val assertionReasonQuestions: List<Sci9AssertionReasonQuestion>,
    val mcqQuestions: List<Sci9McqQuestion>,
    val summaryPoints: List<String>,
    val revisionNotes: List<String>,
) {
    val totalSubtopics: Int
        get() = topics.sumOf { it.subtopics.size }

    val totalPracticeQuestions: Int
        get() = numericalQuestions.size + shortQuestions.size + longQuestions.size +
            conceptualQuestions.size + assertionReasonQuestions.size + mcqQuestions.size

    val totalAllQuestions: Int
        get() = inTextQuestions.size + exerciseQuestions.size + totalPracticeQuestions
}

/**
 * 11-Point live content verification checklist for every chapter.
 * A chapter is marked 100% complete ONLY when all 11 checks genuinely pass.
 */
data class Sci9ChecklistItem(
    val labelHindi: String,
    val verified: Boolean,
    val detail: String,
)

data class Sci9ChapterChecklist(
    val chapterId: String,
    val items: List<Sci9ChecklistItem>,
) {
    val passedCount: Int get() = items.count { it.verified }
    val totalCount: Int get() = items.size
    val missingCount: Int get() = items.count { !it.verified }
    val verifiedPercent: Int get() = if (totalCount == 0) 0 else (passedCount * 100) / totalCount
    val isFullyComplete: Boolean get() = totalCount > 0 && missingCount == 0
}

data class Sci9SubjectReport(
    val titleHindi: String,
    val subject: Sci9Subject?,
    val isArchivedGroup: Boolean,
    val totalChapters: Int,
    val totalTopics: Int,
    val totalSubtopics: Int,
    val totalDefinitions: Int,
    val totalExamples: Int,
    val totalDiagrams: Int,
    val totalInTextQuestions: Int,
    val totalExerciseQuestions: Int,
    val totalPracticeQuestions: Int,
    val verifiedContentPercent: Int,
    val missingContentCount: Int,
)

data class Sci9CompletionReport(
    val subjectReports: List<Sci9SubjectReport>,
    val archivedReport: Sci9SubjectReport,
    val grandTotal: Sci9SubjectReport,
)

/** Unified playable quiz item generated from MCQs and Assertion-Reason items. */
data class Sci9QuizItem(
    val id: String,
    val chapterId: String,
    val chapterTitle: String,
    val subject: Sci9Subject,
    val topic: String,
    val difficulty: Sci9Difficulty,
    val isAssertionReason: Boolean,
    val prompt: String,
    val subPrompt: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class Sci9AnswerRecord(
    val item: Sci9QuizItem,
    val selectedIndex: Int?,
    val timedOut: Boolean,
    val timeSpentSec: Int,
) {
    val isCorrect: Boolean get() = selectedIndex != null && selectedIndex == item.correctIndex
}

data class Sci9QuizSession(
    val titleHindi: String,
    val chapterId: String? = null,
    val subject: Sci9Subject? = null,
    val items: List<Sci9QuizItem>,
    val currentIndex: Int = 0,
    val answers: List<Sci9AnswerRecord> = emptyList(),
    val selectedOptionIndex: Int? = null,
    val isCurrentAnswered: Boolean = false,
    val secondsRemaining: Int = SECONDS_PER_QUESTION,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val totalTimeSpentSec: Int = 0,
) {
    companion object {
        const val SECONDS_PER_QUESTION = 20
    }

    val currentItem: Sci9QuizItem? get() = items.getOrNull(currentIndex)
    val correctCount: Int get() = answers.count { it.isCorrect }
    val wrongCount: Int get() = answers.count { !it.isCorrect }
    val score: Int get() = correctCount * 10
    val accuracyPercent: Int
        get() = if (answers.isEmpty()) 0 else ((correctCount * 100) / answers.size).coerceIn(0, 100)
}

data class Sci9SearchHit(
    val id: String,
    val chapterId: String,
    val chapterTitle: String,
    val subject: Sci9Subject,
    val isArchived: Boolean,
    val categoryBadge: String,
    val title: String,
    val snippet: String,
    val targetSection: Sci9ReaderSection,
)

data class Sci9Progress(
    val completedChapterIds: Set<String> = emptySet(),
    val bookmarkedChapterIds: Set<String> = emptySet(),
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val wrongQuestionIds: Set<String> = emptySet(),
    val quizzesCompleted: Int = 0,
    val totalAttempted: Int = 0,
    val totalCorrect: Int = 0,
    val bestAccuracy: Int = 0,
    val totalScore: Int = 0,
    val isDarkMode: Boolean = true,
) {
    val overallAccuracy: Int
        get() = if (totalAttempted <= 0) 0 else ((totalCorrect * 100) / totalAttempted).coerceIn(0, 100)
}

data class Sci9UiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val activeTab: Sci9Tab = Sci9Tab.BOOK,
    val selectedSubjectFilter: Sci9Subject? = null,
    val showArchivedSection: Boolean = false,
    val chapters: List<Sci9Chapter> = emptyList(),
    val checklistsByChapter: Map<String, Sci9ChapterChecklist> = emptyMap(),
    val completionReport: Sci9CompletionReport? = null,
    val openedChapterId: String? = null,
    val activeReaderSection: Sci9ReaderSection = Sci9ReaderSection.OVERVIEW,
    val hideDiagramLabelsForPractice: Boolean = false,
    val searchQuery: String = "",
    val searchHits: List<Sci9SearchHit> = emptyList(),
    val revisionChapterId: String? = null,
    val activeQuiz: Sci9QuizSession? = null,
    val progress: Sci9Progress = Sci9Progress(),
    val snackbarMessage: String? = null,
) {
    val openedChapter: Sci9Chapter?
        get() = chapters.firstOrNull { it.id == openedChapterId }
}
