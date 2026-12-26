package com.hindimate.domain.repository

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion

interface TransliterationRepository {
    suspend fun getSuggestions(
        input: String,
        context: String? = null
    ): AppResult<List<TransliterationSuggestion>>

    suspend fun getSuggestions(
        input: String,
        targetLanguage: IndicLanguage,
        context: String? = null
    ): AppResult<List<TransliterationSuggestion>> = getSuggestions(input, context)
}
