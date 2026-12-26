package com.hindimate.data.mapper

import com.hindimate.core.database.TranslationHistoryEntity
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationResult

fun TranslationHistoryEntity.toDomain(): TranslationHistoryItem {
    return TranslationHistoryItem(
        id = id,
        sourceText = sourceText,
        translatedText = translatedText,
        sourceLanguage = sourceLanguage,
        targetLanguage = targetLanguage,
        createdAt = createdAt
    )
}

fun TranslationResult.toHistoryEntity(createdAt: Long): TranslationHistoryEntity {
    return TranslationHistoryEntity(
        sourceText = sourceText,
        translatedText = translatedText,
        sourceLanguage = sourceLanguage,
        targetLanguage = targetLanguage,
        createdAt = createdAt
    )
}
