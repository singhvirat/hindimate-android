package com.hindimate.domain.repository

import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion

interface TransliterationProvider {
    suspend fun getSuggestions(
        input: String,
        context: String? = null
    ): List<TransliterationSuggestion>

    suspend fun getSuggestions(
        input: String,
        targetLanguage: IndicLanguage,
        context: String? = null
    ): List<TransliterationSuggestion> = getSuggestions(input, context)
}
