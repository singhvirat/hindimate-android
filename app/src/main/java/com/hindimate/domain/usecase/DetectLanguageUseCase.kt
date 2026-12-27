package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.repository.TranslationRepository
import javax.inject.Inject

class DetectLanguageUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(text: String): AppResult<String?> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return AppResult.Success(null)

        val scriptFallback = inferScriptLanguageCode(trimmed)
        return when (val result = repository.detectLanguage(trimmed.take(MAX_SAMPLE_LENGTH))) {
            is AppResult.Success -> {
                val detected = result.data
                val resolved = when {
                    detected != null && detected != UNDETERMINED_CODE -> detected
                    scriptFallback != null -> scriptFallback
                    else -> null
                }
                AppResult.Success(resolved)
            }
            is AppResult.Error -> {
                if (scriptFallback != null) AppResult.Success(scriptFallback) else result
            }
        }
    }

    companion object {
        private const val UNDETERMINED_CODE = "und"
        private const val MAX_SAMPLE_LENGTH = 500

        internal fun inferScriptLanguageCode(text: String): String? = when {
            text.any { it in '\u0900'..'\u097F' } -> TranslationLanguage.HINDI.code
            text.any { it in '\u0980'..'\u09FF' } -> TranslationLanguage.BENGALI.code
            text.any { it in '\u0A80'..'\u0AFF' } -> TranslationLanguage.GUJARATI.code
            text.any { it in '\u0B80'..'\u0BFF' } -> TranslationLanguage.TAMIL.code
            text.any { it in '\u0C00'..'\u0C7F' } -> TranslationLanguage.TELUGU.code
            else -> null
        }
    }
}
