package com.hindimate.data.translation

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import com.google.mlkit.nl.languageid.LanguageIdentifier
import com.hindimate.core.common.AppDispatchers
import com.hindimate.domain.repository.LanguageDetectionProvider
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MlKitLanguageDetectionProvider @Inject constructor(
    private val dispatchers: AppDispatchers
) : LanguageDetectionProvider {

    private val client: LanguageIdentifier by lazy {
        LanguageIdentification.getClient(
            LanguageIdentificationOptions.Builder()
                .setConfidenceThreshold(CONFIDENCE_THRESHOLD)
                .build()
        )
    }

    override suspend fun detectLanguage(text: String): String? = withContext(dispatchers.default) {
        if (text.isBlank()) return@withContext null
        val tag = client.identifyLanguage(text).await()
        if (tag == UNDETERMINED) null else tag
    }

    companion object {
        private const val CONFIDENCE_THRESHOLD = 0.35f
        private const val UNDETERMINED = "und"
    }
}
