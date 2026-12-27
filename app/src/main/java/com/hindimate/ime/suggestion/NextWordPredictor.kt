package com.hindimate.ime.suggestion

import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion

/**
 * Lightweight offline next-word prediction engine triggered after committing a word
 * in Hinglish/Indic typing mode (e.g., "कैसे" -> ["हो", "हैं", "लगा"]).
 */
object NextWordPredictor {

    private val hindiTransitions: Map<String, List<String>> = mapOf(
        "नमस्ते" to listOf("जी", "कैसे हो", "🙏"),
        "कैसे" to listOf("हो", "हैं", "लगा"),
        "कैसी" to listOf("हो", "हैं", "लगी"),
        "आप" to listOf("कैसे", "कहाँ", "ठीक", "क्या"),
        "मैं" to listOf("ठीक", "घर", "ऑफिस", "अभी"),
        "मुझे" to listOf("घर", "लगता", "चाहिए", "बताओ"),
        "कल" to listOf("मिलते", "सुबह", "शाम", "ऑफिस"),
        "मिलते" to listOf("हैं", "हैं।"),
        "क्या" to listOf("कर", "हुआ", "हाल", "बात"),
        "कर" to listOf("रहे", "रहा", "लिया", "दो"),
        "रहे" to listOf("हो", "हैं", "थे"),
        "रहा" to listOf("हूँ", "है", "था"),
        "शुभ" to listOf("रात्रि", "प्रभात", "दिन"),
        "ठीक" to listOf("हूँ", "है", "हैं"),
        "धन्यवाद" to listOf("जी", "🙏", "बहुत"),
        "घर" to listOf("जाना", "पर", "आ", "पहुँच"),
        "जाना" to listOf("है", "था", "पड़ेगा"),
        "कहाँ" to listOf("हो", "हैं", "जा रहे हो"),
        "कोई" to listOf("बात नहीं", "दिक्कत", "काम"),
        "गुड" to listOf("मॉर्निंग", "नाइट", "इवनिंग")
    )

    private val languageTransitions: Map<IndicLanguage, Map<String, List<String>>> = mapOf(
        IndicLanguage.HINDI to hindiTransitions,
        IndicLanguage.MARATHI to mapOf(
            "नमस्कार" to listOf("कसा", "कशी", "🙏"),
            "कसा" to listOf("आहेस", "आहात"),
            "कशी" to listOf("आहेस", "आहे"),
            "मी" to listOf("ठीक", "घरी", "ऑफिसमध्ये"),
            "उद्या" to listOf("भेटूया", "सकाळी", "भेटू"),
            "काय" to listOf("करतोय", "चाललंय", "झालं")
        ),
        IndicLanguage.GUJARATI to mapOf(
            "નમસ્તે" to listOf("કેમ છો", "🙏"),
            "કેમ" to listOf("છો", "છે"),
            "હું" to listOf("મજામાં", "ઘરે"),
            "મજામાં" to listOf("છું", "છો")
        ),
        IndicLanguage.BENGALI to mapOf(
            "নমস্কার" to listOf("কেমন আছেন", "🙏"),
            "কেমন" to listOf("আছো", "আছেন"),
            "আমি" to listOf("ভালো", "বাড়ি"),
            "ভালো" to listOf("আছি", "আছো")
        ),
        IndicLanguage.TAMIL to mapOf(
            "வணக்கம்" to listOf("எப்படி இருக்கீங்க", "🙏"),
            "எப்படி" to listOf("இருக்கீங்க", "இருக்கே"),
            "நான்" to listOf("நல்லா", "வீட்டுக்கு"),
            "நல்லா" to listOf("இருக்கேன்", "இருக்கு")
        ),
        IndicLanguage.TELUGU to mapOf(
            "నమస్కారం" to listOf("ఎలా ఉన్నారు", "🙏"),
            "ఎలా" to listOf("ఉన్నారు", "ఉన్నావు"),
            "నేను" to listOf("బాగున్నాను", "ఇంటికి"),
            "బాగున్నాను" to listOf("మీరు", "ధన్యవాదాలు")
        )
    )

    fun predict(
        lastCommittedToken: String,
        language: IndicLanguage = IndicLanguage.HINDI,
        isSensitiveField: Boolean = false
    ): List<TransliterationSuggestion> {
        if (isSensitiveField) return emptyList()
        val token = lastCommittedToken.trim().trimEnd('।', '.', ',', '!', '?')
        if (token.isEmpty()) return emptyList()

        val table = languageTransitions[language] ?: hindiTransitions
        val nextWords = table[token] ?: hindiTransitions[token] ?: return emptyList()
        return nextWords.mapIndexed { idx, next ->
            TransliterationSuggestion(
                original = "",
                converted = next,
                confidence = 0.85f - idx * 0.05f
            )
        }
    }
}
