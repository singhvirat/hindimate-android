package com.hindimate.domain.repository

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationResult

interface TranslationRepository {
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): AppResult<TranslationResult>

    suspend fun detectLanguage(text: String): AppResult<String?>

    suspend fun isOfflineModelReady(languageCode: String): Boolean

    suspend fun downloadOfflineModels(vararg languageCodes: String): AppResult<Unit>
}
