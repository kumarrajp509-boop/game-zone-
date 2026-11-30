package com.example.arrowpuzzle.data

import android.content.Context
import com.example.arrowpuzzle.model.ArrowAchievement
import com.example.arrowpuzzle.model.ArrowBoardTheme
import com.example.arrowpuzzle.model.ArrowLevelRecord
import com.example.arrowpuzzle.model.ArrowProgressProfile
import com.example.arrowpuzzle.model.ArrowSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ArrowPersistedBundle(
    val profile: ArrowProgressProfile = ArrowProgressProfile(),
    val settings: ArrowSettings = ArrowSettings(),
)

/**
 * Isolated offline JSON storage for Arrow Puzzle – Tap Away Master.
 */
class ArrowLocalStorage(private val context: Context) {

    private val file: File get() = File(context.filesDir, "arrow_puzzle_progress_v1.json")

    suspend fun load(): ArrowPersistedBundle = withContext(Dispatchers.IO) {
        try {
            if (!file.exists()) return@withContext ArrowPersistedBundle()
            val root = JSONObject(file.readText())
            val pObj = root.optJSONObject("profile") ?: JSONObject()
            val sObj = root.optJSONObject("settings") ?: JSONObject()

            val recordsMap = LinkedHashMap<Int, ArrowLevelRecord>()
            val recObj = pObj.optJSONObject("levelRecords")
            if (recObj != null) {
                val keys = recObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lvl = k.toIntOrNull() ?: continue
                    val v = recObj.optJSONObject(k) ?: continue
                    recordsMap[lvl] = ArrowLevelRecord(
                        stars = v.optInt("stars", 1).coerceIn(1, 3),
                        bestSeconds = v.optInt("bestSeconds", 0),
                        bestScore = v.optInt("bestScore", 0),
                    )
                }
            }

            val animals = LinkedHashSet<String>()
            pObj.optJSONArray("animalsCompleted")?.let { arr ->
                for (i in 0 until arr.length()) animals.add(arr.optString(i))
            }

            val dailyDays = LinkedHashSet<Long>()
            pObj.optJSONArray("dailyCompletedEpochDays")?.let { arr ->
                for (i in 0 until arr.length()) dailyDays.add(arr.optLong(i))
            }

            val profile = ArrowProgressProfile(
                highestUnlockedLevel = pObj.optInt("highestUnlockedLevel", 1).coerceIn(1, 500),
                levelRecords = recordsMap,
                totalScore = pObj.optInt("totalScore", 0),
                coins = pObj.optInt("coins", 200),
                hintsAvailable = pObj.optInt("hintsAvailable", 10),
                totalArrowsCleared = pObj.optInt("totalArrowsCleared", 0),
                perfectLevelsCount = pObj.optInt("perfectLevelsCount", 0),
                animalsCompleted = animals,
                dailyCompletedEpochDays = dailyDays,
                randomSolvedCount = pObj.optInt("randomSolvedCount", 0),
                fastestClearSeconds = pObj.optInt("fastestClearSeconds", 0),
            )

            val settings = ArrowSettings(
                soundEnabled = sObj.optBoolean("soundEnabled", true),
                musicEnabled = sObj.optBoolean("musicEnabled", false),
                vibrationEnabled = sObj.optBoolean("vibrationEnabled", true),
                boardThemeId = sObj.optString("boardThemeId", ArrowBoardTheme.PURE_WHITE.id),
            )

            ArrowPersistedBundle(profile, settings)
        } catch (_: Throwable) {
            ArrowPersistedBundle()
        }
    }

    suspend fun save(bundle: ArrowPersistedBundle) = withContext(Dispatchers.IO) {
        try {
            val p = bundle.profile
            val recObj = JSONObject()
            p.levelRecords.forEach { (lvl, rec) ->
                recObj.put(
                    lvl.toString(),
                    JSONObject().apply {
                        put("stars", rec.stars)
                        put("bestSeconds", rec.bestSeconds)
                        put("bestScore", rec.bestScore)
                    },
                )
            }

            val pObj = JSONObject().apply {
                put("highestUnlockedLevel", p.highestUnlockedLevel)
                put("levelRecords", recObj)
                put("totalScore", p.totalScore)
                put("coins", p.coins)
                put("hintsAvailable", p.hintsAvailable)
                put("totalArrowsCleared", p.totalArrowsCleared)
                put("perfectLevelsCount", p.perfectLevelsCount)
                put("animalsCompleted", JSONArray(p.animalsCompleted.toList()))
                put("dailyCompletedEpochDays", JSONArray(p.dailyCompletedEpochDays.toList()))
                put("randomSolvedCount", p.randomSolvedCount)
                put("fastestClearSeconds", p.fastestClearSeconds)
            }

            val s = bundle.settings
            val sObj = JSONObject().apply {
                put("soundEnabled", s.soundEnabled)
                put("musicEnabled", s.musicEnabled)
                put("vibrationEnabled", s.vibrationEnabled)
                put("boardThemeId", s.boardThemeId)
            }

            val root = JSONObject().apply {
                put("profile", pObj)
                put("settings", sObj)
            }
            file.writeText(root.toString())
        } catch (_: Throwable) {
            // Safe offline fallback
        }
    }

    fun computeAchievements(p: ArrowProgressProfile): List<ArrowAchievement> = listOf(
        ArrowAchievement("first_escape", "First Escape", "Complete your very first Arrow Puzzle level", "🎯", 1, p.completedCount),
        ArrowAchievement("ten_levels", "Rising Solver", "Complete 10 Arrow Puzzle levels", "⚡", 10, p.completedCount),
        ArrowAchievement("beginner_ninja", "Beginner Ninja", "Complete 50 levels (Tier 1 Mastery)", "🥋", 50, p.completedCount),
        ArrowAchievement("smart_player", "Smart Player", "Complete 150 Easy Mode levels", "🧠", 150, p.completedCount),
        ArrowAchievement("arrow_master", "Arrow Master", "Complete 350 levels across Easy & Moderate", "🏹", 350, p.completedCount),
        ArrowAchievement("ultimate_500", "Ultimate Champion", "Conquer all 500 Arrow Puzzle levels", "👑", 500, p.completedCount),
        ArrowAchievement("animal_scout", "Animal Scout", "Solve 5 different Animal Shape silhouettes", "🦋", 5, p.animalsCompleted.size),
        ArrowAchievement("wildlife_keeper", "Wildlife Master", "Solve all 30 unique Animal silhouettes", "🦁", 30, p.animalsCompleted.size),
        ArrowAchievement("flawless_flow", "Flawless Precision", "Earn 3 Stars with zero mistakes on 10 levels", "⭐", 10, p.perfectLevelsCount),
        ArrowAchievement("arrow_sweeper", "Arrow Sweeper", "Tap away 500 total arrows across puzzles", "🚀", 500, p.totalArrowsCleared),
        ArrowAchievement("daily_hero", "Daily Devotee", "Complete 3 Daily Special Puzzles", "📅", 3, p.dailyCompletedEpochDays.size),
        ArrowAchievement("endless_crafter", "Procedural Explorer", "Solve 5 Random Generated puzzles", "🎲", 5, p.randomSolvedCount),
    )
}
