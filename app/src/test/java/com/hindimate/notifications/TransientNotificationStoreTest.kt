package com.hindimate.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransientNotificationStoreTest {

    @Test
    fun `store orders newest first, bounds capacity, and clears cleanly`() {
        val store = TransientNotificationStore()

        repeat(TransientNotificationStore.MAX_TRANSIENT_ITEMS + 3) { index ->
            store.add(
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                senderTitle = "Sender $index",
                originalSnippet = "Message $index",
                translatedText = "संदेश $index",
                detectedSourceLanguage = "en",
                receivedAt = index.toLong()
            )
        }

        val items = store.items.value
        assertEquals(TransientNotificationStore.MAX_TRANSIENT_ITEMS, items.size)
        assertEquals("Sender 12", items.first().senderTitle)

        store.clear()
        assertTrue(store.items.value.isEmpty())
    }
}
