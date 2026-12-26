package com.hindimate.domain.model

data class TranslationHistoryItem(
    val id: Long = 0L,
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val createdAt: Long
)
