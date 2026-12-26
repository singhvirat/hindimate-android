package com.hindimate.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPayloadExtractorTest {

    @Test
    fun `ongoing, secret, and group summary notifications are skipped`() {
        val ongoing = NotificationPayloadExtractor.extractFromFields(
            isOngoing = true,
            isGroupSummary = false,
            isSecretVisibility = false,
            title = "WhatsApp",
            text = "Backup in progress",
            bigText = null,
            latestMessagingStyleText = null
        )
        assertTrue(ongoing is NotificationExtractionResult.Skipped)

        val secret = NotificationPayloadExtractor.extractFromFields(
            isOngoing = false,
            isGroupSummary = false,
            isSecretVisibility = true,
            title = "Sender",
            text = "Private message",
            bigText = null,
            latestMessagingStyleText = null
        )
        assertTrue(secret is NotificationExtractionResult.Skipped)

        val groupSummary = NotificationPayloadExtractor.extractFromFields(
            isOngoing = false,
            isGroupSummary = true,
            isSecretVisibility = false,
            title = "WhatsApp",
            text = "3 messages from 2 chats",
            bigText = null,
            latestMessagingStyleText = null
        )
        assertTrue(groupSummary is NotificationExtractionResult.Skipped)
    }

    @Test
    fun `missing text or hidden lockscreen placeholders are skipped`() {
        assertTrue(
            NotificationPayloadExtractor.extractFromFields(
                isOngoing = false,
                isGroupSummary = false,
                isSecretVisibility = false,
                title = "WhatsApp",
                text = null,
                bigText = null,
                latestMessagingStyleText = null
            ) is NotificationExtractionResult.Skipped
        )

        assertTrue(
            NotificationPayloadExtractor.extractFromFields(
                isOngoing = false,
                isGroupSummary = false,
                isSecretVisibility = false,
                title = "WhatsApp",
                text = "Contents hidden",
                bigText = null,
                latestMessagingStyleText = null
            ) is NotificationExtractionResult.Skipped
        )

        assertTrue(
            NotificationPayloadExtractor.extractFromFields(
                isOngoing = false,
                isGroupSummary = false,
                isSecretVisibility = false,
                title = "WhatsApp",
                text = "5 new messages",
                bigText = null,
                latestMessagingStyleText = null
            ) is NotificationExtractionResult.Skipped
        )
    }

    @Test
    fun `extracts MessagingStyle or bigText cleanly and bounds length`() {
        val result = NotificationPayloadExtractor.extractFromFields(
            isOngoing = false,
            isGroupSummary = false,
            isSecretVisibility = false,
            title = "  Rahul  ",
            text = "Summary",
            bigText = "Big text fallback",
            latestMessagingStyleText = "I will reach home by 7 PM."
        )

        assertTrue(result is NotificationExtractionResult.Extracted)
        val extracted = result as NotificationExtractionResult.Extracted
        assertEquals("Rahul", extracted.senderTitle)
        assertEquals("I will reach home by 7 PM.", extracted.messageText)

        val longResult = NotificationPayloadExtractor.extractFromFields(
            isOngoing = false,
            isGroupSummary = false,
            isSecretVisibility = false,
            title = null,
            text = "a".repeat(800),
            bigText = null,
            latestMessagingStyleText = null
        ) as NotificationExtractionResult.Extracted
        assertEquals(500, longResult.messageText.length)
    }

    @Test
    fun `falls back to latest InboxStyle text line when text is group count`() {
        val result = NotificationPayloadExtractor.extractFromFields(
            isOngoing = false,
            isGroupSummary = false,
            isSecretVisibility = false,
            title = "Priya",
            text = "3 new messages",
            bigText = null,
            latestMessagingStyleText = null,
            latestTextLine = "Please call when you reach home"
        )

        assertTrue(result is NotificationExtractionResult.Extracted)
        val extracted = result as NotificationExtractionResult.Extracted
        assertEquals("Please call when you reach home", extracted.messageText)
    }
}
