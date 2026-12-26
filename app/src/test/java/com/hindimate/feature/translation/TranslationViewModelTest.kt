package com.hindimate.feature.translation

import com.hindimate.app.share.SharedTextEvent
import com.hindimate.app.share.SharedTextPayload
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.TranslationRepository
import com.hindimate.domain.usecase.DetectLanguageUseCase
import com.hindimate.domain.usecase.SaveTranslationHistoryUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class TranslationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: TranslationRepository
    private lateinit var saveHistoryUseCase: SaveTranslationHistoryUseCase
    private lateinit var viewModel: TranslationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        saveHistoryUseCase = mockk(relaxed = true)
        coEvery { repository.isOfflineModelReady(any()) } returns false
        val detect = DetectLanguageUseCase(repository)
        val translate = TranslateTextUseCase(repository, detect)
        viewModel = TranslationViewModel(translate, repository, saveHistoryUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `translate updates output, detected language, and clears error`() = runTest {
        coEvery { repository.detectLanguage("Good morning") } returns AppResult.Success("en")
        coEvery { repository.translate("Good morning", "en", "hi") } returns AppResult.Success(
            TranslationResult("Good morning", "सुप्रभात", "en", "hi")
        )

        viewModel.onSourceTextChanged("Good morning")
        viewModel.onTranslate()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("सुप्रभात", state.translatedText)
        assertEquals(TranslationLanguage.ENGLISH, state.detectedSourceLanguage)
        assertNull(state.errorMessage)
        coVerify(exactly = 1) { saveHistoryUseCase.invoke(any()) }
    }

    @Test
    fun `error state supports retry and recovers on next attempt`() = runTest {
        coEvery { repository.detectLanguage("Hello") } returns AppResult.Success("en")
        coEvery { repository.translate("Hello", "en", "hi") } returnsMany listOf(
            AppResult.Error("No internet connection"),
            AppResult.Success(TranslationResult("Hello", "नमस्ते", "en", "hi"))
        )

        viewModel.onSourceTextChanged("Hello")
        viewModel.onTranslate()
        advanceUntilIdle()
        assertEquals("No internet connection", viewModel.uiState.value.errorMessage)

        viewModel.onRetry()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("नमस्ते", viewModel.uiState.value.translatedText)
    }

    @Test
    fun `swap languages flips source and target and swaps text`() = runTest {
        coEvery { repository.translate("Hello", "en", "hi") } returns AppResult.Success(
            TranslationResult("Hello", "नमस्ते", "en", "hi")
        )

        viewModel.onSourceLanguageSelected(TranslationLanguage.ENGLISH)
        viewModel.onSourceTextChanged("Hello")
        viewModel.onTranslate()
        advanceUntilIdle()

        viewModel.onSwapLanguages()
        val state = viewModel.uiState.value
        assertEquals(TranslationLanguage.HINDI, state.sourceLanguage)
        assertEquals(TranslationLanguage.ENGLISH, state.targetLanguage)
        assertEquals("नमस्ते", state.sourceText)
        assertEquals("Hello", state.translatedText)
    }

    @Test
    fun `downloadOfflineModels updates readiness flag`() = runTest {
        coEvery { repository.downloadOfflineModels("en", "hi") } returns AppResult.Success(Unit)

        viewModel.onDownloadOfflineModels()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.offlineModelsReady == true)
    }

    @Test
    fun `valid shared text auto-translates and displays non-save notice`() = runTest {
        coEvery { repository.detectLanguage("Dinner at 8 PM") } returns AppResult.Success("en")
        coEvery { repository.translate("Dinner at 8 PM", "en", "hi") } returns AppResult.Success(
            TranslationResult("Dinner at 8 PM", "रात 8 बजे डिनर", "en", "hi")
        )

        viewModel.onSharedTextReceived(
            SharedTextEvent(
                id = 1L,
                payload = SharedTextPayload.Valid("Dinner at 8 PM", wasTruncated = false, originalLength = 14)
            )
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Dinner at 8 PM", state.sourceText)
        assertEquals("रात 8 बजे डिनर", state.translatedText)
        assertTrue(state.shareNotice?.contains("not saved automatically") == true)
        assertNull(state.errorMessage)
        coVerify(exactly = 0) { saveHistoryUseCase.invoke(any()) }
    }

    @Test
    fun `invalid shared text displays error without translating`() = runTest {
        viewModel.onSharedTextReceived(
            SharedTextEvent(
                id = 2L,
                payload = SharedTextPayload.Invalid("No text was found in the shared message.")
            )
        )

        val state = viewModel.uiState.value
        assertEquals("No text was found in the shared message.", state.errorMessage)
        assertEquals("", state.translatedText)
    }
}
