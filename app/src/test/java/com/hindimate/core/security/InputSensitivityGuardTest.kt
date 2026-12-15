package com.hindimate.core.security

import android.text.InputType
import android.view.inputmethod.EditorInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputSensitivityGuardTest {

    @Test
    fun `null editor info is not marked sensitive`() {
        assertFalse(InputSensitivityGuard.isSensitiveInput(null))
    }

    @Test
    fun `text password variations are detected as sensitive`() {
        assertTrue(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
                imeOptions = 0
            )
        )
        assertTrue(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                imeOptions = 0
            )
        )
        assertTrue(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                imeOptions = 0
            )
        )
    }

    @Test
    fun `number password variation is detected as sensitive`() {
        assertTrue(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                imeOptions = 0
            )
        )
    }

    @Test
    fun `no personalized learning ime flag is detected as sensitive`() {
        assertTrue(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_TEXT,
                imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            )
        )
    }

    @Test
    fun `normal text field is not marked sensitive`() {
        assertFalse(
            InputSensitivityGuard.isSensitiveFlags(
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                imeOptions = EditorInfo.IME_ACTION_SEND
            )
        )
    }
}
