package com.example.scienceclass8.data

import android.content.Context
import com.example.performance.AtomicFileStorage
import com.example.scienceclass8.model.Sci8ChapterMeta
import com.example.scienceclass8.model.Sci8ChapterProgress
import com.example.scienceclass8.model.Sci8Difficulty
import com.example.scienceclass8.model.Sci8Progress
import com.example.scienceclass8.model.Sci8Question
import com.example.scienceclass8.model.Sci8Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Pure-Kotlin JSON parser so asset loading works identically on Android runtime
 * AND plain JVM unit tests without extra serialization dependencies.
 */
object ScienceClass8Parser {

    fun parseSubjectJson(jsonText: String): List<Sci8Question> {
        val root = SimpleJsonReader(jsonText).parseValue() as? Map<*, *> ?: return emptyList()
        val rawQuestions = root["questions"] as? List<*> ?: return emptyList()
        val result = ArrayList<Sci8Question>(rawQuestions.size)
        for (item in rawQuestions) {
            val map = item as? Map<*, *> ?: continue
            val id = map["id"] as? String ?: continue
            val subjectStr = map["subject"] as? String ?: continue
            val chapterId = map["chapterId"] as? String ?: continue
            val chapter = map["chapter"] as? String ?: continue
            val topic = map["topic"] as? String ?: ""
            val difficultyStr = map["difficulty"] as? String ?: "Easy"
            val question = map["question"] as? String ?: continue
            val rawOptions = map["options"] as? List<*> ?: continue
            val options = rawOptions.mapNotNull { it as? String }
            if (options.size != 4) continue
            val correctIndex = (map["correctIndex"] as? Number)?.toInt() ?: 0
            if (correctIndex !in 0..3) continue
            val explanation = map["explanation"] as? String ?: ""
            result.add(
                Sci8Question(
                    id = id,
                    subject = Sci8Subject.fromId(subjectStr),
                    chapterId = chapterId,
                    chapter = chapter,
                    topic = topic,
                    difficulty = Sci8Difficulty.fromKey(difficultyStr),
                    question = question,
                    options = options,
                    correctIndex = correctIndex,
                    explanation = explanation,
                ),
            )
        }
        return result
    }

    fun buildChapterMetadata(questions: List<Sci8Question>): Map<Sci8Subject, List<Sci8ChapterMeta>> {
        return Sci8Subject.entries.associateWith { subject ->
            val subQs = questions.filter { it.subject == subject }
            val grouped = linkedMapOf<String, MutableList<Sci8Question>>()
            for (q in subQs) {
                grouped.getOrPut(q.chapterId) { mutableListOf() }.add(q)
            }
            grouped.entries.map { (chId, list) ->
                Sci8ChapterMeta(
                    chapterId = chId,
                    subject = subject,
                    chapterName = list.first().chapter,
                    totalQuestions = list.size,
                    easyCount = list.count { it.difficulty == Sci8Difficulty.EASY },
                    mediumCount = list.count { it.difficulty == Sci8Difficulty.MEDIUM },
                    hardCount = list.count { it.difficulty == Sci8Difficulty.HARD },
                )
            }
        }
    }

    private class SimpleJsonReader(private val src: String) {
        private var pos = 0
        private val len = src.length

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= len) return null
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            pos++ // '{'
            skipWhitespace()
            if (pos < len && src[pos] == '}') {
                pos++
                return map
            }
            while (pos < len) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                if (pos < len && src[pos] == ':') pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos < len && src[pos] == ',') {
                    pos++
                } else if (pos < len && src[pos] == '}') {
                    pos++
                    break
                } else {
                    break
                }
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = ArrayList<Any?>()
            pos++ // '['
            skipWhitespace()
            if (pos < len && src[pos] == ']') {
                pos++
                return list
            }
            while (pos < len) {
                list.add(parseValue())
                skipWhitespace()
                if (pos < len && src[pos] == ',') {
                    pos++
                } else if (pos < len && src[pos] == ']') {
                    pos++
                    break
                } else {
                    break
                }
            }
            return list
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < len) {
                val c = src[pos++]
                if (c == '"') break
                if (c == '\\' && pos < len) {
                    when (val esc = src[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 <= len) {
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun parseNumber(): Number {
            val start = pos
            if (pos < len && (src[pos] == '-' || src[pos] == '+')) pos++
            var isFloat = false
            while (pos < len) {
                val c = src[pos]
                if (c in '0'..'9') {
                    pos++
                } else if (c == '.' || c == 'e' || c == 'E') {
                    isFloat = true
                    pos++
                } else if ((c == '-' || c == '+') && pos > start && (src[pos - 1] == 'e' || src[pos - 1] == 'E')) {
                    pos++
                } else {
                    break
                }
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDoubleOrNull() ?: 0.0 else token.toLongOrNull() ?: 0L
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) {
                pos += 4
                true
            } else {
                pos += 5
                false
            }
        }

        private fun parseNull(): Any? {
            pos += 4
            return null
        }

        private fun skipWhitespace() {
            while (pos < len && src[pos] <= ' ') pos++
        }
    }
}

class ScienceClass8Repository(private val appContext: Context) {

    companion object {
        const val PROGRESS_FILE_NAME = "science_class8_progress_v1.json"

        @Volatile
        private var cachedQuestions: List<Sci8Question>? = null
    }

    private fun progressFile(): File = File(appContext.filesDir, PROGRESS_FILE_NAME)

    suspend fun loadAllQuestions(): List<Sci8Question> = withContext(Dispatchers.IO) {
        cachedQuestions?.let { return@withContext it }
        val loaded = ArrayList<Sci8Question>(1500)
        for (subject in Sci8Subject.entries) {
            val json = appContext.assets.open(subject.assetFile).bufferedReader().use { it.readText() }
            loaded.addAll(ScienceClass8Parser.parseSubjectJson(json))
        }
        cachedQuestions = loaded
        loaded
    }

    suspend fun loadProgress(): Sci8Progress = withContext(Dispatchers.IO) {
        val raw = AtomicFileStorage.readTextSafely(progressFile()) ?: return@withContext Sci8Progress()
        runCatching { parseProgressJson(raw) }.getOrDefault(Sci8Progress())
    }

    suspend fun saveProgress(progress: Sci8Progress) {
        withContext(Dispatchers.IO) {
            val serialized = serializeProgressJson(progress)
            AtomicFileStorage.writeTextAtomically(progressFile(), serialized)
        }
    }

    private fun parseProgressJson(raw: String): Sci8Progress {
        val root = JSONObject(raw)
        val chapterMap = LinkedHashMap<String, Sci8ChapterProgress>()
        val chaptersObj = root.optJSONObject("chapters")
        if (chaptersObj != null) {
            val keys = chaptersObj.keys()
            while (keys.hasNext()) {
                val chId = keys.next()
                val obj = chaptersObj.optJSONObject(chId) ?: continue
                chapterMap[chId] = Sci8ChapterProgress(
                    chapterId = chId,
                    easyCompleted = obj.optBoolean("easyCompleted", false),
                    mediumCompleted = obj.optBoolean("mediumCompleted", false),
                    hardCompleted = obj.optBoolean("hardCompleted", false),
                    easyBestScore = obj.optInt("easyBestScore", 0),
                    mediumBestScore = obj.optInt("mediumBestScore", 0),
                    hardBestScore = obj.optInt("hardBestScore", 0),
                )
            }
        }
        val bookmarks = LinkedHashSet<String>()
        val bArr = root.optJSONArray("bookmarkedIds")
        if (bArr != null) {
            for (i in 0 until bArr.length()) {
                val id = bArr.optString(i, "")
                if (id.isNotBlank()) bookmarks.add(id)
            }
        }
        val wrongIds = LinkedHashSet<String>()
        val wArr = root.optJSONArray("wrongQuestionIds")
        if (wArr != null) {
            for (i in 0 until wArr.length()) {
                val id = wArr.optString(i, "")
                if (id.isNotBlank()) wrongIds.add(id)
            }
        }
        return Sci8Progress(
            chapterProgress = chapterMap,
            bookmarkedIds = bookmarks,
            wrongQuestionIds = wrongIds,
            totalAttempted = root.optInt("totalAttempted", 0).coerceAtLeast(0),
            totalCorrect = root.optInt("totalCorrect", 0).coerceAtLeast(0),
            totalScore = root.optInt("totalScore", 0).coerceAtLeast(0),
            bestAccuracy = root.optInt("bestAccuracy", 0).coerceIn(0, 100),
            quizzesCompleted = root.optInt("quizzesCompleted", 0).coerceAtLeast(0),
            lastDailyDate = root.optString("lastDailyDate", ""),
            dailyStreak = root.optInt("dailyStreak", 0).coerceAtLeast(0),
            dailyBestScore = root.optInt("dailyBestScore", 0).coerceAtLeast(0),
            isDarkMode = root.optBoolean("isDarkMode", true),
        )
    }

    private fun serializeProgressJson(p: Sci8Progress): String {
        val root = JSONObject()
        val chaptersObj = JSONObject()
        p.chapterProgress.forEach { (chId, cp) ->
            chaptersObj.put(
                chId,
                JSONObject().apply {
                    put("easyCompleted", cp.easyCompleted)
                    put("mediumCompleted", cp.mediumCompleted)
                    put("hardCompleted", cp.hardCompleted)
                    put("easyBestScore", cp.easyBestScore)
                    put("mediumBestScore", cp.mediumBestScore)
                    put("hardBestScore", cp.hardBestScore)
                },
            )
        }
        root.put("chapters", chaptersObj)
        root.put("bookmarkedIds", JSONArray(p.bookmarkedIds.toList()))
        root.put("wrongQuestionIds", JSONArray(p.wrongQuestionIds.toList()))
        root.put("totalAttempted", p.totalAttempted)
        root.put("totalCorrect", p.totalCorrect)
        root.put("totalScore", p.totalScore)
        root.put("bestAccuracy", p.bestAccuracy)
        root.put("quizzesCompleted", p.quizzesCompleted)
        root.put("completedLevels", p.totalCompletedLevels)
        root.put("lastDailyDate", p.lastDailyDate)
        root.put("dailyStreak", p.dailyStreak)
        root.put("dailyBestScore", p.dailyBestScore)
        root.put("isDarkMode", p.isDarkMode)
        return root.toString()
    }
}
