package com.example.ludo.data

import android.content.Context
import com.example.ludo.model.AchievementItem
import com.example.ludo.model.AudioGraphicsSettings
import com.example.ludo.model.BoardTheme
import com.example.ludo.model.DailyRewardState
import com.example.ludo.model.DiceSkin
import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoDifficulty
import com.example.ludo.model.LudoGameState
import com.example.ludo.model.LudoMatchStats
import com.example.ludo.model.LudoPlayerSeat
import com.example.ludo.model.LudoToken
import com.example.ludo.model.MatchHistoryRecord
import com.example.ludo.model.PlayerProfile
import com.example.ludo.model.PlayerType
import com.example.ludo.model.TokenSkin
import com.example.ludo.model.TurnPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class PersistedLudoBundle(
    val profile: PlayerProfile = PlayerProfile(),
    val dailyReward: DailyRewardState = DailyRewardState(),
    val matchHistory: List<MatchHistoryRecord> = emptyList(),
    val settings: AudioGraphicsSettings = AudioGraphicsSettings(),
    val savedMatch: LudoGameState? = null,
)

/**
 * Pure local offline storage backed by JSON in app-private filesDir.
 * Guarantees Offline Mode, Saved Matches, Profiles, Rewards, Stats & Settings work with zero internet.
 */
class LudoLocalStorage(private val context: Context) {

    private val dataFile: File get() = File(context.filesDir, "game_ka_khajana_ludo_v1.json")

    suspend fun load(): PersistedLudoBundle = withContext(Dispatchers.IO) {
        if (!dataFile.exists()) return@withContext PersistedLudoBundle()
        try {
            val root = JSONObject(dataFile.readText())
            PersistedLudoBundle(
                profile = root.optJSONObject("profile")?.let(::parseProfile) ?: PlayerProfile(),
                dailyReward = root.optJSONObject("dailyReward")?.let(::parseDailyReward) ?: DailyRewardState(),
                matchHistory = root.optJSONArray("matchHistory")?.let(::parseHistory) ?: emptyList(),
                settings = root.optJSONObject("settings")?.let(::parseSettings) ?: AudioGraphicsSettings(),
                savedMatch = root.optJSONObject("savedMatch")?.let(::parseSavedMatch),
            )
        } catch (_: Throwable) {
            PersistedLudoBundle()
        }
    }

    suspend fun save(bundle: PersistedLudoBundle) = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject().apply {
                put("profile", serializeProfile(bundle.profile))
                put("dailyReward", serializeDailyReward(bundle.dailyReward))
                put("matchHistory", serializeHistory(bundle.matchHistory.take(30)))
                put("settings", serializeSettings(bundle.settings))
                if (bundle.savedMatch != null && bundle.savedMatch.phase != TurnPhase.GAME_OVER) {
                    put("savedMatch", serializeSavedMatch(bundle.savedMatch))
                }
            }
            dataFile.writeText(root.toString())
        } catch (_: Throwable) {
            // Avoid crashing on storage I/O constraints
        }
    }

    fun computeAchievements(profile: PlayerProfile, history: List<MatchHistoryRecord>): List<AchievementItem> {
        return listOf(
            AchievementItem(
                id = "first_match",
                title = "Board Debut",
                description = "Complete your first Classic Ludo match",
                target = 1,
                progress = profile.totalMatches,
                rewardCoins = 100,
            ),
            AchievementItem(
                id = "first_victory",
                title = "Royal Victor",
                description = "Win a Classic Ludo match",
                target = 1,
                progress = profile.totalWins,
                rewardCoins = 150,
            ),
            AchievementItem(
                id = "hunter_5",
                title = "Token Hunter",
                description = "Capture 5 opponent tokens across matches",
                target = 5,
                progress = profile.totalCaptures,
                rewardCoins = 200,
            ),
            AchievementItem(
                id = "lucky_sixes",
                title = "Sixes Master",
                description = "Roll 15 sixes across your games",
                target = 15,
                progress = profile.totalSixes,
                rewardCoins = 200,
            ),
            AchievementItem(
                id = "expert_conqueror",
                title = "Grandmaster",
                description = "Defeat Expert AI in a match",
                target = 1,
                progress = profile.expertWins,
                rewardCoins = 400,
            ),
            AchievementItem(
                id = "veteran_5",
                title = "Khajana Champion",
                description = "Win 5 total matches",
                target = 5,
                progress = profile.totalWins,
                rewardCoins = 500,
            ),
            AchievementItem(
                id = "fast_win",
                title = "Blitz Finisher",
                description = "Win a match in under 55 turns",
                target = 1,
                progress = if (history.any { it.humanWon && it.totalTurns in 1..55 }) 1 else 0,
                rewardCoins = 300,
            ),
        )
    }

    private fun serializeProfile(p: PlayerProfile) = JSONObject().apply {
        put("playerName", p.playerName)
        put("avatarIndex", p.avatarIndex)
        put("xp", p.xp)
        put("coins", p.coins)
        put("totalMatches", p.totalMatches)
        put("totalWins", p.totalWins)
        put("totalCaptures", p.totalCaptures)
        put("totalSixes", p.totalSixes)
        put("expertWins", p.expertWins)
        put("boardTheme", p.boardTheme.name)
        put("diceSkin", p.diceSkin.name)
        put("tokenSkin", p.tokenSkin.name)
    }

    private fun parseProfile(o: JSONObject) = PlayerProfile(
        playerName = o.optString("playerName", "Champion").ifBlank { "Champion" },
        avatarIndex = o.optInt("avatarIndex", 0),
        xp = o.optInt("xp", 0),
        coins = o.optInt("coins", 250),
        totalMatches = o.optInt("totalMatches", 0),
        totalWins = o.optInt("totalWins", 0),
        totalCaptures = o.optInt("totalCaptures", 0),
        totalSixes = o.optInt("totalSixes", 0),
        expertWins = o.optInt("expertWins", 0),
        boardTheme = enumValueOrDefault(o.optString("boardTheme"), BoardTheme.ROYAL_CLASSIC),
        diceSkin = enumValueOrDefault(o.optString("diceSkin"), DiceSkin.IVORY_CLASSIC),
        tokenSkin = enumValueOrDefault(o.optString("tokenSkin"), TokenSkin.ROYAL_PAWN),
    )

    private fun serializeDailyReward(d: DailyRewardState) = JSONObject().apply {
        put("streakDay", d.streakDay)
        put("lastClaimEpochDay", d.lastClaimEpochDay)
    }

    private fun parseDailyReward(o: JSONObject) = DailyRewardState(
        streakDay = o.optInt("streakDay", 0).coerceIn(0, 6),
        lastClaimEpochDay = o.optLong("lastClaimEpochDay", -1L),
    )

    private fun serializeHistory(list: List<MatchHistoryRecord>) = JSONArray().apply {
        list.forEach { rec ->
            put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("timestampMillis", rec.timestampMillis)
                    put("winnerName", rec.winnerName)
                    put("winnerColor", rec.winnerColor.name)
                    put("playerCount", rec.playerCount)
                    put("difficulty", rec.difficulty.name)
                    put("humanWon", rec.humanWon)
                    put("totalTurns", rec.totalTurns)
                    put("totalCaptures", rec.totalCaptures)
                },
            )
        }
    }

    private fun parseHistory(arr: JSONArray): List<MatchHistoryRecord> {
        val result = mutableListOf<MatchHistoryRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            result.add(
                MatchHistoryRecord(
                    id = o.optString("id", "$i"),
                    timestampMillis = o.optLong("timestampMillis", 0L),
                    winnerName = o.optString("winnerName", "Player"),
                    winnerColor = enumValueOrDefault(o.optString("winnerColor"), LudoColor.RED),
                    playerCount = o.optInt("playerCount", 4),
                    difficulty = enumValueOrDefault(o.optString("difficulty"), LudoDifficulty.MEDIUM),
                    humanWon = o.optBoolean("humanWon", false),
                    totalTurns = o.optInt("totalTurns", 0),
                    totalCaptures = o.optInt("totalCaptures", 0),
                ),
            )
        }
        return result
    }

    private fun serializeSettings(s: AudioGraphicsSettings) = JSONObject().apply {
        put("sfxVolume", s.sfxVolume.toDouble())
        put("musicVolume", s.musicVolume.toDouble())
        put("isMuted", s.isMuted)
        put("highGraphics3D", s.highGraphics3D)
    }

    private fun parseSettings(o: JSONObject) = AudioGraphicsSettings(
        sfxVolume = o.optDouble("sfxVolume", 0.85).toFloat().coerceIn(0f, 1f),
        musicVolume = o.optDouble("musicVolume", 0.35).toFloat().coerceIn(0f, 1f),
        isMuted = o.optBoolean("isMuted", false),
        highGraphics3D = o.optBoolean("highGraphics3D", true),
    )

    private fun serializeSavedMatch(g: LudoGameState) = JSONObject().apply {
        put("currentTurnColor", g.currentTurnColor.name)
        put("diceValue", g.diceValue)
        put("consecutiveSixes", g.consecutiveSixes)
        put("difficulty", g.difficulty.name)
        put("totalTurns", g.stats.totalTurns)
        put("startedAtMillis", g.stats.startedAtMillis)
        put("seats", JSONArray().apply {
            g.seats.forEach { seat ->
                put(
                    JSONObject().apply {
                        put("color", seat.color.name)
                        put("name", seat.name)
                        put("type", seat.type.name)
                        put("avatarIndex", seat.avatarIndex)
                        put("isActive", seat.isActive)
                    },
                )
            }
        })
        put("tokens", JSONArray().apply {
            g.tokens.forEach { t ->
                put(
                    JSONObject().apply {
                        put("color", t.color.name)
                        put("tokenIndex", t.tokenIndex)
                        put("progress", t.progress)
                    },
                )
            }
        })
        put("rankings", JSONArray().apply { g.rankings.forEach { put(it.name) } })
    }

    private fun parseSavedMatch(o: JSONObject): LudoGameState? {
        val seatsArr = o.optJSONArray("seats") ?: return null
        val tokensArr = o.optJSONArray("tokens") ?: return null
        if (seatsArr.length() == 0 || tokensArr.length() == 0) return null

        val seats = buildList {
            for (i in 0 until seatsArr.length()) {
                val s = seatsArr.optJSONObject(i) ?: continue
                add(
                    LudoPlayerSeat(
                        color = enumValueOrDefault(s.optString("color"), LudoColor.RED),
                        name = s.optString("name", "Player"),
                        type = enumValueOrDefault(s.optString("type"), PlayerType.HUMAN),
                        avatarIndex = s.optInt("avatarIndex", 0),
                        isActive = s.optBoolean("isActive", true),
                    ),
                )
            }
        }
        val tokens = buildList {
            for (i in 0 until tokensArr.length()) {
                val t = tokensArr.optJSONObject(i) ?: continue
                add(
                    LudoToken(
                        color = enumValueOrDefault(t.optString("color"), LudoColor.RED),
                        tokenIndex = t.optInt("tokenIndex", 0),
                        progress = t.optInt("progress", -1),
                    ),
                )
            }
        }
        val rankingsArr = o.optJSONArray("rankings")
        val rankings = buildList {
            if (rankingsArr != null) {
                for (i in 0 until rankingsArr.length()) {
                    add(enumValueOrDefault(rankingsArr.optString(i), LudoColor.RED))
                }
            }
        }
        val turnColor = enumValueOrDefault(o.optString("currentTurnColor"), LudoColor.RED)
        val turnName = seats.firstOrNull { it.color == turnColor }?.name ?: turnColor.displayName

        return LudoGameState(
            seats = seats,
            tokens = tokens,
            currentTurnColor = turnColor,
            phase = TurnPhase.WAITING_FOR_ROLL,
            diceValue = o.optInt("diceValue", 6).coerceIn(1, 6),
            consecutiveSixes = o.optInt("consecutiveSixes", 0),
            validTokenIds = emptySet(),
            difficulty = enumValueOrDefault(o.optString("difficulty"), LudoDifficulty.MEDIUM),
            rankings = rankings,
            statusBanner = "Resumed — $turnName's turn!",
            stats = LudoMatchStats(
                totalTurns = o.optInt("totalTurns", 0),
                startedAtMillis = o.optLong("startedAtMillis", System.currentTimeMillis()),
            ),
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String, fallback: T): T {
        return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
    }
}
