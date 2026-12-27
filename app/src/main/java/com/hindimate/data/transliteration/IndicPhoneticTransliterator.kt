package com.hindimate.data.transliteration

import com.hindimate.domain.model.IndicLanguage

/**
 * Offline multi-script transliteration engine for Phase 2 Indian languages:
 * Marathi (Devanagari), Gujarati, Tamil, and Bengali.
 * Combines curated daily conversational lexicons with unified phonetic syllable converters.
 */
class IndicPhoneticTransliterator(
    private val devanagariConverter: DevanagariPhoneticConverter
) {

    fun generateCandidatesForWord(
        wordLower: String,
        rawWord: String,
        targetLanguage: IndicLanguage,
        transliterateFirst: Boolean
    ): List<Pair<String, Float>> {
        val ordered = LinkedHashMap<String, Float>()
        if (!transliterateFirst) {
            ordered[rawWord] = 0.97f
        }

        val lexicon = lexicons[targetLanguage].orEmpty()
        val exact = lexicon[wordLower]
        exact?.forEachIndexed { idx, candidate ->
            ordered.putIfAbsent(candidate, (0.96f - idx * 0.06f).coerceAtLeast(0.65f))
        }

        val phoneticCandidates = when (targetLanguage) {
            IndicLanguage.HINDI -> emptyList()
            IndicLanguage.MARATHI -> devanagariConverter.transliterateWord(wordLower, maxCandidates = 3)
            IndicLanguage.GUJARATI,
            IndicLanguage.BENGALI,
            IndicLanguage.TAMIL,
            IndicLanguage.TELUGU -> {
                val table = scriptTables.getValue(targetLanguage)
                val primary = convertSyllables(wordLower, table)
                if (primary.isNotEmpty()) listOf(primary to 0.88f) else emptyList()
            }
        }
        phoneticCandidates.forEachIndexed { idx, (candidate, rawScore) ->
            val base = if (exact != null) 0.78f else 0.90f
            ordered.putIfAbsent(candidate, (base - idx * 0.06f) * rawScore.coerceIn(0.6f, 1.0f))
        }

        // Prefix completion for partial typing
        if (wordLower.length in 2..6 && exact == null) {
            lexicon.entries
                .asSequence()
                .filter { it.key.startsWith(wordLower) }
                .take(2)
                .forEachIndexed { idx, entry ->
                    entry.value.firstOrNull()?.let { candidate ->
                        ordered.putIfAbsent(candidate, 0.68f - idx * 0.05f)
                    }
                }
        }

        if (transliterateFirst) {
            ordered.putIfAbsent(rawWord, 0.25f)
        }

        return ordered.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    private fun convertSyllables(wordLower: String, table: ScriptTable): String {
        val sb = StringBuilder()
        var i = 0
        val n = wordLower.length
        while (i < n) {
            val ch = wordLower[i]
            if (!ch.isLetter()) {
                sb.append(ch)
                i++
                continue
            }

            // Try matching longest consonant token
            val consMatch = matchLongest(wordLower, i, table.consonantKeys)
            if (consMatch != null) {
                val (cKey, cGlyph) = consMatch
                i += cKey.length

                // Check for vowel sign after consonant
                val vowelMatch = matchLongest(wordLower, i, table.vowelKeys)
                if (vowelMatch != null) {
                    val (vKey, vInfo) = vowelMatch
                    i += vKey.length
                    sb.append(cGlyph)
                    sb.append(vInfo.matra)
                } else {
                    sb.append(cGlyph)
                    // Append virama/halant when another consonant follows inside the word
                    if (i < n && wordLower[i].isLetter() && matchLongest(wordLower, i, table.consonantKeys) != null) {
                        sb.append(table.virama)
                    }
                }
                continue
            }

            // Standalone vowel (word start or following another vowel)
            val vowelMatch = matchLongest(wordLower, i, table.vowelKeys)
            if (vowelMatch != null) {
                val (vKey, vInfo) = vowelMatch
                i += vKey.length
                sb.append(vInfo.independent)
                continue
            }

            sb.append(ch)
            i++
        }
        return sb.toString()
    }

    private fun <T> matchLongest(
        text: String,
        index: Int,
        orderedEntries: List<Pair<String, T>>
    ): Pair<String, T>? {
        for (entry in orderedEntries) {
            if (text.startsWith(entry.first, startIndex = index)) {
                return entry
            }
        }
        return null
    }

    private data class VowelGlyphs(
        val independent: String,
        val matra: String
    )

    private class ScriptTable(
        consonants: Map<String, String>,
        vowels: Map<String, VowelGlyphs>,
        val virama: String
    ) {
        val consonantKeys: List<Pair<String, String>> =
            consonants.entries.sortedByDescending { it.key.length }.map { it.key to it.value }
        val vowelKeys: List<Pair<String, VowelGlyphs>> =
            vowels.entries.sortedByDescending { it.key.length }.map { it.key to it.value }
    }

    companion object {
        private val scriptTables: Map<IndicLanguage, ScriptTable> = mapOf(
            IndicLanguage.GUJARATI to ScriptTable(
                virama = "્",
                consonants = mapOf(
                    "ksh" to "ક્ષ", "gya" to "જ્ઞ",
                    "kh" to "ખ", "gh" to "ઘ", "chh" to "છ", "ch" to "ચ", "jh" to "ઝ",
                    "th" to "થ", "dh" to "ધ", "ph" to "ફ", "bh" to "ભ", "sh" to "શ",
                    "k" to "ક", "g" to "ગ", "j" to "જ", "t" to "ત", "d" to "દ", "n" to "ન",
                    "p" to "પ", "f" to "ફ", "b" to "બ", "m" to "મ", "y" to "ય", "r" to "ર",
                    "l" to "લ", "v" to "વ", "w" to "વ", "s" to "સ", "h" to "હ", "z" to "ઝ",
                    "c" to "ક"
                ),
                vowels = mapOf(
                    "aa" to VowelGlyphs("આ", "ા"),
                    "ee" to VowelGlyphs("ઈ", "ી"),
                    "ii" to VowelGlyphs("ઈ", "ી"),
                    "oo" to VowelGlyphs("ઊ", "ૂ"),
                    "uu" to VowelGlyphs("ઊ", "ૂ"),
                    "ai" to VowelGlyphs("ઐ", "ૈ"),
                    "au" to VowelGlyphs("ઔ", "ૌ"),
                    "ou" to VowelGlyphs("ઔ", "ૌ"),
                    "a" to VowelGlyphs("અ", ""),
                    "i" to VowelGlyphs("ઇ", "િ"),
                    "u" to VowelGlyphs("ઉ", "ુ"),
                    "e" to VowelGlyphs("એ", "ે"),
                    "o" to VowelGlyphs("ઓ", "ો")
                )
            ),
            IndicLanguage.BENGALI to ScriptTable(
                virama = "্",
                consonants = mapOf(
                    "ksh" to "ক্ষ", "chh" to "ছ", "ch" to "চ",
                    "kh" to "খ", "gh" to "ঘ", "jh" to "ঝ",
                    "th" to "থ", "dh" to "ধ", "ph" to "ফ", "bh" to "ভ", "sh" to "শ",
                    "k" to "ক", "g" to "গ", "j" to "জ", "t" to "ত", "d" to "দ", "n" to "ন",
                    "p" to "প", "f" to "ফ", "b" to "ব", "m" to "ম", "y" to "য", "r" to "র",
                    "l" to "ল", "v" to "ভ", "w" to "ও", "s" to "স", "h" to "হ", "z" to "জ",
                    "c" to "ক"
                ),
                vowels = mapOf(
                    "aa" to VowelGlyphs("আ", "া"),
                    "ee" to VowelGlyphs("ঈ", "ী"),
                    "ii" to VowelGlyphs("ঈ", "ী"),
                    "oo" to VowelGlyphs("ঊ", "ূ"),
                    "uu" to VowelGlyphs("ঊ", "ূ"),
                    "ai" to VowelGlyphs("ঐ", "ৈ"),
                    "au" to VowelGlyphs("ঔ", "ৌ"),
                    "ou" to VowelGlyphs("ঔ", "ৌ"),
                    "a" to VowelGlyphs("অ", ""),
                    "i" to VowelGlyphs("ই", "ি"),
                    "u" to VowelGlyphs("উ", "ু"),
                    "e" to VowelGlyphs("এ", "ে"),
                    "o" to VowelGlyphs("ও", "ো")
                )
            ),
            IndicLanguage.TAMIL to ScriptTable(
                virama = "்",
                consonants = mapOf(
                    "ng" to "ங", "ny" to "ஞ", "ch" to "ச", "sh" to "ஷ",
                    "zh" to "ழ", "rr" to "ற", "ll" to "ள", "nn" to "ண",
                    "th" to "த", "dh" to "த",
                    "k" to "க", "g" to "க", "j" to "ஜ", "t" to "த", "d" to "ட", "n" to "ந",
                    "p" to "ப", "b" to "ப", "f" to "ப", "m" to "ம", "y" to "ய", "r" to "ர",
                    "l" to "ல", "v" to "வ", "w" to "வ", "s" to "ச", "h" to "ஹ", "c" to "ச"
                ),
                vowels = mapOf(
                    "aa" to VowelGlyphs("ஆ", "ா"),
                    "ee" to VowelGlyphs("ஈ", "ீ"),
                    "ii" to VowelGlyphs("ஈ", "ீ"),
                    "oo" to VowelGlyphs("ஊ", "ூ"),
                    "uu" to VowelGlyphs("ஊ", "ூ"),
                    "ai" to VowelGlyphs("ஐ", "ை"),
                    "au" to VowelGlyphs("ஔ", "ௌ"),
                    "ou" to VowelGlyphs("ஔ", "ௌ"),
                    "ae" to VowelGlyphs("ஏ", "ே"),
                    "oa" to VowelGlyphs("ஓ", "ோ"),
                    "a" to VowelGlyphs("அ", ""),
                    "i" to VowelGlyphs("இ", "ி"),
                    "u" to VowelGlyphs("உ", "ு"),
                    "e" to VowelGlyphs("எ", "ெ"),
                    "o" to VowelGlyphs("ஒ", "ொ")
                )
            ),
            IndicLanguage.TELUGU to ScriptTable(
                virama = "్",
                consonants = mapOf(
                    "ksh" to "క్ష", "gya" to "జ్ఞ",
                    "kh" to "ఖ", "gh" to "ఘ", "chh" to "ఛ", "ch" to "చ", "jh" to "ఝ",
                    "th" to "థ", "dh" to "ధ", "ph" to "ఫ", "bh" to "భ", "sh" to "శ",
                    "k" to "క", "g" to "గ", "j" to "జ", "t" to "త", "d" to "ద", "n" to "న",
                    "p" to "ప", "f" to "ఫ", "b" to "బ", "m" to "మ", "y" to "య", "r" to "ర",
                    "l" to "ల", "v" to "వ", "w" to "వ", "s" to "స", "h" to "హ", "c" to "క"
                ),
                vowels = mapOf(
                    "aa" to VowelGlyphs("ఆ", "ా"),
                    "ee" to VowelGlyphs("ఈ", "ీ"),
                    "ii" to VowelGlyphs("ఈ", "ీ"),
                    "oo" to VowelGlyphs("ఊ", "ూ"),
                    "uu" to VowelGlyphs("ఊ", "ూ"),
                    "ai" to VowelGlyphs("ఐ", "ై"),
                    "au" to VowelGlyphs("ఔ", "ౌ"),
                    "ou" to VowelGlyphs("ఔ", "ౌ"),
                    "a" to VowelGlyphs("అ", ""),
                    "i" to VowelGlyphs("ఇ", "ి"),
                    "u" to VowelGlyphs("ఉ", "ు"),
                    "e" to VowelGlyphs("ఏ", "ే"),
                    "o" to VowelGlyphs("ఓ", "ో")
                )
            )
        )

        private val lexicons: Map<IndicLanguage, Map<String, List<String>>> = mapOf(
            IndicLanguage.MARATHI to mapOf(
                "namaskar" to listOf("नमस्कार"),
                "namaste" to listOf("नमस्ते", "नमस्कार"),
                "kasa" to listOf("कसा", "कसं"),
                "kashi" to listOf("कशी"),
                "kase" to listOf("कसे"),
                "ahes" to listOf("आहेस"),
                "aahes" to listOf("आहेस"),
                "aahe" to listOf("आहे"),
                "ahe" to listOf("आहे"),
                "aahet" to listOf("आहेत"),
                "kay" to listOf("काय"),
                "mi" to listOf("मी", "मि"),
                "me" to listOf("मी", "मे"),
                "tu" to listOf("तू"),
                "tumhi" to listOf("तुम्ही"),
                "aapan" to listOf("आपण"),
                "mala" to listOf("मला"),
                "tula" to listOf("तुला"),
                "amhala" to listOf("आम्हाला"),
                "ghar" to listOf("घर"),
                "ghari" to listOf("घरी"),
                "udya" to listOf("उद्या"),
                "aaj" to listOf("आज"),
                "kal" to listOf("काल", "उद्या"),
                "bhetu" to listOf("भेटू"),
                "bhetuya" to listOf("भेटूया"),
                "chhan" to listOf("छान"),
                "khup" to listOf("खूप"),
                "bara" to listOf("बरं", "बरा"),
                "bari" to listOf("बरी"),
                "ho" to listOf("हो"),
                "nahi" to listOf("नाही"),
                "pan" to listOf("पण"),
                "ani" to listOf("आणि"),
                "dhanyavad" to listOf("धन्यवाद"),
                "shubh" to listOf("शुभ"),
                "ratri" to listOf("रात्री"),
                "sakal" to listOf("सकाळ"),
                "sandhyakal" to listOf("संध्याकाळ"),
                "aai" to listOf("आई"),
                "baba" to listOf("बाबा"),
                "tai" to listOf("ताई"),
                "dada" to listOf("दादा"),
                "karto" to listOf("करतो"),
                "karte" to listOf("करते"),
                "ye" to listOf("ये"),
                "ya" to listOf("या"),
                "ja" to listOf("जा"),
                "pune" to listOf("पुणे"),
                "mumbai" to listOf("मुंबई"),
                "maharashtra" to listOf("महाराष्ट्र")
            ),
            IndicLanguage.GUJARATI to mapOf(
                "namaste" to listOf("નમસ્તે"),
                "namaskar" to listOf("નમસ્કાર"),
                "kem" to listOf("કેમ"),
                "chho" to listOf("છો"),
                "majama" to listOf("મજામાં"),
                "maja" to listOf("મજા"),
                "hu" to listOf("હું"),
                "tame" to listOf("તમે"),
                "tamne" to listOf("તમને"),
                "mane" to listOf("મને"),
                "ghare" to listOf("ઘરે"),
                "ghar" to listOf("ઘર"),
                "kale" to listOf("કાલે"),
                "aaje" to listOf("આજે"),
                "maliye" to listOf("મળીએ"),
                "aavjo" to listOf("આવજો"),
                "aabhar" to listOf("આભાર"),
                "saru" to listOf("સારું"),
                "su" to listOf("શું"),
                "shu" to listOf("શું"),
                "khabar" to listOf("ખબર"),
                "chhe" to listOf("છે"),
                "ha" to listOf("હા"),
                "na" to listOf("ના"),
                "nahi" to listOf("નહીં"),
                "bhai" to listOf("ભાઈ"),
                "ben" to listOf("બેન"),
                "shubh" to listOf("શુભ"),
                "ratri" to listOf("રાત્રિ"),
                "savaar" to listOf("સવાર"),
                "aavo" to listOf("આવો"),
                "jao" to listOf("જાઓ"),
                "karo" to listOf("કરો"),
                "ahmedabad" to listOf("અમદાવાદ"),
                "surat" to listOf("સુરત"),
                "gujarat" to listOf("ગુજરાત")
            ),
            IndicLanguage.BENGALI to mapOf(
                "namaskar" to listOf("নমস্কার"),
                "nomoshkar" to listOf("নমস্কার"),
                "kemon" to listOf("কেমন"),
                "acho" to listOf("আছো"),
                "achho" to listOf("আছো"),
                "aachen" to listOf("আছেন"),
                "bhalo" to listOf("ভালো"),
                "valo" to listOf("ভালো"),
                "ami" to listOf("আমি"),
                "tumi" to listOf("তুমি"),
                "apni" to listOf("আপনি"),
                "aapni" to listOf("আপনি"),
                "dhanyabad" to listOf("ধন্যবাদ"),
                "dhonnobad" to listOf("ধন্যবাদ"),
                "bari" to listOf("বাড়ি"),
                "jabo" to listOf("যাব"),
                "aaj" to listOf("আজ"),
                "kal" to listOf("কাল"),
                "dekha" to listOf("দেখা"),
                "hobe" to listOf("হবে"),
                "ki" to listOf("কি", "কী"),
                "khabar" to listOf("খবর"),
                "khobor" to listOf("খবর"),
                "haan" to listOf("হ্যাঁ"),
                "na" to listOf("না"),
                "dada" to listOf("দাদা"),
                "didi" to listOf("দিদি"),
                "bhai" to listOf("ভাই"),
                "maa" to listOf("মা"),
                "baba" to listOf("বাবা"),
                "kolkata" to listOf("কলকাতা"),
                "bangla" to listOf("বাংলা"),
                "shubho" to listOf("শুভ"),
                "ratri" to listOf("রাত্রি"),
                "shokal" to listOf("সকাল"),
                "kothay" to listOf("কোথায়"),
                "keno" to listOf("কেন"),
                "besh" to listOf("বেশ"),
                "sundor" to listOf("সুন্দর")
            ),
            IndicLanguage.TAMIL to mapOf(
                "vanakkam" to listOf("வணக்கம்"),
                "eppadi" to listOf("எப்படி"),
                "irukkeenga" to listOf("இருக்கீங்க"),
                "irukkinga" to listOf("இருக்கீங்க"),
                "irukken" to listOf("இருக்கேன்"),
                "nalla" to listOf("நல்லா"),
                "nandri" to listOf("நன்றி"),
                "naan" to listOf("நான்"),
                "neenga" to listOf("நீங்க"),
                "nee" to listOf("நீ"),
                "enaku" to listOf("எனக்கு"),
                "unaku" to listOf("உனக்கு"),
                "veedu" to listOf("வீடு"),
                "veetuku" to listOf("வீட்டுக்கு"),
                "poren" to listOf("போறேன்"),
                "pogiren" to listOf("போகிறேன்"),
                "varen" to listOf("வரேன்"),
                "naalai" to listOf("நாளை"),
                "naalaiku" to listOf("நாளைக்கு"),
                "inniki" to listOf("இன்னிக்கு"),
                "paarkalam" to listOf("பார்க்கலாம்"),
                "enna" to listOf("என்ன"),
                "aamam" to listOf("ஆமாம்"),
                "ama" to listOf("ஆமா"),
                "illa" to listOf("இல்ல"),
                "illai" to listOf("இல்லை"),
                "vaanga" to listOf("வாங்க"),
                "ponga" to listOf("போங்க"),
                "anna" to listOf("அண்ணா"),
                "akka" to listOf("அக்கா"),
                "amma" to listOf("அம்மா"),
                "appa" to listOf("அப்பா"),
                "thambi" to listOf("தம்பி"),
                "chennai" to listOf("சென்னை"),
                "tamil" to listOf("தமிழ்"),
                "seri" to listOf("சரி"),
                "sari" to listOf("சரி"),
                "romba" to listOf("ரொம்ப"),
                "konjam" to listOf("கொஞ்சம்")
            ),
            IndicLanguage.TELUGU to mapOf(
                "namaskaram" to listOf("నమస్కారం"),
                "namaste" to listOf("నమస్తే", "నమస్కారం"),
                "ela" to listOf("ఎలా"),
                "unnaru" to listOf("ఉన్నారు"),
                "unnav" to listOf("ఉన్నావు"),
                "bagunnara" to listOf("బాగున్నారా"),
                "bagunnanu" to listOf("బాగున్నాను"),
                "nenu" to listOf("నేను"),
                "meeru" to listOf("మీరు"),
                "nuvvu" to listOf("నువ్వు"),
                "dhanyavadalu" to listOf("ధన్యవాదాలు"),
                "illu" to listOf("ఇల్లు"),
                "intiki" to listOf("ఇంటికి"),
                "repu" to listOf("రేపు"),
                "eeroju" to listOf("ఈరోజు"),
                "kaluddam" to listOf("కలుద్దాం"),
                "avunu" to listOf("అవును"),
                "kadhu" to listOf("కాదు"),
                "ledhu" to listOf("లేదు"),
                "emiti" to listOf("ఏమిటి"),
                "enti" to listOf("ఏంటి"),
                "hyderabad" to listOf("హైదరాబాద్"),
                "telugu" to listOf("తెలుగు"),
                "shubham" to listOf("శుభం")
            )
        )
    }
}
