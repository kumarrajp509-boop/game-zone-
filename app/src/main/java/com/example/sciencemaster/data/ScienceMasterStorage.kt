package com.example.sciencemaster.data

import android.content.Context
import com.example.sciencemaster.model.ScienceMasterProfile
import com.example.sciencemaster.model.ScienceMasterSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ScienceMasterSaveData(
    val profile: ScienceMasterProfile = ScienceMasterProfile(),
    val settings: ScienceMasterSettings = ScienceMasterSettings(),
)

class ScienceMasterStorage(context: Context) {

    private val saveFile = File(context.applicationContext.filesDir, SAVE_FILE_NAME)

    suspend fun load(): ScienceMasterSaveData = withContext(Dispatchers.IO) {
        if (!saveFile.exists()) return@withContext ScienceMasterSaveData()
        runCatching {
            val root = JSONObject(saveFile.readText())
            val pObj = root.optJSONObject("profile")
            val sObj = root.optJSONObject("settings")

            val completedLevels = mutableSetOf<Int>()
            pObj?.optJSONArray("completedLevels")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val lvl = arr.optInt(i, -1)
                    if (lvl in 1..ScienceQuestionRepository.TOTAL_LEVELS) completedLevels += lvl
                }
            }

            val bestScores = mutableMapOf<Int, Int>()
            pObj?.optJSONObject("levelBestScores")?.let { scoresObj ->
                val keys = scoresObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lvl = k.toIntOrNull()
                    if (lvl != null && lvl in 1..ScienceQuestionRepository.TOTAL_LEVELS) {
                        bestScores[lvl] = scoresObj.optInt(k, 0).coerceAtLeast(0)
                    }
                }
            }

            val dailyDates = mutableSetOf<String>()
            pObj?.optJSONArray("completedDailyDates")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.optString(i, "")
                    if (d.isNotBlank()) dailyDates += d
                }
            }

            val badges = mutableSetOf<String>()
            pObj?.optJSONArray("unlockedAchievementIds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i, "")
                    if (id.isNotBlank()) badges += id
                }
            }

            val profile = ScienceMasterProfile(
                unlockedLevel = (pObj?.optInt("unlockedLevel", 1) ?: 1)
                    .coerceIn(1, ScienceQuestionRepository.TOTAL_LEVELS),
                completedLevels = completedLevels,
                levelBestScores = bestScores,
                totalScore = (pObj?.optInt("totalScore", 0) ?: 0).coerceAtLeast(0),
                totalCorrect = (pObj?.optInt("totalCorrect", 0) ?: 0).coerceAtLeast(0),
                totalWrong = (pObj?.optInt("totalWrong", 0) ?: 0).coerceAtLeast(0),
                totalTimedOut = (pObj?.optInt("totalTimedOut", 0) ?: 0).coerceAtLeast(0),
                physicsCorrect = (pObj?.optInt("physicsCorrect", 0) ?: 0).coerceAtLeast(0),
                chemistryCorrect = (pObj?.optInt("chemistryCorrect", 0) ?: 0).coerceAtLeast(0),
                biologyCorrect = (pObj?.optInt("biologyCorrect", 0) ?: 0).coerceAtLeast(0),
                bestStreak = (pObj?.optInt("bestStreak", 0) ?: 0).coerceAtLeast(0),
                bestEndlessScore = (pObj?.optInt("bestEndlessScore", 0) ?: 0).coerceAtLeast(0),
                completedDailyDates = dailyDates,
                dailyStreak = (pObj?.optInt("dailyStreak", 0) ?: 0).coerceAtLeast(0),
                unlockedAchievementIds = badges,
            )

            val settings = ScienceMasterSettings(
                soundEnabled = sObj?.optBoolean("soundEnabled", true) ?: true,
                vibrationEnabled = sObj?.optBoolean("vibrationEnabled", true) ?: true,
                autoAdvanceAfterSolution = sObj?.optBoolean("autoAdvanceAfterSolution", true) ?: true,
                autoAdvanceDelaySec = (sObj?.optInt("autoAdvanceDelaySec", 4) ?: 4).coerceIn(2, 8),
            )
            ScienceMasterSaveData(profile = profile, settings = settings)
        }.getOrElse { ScienceMasterSaveData() }
    }

    suspend fun save(data: ScienceMasterSaveData) = withContext(Dispatchers.IO) {
        runCatching {
            val p = data.profile
            val completedArr = JSONArray().apply {
                p.completedLevels.sorted().forEach { put(it) }
            }
            val bestObj = JSONObject().apply {
                p.levelBestScores.forEach { (lvl, score) -> put(lvl.toString(), score) }
            }
            val dailyArr = JSONArray().apply {
                p.completedDailyDates.sorted().takeLast(60).forEach { put(it) }
            }
            val badgesArr = JSONArray().apply {
                p.unlockedAchievementIds.sorted().forEach { put(it) }
            }

            val profileJson = JSONObject()
                .put("unlockedLevel", p.unlockedLevel)
                .put("completedLevels", completedArr)
                .put("levelBestScores", bestObj)
                .put("totalScore", p.totalScore)
                .put("totalCorrect", p.totalCorrect)
                .put("totalWrong", p.totalWrong)
                .put("totalTimedOut", p.totalTimedOut)
                .put("physicsCorrect", p.physicsCorrect)
                .put("chemistryCorrect", p.chemistryCorrect)
                .put("biologyCorrect", p.biologyCorrect)
                .put("bestStreak", p.bestStreak)
                .put("bestEndlessScore", p.bestEndlessScore)
                .put("completedDailyDates", dailyArr)
                .put("dailyStreak", p.dailyStreak)
                .put("unlockedAchievementIds", badgesArr)

            val s = data.settings
            val settingsJson = JSONObject()
                .put("soundEnabled", s.soundEnabled)
                .put("vibrationEnabled", s.vibrationEnabled)
                .put("autoAdvanceAfterSolution", s.autoAdvanceAfterSolution)
                .put("autoAdvanceDelaySec", s.autoAdvanceDelaySec)

            val root = JSONObject()
                .put("version", 1)
                .put("profile", profileJson)
                .put("settings", settingsJson)

            val tempFile = File(saveFile.parentFile, "$SAVE_FILE_NAME.tmp")
            tempFile.writeText(root.toString())
            if (!tempFile.renameTo(saveFile)) {
                saveFile.writeText(root.toString())
                tempFile.delete()
            }
        }
    }

    companion object {
        const val SAVE_FILE_NAME = "science_master_save_v1.json"
    }
}
