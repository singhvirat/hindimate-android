package com.hindimate.data.translation

import com.google.mlkit.common.MlKitException
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.network.NetworkMonitor
import com.hindimate.domain.model.TranslationException
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.TranslationProvider
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

interface OfflineModelController {
    suspend fun isModelDownloaded(languageCode: String): Boolean
    suspend fun downloadModels(vararg languageCodes: String)
}

@Singleton
class MlKitTranslationProvider @Inject constructor(
    private val dispatchers: AppDispatchers,
    private val networkMonitor: NetworkMonitor
) : TranslationProvider, OfflineModelController {

    private val translators = ConcurrentHashMap<Pair<String, String>, Translator>()
    private val modelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationResult = withContext(dispatchers.io) {
        val mlSource = mapLanguageCode(sourceLanguage)
            ?: throw TranslationException.UnsupportedLanguage(sourceLanguage)
        val mlTarget = mapLanguageCode(targetLanguage)
            ?: throw TranslationException.UnsupportedLanguage(targetLanguage)

        val srcReady = isMlKitModelDownloaded(mlSource)
        val tgtReady = isMlKitModelDownloaded(mlTarget)
        if ((!srcReady || !tgtReady) && !networkMonitor.isOnline()) {
            throw TranslationException.ModelDownloadRequired(
                "No internet connection. Connect once to download the offline language pack (~30 MB)."
            )
        }

        val translator = getOrCreateTranslator(mlSource, mlTarget)
        try {
            if (!srcReady || !tgtReady) {
                translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
            }
            val translated = translator.translate(text).await()
            TranslationResult(
                sourceText = text,
                translatedText = translated,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage
            )
        } catch (ex: MlKitException) {
            throw mapMlKitException(ex)
        }
    }

    override suspend fun isModelDownloaded(languageCode: String): Boolean = withContext(dispatchers.io) {
        val mlCode = mapLanguageCode(languageCode) ?: return@withContext false
        runCatching { isMlKitModelDownloaded(mlCode) }.getOrDefault(false)
    }

    override suspend fun downloadModels(vararg languageCodes: String) = withContext(dispatchers.io) {
        val mapped = languageCodes.mapNotNull { mapLanguageCode(it) }.distinct()
        if (mapped.isEmpty()) return@withContext

        val anyMissing = mapped.any { !isMlKitModelDownloaded(it) }
        if (anyMissing && !networkMonitor.isOnline()) {
            throw TranslationException.ModelDownloadRequired(
                "Connect to the internet to download offline English and Hindi translation packs."
            )
        }

        try {
            val conditions = DownloadConditions.Builder().build()
            for (code in mapped) {
                val model = TranslateRemoteModel.Builder(code).build()
                modelManager.download(model, conditions).await()
            }
        } catch (ex: MlKitException) {
            throw mapMlKitException(ex)
        }
    }

    private suspend fun isMlKitModelDownloaded(mlCode: String): Boolean {
        val model = TranslateRemoteModel.Builder(mlCode).build()
        return modelManager.isModelDownloaded(model).await()
    }

    private fun getOrCreateTranslator(source: String, target: String): Translator {
        val key = source to target
        return translators.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(source)
                .setTargetLanguage(target)
                .build()
            Translation.getClient(options)
        }
    }

    private fun mapLanguageCode(code: String): String? {
        return when (code.lowercase()) {
            "en" -> TranslateLanguage.ENGLISH
            "hi" -> TranslateLanguage.HINDI
            "mr" -> TranslateLanguage.MARATHI
            "gu" -> TranslateLanguage.GUJARATI
            "ta" -> TranslateLanguage.TAMIL
            "te" -> TranslateLanguage.TELUGU
            "bn" -> TranslateLanguage.BENGALI
            else -> TranslateLanguage.fromLanguageTag(code.lowercase())
        }
    }

    private fun mapMlKitException(ex: MlKitException): TranslationException {
        return when (ex.errorCode) {
            MlKitException.NOT_ENOUGH_SPACE -> TranslationException.ProviderFailure(
                "Not enough storage space to download the offline translation model.",
                ex
            )
            MlKitException.UNAVAILABLE,
            MlKitException.DEADLINE_EXCEEDED,
            MlKitException.ABORTED -> TranslationException.ModelDownloadRequired(
                "Unable to download translation model. Check your internet connection and retry.",
                ex
            )
            else -> TranslationException.ProviderFailure(
                "Translation failed right now. Please try again.",
                ex
            )
        }
    }
}
