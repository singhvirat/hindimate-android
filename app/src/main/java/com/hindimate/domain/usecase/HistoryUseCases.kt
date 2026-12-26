package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ObserveTranslationHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(query: String = ""): Flow<List<TranslationHistoryItem>> {
        return historyRepository.observeHistory(query.trim())
    }
}

class ObserveRecentTranslationsUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(limit: Int = 3): Flow<List<TranslationHistoryItem>> {
        return historyRepository.observeRecent(limit)
    }
}

class ObserveHistoryCountUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(): Flow<Int> = historyRepository.observeCount()
}

class SaveTranslationHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val preferencesRepository: AppPreferencesRepository
) {
    suspend operator fun invoke(result: TranslationResult): AppResult<Unit> {
        if (result.sourceText.isBlank() || result.translatedText.isBlank()) {
            return AppResult.Success(Unit)
        }
        val historyEnabled = preferencesRepository.foundationPreferences.first().historyEnabled
        if (!historyEnabled) {
            return AppResult.Success(Unit)
        }
        return historyRepository.saveTranslation(result)
    }
}

class DeleteHistoryItemUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(id: Long): AppResult<Unit> = historyRepository.deleteEntry(id)
}

class ClearTranslationHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(): AppResult<Unit> = historyRepository.clearHistory()
}
