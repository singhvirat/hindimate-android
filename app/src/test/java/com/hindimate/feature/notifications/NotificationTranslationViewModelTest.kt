package com.hindimate.feature.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.hindimate.notifications.TransientNotificationStore

class NotificationTranslationViewModelTest {

    @Test
    fun `viewModel exposes transient store and clears it on action`() {
        val store = TransientNotificationStore()
        store.add(
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            senderTitle = "Amit",
            originalSnippet = "See you tomorrow",
            translatedText = "कल मिलते हैं",
            detectedSourceLanguage = "en"
        )

        val viewModel = NotificationTranslationViewModel(store)
        assertEquals(1, viewModel.translations.value.size)

        viewModel.onClearTransientTranslations()
        assertTrue(viewModel.translations.value.isEmpty())
    }
}
