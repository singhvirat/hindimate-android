package com.hindimate.feature.notifications

import com.hindimate.domain.repository.TranslationRepository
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

        val viewModel = NotificationTranslationViewModel(store, repository)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.translations.value.size)
        assertEquals(true, viewModel.offlineModelsReady.value)

        viewModel.onClearTransientTranslations()
        assertTrue(viewModel.translations.value.isEmpty())
    }
}
