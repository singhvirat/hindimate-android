package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.TranslationRepository
import javax.inject.Inject

class TranslateTextUseCase @Inject constructor(
    private val repository: TranslationRepository,
    private val detectLanguage: DetectLanguageUseCase
) {
    suspend operator fun invoke(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): AppResult<TranslationResult> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return AppResult.Error("Please enter text to translate.")
        }
        if (trimmed.length > MAX_INPUT_LENGTH) {
            return AppResult.Error("Text is too long. Please keep translations under $MAX_INPUT_LENGTH characters.")
        }

        val target = TranslationLanguage.fromCode(targetLanguage)
            ?.takeIf { it != TranslationLanguage.AUTO }
            ?: return AppResult.Error("Unsupported target language: $targetLanguage")

        var detectedCode: String? = null
        val resolvedSourceCode = if (sourceLanguage.equals(TranslationLanguage.AUTO.code, ignoreCase = true)) {
            when (val detectResult = detectLanguage(trimmed)) {
                is AppResult.Success -> {
                    detectedCode = detectResult.data
                    when (detectedCode) {
                        TranslationLanguage.HINDI.code -> TranslationLanguage.HINDI.code
                        TranslationLanguage.ENGLISH.code -> TranslationLanguage.ENGLISH.code
                        null -> inferScriptFallback(trimmed)
                        else -> return AppResult.Error(
                            "Detected language '$detectedCode' is not supported yet. Currently English ↔ Hindi is supported."
                        )
                    }
                }
                is AppResult.Error -> inferScriptFallback(trimmed)
            }
        } else {
            val explicit = TranslationLanguage.fromCode(sourceLanguage)
                ?: return AppResult.Error("Unsupported source language: $sourceLanguage")
            explicit.code
        }

        // If Auto-detect resolved to the same language as target, pick the opposite supported language
        val finalTargetCode = if (resolvedSourceCode == target.code) {
            if (sourceLanguage.equals(TranslationLanguage.AUTO.code, ignoreCase = true)) {
                if (resolvedSourceCode == TranslationLanguage.ENGLISH.code) {
                    TranslationLanguage.HINDI.code
                } else {
                    TranslationLanguage.ENGLISH.code
                }
            } else {
                return AppResult.Success(
                    TranslationResult(
                        sourceText = trimmed,
                        translatedText = trimmed,
                        sourceLanguage = resolvedSourceCode,
                        targetLanguage = target.code,
                        detectedSourceLanguage = detectedCode
                    )
                )
            }
        } else {
            target.code
        }

        return when (val result = repository.translate(trimmed, resolvedSourceCode, finalTargetCode)) {
            is AppResult.Success -> AppResult.Success(
                result.data.copy(detectedSourceLanguage = detectedCode ?: result.data.detectedSourceLanguage)
            )
            is AppResult.Error -> result
        }
    }

    private fun inferScriptFallback(text: String): String {
        return if (text.any { it in '\u0900'..'\u097F' }) {
            TranslationLanguage.HINDI.code
        } else {
            TranslationLanguage.ENGLISH.code
        }
    }

    companion object {
        const val MAX_INPUT_LENGTH = 5_000
    }
}
