package com.hindimate.ime

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import com.hindimate.app.MainActivity
import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import com.hindimate.ime.input.AndroidInputConnectionBridge
import com.hindimate.ime.ui.EmojiCategory
import com.hindimate.ime.ui.HindiMateKeyboardView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Isolated Android InputMethodService for HindiMate.
 * Never logs raw user typing or captures password inputs.
 */
@AndroidEntryPoint
class HindiMateInputMethodService : InputMethodService(), HindiMateKeyboardView.KeyboardActionListener {

    @Inject
    lateinit var preferencesRepository: AppPreferencesRepository

    @Inject
    lateinit var getTransliterationSuggestionsUseCase: GetTransliterationSuggestionsUseCase

    @Inject
    lateinit var translateTextUseCase: TranslateTextUseCase

    @Inject
    lateinit var dispatchers: AppDispatchers

    private var controller: KeyboardController? = null
    private var keyboardView: HindiMateKeyboardView? = null
    private var uiScope: CoroutineScope? = null

    override fun onCreate() {
        super.onCreate()
        val bridge = AndroidInputConnectionBridge { currentInputConnection }
        controller = KeyboardController(
            inputBridge = bridge,
            preferencesRepository = preferencesRepository,
            getSuggestionsUseCase = getTransliterationSuggestionsUseCase,
            dispatchers = dispatchers,
            isSystemDarkMode = ::isSystemInDarkMode,
            translateTextUseCase = translateTextUseCase
        )
    }

    override fun onCreateInputView(): View {
        uiScope?.cancel()
        val scope = CoroutineScope(SupervisorJob() + dispatchers.main)
        uiScope = scope

        val view = HindiMateKeyboardView(this, this)
        keyboardView = view

        val activeController = controller
        if (activeController != null) {
            scope.launch {
                activeController.state.collectLatest { state ->
                    keyboardView?.render(state)
                }
            }
        }
        return view
    }

    override fun onStartInputView(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(attribute, restarting)
        controller?.onStartInputView(attribute)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        controller?.onFinishInputView()
        super.onFinishInputView(finishingInput)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )
        controller?.onUpdateSelection(
            newSelStart = newSelStart,
            newSelEnd = newSelEnd,
            candidatesStart = candidatesStart,
            candidatesEnd = candidatesEnd
        )
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        controller?.refreshTheme()
    }

    override fun onDestroy() {
        uiScope?.cancel()
        uiScope = null
        keyboardView = null
        controller?.destroy()
        controller = null
        super.onDestroy()
    }

    override fun onCharacter(text: String) {
        controller?.onCharacter(text)
    }

    override fun onSpace() {
        controller?.onSpace()
    }

    override fun onBackspace() {
        controller?.onBackspace()
    }

    override fun onDeleteWord() {
        controller?.onDeleteWord()
    }

    override fun onCursorMove(deltaSteps: Int) {
        controller?.onCursorMove(deltaSteps)
    }

    override fun onEnter() {
        controller?.onEnter()
    }

    override fun onShift(doubleTap: Boolean) {
        controller?.onToggleShift(doubleTap)
    }

    override fun onToggleScriptMode() {
        controller?.onToggleScriptMode()
    }

    override fun onCycleIndicLanguage() {
        controller?.onCycleIndicLanguage()
    }

    override fun onQuickTranslate() {
        controller?.onQuickTranslate(getString(com.hindimate.R.string.quick_translate_empty))
    }

    override fun onDismissQuickTranslateStatus() {
        controller?.onDismissQuickTranslateStatus()
    }

    override fun onSwitchLayer(layer: KeyboardLayer) {
        controller?.onSwitchLayer(layer)
    }

    override fun onSelectEmojiCategory(category: EmojiCategory) {
        controller?.onSelectEmojiCategory(category)
    }

    override fun onSuggestionClick(suggestion: TransliterationSuggestion) {
        controller?.onSuggestionSelected(suggestion)
    }

    override fun onEmojiClick(emoji: String) {
        controller?.onEmojiSelected(emoji)
    }

    override fun onVoiceInput() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val voiceTarget = imm.enabledInputMethodList.firstNotNullOfOrNull { info ->
            val voiceSubtype = (0 until info.subtypeCount)
                .map { info.getSubtypeAt(it) }
                .firstOrNull { it.mode.equals("voice", ignoreCase = true) }
            if (voiceSubtype != null) info to voiceSubtype else null
        }

        if (voiceTarget != null) {
            val (info, subtype) = voiceTarget
            val switched = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    switchInputMethod(info.id, subtype)
                    true
                } else {
                    val token = window.window?.attributes?.token
                    if (token != null) {
                        @Suppress("DEPRECATION")
                        imm.setInputMethodAndSubtype(token, info.id, subtype)
                        true
                    } else {
                        false
                    }
                }
            }.getOrDefault(false)
            if (switched) return
        }

        imm.showInputMethodPicker()
    }

    override fun onSwitchKeyboard() {
        val switched = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                switchToNextInputMethod(false)
            } else {
                false
            }
        }.getOrDefault(false)

        if (!switched) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        }
    }

    override fun onOpenSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun isSystemInDarkMode(): Boolean {
        val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }
}
