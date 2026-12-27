package com.hindimate.feature.writing

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantResult
import com.hindimate.domain.usecase.RunWritingAssistantUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WritingAssistantViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `applying sample triggers use case and populates result`() = runTest {
        val useCase = mockk<RunWritingAssistantUseCase>()
        val expected = WritingAssistantResult(
            originalText = "तुम आओ",
            rewrittenText = "कृपया आप आएँ।",
            action = WritingAction.FORMAL_TONE,
            providerNote = "Offline"
        )
        coEvery {
            useCase.invoke("तुम आओ", WritingAction.FORMAL_TONE, IndicLanguage.HINDI)
        } returns AppResult.Success(expected)

        val viewModel = WritingAssistantViewModel(useCase)
        viewModel.onApplySample("तुम आओ", WritingAction.FORMAL_TONE)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(expected, viewModel.uiState.value.result)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.onClear()
        assertEquals("", viewModel.uiState.value.inputText)
        assertNull(viewModel.uiState.value.result)
    }
}
