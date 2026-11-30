package com.example.mathmaster.data

import android.content.Context
import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathQuestion
import kotlin.random.Random

/**
 * Loads, validates, indexes, and serves the bundled 1,000-question Math Master database
 * from `assets/math_master_1000_questions.json` completely offline.
 *
 * Uses a zero-dependency RFC-8259 JSON parser so both Android runtime and JVM unit tests
 * parse and verify the exact same 1,000-question asset identically.
 */
class MathQuestionBankRepository(
    val allQuestions: List<MathQuestion>,
) {
    private val byCategory: Map<MathCategory, List<MathQuestion>> = allQuestions.groupBy { it.category }
    private val byDifficulty: Map<MathDifficulty, List<MathQuestion>> = allQuestions.groupBy { it.difficulty }
    private val byCategoryAndDifficulty: Map<Pair<MathCategory, MathDifficulty>, List<MathQuestion>> =
        allQuestions.groupBy { it.category to it.difficulty }

    val totalCount: Int get() = allQuestions.size

    fun countForDifficulty(difficulty: MathDifficulty): Int = byDifficulty[difficulty]?.size ?: 0

    fun countForCategory(category: MathCategory): Int =
        if (category == MathCategory.MIXED) allQuestions.size else (byCategory[category]?.size ?: 0)

    fun countFor(category: MathCategory, difficulty: MathDifficulty): Int =
        if (category == MathCategory.MIXED) {
            countForDifficulty(difficulty)
        } else {
            byCategoryAndDifficulty[category to difficulty]?.size ?: 0
        }

    /**
     * Builds a strictly non-repeating shuffled question deck for a session.
     * Priority order:
     * 1. Exact (category, difficulty) match (or all 25 topics at `difficulty` if MIXED).
     * 2. Remaining difficulties in the same `category` (when a user asks for a 50/100Q quiz on a 40-question single topic).
     * 3. Remaining questions of the selected `difficulty` from other topics.
     * 4. Remaining bank questions until `requestedCount` (capped at `allQuestions.size`) is met.
     */
    fun buildSessionDeck(
        category: MathCategory,
        difficulty: MathDifficulty,
        requestedCount: Int? = null,
        seed: Long = System.nanoTime(),
    ): List<MathQuestion> {
        if (allQuestions.isEmpty()) return emptyList()
        val rng = Random(seed)
        val seenIds = LinkedHashSet<String>()
        val deck = mutableListOf<MathQuestion>()

        fun appendShuffled(source: List<MathQuestion>) {
            val shuffled = source.shuffled(rng)
            for (q in shuffled) {
                if (seenIds.add(q.id)) {
                    deck.add(q)
                }
            }
        }

        val target = (requestedCount ?: allQuestions.size).coerceAtMost(allQuestions.size)

        if (category == MathCategory.MIXED) {
            appendShuffled(byDifficulty[difficulty].orEmpty())
            if (deck.size < target) {
                // Smoothly add neighboring difficulty tiers if target exceeds a single tier (e.g. >350)
                MathDifficulty.entries.filter { it != difficulty }.forEach { otherDiff ->
                    appendShuffled(byDifficulty[otherDiff].orEmpty())
                }
            }
        } else {
            // 1. Exact topic + exact difficulty
            appendShuffled(byCategoryAndDifficulty[category to difficulty].orEmpty())
            // 2. Same topic across other difficulties (keeps topic focus up to all 40 topic Qs)
            if (deck.size < target) {
                appendShuffled(byCategory[category].orEmpty())
            }
            // 3. Same difficulty across remaining topics (for 50Q / 100Q single-topic marathons)
            if (deck.size < target) {
                appendShuffled(byDifficulty[difficulty].orEmpty())
            }
            // 4. Full remaining bank
            if (deck.size < target) {
                appendShuffled(allQuestions)
            }
        }

        // Also randomize option presentation order? Keep exact validated options order from the JSON
        // so `correctOptionIndex` always stays 100% faithful to the imported database!
        return deck.take(target)
    }

    companion object {
        const val ASSET_FILENAME = "math_master_1000_questions.json"

        @Volatile
        private var cachedInstance: MathQuestionBankRepository? = null

        fun loadFromAssets(context: Context): MathQuestionBankRepository {
            cachedInstance?.let { return it }
            val rawJson = context.assets.open(ASSET_FILENAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseFromJsonString(rawJson)
            return MathQuestionBankRepository(parsed).also { cachedInstance = it }
        }

        fun parseFromJsonString(rawJson: String): List<MathQuestion> {
            val root = SimpleJsonParser(rawJson).parseValue()
            require(root is List<*>) { "Root JSON must be an array of questions" }

            val questions = ArrayList<MathQuestion>(root.size)
            val seenIds = HashSet<String>(root.size)

            for ((index, element) in root.withIndex()) {
                @Suppress("UNCHECKED_CAST")
                val obj = element as? Map<String, Any?>
                    ?: error("Question at index $index is not a JSON object")

                val id = (obj["id"] as? String)?.trim().orEmpty()
                val topicRaw = (obj["topic"] as? String)?.trim().orEmpty()
                val diffRaw = (obj["difficulty"] as? String)?.trim().orEmpty()
                val prompt = (obj["question"] as? String)?.trim().orEmpty()
                val answer = (obj["answer"] as? String)?.trim().orEmpty()
                val explanation = (obj["explanation"] as? String)?.trim().orEmpty()
                val optionsRaw = (obj["options"] as? List<*>)?.map { it.toString().trim() }.orEmpty()
                val correctOptionOneBased = (obj["correct_option"] as? Number)?.toInt() ?: -1

                require(id.isNotBlank()) { "Blank id at index $index" }
                require(seenIds.add(id)) { "Duplicate question id: $id" }

                val category = MathCategory.fromJsonTopic(topicRaw)
                    ?: error("Unknown topic '$topicRaw' for question $id")
                val difficulty = MathDifficulty.fromJsonDifficulty(diffRaw)
                    ?: error("Unknown difficulty '$diffRaw' for question $id")

                require(prompt.isNotBlank()) { "Blank prompt for question $id" }
                require(answer.isNotBlank()) { "Blank answer for question $id" }
                require(explanation.isNotBlank()) { "Blank explanation for question $id" }
                require(optionsRaw.size == 4) { "Question $id must have 4 options, got ${optionsRaw.size}" }
                require(correctOptionOneBased in 1..4) { "Invalid correct_option=$correctOptionOneBased for $id" }

                val zeroBasedIdx = correctOptionOneBased - 1
                require(optionsRaw[zeroBasedIdx] == answer) {
                    "Answer mismatch for $id: answer='$answer', options[$zeroBasedIdx]='${optionsRaw[zeroBasedIdx]}'"
                }

                questions.add(
                    MathQuestion(
                        id = id,
                        category = category,
                        difficulty = difficulty,
                        prompt = prompt,
                        subLabel = "${category.title} • ${difficulty.label}",
                        correctAnswer = answer,
                        options = optionsRaw,
                        correctOptionIndex = zeroBasedIdx,
                        hint = deriveSafeHint(category, explanation, answer),
                        explanation = explanation,
                    ),
                )
            }
            return questions
        }

        private fun deriveSafeHint(category: MathCategory, explanation: String, answer: String): String {
            // Give a genuine helpful step without revealing the exact final answer token directly
            val colonIdx = explanation.indexOf(':')
            if (colonIdx in 4..70) {
                val lead = explanation.substring(0, colonIdx).trim()
                if (lead.isNotBlank() && !lead.contains(answer)) {
                    return "Hint: $lead"
                }
            }
            return when (category) {
                MathCategory.ADDITION -> "Align place values and add step by step."
                MathCategory.SUBTRACTION -> "Subtract tens/hundreds first, then adjust ones."
                MathCategory.MULTIPLICATION -> "Break one factor into tens and ones to multiply cleanly."
                MathCategory.DIVISION -> "Check which multiple of the divisor equals the dividend."
                MathCategory.PERCENTAGE -> "Convert % to fraction (÷ 100) before multiplying."
                MathCategory.PROFIT_LOSS -> "Profit/Loss % is always calculated on Cost Price (CP)."
                MathCategory.RATIO_PROPORTION -> "Find the sum of ratio parts, then compute 1 unit value."
                MathCategory.AVERAGE -> "Average = Sum of all observations ÷ Total count."
                MathCategory.SIMPLE_INTEREST -> "Use SI = (P × R × T) ÷ 100."
                MathCategory.COMPOUND_INTEREST -> "Use A = P(1 + R/100)^T and CI = A − P."
                MathCategory.HCF -> "Find the highest common factor dividing all numbers."
                MathCategory.LCM -> "Use prime factorization and take highest powers of each prime."
                MathCategory.FRACTIONS -> "Convert to a common denominator before combining numerators."
                MathCategory.DECIMALS -> "Align decimal points or count total decimal places."
                MathCategory.ALGEBRA -> "Isolate x by applying the inverse operation on both sides."
                MathCategory.GEOMETRY -> "Apply standard angle-sum or polygon/circle formulas."
                MathCategory.MENSURATION -> "Recall the exact area, perimeter, or volume formula for the shape."
                MathCategory.SPEED_TIME_DISTANCE -> "Remember: Distance = Speed × Time (check unit conversion!)."
                MathCategory.TIME_WORK -> "Add daily work rates (1/A + 1/B), then take the reciprocal."
                MathCategory.NUMBER_SERIES -> "Look at consecutive differences, ratios, squares, or alternating terms."
                MathCategory.PROBABILITY -> "Probability = Favourable outcomes ÷ Total outcomes."
                MathCategory.TRIGONOMETRY -> "Recall standard trig ratios for 0°, 30°, 45°, 60°, 90° and identities."
                MathCategory.BODMAS -> "Follow strict order: Brackets → Orders → Division/Multiplication → Addition/Subtraction."
                MathCategory.AGE_PROBLEMS -> "Set present ages with variables and write the ratio/sum equation."
                MathCategory.DATA_INTERPRETATION -> "Read the given table/values carefully and compute the exact percentage or ratio."
                MathCategory.MIXED -> "Break the problem into clear smaller steps."
            }
        }
    }
}

/**
 * Minimal, fast, RFC-8259 compliant JSON parser written in pure Kotlin.
 * Supports objects, arrays, UTF-8 / \uXXXX strings, numbers, booleans, and null.
 */
private class SimpleJsonParser(private val src: String) {
    private var pos = 0
    private val len = src.length

    fun parseValue(): Any? {
        skipWhitespace()
        if (pos >= len) error("Unexpected end of JSON input")
        return when (src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            '-', in '0'..'9' -> parseNumber()
            else -> error("Unexpected character '${src[pos]}' at index $pos")
        }
    }

    private fun parseObject(): Map<String, Any?> {
        expect('{')
        skipWhitespace()
        val map = LinkedHashMap<String, Any?>()
        if (peek('}')) {
            pos++
            return map
        }
        while (true) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            expect(':')
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            if (peek('}')) {
                pos++
                return map
            }
            expect(',')
        }
    }

    private fun parseArray(): List<Any?> {
        expect('[')
        skipWhitespace()
        val list = ArrayList<Any?>()
        if (peek(']')) {
            pos++
            return list
        }
        while (true) {
            list.add(parseValue())
            skipWhitespace()
            if (peek(']')) {
                pos++
                return list
            }
            expect(',')
        }
    }

    private fun parseString(): String {
        expect('"')
        val sb = StringBuilder()
        while (pos < len) {
            val ch = src[pos++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= len) error("Unterminated escape sequence")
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
                            if (pos + 4 > len) error("Incomplete unicode escape at $pos")
                            val hex = src.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> error("Invalid escape '\\$esc' at index $pos")
                    }
                }
                else -> sb.append(ch)
            }
        }
        error("Unterminated JSON string")
    }

    private fun parseNumber(): Number {
        val start = pos
        if (src[pos] == '-') pos++
        while (pos < len && src[pos] in '0'..'9') pos++
        var isFloat = false
        if (pos < len && src[pos] == '.') {
            isFloat = true
            pos++
            while (pos < len && src[pos] in '0'..'9') pos++
        }
        if (pos < len && (src[pos] == 'e' || src[pos] == 'E')) {
            isFloat = true
            pos++
            if (pos < len && (src[pos] == '+' || src[pos] == '-')) pos++
            while (pos < len && src[pos] in '0'..'9') pos++
        }
        val token = src.substring(start, pos)
        return if (isFloat) token.toDouble() else token.toLong()
    }

    private fun parseLiteral(expected: String, value: Any?): Any? {
        if (!src.startsWith(expected, pos)) {
            error("Expected '$expected' at index $pos")
        }
        pos += expected.length
        return value
    }

    private fun skipWhitespace() {
        while (pos < len) {
            when (src[pos]) {
                ' ', '\n', '\r', '\t' -> pos++
                else -> return
            }
        }
    }

    private fun peek(c: Char): Boolean = pos < len && src[pos] == c

    private fun expect(c: Char) {
        if (pos >= len || src[pos] != c) {
            error("Expected '$c' at index $pos")
        }
        pos++
    }
}
