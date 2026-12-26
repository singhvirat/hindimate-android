package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.input.InputConnectionBridge

/**
 * Pure state-transition and InputConnection engine for the HindiMate keyboard.
 * Designed for deterministic unit testing without Android View dependencies.
 */
class KeyboardEngine(
    private val inputBridge: InputConnectionBridge,
    private val onRequestSuggestions: (word: String, context: String?) -> Unit,
    private val onCancelSuggestions: () -> Unit
) {
    var state: KeyboardState = KeyboardState()
        private set

    fun updatePreferences(
        defaultScriptMode: InputScriptMode,
        hapticsEnabled: Boolean,
        soundEnabled: Boolean,
        suggestionsEnabled: Boolean,
        autoCapitalizeEnabled: Boolean,
        keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.NORMAL,
        showNumberRow: Boolean = false,
        isDarkTheme: Boolean,
        applyDefaultScript: Boolean = false
    ): KeyboardState {
        state = state.copy(
            scriptMode = if (applyDefaultScript) defaultScriptMode else state.scriptMode,
            hapticsEnabled = hapticsEnabled,
            soundEnabled = soundEnabled,
            suggestionsEnabled = suggestionsEnabled,
            autoCapitalizeEnabled = autoCapitalizeEnabled,
            keyboardHeightMode = keyboardHeightMode,
            showNumberRow = showNumberRow,
            isDarkTheme = isDarkTheme,
            suggestions = if (!suggestionsEnabled) emptyList() else state.suggestions
        )
        return state
    }

    fun onStartInput(
        isSensitiveField: Boolean,
        isNumericOnly: Boolean,
        imeAction: Int,
        isMultiLine: Boolean,
        defaultScriptMode: InputScriptMode
    ): KeyboardState {
        onCancelSuggestions()
        val initialLayer = if (isNumericOnly) KeyboardLayer.SYMBOLS_PRIMARY else KeyboardLayer.ALPHA
        val shouldCap = !isSensitiveField &&
            !isNumericOnly &&
            defaultScriptMode == InputScriptMode.ENGLISH &&
            shouldAutoCapitalize()

        state = state.copy(
            layer = initialLayer,
            shiftState = if (shouldCap) ShiftState.ONCE else ShiftState.OFF,
            scriptMode = defaultScriptMode,
            composingWord = "",
            suggestions = emptyList(),
            isSensitiveField = isSensitiveField,
            isNumericInputOnly = isNumericOnly,
            imeAction = imeAction,
            isMultiLine = isMultiLine
        )
        return state
    }

    fun onFinishInput(): KeyboardState {
        onCancelSuggestions()
        state = state.copy(
            composingWord = "",
            suggestions = emptyList()
        )
        return state
    }

    fun onCharacter(rawChar: String): KeyboardState {
        if (rawChar.isEmpty()) return state

        val effectiveChar = if (state.layer == KeyboardLayer.ALPHA && state.isShifted && rawChar.length == 1 && rawChar[0].isLetter()) {
            rawChar.uppercase()
        } else {
            rawChar
        }

        val isComposingCandidate =
            !state.isSensitiveField &&
                state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI &&
                state.layer == KeyboardLayer.ALPHA &&
                effectiveChar.length == 1 &&
                (effectiveChar[0].isLetter() || (effectiveChar[0] == '\'' && state.composingWord.isNotEmpty()))

        if (isComposingCandidate) {
            val updatedWord = state.composingWord + effectiveChar
            inputBridge.setComposingText(updatedWord, 1)
            val nextShift = if (state.shiftState == ShiftState.ONCE) ShiftState.OFF else state.shiftState
            state = state.copy(
                composingWord = updatedWord,
                shiftState = nextShift
            )
            if (state.shouldShowSuggestions) {
                onRequestSuggestions(updatedWord, extractPrecedingContext(updatedWord))
            }
        } else {
            // If user typed punctuation while composing Hinglish word, auto-commit top suggestion first
            if (state.composingWord.isNotEmpty()) {
                val resolved = bestCandidateOrComposing()
                inputBridge.commitText(resolved + effectiveChar, 1)
                state = state.copy(composingWord = "", suggestions = emptyList())
                onCancelSuggestions()
            } else {
                inputBridge.commitText(effectiveChar, 1)
            }
            updateAutoCapAfterCommit(effectiveChar)
        }
        return state
    }

    fun onSpace(): KeyboardState {
        if (state.composingWord.isNotEmpty()) {
            val resolved = bestCandidateOrComposing()
            inputBridge.commitText("$resolved ", 1)
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        } else {
            inputBridge.commitText(" ", 1)
        }
        updateAutoCapAfterCommit(" ")
        return state
    }

    fun onBackspace(): KeyboardState {
        val selected = inputBridge.getSelectedText()
        if (selected.isNotEmpty()) {
            inputBridge.deleteBackward(1)
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
            return state
        }

        if (state.composingWord.isNotEmpty()) {
            val updatedWord = state.composingWord.dropLast(1)
            if (updatedWord.isEmpty()) {
                inputBridge.setComposingText("", 1)
                inputBridge.finishComposingText()
                onCancelSuggestions()
                state = state.copy(composingWord = "", suggestions = emptyList())
            } else {
                inputBridge.setComposingText(updatedWord, 1)
                state = state.copy(composingWord = updatedWord)
                if (state.shouldShowSuggestions) {
                    onRequestSuggestions(updatedWord, extractPrecedingContext(updatedWord))
                }
            }
        } else {
            inputBridge.deleteBackward(1)
        }
        return state
    }

    fun onDeleteWord(): KeyboardState {
        if (state.composingWord.isNotEmpty()) {
            inputBridge.setComposingText("", 1)
            inputBridge.finishComposingText()
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
            return state
        }
        val before = inputBridge.getTextBeforeCursor(40)
        if (before.isEmpty()) return state

        var idx = before.length
        while (idx > 0 && before[idx - 1].isWhitespace()) idx--
        while (idx > 0 && !before[idx - 1].isWhitespace()) idx--
        val deleteChars = before.length - idx
        if (deleteChars > 0) {
            val slice = before.substring(idx)
            val codePointCount = slice.codePointCount(0, slice.length).coerceAtLeast(1)
            inputBridge.deleteBackward(codePointCount)
        }
        return state
    }

    fun onCursorMove(deltaSteps: Int): KeyboardState {
        if (deltaSteps == 0) return state
        if (state.composingWord.isNotEmpty()) {
            inputBridge.finishComposingText()
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        }
        inputBridge.moveCursor(deltaSteps)
        return state
    }

    fun onEnter(): KeyboardState {
        if (state.composingWord.isNotEmpty()) {
            val resolved = bestCandidateOrComposing()
            inputBridge.commitText(resolved, 1)
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        }

        val action = state.imeAction
        val shouldPerformAction = action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED &&
            !(state.isMultiLine && action == EditorInfo.IME_ACTION_DONE)

        if (shouldPerformAction && inputBridge.performEditorAction(action)) {
            return state
        }

        if (!inputBridge.commitText("\n", 1)) {
            inputBridge.sendEnterKey()
        }
        updateAutoCapAfterCommit("\n")
        return state
    }

    fun onSuggestionSelected(suggestion: TransliterationSuggestion): KeyboardState {
        if (state.isSensitiveField) return state
        inputBridge.commitText(suggestion.converted, 1)
        onCancelSuggestions()
        state = state.copy(composingWord = "", suggestions = emptyList())
        return state
    }

    fun onEmojiSelected(emoji: String): KeyboardState {
        if (state.composingWord.isNotEmpty()) {
            inputBridge.commitText(bestCandidateOrComposing() + emoji, 1)
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        } else {
            inputBridge.commitText(emoji, 1)
        }
        return state
    }

    fun onToggleShift(doubleTap: Boolean = false): KeyboardState {
        val next = when {
            doubleTap -> ShiftState.CAPS_LOCK
            state.shiftState == ShiftState.OFF -> ShiftState.ONCE
            else -> ShiftState.OFF
        }
        state = state.copy(shiftState = next)
        return state
    }

    fun onToggleScriptMode(): KeyboardState {
        if (state.composingWord.isNotEmpty()) {
            inputBridge.finishComposingText()
        }
        onCancelSuggestions()
        val nextMode = if (state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI) {
            InputScriptMode.ENGLISH
        } else {
            InputScriptMode.HINGLISH_TO_HINDI
        }
        state = state.copy(
            scriptMode = nextMode,
            layer = KeyboardLayer.ALPHA,
            composingWord = "",
            suggestions = emptyList()
        )
        return state
    }

    fun onSwitchLayer(targetLayer: KeyboardLayer): KeyboardState {
        if (state.composingWord.isNotEmpty() && targetLayer != KeyboardLayer.ALPHA) {
            inputBridge.commitText(bestCandidateOrComposing(), 1)
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        }
        state = state.copy(layer = targetLayer)
        return state
    }

    fun onSuggestionsReady(forWord: String, suggestions: List<TransliterationSuggestion>): KeyboardState {
        if (state.isSensitiveField || forWord != state.composingWord) {
            return state
        }
        state = state.copy(suggestions = suggestions)
        return state
    }

    fun onCursorOrSelectionChanged(
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ): KeyboardState {
        if (state.composingWord.isEmpty()) return state

        val cursorLeftComposing = candidatesStart == -1 ||
            newSelStart != newSelEnd ||
            newSelStart < candidatesStart ||
            newSelStart > candidatesEnd

        if (cursorLeftComposing) {
            inputBridge.finishComposingText()
            onCancelSuggestions()
            state = state.copy(composingWord = "", suggestions = emptyList())
        }
        return state
    }

    private fun bestCandidateOrComposing(): String {
        if (state.isSensitiveField || state.scriptMode == InputScriptMode.ENGLISH) {
            return state.composingWord
        }
        return state.suggestions.firstOrNull()?.converted ?: state.composingWord
    }

    private fun extractPrecedingContext(composingWord: String): String? {
        val before = inputBridge.getTextBeforeCursor(80)
        if (before.isEmpty()) return null
        val withoutComposing = if (before.endsWith(composingWord)) {
            before.dropLast(composingWord.length)
        } else {
            before
        }
        return withoutComposing.trim().takeLast(64).ifEmpty { null }
    }

    private fun updateAutoCapAfterCommit(committed: String) {
        if (state.shiftState == ShiftState.CAPS_LOCK) return
        val enableOnce = !state.isSensitiveField &&
            state.scriptMode == InputScriptMode.ENGLISH &&
            state.autoCapitalizeEnabled &&
            (committed == "\n" || shouldAutoCapitalize())
        state = state.copy(shiftState = if (enableOnce) ShiftState.ONCE else ShiftState.OFF)
    }

    private fun shouldAutoCapitalize(): Boolean {
        if (!state.autoCapitalizeEnabled) return false
        val before = inputBridge.getTextBeforeCursor(16)
        if (before.isEmpty()) return true
        val trimmedEnd = before.trimEnd { it == ' ' }
        if (trimmedEnd.isEmpty()) return true
        val lastChar = trimmedEnd.last()
        return lastChar == '.' || lastChar == '!' || lastChar == '?' || lastChar == '\n'
    }
}
