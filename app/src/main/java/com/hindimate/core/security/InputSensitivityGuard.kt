package com.hindimate.core.security

import android.text.InputType
import android.view.inputmethod.EditorInfo

/**
 * Evaluates Android [EditorInfo] flags to determine whether an input field is
 * sensitive (e.g. passwords, PINs, or private/incognito input).
 */
object InputSensitivityGuard {

    fun isSensitiveInput(editorInfo: EditorInfo?): Boolean {
        if (editorInfo == null) return false
        return isSensitiveFlags(
            inputType = editorInfo.inputType,
            imeOptions = editorInfo.imeOptions
        )
    }

    internal fun isSensitiveFlags(inputType: Int, imeOptions: Int): Boolean {
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        val isTextPassword = inputClass == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            )

        val isNumberPassword = inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        val isNoPersonalizedLearning =
            (imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0

        return isTextPassword || isNumberPassword || isNoPersonalizedLearning
    }
}
