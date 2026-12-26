package com.hindimate.data.repository

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.core.database.TranslationHistoryDao
import com.hindimate.core.database.TranslationHistoryEntity
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.HistoryRepository
import com.hindimate.domain.usecase.SaveTranslationHistoryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HistoryRepositoryAndUseCasesTest {

    private val dispatchers = object : AppDispatchers {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private lateinit var dao: TranslationHistoryDao
    private lateinit var repository: HistoryRepositoryImpl

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        repository = HistoryRepositoryImpl(dao, dispatchers)
    }

    @Test
    fun `observeHistory switches between observeAll and search based on query`() = runTest {
        val sample = TranslationHistoryEntity(
            id = 1L,
            sourceText = "Hello",
            translatedText = "नमस्ते",
            sourceLanguage = "en",
            targetLanguage = "hi",
            createdAt = 1000L
        )
        every { dao.observeAll() } returns flowOf(listOf(sample))
        every { dao.search("Hello") } returns flowOf(listOf(sample))

        val all = repository.observeHistory("").first()
        assertEquals(1, all.size)
        assertEquals("नमस्ते", all.first().translatedText)

        val searched = repository.observeHistory("Hello").first()
        assertEquals(1, searched.size)
    }

    @Test
    fun `save, delete, and clear handle database failures gracefully`() = runTest {
        coEvery { dao.insert(any()) } returns 1L
        val saved = repository.saveTranslation(TranslationResult("Hi", "नमस्ते", "en", "hi"), 123L)
        assertEquals(AppResult.Success(Unit), saved)

        coEvery { dao.deleteById(1L) } throws RuntimeException("db error")
        val deletedErr = repository.deleteEntry(1L)
        assertTrue(deletedErr is AppResult.Error)

        coEvery { dao.clearAll() } returns 1
        assertEquals(AppResult.Success(Unit), repository.clearHistory())
    }

    @Test
    fun `SaveTranslationHistoryUseCase respects historyEnabled preference`() = runTest {
        val mockRepo = mockk<HistoryRepository>(relaxed = true)
        val prefsRepo = mockk<AppPreferencesRepository>()
        val useCase = SaveTranslationHistoryUseCase(mockRepo, prefsRepo)
        val result = TranslationResult("Hello", "नमस्ते", "en", "hi")

        every { prefsRepo.foundationPreferences } returns flowOf(AppFoundationPreferences(historyEnabled = false))
        useCase(result)
        coVerify(exactly = 0) { mockRepo.saveTranslation(any(), any()) }

        every { prefsRepo.foundationPreferences } returns flowOf(AppFoundationPreferences(historyEnabled = true))
        coEvery { mockRepo.saveTranslation(result, any()) } returns AppResult.Success(Unit)
        useCase(result)
        coVerify(exactly = 1) { mockRepo.saveTranslation(result, any()) }
    }
}
