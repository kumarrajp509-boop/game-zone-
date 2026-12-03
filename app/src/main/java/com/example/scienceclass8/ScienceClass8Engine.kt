package com.example.scienceclass8

import com.example.scienceclass8.model.Sci8ChapterProgress
import com.example.scienceclass8.model.Sci8Difficulty
import com.example.scienceclass8.model.Sci8Progress
import com.example.scienceclass8.model.Sci8Question
import com.example.scienceclass8.model.Sci8QuizSession
import com.example.scienceclass8.model.Sci8Subject
import kotlin.random.Random

/**
 * Pure-Kotlin business engine for Science Master Class 8.
 * Handles quiz generation, level unlock rules, daily challenge determinism,
 * search filtering, and Hindi performance diagnostics.
 */
object ScienceClass8Engine {

    const val UNLOCK_PASS_PERCENT = 40

    fun selectChapterLevelQuestions(
        allQuestions: List<Sci8Question>,
        chapterId: String,
        difficulty: Sci8Difficulty,
        count: Int = Sci8QuizSession.QUESTIONS_PER_QUIZ,
        random: Random = Random.Default,
    ): List<Sci8Question> {
        val pool = allQuestions.filter { it.chapterId == chapterId && it.difficulty == difficulty }
        return pool.shuffled(random).take(count)
    }

    fun selectSubjectQuestions(
        allQuestions: List<Sci8Question>,
        subject: Sci8Subject?,
        difficulty: Sci8Difficulty? = null,
        count: Int = Sci8QuizSession.QUESTIONS_PER_QUIZ,
        random: Random = Random.Default,
    ): List<Sci8Question> {
        val pool = allQuestions.filter { q ->
            (subject == null || q.subject == subject) &&
                (difficulty == null || q.difficulty == difficulty)
        }
        return pool.shuffled(random).take(count)
    }

    /**
     * Generates a balanced 20-question Daily Science Challenge deterministic for [dateKey]:
     * 7 Physics + 7 Chemistry + 6 Biology.
     */
    fun selectDailyChallengeQuestions(
        allQuestions: List<Sci8Question>,
        dateKey: String,
        count: Int = Sci8QuizSession.QUESTIONS_PER_QUIZ,
    ): List<Sci8Question> {
        val seed = dateKey.hashCode().toLong() * 31L + 8080L
        val rng = Random(seed)
        val phy = allQuestions.filter { it.subject == Sci8Subject.PHYSICS }.shuffled(rng).take(7)
        val chm = allQuestions.filter { it.subject == Sci8Subject.CHEMISTRY }.shuffled(rng).take(7)
        val bio = allQuestions.filter { it.subject == Sci8Subject.BIOLOGY }.shuffled(rng).take(6)
        return (phy + chm + bio).shuffled(rng).take(count)
    }

    fun searchQuestions(
        allQuestions: List<Sci8Question>,
        query: String,
        subjectFilter: Sci8Subject?,
    ): List<Sci8Question> {
        val trimmed = query.trim()
        return allQuestions.filter { q ->
            val subjectOk = subjectFilter == null || q.subject == subjectFilter
            if (!subjectOk) return@filter false
            if (trimmed.isEmpty()) return@filter true
            q.question.contains(trimmed, ignoreCase = true) ||
                q.chapter.contains(trimmed, ignoreCase = true) ||
                q.topic.contains(trimmed, ignoreCase = true) ||
                q.explanation.contains(trimmed, ignoreCase = true) ||
                q.options.any { it.contains(trimmed, ignoreCase = true) }
        }
    }

    fun applyChapterLevelCompletion(
        progress: Sci8Progress,
        chapterId: String,
        difficulty: Sci8Difficulty,
        accuracyPercent: Int,
        score: Int,
    ): Pair<Sci8Progress, String?> {
        val existing = progress.chapterProgress[chapterId] ?: Sci8ChapterProgress(chapterId)
        val passed = accuracyPercent >= UNLOCK_PASS_PERCENT
        var newlyUnlocked: String? = null

        val updatedChapter = when (difficulty) {
            Sci8Difficulty.EASY -> {
                val nowDone = existing.easyCompleted || passed
                if (!existing.easyCompleted && nowDone) {
                    newlyUnlocked = "बधाई हो! इस अध्याय का स्तर 2 (मध्यम) अनलॉक हो गया!"
                }
                existing.copy(
                    easyCompleted = nowDone,
                    easyBestScore = maxOf(existing.easyBestScore, score),
                )
            }
            Sci8Difficulty.MEDIUM -> {
                val nowDone = existing.mediumCompleted || passed
                if (!existing.mediumCompleted && nowDone) {
                    newlyUnlocked = "शानदार! इस अध्याय का स्तर 3 (कठिन) अनलॉक हो गया!"
                }
                existing.copy(
                    mediumCompleted = nowDone,
                    mediumBestScore = maxOf(existing.mediumBestScore, score),
                )
            }
            Sci8Difficulty.HARD -> {
                val nowDone = existing.hardCompleted || passed
                if (!existing.hardCompleted && nowDone) {
                    newlyUnlocked = "अद्भुत! आपने इस अध्याय के तीनों स्तर पूर्ण कर लिए!"
                }
                existing.copy(
                    hardCompleted = nowDone,
                    hardBestScore = maxOf(existing.hardBestScore, score),
                )
            }
        }

        val updatedMap = progress.chapterProgress.toMutableMap().apply {
            put(chapterId, updatedChapter)
        }
        return progress.copy(chapterProgress = updatedMap) to newlyUnlocked
    }

    fun computeSubjectProgressPercent(
        subject: Sci8Subject,
        chapters: List<String>,
        progress: Sci8Progress,
    ): Int {
        if (chapters.isEmpty()) return 0
        val totalLevels = chapters.size * 3
        val done = chapters.sumOf { chId ->
            progress.chapterProgress[chId]?.completedLevelsCount ?: 0
        }
        return ((done * 100) / totalLevels).coerceIn(0, 100)
    }

    fun performanceAnalysisHindi(accuracyPercent: Int): Pair<String, String> = when {
        accuracyPercent >= 90 -> "उत्कृष्ट प्रदर्शन!" to "आपकी विज्ञान की समझ बहुत मजबूत है। अगले कठिन स्तर की ओर बढ़ें।"
        accuracyPercent >= 75 -> "बहुत अच्छा!" to "अधिकांश प्रश्न सही रहे। गलत हुए प्रश्नों का एक बार रिवीजन करें।"
        accuracyPercent >= 50 -> "अच्छा प्रयास!" to "आप सही दिशा में हैं। अभ्यास मोड व रिवीजन से सटीकता और बढ़ाएँ।"
        accuracyPercent >= 40 -> "स्तर उत्तीर्ण!" to "आपने स्तर पार कर लिया है, पर बेहतर पकड़ के लिए अध्याय दोहराएँ।"
        else -> "अधिक अभ्यास की आवश्यकता है" to "निराश न हों! रिवीजन मोड में सरल व्याख्या पढ़ें और दोबारा प्रयास करें।"
    }

    fun formatDurationHindi(totalSeconds: Int): String {
        val sec = totalSeconds.coerceAtLeast(0)
        val mins = sec / 60
        val rem = sec % 60
        return if (mins > 0) "${mins} मि. ${rem} से." else "${rem} सेकंड"
    }
}
