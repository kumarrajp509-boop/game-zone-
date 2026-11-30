package com.example.mathmaster.engine

import com.example.mathmaster.model.MathCategory
import com.example.mathmaster.model.MathDifficulty
import com.example.mathmaster.model.MathQuestion
import kotlin.math.abs
import kotlin.random.Random

/**
 * Answer equivalence evaluator and lightweight fallback generator for Math Master.
 * Primary questions are served from the bundled 1,000-question JSON database via
 * [com.example.mathmaster.data.MathQuestionBankRepository].
 */
object MathQuestionGenerator {

    private var seq = 1L

    /**
     * Compares user input (from MCQ tap or direct numpad) against the canonical answer key.
     * Supports exact text answers (including Hindi/units like "171 और 228" or "45°"),
     * integers, decimals ("12.50" == "12.5"), fractions ("2/4" == "1/2" == "0.5"),
     * and symbols ("−15" == "-15", "₹250" == "250", "25%" == "25").
     */
    fun isAnswerEquivalent(rawInput: String, canonical: String): Boolean {
        val trimmedInput = rawInput.trim()
        val trimmedCanonical = canonical.trim()
        if (trimmedInput.isEmpty() || trimmedCanonical.isEmpty()) return false

        // Exact string match (handles Hindi/unit/text answers like "171 और 228", "60°", "₹450", etc.)
        if (trimmedInput.equals(trimmedCanonical, ignoreCase = true)) return true

        val normInput = normalizeMathText(trimmedInput)
        val normCanonical = normalizeMathText(trimmedCanonical)
        if (normInput == normCanonical) return true

        val inNum = parseNumericOrFraction(normInput)
        val canNum = parseNumericOrFraction(normCanonical)
        if (inNum != null && canNum != null) {
            return abs(inNum - canNum) <= 0.001
        }
        return false
    }

    private fun normalizeMathText(raw: String): String =
        raw.trim()
            .replace("−", "-")
            .replace("–", "-")
            .replace("₹", "")
            .replace("%", "")
            .replace(" ", "")

    private fun parseNumericOrFraction(s: String): Double? {
        if (s.isEmpty()) return null
        if ('/' in s) {
            val parts = s.split('/')
            if (parts.size != 2) return null
            val num = parts[0].toDoubleOrNull() ?: return null
            val den = parts[1].toDoubleOrNull() ?: return null
            if (den == 0.0) return null
            return num / den
        }
        return s.toDoubleOrNull()
    }

    /**
     * Emergency fallback generator used only if the bundled JSON bank has not finished loading.
     */
    fun generateFallback(
        category: MathCategory,
        difficulty: MathDifficulty,
        rng: Random = Random.Default,
    ): MathQuestion {
        val actualCat = if (category == MathCategory.MIXED) MathCategory.ADDITION else category
        val (min, max) = when (difficulty) {
            MathDifficulty.EASY -> 4 to 25
            MathDifficulty.MODERATE -> 20 to 120
            MathDifficulty.HARD -> 80 to 450
        }
        val a = rng.nextInt(min, max)
        val b = rng.nextInt(min, max)
        val ans = a + b
        val ansStr = ans.toString()
        val distractors = LinkedHashSet<String>()
        val offsets = listOf(-10, -3, -2, -1, 1, 2, 3, 5, 10).shuffled(rng)
        for (d in offsets) {
            if (distractors.size >= 3) break
            val cand = (ans + d).coerceAtLeast(1).toString()
            if (cand != ansStr) distractors.add(cand)
        }
        val options = (distractors.toList() + ansStr).shuffled(rng)
        return MathQuestion(
            id = "FB_${seq++}",
            category = actualCat,
            difficulty = difficulty,
            prompt = "$a + $b = ?",
            subLabel = "${actualCat.title} • ${difficulty.label}",
            correctAnswer = ansStr,
            options = options,
            correctOptionIndex = options.indexOf(ansStr),
            hint = "Add tens first, then ones.",
            explanation = "$a + $b = $ans",
        )
    }
}
