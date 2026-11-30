package com.example.mindninja.engine

import com.example.mindninja.model.MemoryStimulus
import com.example.mindninja.model.MindNinjaCatalog
import com.example.mindninja.model.NinjaCategory
import com.example.mindninja.model.NinjaDifficulty
import com.example.mindninja.model.NinjaQuestion
import com.example.mindninja.model.VisualSpec
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Procedural verified question generator for:
 * - All 20 Mathematics Games (#31-#50 + #111 Speed Calculation)
 * - Dynamic IQ & Logic (#16-#20, #23, #25-#28, #112 Ultimate IQ)
 * - Visual Intelligence Canvas specs (#30, #59, #66, #67, #70-#75)
 * - Two-Phase Memorize -> Recall challenges (#1-#4, #8-#10, #13-#15, #110)
 * - Special Ninja Mixes (#106-#108, #113-#115)
 */
object MindNinjaMathLogicEngine {

    private var seq = 1L

    fun generateQuestion(
        activityId: String,
        difficulty: NinjaDifficulty,
        rng: Random = Random.Default,
        usedIds: Set<String> = emptySet(),
    ): NinjaQuestion {
        val activity = MindNinjaCatalog.byId[activityId]
        val q = when (activityId) {
            // Memory Two-Phase Activities
            "number_memory" -> genNumberMemory(difficulty, rng, reverse = false)
            "reverse_memory" -> genNumberMemory(difficulty, rng, reverse = true)
            "picture_memory" -> genPictureMemory(difficulty, rng)
            "color_memory" -> genColorMemory(difficulty, rng)
            "word_memory" -> genWordMemory(difficulty, rng)
            "flash_memory" -> genFlashMemory(difficulty, rng)
            "face_memory" -> genFaceMemory(difficulty, rng)
            "object_memory" -> genObjectMemory(difficulty, rng)
            "short_term_memory" -> genShortLongMemory(difficulty, rng, isLong = false)
            "long_term_memory" -> genShortLongMemory(difficulty, rng, isLong = true)
            "master_memory_challenge" -> {
                val sub = listOf("number_memory", "reverse_memory", "color_memory", "face_memory", "flash_memory")[rng.nextInt(5)]
                generateQuestion(sub, difficulty, rng, usedIds).copy(activityId = activityId, category = NinjaCategory.SPECIAL_NINJA)
            }

            // Dynamic IQ & Logic
            "number_series" -> genNumberSeries(difficulty, rng)
            "letter_series" -> genLetterSeries(difficulty, rng)
            "missing_number" -> genMissingNumber(difficulty, rng)
            "coding_decoding" -> genCodingDecoding(difficulty, rng)
            "direction_test" -> genDirectionTest(difficulty, rng)
            "calendar_puzzle" -> genCalendarPuzzle(difficulty, rng)
            "clock_reasoning" -> genClockReasoning(difficulty, rng)
            "mathematical_logic" -> genMathLogic(difficulty, rng)
            "iq_test", "ultimate_iq_challenge" -> {
                val iqSubs = listOf("number_series", "letter_series", "missing_number", "coding_decoding", "clock_reasoning", "analogy_test", "odd_one_out")
                generateQuestion(iqSubs[rng.nextInt(iqSubs.size)], difficulty, rng, usedIds)
                    .copy(activityId = activityId, category = activity?.category ?: NinjaCategory.IQ_LOGIC)
            }
            "logical_reasoning" -> {
                val logSubs = listOf("direction_test", "calendar_puzzle", "blood_relation", "statement_conclusion", "mathematical_logic")
                generateQuestion(logSubs[rng.nextInt(logSubs.size)], difficulty, rng, usedIds)
                    .copy(activityId = activityId, category = NinjaCategory.IQ_LOGIC)
            }

            // All 20 Mathematics Games
            "addition_challenge" -> genAddition(difficulty, rng)
            "subtraction_challenge" -> genSubtraction(difficulty, rng)
            "multiplication_challenge" -> genMultiplication(difficulty, rng)
            "division_challenge" -> genDivision(difficulty, rng)
            "percentage_challenge" -> genPercentage(difficulty, rng)
            "fraction_challenge" -> genFraction(difficulty, rng)
            "decimal_challenge" -> genDecimal(difficulty, rng)
            "square_and_cube" -> genSquareCube(difficulty, rng)
            "square_root" -> genSquareRoot(difficulty, rng)
            "bodmas_challenge" -> genBodmas(difficulty, rng)
            "mental_maths", "rapid_calculation", "speed_calculation" -> {
                val ops = listOf("addition_challenge", "subtraction_challenge", "multiplication_challenge", "division_challenge", "bodmas_challenge", "percentage_challenge")
                generateQuestion(ops[rng.nextInt(ops.size)], difficulty, rng, usedIds)
                    .copy(activityId = activityId, category = activity?.category ?: NinjaCategory.MATHEMATICS)
            }
            "missing_operator" -> genMissingOperator(difficulty, rng)
            "math_puzzle" -> genMathPuzzle(difficulty, rng)
            "number_comparison" -> genNumberComparison(difficulty, rng)
            "multiplication_tables" -> genTables(difficulty, rng)
            "profit_and_loss" -> genProfitLoss(difficulty, rng)
            "ratio_and_proportion" -> genRatio(difficulty, rng)
            "simple_interest" -> genSimpleInterest(difficulty, rng)
            "compound_interest" -> genCompoundInterest(difficulty, rng)

            // Visual Canvas Intelligence
            "shape_recognition" -> genShapeRecognition(difficulty, rng, isMatching = false)
            "shape_matching" -> genShapeRecognition(difficulty, rng, isMatching = true)
            "color_recognition" -> genColorRecognition(difficulty, rng)
            "mirror_image" -> genMirrorOrRotation(difficulty, rng, isMirror = true)
            "rotation_challenge" -> genMirrorOrRotation(difficulty, rng, isMirror = false)
            "pattern_recognition", "figure_reasoning" -> genPatternMatrix(activityId, difficulty, rng)
            "image_completion" -> genImageCompletion(difficulty, rng)
            "spatial_awareness" -> genSpatialCube(difficulty, rng)
            "tangram_puzzle" -> genTangramQuestion(difficulty, rng)

            // Word & Language
            "word_scramble", "spelling_challenge", "vocabulary_test", "synonyms_antonyms",
            "missing_letters", "word_formation", "anagram_challenge", "guess_the_word",
            "sentence_formation", "english_quiz" -> MindNinjaQuestionBank.generateWordQuestion(activityId, difficulty, rng, usedIds)

            // Science & GK + Curated IQ/Puzzles
            "science_quiz", "physics_challenge", "chemistry_quiz", "biology_quiz",
            "general_knowledge", "geography_quiz", "history_quiz", "computer_knowledge",
            "world_facts", "brain_science_quiz", "odd_one_out", "analogy_test",
            "blood_relation", "statement_conclusion", "crossword_puzzle",
            "matchstick_puzzle", "chess_puzzle", "impossible_puzzle" -> {
                val cat = activity?.category ?: NinjaCategory.SCIENCE_GK
                MindNinjaQuestionBank.pickCuratedOrFallback(activityId, cat, difficulty, rng, usedIds)
            }

            // Cross-category Special Ninja Modes (#106, #107, #108, #113, #114, #115)
            else -> {
                val megaPool = listOf(
                    "addition_challenge", "multiplication_challenge", "bodmas_challenge", "percentage_challenge",
                    "number_series", "letter_series", "coding_decoding", "clock_reasoning", "direction_test",
                    "word_scramble", "vocabulary_test", "science_quiz", "physics_challenge", "computer_knowledge",
                    "brain_science_quiz", "shape_recognition", "spatial_awareness", "impossible_puzzle",
                )
                generateQuestion(megaPool[rng.nextInt(megaPool.size)], difficulty, rng, usedIds)
                    .copy(activityId = activityId, category = activity?.category ?: NinjaCategory.SPECIAL_NINJA)
            }
        }

        require(q.options.size == 4) { "Question ${q.id} must have 4 options" }
        require(q.options.distinct().size == 4) { "Duplicate options in ${q.id}: ${q.options}" }
        require(q.correctAnswer in q.options) { "Correct answer missing in ${q.id}: ${q.correctAnswer} not in ${q.options}" }
        return q
    }

    // ---- MEMORY STUDIO GENERATORS ----

    private fun genNumberMemory(diff: NinjaDifficulty, rng: Random, reverse: Boolean): NinjaQuestion {
        val len = when (diff) {
            NinjaDifficulty.BEGINNER -> 4
            NinjaDifficulty.EASY -> 5
            NinjaDifficulty.MODERATE -> 6
            NinjaDifficulty.HARD -> 7
            NinjaDifficulty.NINJA_MASTER -> 8
        }
        val digits = buildString {
            append(rng.nextInt(1, 10))
            repeat(len - 1) { append(rng.nextInt(0, 10)) }
        }
        val target = if (reverse) digits.reversed() else digits
        val distractors = LinkedHashSet<String>()
        while (distractors.size < 3) {
            val chars = target.toCharArray()
            val pos = rng.nextInt(chars.size)
            chars[pos] = ((chars[pos] - '0' + rng.nextInt(1, 9)) % 10 + '0'.code).toChar()
            val cand = String(chars)
            if (cand != target) distractors.add(cand)
        }
        val options = (distractors.toList() + target).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_NUM_${seq++}",
            activityId = if (reverse) "reverse_memory" else "number_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = if (reverse) "What was the EXACT REVERSE of the flashed number?" else "What was the EXACT number flashed?",
            options = options,
            correctAnswer = target,
            explanation = if (reverse) "Flashed '$digits' → reversed is '$target'." else "The exact flashed sequence was $digits.",
            hint = "It starts with '${target.first()}' and ends with '${target.last()}'.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus(
                header = if (reverse) "MEMORIZE (YOU WILL REVERSE IT!)" else "MEMORIZE THIS NUMBER",
                items = digits.map { it.toString() },
                displayMillis = diff.memoryShowMs,
            ),
        )
    }

    private fun genPictureMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val icons = listOf("🚀", "🐉", "💎", "⚡", "🦊", "🎯", "🌙", "🔥", "👑", "🛡️", "🌊", "🪐", "🎸", "🦋")
        val count = (3 + diff.ordinal).coerceAtMost(7)
        val shown = icons.shuffled(rng).take(count)
        val askMissing = rng.nextBoolean()
        return if (askMissing) {
            val notShown = icons.filter { it !in shown }.shuffled(rng)
            val answer = notShown.first()
            val distractors = shown.shuffled(rng).take(3)
            val options = (distractors + answer).shuffled(rng)
            NinjaQuestion(
                id = "MEM_PIC_${seq++}",
                activityId = "picture_memory",
                category = NinjaCategory.MEMORY,
                difficulty = diff,
                prompt = "Which picture was NOT in the flashed group?",
                options = options,
                correctAnswer = answer,
                explanation = "Flashed set was ${shown.joinToString(" ")}. $answer was never shown.",
                hint = "Recall the icons you clearly saw and eliminate them.",
                points = (110 * diff.scoreMultiplier).toInt(),
                timeLimitSeconds = diff.baseQuestionSeconds,
                memoryStimulus = MemoryStimulus("MEMORIZE THESE PICTURES", shown, displayMillis = diff.memoryShowMs),
            )
        } else {
            val pos = rng.nextInt(shown.size)
            val answer = shown[pos]
            val distractors = icons.filter { it != answer }.shuffled(rng).take(3)
            val options = (distractors + answer).shuffled(rng)
            NinjaQuestion(
                id = "MEM_PIC_${seq++}",
                activityId = "picture_memory",
                category = NinjaCategory.MEMORY,
                difficulty = diff,
                prompt = "Which picture was at position #${pos + 1}?",
                options = options,
                correctAnswer = answer,
                explanation = "Position #${pos + 1} in ${shown.joinToString(" ")} was $answer.",
                hint = "Trace the row from left to right up to slot #${pos + 1}.",
                points = (110 * diff.scoreMultiplier).toInt(),
                timeLimitSeconds = diff.baseQuestionSeconds,
                memoryStimulus = MemoryStimulus("MEMORIZE ORDER & PICTURES", shown, displayMillis = diff.memoryShowMs),
            )
        }
    }

    private fun genColorMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val palette = listOf(
            "Cyan" to 0xFF00E5FFL,
            "Purple" to 0xFFC048FFL,
            "Crimson" to 0xFFFF3B5CL,
            "Gold" to 0xFFFFD54FL,
            "Emerald" to 0xFF10D978L,
            "Orange" to 0xFFFF7A59L,
        )
        val count = (3 + diff.ordinal / 2).coerceAtMost(5)
        val picked = palette.shuffled(rng).take(count)
        val targetIdx = rng.nextInt(count)
        val answer = picked[targetIdx].first
        val distractors = palette.map { it.first }.filter { it != answer }.shuffled(rng).take(3)
        val options = (distractors + answer).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_COL_${seq++}",
            activityId = "color_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = "Which color appeared in slot #${targetIdx + 1}?",
            options = options,
            correctAnswer = answer,
            explanation = "The color order was ${picked.joinToString(" → ") { it.first }}. Slot #${targetIdx + 1} was $answer.",
            hint = "Recall the sequence from left to right.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus(
                header = "MEMORIZE THE COLOR ORDER",
                items = picked.mapIndexed { i, p -> "#${i + 1} ${p.first}" },
                colorHexes = picked.map { it.second },
                displayMillis = diff.memoryShowMs,
            ),
        )
    }

    private fun genWordMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val words = listOf("CYBER", "BLADE", "FOCUS", "SPARK", "ORBIT", "PULSE", "STORM", "ZENITH", "VORTEX", "MATRIX", "PRISM", "SHIELD")
        val count = (3 + diff.ordinal).coerceAtMost(6)
        val shown = words.shuffled(rng).take(count)
        val answer = words.first { it !in shown }
        val options = (shown.shuffled(rng).take(3) + answer).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_WORD_${seq++}",
            activityId = "word_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = "Which word was NOT in the flashed word list?",
            options = options,
            correctAnswer = answer,
            explanation = "Shown words: ${shown.joinToString(", ")}. '$answer' was not shown.",
            hint = "Three of these four words were just on screen.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus("MEMORIZE THESE WORDS", shown, displayMillis = diff.memoryShowMs),
        )
    }

    private fun genFlashMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val code = "${('A' + rng.nextInt(26))}${rng.nextInt(10, 99)}${('A' + rng.nextInt(26))}${rng.nextInt(1, 9)}"
        val distractors = LinkedHashSet<String>()
        while (distractors.size < 3) {
            val alt = "${('A' + rng.nextInt(26))}${rng.nextInt(10, 99)}${('A' + rng.nextInt(26))}${rng.nextInt(1, 9)}"
            if (alt != code) distractors.add(alt)
        }
        val options = (distractors.toList() + code).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_FLASH_${seq++}",
            activityId = "flash_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = "Recall the exact Flash Access Code!",
            options = options,
            correctAnswer = code,
            explanation = "The exact flashed access code was $code.",
            hint = "It begins with '${code.take(2)}'.",
            points = (120 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus("FLASH CODE — BLINK FAST!", listOf(code), displayMillis = (diff.memoryShowMs * 0.65).toLong().coerceAtLeast(1100L)),
        )
    }

    private fun genFaceMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val faces = listOf("🥷 Kenji", "👩‍🚀 Aria", "🧙‍♂️ Orion", "🕵️‍♀️ Maya", "👨‍🔬 Vikram", "👸 Zara", "🦸‍♂️ Leo", "🧝‍♀️ Kira")
        val count = (3 + diff.ordinal / 2).coerceAtMost(5)
        val shown = faces.shuffled(rng).take(count)
        val picked = shown[rng.nextInt(shown.size)]
        val (emoji, name) = picked.split(" ")
        val distractors = faces.map { it.split(" ")[1] }.filter { it != name }.shuffled(rng).take(3)
        val options = (distractors + name).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_FACE_${seq++}",
            activityId = "face_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = "What was the name of character $emoji ?",
            options = options,
            correctAnswer = name,
            explanation = "$emoji was introduced as $name.",
            hint = "The name starts with '${name.first()}'.",
            points = (115 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus("MEMORIZE FACES & NAMES", shown, displayMillis = diff.memoryShowMs + 600L),
        )
    }

    private fun genObjectMemory(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val objects = listOf("🔑 Key", "🧭 Compass", "📷 Camera", "🎒 Backpack", "⌚ Watch", "💡 Bulb", "🎧 Headset", "📱 Phone", "🧲 Magnet")
        val count = (4 + diff.ordinal / 2).coerceAtMost(6)
        val shown = objects.shuffled(rng).take(count)
        val answer = shown[rng.nextInt(shown.size)]
        val distractors = objects.filter { it !in shown }.shuffled(rng).take(3)
        val options = (distractors + answer).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_OBJ_${seq++}",
            activityId = "object_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = "Which ONE of these objects WAS on the tray?",
            options = options,
            correctAnswer = answer,
            explanation = "The tray contained: ${shown.joinToString(", ")}.",
            hint = "Look carefully at the emoji icon.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus("MEMORIZE EVERY OBJECT", shown, displayMillis = diff.memoryShowMs),
        )
    }

    private fun genShortLongMemory(diff: NinjaDifficulty, rng: Random, isLong: Boolean): NinjaQuestion {
        val city = listOf("Tokyo", "Kyoto", "Delhi", "Paris", "Cairo", "Oslo")[rng.nextInt(6)]
        val item = listOf("Emerald", "Katana", "Scroll", "Lantern", "Crown")[rng.nextInt(5)]
        val code = rng.nextInt(12, 98)
        val day = listOf("Monday", "Tuesday", "Thursday", "Friday", "Sunday")[rng.nextInt(5)]
        val items = listOf("City: $city", "Artifact: $item", "Code: #$code", "Day: $day")
        val askKind = rng.nextInt(3)
        val (prompt, answer, pool) = when (askKind) {
            0 -> Triple("Which CITY was in the Ninja briefing?", city, listOf("Tokyo", "Kyoto", "Delhi", "Paris", "Cairo", "Oslo"))
            1 -> Triple("Which ARTIFACT was mentioned in the briefing?", item, listOf("Emerald", "Katana", "Scroll", "Lantern", "Crown"))
            else -> Triple("Which DAY was scheduled in the briefing?", day, listOf("Monday", "Tuesday", "Thursday", "Friday", "Sunday"))
        }
        val distractors = pool.filter { it != answer }.shuffled(rng).take(3)
        val options = (distractors + answer).shuffled(rng)
        return NinjaQuestion(
            id = "MEM_SL_${seq++}",
            activityId = if (isLong) "long_term_memory" else "short_term_memory",
            category = NinjaCategory.MEMORY,
            difficulty = diff,
            prompt = prompt,
            options = options,
            correctAnswer = answer,
            explanation = "Briefing details were: ${items.joinToString(" • ")}.",
            hint = "Starts with '${answer.first()}'.",
            points = (115 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            memoryStimulus = MemoryStimulus(
                header = if (isLong) "STUDY ALL MISSION DETAILS" else "QUICK WORKING MEMORY BRIEF",
                items = items,
                displayMillis = if (isLong) diff.memoryShowMs + 1000L else diff.memoryShowMs,
            ),
        )
    }

    // ---- DYNAMIC IQ & LOGIC GENERATORS ----

    private fun genNumberSeries(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val pattern = when (diff) {
            NinjaDifficulty.BEGINNER -> 0
            NinjaDifficulty.EASY -> rng.nextInt(2)
            NinjaDifficulty.MODERATE -> rng.nextInt(3)
            else -> rng.nextInt(4)
        }
        val (terms, ans, exp) = when (pattern) {
            0 -> {
                val start = rng.nextInt(2, 18)
                val step = rng.nextInt(3, 12)
                val list = List(4) { start + it * step }
                Triple(list, start + 4 * step, "Constant difference +$step: ${list.last()} + $step = ${start + 4 * step}.")
            }
            1 -> {
                val start = rng.nextInt(2, 12)
                val d0 = rng.nextInt(2, 6)
                val list = mutableListOf(start)
                for (i in 1..3) list.add(list.last() + d0 + i * 2)
                val nextDiff = d0 + 8
                Triple(list, list.last() + nextDiff, "Increasing differences (+${d0 + 2}, +${d0 + 4}, +${d0 + 6}, +$nextDiff).")
            }
            2 -> {
                val base = rng.nextInt(2, 8)
                val list = List(4) { (base + it) * (base + it) }
                val next = (base + 4) * (base + 4)
                Triple(list, next, "Consecutive perfect squares: ${base}², ${base + 1}², ${base + 2}², ${base + 3}², ${base + 4}² = $next.")
            }
            else -> {
                val start = rng.nextInt(2, 7)
                val list = mutableListOf(start)
                repeat(3) { list.add(list.last() * 2 + 1) }
                val next = list.last() * 2 + 1
                Triple(list, next, "Each term = (previous × 2) + 1 → ${list.last()} × 2 + 1 = $next.")
            }
        }
        return buildIntQ("number_series", NinjaCategory.IQ_LOGIC, diff, "Find the next number:\n${terms.joinToString(", ")}, ?", ans, exp, "Inspect the gap between adjacent terms.", rng)
    }

    private fun genLetterSeries(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val step = when (diff) {
            NinjaDifficulty.BEGINNER -> rng.nextInt(1, 3)
            NinjaDifficulty.EASY -> rng.nextInt(2, 4)
            else -> rng.nextInt(3, 6)
        }
        val startIdx = rng.nextInt(0, 26 - step * 4)
        val seqChars = List(4) { ('A'.code + startIdx + it * step).toChar() }
        val ansChar = ('A'.code + startIdx + 4 * step).toChar().toString()
        val distractors = LinkedHashSet<String>()
        for (off in listOf(-2, -1, 1, 2, 3)) {
            if (distractors.size >= 3) break
            val code = ('A'.code + startIdx + 4 * step + off).coerceIn('A'.code, 'Z'.code)
            val s = code.toChar().toString()
            if (s != ansChar) distractors.add(s)
        }
        val options = (distractors.toList() + ansChar).shuffled(rng)
        return NinjaQuestion(
            id = "IQ_LET_${seq++}",
            activityId = "letter_series",
            category = NinjaCategory.IQ_LOGIC,
            difficulty = diff,
            prompt = "Find the next letter in the series:\n${seqChars.joinToString(", ")}, ?",
            options = options,
            correctAnswer = ansChar,
            explanation = "Each letter advances by +$step in the alphabet: ${seqChars.last()} + $step = $ansChar.",
            hint = "Count the exact alphabet positions between letters.",
            points = (105 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genMissingNumber(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val a1 = rng.nextInt(2, 10 + diff.ordinal * 4)
        val b1 = rng.nextInt(2, 10 + diff.ordinal * 3)
        val c1 = a1 * b1 + a1
        val a2 = rng.nextInt(2, 10 + diff.ordinal * 4)
        val b2 = rng.nextInt(2, 10 + diff.ordinal * 3)
        val c2 = a2 * b2 + a2
        val a3 = rng.nextInt(3, 11 + diff.ordinal * 3)
        val b3 = rng.nextInt(2, 9 + diff.ordinal * 2)
        val ans = a3 * b3 + a3
        val prompt = "Row 1: ($a1, $b1) → $c1\nRow 2: ($a2, $b2) → $c2\nRow 3: ($a3, $b3) → ?"
        return buildIntQ(
            "missing_number", NinjaCategory.IQ_LOGIC, diff, prompt, ans,
            "Rule: (First × Second) + First → ($a3 × $b3) + $a3 = $ans.",
            "Try multiplying the two numbers and adding the first.", rng,
        )
    }

    private fun genCodingDecoding(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val shift = when (diff) {
            NinjaDifficulty.BEGINNER -> 1
            NinjaDifficulty.EASY -> 2
            NinjaDifficulty.MODERATE -> 3
            else -> rng.nextInt(3, 6)
        }
        val words = listOf("MIND", "STAR", "GOLD", "CODE", "PLAY", "FIRE", "KING", "FAST")
        val sample = words[rng.nextInt(words.size)]
        val target = words.filter { it != sample }[rng.nextInt(words.size - 1)]
        fun encode(w: String, s: Int) = w.map { ('A'.code + ((it - 'A' + s) % 26)).toChar() }.joinToString("")
        val sampleEncoded = encode(sample, shift)
        val ans = encode(target, shift)
        val distractors = listOf(encode(target, shift + 1), encode(target, (shift + 25) % 26), encode(target, shift + 2))
            .filter { it != ans }.distinct().take(3)
        val options = (distractors + ans).shuffled(rng)
        return NinjaQuestion(
            id = "IQ_COD_${seq++}",
            activityId = "coding_decoding",
            category = NinjaCategory.IQ_LOGIC,
            difficulty = diff,
            prompt = "In a secret cipher, $sample is coded as $sampleEncoded.\nHow is $target coded?",
            options = options,
            correctAnswer = ans,
            explanation = "Every letter shifts forward by +$shift positions in the alphabet: $target → $ans.",
            hint = "Compare the first letter of $sample with ${sampleEncoded.first()}.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genDirectionTest(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val dirs = listOf("North", "East", "South", "West")
        val start = rng.nextInt(4)
        val turns = List(2 + diff.ordinal / 2) { if (rng.nextBoolean()) 1 else -1 }
        var cur = start
        val desc = turns.joinToString(", then ") { if (it == 1) "turns Right (90°)" else "turns Left (90°)" }
        turns.forEach { cur = (cur + it + 4) % 4 }
        val ans = dirs[cur]
        return NinjaQuestion(
            id = "IQ_DIR_${seq++}",
            activityId = "direction_test",
            category = NinjaCategory.IQ_LOGIC,
            difficulty = diff,
            prompt = "A Ninja faces ${dirs[start]}, $desc. Which direction is the Ninja facing now?",
            options = dirs.shuffled(rng),
            correctAnswer = ans,
            explanation = "Starting ${dirs[start]} and applying each 90° turn lands facing $ans.",
            hint = "Right = +90° clockwise (N→E→S→W), Left = −90° counter-clockwise.",
            points = (105 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genCalendarPuzzle(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val start = rng.nextInt(7)
        val offset = when (diff) {
            NinjaDifficulty.BEGINNER -> rng.nextInt(4, 15)
            NinjaDifficulty.EASY -> rng.nextInt(15, 35)
            NinjaDifficulty.MODERATE -> rng.nextInt(35, 80)
            else -> rng.nextInt(60, 150)
        }
        val ansIdx = (start + offset) % 7
        val ans = days[ansIdx]
        val distractors = days.filter { it != ans }.shuffled(rng).take(3)
        val options = (distractors + ans).shuffled(rng)
        return NinjaQuestion(
            id = "IQ_CAL_${seq++}",
            activityId = "calendar_puzzle",
            category = NinjaCategory.IQ_LOGIC,
            difficulty = diff,
            prompt = "If today is ${days[start]}, what day of the week will it be after $offset days?",
            options = options,
            correctAnswer = ans,
            explanation = "$offset ÷ 7 leaves remainder ${offset % 7}. ${days[start]} + ${offset % 7} days = $ans.",
            hint = "Divide $offset by 7 and add only the remainder!",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genClockReasoning(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val hour = rng.nextInt(1, 13)
        val minute = when (diff) {
            NinjaDifficulty.BEGINNER -> listOf(0, 30)[rng.nextInt(2)]
            NinjaDifficulty.EASY -> listOf(0, 15, 30, 45)[rng.nextInt(4)]
            else -> listOf(10, 20, 30, 40, 50)[rng.nextInt(5)]
        }
        val rawAngle = abs(30.0 * (hour % 12) - 5.5 * minute)
        val angle = minOf(rawAngle, 360.0 - rawAngle).roundToInt()
        val timeStr = "$hour:${minute.toString().padStart(2, '0')}"
        return buildIntQ(
            "clock_reasoning", NinjaCategory.IQ_LOGIC, diff,
            "What is the smaller angle (in degrees) between clock hands at $timeStr?",
            angle,
            "Formula: |30H − 5.5M| = |30×${hour % 12} − 5.5×$minute| → smaller angle = ${angle}°.",
            "Use |30 × Hour − 5.5 × Minute| and take min(θ, 360° − θ).", rng, suffix = "°",
        )
    }

    private fun genMathLogic(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val a = rng.nextInt(2, 9 + diff.ordinal * 3)
        val b = rng.nextInt(2, 9 + diff.ordinal * 3)
        val ans = a * a + b
        val s1a = rng.nextInt(2, 6)
        val s1b = rng.nextInt(2, 6)
        return buildIntQ(
            "mathematical_logic", NinjaCategory.IQ_LOGIC, diff,
            "If $s1a ★ $s1b = ${s1a * s1a + s1b} and 3 ★ 4 = 13, what is $a ★ $b ?",
            ans,
            "Operator rule: x ★ y = x² + y → $a² + $b = $ans.",
            "Square the first number, then add the second.", rng,
        )
    }

    // ---- 20 MATHEMATICS GAMES GENERATORS ----

    private fun genAddition(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val (lo, hi) = rangeFor(diff, 5 to 25, 18 to 85, 55 to 260, 150 to 780, 450 to 2400)
        val a = rng.nextInt(lo, hi)
        val b = rng.nextInt(lo, hi)
        return buildIntQ("addition_challenge", NinjaCategory.MATHEMATICS, diff, "$a + $b = ?", a + b, "$a + $b = ${a + b}.", "Add place values from left to right.", rng)
    }

    private fun genSubtraction(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val (lo, hi) = rangeFor(diff, 8 to 35, 25 to 95, 80 to 320, 220 to 900, 600 to 2600)
        val a = rng.nextInt(lo, hi)
        val b = rng.nextInt(lo / 2, a)
        return buildIntQ("subtraction_challenge", NinjaCategory.MATHEMATICS, diff, "$a − $b = ?", a - b, "$a − $b = ${a - b}.", "Subtract tens first, then adjust ones.", rng)
    }

    private fun genMultiplication(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val (aHi, bHi) = when (diff) {
            NinjaDifficulty.BEGINNER -> 10 to 9
            NinjaDifficulty.EASY -> 15 to 12
            NinjaDifficulty.MODERATE -> 25 to 16
            NinjaDifficulty.HARD -> 45 to 24
            NinjaDifficulty.NINJA_MASTER -> 75 to 35
        }
        val a = rng.nextInt(3, aHi)
        val b = rng.nextInt(3, bHi)
        return buildIntQ("multiplication_challenge", NinjaCategory.MATHEMATICS, diff, "$a × $b = ?", a * b, "$a × $b = ${a * b}.", "Split $b into tens + ones.", rng)
    }

    private fun genDivision(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val divisor = rng.nextInt(2, 8 + diff.ordinal * 5)
        val quotient = rng.nextInt(3, 12 + diff.ordinal * 14)
        val dividend = divisor * quotient
        return buildIntQ("division_challenge", NinjaCategory.MATHEMATICS, diff, "$dividend ÷ $divisor = ?", quotient, "$divisor × $quotient = $dividend, so $dividend ÷ $divisor = $quotient.", "Ask: $divisor times what equals $dividend?", rng)
    }

    private fun genPercentage(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val pct = listOf(10, 15, 20, 25, 30, 40, 50, 75)[rng.nextInt(if (diff.ordinal <= 1) 4 else 8)]
        val base = rng.nextInt(2, 10 + diff.ordinal * 8) * 20
        val ans = (base * pct) / 100
        return buildIntQ("percentage_challenge", NinjaCategory.MATHEMATICS, diff, "$pct% of $base = ?", ans, "($pct / 100) × $base = $ans.", "Find 10% = ${base / 10} first.", rng)
    }

    private fun genFraction(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val den = listOf(4, 6, 8, 10, 12)[rng.nextInt(if (diff.ordinal <= 1) 2 else 5)]
        val n1 = rng.nextInt(1, den)
        val n2 = rng.nextInt(1, den)
        val sumN = n1 + n2
        val g = gcd(sumN, den)
        val ans = if (den / g == 1) "${sumN / g}" else "${sumN / g}/${den / g}"
        val distractors = LinkedHashSet<String>()
        for (d in listOf(-2, -1, 1, 2, 3)) {
            if (distractors.size >= 3) break
            val cn = (sumN + d).coerceAtLeast(1)
            val cg = gcd(cn, den)
            val s = if (den / cg == 1) "${cn / cg}" else "${cn / cg}/${den / cg}"
            if (s != ans) distractors.add(s)
        }
        val options = (distractors.toList() + ans).shuffled(rng)
        return NinjaQuestion(
            id = "MATH_FRAC_${seq++}",
            activityId = "fraction_challenge",
            category = NinjaCategory.MATHEMATICS,
            difficulty = diff,
            prompt = "Simplify: $n1/$den + $n2/$den = ?",
            options = options,
            correctAnswer = ans,
            explanation = "($n1 + $n2)/$den = $sumN/$den → simplified = $ans.",
            hint = "Add the numerators over common denominator $den, then reduce.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genDecimal(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val a10 = rng.nextInt(12, 65 + diff.ordinal * 40)
        val b10 = rng.nextInt(11, 55 + diff.ordinal * 35)
        val sum10 = a10 + b10
        val ans = "${sum10 / 10}.${sum10 % 10}"
        val distractors = listOf(sum10 + 10, sum10 - 10, sum10 + 2).map { "${it / 10}.${abs(it % 10)}" }
            .filter { it != ans }.distinct().take(3)
        val options = (distractors + ans).shuffled(rng)
        return NinjaQuestion(
            id = "MATH_DEC_${seq++}",
            activityId = "decimal_challenge",
            category = NinjaCategory.MATHEMATICS,
            difficulty = diff,
            prompt = "${a10 / 10}.${a10 % 10} + ${b10 / 10}.${b10 % 10} = ?",
            options = options,
            correctAnswer = ans,
            explanation = "${a10 / 10}.${a10 % 10} + ${b10 / 10}.${b10 % 10} = $ans.",
            hint = "Add tenths first, carry over if ≥ 10.",
            points = (105 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genSquareCube(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val isCube = diff.ordinal >= 2 && rng.nextBoolean()
        return if (isCube) {
            val n = rng.nextInt(2, 7 + diff.ordinal * 2)
            buildIntQ("square_and_cube", NinjaCategory.MATHEMATICS, diff, "$n³ = ?", n * n * n, "$n × $n × $n = ${n * n * n}.", "Multiply $n² (${n * n}) by $n.", rng)
        } else {
            val n = rng.nextInt(4, 14 + diff.ordinal * 6)
            buildIntQ("square_and_cube", NinjaCategory.MATHEMATICS, diff, "$n² = ?", n * n, "$n × $n = ${n * n}.", "Multiply $n by itself.", rng)
        }
    }

    private fun genSquareRoot(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val root = rng.nextInt(3, 13 + diff.ordinal * 7)
        val sq = root * root
        return buildIntQ("square_root", NinjaCategory.MATHEMATICS, diff, "√$sq = ?", root, "$root × $root = $sq, so √$sq = $root.", "Look at the last digit of $sq.", rng)
    }

    private fun genBodmas(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val a = rng.nextInt(3, 12 + diff.ordinal * 5)
        val b = rng.nextInt(2, 8 + diff.ordinal * 3)
        val c = rng.nextInt(2, 7 + diff.ordinal * 2)
        val ans = a + b * c
        return buildIntQ("bodmas_challenge", NinjaCategory.MATHEMATICS, diff, "$a + $b × $c = ?", ans, "Multiply first: $b × $c = ${b * c}, then $a + ${b * c} = $ans.", "BODMAS: Multiplication before Addition!", rng)
    }

    private fun genMissingOperator(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val ops = listOf("+", "−", "×", "÷")
        val choice = rng.nextInt(4)
        val (a, b, res, op) = when (choice) {
            0 -> {
                val x = rng.nextInt(6, 25 + diff.ordinal * 15)
                val y = rng.nextInt(4, 20 + diff.ordinal * 10)
                listOf(x, y, x + y, "+")
            }
            1 -> {
                val x = rng.nextInt(15, 45 + diff.ordinal * 20)
                val y = rng.nextInt(3, x - 2)
                listOf(x, y, x - y, "−")
            }
            2 -> {
                val x = rng.nextInt(3, 12 + diff.ordinal * 4)
                val y = rng.nextInt(3, 10 + diff.ordinal * 3)
                listOf(x, y, x * y, "×")
            }
            else -> {
                val y = rng.nextInt(2, 9 + diff.ordinal * 2)
                val q = rng.nextInt(3, 12 + diff.ordinal * 4)
                listOf(y * q, y, q, "÷")
            }
        }
        val ans = op.toString()
        return NinjaQuestion(
            id = "MATH_OP_${seq++}",
            activityId = "missing_operator",
            category = NinjaCategory.MATHEMATICS,
            difficulty = diff,
            prompt = "Find the missing operator:\n$a  ?  $b  =  $res",
            options = ops.shuffled(rng),
            correctAnswer = ans,
            explanation = "$a $ans $b = $res.",
            hint = "Check whether the result is larger or smaller than $a.",
            points = (100 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genMathPuzzle(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val x = rng.nextInt(3, 12 + diff.ordinal * 6)
        val k = rng.nextInt(2, 5 + diff.ordinal)
        val c = rng.nextInt(4, 25)
        val rhs = k * x + c
        return buildIntQ("math_puzzle", NinjaCategory.MATHEMATICS, diff, "Solve for x:\n${k}x + $c = $rhs", x, "${k}x = $rhs − $c = ${rhs - c} → x = $x.", "Subtract $c from $rhs, then divide by $k.", rng)
    }

    private fun genNumberComparison(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val base = rng.nextInt(20, 60 + diff.ordinal * 25)
        val e1 = "$base + ${rng.nextInt(5, 18)}" to (base + 12) // compute exact below
        val a1 = rng.nextInt(15, 45 + diff.ordinal * 20); val b1 = rng.nextInt(5, 25)
        val a2 = rng.nextInt(4, 12 + diff.ordinal * 3); val b2 = rng.nextInt(4, 10 + diff.ordinal * 2)
        val a3 = rng.nextInt(40, 95 + diff.ordinal * 30); val b3 = rng.nextInt(5, 25)
        val a4 = rng.nextInt(5, 11 + diff.ordinal * 2)
        val items = listOf(
            "$a1 + $b1" to (a1 + b1),
            "$a2 × $b2" to (a2 * b2),
            "$a3 − $b3" to (a3 - b3),
            "$a4²" to (a4 * a4),
        ).distinctBy { it.second }
        if (items.size < 4) return genAddition(diff, rng).copy(activityId = "number_comparison")
        val winner = items.maxBy { it.second }
        return NinjaQuestion(
            id = "MATH_CMP_${seq++}",
            activityId = "number_comparison",
            category = NinjaCategory.MATHEMATICS,
            difficulty = diff,
            prompt = "Which expression has the LARGEST value?",
            options = items.map { it.first }.shuffled(rng),
            correctAnswer = winner.first,
            explanation = "Values: ${items.joinToString(", ") { "${it.first}=${it.second}" }}. Largest is ${winner.first} (${winner.second}).",
            hint = "Estimate each expression rapidly.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun genTables(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val t = rng.nextInt(2 + diff.ordinal * 3, 12 + diff.ordinal * 4)
        val m = rng.nextInt(2, 11 + diff.ordinal * 2)
        return buildIntQ("multiplication_tables", NinjaCategory.MATHEMATICS, diff, "$t × $m = ?", t * m, "$t times $m = ${t * m}.", "Skip-count by $t.", rng)
    }

    private fun genProfitLoss(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val cp = rng.nextInt(2, 12 + diff.ordinal * 6) * 50
        val pct = listOf(10, 20, 25, 30)[rng.nextInt(4)]
        val sp = cp + (cp * pct) / 100
        return buildIntQ("profit_and_loss", NinjaCategory.MATHEMATICS, diff, "Cost Price = ₹$cp, Profit = $pct%.\nFind Selling Price (₹):", sp, "Profit = $pct% of $cp = ₹${(cp * pct) / 100}. SP = ₹$sp.", "SP = CP + (Profit% × CP).", rng, prefix = "₹")
    }

    private fun genRatio(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val r1 = rng.nextInt(2, 6)
        val r2 = rng.nextInt(2, 7)
        val unit = rng.nextInt(4, 15 + diff.ordinal * 8)
        val total = (r1 + r2) * unit
        val larger = maxOf(r1, r2) * unit
        return buildIntQ("ratio_and_proportion", NinjaCategory.MATHEMATICS, diff, "Divide $total in the ratio $r1:$r2.\nWhat is the larger share?", larger, "Total parts = ${r1 + r2}. 1 part = $unit. Larger share = ${maxOf(r1, r2)} × $unit = $larger.", "Divide $total by (${r1} + ${r2}) first.", rng)
    }

    private fun genSimpleInterest(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val p = rng.nextInt(2, 10 + diff.ordinal * 5) * 200
        val r = listOf(5, 8, 10, 12)[rng.nextInt(4)]
        val t = rng.nextInt(2, 5)
        val si = (p * r * t) / 100
        return buildIntQ("simple_interest", NinjaCategory.MATHEMATICS, diff, "P = ₹$p, R = $r%, T = $t yrs.\nFind Simple Interest:", si, "SI = ($p × $r × $t) / 100 = ₹$si.", "Use SI = (P × R × T) ÷ 100.", rng, prefix = "₹")
    }

    private fun genCompoundInterest(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val p = listOf(1000, 2000, 4000, 5000)[rng.nextInt(4)]
        val r = listOf(10, 20)[rng.nextInt(2)]
        val t = 2
        val amount = (p * (1.0 + r / 100.0).pow(t)).roundToInt()
        val ci = amount - p
        return buildIntQ("compound_interest", NinjaCategory.MATHEMATICS, diff, "P = ₹$p, R = $r% p.a., T = 2 yrs.\nFind Compound Interest:", ci, "A = $p × (1 + $r/100)² = ₹$amount → CI = ₹$amount − ₹$p = ₹$ci.", "Compound 2 years: add $r% to Year 1 total for Year 2.", rng, prefix = "₹")
    }

    // ---- VISUAL INTELLIGENCE CANVAS GENERATORS ----

    private fun genShapeRecognition(diff: NinjaDifficulty, rng: Random, isMatching: Boolean): NinjaQuestion {
        val shapes = listOf(
            3 to "Triangle (3 sides)",
            4 to "Square / Diamond (4 sides)",
            5 to "Pentagon (5 sides)",
            6 to "Hexagon (6 sides)",
            7 to "Heptagon (7 sides)",
            8 to "Octagon (8 sides)",
        )
        val picked = shapes[rng.nextInt(shapes.size)]
        val distractors = shapes.filter { it.first != picked.first }.shuffled(rng).take(3).map { it.second }
        val options = (distractors + picked.second).shuffled(rng)
        return NinjaQuestion(
            id = "VIS_SHP_${seq++}",
            activityId = if (isMatching) "shape_matching" else "shape_recognition",
            category = NinjaCategory.VISUAL,
            difficulty = diff,
            prompt = if (isMatching) "Match the exact glowing neon polygon shown above:" else "Identify the geometric polygon rendered on the scanner:",
            options = options,
            correctAnswer = picked.second,
            explanation = "Counting its vertices shows exactly ${picked.first} equal sides → ${picked.second}.",
            hint = "Count the glowing corners clockwise.",
            points = (105 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            visualSpec = VisualSpec(kind = "SHAPE", shapeSides = picked.first, primaryColorHex = 0xFF00E5FFL),
        )
    }

    private fun genColorRecognition(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val palette = listOf(
            "Electric Cyan" to 0xFF00E5FFL,
            "Neon Violet" to 0xFFC048FFL,
            "Crimson Red" to 0xFFFF3B5CL,
            "Solar Gold" to 0xFFFFD54FL,
            "Matrix Emerald" to 0xFF10D978L,
            "Plasma Orange" to 0xFFFF7A59L,
        )
        val oddIdx = rng.nextInt(4)
        val base = palette[rng.nextInt(palette.size)]
        val alt = palette.filter { it.first != base.first }[rng.nextInt(palette.size - 1)]
        val answer = "Swatch #${oddIdx + 1}"
        return NinjaQuestion(
            id = "VIS_COL_${seq++}",
            activityId = "color_recognition",
            category = NinjaCategory.VISUAL,
            difficulty = diff,
            prompt = "Spot the ONE swatch with a different shade/color:",
            options = listOf("Swatch #1", "Swatch #2", "Swatch #3", "Swatch #4"),
            correctAnswer = answer,
            explanation = "Swatch #${oddIdx + 1} differs from the other three identical swatches.",
            hint = "Scan all 4 neon color blocks side-by-side.",
            points = (105 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            visualSpec = VisualSpec(
                kind = "COLOR_SHADE",
                primaryData = listOf(oddIdx, diff.levelNumber),
                primaryColorHex = base.second,
                secondaryColorHex = alt.second,
            ),
        )
    }

    private fun genMirrorOrRotation(diff: NinjaDifficulty, rng: Random, isMirror: Boolean): NinjaQuestion {
        // 3x3 lit cells -> mirror horizontally OR rotate 90° clockwise; ask which cell index (1..9) is lit in the result!
        val baseCells = (0 until 9).toList().shuffled(rng).take(3)
        val transformed = baseCells.map { idx ->
            val r = idx / 3
            val c = idx % 3
            if (isMirror) r * 3 + (2 - c) else c * 3 + (2 - r)
        }.sorted()
        val ansStr = transformed.map { it + 1 }.joinToString(", ")
        val distractors = LinkedHashSet<String>()
        while (distractors.size < 3) {
            val fake = (1..9).toList().shuffled(rng).take(3).sorted().joinToString(", ")
            if (fake != ansStr) distractors.add(fake)
        }
        val options = (distractors.toList() + ansStr).shuffled(rng)
        return NinjaQuestion(
            id = "VIS_MR_${seq++}",
            activityId = if (isMirror) "mirror_image" else "rotation_challenge",
            category = NinjaCategory.VISUAL,
            difficulty = diff,
            prompt = if (isMirror) {
                "Flip the 3×3 grid HORIZONTALLY (left ↔ right). Which cell numbers (1–9) are lit?"
            } else {
                "Rotate the 3×3 grid 90° CLOCKWISE. Which cell numbers (1–9) are lit?"
            },
            options = options,
            correctAnswer = ansStr,
            explanation = if (isMirror) {
                "Left column (1,4,7) swaps with right column (3,6,9) → lit cells: $ansStr."
            } else {
                "90° clockwise maps (row, col) → (col, 2−row) → lit cells: $ansStr."
            },
            hint = "Track just the top-most lit cell first to eliminate wrong answers.",
            points = (115 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            visualSpec = VisualSpec(
                kind = if (isMirror) "MIRROR_GRID" else "ROTATE_GRID",
                primaryData = baseCells,
                angleDegrees = if (isMirror) 0 else 90,
            ),
        )
    }

    private fun genPatternMatrix(activityId: String, diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val start = rng.nextInt(1, 5)
        val step = rng.nextInt(1, 3)
        val counts = listOf(start, start + step, start + 2 * step)
        val nextCount = (start + 3 * step).coerceAtMost(9)
        return buildIntQ(
            activityId,
            if (activityId == "figure_reasoning") NinjaCategory.IQ_LOGIC else NinjaCategory.VISUAL,
            diff,
            "Each grid adds +$step glowing nodes. How many lit nodes appear in Frame #4?",
            nextCount,
            "Frames show ${counts.joinToString(" → ")} → $nextCount glowing nodes.",
            "Count the lit squares in Frame 1, 2, and 3.", rng,
        ).copy(visualSpec = VisualSpec(kind = "PATTERN_GRID", primaryData = counts))
    }

    private fun genImageCompletion(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        // Symmetric 3x3 cross/corners/diagonal missing 1 cell
        val templates = listOf(
            Triple(listOf(0, 2, 6), 8, "Four-corner symmetry requires cell #9 (bottom-right)."),
            Triple(listOf(1, 3, 5), 7, "Plus-cross symmetry requires cell #8 (bottom-center)."),
            Triple(listOf(0, 4), 8, "Main diagonal symmetry requires cell #9."),
            Triple(listOf(2, 4), 6, "Anti-diagonal symmetry requires cell #7."),
        )
        val (lit, missingZeroIdx, exp) = templates[rng.nextInt(templates.size)]
        val ans = "Cell #${missingZeroIdx + 1}"
        val distractors = (0 until 9).filter { it != missingZeroIdx && it !in lit }.shuffled(rng).take(3).map { "Cell #${it + 1}" }
        val options = (distractors + ans).shuffled(rng)
        return NinjaQuestion(
            id = "VIS_CMP_${seq++}",
            activityId = "image_completion",
            category = NinjaCategory.VISUAL,
            difficulty = diff,
            prompt = "Which cell completes the exact symmetric pattern?",
            options = options,
            correctAnswer = ans,
            explanation = exp,
            hint = "Look for left-right and top-bottom balance.",
            points = (110 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
            visualSpec = VisualSpec(kind = "COMPLETION_GRID", primaryData = lit, secondaryData = listOf(missingZeroIdx)),
        )
    }

    private fun genSpatialCube(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val cols = listOf(
            rng.nextInt(1, 3 + diff.ordinal),
            rng.nextInt(1, 4 + diff.ordinal),
            rng.nextInt(1, 3 + diff.ordinal),
        )
        val total = cols.sum()
        return buildIntQ(
            "spatial_awareness", NinjaCategory.VISUAL, diff,
            "Count the TOTAL 3D neon blocks stacked in all 3 towers above:",
            total,
            "Tower heights are ${cols.joinToString(" + ")} = $total total blocks.",
            "Sum the height of each column from left to right.", rng,
        ).copy(visualSpec = VisualSpec(kind = "SPATIAL_CUBE", primaryData = cols))
    }

    private fun genTangramQuestion(diff: NinjaDifficulty, rng: Random): NinjaQuestion {
        val baseArea = rng.nextInt(2, 6 + diff.ordinal * 2) * 4
        val halfTri = baseArea / 4
        return buildIntQ(
            "tangram_puzzle", NinjaCategory.PUZZLES, diff,
            "A classic square Tangram has total area $baseArea cm². Each of the 2 Large Triangles covers 1/4 of the square. Area of ONE Large Triangle?",
            halfTri,
            "1/4 of $baseArea cm² = $halfTri cm².",
            "Divide the total square area by 4.", rng, suffix = " cm²",
        ).copy(visualSpec = VisualSpec(kind = "SHAPE", shapeSides = 3, primaryColorHex = 0xFFFFB74DL))
    }

    // ---- HELPERS ----

    private fun buildIntQ(
        activityId: String,
        category: NinjaCategory,
        diff: NinjaDifficulty,
        prompt: String,
        answer: Int,
        explanation: String,
        hint: String,
        rng: Random,
        prefix: String = "",
        suffix: String = "",
    ): NinjaQuestion {
        val ansStr = "$prefix$answer$suffix"
        val distractors = LinkedHashSet<String>()
        val offsets = listOf(-12, -8, -5, -3, -2, -1, 1, 2, 3, 5, 8, 10, 15).shuffled(rng)
        for (o in offsets) {
            if (distractors.size >= 3) break
            val cand = (answer + o).coerceAtLeast(if (answer >= 0) 0 else answer - 20)
            val s = "$prefix$cand$suffix"
            if (s != ansStr) distractors.add(s)
        }
        var extra = 1
        while (distractors.size < 3) {
            distractors.add("$prefix${answer + 20 + extra++}$suffix")
        }
        val options = (distractors.toList() + ansStr).shuffled(rng)
        return NinjaQuestion(
            id = "GEN_${activityId}_${seq++}",
            activityId = activityId,
            category = category,
            difficulty = diff,
            prompt = prompt,
            options = options,
            correctAnswer = ansStr,
            explanation = explanation,
            hint = hint,
            points = (100 * diff.scoreMultiplier).toInt(),
            timeLimitSeconds = diff.baseQuestionSeconds,
        )
    }

    private fun rangeFor(
        diff: NinjaDifficulty,
        b: Pair<Int, Int>,
        e: Pair<Int, Int>,
        m: Pair<Int, Int>,
        h: Pair<Int, Int>,
        nm: Pair<Int, Int>,
    ) = when (diff) {
        NinjaDifficulty.BEGINNER -> b
        NinjaDifficulty.EASY -> e
        NinjaDifficulty.MODERATE -> m
        NinjaDifficulty.HARD -> h
        NinjaDifficulty.NINJA_MASTER -> nm
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }
}
