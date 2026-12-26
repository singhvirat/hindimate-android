package com.hindimate.notifications

import android.app.Notification
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification

sealed interface NotificationExtractionResult {
    data class Extracted(
        val senderTitle: String?,
        val messageText: String
    ) : NotificationExtractionResult

    data class Skipped(val reason: String) : NotificationExtractionResult
}

/**
 * Extracts readable message text from Android notification payloads while
 * respecting ongoing, group-summary, and secret-visibility restrictions.
 */
object NotificationPayloadExtractor {

    private const val MAX_SNIPPET_LENGTH = 500
    private val HIDDEN_PLACEHOLDERS = setOf(
        "new message",
        "new messages",
        "contents hidden",
        "sensitive notification content hidden",
        "message"
    )
    private val GROUP_COUNT_REGEX = Regex("^\\d+\\s+new\\s+messages?$", RegexOption.IGNORE_CASE)

    fun extract(sbn: StatusBarNotification?): NotificationExtractionResult {
        if (sbn == null) return NotificationExtractionResult.Skipped("Empty notification")
        val notification = sbn.notification ?: return NotificationExtractionResult.Skipped("No notification payload")
        val extras = notification.extras

        val isOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0
        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        val isSecretVisibility = notification.visibility == Notification.VISIBILITY_SECRET

        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val messagesText = extractLatestMessagingStyleText(extras)

        return extractFromFields(
            isOngoing = isOngoing,
            isGroupSummary = isGroupSummary,
            isSecretVisibility = isSecretVisibility,
            title = title,
            text = text,
            bigText = bigText,
            latestMessagingStyleText = messagesText
        )
    }

    internal fun extractFromFields(
        isOngoing: Boolean,
        isGroupSummary: Boolean,
        isSecretVisibility: Boolean,
        title: String?,
        text: String?,
        bigText: String?,
        latestMessagingStyleText: String?
    ): NotificationExtractionResult {
        if (isOngoing) {
            return NotificationExtractionResult.Skipped("Ongoing system notification ignored")
        }
        if (isSecretVisibility) {
            return NotificationExtractionResult.Skipped("Hidden by notification privacy visibility")
        }
        if (isGroupSummary) {
            return NotificationExtractionResult.Skipped("Grouped summary notification ignored")
        }

        val candidate = listOfNotNull(
            latestMessagingStyleText?.trim()?.takeIf { it.isNotEmpty() },
            bigText?.trim()?.takeIf { it.isNotEmpty() },
            text?.trim()?.takeIf { it.isNotEmpty() }
        ).firstOrNull()
            ?: return NotificationExtractionResult.Skipped("Message text unavailable in notification payload")

        if (candidate.lowercase() in HIDDEN_PLACEHOLDERS || GROUP_COUNT_REGEX.matches(candidate)) {
            return NotificationExtractionResult.Skipped("Message content hidden or summarized")
        }

        return NotificationExtractionResult.Extracted(
            senderTitle = title?.trim()?.takeIf { it.isNotEmpty() },
            messageText = candidate.take(MAX_SNIPPET_LENGTH)
        )
    }

    private fun extractLatestMessagingStyleText(extras: Bundle?): String? {
        if (extras == null) return null
        val parcelables = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.filterIsInstance<Bundle>()?.toTypedArray()
        } ?: return null

        val lastBundle = parcelables.lastOrNull() ?: return null
        return lastBundle.getCharSequence("text")?.toString()
    }
}
