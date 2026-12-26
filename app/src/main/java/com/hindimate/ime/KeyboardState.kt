package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_PRIMARY,
    SYMBOLS_SECONDARY,
    EMOJI
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS_LOCK
}

data class KeyboardState(
    val layer: KeyboardLayer = KeyboardLayer.ALPHA,
    val shiftState: ShiftState = ShiftState.OFF,
    val scriptMode: InputScriptMode = InputScriptMode.HINGLISH_TO_HINDI,
    val composingWord: String = "",
    val suggestions: List<TransliterationSuggestion> = emptyList(),
    val isSensitiveField: Boolean = false,
    val isNumericInputOnly: Boolean = false,
    val imeAction: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
    val isMultiLine: Boolean = true,
    val suggestionsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val autoCapitalizeEnabled: Boolean = true,
    val keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.NORMAL,
    val showNumberRow: Boolean = false,
    val isDarkTheme: Boolean = false
) {
    val isShifted: Boolean
        get() = shiftState != ShiftState.OFF

    val shouldShowSuggestions: Boolean
        get() = suggestionsEnabled && !isSensitiveField && scriptMode == InputScriptMode.HINGLISH_TO_HINDI
}
