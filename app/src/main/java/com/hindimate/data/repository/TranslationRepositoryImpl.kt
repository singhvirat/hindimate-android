package com.hindimate.data.repository

import com.hindimate.core.common.AppResult
import com.hindimate.data.translation.OfflineModelController
import com.hindimate.domain.model.TranslationException
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.LanguageDetectionProvider
import com.hindimate.domain.repository.TranslationProvider
import com.hindimate.domain.repository.TranslationRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationRepositoryImpl @Inject constructor(
    private val translationProvider: TranslationProvider,
    private val languageDetectionProvider: LanguageDetectionProvider,
    private val offlineModelController: OfflineModelController
) : TranslationRepository {

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): AppResult<TranslationResult> {
        return try {
            val result = translationProvider.translate(
                text = text,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage
            )
            AppResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (te: TranslationException) {
            AppResult.Error(message = te.message ?: "Translation failed.", cause = te)
        } catch (t: Throwable) {
            AppResult.Error(
                message = "Unable to complete translation. Please try again.",
                cause = t
            )
        }
    }

    override suspend fun detectLanguage(text: String): AppResult<String?> {
        return try {
            AppResult.Success(languageDetectionProvider.detectLanguage(text))
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error(
                message = "Unable to detect input language.",
                cause = t
            )
        }
    }

    override suspend fun isOfflineModelReady(languageCode: String): Boolean {
        return offlineModelController.isModelDownloaded(languageCode)
    }

    override suspend fun downloadOfflineModels(vararg languageCodes: String): AppResult<Unit> {
        return try {
            offlineModelController.downloadModels(*languageCodes)
            AppResult.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (te: TranslationException) {
            AppResult.Error(message = te.message ?: "Model download failed.", cause = te)
        } catch (t: Throwable) {
            AppResult.Error(
                message = "Failed to download offline translation packs.",
                cause = t
            )
        }
    }
}
