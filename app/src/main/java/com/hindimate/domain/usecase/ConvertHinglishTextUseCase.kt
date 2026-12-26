package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import javax.inject.Inject

class ConvertHinglishTextUseCase @Inject constructor(
    private val getSuggestions: GetTransliterationSuggestionsUseCase
) {
    suspend operator fun invoke(
        input: String,
        mode: InputScriptMode,
        context: String? = null,
        targetLanguage: IndicLanguage = IndicLanguage.HINDI
    ): AppResult<String> {
        if (input.isBlank()) return AppResult.Success("")
        if (mode == InputScriptMode.ENGLISH) return AppResult.Success(input)

        return when (
            val result = getSuggestions(
                input = input,
                context = context,
                maxSuggestions = 1,
                targetLanguage = targetLanguage
            )
        ) {
            is AppResult.Success -> {
                val primary = result.data.firstOrNull()?.converted ?: input
                AppResult.Success(primary)
            }
            is AppResult.Error -> result
        }
    }
}
