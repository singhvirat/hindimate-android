package com.hindimate.feature.privacy

import app.cash.turbine.test
import com.hindimate.core.common.AppResult
import com.hindimate.domain.repository.HistoryRepository
import com.hindimate.domain.usecase.ClearTranslationHistoryUseCase
import com.hindimate.domain.usecase.ObserveHistoryCountUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
class PrivacyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val countFlow = MutableStateFlow(3)
    private lateinit var repository: HistoryRepository
    private lateinit var viewModel: PrivacyViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        every { repository.observeCount() } returns countFlow
        viewModel = PrivacyViewModel(
            observeHistoryCountUseCase = ObserveHistoryCountUseCase(repository),
            clearTranslationHistoryUseCase = ClearTranslationHistoryUseCase(repository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `deleteAllHistory clears count and emits confirmation feedback`() = runTest {
        coEvery { repository.clearHistory() } coAnswers {
            countFlow.value = 0
            AppResult.Success(Unit)
        }

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            assertEquals(3, expectMostRecentItem().savedHistoryCount)

            viewModel.onDeleteAllHistory()
            advanceUntilIdle()
            val updated = expectMostRecentItem()
            assertEquals(0, updated.savedHistoryCount)
            assertEquals("All translation history deleted.", updated.message)
        }
    }
}
