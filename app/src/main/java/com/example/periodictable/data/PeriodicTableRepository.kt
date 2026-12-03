package com.example.periodictable.data

import android.content.Context
import com.example.periodictable.model.ChemicalElement
import com.example.periodictable.model.ElementBroadClass
import com.example.periodictable.model.ElementCategory
import com.example.periodictable.model.ElementOccurrence
import com.example.periodictable.model.PeriodicExamHighlight
import com.example.periodictable.model.PeriodicLanguage
import com.example.periodictable.model.PeriodicTableProgress
import com.example.periodictable.model.PhysicalState
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object PeriodicTableParser {

    fun parseElementsJson(jsonText: String): List<ChemicalElement> {
        val root = SimpleJsonReader(jsonText).parseValue() as? Map<*, *> ?: return emptyList()
        val arr = root["elements"] as? List<*> ?: return emptyList()
        val list = ArrayList<ChemicalElement>(arr.size)
        for (item in arr) {
            val o = item as? Map<*, *> ?: continue
            val shellsRaw = o["shells"] as? List<*> ?: emptyList<Any>()
            val shells = shellsRaw.mapNotNull { (it as? Number)?.toInt() }
            list.add(
                ChemicalElement(
                    atomicNumber = o.intVal("atomicNumber"),
                    symbol = o.strVal("symbol"),
                    nameEn = o.strVal("nameEn"),
                    nameHi = o.strVal("nameHi"),
                    atomicMass = o.strVal("atomicMass"),
                    isMassEstimated = o.boolVal("isMassEstimated", false),
                    category = ElementCategory.fromWire(o.strVal("category")),
                    broadClass = ElementBroadClass.fromWire(o.strVal("broadClass")),
                    physicalState = PhysicalState.fromWire(o.strVal("physicalState")),
                    occurrence = ElementOccurrence.fromWire(o.strVal("occurrence")),
                    group = o.intVal("group"),
                    period = o.intVal("period"),
                    block = o.strVal("block"),
                    gridRow = o.intVal("gridRow"),
                    gridCol = o.intVal("gridCol"),
                    electronConfiguration = o.strVal("electronConfiguration"),
                    shells = shells,
                    valency = o.strVal("valency"),
                    appearanceEn = o.strVal("appearanceEn"),
                    appearanceHi = o.strVal("appearanceHi"),
                    density = o.strVal("density"),
                    meltingPoint = o.strVal("meltingPoint"),
                    boilingPoint = o.strVal("boilingPoint"),
                    discoveryYear = o.strVal("discoveryYear"),
                    discovererEn = o.strVal("discovererEn"),
                    discovererHi = o.strVal("discovererHi"),
                    whatIsItHi = o.strVal("whatIsItHi"),
                    whatIsItEn = o.strVal("whatIsItEn"),
                    usesEn = o.strVal("usesEn"),
                    usesHi = o.strVal("usesHi"),
                    dailyLifeEn = o.strVal("dailyLifeEn"),
                    dailyLifeHi = o.strVal("dailyLifeHi"),
                    chemicalPropertiesEn = o.strVal("chemicalPropertiesEn"),
                    chemicalPropertiesHi = o.strVal("chemicalPropertiesHi"),
                    importantFactsEn = o.strVal("importantFactsEn"),
                    importantFactsHi = o.strVal("importantFactsHi"),
                    sscExamFactsEn = o.strVal("sscExamFactsEn"),
                    sscExamFactsHi = o.strVal("sscExamFactsHi"),
                    uncertaintyNoteEn = o.strVal("uncertaintyNoteEn"),
                    uncertaintyNoteHi = o.strVal("uncertaintyNoteHi"),
                ),
            )
        }
        return list.sortedBy { it.atomicNumber }
    }

    private fun Map<*, *>.strVal(key: String): String = (this[key] as? String) ?: ""
    private fun Map<*, *>.intVal(key: String): Int = (this[key] as? Number)?.toInt() ?: 0
    private fun Map<*, *>.boolVal(key: String, default: Boolean): Boolean = (this[key] as? Boolean) ?: default

    private class SimpleJsonReader(private val s: String) {
        private var pos = 0
        private val len = s.length

        private fun skipWs() {
            while (pos < len) {
                val c = s[pos]
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++ else break
            }
        }

        fun parseValue(): Any? {
            skipWs()
            if (pos >= len) return null
            return when (s[pos]) {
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
            pos++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (pos < len && s[pos] == '}') { pos++; return map }
            while (pos < len) {
                skipWs()
                val key = parseString()
                skipWs()
                if (pos < len && s[pos] == ':') pos++
                val value = parseValue()
                map[key] = value
                skipWs()
                if (pos < len && s[pos] == ',') { pos++ } else {
                    if (pos < len && s[pos] == '}') pos++
                    break
                }
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = ArrayList<Any?>()
            skipWs()
            if (pos < len && s[pos] == ']') { pos++; return list }
            while (pos < len) {
                list.add(parseValue())
                skipWs()
                if (pos < len && s[pos] == ',') { pos++ } else {
                    if (pos < len && s[pos] == ']') pos++
                    break
                }
            }
            return list
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < len) {
                val c = s[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\' && pos < len) {
                    when (val esc = s[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = s.substring(pos, (pos + 4).coerceAtMost(len))
                            pos += 4
                            sb.append(hex.toInt(16).toChar())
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
            if (pos < len && s[pos] == '-') pos++
            var isFloat = false
            while (pos < len) {
                val c = s[pos]
                if (c in '0'..'9') {
                    pos++
                } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    isFloat = true
                    pos++
                } else {
                    break
                }
            }
            val raw = s.substring(start, pos)
            return if (isFloat) raw.toDoubleOrNull() ?: 0.0 else raw.toLongOrNull() ?: 0L
        }
    }

    val sscHighYieldHighlights: List<PeriodicExamHighlight> = listOf(
        PeriodicExamHighlight(
            id = "ssc_records",
            titleEn = "Periodic Table World Records",
            titleHi = "आवर्त सारणी के प्रमुख कीर्तिमान",
            summaryEn = "Lightest element: Hydrogen (1) • Lightest metal: Lithium (3) • Densest natural metal: Osmium (76, 22.59 g/cm³) • Highest melting metal: Tungsten (74, 3422 °C) • Best conductor: Silver (47).",
            summaryHi = "सबसे हल्का तत्व: हाइड्रोजन (1) • सबसे हल्की धातु: लिथियम (3) • सबसे भारी धातु: ऑस्मियम (76) • सर्वाधिक गलनांक धातु: टंगस्टन (74) • सर्वश्रेष्ठ सुचालक: चांदी (47)।",
            elementNumbers = listOf(1, 3, 76, 74, 47),
        ),
        PeriodicExamHighlight(
            id = "ssc_liquids",
            titleEn = "Liquid & Hand-Melting Elements",
            titleHi = "द्रव और हथेली पर पिघलने वाले तत्व",
            summaryEn = "Only liquid metal at room temp (25 °C): Mercury (Hg, 80) • Only liquid non-metal: Bromine (Br, 35) • Metals that melt on your palm: Gallium (Ga, 29.76 °C) & Caesium (Cs, 28.5 °C).",
            summaryHi = "कमरे के ताप पर एकमात्र द्रव धातु: पारा (Hg) • एकमात्र द्रव अधातु: ब्रोमीन (Br) • हथेली पर पिघलने वाली धातुएँ: गैलियम (29.76 °C) और सीज़ियम (28.5 °C)।",
            elementNumbers = listOf(80, 35, 31, 55),
        ),
        PeriodicExamHighlight(
            id = "ssc_periodic_trends",
            titleEn = "SSC CGL Favorite Periodic Trends",
            titleHi = "SSC CGL प्रमुख आवर्ती प्रवृत्तियाँ",
            summaryEn = "Most electronegative: Fluorine (F, 9) • Highest electron affinity: Chlorine (Cl, 17) • Lowest ionization energy (stable): Caesium (Cs, 55) • Most stable isotopes: Tin (Sn, 10 isotopes).",
            summaryHi = "सर्वाधिक विद्युत-ऋणात्मक: फ्लोरीन (F) • सर्वाधिक इलेक्ट्रॉन बंधुता: क्लोरीन (Cl) • न्यूनतम आयनन ऊर्जा: सीज़ियम (Cs) • सर्वाधिक स्थिर समस्थानिक: टिन (Sn, 10)।",
            elementNumbers = listOf(9, 17, 55, 50),
        ),
        PeriodicExamHighlight(
            id = "ssc_human_earth",
            titleEn = "Abundance in Earth's Crust & Human Body",
            titleHi = "पृथ्वी की भूपर्पटी और मानव शरीर में प्रचुरता",
            summaryEn = "Earth's crust order: Oxygen (46.6%) > Silicon (27.7%) > Aluminium (8.2%, most abundant metal) > Iron (5%). Human body: Oxygen (65%) > Carbon (18%) > Hydrogen (10%).",
            summaryHi = "भूपर्पटी में क्रम: ऑक्सीजन > सिलिकॉन > एल्युमिनियम (सर्वाधिक धातु) > लोहा। मानव शरीर: ऑक्सीजन > कार्बन > हाइड्रोजन। क्लोरोफिल = Mg, हीमोग्लोबिन = Fe, विटामिन B12 = Co।",
            elementNumbers = listOf(8, 14, 13, 26, 12, 27),
        ),
        PeriodicExamHighlight(
            id = "ssc_nobles_fireworks",
            titleEn = "Noble Gases & Fireworks Colors",
            titleHi = "अक्रिय गैसें और पटाखों के रंग",
            summaryEn = "Most abundant noble gas in air: Argon (0.93%) • Absent from air (radioactive): Radon (86) • 'Stranger Gas': Xenon (54) • Red fireworks: Strontium (38) • Green fireworks: Barium (56).",
            summaryHi = "वायु में सर्वाधिक अक्रिय गैस: आर्गन • वायु में अनुपस्थित: रेडॉन • 'स्ट्रेंजर गैस': ज़ेनॉन • लाल पटाखे: स्ट्रॉन्शियम (Sr) • हरे पटाखे: बेरियम (Ba)।",
            elementNumbers = listOf(18, 86, 54, 38, 56),
        ),
        PeriodicExamHighlight(
            id = "ssc_nuclear_modern",
            titleEn = "Nuclear, Synthetic & Modern Elements",
            titleHi = "परमाणु, कृत्रिम और नवीनतम तत्व",
            summaryEn = "First artificial element: Technetium (43) • India's Kerala Monazite fuel: Thorium (90) • Nuclear fission fuel: Uranium (92) • Smoke detector: Americium (95) • First Asian element: Nihonium (113) • Last element: Oganesson (118).",
            summaryHi = "प्रथम कृत्रिम तत्व: टेक्नीशियम (43) • केरल मोनाजाइट ईंधन: थोरियम (90) • परमाणु ईंधन: यूरेनियम (92) • स्मोक डिटेक्टर: अमेरीशियम (95) • एशिया का प्रथम तत्व: निहोनियम (113) • अंतिम तत्व: ओगेनेसन (118)।",
            elementNumbers = listOf(43, 90, 92, 95, 113, 118),
        ),
    )
}

class PeriodicTableRepository(private val appContext: Context) {

    private val progressFile = File(appContext.filesDir, PROGRESS_FILE_NAME)

    fun loadAllElements(): List<ChemicalElement> {
        val text = appContext.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return PeriodicTableParser.parseElementsJson(text)
    }

    fun loadProgress(): PeriodicTableProgress {
        if (!progressFile.exists()) return PeriodicTableProgress()
        return runCatching {
            val o = JSONObject(progressFile.readText(Charsets.UTF_8))
            val favs = mutableSetOf<Int>()
            o.optJSONArray("favoriteElements")?.let { arr ->
                for (i in 0 until arr.length()) favs.add(arr.getInt(i))
            }
            val rev = mutableSetOf<Int>()
            o.optJSONArray("revisedElements")?.let { arr ->
                for (i in 0 until arr.length()) rev.add(arr.getInt(i))
            }
            val langName = o.optString("language", PeriodicLanguage.BILINGUAL.name)
            val lang = PeriodicLanguage.entries.firstOrNull { it.name == langName } ?: PeriodicLanguage.BILINGUAL
            PeriodicTableProgress(
                favoriteElements = favs,
                revisedElements = rev,
                quizBestScore = o.optInt("quizBestScore", 0).coerceAtLeast(0),
                quizBestAccuracy = o.optInt("quizBestAccuracy", 0).coerceIn(0, 100),
                quizTotalCorrect = o.optInt("quizTotalCorrect", 0).coerceAtLeast(0),
                quizTotalAttempted = o.optInt("quizTotalAttempted", 0).coerceAtLeast(0),
                quizzesCompleted = o.optInt("quizzesCompleted", 0).coerceAtLeast(0),
                dailyChallengeDate = o.optString("dailyChallengeDate", ""),
                dailyChallengeBestScore = o.optInt("dailyChallengeBestScore", 0).coerceAtLeast(0),
                isDarkMode = o.optBoolean("isDarkMode", true),
                language = lang,
            )
        }.getOrDefault(PeriodicTableProgress())
    }

    fun saveProgress(p: PeriodicTableProgress) {
        runCatching {
            val root = JSONObject()
                .put("favoriteElements", JSONArray(p.favoriteElements.sorted()))
                .put("revisedElements", JSONArray(p.revisedElements.sorted()))
                .put("quizBestScore", p.quizBestScore)
                .put("quizBestAccuracy", p.quizBestAccuracy)
                .put("quizTotalCorrect", p.quizTotalCorrect)
                .put("quizTotalAttempted", p.quizTotalAttempted)
                .put("quizzesCompleted", p.quizzesCompleted)
                .put("dailyChallengeDate", p.dailyChallengeDate)
                .put("dailyChallengeBestScore", p.dailyChallengeBestScore)
                .put("isDarkMode", p.isDarkMode)
                .put("language", p.language.name)
            val tmp = File(appContext.filesDir, "$PROGRESS_FILE_NAME.tmp")
            tmp.writeText(root.toString(), Charsets.UTF_8)
            if (!tmp.renameTo(progressFile)) {
                progressFile.writeText(root.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "periodic_table_118.json"
        const val PROGRESS_FILE_NAME = "periodic_table_progress_v1.json"
    }
}
