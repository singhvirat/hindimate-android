package com.hindimate.domain.model

data class TransliterationSuggestion(
    val original: String,
    val converted: String,
    val confidence: Float? = null
)

enum class InputScriptMode {
    HINGLISH_TO_HINDI,
    ENGLISH
}

enum class IndicLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val shortBadge: String,
    val sentenceTerminator: String
) {
    HINDI("hi", "Hindi", "हिन्दी", "हिं", "।"),
    MARATHI("mr", "Marathi", "मराठी", "मर", "।"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી", "ગુજ", "."),
    TAMIL("ta", "Tamil", "தமிழ்", "தமி", "."),
    TELUGU("te", "Telugu", "తెలుగు", "తె", "."),
    BENGALI("bn", "Bengali", "বাংলা", "বাং", "।");

    companion object {
        fun fromCode(code: String?): IndicLanguage {
            if (code.isNullOrBlank()) return HINDI
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HINDI
        }
    }
}
