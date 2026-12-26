package com.hindimate.data.repository

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.core.database.TranslationHistoryDao
import com.hindimate.data.mapper.toDomain
import com.hindimate.data.mapper.toHistoryEntity
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val dao: TranslationHistoryDao,
    private val dispatchers: AppDispatchers
) : HistoryRepository {

    override fun observeHistory(query: String): Flow<List<TranslationHistoryItem>> {
        val sourceFlow = if (query.isBlank()) dao.observeAll() else dao.search(query)
        return sourceFlow
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) }
    }

    override fun observeRecent(limit: Int): Flow<List<TranslationHistoryItem>> {
        return dao.observeRecent(limit)
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) }
    }

    override fun observeCount(): Flow<Int> {
        return dao.observeCount().catch { emit(0) }
    }

    override suspend fun saveTranslation(
        result: TranslationResult,
        createdAt: Long
    ): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            dao.insert(result.toHistoryEntity(createdAt))
            AppResult.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error("Unable to save translation history.", cause = t)
        }
    }

    override suspend fun deleteEntry(id: Long): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            dao.deleteById(id)
            AppResult.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error("Unable to delete translation entry.", cause = t)
        }
    }

    override suspend fun clearHistory(): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            dao.clearAll()
            AppResult.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error("Unable to clear translation history.", cause = t)
        }
    }
}
