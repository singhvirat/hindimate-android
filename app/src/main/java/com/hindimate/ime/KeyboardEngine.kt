package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.input.InputConnectionBridge
import com.hindimate.ime.suggestion.NextWordPredictor
import com.hindimate.ime.ui.EmojiCategory

/**
 * Pure state-transition and InputConnection engine for the HindiMate keyboard.
 * Supports multi-language transliteration, double-space period, next-word predictions,
 * adaptive preference callbacks, and emoji category management.
 */
class KeyboardEngine(
    private val inputBridge: InputConnectionBridge,
    private val onRequestSuggestions: (word: String, context: String?) -> Unit,
    private val onCancelSuggestions: () -> Unit,
    private val onCommitAdaptedWord: (romanWord: String, chosenConverted: String) -> Unit = { _, _ -> },
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    var state: KeyboardState = KeyboardState()
        private set

    private var lastSpaceCommitAtMs: Long = 0L

    fun updatePreferences(
        defaultScriptMode: InputScriptMode,
        hapticsEnabled: Boolean,
        soundEnabled: Boolean,
        suggestionsEnabled: Boolean,
        autoCapitalizeEnabled: Boolean,
        keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.NORMAL,
        showNumberRow: Boolean = false,
        themeStyle: KeyboardThemeStyle = KeyboardThemeStyle.MATCH_APP,
        doubleSpacePeriodEnabled: Boolean = true,
        indicLanguage: IndicLanguage = IndicLanguage.HINDI,
        isDarkTheme: Boolean,
        applyDefaultScript: Boolean = false
    ): KeyboardState {
        state = state.copy(
            scriptMode = if (applyDefaultScript) defaultScriptMode else state.scriptMode,
            indicLanguage = indicLanguage,
            hapticsEnabled = hapticsEnabled,
            soundEnabled = soundEnabled,
            suggestionsEnabled = suggestionsEnabled,
            autoCapitalizeEnabled = autoCapitalizeEnabled,
            doubleSpacePeriodEnabled = doubleSpacePeriodEnabled,
            keyboardHeightMode = keyboardHeightMode,
            showNumberRow = showNumberRow,
            themeStyle = themeStyle,
            isDarkTheme = isDarkTheme,
            suggestions = if (!suggestionsEnabled) emptyList() else state.suggestions,
            nextWordSuggestions = if (!suggestionsEnabled) emptyList() else state.nextWordSuggestions
        )
        return state
    }

    fun onStartInput(
        isSensitiveField: Boolean,
        isNumericOnly: Boolean,
        imeAction: Int,
        isMultiLine: Boolean,
        defaultScriptMode: InputScriptMode,
        indicLanguage: IndicLanguage = state.indicLanguage
    ): KeyboardState {
        onCancelSuggestions()
        lastSpaceCommitAtMs = 0L
        val initialLayer = if (isNumericOnly) KeyboardLayer.SYMBOLS_PRIMARY else KeyboardLayer.ALPHA
        val shouldCap = !isSensitiveField &&
            !isNumericOnly &&
            defaultScriptMode == InputScriptMode.ENGLISH &&
            shouldAutoCapitalize()

        state = state.copy(
            layer = initialLayer,
            shiftState = if (shouldCap) ShiftState.ONCE else ShiftState.OFF,
            scriptMode = defaultScriptMode,
            indicLanguage = indicLanguage,
            composingWord = "",
            suggestions = emptyList(),
            nextWordSuggestions = emptyList(),
            isSensitiveField = isSensitiveField,
            isNumericInputOnly = isNumericOnly,
            imeAction = imeAction,
            isMultiLine = isMultiLine
        )
        return state
    }

    fun onFinishInput(): KeyboardState {
        onCancelSuggestions()
        lastSpaceCommitAtMs = 0L
        state = state.copy(
            composingWord = "",
            suggestions = emptyList(),
            nextWordSuggestions = emptyList(),
            isTranslatingInKeyboard = false,
            quickTranslateStatus = null
        )
        return state
    }

    fun onCharacter(rawChar: String): KeyboardState {
        if (rawChar.isEmpty()) return state
        lastSpaceCommitAtMs = 0L
        if (state.quickTranslateStatus != null) {
            state = state.copy(quickTranslateStatus = null)
        }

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
                shiftState = nextShift,
                nextWordSuggestions = emptyList()
            )
            if (state.shouldShowSuggestions) {
                onRequestSuggestions(updatedWord, extractPrecedingContext(updatedWord))
            }
        } else {
            if (state.composingWord.isNotEmpty()) {
                val resolved = bestCandidateOrComposing()
                inputBridge.commitText(resolved + effectiveChar, 1)
                state = state.copy(
                    composingWord = "",
                    suggestions = emptyList(),
                    nextWordSuggestions = emptyList()
                )
                onCancelSuggestions()
            } else {
                inputBridge.commitText(effectiveChar, 1)
                state = state.copy(nextWordSuggestions = emptyList())
            }
            updateAutoCapAfterCommit(effectiveChar)
        }
        return state
    }

    fun onSpace(): KeyboardState {
        val now = clockMs()
        if (state.composingWord.isNotEmpty()) {
            val resolved = bestCandidateOrComposing()
            inputBridge.commitText("$resolved ", 1)
            onCancelSuggestions()
            lastSpaceCommitAtMs = now
            val nextWords = predictNextWordsIfAllowed(resolved)
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = nextWords,
                quickTranslateStatus = null
            )
        } else if (shouldConvertDoubleSpaceToPeriod(now)) {
            val terminator = resolveSentenceTerminator()
            inputBridge.deleteBackward(1)
            inputBridge.commitText("$terminator ", 1)
            lastSpaceCommitAtMs = 0L
            state = state.copy(nextWordSuggestions = emptyList(), quickTranslateStatus = null)
        } else {
            val before = inputBridge.getTextBeforeCursor(2)
            val allowSecondTapWindow = before.isNotEmpty() && !before.last().isWhitespace()
            inputBridge.commitText(" ", 1)
            lastSpaceCommitAtMs = if (allowSecondTapWindow) now else 0L
            state = state.copy(nextWordSuggestions = emptyList(), quickTranslateStatus = null)
        }
        updateAutoCapAfterCommit(" ")
        return state
    }

    fun onBackspace(): KeyboardState {
        lastSpaceCommitAtMs = 0L
        val selected = inputBridge.getSelectedText()
        if (selected.isNotEmpty()) {
            inputBridge.deleteBackward(1)
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
            return state
        }

        if (state.composingWord.isNotEmpty()) {
            val updatedWord = state.composingWord.dropLast(1)
            if (updatedWord.isEmpty()) {
                inputBridge.setComposingText("", 1)
                inputBridge.finishComposingText()
                onCancelSuggestions()
                state = state.copy(
                    composingWord = "",
                    suggestions = emptyList(),
                    nextWordSuggestions = emptyList()
                )
            } else {
                inputBridge.setComposingText(updatedWord, 1)
                state = state.copy(composingWord = updatedWord, nextWordSuggestions = emptyList())
                if (state.shouldShowSuggestions) {
                    onRequestSuggestions(updatedWord, extractPrecedingContext(updatedWord))
                }
            }
        } else {
            inputBridge.deleteBackward(1)
            state = state.copy(nextWordSuggestions = emptyList())
        }
        return state
    }

    fun onDeleteWord(): KeyboardState {
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty()) {
            inputBridge.setComposingText("", 1)
            inputBridge.finishComposingText()
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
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
        state = state.copy(nextWordSuggestions = emptyList())
        return state
    }

    fun onCursorMove(deltaSteps: Int): KeyboardState {
        if (deltaSteps == 0) return state
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty()) {
            inputBridge.finishComposingText()
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
        } else if (state.nextWordSuggestions.isNotEmpty()) {
            state = state.copy(nextWordSuggestions = emptyList())
        }
        inputBridge.moveCursor(deltaSteps)
        return state
    }

    fun onEnter(): KeyboardState {
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty()) {
            val resolved = bestCandidateOrComposing()
            inputBridge.commitText(resolved, 1)
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
        } else if (state.nextWordSuggestions.isNotEmpty()) {
            state = state.copy(nextWordSuggestions = emptyList())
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
        lastSpaceCommitAtMs = 0L

        if (suggestion.original.startsWith(TRANSLATE_REPLACE_PREFIX)) {
            val meta = suggestion.original.removePrefix(TRANSLATE_REPLACE_PREFIX).split(":")
            val isSelection = meta.getOrNull(0) == "SEL"
            val deleteCount = meta.getOrNull(1)?.toIntOrNull() ?: 0
            if (isSelection) {
                inputBridge.commitText(suggestion.converted, 1)
            } else {
                if (state.composingWord.isNotEmpty()) {
                    inputBridge.finishComposingText()
                }
                if (deleteCount > 0) {
                    inputBridge.deleteBackward(deleteCount)
                }
                inputBridge.commitText(suggestion.converted, 1)
            }
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList(),
                isTranslatingInKeyboard = false,
                quickTranslateStatus = null
            )
            return state
        }

        val wasComposing = state.composingWord
        if (wasComposing.isNotEmpty()) {
            inputBridge.commitText(suggestion.converted, 1)
            onCommitAdaptedWord(wasComposing, suggestion.converted)
            onCancelSuggestions()
            val nextWords = predictNextWordsIfAllowed(suggestion.converted)
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = nextWords
            )
        } else {
            // Next-word prediction chip tapped
            val before = inputBridge.getTextBeforeCursor(2)
            val prefix = if (before.isNotEmpty() && !before.last().isWhitespace()) " " else ""
            inputBridge.commitText("$prefix${suggestion.converted} ", 1)
            val nextWords = predictNextWordsIfAllowed(suggestion.converted)
            state = state.copy(
                suggestions = emptyList(),
                nextWordSuggestions = nextWords
            )
        }
        return state
    }

    fun onEmojiSelected(emoji: String): KeyboardState {
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty()) {
            inputBridge.commitText(bestCandidateOrComposing() + emoji, 1)
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
        } else {
            inputBridge.commitText(emoji, 1)
        }
        return state
    }

    fun onSelectEmojiCategory(category: EmojiCategory): KeyboardState {
        state = state.copy(emojiCategory = category)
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
        lastSpaceCommitAtMs = 0L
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
            suggestions = emptyList(),
            nextWordSuggestions = emptyList(),
            quickTranslateStatus = null
        )
        return state
    }

    fun onCycleIndicLanguage(): IndicLanguage {
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty()) {
            inputBridge.finishComposingText()
        }
        onCancelSuggestions()
        val entries = IndicLanguage.entries
        val nextIndex = (entries.indexOf(state.indicLanguage) + 1) % entries.size
        val nextLang = entries[nextIndex]
        state = state.copy(
            indicLanguage = nextLang,
            scriptMode = InputScriptMode.HINGLISH_TO_HINDI,
            composingWord = "",
            suggestions = emptyList(),
            nextWordSuggestions = emptyList(),
            quickTranslateStatus = null
        )
        return nextLang
    }

    fun extractQuickTranslateInput(): Pair<String, Boolean>? {
        if (state.isSensitiveField) return null
        val selected = inputBridge.getSelectedText().trim()
        if (selected.isNotEmpty()) {
            return selected to true
        }
        val before = inputBridge.getTextBeforeCursor(240)
        val clause = before.substringAfterLast('\n').trimStart()
        return if (clause.isNotBlank()) clause to false else null
    }

    fun onQuickTranslateStarted(): KeyboardState {
        state = state.copy(
            isTranslatingInKeyboard = true,
            quickTranslateStatus = null
        )
        return state
    }

    fun onQuickTranslateResult(
        sourceCharCount: Int,
        isSelection: Boolean,
        translatedText: String
    ): KeyboardState {
        val marker = "$TRANSLATE_REPLACE_PREFIX${if (isSelection) "SEL" else "CUR"}:$sourceCharCount"
        state = state.copy(
            isTranslatingInKeyboard = false,
            quickTranslateStatus = null,
            suggestions = listOf(
                TransliterationSuggestion(
                    original = marker,
                    converted = translatedText,
                    confidence = 1.0f
                )
            ),
            nextWordSuggestions = emptyList()
        )
        return state
    }

    fun onQuickTranslateError(message: String): KeyboardState {
        state = state.copy(
            isTranslatingInKeyboard = false,
            quickTranslateStatus = message
        )
        return state
    }

    fun dismissQuickTranslateStatus(): KeyboardState {
        state = state.copy(quickTranslateStatus = null)
        return state
    }

    fun onSwitchLayer(targetLayer: KeyboardLayer): KeyboardState {
        lastSpaceCommitAtMs = 0L
        if (state.composingWord.isNotEmpty() && targetLayer != KeyboardLayer.ALPHA) {
            inputBridge.commitText(bestCandidateOrComposing(), 1)
            onCancelSuggestions()
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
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
            state = state.copy(
                composingWord = "",
                suggestions = emptyList(),
                nextWordSuggestions = emptyList()
            )
        }
        return state
    }

    private fun shouldConvertDoubleSpaceToPeriod(nowMs: Long): Boolean {
        if (!state.doubleSpacePeriodEnabled || state.isSensitiveField) return false
        if (lastSpaceCommitAtMs <= 0L || (nowMs - lastSpaceCommitAtMs) > DOUBLE_SPACE_WINDOW_MS) {
            return false
        }
        val before = inputBridge.getTextBeforeCursor(3)
        if (before.length < 2 || !before.endsWith(" ")) return false
        val charBeforeSpace = before[before.length - 2]
        return isWordCharacter(charBeforeSpace)
    }

    private fun isWordCharacter(ch: Char): Boolean {
        if (ch.isLetterOrDigit()) return true
        return when (Character.getType(ch)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt() -> true
            else -> false
        }
    }

    private fun resolveSentenceTerminator(): String {
        if (state.scriptMode == InputScriptMode.ENGLISH) return "."
        val before = inputBridge.getTextBeforeCursor(4).trimEnd()
        val lastChar = before.lastOrNull() ?: return state.indicLanguage.sentenceTerminator
        return when {
            lastChar in '\u0900'..'\u097F' -> "।" // Devanagari (Hindi / Marathi)
            lastChar in '\u0980'..'\u09FF' -> "।" // Bengali
            else -> "." // Latin, Gujarati, Tamil
        }
    }

    private fun predictNextWordsIfAllowed(committedWord: String): List<TransliterationSuggestion> {
        if (!state.shouldShowSuggestions) return emptyList()
        return NextWordPredictor.predict(
            lastCommittedToken = committedWord,
            language = state.indicLanguage,
            isSensitiveField = state.isSensitiveField
        )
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

    companion object {
        const val DOUBLE_SPACE_WINDOW_MS = 450L
        const val TRANSLATE_REPLACE_PREFIX = "__TRANSLATE_REPLACE__:"
    }
}
