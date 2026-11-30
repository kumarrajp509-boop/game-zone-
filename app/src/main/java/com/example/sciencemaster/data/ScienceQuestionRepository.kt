package com.example.sciencemaster.data

import android.content.Context
import com.example.sciencemaster.model.ScienceDifficultyTier
import com.example.sciencemaster.model.ScienceGameMode
import com.example.sciencemaster.model.ScienceQuestion
import com.example.sciencemaster.model.ScienceSubject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.random.Random

/**
 * High-performance on-demand repository for the 4,500-question Hindi Science Master database.
 * Loads only the requested level (~22 KB JSON) on Dispatchers.IO and maintains a bounded LRU
 * cache (max 8 levels) plus proactive pre-fetching of the next level for zero-lag transitions.
 */
class ScienceQuestionRepository(private val appContext: Context) {

    private val maxCachedLevels = 8
    private val cacheLock = Any()
    private val levelCache = object : LinkedHashMap<Int, List<ScienceQuestion>>(12, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, List<ScienceQuestion>>?): Boolean =
            size > maxCachedLevels
    }

    suspend fun loadLevel(levelNumber: Int): List<ScienceQuestion> {
        val safeLevel = levelNumber.coerceIn(1, TOTAL_LEVELS)
        synchronized(cacheLock) {
            levelCache[safeLevel]?.let { return it }
        }
        val parsed = withContext(Dispatchers.IO) {
            readLevelFromAssets(safeLevel)
        }
        synchronized(cacheLock) {
            levelCache[safeLevel] = parsed
        }
        return parsed
    }

    suspend fun preloadNextLevel(currentLevel: Int) {
        val next = currentLevel + 1
        if (next > TOTAL_LEVELS) return
        val alreadyCached = synchronized(cacheLock) { levelCache.containsKey(next) }
        if (!alreadyCached) {
            runCatching { loadLevel(next) }
        }
    }

    suspend fun buildModeDeck(
        mode: ScienceGameMode,
        unlockedLevel: Int,
        todayDateKey: String,
        selectedTier: ScienceDifficultyTier,
    ): List<ScienceQuestion> = withContext(Dispatchers.IO) {
        when (mode) {
            ScienceGameMode.LEVEL_CAMPAIGN -> loadLevel(unlockedLevel.coerceIn(1, TOTAL_LEVELS))

            ScienceGameMode.PHYSICS_QUIZ -> buildSubjectDeck(
                subject = ScienceSubject.PHYSICS,
                count = mode.questionCount,
                levelRange = selectedTier.levelRange,
            )

            ScienceGameMode.CHEMISTRY_QUIZ -> buildSubjectDeck(
                subject = ScienceSubject.CHEMISTRY,
                count = mode.questionCount,
                levelRange = selectedTier.levelRange,
            )

            ScienceGameMode.BIOLOGY_QUIZ -> buildSubjectDeck(
                subject = ScienceSubject.BIOLOGY,
                count = mode.questionCount,
                levelRange = selectedTier.levelRange,
            )

            ScienceGameMode.MIXED_SCIENCE -> buildMixedDeck(
                count = mode.questionCount,
                levelRange = 1..TOTAL_LEVELS,
            )

            ScienceGameMode.DAILY_CHALLENGE -> buildDailyDeck(
                todayDateKey = todayDateKey,
                count = mode.questionCount,
            )

            ScienceGameMode.SPEED_15S -> buildMixedDeck(
                count = mode.questionCount,
                levelRange = 1..unlockedLevel.coerceAtLeast(30).coerceAtMost(TOTAL_LEVELS),
            )

            ScienceGameMode.PRACTICE_MODE -> buildMixedDeck(
                count = mode.questionCount,
                levelRange = selectedTier.levelRange,
            )

            ScienceGameMode.EXAM_CHALLENGE -> buildExamDeck(
                unlockedLevel = unlockedLevel,
            )

            ScienceGameMode.ENDLESS_SCIENCE -> buildMixedDeck(
                count = 30,
                levelRange = 1..TOTAL_LEVELS,
            )
        }
    }

    suspend fun loadEndlessBatch(excludeIds: Set<String>, batchSize: Int = 20): List<ScienceQuestion> =
        withContext(Dispatchers.IO) {
            val chosenLevels = (1..TOTAL_LEVELS).shuffled().take(3)
            val pool = mutableListOf<ScienceQuestion>()
            for (lvl in chosenLevels) {
                pool += loadLevel(lvl)
            }
            val fresh = pool.filterNot { it.id in excludeIds }.shuffled()
            if (fresh.size >= batchSize) fresh.take(batchSize) else pool.shuffled().take(batchSize)
        }

    private suspend fun buildSubjectDeck(
        subject: ScienceSubject,
        count: Int,
        levelRange: IntRange,
    ): List<ScienceQuestion> {
        val levelsNeeded = ((count + 9) / 10).coerceAtLeast(2) + 1
        val chosenLevels = levelRange.toList().shuffled().take(levelsNeeded)
        val pool = mutableListOf<ScienceQuestion>()
        for (lvl in chosenLevels) {
            pool += loadLevel(lvl).filter { it.subject == subject }
        }
        return pool.distinctBy { it.id }.shuffled().take(count)
    }

    private suspend fun buildMixedDeck(
        count: Int,
        levelRange: IntRange,
    ): List<ScienceQuestion> {
        val chosenLevels = levelRange.toList().shuffled().take(3)
        val pool = mutableListOf<ScienceQuestion>()
        for (lvl in chosenLevels) {
            pool += loadLevel(lvl)
        }
        return pool.distinctBy { it.id }.shuffled().take(count)
    }

    private suspend fun buildDailyDeck(
        todayDateKey: String,
        count: Int,
    ): List<ScienceQuestion> {
        val seed = todayDateKey.hashCode().toLong() * 31L + 7919L
        val rng = Random(seed)
        val lvlA = rng.nextInt(1, 51)
        val lvlB = rng.nextInt(51, 101)
        val lvlC = rng.nextInt(101, 151)
        val combined = loadLevel(lvlA) + loadLevel(lvlB) + loadLevel(lvlC)
        val phys = combined.filter { it.subject == ScienceSubject.PHYSICS }.shuffled(rng).take(5)
        val chem = combined.filter { it.subject == ScienceSubject.CHEMISTRY }.shuffled(rng).take(5)
        val bio = combined.filter { it.subject == ScienceSubject.BIOLOGY }.shuffled(rng).take(5)
        val deck = mutableListOf<ScienceQuestion>()
        for (i in 0 until 5) {
            phys.getOrNull(i)?.let { deck += it }
            chem.getOrNull(i)?.let { deck += it }
            bio.getOrNull(i)?.let { deck += it }
        }
        return deck.take(count)
    }

    private suspend fun buildExamDeck(unlockedLevel: Int): List<ScienceQuestion> {
        val maxLvl = unlockedLevel.coerceAtLeast(60).coerceAtMost(TOTAL_LEVELS)
        val lvl1 = (1..30).random()
        val lvl2 = (31..maxLvl.coerceAtLeast(31)).random()
        val lvl3 = (1..TOTAL_LEVELS).random()
        val combined = (loadLevel(lvl1) + loadLevel(lvl2) + loadLevel(lvl3)).distinctBy { it.id }
        val phys = combined.filter { it.subject == ScienceSubject.PHYSICS }.shuffled().take(10)
        val chem = combined.filter { it.subject == ScienceSubject.CHEMISTRY }.shuffled().take(10)
        val bio = combined.filter { it.subject == ScienceSubject.BIOLOGY }.shuffled().take(10)
        return (phys + chem + bio).shuffled()
    }

    private fun readLevelFromAssets(levelNumber: Int): List<ScienceQuestion> {
        val fileName = String.format(Locale.US, "science_master/level_%03d.json", levelNumber)
        val jsonText = appContext.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseLevelJson(jsonText)
    }

    fun clearCache() {
        synchronized(cacheLock) {
            levelCache.clear()
        }
    }

    companion object {
        const val TOTAL_LEVELS = 150
        const val QUESTIONS_PER_LEVEL = 30
        const val TOTAL_QUESTIONS = 4500

        @Suppress("UNCHECKED_CAST")
        fun parseLevelJson(jsonText: String): List<ScienceQuestion> {
            val root = SimpleJsonParser(jsonText).parseValue() as? Map<String, Any?> ?: return emptyList()
            val arr = root["questions"] as? List<Any?> ?: return emptyList()
            val result = ArrayList<ScienceQuestion>(arr.size)
            for (entry in arr) {
                val obj = entry as? Map<String, Any?> ?: continue
                val rawOptions = obj["options"] as? List<Any?> ?: emptyList()
                val options = rawOptions.map { it?.toString().orEmpty() }
                val subject = ScienceSubject.fromKey(obj["subject"]?.toString().orEmpty())
                val level = (obj["level"] as? Number)?.toInt() ?: 1
                val difficulty = ScienceDifficultyTier.fromKey(obj["difficulty"]?.toString().orEmpty())
                result.add(
                    ScienceQuestion(
                        id = obj["id"]?.toString().orEmpty(),
                        level = level,
                        difficulty = difficulty,
                        subject = subject,
                        subjectHi = obj["subjectHi"]?.toString().takeUnless { it.isNullOrBlank() } ?: subject.hindiName,
                        topic = obj["topic"]?.toString().takeUnless { it.isNullOrBlank() } ?: subject.hindiName,
                        timeSeconds = ((obj["timeSeconds"] as? Number)?.toInt() ?: 15).coerceAtLeast(5),
                        question = obj["question"]?.toString().orEmpty(),
                        options = options,
                        correctIndex = ((obj["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, 3),
                        correctOption = obj["correctOption"]?.toString().orEmpty(),
                        correctAnswer = obj["correctAnswer"]?.toString().orEmpty(),
                        solutionHi = obj["solutionHi"]?.toString().orEmpty(),
                    ),
                )
            }
            return result
        }
    }
}

private class SimpleJsonParser(private val src: String) {
    private var pos = 0

    fun parseValue(): Any? {
        skipWhitespace()
        if (pos >= src.length) return null
        return when (src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> { pos += 4; true }
            'f' -> { pos += 5; false }
            'n' -> { pos += 4; null }
            else -> parseNumber()
        }
    }

    private fun parseObject(): Map<String, Any?> {
        val map = LinkedHashMap<String, Any?>()
        pos++ // '{'
        skipWhitespace()
        if (pos < src.length && src[pos] == '}') {
            pos++
            return map
        }
        while (pos < src.length) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            if (pos < src.length && src[pos] == ':') pos++
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            if (pos < src.length && src[pos] == ',') {
                pos++
            } else {
                if (pos < src.length && src[pos] == '}') pos++
                break
            }
        }
        return map
    }

    private fun parseArray(): List<Any?> {
        val list = ArrayList<Any?>()
        pos++ // '['
        skipWhitespace()
        if (pos < src.length && src[pos] == ']') {
            pos++
            return list
        }
        while (pos < src.length) {
            list.add(parseValue())
            skipWhitespace()
            if (pos < src.length && src[pos] == ',') {
                pos++
            } else {
                if (pos < src.length && src[pos] == ']') pos++
                break
            }
        }
        return list
    }

    private fun parseString(): String {
        val sb = StringBuilder()
        pos++ // '"'
        while (pos < src.length) {
            val ch = src[pos++]
            if (ch == '"') break
            if (ch == '\\' && pos < src.length) {
                when (val esc = src[pos++]) {
                    '"', '\\', '/' -> sb.append(esc)
                    'b' -> sb.append('\b')
                    'f' -> sb.append('\u000C')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> {
                        if (pos + 4 <= src.length) {
                            val code = src.substring(pos, pos + 4).toInt(16)
                            sb.append(code.toChar())
                            pos += 4
                        }
                    }
                    else -> sb.append(esc)
                }
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseNumber(): Number {
        val start = pos
        while (pos < src.length && src[pos] in "-0123456789.eE+") pos++
        val token = src.substring(start, pos)
        return if (token.contains('.') || token.contains('e') || token.contains('E')) {
            token.toDoubleOrNull() ?: 0.0
        } else {
            token.toLongOrNull() ?: 0L
        }
    }

    private fun skipWhitespace() {
        while (pos < src.length && src[pos] <= ' ') pos++
    }
}
