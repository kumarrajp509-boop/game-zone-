package com.example.puzzle2048.data

import android.content.Context
import com.example.puzzle2048.engine.DailyChallenge2048Catalog
import com.example.puzzle2048.engine.Puzzle2048LevelCatalog
import com.example.puzzle2048.model.ActiveGame2048
import com.example.puzzle2048.model.BoardSnapshot2048
import com.example.puzzle2048.model.GameMode2048
import com.example.puzzle2048.model.Puzzle2048Settings
import com.example.puzzle2048.model.Puzzle2048Stats
import com.example.puzzle2048.model.Tile2048
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Puzzle2048PersistedData(
    val settings: Puzzle2048Settings,
    val stats: Puzzle2048Stats,
    val savedGame: ActiveGame2048?,
)

/**
 * Atomic local JSON persistence for 2048 Puzzle Master.
 * Writes to a temporary file first and renames to guarantee game progress,
 * best scores, unlocked levels, achievements, and settings are never lost.
 */
class Puzzle2048Storage(context: Context) {

    private val file = File(context.filesDir, FILE_NAME)
    private val tempFile = File(context.filesDir, "$FILE_NAME.tmp")

    fun load(): Puzzle2048PersistedData {
        if (!file.exists()) {
            return Puzzle2048PersistedData(
                settings = Puzzle2048Settings(),
                stats = Puzzle2048Stats(),
                savedGame = null,
            )
        }
        return runCatching {
            val root = JSONObject(file.readText())
            val settings = parseSettings(root.optJSONObject("settings"))
            val stats = parseStats(root.optJSONObject("stats"))
            val savedGame = root.optJSONObject("savedGame")?.let { parseGame(it, stats) }
            Puzzle2048PersistedData(
                settings = settings,
                stats = stats,
                savedGame = savedGame,
            )
        }.getOrElse {
            Puzzle2048PersistedData(
                settings = Puzzle2048Settings(),
                stats = Puzzle2048Stats(),
                savedGame = null,
            )
        }
    }

    @Synchronized
    fun save(
        settings: Puzzle2048Settings,
        stats: Puzzle2048Stats,
        activeGame: ActiveGame2048?,
    ) {
        runCatching {
            val root = JSONObject()
                .put("version", 1)
                .put("settings", serializeSettings(settings))
                .put("stats", serializeStats(stats))
            if (activeGame != null && activeGame.tiles.isNotEmpty()) {
                root.put("savedGame", serializeGame(activeGame))
            }
            tempFile.writeText(root.toString())
            if (!tempFile.renameTo(file)) {
                file.writeText(root.toString())
                tempFile.delete()
            }
        }
    }

    private fun serializeSettings(s: Puzzle2048Settings): JSONObject = JSONObject()
        .put("isDarkMode", s.isDarkMode)
        .put("soundEnabled", s.soundEnabled)
        .put("musicEnabled", s.musicEnabled)
        .put("vibrationEnabled", s.vibrationEnabled)

    private fun parseSettings(obj: JSONObject?): Puzzle2048Settings {
        if (obj == null) return Puzzle2048Settings()
        return Puzzle2048Settings(
            isDarkMode = obj.optBoolean("isDarkMode", true),
            soundEnabled = obj.optBoolean("soundEnabled", true),
            musicEnabled = obj.optBoolean("musicEnabled", false),
            vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
        )
    }

    private fun serializeStats(s: Puzzle2048Stats): JSONObject {
        val modeScores = JSONObject()
        s.bestScoresByMode.forEach { (mode, score) -> modeScores.put(mode.name, score) }

        val completedLevelsArr = JSONArray()
        s.completedLevels.sorted().forEach { completedLevelsArr.put(it) }

        val levelBestObj = JSONObject()
        s.levelBestScores.forEach { (lvl, score) -> levelBestObj.put(lvl.toString(), score) }

        val dailyArr = JSONArray()
        s.completedDailyDates.forEach { dailyArr.put(it) }

        val achArr = JSONArray()
        s.unlockedAchievementIds.forEach { achArr.put(it) }

        return JSONObject()
            .put("bestScoresByMode", modeScores)
            .put("overallBestScore", s.overallBestScore)
            .put("highestTileEver", s.highestTileEver)
            .put("totalGamesPlayed", s.totalGamesPlayed)
            .put("totalWins2048", s.totalWins2048)
            .put("totalMoves", s.totalMoves)
            .put("totalMerges", s.totalMerges)
            .put("highestUnlockedLevel", s.highestUnlockedLevel)
            .put("completedLevels", completedLevelsArr)
            .put("levelBestScores", levelBestObj)
            .put("completedDailyDates", dailyArr)
            .put("dailyStreak", s.dailyStreak)
            .put("unlockedAchievementIds", achArr)
    }

    private fun parseStats(obj: JSONObject?): Puzzle2048Stats {
        if (obj == null) return Puzzle2048Stats()
        val bestByMode = mutableMapOf<GameMode2048, Int>()
        obj.optJSONObject("bestScoresByMode")?.let { mObj ->
            for (mode in GameMode2048.entries) {
                if (mObj.has(mode.name)) {
                    bestByMode[mode] = mObj.optInt(mode.name, 0)
                }
            }
        }
        val completedLevels = mutableSetOf<Int>()
        obj.optJSONArray("completedLevels")?.let { arr ->
            for (i in 0 until arr.length()) completedLevels.add(arr.optInt(i))
        }
        val levelBest = mutableMapOf<Int, Int>()
        obj.optJSONObject("levelBestScores")?.let { lObj ->
            val keys = lObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                k.toIntOrNull()?.let { lvl -> levelBest[lvl] = lObj.optInt(k, 0) }
            }
        }
        val dailyDates = mutableSetOf<String>()
        obj.optJSONArray("completedDailyDates")?.let { arr ->
            for (i in 0 until arr.length()) {
                val str = arr.optString(i)
                if (str.isNotBlank()) dailyDates.add(str)
            }
        }
        val achIds = mutableSetOf<String>()
        obj.optJSONArray("unlockedAchievementIds")?.let { arr ->
            for (i in 0 until arr.length()) {
                val str = arr.optString(i)
                if (str.isNotBlank()) achIds.add(str)
            }
        }
        return Puzzle2048Stats(
            bestScoresByMode = bestByMode,
            overallBestScore = obj.optInt("overallBestScore", 0),
            highestTileEver = obj.optInt("highestTileEver", 0),
            totalGamesPlayed = obj.optInt("totalGamesPlayed", 0),
            totalWins2048 = obj.optInt("totalWins2048", 0),
            totalMoves = obj.optInt("totalMoves", 0),
            totalMerges = obj.optInt("totalMerges", 0),
            highestUnlockedLevel = obj.optInt("highestUnlockedLevel", 1).coerceIn(1, 100),
            completedLevels = completedLevels,
            levelBestScores = levelBest,
            completedDailyDates = dailyDates,
            dailyStreak = obj.optInt("dailyStreak", 0),
            unlockedAchievementIds = achIds,
        )
    }

    private fun serializeGame(g: ActiveGame2048): JSONObject {
        val tilesArr = serializeTileList(g.tiles)
        val undoArr = JSONArray()
        g.undoStack.takeLast(ActiveGame2048.MAX_FREE_UNDOS).forEach { snap ->
            val snapObj = JSONObject()
                .put("score", snap.score)
                .put("moves", snap.moves)
                .put("tiles", serializeTileList(snap.tiles))
            if (snap.timeLeftSeconds != null) {
                snapObj.put("timeLeftSeconds", snap.timeLeftSeconds)
            }
            undoArr.put(snapObj)
        }
        val obj = JSONObject()
            .put("mode", g.mode.name)
            .put("gridSize", g.gridSize)
            .put("tiles", tilesArr)
            .put("score", g.score)
            .put("moves", g.moves)
            .put("undosLeft", g.undosLeft)
            .put("undoStack", undoArr)
            .put("hasWon2048", g.hasWon2048)
            .put("continuedAfterWin", g.continuedAfterWin)
            .put("isObjectiveCompleted", g.isObjectiveCompleted)
            .put("isGameOver", g.isGameOver)
            .put("gameOverReason", g.gameOverReason)
            .put("highestTileOnBoard", g.highestTileOnBoard)
            .put("nextTileId", g.nextTileId)
        if (g.levelDef != null) obj.put("levelNumber", g.levelDef.levelNumber)
        if (g.dailySpec != null) obj.put("dailyDateKey", g.dailySpec.dateKey)
        if (g.timeLeftSeconds != null) obj.put("timeLeftSeconds", g.timeLeftSeconds)
        return obj
    }

    private fun parseGame(obj: JSONObject, stats: Puzzle2048Stats): ActiveGame2048? {
        val modeName = obj.optString("mode", GameMode2048.CLASSIC.name)
        val mode = GameMode2048.entries.firstOrNull { it.name == modeName } ?: GameMode2048.CLASSIC
        val gridSize = obj.optInt("gridSize", mode.defaultGridSize).coerceIn(3, 5)
        val tiles = parseTileList(obj.optJSONArray("tiles"))
        if (tiles.isEmpty()) return null

        val levelDef = if (mode == GameMode2048.CHALLENGE && obj.has("levelNumber")) {
            Puzzle2048LevelCatalog.getLevel(obj.optInt("levelNumber", 1))
        } else {
            null
        }
        val dailySpec = if (mode == GameMode2048.DAILY) {
            DailyChallenge2048Catalog.todaySpec()
        } else {
            null
        }

        val undoStack = mutableListOf<BoardSnapshot2048>()
        obj.optJSONArray("undoStack")?.let { arr ->
            for (i in 0 until arr.length()) {
                val sObj = arr.optJSONObject(i) ?: continue
                val snapTiles = parseTileList(sObj.optJSONArray("tiles"))
                if (snapTiles.isNotEmpty()) {
                    undoStack.add(
                        BoardSnapshot2048(
                            tiles = snapTiles,
                            score = sObj.optInt("score", 0),
                            moves = sObj.optInt("moves", 0),
                            timeLeftSeconds = if (sObj.has("timeLeftSeconds")) sObj.optInt("timeLeftSeconds") else null,
                        ),
                    )
                }
            }
        }

        val score = obj.optInt("score", 0)
        val bestForMode = maxOf(stats.bestFor(mode), score)
        val timeLeft = if (obj.has("timeLeftSeconds")) obj.optInt("timeLeftSeconds") else null

        return ActiveGame2048(
            mode = mode,
            gridSize = gridSize,
            levelDef = levelDef,
            dailySpec = dailySpec,
            tiles = tiles,
            score = score,
            bestScore = bestForMode,
            moves = obj.optInt("moves", 0),
            undosLeft = obj.optInt("undosLeft", ActiveGame2048.MAX_FREE_UNDOS).coerceIn(0, ActiveGame2048.MAX_FREE_UNDOS),
            undoStack = undoStack,
            timeLeftSeconds = timeLeft,
            hasWon2048 = obj.optBoolean("hasWon2048", false),
            continuedAfterWin = obj.optBoolean("continuedAfterWin", false),
            isObjectiveCompleted = obj.optBoolean("isObjectiveCompleted", false),
            isGameOver = obj.optBoolean("isGameOver", false),
            gameOverReason = obj.optString("gameOverReason", "No valid moves remaining"),
            isPaused = false,
            lastMoveDeltaScore = 0,
            moveAnimToken = 0L,
            show2048Celebration = false,
            highestTileOnBoard = obj.optInt("highestTileOnBoard", tiles.maxOfOrNull { it.value } ?: 2),
            nextTileId = obj.optLong("nextTileId", (tiles.maxOfOrNull { it.id } ?: 0L) + 1L),
        )
    }

    private fun serializeTileList(tiles: List<Tile2048>): JSONArray {
        val arr = JSONArray()
        for (t in tiles) {
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("v", t.value)
                    .put("r", t.row)
                    .put("c", t.col),
            )
        }
        return arr
    }

    private fun parseTileList(arr: JSONArray?): List<Tile2048> {
        if (arr == null) return emptyList()
        val list = ArrayList<Tile2048>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val r = o.optInt("r", -1)
            val c = o.optInt("c", -1)
            val v = o.optInt("v", 0)
            if (r >= 0 && c >= 0 && v >= 2) {
                list.add(
                    Tile2048(
                        id = o.optLong("id", (i + 1).toLong()),
                        value = v,
                        row = r,
                        col = c,
                        fromRow = r,
                        fromCol = c,
                        isNew = false,
                        isMerged = false,
                    ),
                )
            }
        }
        return list
    }

    companion object {
        const val FILE_NAME = "puzzle_2048_save_v1.json"
    }
}
