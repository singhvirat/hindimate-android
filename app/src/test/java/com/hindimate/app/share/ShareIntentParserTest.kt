package com.hindimate.app.share

import android.content.Intent
import com.hindimate.domain.usecase.TranslateTextUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareIntentParserTest {

    @Test
    fun `non ACTION_SEND intent returns null`() {
        assertNull(
            ShareIntentParser.parse(
                action = Intent.ACTION_MAIN,
                mimeType = "text/plain",
                extraText = "Hello"
            )
        )
        assertNull(
            ShareIntentParser.parse(
                action = null,
                mimeType = "text/plain",
                extraText = "Hello"
            )
        )
    }

    @Test
    fun `valid plain text share returns trimmed Valid payload`() {
        val result = ShareIntentParser.parse(
            action = Intent.ACTION_SEND,
            mimeType = "text/plain; charset=utf-8",
            extraText = "  I will reach home by 7 PM.  "
        )

        assertTrue(result is SharedTextPayload.Valid)
        val valid = result as SharedTextPayload.Valid
        assertEquals("I will reach home by 7 PM.", valid.text)
        assertFalse(valid.wasTruncated)
    }

    @Test
    fun `empty or blank shared content returns Invalid`() {
        val result = ShareIntentParser.parse(
            action = Intent.ACTION_SEND,
            mimeType = "text/plain",
            extraText = "   \n  ",
            extraSubject = ""
        )

        assertTrue(result is SharedTextPayload.Invalid)
    }

    @Test
    fun `unsupported mime type returns Invalid`() {
        val result = ShareIntentParser.parse(
            action = Intent.ACTION_SEND,
            mimeType = "image/png",
            extraText = "ignored"
        )

        assertTrue(result is SharedTextPayload.Invalid)
    }

    @Test
    fun `very long shared text is truncated safely within max length`() {
        val longText = "word ".repeat(1_200) // ~6000 chars
        val result = ShareIntentParser.parse(
            action = Intent.ACTION_SEND,
            mimeType = "text/plain",
            extraText = longText
        )

        assertTrue(result is SharedTextPayload.Valid)
        val valid = result as SharedTextPayload.Valid
        assertTrue(valid.wasTruncated)
        assertTrue(valid.text.length <= TranslateTextUseCase.MAX_INPUT_LENGTH)
        assertTrue(valid.originalLength > TranslateTextUseCase.MAX_INPUT_LENGTH)
    }

    @Test
    fun `falls back to EXTRA_SUBJECT when EXTRA_TEXT is blank`() {
        val result = ShareIntentParser.parse(
            action = Intent.ACTION_SEND,
            mimeType = "text/plain",
            extraText = null,
            extraSubject = "Meeting at 5 PM"
        )

        assertTrue(result is SharedTextPayload.Valid)
        assertEquals("Meeting at 5 PM", (result as SharedTextPayload.Valid).text)
    }
}
