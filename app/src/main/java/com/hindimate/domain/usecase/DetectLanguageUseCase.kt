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

        // Fast Devanagari script heuristic before or if on-device ID is inconclusive
        val hasDevanagari = trimmed.any { it in DEVANAGARI_RANGE }
        return when (val result = repository.detectLanguage(trimmed.take(MAX_SAMPLE_LENGTH))) {
            is AppResult.Success -> {
                val detected = result.data
                val resolved = when {
                    detected != null && detected != UNDETERMINED_CODE -> detected
                    hasDevanagari -> TranslationLanguage.HINDI.code
                    else -> null
                }
                AppResult.Success(resolved)
            }
            is AppResult.Error -> {
                if (hasDevanagari) AppResult.Success(TranslationLanguage.HINDI.code) else result
            }
        }
    }

    companion object {
        private val DEVANAGARI_RANGE = '\u0900'..'\u097F'
        private const val UNDETERMINED_CODE = "und"
        private const val MAX_SAMPLE_LENGTH = 500
    }
}
