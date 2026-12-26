package com.hindimate.domain.repository

import com.hindimate.domain.model.TranslationResult

interface TranslationProvider {
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationResult
}
