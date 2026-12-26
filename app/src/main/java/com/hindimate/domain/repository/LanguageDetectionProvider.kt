package com.hindimate.domain.repository

interface LanguageDetectionProvider {
    suspend fun detectLanguage(text: String): String?
}
