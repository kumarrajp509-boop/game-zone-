package com.example.periodictable.engine

import com.example.periodictable.model.ChemQuizDifficulty
import com.example.periodictable.model.ChemQuizQuestion
import com.example.periodictable.model.ChemQuizTopic
import com.example.periodictable.model.ChemicalElement
import com.example.periodictable.model.ElementBroadClass
import kotlin.random.Random

object ChemistryQuizGenerator {

    private val specificTopics = listOf(
        ChemQuizTopic.ATOMIC_NUMBER,
        ChemQuizTopic.SYMBOL,
        ChemQuizTopic.ELEMENT_NAME,
        ChemQuizTopic.CLASSIFICATION,
        ChemQuizTopic.USES,
        ChemQuizTopic.ELECTRON_CONFIG,
    )

    fun generateQuiz(
        elements: List<ChemicalElement>,
        difficulty: ChemQuizDifficulty,
        topic: ChemQuizTopic,
        count: Int = difficulty.questionCount,
        seed: Long = System.nanoTime(),
    ): List<ChemQuizQuestion> {
        if (elements.size < 4) return emptyList()
        val rng = Random(seed)

        val eligiblePool = elements.filter { it.atomicNumber <= difficulty.maxAtomicNumber }
            .ifEmpty { elements }
            .shuffled(rng)

        val result = ArrayList<ChemQuizQuestion>(count)
        val usedKeys = HashSet<String>()
        var poolIndex = 0
        var attempts = 0
        val maxAttempts = count * 12

        while (result.size < count && attempts < maxAttempts) {
            attempts++
            val chosenTopic = if (topic == ChemQuizTopic.MIXED) {
                specificTopics[(result.size + rng.nextInt(specificTopics.size)) % specificTopics.size]
            } else {
                topic
            }

            val element = eligiblePool[poolIndex % eligiblePool.size]
            poolIndex++

            val key = "${element.atomicNumber}_${chosenTopic.name}"
            if (key in usedKeys) continue

            val question = buildQuestion(
                element = element,
                topic = chosenTopic,
                pool = eligiblePool,
                allElements = elements,
                rng = rng,
                index = result.size + 1,
            )
            if (question != null && question.options.size == 4 && question.options.distinct().size == 4) {
                usedKeys.add(key)
                result.add(question)
            }
        }
        return result
    }

    fun generateDailyChallenge(
        elements: List<ChemicalElement>,
        dateKey: String,
    ): List<ChemQuizQuestion> {
        val seed = dateKey.fold(1125899906842597L) { acc, c -> acc * 31L + c.code }
        return generateQuiz(
            elements = elements,
            difficulty = ChemQuizDifficulty.MODERATE,
            topic = ChemQuizTopic.MIXED,
            count = 15,
            seed = seed,
        )
    }

    private fun buildQuestion(
        element: ChemicalElement,
        topic: ChemQuizTopic,
        pool: List<ChemicalElement>,
        allElements: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion? {
        return when (topic) {
            ChemQuizTopic.ATOMIC_NUMBER -> buildAtomicNumberQuestion(element, pool, rng, index)
            ChemQuizTopic.SYMBOL -> buildSymbolQuestion(element, pool, rng, index)
            ChemQuizTopic.ELEMENT_NAME -> buildNameQuestion(element, pool, rng, index)
            ChemQuizTopic.CLASSIFICATION -> buildClassificationQuestion(element, rng, index)
            ChemQuizTopic.USES -> buildUsesQuestion(element, pool, allElements, rng, index)
            ChemQuizTopic.ELECTRON_CONFIG -> buildElectronConfigQuestion(element, pool, rng, index)
            ChemQuizTopic.MIXED -> buildSymbolQuestion(element, pool, rng, index)
        }
    }

    private fun buildAtomicNumberQuestion(
        el: ChemicalElement,
        pool: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion {
        val distractors = pickNearbyNumbers(el.atomicNumber, pool.maxOf { it.atomicNumber }, rng)
        val (options, correctIdx) = shuffleOptions(el.atomicNumber.toString(), distractors.map { it.toString() }, rng)
        return ChemQuizQuestion(
            id = "q_z_${el.atomicNumber}_$index",
            elementAtomicNumber = el.atomicNumber,
            topic = ChemQuizTopic.ATOMIC_NUMBER,
            promptEn = "What is the Atomic Number of ${el.nameEn} (${el.symbol})?",
            promptHi = "${el.nameHi} (${el.symbol}) की परमाणु संख्या क्या है?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "${el.nameEn} (${el.symbol}) has Atomic Number ${el.atomicNumber}, sits in Group ${el.group}, Period ${el.period} (${el.block}-block).",
            explanationHi = "${el.nameHi} (${el.symbol}) की परमाणु संख्या ${el.atomicNumber} है। यह वर्ग ${el.group}, आवर्त ${el.period} (${el.block}-ब्लॉक) में स्थित है।",
        )
    }

    private fun buildSymbolQuestion(
        el: ChemicalElement,
        pool: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion {
        val distractors = pool
            .filter { it.atomicNumber != el.atomicNumber && it.symbol != el.symbol }
            .shuffled(rng)
            .take(3)
            .map { it.symbol }
        val (options, correctIdx) = shuffleOptions(el.symbol, distractors, rng)
        return ChemQuizQuestion(
            id = "q_sym_${el.atomicNumber}_$index",
            elementAtomicNumber = el.atomicNumber,
            topic = ChemQuizTopic.SYMBOL,
            promptEn = "What is the chemical symbol of ${el.nameEn}?",
            promptHi = "${el.nameHi} का रासायनिक प्रतीक क्या है?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "The symbol of ${el.nameEn} is '${el.symbol}' (Atomic Number ${el.atomicNumber}, Mass ${el.atomicMass}).",
            explanationHi = "${el.nameHi} का रासायनिक प्रतीक '${el.symbol}' है (परमाणु संख्या ${el.atomicNumber}, द्रव्यमान ${el.atomicMass})।",
        )
    }

    private fun buildNameQuestion(
        el: ChemicalElement,
        pool: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion {
        val distractors = pool
            .filter { it.atomicNumber != el.atomicNumber }
            .shuffled(rng)
            .take(3)
            .map { "${it.nameEn} (${it.nameHi})" }
        val correctText = "${el.nameEn} (${el.nameHi})"
        val (options, correctIdx) = shuffleOptions(correctText, distractors, rng)
        return ChemQuizQuestion(
            id = "q_name_${el.atomicNumber}_$index",
            elementAtomicNumber = el.atomicNumber,
            topic = ChemQuizTopic.ELEMENT_NAME,
            promptEn = "Which element has the symbol '${el.symbol}' and Atomic Number ${el.atomicNumber}?",
            promptHi = "प्रतीक '${el.symbol}' और परमाणु संख्या ${el.atomicNumber} वाला तत्व कौन सा है?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "'${el.symbol}' stands for ${el.nameEn} (${el.nameHi}), a ${el.category.labelEn} in Period ${el.period}.",
            explanationHi = "'${el.symbol}' का पूरा नाम ${el.nameHi} (${el.nameEn}) है। यह ${el.category.labelHi} श्रेणी का तत्व है।",
        )
    }

    private fun buildClassificationQuestion(
        el: ChemicalElement,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion {
        val allChoices = listOf(
            "Metal (धातु)",
            "Non-metal (अधातु)",
            "Metalloid (उपधातु)",
            "Noble Gas (अक्रिय गैस)",
        )
        val correctLabel = when {
            el.category == com.example.periodictable.model.ElementCategory.NOBLE_GAS -> "Noble Gas (अक्रिय गैस)"
            el.broadClass == ElementBroadClass.METAL -> "Metal (धातु)"
            el.broadClass == ElementBroadClass.METALLOID -> "Metalloid (उपधातु)"
            else -> "Non-metal (अधातु)"
        }
        val distractors = allChoices.filter { it != correctLabel }
        val (options, correctIdx) = shuffleOptions(correctLabel, distractors, rng)
        return ChemQuizQuestion(
            id = "q_cls_${el.atomicNumber}_$index",
            elementAtomicNumber = el.atomicNumber,
            topic = ChemQuizTopic.CLASSIFICATION,
            promptEn = "How is ${el.nameEn} (${el.symbol}, Z=${el.atomicNumber}) classified?",
            promptHi = "${el.nameHi} (${el.symbol}, Z=${el.atomicNumber}) किस श्रेणी में आता है?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "${el.nameEn} belongs to ${el.category.labelEn} (${el.broadClass.labelEn}) and is ${el.physicalState.labelEn} at room temperature.",
            explanationHi = "${el.nameHi} एक ${el.category.labelHi} (${el.broadClass.labelHi}) है और सामान्य ताप पर ${el.physicalState.labelHi} अवस्था में रहता है।",
        )
    }

    private fun buildUsesQuestion(
        el: ChemicalElement,
        pool: List<ChemicalElement>,
        allElements: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion? {
        // Avoid synthetic superheavy elements with no practical everyday uses for uses-based questions
        val candidate = if (el.atomicNumber > 98 || el.usesEn.startsWith("Strictly", ignoreCase = true) || el.usesEn.startsWith("Purely", ignoreCase = true)) {
            pool.firstOrNull { it.atomicNumber <= 95 && !it.usesEn.startsWith("Strictly", ignoreCase = true) }
                ?: allElements.firstOrNull { it.atomicNumber <= 36 }
                ?: return null
        } else {
            el
        }

        val clueEn = candidate.usesEn
            .replace(candidate.nameEn, "this element", ignoreCase = true)
            .split(".")
            .first()
            .trim()
        val clueHi = candidate.usesHi
            .replace(candidate.nameHi.substringBefore(" ("), "इस तत्व", ignoreCase = true)
            .split("।")
            .first()
            .trim()

        val distractors = pool
            .filter { it.atomicNumber != candidate.atomicNumber }
            .shuffled(rng)
            .take(3)
            .map { "${it.nameEn} (${it.symbol})" }
        val correctText = "${candidate.nameEn} (${candidate.symbol})"
        val (options, correctIdx) = shuffleOptions(correctText, distractors, rng)

        return ChemQuizQuestion(
            id = "q_use_${candidate.atomicNumber}_$index",
            elementAtomicNumber = candidate.atomicNumber,
            topic = ChemQuizTopic.USES,
            promptEn = "Which element is notably used for: $clueEn?",
            promptHi = "निम्नलिखित उपयोग के लिए कौन सा तत्व प्रसिद्ध है: $clueHi?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "${candidate.nameEn} (${candidate.symbol}): ${candidate.usesEn}",
            explanationHi = "${candidate.nameHi} (${candidate.symbol}): ${candidate.usesHi}",
        )
    }

    private fun buildElectronConfigQuestion(
        el: ChemicalElement,
        pool: List<ChemicalElement>,
        rng: Random,
        index: Int,
    ): ChemQuizQuestion {
        val cleanCorrect = el.electronConfiguration.replace(" (predicted)", "")
        val distractors = pool
            .filter {
                it.atomicNumber != el.atomicNumber &&
                    it.electronConfiguration.replace(" (predicted)", "") != cleanCorrect
            }
            .sortedBy { kotlin.math.abs(it.atomicNumber - el.atomicNumber) }
            .take(10)
            .shuffled(rng)
            .take(3)
            .map { it.electronConfiguration.replace(" (predicted)", "") }
        if (distractors.size < 3) {
            return buildSymbolQuestion(el, pool, rng, index)
        }
        val (options, correctIdx) = shuffleOptions(cleanCorrect, distractors, rng)
        return ChemQuizQuestion(
            id = "q_cfg_${el.atomicNumber}_$index",
            elementAtomicNumber = el.atomicNumber,
            topic = ChemQuizTopic.ELECTRON_CONFIG,
            promptEn = "What is the electron configuration of ${el.nameEn} (${el.symbol}, Z=${el.atomicNumber})?",
            promptHi = "${el.nameHi} (${el.symbol}, Z=${el.atomicNumber}) का इलेक्ट्रॉन विन्यास क्या है?",
            options = options,
            correctIndex = correctIdx,
            explanationEn = "${el.nameEn} has ${el.atomicNumber} electrons arranged in shells ${el.shells.joinToString(", ")}: ${el.electronConfiguration}.",
            explanationHi = "${el.nameHi} में ${el.atomicNumber} इलेक्ट्रॉन हैं जो कोशों (${el.shells.joinToString(", ")}) में व्यवस्थित हैं: ${el.electronConfiguration}।",
        )
    }

    private fun pickNearbyNumbers(target: Int, maxNum: Int, rng: Random): List<Int> {
        val set = LinkedHashSet<Int>()
        val offsets = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, -5, 6, -6, 8, -8, 10, -10).shuffled(rng)
        for (off in offsets) {
            val cand = target + off
            if (cand in 1..maxNum && cand != target) {
                set.add(cand)
                if (set.size == 3) break
            }
        }
        while (set.size < 3) {
            val cand = rng.nextInt(1, maxNum.coerceAtLeast(10) + 1)
            if (cand != target) set.add(cand)
        }
        return set.toList()
    }

    private fun shuffleOptions(
        correct: String,
        distractors: List<String>,
        rng: Random,
    ): Pair<List<String>, Int> {
        val combined = (listOf(correct) + distractors.take(3)).shuffled(rng)
        val idx = combined.indexOf(correct)
        return combined to idx
    }
}
