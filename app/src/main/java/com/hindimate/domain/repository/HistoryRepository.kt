package com.hindimate.domain.repository

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationResult
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistory(query: String = ""): Flow<List<TranslationHistoryItem>>
    fun observeRecent(limit: Int = 3): Flow<List<TranslationHistoryItem>>
    fun observeCount(): Flow<Int>
    suspend fun saveTranslation(result: TranslationResult, createdAt: Long = System.currentTimeMillis()): AppResult<Unit>
    suspend fun deleteEntry(id: Long): AppResult<Unit>
    suspend fun clearHistory(): AppResult<Unit>
}
