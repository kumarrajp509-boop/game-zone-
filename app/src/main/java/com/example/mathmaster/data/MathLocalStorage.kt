package com.example.mathmaster.data

import android.content.Context
import com.example.mathmaster.model.InputStyle
import com.example.mathmaster.model.MathAchievement
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathGameMode
import com.example.mathmaster.model.MathProfile
import com.example.mathmaster.model.MathRunRecord
import com.example.mathmaster.model.MathSettings
import com.example.mathmaster.model.MathThemePreset
import com.example.mathmaster.model.TopicStat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class MathPersistedBundle(
    val profile: MathProfile = MathProfile(),
    val settings: MathSettings = MathSettings(),
    val topRuns: List<MathRunRecord> = emptyList(),
)

/**
 * Dedicated local JSON persistence for MATH MASTER.
 * Saves total attempts, correct/wrong counts, accuracy, best score, topic-wise stats (all 25),
 * difficulty-wise stats (Easy/Moderate/Hard), and unique solved bank IDs.
 * Stored separately from Classic Ludo & Tic-Tac-Toe so existing games remain completely safe.
 */
class MathLocalStorage(private val context: Context) {

    private val dataFile: File get() = File(context.filesDir, "math_master_profile_v1.json")

    suspend fun load(): MathPersistedBundle = withContext(Dispatchers.IO) {
        if (!dataFile.exists()) return@withContext MathPersistedBundle()
        try {
            val root = JSONObject(dataFile.readText())
            MathPersistedBundle(
                profile = root.optJSONObject("profile")?.let(::parseProfile) ?: MathProfile(),
                settings = root.optJSONObject("settings")?.let(::parseSettings) ?: MathSettings(),
                topRuns = root.optJSONArray("topRuns")?.let(::parseRuns) ?: emptyList(),
            )
        } catch (_: Throwable) {
            MathPersistedBundle()
        }
    }

    suspend fun save(bundle: MathPersistedBundle) = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject().apply {
                put("profile", serializeProfile(bundle.profile))
                put("settings", serializeSettings(bundle.settings))
                put("topRuns", serializeRuns(bundle.topRuns.take(25)))
            }
            dataFile.writeText(root.toString())
        } catch (_: Throwable) {
            // Safe offline fallback
        }
    }

    fun computeAchievements(profile: MathProfile): List<MathAchievement> {
        return listOf(
            MathAchievement(
                id = "first_run",
                title = "Warm-Up Complete",
                description = "Finish your first Math Master quiz",
                badgeEmoji = "⚡",
                target = 1,
                progress = profile.totalGamesPlayed,
            ),
            MathAchievement(
                id = "solver_50",
                title = "Mental Calculator",
                description = "Answer 50 questions correctly",
                badgeEmoji = "🧠",
                target = 50,
                progress = profile.totalCorrect,
            ),
            MathAchievement(
                id = "bank_100",
                title = "Century Explorer",
                description = "Solve 100 unique questions from the 1,000-Q bank",
                badgeEmoji = "📚",
                target = 100,
                progress = profile.uniqueSolvedIds.size,
            ),
            MathAchievement(
                id = "streak_10",
                title = "Unstoppable Combo",
                description = "Reach a 10-question winning streak",
                badgeEmoji = "🔥",
                target = 10,
                progress = profile.bestStreak,
            ),
            MathAchievement(
                id = "high_score_1500",
                title = "Score Breaker",
                description = "Score 1,500+ points in a single quiz",
                badgeEmoji = "🏆",
                target = 1500,
                progress = profile.highestScore,
            ),
            MathAchievement(
                id = "hard_master",
                title = "Hard Mode Conqueror",
                description = "Answer 25 Hard difficulty questions correctly",
                badgeEmoji = "💎",
                target = 25,
                progress = profile.difficultyStats[MathDifficulty.HARD]?.correct ?: 0,
            ),
            MathAchievement(
                id = "ai_slayer",
                title = "Human Over AI",
                description = "Defeat the AI opponent in AI Challenge",
                badgeEmoji = "🤖",
                target = 1,
                progress = profile.aiWinsCount,
            ),
            MathAchievement(
                id = "master_solver_500",
                title = "Math Grandmaster",
                description = "Solve 500 unique questions from the 1,000-Q bank",
                badgeEmoji = "👑",
                target = 500,
                progress = profile.uniqueSolvedIds.size,
            ),
            MathAchievement(
                id = "daily_devotee",
                title = "Daily Discipline",
                description = "Reach a 3-day daily login streak",
                badgeEmoji = "🌟",
                target = 3,
                progress = profile.dailyLoginStreak,
            ),
        )
    }

    private fun serializeProfile(p: MathProfile) = JSONObject().apply {
        put("totalGamesPlayed", p.totalGamesPlayed)
        put("totalCorrect", p.totalCorrect)
        put("totalIncorrect", p.totalIncorrect)
        put("totalSolveTimeMs", p.totalSolveTimeMs)
        put("highestScore", p.highestScore)
        put("bestStreak", p.bestStreak)
        put("xp", p.xp)
        put("coins", p.coins)
        put("dailyLoginStreak", p.dailyLoginStreak)
        put("lastDailyLoginEpochDay", p.lastDailyLoginEpochDay)
        put("lastDailyChallengeEpochDay", p.lastDailyChallengeEpochDay)
        put("dailyChallengesCompleted", p.dailyChallengesCompleted)
        put("aiWinsCount", p.aiWinsCount)

        val topicsObj = JSONObject()
        p.topicStats.forEach { (cat, stat) ->
            topicsObj.put(
                cat.name,
                JSONObject().apply {
                    put("attempted", stat.attempted)
                    put("correct", stat.correct)
                },
            )
        }
        put("topicStats", topicsObj)

        val diffObj = JSONObject()
        p.difficultyStats.forEach { (diff, stat) ->
            diffObj.put(
                diff.name,
                JSONObject().apply {
                    put("attempted", stat.attempted)
                    put("correct", stat.correct)
                },
            )
        }
        put("difficultyStats", diffObj)

        val solvedArr = JSONArray()
        p.uniqueSolvedIds.forEach { solvedArr.put(it) }
        put("uniqueSolvedIds", solvedArr)
    }

    private fun parseProfile(o: JSONObject): MathProfile {
        val topics = mutableMapOf<MathCategory, TopicStat>()
        val topicsObj = o.optJSONObject("topicStats")
        if (topicsObj != null) {
            MathCategory.entries.forEach { cat ->
                topicsObj.optJSONObject(cat.name)?.let { st ->
                    topics[cat] = TopicStat(
                        attempted = st.optInt("attempted", 0),
                        correct = st.optInt("correct", 0),
                    )
                }
            }
        }

        val diffs = mutableMapOf<MathDifficulty, TopicStat>()
        val diffObj = o.optJSONObject("difficultyStats")
        if (diffObj != null) {
            MathDifficulty.entries.forEach { diff ->
                diffObj.optJSONObject(diff.name)?.let { st ->
                    diffs[diff] = TopicStat(
                        attempted = st.optInt("attempted", 0),
                        correct = st.optInt("correct", 0),
                    )
                }
            }
        }

        val solvedIds = mutableSetOf<String>()
        val solvedArr = o.optJSONArray("uniqueSolvedIds")
        if (solvedArr != null) {
            for (i in 0 until solvedArr.length()) {
                val id = solvedArr.optString(i, "")
                if (id.isNotBlank()) solvedIds.add(id)
            }
        }

        return MathProfile(
            totalGamesPlayed = o.optInt("totalGamesPlayed", 0),
            totalCorrect = o.optInt("totalCorrect", 0),
            totalIncorrect = o.optInt("totalIncorrect", 0),
            totalSolveTimeMs = o.optLong("totalSolveTimeMs", 0L),
            highestScore = o.optInt("highestScore", 0),
            bestStreak = o.optInt("bestStreak", 0),
            xp = o.optInt("xp", 0),
            coins = o.optInt("coins", 100),
            dailyLoginStreak = o.optInt("dailyLoginStreak", 0),
            lastDailyLoginEpochDay = o.optLong("lastDailyLoginEpochDay", -1L),
            lastDailyChallengeEpochDay = o.optLong("lastDailyChallengeEpochDay", -1L),
            dailyChallengesCompleted = o.optInt("dailyChallengesCompleted", 0),
            aiWinsCount = o.optInt("aiWinsCount", 0),
            topicStats = topics,
            difficultyStats = diffs,
            uniqueSolvedIds = solvedIds,
        )
    }

    private fun serializeSettings(s: MathSettings) = JSONObject().apply {
        put("soundEnabled", s.soundEnabled)
        put("vibrationEnabled", s.vibrationEnabled)
        put("defaultInputStyle", s.defaultInputStyle.name)
        put("themePreset", s.themePreset.name)
    }

    private fun parseSettings(o: JSONObject) = MathSettings(
        soundEnabled = o.optBoolean("soundEnabled", true),
        vibrationEnabled = o.optBoolean("vibrationEnabled", true),
        defaultInputStyle = enumOrDefault(o.optString("defaultInputStyle"), InputStyle.MCQ_4),
        themePreset = enumOrDefault(o.optString("themePreset"), MathThemePreset.NEON_CYBER),
    )

    private fun serializeRuns(runs: List<MathRunRecord>) = JSONArray().apply {
        runs.forEach { r ->
            put(
                JSONObject().apply {
                    put("id", r.id)
                    put("timestampMillis", r.timestampMillis)
                    put("mode", r.mode.name)
                    put("difficulty", r.difficulty.name)
                    put("category", r.category.name)
                    put("score", r.score)
                    put("correctCount", r.correctCount)
                    put("totalAttempted", r.totalAttempted)
                    put("bestStreak", r.bestStreak)
                    put("avgSolveMs", r.avgSolveMs)
                },
            )
        }
    }

    private fun parseRuns(arr: JSONArray): List<MathRunRecord> {
        val list = mutableListOf<MathRunRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                MathRunRecord(
                    id = o.optString("id", "$i"),
                    timestampMillis = o.optLong("timestampMillis", 0L),
                    mode = enumOrDefault(o.optString("mode"), MathGameMode.QUIZ_CHALLENGE),
                    difficulty = enumOrDefault(o.optString("difficulty"), MathDifficulty.EASY),
                    category = enumOrDefault(o.optString("category"), MathCategory.MIXED),
                    score = o.optInt("score", 0),
                    correctCount = o.optInt("correctCount", 0),
                    totalAttempted = o.optInt("totalAttempted", 0),
                    bestStreak = o.optInt("bestStreak", 0),
                    avgSolveMs = o.optLong("avgSolveMs", 0L),
                ),
            )
        }
        return list
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T {
        return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
    }
}
