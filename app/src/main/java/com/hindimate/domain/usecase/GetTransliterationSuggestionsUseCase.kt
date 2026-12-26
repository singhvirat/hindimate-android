package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationRepository
import javax.inject.Inject

class GetTransliterationSuggestionsUseCase @Inject constructor(
    private val repository: TransliterationRepository
) {
    suspend operator fun invoke(
        input: String,
        context: String? = null,
        maxSuggestions: Int = DEFAULT_MAX_SUGGESTIONS,
        targetLanguage: IndicLanguage = IndicLanguage.HINDI
    ): AppResult<List<TransliterationSuggestion>> {
        if (input.isBlank()) {
            return AppResult.Success(emptyList())
        }
        val sanitized = input.take(MAX_INPUT_LENGTH)
        val result = if (targetLanguage == IndicLanguage.HINDI) {
            repository.getSuggestions(sanitized, context?.takeLast(MAX_CONTEXT_LENGTH))
        } else {
            repository.getSuggestions(
                input = sanitized,
                targetLanguage = targetLanguage,
                context = context?.takeLast(MAX_CONTEXT_LENGTH)
            )
        }
        return when (result) {
            is AppResult.Success -> AppResult.Success(result.data.take(maxSuggestions.coerceAtLeast(1)))
            is AppResult.Error -> result
        }
    }

    companion object {
        const val DEFAULT_MAX_SUGGESTIONS = 5
        const val MAX_INPUT_LENGTH = 2_000
        const val MAX_CONTEXT_LENGTH = 200
    }
}
