package com.hindimate.domain.repository

import com.hindimate.domain.model.TransliterationSuggestion

interface TransliterationProvider {
    suspend fun getSuggestions(
        input: String,
        context: String? = null
    ): List<TransliterationSuggestion>
}
