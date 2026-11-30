package com.example.mindninja.data

import android.content.Context
import com.example.mindninja.model.NinjaAchievement
import com.example.mindninja.model.NinjaAvatarSkin
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaCategoryStat
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaGameMode
import com.example.mindninja.model.NinjaProfile
import com.example.mindninja.model.NinjaRunRecord
import com.example.mindninja.model.NinjaSettings
import com.example.mindninja.model.NinjaThemePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class MindNinjaPersistedBundle(
    val profile: NinjaProfile = NinjaProfile(),
    val settings: NinjaSettings = NinjaSettings(),
    val topRuns: List<NinjaRunRecord> = emptyList(),
)

/**
 * Dedicated offline persistence for MIND NINJA (`mind_ninja_profile_v1.json`).
 * Completely isolated from Classic Ludo, Math Master, and 3D Tic-Tac-Toe files.
 */
class MindNinjaLocalStorage(private val context: Context) {

    private val saveFile: File get() = File(context.filesDir, "mind_ninja_profile_v1.json")

    suspend fun load(): MindNinjaPersistedBundle = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) return@withContext MindNinjaPersistedBundle()
        try {
            val root = JSONObject(saveFile.readText())
            MindNinjaPersistedBundle(
                profile = root.optJSONObject("profile")?.let(::parseProfile) ?: NinjaProfile(),
                settings = root.optJSONObject("settings")?.let(::parseSettings) ?: NinjaSettings(),
                topRuns = root.optJSONArray("topRuns")?.let(::parseRuns) ?: emptyList(),
            )
        } catch (_: Throwable) {
            MindNinjaPersistedBundle()
        }
    }

    suspend fun save(bundle: MindNinjaPersistedBundle) = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject().apply {
                put("profile", serializeProfile(bundle.profile))
                put("settings", serializeSettings(bundle.settings))
                put("topRuns", serializeRuns(bundle.topRuns.take(30)))
            }
            saveFile.writeText(root.toString())
        } catch (_: Throwable) {
            // Safe offline fallback
        }
    }

    fun computeAchievements(profile: NinjaProfile): List<NinjaAchievement> = listOf(
        NinjaAchievement("first_step", "Dojo Initiate", "Complete your first Mind Ninja session", "🥋", 1, profile.totalGamesPlayed),
        NinjaAchievement("explorer_10", "Curious Shinobi", "Play 10 different brain activities", "🧭", 10, profile.playedActivityIds.size),
        NinjaAchievement("explorer_35", "Polymath Warrior", "Play 35 different brain activities", "🌟", 35, profile.playedActivityIds.size),
        NinjaAchievement("explorer_115", "Grand 115 Master", "Play all 115 Mind Ninja activities", "👑", 115, profile.playedActivityIds.size),
        NinjaAchievement("correct_100", "Sharp Mind", "Solve 100 challenges accurately", "🧠", 100, profile.totalCorrect),
        NinjaAchievement("streak_10", "Unbroken Focus", "Achieve a 10-answer winning streak", "🔥", 10, profile.bestStreak),
        NinjaAchievement("high_score", "High Score Legend", "Reach 2,000+ points in one session", "🏆", 2000, profile.bestScore),
        NinjaAchievement("boss_slayer", "Shogun Slayer", "Defeat the Cyber Boss in Boss Challenge", "👹", 1, profile.bossesDefeated),
        NinjaAchievement("ai_victor", "Human Supremacy", "Beat the AI in Player vs AI mode", "🤖", 1, profile.aiWins),
        NinjaAchievement("daily_streak", "Daily Discipline", "Keep a 3-day Ninja login streak", "💎", 3, profile.dailyStreak),
    )

    private fun serializeProfile(p: NinjaProfile) = JSONObject().apply {
        put("totalGamesPlayed", p.totalGamesPlayed)
        put("totalCorrect", p.totalCorrect)
        put("totalIncorrect", p.totalIncorrect)
        put("xp", p.xp)
        put("coins", p.coins)
        put("diamonds", p.diamonds)
        put("bestScore", p.bestScore)
        put("bestStreak", p.bestStreak)
        put("dailyStreak", p.dailyStreak)
        put("lastDailyLoginEpochDay", p.lastDailyLoginEpochDay)
        put("lastDailyChallengeEpochDay", p.lastDailyChallengeEpochDay)
        put("weeklyBestScore", p.weeklyBestScore)
        put("lastWeeklyEpochWeek", p.lastWeeklyEpochWeek)
        put("bossesDefeated", p.bossesDefeated)
        put("aiWins", p.aiWins)
        put("unlockedThemeIds", JSONArray(p.unlockedThemeIds.toList()))
        put("unlockedSkinIds", JSONArray(p.unlockedSkinIds.toList()))
        put("playedActivityIds", JSONArray(p.playedActivityIds.toList()))

        val catObj = JSONObject()
        p.categoryStats.forEach { (cat, st) ->
            catObj.put(
                cat.name,
                JSONObject().apply {
                    put("attempted", st.attempted)
                    put("correct", st.correct)
                    put("bestScore", st.bestScore)
                },
            )
        }
        put("categoryStats", catObj)
    }

    private fun parseProfile(o: JSONObject): NinjaProfile {
        val catMap = mutableMapOf<NinjaCategory, NinjaCategoryStat>()
        val catObj = o.optJSONObject("categoryStats")
        if (catObj != null) {
            NinjaCategory.entries.forEach { cat ->
                catObj.optJSONObject(cat.name)?.let { st ->
                    catMap[cat] = NinjaCategoryStat(
                        attempted = st.optInt("attempted", 0),
                        correct = st.optInt("correct", 0),
                        bestScore = st.optInt("bestScore", 0),
                    )
                }
            }
        }
        return NinjaProfile(
            totalGamesPlayed = o.optInt("totalGamesPlayed", 0),
            totalCorrect = o.optInt("totalCorrect", 0),
            totalIncorrect = o.optInt("totalIncorrect", 0),
            xp = o.optInt("xp", 0),
            coins = o.optInt("coins", 150),
            diamonds = o.optInt("diamonds", 10),
            bestScore = o.optInt("bestScore", 0),
            bestStreak = o.optInt("bestStreak", 0),
            dailyStreak = o.optInt("dailyStreak", 0),
            lastDailyLoginEpochDay = o.optLong("lastDailyLoginEpochDay", -1L),
            lastDailyChallengeEpochDay = o.optLong("lastDailyChallengeEpochDay", -1L),
            weeklyBestScore = o.optInt("weeklyBestScore", 0),
            lastWeeklyEpochWeek = o.optLong("lastWeeklyEpochWeek", -1L),
            bossesDefeated = o.optInt("bossesDefeated", 0),
            aiWins = o.optInt("aiWins", 0),
            unlockedThemeIds = parseStringSet(o.optJSONArray("unlockedThemeIds"), setOf(NinjaThemePreset.CYBER_DOJO.id)),
            unlockedSkinIds = parseStringSet(o.optJSONArray("unlockedSkinIds"), setOf(NinjaAvatarSkin.SHADOW_CYAN.id)),
            playedActivityIds = parseStringSet(o.optJSONArray("playedActivityIds"), emptySet()),
            categoryStats = catMap,
        )
    }

    private fun parseStringSet(arr: JSONArray?, fallback: Set<String>): Set<String> {
        if (arr == null) return fallback
        val set = LinkedHashSet<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "")
            if (s.isNotBlank()) set.add(s)
        }
        return if (set.isEmpty()) fallback else set
    }

    private fun serializeSettings(s: NinjaSettings) = JSONObject().apply {
        put("soundEnabled", s.soundEnabled)
        put("vibrationEnabled", s.vibrationEnabled)
        put("selectedThemeId", s.selectedThemeId)
        put("selectedSkinId", s.selectedSkinId)
    }

    private fun parseSettings(o: JSONObject) = NinjaSettings(
        soundEnabled = o.optBoolean("soundEnabled", true),
        vibrationEnabled = o.optBoolean("vibrationEnabled", true),
        selectedThemeId = o.optString("selectedThemeId", NinjaThemePreset.CYBER_DOJO.id),
        selectedSkinId = o.optString("selectedSkinId", NinjaAvatarSkin.SHADOW_CYAN.id),
    )

    private fun serializeRuns(runs: List<NinjaRunRecord>) = JSONArray().apply {
        runs.forEach { r ->
            put(
                JSONObject().apply {
                    put("id", r.id)
                    put("timestampMillis", r.timestampMillis)
                    put("activityTitle", r.activityTitle)
                    put("category", r.category.name)
                    put("difficulty", r.difficulty.name)
                    put("mode", r.mode.name)
                    put("score", r.score)
                    put("accuracyPercent", r.accuracyPercent)
                    put("correctCount", r.correctCount)
                    put("totalCount", r.totalCount)
                },
            )
        }
    }

    private fun parseRuns(arr: JSONArray): List<NinjaRunRecord> {
        val list = mutableListOf<NinjaRunRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                NinjaRunRecord(
                    id = o.optString("id", "$i"),
                    timestampMillis = o.optLong("timestampMillis", 0L),
                    activityTitle = o.optString("activityTitle", "Mind Ninja"),
                    category = enumOrDefault(o.optString("category"), NinjaCategory.IQ_LOGIC),
                    difficulty = enumOrDefault(o.optString("difficulty"), NinjaDifficulty.EASY),
                    mode = enumOrDefault(o.optString("mode"), NinjaGameMode.SINGLE_PLAYER),
                    score = o.optInt("score", 0),
                    accuracyPercent = o.optInt("accuracyPercent", 0),
                    correctCount = o.optInt("correctCount", 0),
                    totalCount = o.optInt("totalCount", 0),
                ),
            )
        }
        return list
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: fallback
}
