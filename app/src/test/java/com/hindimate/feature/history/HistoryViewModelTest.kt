package com.hindimate.feature.history

import app.cash.turbine.test
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.repository.HistoryRepository
import com.hindimate.domain.usecase.ClearTranslationHistoryUseCase
import com.hindimate.domain.usecase.DeleteHistoryItemUseCase
import com.hindimate.domain.usecase.ObserveTranslationHistoryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: HistoryRepository
    private lateinit var viewModel: HistoryViewModel

    private val item1 = TranslationHistoryItem(1L, "Hello", "नमस्ते", "en", "hi", 100L)
    private val item2 = TranslationHistoryItem(2L, "Good night", "शुभ रात्रि", "en", "hi", 200L)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        every { repository.observeHistory("") } returns flowOf(listOf(item2, item1))
        every { repository.observeHistory("night") } returns flowOf(listOf(item2))

        viewModel = HistoryViewModel(
            observeHistoryUseCase = ObserveTranslationHistoryUseCase(repository),
            deleteHistoryItemUseCase = DeleteHistoryItemUseCase(repository),
            clearHistoryUseCase = ClearTranslationHistoryUseCase(repository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search query filters observed history items`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            assertEquals(2, expectMostRecentItem().items.size)

            viewModel.onSearchQueryChanged("night")
            advanceUntilIdle()
            val filtered = expectMostRecentItem()
            assertEquals("night", filtered.searchQuery)
            assertEquals(listOf(item2), filtered.items)
        }
    }

    @Test
    fun `delete and clearAll delegate to repository`() = runTest {
        coEvery { repository.deleteEntry(1L) } returns AppResult.Success(Unit)
        coEvery { repository.clearHistory() } returns AppResult.Success(Unit)

        viewModel.onDeleteItem(1L)
        viewModel.onClearAll()
        advanceUntilIdle()

        coVerify { repository.deleteEntry(1L) }
        coVerify { repository.clearHistory() }
    }
}
