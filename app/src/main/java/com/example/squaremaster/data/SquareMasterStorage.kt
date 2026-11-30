package com.example.squaremaster.data

import android.content.Context
import com.example.squaremaster.model.SquareMasterProfile
import com.example.squaremaster.model.SquareMasterSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class SquareMasterSaveData(
    val profile: SquareMasterProfile = SquareMasterProfile(),
    val settings: SquareMasterSettings = SquareMasterSettings(),
)

class SquareMasterStorage(context: Context) {

    private val saveFile = File(context.applicationContext.filesDir, SAVE_FILE_NAME)

    suspend fun load(): SquareMasterSaveData = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) return@withContext SquareMasterSaveData()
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

            val dailyDates = mutableSetOf<String>()
            pObj?.optJSONArray("completedDailyDates")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.optString(i, "")
                    if (d.isNotBlank()) dailyDates += d
                }
            }

            val profile = SquareMasterProfile(
                learnedNumbers = learned,
                favoriteNumbers = favorites,
                lastStudiedNumber = (pObj?.optInt("lastStudiedNumber", 1) ?: 1).coerceIn(1, 100),
                practiceBestScore = (pObj?.optInt("practiceBestScore", 0) ?: 0).coerceAtLeast(0),
                testBestScore = (pObj?.optInt("testBestScore", 0) ?: 0).coerceAtLeast(0),
                testBestAccuracy = (pObj?.optInt("testBestAccuracy", 0) ?: 0).coerceIn(0, 100),
                totalCorrect = (pObj?.optInt("totalCorrect", 0) ?: 0).coerceAtLeast(0),
                totalAttempted = (pObj?.optInt("totalAttempted", 0) ?: 0).coerceAtLeast(0),
                completedDailyDates = dailyDates,
                dailyStreak = (pObj?.optInt("dailyStreak", 0) ?: 0).coerceAtLeast(0),
            )

            val settings = SquareMasterSettings(
                soundEnabled = sObj?.optBoolean("soundEnabled", true) ?: true,
                isDarkMode = sObj?.optBoolean("isDarkMode", true) ?: true,
            )

            SquareMasterSaveData(profile = profile, settings = settings)
        }.getOrElse { SquareMasterSaveData() }
    }

    suspend fun save(data: SquareMasterSaveData) = withContext(Dispatchers.IO) {
        runCatching {
            val p = data.profile
            val profileJson = JSONObject()
                .put("learnedNumbers", JSONArray(p.learnedNumbers.sorted()))
                .put("favoriteNumbers", JSONArray(p.favoriteNumbers.sorted()))
                .put("lastStudiedNumber", p.lastStudiedNumber)
                .put("practiceBestScore", p.practiceBestScore)
                .put("testBestScore", p.testBestScore)
                .put("testBestAccuracy", p.testBestAccuracy)
                .put("totalCorrect", p.totalCorrect)
                .put("totalAttempted", p.totalAttempted)
                .put("completedDailyDates", JSONArray(p.completedDailyDates.sorted().takeLast(60)))
                .put("dailyStreak", p.dailyStreak)

            val settingsJson = JSONObject()
                .put("soundEnabled", data.settings.soundEnabled)
                .put("isDarkMode", data.settings.isDarkMode)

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
        const val SAVE_FILE_NAME = "square_master_save_v1.json"
    }
}
