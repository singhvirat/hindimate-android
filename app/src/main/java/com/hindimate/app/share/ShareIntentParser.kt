package com.hindimate.app.share

import android.content.Intent
import com.hindimate.domain.usecase.TranslateTextUseCase

sealed interface SharedTextPayload {
    data class Valid(
        val text: String,
        val wasTruncated: Boolean,
        val originalLength: Int
    ) : SharedTextPayload

    data class Invalid(val reason: String) : SharedTextPayload
}

data class SharedTextEvent(
    val id: Long,
    val payload: SharedTextPayload
)

/**
 * Extracts and validates explicitly shared plain-text messages from Android [Intent.ACTION_SEND].
 * Never persists shared content.
 */
object ShareIntentParser {

    fun fromIntent(intent: Intent?): SharedTextPayload? {
        if (intent == null) return null
        val extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
        val extraSubject = intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)
        return parse(
            action = intent.action,
            mimeType = intent.type,
            extraText = extraText,
            extraSubject = extraSubject
        )
    }

    internal fun parse(
        action: String?,
        mimeType: String?,
        extraText: CharSequence?,
        extraSubject: CharSequence? = null
    ): SharedTextPayload? {
        if (action != Intent.ACTION_SEND) return null

        val normalizedMime = mimeType?.substringBefore(';')?.trim()?.lowercase()
        val isSupportedMime = normalizedMime == null ||
            normalizedMime == "text/plain" ||
            normalizedMime.startsWith("text/")
        if (!isSupportedMime) {
            return SharedTextPayload.Invalid("Only plain text messages can be translated.")
        }

        val raw = when {
            !extraText.isNullOrBlank() -> extraText.toString()
            !extraSubject.isNullOrBlank() -> extraSubject.toString()
            else -> ""
        }.trim()

        if (raw.isEmpty()) {
            return SharedTextPayload.Invalid("No text was found in the shared message.")
        }

        val maxLen = TranslateTextUseCase.MAX_INPUT_LENGTH
        return if (raw.length > maxLen) {
            SharedTextPayload.Valid(
                text = truncateCleanly(raw, maxLen),
                wasTruncated = true,
                originalLength = raw.length
            )
        } else {
            SharedTextPayload.Valid(
                text = raw,
                wasTruncated = false,
                originalLength = raw.length
            )
        }
    }

    private fun truncateCleanly(text: String, maxLen: Int): String {
        val slice = text.substring(0, maxLen)
        val lastSpace = slice.lastIndexOf(' ')
        return if (lastSpace >= maxLen - 80 && lastSpace > 0) {
            slice.substring(0, lastSpace).trimEnd()
        } else {
            slice.trimEnd()
        }
    }
}
