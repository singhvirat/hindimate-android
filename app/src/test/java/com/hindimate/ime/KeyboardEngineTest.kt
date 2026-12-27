package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.input.InputConnectionBridge
import com.hindimate.ime.ui.EmojiCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class KeyboardEngineTest {

    private class FakeInputBridge : InputConnectionBridge {
        val committed = StringBuilder()
        var composing: String = ""
        var selected: String = ""
        var performedAction: Int? = null
        var sendEnterCalls: Int = 0
        var finishComposingCalls: Int = 0
        var cursorMovedDelta: Int = 0

        override fun getTextBeforeCursor(maxChars: Int): String =
            (committed.toString() + composing).takeLast(maxChars)

        override fun getSelectedText(): String = selected

        override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean {
            composing = text.toString()
            return true
        }

        override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
            composing = ""
            committed.append(text)
            return true
        }

        override fun finishComposingText(): Boolean {
            committed.append(composing)
            composing = ""
            finishComposingCalls++
            return true
        }

        override fun deleteBackward(count: Int): Boolean {
            if (selected.isNotEmpty()) {
                selected = ""
                return true
            }
            if (committed.isNotEmpty()) {
                val remove = count.coerceAtMost(committed.length)
                committed.delete(committed.length - remove, committed.length)
            }
            return true
        }

        override fun moveCursor(deltaSteps: Int): Boolean {
            cursorMovedDelta += deltaSteps
            return true
        }

        override fun performEditorAction(imeAction: Int): Boolean {
            performedAction = imeAction
            return true
        }

        override fun sendEnterKey(): Boolean {
            sendEnterCalls++
            return true
        }

        fun fullText(): String = committed.toString() + composing
    }

    private lateinit var bridge: FakeInputBridge
    private val requestedWords = mutableListOf<Pair<String, String?>>()
    private var cancelCount = 0
    private lateinit var engine: KeyboardEngine

    @Before
    fun setUp() {
        bridge = FakeInputBridge()
        requestedWords.clear()
        cancelCount = 0
        engine = KeyboardEngine(
            inputBridge = bridge,
            onRequestSuggestions = { word, ctx -> requestedWords.add(word to ctx) },
            onCancelSuggestions = { cancelCount++ }
        )
    }

    @Test
    fun `typing Hinglish composes word, requests suggestions, and inserts selected Hindi`() {
        engine.onStartInput(
            isSensitiveField = false,
            isNumericOnly = false,
            imeAction = EditorInfo.IME_ACTION_SEND,
            isMultiLine = true,
            defaultScriptMode = InputScriptMode.HINGLISH_TO_HINDI
        )

        "namaste".forEach { ch -> engine.onCharacter(ch.toString()) }

        assertEquals("namaste", engine.state.composingWord)
        assertEquals("namaste", bridge.composing)
        assertEquals("namaste", requestedWords.last().first)

        val suggestion = TransliterationSuggestion("namaste", "नमस्ते", 0.96f)
        engine.onSuggestionsReady("namaste", listOf(suggestion))
        assertEquals(listOf(suggestion), engine.state.suggestions)

        engine.onSuggestionSelected(suggestion)
        assertEquals("", engine.state.composingWord)
        assertTrue(engine.state.suggestions.isEmpty())
        assertEquals("नमस्ते", bridge.fullText())
    }

    @Test
    fun `space commits top transliteration suggestion in Hinglish mode`() {
        engine.onStartInput(
            isSensitiveField = false,
            isNumericOnly = false,
            imeAction = EditorInfo.IME_ACTION_SEND,
            isMultiLine = false,
            defaultScriptMode = InputScriptMode.HINGLISH_TO_HINDI
        )

        "aap".forEach { engine.onCharacter(it.toString()) }
        engine.onSuggestionsReady("aap", listOf(TransliterationSuggestion("aap", "आप", 0.96f)))
        engine.onSpace()

        assertEquals("आप ", bridge.fullText())
        assertEquals("", engine.state.composingWord)
    }

    @Test
    fun `backspace deletes composing chars, then committed chars, and handles selection`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)

        engine.onCharacter("h")
        engine.onCharacter("i")
        assertEquals("hi", engine.state.composingWord)

        engine.onBackspace()
        assertEquals("h", engine.state.composingWord)
        assertEquals("h", bridge.composing)

        engine.onBackspace()
        assertEquals("", engine.state.composingWord)
        assertEquals("", bridge.composing)

        bridge.commitText("नमस्ते", 1)
        engine.onBackspace()
        assertEquals("नमस्त", bridge.fullText())

        bridge.selected = "स्त"
        engine.onBackspace()
        assertEquals("", bridge.selected)
    }

    @Test
    fun `cursor movement outside composing span finishes composing and clears suggestions`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        "kal".forEach { engine.onCharacter(it.toString()) }
        engine.onSuggestionsReady("kal", listOf(TransliterationSuggestion("kal", "कल", 0.96f)))

        engine.onCursorOrSelectionChanged(
            newSelStart = 0,
            newSelEnd = 0,
            candidatesStart = 5,
            candidatesEnd = 8
        )

        assertEquals("", engine.state.composingWord)
        assertTrue(engine.state.suggestions.isEmpty())
        assertTrue(bridge.finishComposingCalls >= 1)
    }

    @Test
    fun `toggling script mode switches between Hinglish and English cleanly`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        "hi".forEach { engine.onCharacter(it.toString()) }

        engine.onToggleScriptMode()
        assertEquals(InputScriptMode.ENGLISH, engine.state.scriptMode)
        assertEquals("", engine.state.composingWord)
        assertFalse(engine.state.shouldShowSuggestions)

        engine.onCharacter("o")
        assertEquals("", engine.state.composingWord)
        assertEquals("hio", bridge.fullText())
    }

    @Test
    fun `password sensitive field disables suggestions and commits directly`() {
        engine.onStartInput(
            isSensitiveField = true,
            isNumericOnly = false,
            imeAction = EditorInfo.IME_ACTION_DONE,
            isMultiLine = false,
            defaultScriptMode = InputScriptMode.HINGLISH_TO_HINDI
        )

        assertTrue(engine.state.isSensitiveField)
        assertFalse(engine.state.shouldShowSuggestions)

        "secret".forEach { engine.onCharacter(it.toString()) }
        assertTrue(requestedWords.isEmpty())
        assertEquals("", engine.state.composingWord)
        assertEquals("secret", bridge.fullText())

        engine.onSuggestionsReady("secret", listOf(TransliterationSuggestion("secret", "सीक्रेट")))
        assertTrue(engine.state.suggestions.isEmpty())
    }

    @Test
    fun `enter triggers editor action for send and inserts newline when unspecified`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_SEND, false, InputScriptMode.HINGLISH_TO_HINDI)
        "namaste".forEach { engine.onCharacter(it.toString()) }
        engine.onSuggestionsReady("namaste", listOf(TransliterationSuggestion("namaste", "नमस्ते")))
        engine.onEnter()

        assertEquals("नमस्ते", bridge.fullText())
        assertEquals(EditorInfo.IME_ACTION_SEND, bridge.performedAction)

        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.ENGLISH)
        engine.onEnter()
        assertTrue(bridge.fullText().endsWith("\n"))
    }

    @Test
    fun `numeric input starts on symbols layer and layer switching works`() {
        engine.onStartInput(false, true, EditorInfo.IME_ACTION_NEXT, false, InputScriptMode.HINGLISH_TO_HINDI)
        assertEquals(KeyboardLayer.SYMBOLS_PRIMARY, engine.state.layer)

        engine.onSwitchLayer(KeyboardLayer.ALPHA)
        assertEquals(KeyboardLayer.ALPHA, engine.state.layer)

        engine.onSwitchLayer(KeyboardLayer.EMOJI)
        assertEquals(KeyboardLayer.EMOJI, engine.state.layer)
        engine.onEmojiSelected("🙏")
        assertEquals("🙏", bridge.fullText())
    }

    @Test
    fun `cursor move finishes composing and forwards delta steps`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        "kal".forEach { engine.onCharacter(it.toString()) }

        engine.onCursorMove(-2)
        assertEquals("", engine.state.composingWord)
        assertEquals(-2, bridge.cursorMovedDelta)
        assertTrue(bridge.finishComposingCalls >= 1)
    }

    @Test
    fun `deleteWord clears composing or removes last committed word`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.ENGLISH)
        "hello world".forEach { engine.onCharacter(it.toString()) }

        engine.onDeleteWord()
        assertEquals("Hello ", bridge.fullText())

        engine.onDeleteWord()
        assertEquals("", bridge.fullText())

        engine.onToggleScriptMode()
        "namaste".forEach { engine.onCharacter(it.toString()) }
        assertEquals("namaste", engine.state.composingWord)
        engine.onDeleteWord()
        assertEquals("", engine.state.composingWord)
        assertEquals("", bridge.fullText())
    }

    @Test
    fun `double space converts to danda in Indic mode and period in English mode`() {
        var nowMs = 1000L
        val timedEngine = KeyboardEngine(
            inputBridge = bridge,
            onRequestSuggestions = { _, _ -> },
            onCancelSuggestions = {},
            clockMs = { nowMs }
        )

        timedEngine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        "namaste".forEach { timedEngine.onCharacter(it.toString()) }
        val namaste = TransliterationSuggestion("namaste", "नमस्ते", 0.95f)
        timedEngine.onSuggestionsReady("namaste", listOf(namaste))
        timedEngine.onSuggestionSelected(namaste)
        timedEngine.onSpace()
        nowMs += 200L
        timedEngine.onSpace()
        assertEquals("नमस्ते। ", bridge.fullText())

        bridge.committed.clear()
        timedEngine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.ENGLISH)
        "hello".forEach { timedEngine.onCharacter(it.toString()) }
        timedEngine.onSpace()
        nowMs += 200L
        timedEngine.onSpace()
        assertEquals("Hello. ", bridge.fullText())
    }

    @Test
    fun `selecting suggestion emits adaptive callback and populates next-word predictions except in passwords`() {
        val recorded = mutableListOf<Pair<String, String>>()
        val adaptiveEngine = KeyboardEngine(
            inputBridge = bridge,
            onRequestSuggestions = { _, _ -> },
            onCancelSuggestions = {},
            onCommitAdaptedWord = { roman, chosen -> recorded += roman to chosen }
        )

        adaptiveEngine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        "kaise".forEach { adaptiveEngine.onCharacter(it.toString()) }
        val chosen = TransliterationSuggestion("kaise", "कैसे", 0.9f)
        adaptiveEngine.onSuggestionsReady("kaise", listOf(chosen))
        adaptiveEngine.onSuggestionSelected(chosen)

        assertEquals(listOf("kaise" to "कैसे"), recorded)
        assertTrue(adaptiveEngine.state.suggestions.isEmpty())
        assertEquals("हो", adaptiveEngine.state.nextWordSuggestions.first().converted)

        // Tapping next-word prediction commits it with trailing space
        adaptiveEngine.onSuggestionSelected(adaptiveEngine.state.nextWordSuggestions.first())
        assertTrue(bridge.fullText().contains("हो "))
    }

    @Test
    fun `emoji category switching updates active emoji category`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.HINGLISH_TO_HINDI)
        engine.onSelectEmojiCategory(EmojiCategory.GREETINGS)
        assertEquals(EmojiCategory.GREETINGS, engine.state.emojiCategory)
    }

    @Test
    fun `cycling Indic language advances through Phase 2 scripts cleanly`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.ENGLISH)
        assertEquals(IndicLanguage.MARATHI, engine.onCycleIndicLanguage())
        assertEquals(InputScriptMode.HINGLISH_TO_HINDI, engine.state.scriptMode)
        assertEquals(IndicLanguage.MARATHI, engine.state.indicLanguage)
    }

    @Test
    fun `quick translate suggestion replaces current typed clause when tapped`() {
        engine.onStartInput(false, false, EditorInfo.IME_ACTION_NONE, true, InputScriptMode.ENGLISH)
        "hello".forEach { engine.onCharacter(it.toString()) }
        val extracted = engine.extractQuickTranslateInput()
        assertEquals("Hello" to false, extracted)

        engine.onQuickTranslateResult(sourceCharCount = 5, isSelection = false, translatedText = "नमस्ते")
        assertTrue(engine.state.hasQuickTranslationSuggestion)

        engine.onSuggestionSelected(engine.state.suggestions.first())
        assertEquals("नमस्ते", bridge.fullText())
        assertFalse(engine.state.hasQuickTranslationSuggestion)
    }
}
