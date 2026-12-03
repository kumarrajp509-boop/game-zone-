package com.example.scienceclass9.data

import android.content.Context
import com.example.performance.AtomicFileStorage
import com.example.scienceclass9.model.Sci9Activity
import com.example.scienceclass9.model.Sci9AssertionReasonQuestion
import com.example.scienceclass9.model.Sci9Chapter
import com.example.scienceclass9.model.Sci9ConceptualQuestion
import com.example.scienceclass9.model.Sci9Definition
import com.example.scienceclass9.model.Sci9Diagram
import com.example.scienceclass9.model.Sci9Difficulty
import com.example.scienceclass9.model.Sci9Example
import com.example.scienceclass9.model.Sci9ExerciseQuestion
import com.example.scienceclass9.model.Sci9Formula
import com.example.scienceclass9.model.Sci9InTextQuestion
import com.example.scienceclass9.model.Sci9Law
import com.example.scienceclass9.model.Sci9LongShortQuestion
import com.example.scienceclass9.model.Sci9McqQuestion
import com.example.scienceclass9.model.Sci9NumericalQuestion
import com.example.scienceclass9.model.Sci9Progress
import com.example.scienceclass9.model.Sci9Subject
import com.example.scienceclass9.model.Sci9Subtopic
import com.example.scienceclass9.model.Sci9Table
import com.example.scienceclass9.model.Sci9Topic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Pure-Kotlin JSON parser for Class 9 Science digital textbook asset files.
 * Works identically on Android runtime and pure JVM unit tests with zero Android stubs.
 */
object ScienceClass9Parser {

    val ASSET_FILES: List<String> = listOf(
        "science_class9/chemistry_ch01_02.json",
        "science_class9/chemistry_ch03_04.json",
        "science_class9/biology_ch05_06_12.json",
        "science_class9/physics_ch07_08_09.json",
        "science_class9/physics_ch10_11.json",
        "science_class9/archived_extra.json",
    )

    @Suppress("UNCHECKED_CAST")
    fun parsePartJson(jsonText: String): List<Sci9Chapter> {
        val root = SimpleJsonReader(jsonText).parseValue() as? Map<String, Any?> ?: return emptyList()
        val rawChapters = root["chapters"] as? List<Any?> ?: return emptyList()
        return rawChapters.mapNotNull { entry ->
            val m = entry as? Map<String, Any?> ?: return@mapNotNull null
            parseChapter(m)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseChapter(m: Map<String, Any?>): Sci9Chapter {
        val topics = (m["topics"] as? List<Any?>).orEmpty().mapNotNull { tObj ->
            val tm = tObj as? Map<String, Any?> ?: return@mapNotNull null
            val subs = (tm["subtopics"] as? List<Any?>).orEmpty().mapNotNull { sObj ->
                val sm = sObj as? Map<String, Any?> ?: return@mapNotNull null
                Sci9Subtopic(
                    code = sm.str("code"),
                    title = sm.str("title"),
                    content = sm.str("content"),
                )
            }
            Sci9Topic(
                code = tm.str("code"),
                title = tm.str("title"),
                summary = tm.str("summary"),
                subtopics = subs,
            )
        }

        val definitions = (m["definitions"] as? List<Any?>).orEmpty().mapNotNull { dObj ->
            val dm = dObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Definition(term = dm.str("term"), meaning = dm.str("meaning"))
        }

        val laws = (m["laws"] as? List<Any?>).orEmpty().mapNotNull { lObj ->
            val lm = lObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Law(name = lm.str("name"), statement = lm.str("statement"), significance = lm.str("significance"))
        }

        val formulas = (m["formulas"] as? List<Any?>).orEmpty().mapNotNull { fObj ->
            val fm = fObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Formula(
                title = fm.str("title"),
                expression = fm.str("expression"),
                siUnit = fm.str("siUnit"),
                variables = fm.str("variables"),
            )
        }

        val examples = (m["examples"] as? List<Any?>).orEmpty().mapNotNull { eObj ->
            val em = eObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Example(title = em.str("title"), problem = em.str("problem"), solution = em.str("solution"))
        }

        val activities = (m["activities"] as? List<Any?>).orEmpty().mapNotNull { aObj ->
            val am = aObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Activity(
                code = am.str("code"),
                title = am.str("title"),
                aim = am.str("aim"),
                procedure = am.str("procedure"),
                observation = am.str("observation"),
                conclusion = am.str("conclusion"),
            )
        }

        val tables = (m["tables"] as? List<Any?>).orEmpty().mapNotNull { tbObj ->
            val tbm = tbObj as? Map<String, Any?> ?: return@mapNotNull null
            val rows = (tbm["rows"] as? List<Any?>).orEmpty().mapNotNull { rowObj ->
                (rowObj as? List<Any?>)?.map { it?.toString().orEmpty() }
            }
            Sci9Table(
                title = tbm.str("title"),
                headers = tbm.strList("headers"),
                rows = rows,
            )
        }

        val diagrams = (m["diagrams"] as? List<Any?>).orEmpty().mapNotNull { dgObj ->
            val dgm = dgObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9Diagram(
                diagramKey = dgm.str("diagramKey"),
                title = dgm.str("title"),
                description = dgm.str("description"),
                labels = dgm.strList("labels"),
            )
        }

        val inText = (m["inTextQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9InTextQuestion(
                id = qm.str("id"),
                sectionTag = qm.str("sectionTag"),
                question = qm.str("question"),
                answer = qm.str("answer"),
                explanation = qm.str("explanation"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val exercise = (m["exerciseQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9ExerciseQuestion(
                id = qm.str("id"),
                questionNo = qm.str("questionNo"),
                question = qm.str("question"),
                answer = qm.str("answer"),
                explanation = qm.str("explanation"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val numericals = (m["numericalQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9NumericalQuestion(
                id = qm.str("id"),
                question = qm.str("question"),
                given = qm.str("given"),
                formula = qm.str("formula"),
                steps = qm.strList("steps"),
                finalAnswer = qm.str("finalAnswer"),
                unit = qm.str("unit"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val shorts = (m["shortQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9LongShortQuestion(
                id = qm.str("id"),
                question = qm.str("question"),
                answer = qm.str("answer"),
                keyPoints = qm.strList("keyPoints"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val longs = (m["longQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9LongShortQuestion(
                id = qm.str("id"),
                question = qm.str("question"),
                answer = qm.str("answer"),
                keyPoints = qm.strList("keyPoints"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val conceptuals = (m["conceptualQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9ConceptualQuestion(
                id = qm.str("id"),
                question = qm.str("question"),
                answer = qm.str("answer"),
                reasoning = qm.str("reasoning"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val assertionReasons = (m["assertionReasonQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9AssertionReasonQuestion(
                id = qm.str("id"),
                assertion = qm.str("assertion"),
                reason = qm.str("reason"),
                options = qm.strList("options"),
                correctIndex = qm.intVal("correctIndex"),
                explanation = qm.str("explanation"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        val mcqs = (m["mcqQuestions"] as? List<Any?>).orEmpty().mapNotNull { qObj ->
            val qm = qObj as? Map<String, Any?> ?: return@mapNotNull null
            Sci9McqQuestion(
                id = qm.str("id"),
                question = qm.str("question"),
                options = qm.strList("options"),
                correctIndex = qm.intVal("correctIndex"),
                explanation = qm.str("explanation"),
                topic = qm.str("topic"),
                difficulty = Sci9Difficulty.fromWire(qm.str("difficulty")),
            )
        }

        return Sci9Chapter(
            id = m.str("id"),
            chapterNumber = m.intVal("chapterNumber"),
            subject = Sci9Subject.fromWire(m.str("subject")),
            isArchived = m.boolVal("isArchived"),
            syllabusNote = m.str("syllabusNote"),
            title = m.str("title"),
            englishTitle = m.str("englishTitle"),
            introduction = m.str("introduction"),
            topics = topics,
            concepts = m.strList("concepts"),
            definitions = definitions,
            laws = laws,
            formulas = formulas,
            examples = examples,
            activities = activities,
            keyFacts = m.strList("keyFacts"),
            tables = tables,
            diagrams = diagrams,
            inTextQuestions = inText,
            exerciseQuestions = exercise,
            numericalQuestions = numericals,
            shortQuestions = shorts,
            longQuestions = longs,
            conceptualQuestions = conceptuals,
            assertionReasonQuestions = assertionReasons,
            mcqQuestions = mcqs,
            summaryPoints = m.strList("summaryPoints"),
            revisionNotes = m.strList("revisionNotes"),
        )
    }

    private fun Map<String, Any?>.str(key: String): String = (this[key] as? String).orEmpty()

    private fun Map<String, Any?>.intVal(key: String): Int = (this[key] as? Number)?.toInt() ?: 0

    private fun Map<String, Any?>.boolVal(key: String): Boolean = (this[key] as? Boolean) ?: false

    private fun Map<String, Any?>.strList(key: String): List<String> =
        (this[key] as? List<Any?>).orEmpty().mapNotNull { it as? String }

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
            pos++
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
            pos++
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
            pos++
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

class ScienceClass9Repository(private val appContext: Context) {

    companion object {
        const val PROGRESS_FILE_NAME = "science_class9_progress_v1.json"

        @Volatile
        private var cachedChapters: List<Sci9Chapter>? = null
    }

    private fun progressFile(): File = File(appContext.filesDir, PROGRESS_FILE_NAME)

    suspend fun loadAllChapters(): List<Sci9Chapter> = withContext(Dispatchers.IO) {
        cachedChapters?.let { return@withContext it }
        val loaded = ArrayList<Sci9Chapter>(16)
        for (asset in ScienceClass9Parser.ASSET_FILES) {
            val raw = appContext.assets.open(asset).bufferedReader().use { it.readText() }
            loaded.addAll(ScienceClass9Parser.parsePartJson(raw))
        }
        val sorted = loaded.sortedBy { it.chapterNumber }
        cachedChapters = sorted
        sorted
    }

    suspend fun loadProgress(): Sci9Progress = withContext(Dispatchers.IO) {
        val raw = AtomicFileStorage.readTextSafely(progressFile()) ?: return@withContext Sci9Progress()
        runCatching { parseProgress(raw) }.getOrDefault(Sci9Progress())
    }

    suspend fun saveProgress(progress: Sci9Progress) {
        withContext(Dispatchers.IO) {
            AtomicFileStorage.writeTextAtomically(progressFile(), serializeProgress(progress))
        }
    }

    private fun parseProgress(raw: String): Sci9Progress {
        val root = JSONObject(raw)
        fun readSet(key: String): Set<String> {
            val out = LinkedHashSet<String>()
            val arr = root.optJSONArray(key) ?: return out
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "")
                if (s.isNotBlank()) out.add(s)
            }
            return out
        }
        return Sci9Progress(
            completedChapterIds = readSet("completedChapterIds"),
            bookmarkedChapterIds = readSet("bookmarkedChapterIds"),
            bookmarkedQuestionIds = readSet("bookmarkedQuestionIds"),
            wrongQuestionIds = readSet("wrongQuestionIds"),
            quizzesCompleted = root.optInt("quizzesCompleted", 0).coerceAtLeast(0),
            totalAttempted = root.optInt("totalAttempted", 0).coerceAtLeast(0),
            totalCorrect = root.optInt("totalCorrect", 0).coerceAtLeast(0),
            bestAccuracy = root.optInt("bestAccuracy", 0).coerceIn(0, 100),
            totalScore = root.optInt("totalScore", 0).coerceAtLeast(0),
            isDarkMode = root.optBoolean("isDarkMode", true),
        )
    }

    private fun serializeProgress(p: Sci9Progress): String = JSONObject().apply {
        put("completedChapterIds", JSONArray(p.completedChapterIds.toList()))
        put("bookmarkedChapterIds", JSONArray(p.bookmarkedChapterIds.toList()))
        put("bookmarkedQuestionIds", JSONArray(p.bookmarkedQuestionIds.toList()))
        put("wrongQuestionIds", JSONArray(p.wrongQuestionIds.toList()))
        put("completedChaptersCount", p.completedChapterIds.size)
        put("quizzesCompleted", p.quizzesCompleted)
        put("totalAttempted", p.totalAttempted)
        put("totalCorrect", p.totalCorrect)
        put("bestAccuracy", p.bestAccuracy)
        put("totalScore", p.totalScore)
        put("isDarkMode", p.isDarkMode)
    }.toString()
}
