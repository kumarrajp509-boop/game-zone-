package com.example.brickblast.data

import android.content.Context
import com.example.brickblast.model.BrickAchievement
import com.example.brickblast.model.BrickArenaTheme
import com.example.brickblast.model.BrickBallSkin
import com.example.brickblast.model.BrickGameMode
import com.example.brickblast.model.BrickLevelRecord
import com.example.brickblast.model.BrickPowerUp
import com.example.brickblast.model.BrickProfile
import com.example.brickblast.model.BrickRunEntry
import com.example.brickblast.model.BrickSettings
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Offline JSON persistence for Brick Blast player progress, 500-level records, skins, themes,
 * boosters, high scores, and settings.
 */
class BrickLocalStorage(context: Context) {

    private val saveFile = File(context.filesDir, "brick_blast_progress_v1.json")

    fun load(): Pair<BrickProfile, BrickSettings> {
        if (!saveFile.exists()) return BrickProfile() to BrickSettings()
        return try {
            val root = JSONObject(saveFile.readText())
            val pObj = root.optJSONObject("profile") ?: JSONObject()
            val sObj = root.optJSONObject("settings") ?: JSONObject()

            val recordsMap = mutableMapOf<Int, BrickLevelRecord>()
            val recObj = pObj.optJSONObject("levelRecords")
            if (recObj != null) {
                val keys = recObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val lvl = key.toIntOrNull() ?: continue
                    val entry = recObj.optJSONObject(key) ?: continue
                    recordsMap[lvl] = BrickLevelRecord(
                        stars = entry.optInt("stars", 1).coerceIn(1, 3),
                        bestScore = entry.optInt("bestScore", 0),
                    )
                }
            }

            val unlockedSkins = mutableSetOf(BrickBallSkin.NEON_PLASMA.id)
            pObj.optJSONArray("unlockedSkins")?.let { arr ->
                for (i in 0 until arr.length()) unlockedSkins.add(arr.optString(i))
            }

            val unlockedThemes = mutableSetOf(BrickArenaTheme.SPACE_INDIGO.id)
            pObj.optJSONArray("unlockedThemes")?.let { arr ->
                for (i in 0 until arr.length()) unlockedThemes.add(arr.optString(i))
            }

            val invMap = BrickProfile().powerUpInventory.toMutableMap()
            pObj.optJSONObject("powerUps")?.let { puObj ->
                for (pu in BrickPowerUp.entries) {
                    if (puObj.has(pu.name)) {
                        invMap[pu] = puObj.optInt(pu.name, 0).coerceAtLeast(0)
                    }
                }
            }

            val runs = mutableListOf<BrickRunEntry>()
            pObj.optJSONArray("highScores")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val r = arr.optJSONObject(i) ?: continue
                    val mode = BrickGameMode.entries.firstOrNull { it.name == r.optString("mode") }
                        ?: BrickGameMode.LEVEL
                    runs.add(
                        BrickRunEntry(
                            label = r.optString("label", mode.title),
                            mode = mode,
                            score = r.optInt("score", 0),
                            bricksDestroyed = r.optInt("bricks", 0),
                        ),
                    )
                }
            }

            val profile = BrickProfile(
                highestUnlockedLevel = pObj.optInt("highestUnlockedLevel", 1).coerceIn(1, 500),
                levelRecords = recordsMap,
                bestScore = pObj.optInt("bestScore", 0),
                coins = pObj.optInt("coins", 300),
                totalBricksDestroyed = pObj.optInt("totalBricksDestroyed", 0),
                bossesDefeated = pObj.optInt("bossesDefeated", 0),
                dailyStreak = pObj.optInt("dailyStreak", 0),
                lastDailyClaimEpochDay = pObj.optLong("lastDailyClaimEpochDay", -1L),
                dailyChallengesWon = pObj.optInt("dailyChallengesWon", 0),
                unlockedSkinIds = unlockedSkins,
                unlockedThemeIds = unlockedThemes,
                powerUpInventory = invMap,
                highScores = runs.sortedByDescending { it.score }.take(20),
            )

            val settings = BrickSettings(
                soundEnabled = sObj.optBoolean("soundEnabled", true),
                vibrationEnabled = sObj.optBoolean("vibrationEnabled", true),
                selectedBallSkinId = sObj.optString("selectedBallSkinId", BrickBallSkin.NEON_PLASMA.id),
                selectedThemeId = sObj.optString("selectedThemeId", BrickArenaTheme.SPACE_INDIGO.id),
            )
            profile to settings
        } catch (_: Throwable) {
            BrickProfile() to BrickSettings()
        }
    }

    fun save(profile: BrickProfile, settings: BrickSettings) {
        try {
            val recObj = JSONObject()
            for ((lvl, rec) in profile.levelRecords) {
                recObj.put(
                    lvl.toString(),
                    JSONObject().put("stars", rec.stars).put("bestScore", rec.bestScore),
                )
            }

            val skinsArr = JSONArray().apply { profile.unlockedSkinIds.forEach { put(it) } }
            val themesArr = JSONArray().apply { profile.unlockedThemeIds.forEach { put(it) } }
            val puObj = JSONObject().apply {
                profile.powerUpInventory.forEach { (pu, qty) -> put(pu.name, qty) }
            }
            val runsArr = JSONArray().apply {
                profile.highScores.take(20).forEach { run ->
                    put(
                        JSONObject()
                            .put("label", run.label)
                            .put("mode", run.mode.name)
                            .put("score", run.score)
                            .put("bricks", run.bricksDestroyed),
                    )
                }
            }

            val pObj = JSONObject()
                .put("highestUnlockedLevel", profile.highestUnlockedLevel)
                .put("levelRecords", recObj)
                .put("bestScore", profile.bestScore)
                .put("coins", profile.coins)
                .put("totalBricksDestroyed", profile.totalBricksDestroyed)
                .put("bossesDefeated", profile.bossesDefeated)
                .put("dailyStreak", profile.dailyStreak)
                .put("lastDailyClaimEpochDay", profile.lastDailyClaimEpochDay)
                .put("dailyChallengesWon", profile.dailyChallengesWon)
                .put("unlockedSkins", skinsArr)
                .put("unlockedThemes", themesArr)
                .put("powerUps", puObj)
                .put("highScores", runsArr)

            val sObj = JSONObject()
                .put("soundEnabled", settings.soundEnabled)
                .put("vibrationEnabled", settings.vibrationEnabled)
                .put("selectedBallSkinId", settings.selectedBallSkinId)
                .put("selectedThemeId", settings.selectedThemeId)

            val root = JSONObject().put("profile", pObj).put("settings", sObj)
            saveFile.writeText(root.toString())
        } catch (_: Throwable) {
            // Safe ignore on storage error
        }
    }

    companion object {
        fun computeAchievements(profile: BrickProfile): List<BrickAchievement> = listOf(
            BrickAchievement("first_clear", "First Shatter", "Complete your first Brick Blast level", "🎯", 1, profile.completedLevelsCount),
            BrickAchievement("easy_50", "Beginner Crusher", "Clear 25 levels in Level Mode", "⚡", 25, profile.completedLevelsCount),
            BrickAchievement("easy_150", "Easy Champion", "Unlock Moderate Mode (Level 151)", "🌟", 151, profile.highestUnlockedLevel),
            BrickAchievement("mod_350", "Fortress Master", "Unlock Hard Mode (Level 351)", "💎", 351, profile.highestUnlockedLevel),
            BrickAchievement("brick_500", "Demolitionist", "Destroy 500 bricks total", "💥", 500, profile.totalBricksDestroyed),
            BrickAchievement("brick_5000", "Neon Annihilator", "Destroy 5,000 bricks total", "🔥", 5000, profile.totalBricksDestroyed),
            BrickAchievement("boss_slayer", "Boss Slayer", "Defeat 1 armored Boss Core", "👑", 1, profile.bossesDefeated),
            BrickAchievement("boss_legend", "Boss Legend", "Defeat 10 armored Boss Cores", "⚔️", 10, profile.bossesDefeated),
            BrickAchievement("star_50", "Star Collector", "Earn 50 Stars across levels", "⭐", 50, profile.totalStars),
            BrickAchievement("daily_win", "Daily Striker", "Win 3 Daily Challenges", "📅", 3, profile.dailyChallengesWon),
            BrickAchievement("skin_collector", "Plasma Stylist", "Unlock 3 custom Ball Skins", "🟣", 3, profile.unlockedSkinIds.size),
            BrickAchievement("score_25k", "Arcade Legend", "Reach a Best Score of 25,000", "🏆", 25_000, profile.bestScore),
        )
    }
}
