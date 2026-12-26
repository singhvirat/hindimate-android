package com.hindimate.notifications

import android.app.Notification
import android.app.Person
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification

sealed interface NotificationExtractionResult {
    data class Extracted(
        val senderTitle: String?,
        val messageText: String,
        val conversationTitle: String? = null
    ) : NotificationExtractionResult

    data class Skipped(val reason: String) : NotificationExtractionResult
}

/**
 * Extracts readable message text from Android notification payloads (MessagingStyle,
 * BigText, InboxStyle text lines, or standard text) while respecting ongoing,
 * group-summary, and secret-visibility restrictions.
 */
object NotificationPayloadExtractor {

    private const val MAX_SNIPPET_LENGTH = 500
    private val HIDDEN_PLACEHOLDERS = setOf(
        "new message",
        "new messages",
        "contents hidden",
        "sensitive notification content hidden",
        "message",
        "checking for new messages",
        "checking for messages"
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
        val conversationTitle = extras?.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val textLinesLast = extras?.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.lastOrNull()?.toString()
        val messaging = extractLatestMessagingStyle(extras)

        val resolvedSender = messaging?.sender ?: title
        val resolvedConversation = conversationTitle?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals(resolvedSender?.trim(), ignoreCase = true)
        } ?: title?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals(resolvedSender?.trim(), ignoreCase = true)
        }

        return extractFromFields(
            isOngoing = isOngoing,
            isGroupSummary = isGroupSummary,
            isSecretVisibility = isSecretVisibility,
            title = resolvedSender,
            text = text,
            bigText = bigText,
            latestMessagingStyleText = messaging?.text,
            latestTextLine = textLinesLast,
            conversationTitle = resolvedConversation
        )
    }

    internal fun extractFromFields(
        isOngoing: Boolean,
        isGroupSummary: Boolean,
        isSecretVisibility: Boolean,
        title: String?,
        text: String?,
        bigText: String?,
        latestMessagingStyleText: String?,
        latestTextLine: String? = null,
        conversationTitle: String? = null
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
            latestTextLine?.trim()?.takeIf { it.isNotEmpty() && !isHiddenOrCount(it) },
            bigText?.trim()?.takeIf { it.isNotEmpty() && !isHiddenOrCount(it) },
            text?.trim()?.takeIf { it.isNotEmpty() }
        ).firstOrNull()
            ?: return NotificationExtractionResult.Skipped("Message text unavailable in notification payload")

        if (isHiddenOrCount(candidate)) {
            return NotificationExtractionResult.Skipped("Message content hidden or summarized")
        }

        return NotificationExtractionResult.Extracted(
            senderTitle = title?.trim()?.takeIf { it.isNotEmpty() },
            messageText = candidate.take(MAX_SNIPPET_LENGTH),
            conversationTitle = conversationTitle?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    private fun isHiddenOrCount(value: String): Boolean {
        val lower = value.trim().lowercase()
        return lower in HIDDEN_PLACEHOLDERS || GROUP_COUNT_REGEX.matches(lower)
    }

    private data class MessagingPayload(
        val sender: String?,
        val text: String
    )

    private fun extractLatestMessagingStyle(extras: Bundle?): MessagingPayload? {
        if (extras == null) return null
        val parcelables = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.filterIsInstance<Bundle>()?.toTypedArray()
        } ?: return null

        for (bundle in parcelables.reversed()) {
            val msgText = bundle.getCharSequence("text")?.toString()?.trim()
            if (!msgText.isNullOrEmpty() && !isHiddenOrCount(msgText)) {
                val sender = extractSenderFromBundle(bundle)
                return MessagingPayload(sender = sender, text = msgText)
            }
        }
        return null
    }

    private fun extractSenderFromBundle(bundle: Bundle): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val person = bundle.getParcelable("sender_person", Person::class.java)
            person?.name?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            val person = bundle.getParcelable<Person>("sender_person")
            person?.name?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        }
        return bundle.getCharSequence("sender")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    }
}
