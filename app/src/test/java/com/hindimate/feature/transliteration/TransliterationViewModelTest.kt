package com.hindimate.feature.transliteration

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationRepository
import com.hindimate.domain.usecase.ConvertHinglishTextUseCase
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransliterationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: TransliterationRepository = mockk()
    private lateinit var viewModel: TransliterationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val getSuggestions = GetTransliterationSuggestionsUseCase(repository)
        val convert = ConvertHinglishTextUseCase(getSuggestions)
        viewModel = TransliterationViewModel(getSuggestions, convert)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `typing input triggers debounced suggestions and updates output`() = runTest {
        coEvery { repository.getSuggestions("namaste", null) } returns AppResult.Success(
            listOf(
                TransliterationSuggestion("namaste", "नमस्ते", 0.96f),
                TransliterationSuggestion("namaste", "नमसते", 0.72f)
            )
        )

        viewModel.onInputChanged("namaste")
        advanceTimeBy(120)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("नमस्ते", state.outputText)
        assertEquals(2, state.suggestions.size)
        assertEquals(0, state.selectedSuggestionIndex)
        assertNull(state.errorMessage)
    }

    @Test
    fun `selecting second suggestion updates outputText`() = runTest {
        coEvery { repository.getSuggestions("kisan", null) } returns AppResult.Success(
            listOf(
                TransliterationSuggestion("kisan", "किसान", 0.95f),
                TransliterationSuggestion("kisan", "किसन", 0.80f)
            )
        )

        viewModel.onApplySample("kisan")
        advanceUntilIdle()
        viewModel.onSuggestionSelected(1)

        assertEquals(1, viewModel.uiState.value.selectedSuggestionIndex)
        assertEquals("किसन", viewModel.uiState.value.outputText)
    }

    @Test
    fun `switching to English mode preserves original text and clear resets state`() = runTest {
        viewModel.onInputChanged("hello")
        viewModel.onScriptModeChanged(InputScriptMode.ENGLISH)
        advanceTimeBy(120)
        advanceUntilIdle()

        assertEquals("hello", viewModel.uiState.value.outputText)

        viewModel.onClear()
        assertEquals("", viewModel.uiState.value.inputText)
        assertEquals("", viewModel.uiState.value.outputText)
        assertTrue(viewModel.uiState.value.suggestions.isEmpty())
    }

    @Test
    fun `repository error surfaces user friendly error message`() = runTest {
        coEvery { repository.getSuggestions("err", null) } returns AppResult.Error("Failed to convert")

        viewModel.onInputChanged("err")
        viewModel.onConvertNow()
        advanceUntilIdle()

        assertEquals("Failed to convert", viewModel.uiState.value.errorMessage)
    }
}
