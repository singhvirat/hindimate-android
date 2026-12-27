package com.hindimate.domain.model

enum class TranslationLanguage(
    val code: String,
    val displayName: String
) {
    AUTO("auto", "Auto-detect"),
    ENGLISH("en", "English"),
    HINDI("hi", "Hindi"),
    MARATHI("mr", "Marathi"),
    GUJARATI("gu", "Gujarati"),
    TAMIL("ta", "Tamil"),
    TELUGU("te", "Telugu"),
    BENGALI("bn", "Bengali");

    companion object {
        val selectableSources: List<TranslationLanguage> = listOf(
            AUTO, ENGLISH, HINDI, MARATHI, GUJARATI, TAMIL, TELUGU, BENGALI
        )
        val selectableTargets: List<TranslationLanguage> = listOf(
            HINDI, ENGLISH, MARATHI, GUJARATI, TAMIL, TELUGU, BENGALI
        )

        fun fromCode(code: String): TranslationLanguage? {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }
    }
}

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val detectedSourceLanguage: String? = null
)

sealed class TranslationException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class UnsupportedLanguage(languageCode: String) :
        TranslationException("Language '$languageCode' is not supported yet.")

    class ModelDownloadRequired(message: String, cause: Throwable? = null) :
        TranslationException(message, cause)

    class ProviderFailure(message: String, cause: Throwable? = null) :
        TranslationException(message, cause)
}
