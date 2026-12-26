package com.hindimate.feature.notifications

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.TranslationRepository
import com.hindimate.domain.usecase.ConvertHinglishTextUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import com.hindimate.notifications.TransientNotificationStore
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationTranslationViewModelTest {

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
    fun `viewModel exposes transient store and clears it on action`() = runTest {
        val store = TransientNotificationStore()
        store.add(
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            senderTitle = "Amit",
            originalSnippet = "See you tomorrow",
            translatedText = "कल मिलते हैं",
            detectedSourceLanguage = "en"
        )
        val repository = mockk<TranslationRepository>(relaxed = true)
        coEvery { repository.isOfflineModelReady(any()) } returns true
        val convertUseCase = mockk<ConvertHinglishTextUseCase>(relaxed = true)
        val translateUseCase = mockk<TranslateTextUseCase>(relaxed = true)

        val viewModel = NotificationTranslationViewModel(
            transientStore = store,
            translationRepository = repository,
            convertHinglishTextUseCase = convertUseCase,
            translateTextUseCase = translateUseCase
        )
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.translations.value.size)
        assertEquals(true, viewModel.offlineModelsReady.value)

        viewModel.onClearTransientTranslations()
        assertTrue(viewModel.translations.value.isEmpty())
    }

    @Test
    fun `quick reply helper converts Hinglish templates and translates to English`() = runTest {
        val store = TransientNotificationStore()
        store.add(
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            senderTitle = "Priya",
            originalSnippet = "Are you coming today?",
            translatedText = "क्या तुम आज आ रहे हो?",
            detectedSourceLanguage = "en"
        )
        val item = store.items.value.first()
        val repository = mockk<TranslationRepository>(relaxed = true)
        coEvery { repository.isOfflineModelReady(any()) } returns true

        val convertUseCase = mockk<ConvertHinglishTextUseCase>()
        coEvery {
            convertUseCase.invoke("Theek hai", InputScriptMode.HINGLISH_TO_HINDI, null, IndicLanguage.HINDI)
        } returns AppResult.Success("ठीक है")

        val translateUseCase = mockk<TranslateTextUseCase>()
        coEvery {
            translateUseCase.invoke(any(), TranslationLanguage.AUTO.code, TranslationLanguage.ENGLISH.code)
        } answers {
            val text = firstArg<String>()
            val translated = if (text == "Theek hai") "Okay" else "Yes I am coming"
            AppResult.Success(
                TranslationResult(
                    sourceText = text,
                    translatedText = translated,
                    sourceLanguage = "hi",
                    targetLanguage = "en"
                )
            )
        }

        val viewModel = NotificationTranslationViewModel(
            transientStore = store,
            translationRepository = repository,
            convertHinglishTextUseCase = convertUseCase,
            translateTextUseCase = translateUseCase
        )

        viewModel.openQuickReply(item, IndicLanguage.HINDI)
        assertEquals(item, viewModel.quickReplyState.value.activeNotification)

        viewModel.onQuickReplyTemplateSelected("Theek hai")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("ठीक है", viewModel.quickReplyState.value.preparedOutput)

        viewModel.onQuickReplyModeChanged(QuickReplyMode.TO_ENGLISH)
        viewModel.onQuickReplyDraftChanged("Haan aa raha hoon")
        viewModel.prepareQuickReply()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("Yes I am coming", viewModel.quickReplyState.value.preparedOutput)

        viewModel.closeQuickReply()
        assertNull(viewModel.quickReplyState.value.activeNotification)
    }
}
