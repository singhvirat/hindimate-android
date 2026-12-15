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
