package com.example.vocabmaster.data

import android.content.Context
import android.net.Uri
import android.speech.tts.TextToSpeech
import com.example.vocabmaster.model.VocabDailyActivity
import com.example.vocabmaster.model.VocabDifficulty
import com.example.vocabmaster.model.VocabImportedPackInfo
import com.example.vocabmaster.model.VocabProgressState
import com.example.vocabmaster.model.VocabQuestion
import com.example.vocabmaster.model.VocabQuizEngine
import com.example.vocabmaster.model.VocabTopic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VocabDatabaseLoadResult(
    val allQuestions: List<VocabQuestion>,
    val builtInCount: Int,
    val importedPacks: List<VocabImportedPackInfo>,
)

data class VocabImportResult(
    val success: Boolean,
    val addedCount: Int = 0,
    val duplicateSkipped: Int = 0,
    val invalidSkipped: Int = 0,
    val packFileName: String = "",
    val message: String = "",
)

/**
 * Loads the separate 500-word JSON asset database, supports validated runtime JSON pack imports
 * (compatible with both vocabulary_master_500.json and game_zone_vocabulary_part_*.json),
 * and persists user vocabulary progress atomically on-device.
 */
class VocabRepository(private val context: Context) {

    private val progressFile = File(context.filesDir, "vocab_master_progress_v1.json")
    private val customPacksDir = File(context.filesDir, "vocab_custom_packs").apply { mkdirs() }

    companion object {
        private const val BUILT_IN_ASSET = "vocabulary_master_500.json"
        private const val MAX_IMPORT_FILE_BYTES = 8L * 1024L * 1024L // 8 MB safety guard

        fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    suspend fun loadDatabase(): VocabDatabaseLoadResult = withContext(Dispatchers.IO) {
        val builtInRaw = context.assets.open(BUILT_IN_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val builtIn = parseQuestionsFromJsonText(
            rawJson = builtInRaw,
            sourcePack = "built_in",
            startingId = 1,
            existingSignatures = mutableSetOf(),
        ).first

        val seenSignatures = builtIn.map { questionSignature(it) }.toMutableSet()
        val combined = builtIn.toMutableList()
        val packs = mutableListOf<VocabImportedPackInfo>()
        var nextId = (builtIn.maxOfOrNull { it.id } ?: 500) + 1

        val packFiles = customPacksDir.listFiles { f -> f.isFile && f.extension.equals("json", ignoreCase = true) }
            ?.sortedBy { it.name }
            .orEmpty()

        packFiles.forEach { file ->
            runCatching {
                val text = file.readText(Charsets.UTF_8)
                val (parsed, _) = parseQuestionsFromJsonText(
                    rawJson = text,
                    sourcePack = file.name,
                    startingId = nextId,
                    existingSignatures = seenSignatures,
                )
                if (parsed.isNotEmpty()) {
                    combined.addAll(parsed)
                    nextId = (parsed.maxOfOrNull { it.id } ?: nextId) + 1
                    packs += VocabImportedPackInfo(fileName = file.name, questionCount = parsed.size)
                }
            }
        }

        VocabDatabaseLoadResult(
            allQuestions = combined,
            builtInCount = builtIn.size,
            importedPacks = packs,
        )
    }

    /**
     * Validates and imports a user-selected JSON vocabulary file into private app storage
     * without rebuilding the APK. Reports progress smoothly during parsing.
     */
    suspend fun importJsonPackFromUri(
        uri: Uri,
        existingQuestions: List<VocabQuestion>,
        onProgress: (Float, String) -> Unit,
    ): VocabImportResult = withContext(Dispatchers.IO) {
        try {
            onProgress(0.10f, "Reading JSON file...")
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0L
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_IMPORT_FILE_BYTES) {
                        return@withContext VocabImportResult(
                            success = false,
                            message = "File exceeds 8 MB safety limit. Split large JSON files into parts.",
                        )
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            } ?: return@withContext VocabImportResult(false, message = "Could not open selected JSON file.")

            onProgress(0.35f, "Validating JSON schema & questions...")
            val rawText = bytes.toString(Charsets.UTF_8)
            val seenSignatures = existingQuestions.map { questionSignature(it) }.toMutableSet()
            val nextId = (existingQuestions.maxOfOrNull { it.id } ?: 500) + 1
            val packName = "vocab_pack_${System.currentTimeMillis()}.json"

            val (validNew, stats) = parseQuestionsFromJsonText(
                rawJson = rawText,
                sourcePack = packName,
                startingId = nextId,
                existingSignatures = seenSignatures,
                onProgress = { frac ->
                    onProgress(0.35f + frac * 0.45f, "Validating questions (${(frac * 100).toInt()}%)...")
                },
            )

            if (validNew.isEmpty()) {
                val reason = if (stats.duplicates > 0) {
                    "All ${stats.duplicates} questions in this JSON file are already in your database."
                } else {
                    "No valid vocabulary questions found. Ensure JSON has 'questions' array with word, 4 options, and answer."
                }
                return@withContext VocabImportResult(
                    success = false,
                    duplicateSkipped = stats.duplicates,
                    invalidSkipped = stats.invalid,
                    message = reason,
                )
            }

            onProgress(0.88f, "Saving ${validNew.size} verified questions...")
            val normalizedJson = JSONObject().apply {
                put("source", packName)
                put("importedAt", todayDateKey())
                put("questions", serializeQuestions(validNew))
            }
            val destFile = File(customPacksDir, packName)
            val tmpFile = File(customPacksDir, "$packName.tmp")
            tmpFile.writeText(normalizedJson.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(destFile)) {
                destFile.writeText(normalizedJson.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }

            onProgress(1f, "Import complete!")
            VocabImportResult(
                success = true,
                addedCount = validNew.size,
                duplicateSkipped = stats.duplicates,
                invalidSkipped = stats.invalid,
                packFileName = packName,
                message = "Imported ${validNew.size} new questions (${stats.duplicates} duplicates skipped).",
            )
        } catch (t: Throwable) {
            VocabImportResult(
                success = false,
                message = "Invalid JSON format: ${t.message?.take(80) ?: "Parse error"}",
            )
        }
    }

    suspend fun removeImportedPack(fileName: String): Boolean = withContext(Dispatchers.IO) {
        val safeName = File(fileName).name
        val target = File(customPacksDir, safeName)
        if (target.canonicalFile.parentFile == customPacksDir.canonicalFile && target.exists()) {
            target.delete()
        } else {
            false
        }
    }

    private data class ParseStats(val duplicates: Int, val invalid: Int)

    private fun parseQuestionsFromJsonText(
        rawJson: String,
        sourcePack: String,
        startingId: Int,
        existingSignatures: MutableSet<String>,
        onProgress: ((Float) -> Unit)? = null,
    ): Pair<List<VocabQuestion>, ParseStats> {
        val trimmed = rawJson.trim()
        val arr: JSONArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                root.optJSONArray("questions")
                    ?: root.optJSONArray("vocabulary")
                    ?: root.optJSONArray("data")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }

        val parsed = mutableListOf<VocabQuestion>()
        var duplicates = 0
        var invalid = 0
        var nextId = startingId
        val total = arr.length()

        for (i in 0 until total) {
            if (onProgress != null && total > 0 && (i % 50 == 0 || i == total - 1)) {
                onProgress((i + 1).toFloat() / total.toFloat())
            }
            val obj = arr.optJSONObject(i) ?: run {
                invalid++
                continue
            }
            val word = obj.optString("word", "").trim()
            val questionText = obj.optString("question", "").trim()
            val hindi = obj.optString("hindi", "").ifBlank { obj.optString("hindi_meaning", "") }.trim()
            val optsArr = obj.optJSONArray("options") ?: run {
                invalid++
                continue
            }
            val opts = buildList {
                for (j in 0 until optsArr.length()) {
                    add(optsArr.optString(j, "").trim())
                }
            }
            if (opts.size != 4) {
                invalid++
                continue
            }

            // Support correctIndex (0..3), answer (option text), or correct_answer ("A".."D" or option text)
            var correctIdx = if (obj.has("correctIndex")) obj.optInt("correctIndex", -1) else -1
            val answerRaw = obj.optString("answer", "").ifBlank { obj.optString("correct_answer", "") }.trim()
            if (correctIdx !in 0..3 && answerRaw.isNotBlank()) {
                correctIdx = when (answerRaw.uppercase(Locale.US)) {
                    "A" -> 0
                    "B" -> 1
                    "C" -> 2
                    "D" -> 3
                    else -> opts.indexOfFirst { it.equals(answerRaw, ignoreCase = true) }
                }
            }

            if (!VocabQuizEngine.isValidQuestionCandidate(word, questionText, opts, correctIdx, hindi)) {
                invalid++
                continue
            }

            val answerText = opts[correctIdx]
            val diffRaw = obj.optString("difficulty", "").ifBlank { obj.optString("level", "Moderate") }
            val difficulty = VocabDifficulty.fromRaw(diffRaw)
            val levelNum = obj.optInt("level", 0).takeIf { it in 1..200 } ?: (((parsed.size) / 25) + 1)
            val topicRaw = obj.optString("topic", "Word Meaning")
            val topic = VocabTopic.normalizeTopicName(topicRaw)
            val examTag = obj.optString("examTag", "SSC CGL").ifBlank { "SSC CGL" }
            val pron = obj.optString("pronunciation", "").ifBlank { "/${word.lowercase(Locale.US)}/" }
            val synonyms = readStringList(obj.optJSONArray("synonyms")).ifEmpty {
                if (topic == VocabTopic.SYNONYMS.key) listOf(answerText) else emptyList()
            }
            val antonyms = readStringList(obj.optJSONArray("antonyms")).ifEmpty {
                if (topic == VocabTopic.ANTONYMS.key) listOf(answerText) else emptyList()
            }
            val example = obj.optString("example", "").ifBlank {
                "Learn '$word' ($hindi) for SSC CGL & competitive exams."
            }
            val explanation = obj.optString("explanation", "")
                .ifBlank { obj.optString("explanation_hi", "") }
                .ifBlank { "'$word' का हिंदी अर्थ '$hindi' है। सही उत्तर: $answerText।" }
            val timeSec = obj.optInt("timeLimitSeconds", obj.optInt("time_limit_seconds", 15)).coerceIn(10, 60)

            val assignedId = if (sourcePack == "built_in") {
                obj.optInt("id", nextId).also { nextId = maxOf(nextId, it + 1) }
            } else {
                nextId++
            }

            val candidate = VocabQuestion(
                id = assignedId,
                level = levelNum,
                difficulty = difficulty,
                topic = topic,
                examTag = examTag,
                word = word,
                pronunciation = pron,
                hindi = hindi,
                synonyms = synonyms,
                antonyms = antonyms,
                example = example,
                question = questionText,
                options = opts,
                correctIndex = correctIdx,
                answer = answerText,
                explanation = explanation,
                timeLimitSeconds = timeSec,
                sourcePack = sourcePack,
            )

            val sig = questionSignature(candidate)
            if (sig in existingSignatures) {
                duplicates++
                continue
            }
            existingSignatures += sig
            parsed += candidate
        }

        return parsed to ParseStats(duplicates = duplicates, invalid = invalid)
    }

    private fun questionSignature(q: VocabQuestion): String =
        "${q.word.trim().lowercase(Locale.US)}|${q.question.trim().lowercase(Locale.US)}"

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "").trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    private fun serializeQuestions(list: List<VocabQuestion>): JSONArray = JSONArray().apply {
        list.forEach { q ->
            put(
                JSONObject().apply {
                    put("id", q.id)
                    put("level", q.level)
                    put("difficulty", q.difficulty.label)
                    put("topic", q.topic)
                    put("examTag", q.examTag)
                    put("word", q.word)
                    put("pronunciation", q.pronunciation)
                    put("hindi", q.hindi)
                    put("synonyms", JSONArray(q.synonyms))
                    put("antonyms", JSONArray(q.antonyms))
                    put("example", q.example)
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("answer", q.answer)
                    put("explanation", q.explanation)
                    put("timeLimitSeconds", q.timeLimitSeconds)
                },
            )
        }
    }

    suspend fun loadProgress(): VocabProgressState = withContext(Dispatchers.IO) {
        if (!progressFile.exists()) return@withContext VocabProgressState()
        runCatching {
            val root = JSONObject(progressFile.readText(Charsets.UTF_8))
            val levelScoresObj = root.optJSONObject("completedLevelScores")
            val levelScores = mutableMapOf<Int, Int>()
            levelScoresObj?.keys()?.forEach { k ->
                k.toIntOrNull()?.let { lv -> levelScores[lv] = levelScoresObj.optInt(k, 0) }
            }

            val bookmarks = mutableSetOf<Int>()
            val bmArr = root.optJSONArray("bookmarkedQuestionIds")
            if (bmArr != null) {
                for (i in 0 until bmArr.length()) bookmarks += bmArr.optInt(i)
            }

            val savedWords = mutableSetOf<String>()
            val swArr = root.optJSONArray("savedVocabWords")
            if (swArr != null) {
                for (i in 0 until swArr.length()) {
                    val w = swArr.optString(i, "").trim().lowercase(Locale.US)
                    if (w.isNotEmpty()) savedWords += w
                }
            }

            val wrongIds = mutableSetOf<Int>()
            val wArr = root.optJSONArray("wrongQuestionIds")
            if (wArr != null) {
                for (i in 0 until wArr.length()) wrongIds += wArr.optInt(i)
            }

            val topicStats = mutableMapOf<String, com.example.vocabmaster.model.VocabTopicPerformance>()
            val tsObj = root.optJSONObject("topicStats")
            tsObj?.keys()?.forEach { key ->
                val o = tsObj.optJSONObject(key)
                if (o != null) {
                    topicStats[key] = com.example.vocabmaster.model.VocabTopicPerformance(
                        topic = key,
                        attempted = o.optInt("attempted", 0),
                        correct = o.optInt("correct", 0),
                    )
                }
            }

            val dailyMap = mutableMapOf<String, VocabDailyActivity>()
            val dObj = root.optJSONObject("dailyActivity")
            dObj?.keys()?.forEach { key ->
                val o = dObj.optJSONObject(key)
                if (o != null) {
                    dailyMap[key] = VocabDailyActivity(
                        dateKey = key,
                        attempted = o.optInt("attempted", 0),
                        correct = o.optInt("correct", 0),
                    )
                }
            }

            val darkOverride = when (root.optString("darkModeOverride", "system")) {
                "dark" -> true
                "light" -> false
                else -> null
            }

            VocabProgressState(
                totalAttempted = root.optInt("totalAttempted", 0),
                totalCorrect = root.optInt("totalCorrect", 0),
                bestScore = root.optInt("bestScore", 0),
                bestAccuracy = root.optInt("bestAccuracy", 0),
                dailyStreak = root.optInt("dailyStreak", 1).coerceAtLeast(1),
                lastActiveDate = root.optString("lastActiveDate", ""),
                lastDailyChallengeDate = root.optString("lastDailyChallengeDate", ""),
                dailyChallengeBestScore = root.optInt("dailyChallengeBestScore", 0),
                completedLevelScores = levelScores,
                bookmarkedQuestionIds = bookmarks,
                savedVocabWords = savedWords,
                wrongQuestionIds = wrongIds,
                topicStats = topicStats,
                dailyActivity = dailyMap,
                darkModeOverride = darkOverride,
            )
        }.getOrElse { VocabProgressState() }
    }

    suspend fun saveProgress(state: VocabProgressState) = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject().apply {
                put("totalAttempted", state.totalAttempted)
                put("totalCorrect", state.totalCorrect)
                put("bestScore", state.bestScore)
                put("bestAccuracy", state.bestAccuracy)
                put("dailyStreak", state.dailyStreak)
                put("lastActiveDate", state.lastActiveDate)
                put("lastDailyChallengeDate", state.lastDailyChallengeDate)
                put("dailyChallengeBestScore", state.dailyChallengeBestScore)
                put(
                    "completedLevelScores",
                    JSONObject().apply {
                        state.completedLevelScores.forEach { (lv, acc) -> put(lv.toString(), acc) }
                    },
                )
                put("bookmarkedQuestionIds", JSONArray(state.bookmarkedQuestionIds.toList()))
                put("savedVocabWords", JSONArray(state.savedVocabWords.toList()))
                put("wrongQuestionIds", JSONArray(state.wrongQuestionIds.toList()))
                put(
                    "topicStats",
                    JSONObject().apply {
                        state.topicStats.forEach { (k, v) ->
                            put(
                                k,
                                JSONObject().apply {
                                    put("attempted", v.attempted)
                                    put("correct", v.correct)
                                },
                            )
                        }
                    },
                )
                put(
                    "dailyActivity",
                    JSONObject().apply {
                        state.dailyActivity.entries.sortedByDescending { it.key }.take(14).forEach { (k, v) ->
                            put(
                                k,
                                JSONObject().apply {
                                    put("attempted", v.attempted)
                                    put("correct", v.correct)
                                },
                            )
                        }
                    },
                )
                put(
                    "darkModeOverride",
                    when (state.darkModeOverride) {
                        true -> "dark"
                        false -> "light"
                        null -> "system"
                    },
                )
            }
            val tmp = File(context.filesDir, "vocab_master_progress_v1.json.tmp")
            tmp.writeText(root.toString(), Charsets.UTF_8)
            if (!tmp.renameTo(progressFile)) {
                progressFile.writeText(root.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }
}

/**
 * Lightweight on-device English pronunciation speaker powered by Android TextToSpeech.
 */
class VocabPronouncer(context: Context) {
    @Volatile
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.US
                    tts?.setSpeechRate(0.92f)
                    ready = true
                }
            }
        }
    }

    fun speak(word: String) {
        if (!ready || word.isBlank()) return
        runCatching {
            tts?.speak(word.trim(), TextToSpeech.QUEUE_FLUSH, null, "vocab_${word.hashCode()}")
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            ready = false
        }
    }
}
