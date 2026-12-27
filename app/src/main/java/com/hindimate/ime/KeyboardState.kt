package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.ui.EmojiCategory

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
    val emojiCategory: EmojiCategory = EmojiCategory.SMILEYS,
    val shiftState: ShiftState = ShiftState.OFF,
    val scriptMode: InputScriptMode = InputScriptMode.HINGLISH_TO_HINDI,
    val indicLanguage: IndicLanguage = IndicLanguage.HINDI,
    val composingWord: String = "",
    val suggestions: List<TransliterationSuggestion> = emptyList(),
    val nextWordSuggestions: List<TransliterationSuggestion> = emptyList(),
    val isSensitiveField: Boolean = false,
    val isNumericInputOnly: Boolean = false,
    val imeAction: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
    val isMultiLine: Boolean = true,
    val suggestionsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val autoCapitalizeEnabled: Boolean = true,
    val doubleSpacePeriodEnabled: Boolean = true,
    val keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.NORMAL,
    val showNumberRow: Boolean = false,
    val themeStyle: KeyboardThemeStyle = KeyboardThemeStyle.MATCH_APP,
    val isDarkTheme: Boolean = false,
    val isTranslatingInKeyboard: Boolean = false,
    val quickTranslateStatus: String? = null
) {
    val isShifted: Boolean
        get() = shiftState != ShiftState.OFF

    val shouldShowSuggestions: Boolean
        get() = suggestionsEnabled && !isSensitiveField && scriptMode == InputScriptMode.HINGLISH_TO_HINDI

    val hasQuickTranslationSuggestion: Boolean
        get() = !isSensitiveField &&
            suggestions.any { it.original.startsWith(KeyboardEngine.TRANSLATE_REPLACE_PREFIX) }
}
