package com.hindimate.ime

import android.view.inputmethod.EditorInfo
import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.security.InputSensitivityGuard
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.usecase.DetectLanguageUseCase
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import com.hindimate.ime.input.InputConnectionBridge
import com.hindimate.ime.suggestion.SuggestionCoordinator
import com.hindimate.ime.ui.EmojiCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Lifecycle-scoped controller inside [HindiMateInputMethodService].
 * Bridges preferences, [KeyboardEngine], and [SuggestionCoordinator].
 */
class KeyboardController(
    inputBridge: InputConnectionBridge,
    private val preferencesRepository: AppPreferencesRepository,
    getSuggestionsUseCase: GetTransliterationSuggestionsUseCase,
    dispatchers: AppDispatchers,
    private val isSystemDarkMode: () -> Boolean,
    private val translateTextUseCase: TranslateTextUseCase? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.main)
    private val suggestionCoordinator = SuggestionCoordinator(
        scope = scope,
        dispatchers = dispatchers,
        getSuggestionsUseCase = getSuggestionsUseCase
    )

    private lateinit var engine: KeyboardEngine
    private var latestPrefs = AppFoundationPreferences()
    private val _state = MutableStateFlow(KeyboardState())
    val state: StateFlow<KeyboardState> = _state.asStateFlow()

    init {
        engine = KeyboardEngine(
            inputBridge = inputBridge,
            onRequestSuggestions = { word, context ->
                suggestionCoordinator.requestSuggestions(
                    word = word,
                    context = context,
                    isSensitiveField = engine.state.isSensitiveField,
                    targetLanguage = latestPrefs.indicLanguage,
                    learnedFrequencies = latestPrefs.adaptiveWordFrequencies,
                    adaptiveLearningEnabled = latestPrefs.adaptiveLearningEnabled
                ) { targetWord, list ->
                    _state.value = engine.onSuggestionsReady(targetWord, list)
                }
            },
            onCancelSuggestions = {
                suggestionCoordinator.cancelPending()
            },
            onCommitAdaptedWord = { romanWord, chosenConverted ->
                if (!engine.state.isSensitiveField && latestPrefs.adaptiveLearningEnabled) {
                    scope.launch {
                        preferencesRepository.recordAdaptiveWordSelection(romanWord, chosenConverted)
                    }
                }
            }
        )

        scope.launch {
            preferencesRepository.foundationPreferences.collectLatest { prefs ->
                latestPrefs = prefs
                _state.value = engine.updatePreferences(
                    defaultScriptMode = prefs.defaultScriptMode,
                    hapticsEnabled = prefs.hapticsEnabled,
                    soundEnabled = prefs.soundEnabled,
                    suggestionsEnabled = prefs.suggestionsEnabled,
                    autoCapitalizeEnabled = prefs.autoCapitalizeEnabled,
                    keyboardHeightMode = prefs.keyboardHeightMode,
                    showNumberRow = prefs.showNumberRow,
                    themeStyle = prefs.keyboardThemeStyle,
                    doubleSpacePeriodEnabled = prefs.doubleSpacePeriodEnabled,
                    indicLanguage = prefs.indicLanguage,
                    isDarkTheme = resolveDarkTheme(prefs.themeMode),
                    applyDefaultScript = false
                )
            }
        }
    }

    fun onStartInputView(editorInfo: EditorInfo?) {
        val sensitive = InputSensitivityGuard.isSensitiveInput(editorInfo)
        val inputClass = (editorInfo?.inputType ?: 0) and android.text.InputType.TYPE_MASK_CLASS
        val isNumericOnly = inputClass == android.text.InputType.TYPE_CLASS_NUMBER ||
            inputClass == android.text.InputType.TYPE_CLASS_PHONE
        val imeAction = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val isMultiLine = editorInfo != null &&
            (editorInfo.inputType and android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0 &&
            (editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0

        _state.value = engine.onStartInput(
            isSensitiveField = sensitive,
            isNumericOnly = isNumericOnly,
            imeAction = imeAction,
            isMultiLine = isMultiLine,
            defaultScriptMode = latestPrefs.defaultScriptMode,
            indicLanguage = latestPrefs.indicLanguage
        )
        refreshTheme()
    }

    fun refreshTheme() {
        _state.value = engine.updatePreferences(
            defaultScriptMode = latestPrefs.defaultScriptMode,
            hapticsEnabled = latestPrefs.hapticsEnabled,
            soundEnabled = latestPrefs.soundEnabled,
            suggestionsEnabled = latestPrefs.suggestionsEnabled,
            autoCapitalizeEnabled = latestPrefs.autoCapitalizeEnabled,
            keyboardHeightMode = latestPrefs.keyboardHeightMode,
            showNumberRow = latestPrefs.showNumberRow,
            themeStyle = latestPrefs.keyboardThemeStyle,
            doubleSpacePeriodEnabled = latestPrefs.doubleSpacePeriodEnabled,
            indicLanguage = latestPrefs.indicLanguage,
            isDarkTheme = resolveDarkTheme(latestPrefs.themeMode),
            applyDefaultScript = false
        )
    }

    fun onFinishInputView() {
        _state.value = engine.onFinishInput()
    }

    fun onUpdateSelection(
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        _state.value = engine.onCursorOrSelectionChanged(
            newSelStart = newSelStart,
            newSelEnd = newSelEnd,
            candidatesStart = candidatesStart,
            candidatesEnd = candidatesEnd
        )
    }

    fun onCharacter(charText: String) {
        _state.value = engine.onCharacter(charText)
    }

    fun onSpace() {
        _state.value = engine.onSpace()
    }

    fun onBackspace() {
        _state.value = engine.onBackspace()
    }

    fun onDeleteWord() {
        _state.value = engine.onDeleteWord()
    }

    fun onCursorMove(deltaSteps: Int) {
        _state.value = engine.onCursorMove(deltaSteps)
    }

    fun onEnter() {
        _state.value = engine.onEnter()
    }

    fun onSuggestionSelected(suggestion: TransliterationSuggestion) {
        _state.value = engine.onSuggestionSelected(suggestion)
    }

    fun onEmojiSelected(emoji: String) {
        _state.value = engine.onEmojiSelected(emoji)
    }

    fun onSelectEmojiCategory(category: EmojiCategory) {
        _state.value = engine.onSelectEmojiCategory(category)
    }

    fun onToggleShift(doubleTap: Boolean = false) {
        _state.value = engine.onToggleShift(doubleTap)
    }

    fun onToggleScriptMode() {
        _state.value = engine.onToggleScriptMode()
    }

    fun onCycleIndicLanguage() {
        val nextLang = engine.onCycleIndicLanguage()
        _state.value = engine.state
        scope.launch {
            preferencesRepository.setIndicLanguage(nextLang)
        }
    }

    fun onQuickTranslate(emptyPrompt: String = "Type or select text first") {
        val translator = translateTextUseCase ?: return
        if (engine.state.isSensitiveField) return
        val extracted = engine.extractQuickTranslateInput()
        if (extracted == null) {
            _state.value = engine.onQuickTranslateError(emptyPrompt)
            return
        }
        val (snippet, isSelection) = extracted
        val targetLang = if (DetectLanguageUseCase.inferScriptLanguageCode(snippet) != null) {
            TranslationLanguage.ENGLISH.code
        } else {
            engine.state.indicLanguage.code
        }

        _state.value = engine.onQuickTranslateStarted()
        scope.launch {
            when (
                val result = translator(
                    text = snippet,
                    sourceLanguage = TranslationLanguage.AUTO.code,
                    targetLanguage = targetLang
                )
            ) {
                is AppResult.Success -> {
                    _state.value = engine.onQuickTranslateResult(
                        sourceCharCount = snippet.length,
                        isSelection = isSelection,
                        translatedText = result.data.translatedText
                    )
                }
                is AppResult.Error -> {
                    _state.value = engine.onQuickTranslateError(result.message)
                }
            }
        }
    }

    fun onDismissQuickTranslateStatus() {
        _state.value = engine.dismissQuickTranslateStatus()
    }

    fun onSwitchLayer(layer: KeyboardLayer) {
        _state.value = engine.onSwitchLayer(layer)
    }

    fun destroy() {
        suggestionCoordinator.cancelPending()
        scope.cancel()
    }

    private fun resolveDarkTheme(mode: AppThemeMode): Boolean = when (mode) {
        AppThemeMode.SYSTEM -> isSystemDarkMode()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
}
