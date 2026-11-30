package com.example.cubemaster.data

import android.content.Context
import com.example.cubemaster.model.CubeMasterProfile
import com.example.cubemaster.model.CubeMasterSettings
import com.example.cubemaster.model.CubeQuizHistoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class CubeMasterSaveData(
    val profile: CubeMasterProfile = CubeMasterProfile(),
    val settings: CubeMasterSettings = CubeMasterSettings(),
)

class CubeMasterStorage(context: Context) {

    private val saveFile = File(context.applicationContext.filesDir, SAVE_FILE_NAME)

    suspend fun load(): CubeMasterSaveData = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) return@withContext CubeMasterSaveData()
        runCatching {
            val root = JSONObject(saveFile.readText())
            val pObj = root.optJSONObject("profile")
            val sObj = root.optJSONObject("settings")

            val learned = mutableSetOf<Int>()
            pObj?.optJSONArray("learnedNumbers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val n = arr.optInt(i, -1)
                    if (n in 1..100) learned += n
                }
            }

            val favorites = mutableSetOf<Int>()
            pObj?.optJSONArray("favoriteNumbers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val n = arr.optInt(i, -1)
                    if (n in 1..100) favorites += n
                }
            }

            val completedTiers = mutableSetOf<Int>()
            pObj?.optJSONArray("completedTierIndices")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val t = arr.optInt(i, -1)
                    if (t in 0..4) completedTiers += t
                }
            }

            val dailyDates = mutableSetOf<String>()
            pObj?.optJSONArray("completedDailyQuizDates")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.optString(i, "")
                    if (d.isNotBlank()) dailyDates += d
                }
            }

            val history = mutableListOf<CubeQuizHistoryItem>()
            pObj?.optJSONArray("history")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val h = arr.optJSONObject(i) ?: continue
                    history += CubeQuizHistoryItem(
                        id = h.optLong("id", i.toLong()),
                        dateLabel = h.optString("dateLabel", ""),
                        title = h.optString("title", "Cube Quiz"),
                        score = h.optInt("score", 0),
                        correctCount = h.optInt("correctCount", 0),
                        totalQuestions = h.optInt("totalQuestions", 10),
                        accuracyPercent = h.optInt("accuracyPercent", 0),
                        timeTakenSec = h.optInt("timeTakenSec", 0),
                        xpEarned = h.optInt("xpEarned", 0),
                    )
                }
            }

            val profile = CubeMasterProfile(
                learnedNumbers = learned,
                favoriteNumbers = favorites,
                lastStudiedNumber = (pObj?.optInt("lastStudiedNumber", 1) ?: 1).coerceIn(1, 100),
                unlockedTierIndex = (pObj?.optInt("unlockedTierIndex", 0) ?: 0).coerceIn(0, 4),
                completedTierIndices = completedTiers,
                totalXp = (pObj?.optInt("totalXp", 0) ?: 0).coerceAtLeast(0),
                bestScore = (pObj?.optInt("bestScore", 0) ?: 0).coerceAtLeast(0),
                bestAccuracy = (pObj?.optInt("bestAccuracy", 0) ?: 0).coerceIn(0, 100),
                totalQuizzesCompleted = (pObj?.optInt("totalQuizzesCompleted", 0) ?: 0).coerceAtLeast(0),
                totalCorrect = (pObj?.optInt("totalCorrect", 0) ?: 0).coerceAtLeast(0),
                totalAttempted = (pObj?.optInt("totalAttempted", 0) ?: 0).coerceAtLeast(0),
                quizStreak = (pObj?.optInt("quizStreak", 0) ?: 0).coerceAtLeast(0),
                bestQuizStreak = (pObj?.optInt("bestQuizStreak", 0) ?: 0).coerceAtLeast(0),
                dailyLoginStreak = (pObj?.optInt("dailyLoginStreak", 0) ?: 0).coerceAtLeast(0),
                lastDailyLoginDate = pObj?.optString("lastDailyLoginDate", "") ?: "",
                completedDailyQuizDates = dailyDates,
                history = history,
            )

            val settings = CubeMasterSettings(
                soundEnabled = sObj?.optBoolean("soundEnabled", true) ?: true,
            )

            CubeMasterSaveData(profile = profile, settings = settings)
        }.getOrElse { CubeMasterSaveData() }
    }

    suspend fun save(data: CubeMasterSaveData) = withContext(Dispatchers.IO) {
        runCatching {
            val p = data.profile
            val historyArray = JSONArray()
            p.history.take(40).forEach { h ->
                historyArray.put(
                    JSONObject()
                        .put("id", h.id)
                        .put("dateLabel", h.dateLabel)
                        .put("title", h.title)
                        .put("score", h.score)
                        .put("correctCount", h.correctCount)
                        .put("totalQuestions", h.totalQuestions)
                        .put("accuracyPercent", h.accuracyPercent)
                        .put("timeTakenSec", h.timeTakenSec)
                        .put("xpEarned", h.xpEarned),
                )
            }

            val profileJson = JSONObject()
                .put("learnedNumbers", JSONArray(p.learnedNumbers.sorted()))
                .put("favoriteNumbers", JSONArray(p.favoriteNumbers.sorted()))
                .put("lastStudiedNumber", p.lastStudiedNumber)
                .put("unlockedTierIndex", p.unlockedTierIndex)
                .put("completedTierIndices", JSONArray(p.completedTierIndices.sorted()))
                .put("totalXp", p.totalXp)
                .put("bestScore", p.bestScore)
                .put("bestAccuracy", p.bestAccuracy)
                .put("totalQuizzesCompleted", p.totalQuizzesCompleted)
                .put("totalCorrect", p.totalCorrect)
                .put("totalAttempted", p.totalAttempted)
                .put("quizStreak", p.quizStreak)
                .put("bestQuizStreak", p.bestQuizStreak)
                .put("dailyLoginStreak", p.dailyLoginStreak)
                .put("lastDailyLoginDate", p.lastDailyLoginDate)
                .put("completedDailyQuizDates", JSONArray(p.completedDailyQuizDates.sorted().takeLast(60)))
                .put("history", historyArray)

            val settingsJson = JSONObject()
                .put("soundEnabled", data.settings.soundEnabled)

            val root = JSONObject()
                .put("version", 1)
                .put("profile", profileJson)
                .put("settings", settingsJson)

            val tmp = File(saveFile.parentFile, "$SAVE_FILE_NAME.tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(saveFile)) {
                saveFile.writeText(root.toString())
                tmp.delete()
            }
        }
    }

    companion object {
        const val SAVE_FILE_NAME = "cube_master_save_v1.json"
    }
}
