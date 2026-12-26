package com.hindimate.ime.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.KeyboardLayer
import com.hindimate.ime.KeyboardState
import com.hindimate.ime.ShiftState

/**
 * Lightweight, responsive Android View-based keyboard layout host.
 * Avoids Compose WindowRecomposer overhead inside InputMethodService.
 */
class HindiMateKeyboardView(
    context: Context,
    private val listener: KeyboardActionListener
) : LinearLayout(context) {

    interface KeyboardActionListener {
        fun onCharacter(text: String)
        fun onSpace()
        fun onBackspace()
        fun onEnter()
        fun onShift(doubleTap: Boolean)
        fun onToggleScriptMode()
        fun onSwitchLayer(layer: KeyboardLayer)
        fun onSuggestionClick(suggestion: TransliterationSuggestion)
        fun onEmojiClick(emoji: String)
        fun onSwitchKeyboard()
        fun onOpenSettings()
    }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val stripContainer: LinearLayout
    private val languagePill: TextView
    private val suggestionScroll: HorizontalScrollView
    private val suggestionRow: LinearLayout
    private val settingsButton: TextView
    private val keysContainer: LinearLayout

    private var currentState = KeyboardState()
    private var renderedLayer: KeyboardLayer? = null
    private var renderedDarkTheme: Boolean? = null
    private var lastShiftTapTime = 0L

    private val keyViews = mutableListOf<Pair<KeySpec, TextView>>()
    private var repeatDeleteRunnable: Runnable? = null

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        // Ensure bottom keys clear system navigation/gesture bar insets
        ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
            val navBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.setPadding(0, dp(4), 0, navBottom + dp(6))
            insets
        }

        // Top Suggestion / Toolbar Strip
        stripContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(44))
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }

        languagePill = TextView(context).apply {
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            contentDescription = "Switch keyboard language"
            setPadding(dp(12), dp(6), dp(12), dp(6))
            setOnClickListener {
                emitFeedback(this)
                listener.onToggleScriptMode()
            }
        }

        suggestionScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                marginStart = dp(8)
                marginEnd = dp(6)
            }
        }

        suggestionRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        }
        suggestionScroll.addView(suggestionRow)

        settingsButton = TextView(context).apply {
            text = "⚙"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(4), dp(10), dp(4))
            contentDescription = "Keyboard settings"
            setOnClickListener {
                emitFeedback(this)
                listener.onOpenSettings()
            }
        }

        stripContainer.addView(languagePill)
        stripContainer.addView(suggestionScroll)
        stripContainer.addView(settingsButton)

        keysContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            setPadding(dp(4), dp(4), dp(4), dp(2))
        }

        addView(stripContainer)
        addView(keysContainer)

        render(currentState)
    }

    fun render(state: KeyboardState) {
        currentState = state
        val palette = if (state.isDarkTheme) KeyboardThemePalette.Dark else KeyboardThemePalette.Light

        setBackgroundColor(palette.background)
        stripContainer.setBackgroundColor(palette.stripBackground)
        settingsButton.setTextColor(palette.secondaryHintText)

        // Update language indicator pill
        val isHindiMode = state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI
        languagePill.text = if (isHindiMode) "हिं" else "EN"
        languagePill.setTextColor(palette.primaryAccentText)
        languagePill.background = roundedRippleDrawable(
            fillColor = if (isHindiMode) palette.primaryAccentBackground else palette.functionalKeyBackground,
            rippleColor = palette.keyRipple,
            radiusDp = 14f
        )
        if (!isHindiMode) {
            languagePill.setTextColor(palette.functionalKeyText)
        }

        // Rebuild key rows only when layer or theme changes
        if (renderedLayer != state.layer || renderedDarkTheme != state.isDarkTheme) {
            rebuildKeys(state.layer, palette)
            renderedLayer = state.layer
            renderedDarkTheme = state.isDarkTheme
        }

        updateDynamicKeyLabels(state, palette)
        renderSuggestionStrip(state, palette)
    }

    private fun rebuildKeys(layer: KeyboardLayer, palette: KeyboardThemePalette) {
        keysContainer.removeAllViews()
        keyViews.clear()

        val rows = when (layer) {
            KeyboardLayer.ALPHA -> KeyboardLayouts.alphaRows
            KeyboardLayer.SYMBOLS_PRIMARY -> KeyboardLayouts.symbolsPrimaryRows
            KeyboardLayer.SYMBOLS_SECONDARY -> KeyboardLayouts.symbolsSecondaryRows
            KeyboardLayer.EMOJI -> KeyboardLayouts.emojiRows
        }

        val keyHeight = if (layer == KeyboardLayer.EMOJI) dp(44) else dp(48)

        for (row in rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, keyHeight).apply {
                    topMargin = dp(3)
                    bottomMargin = dp(3)
                }
            }

            for (spec in row) {
                if (spec is KeySpec.Spacer) {
                    rowLayout.addView(View(context).apply {
                        layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight)
                    })
                    continue
                }

                val keyView = createKeyButton(spec, palette)
                keyViews.add(spec to keyView)
                rowLayout.addView(keyView)
            }

            keysContainer.addView(rowLayout)
        }
    }

    private fun createKeyButton(spec: KeySpec, palette: KeyboardThemePalette): TextView {
        val isFunctional = spec is KeySpec.Shift ||
            spec is KeySpec.Backspace ||
            spec is KeySpec.LayerSwitch ||
            spec is KeySpec.GlobeSwitch
        val isPrimary = spec is KeySpec.Enter

        val bg = when {
            isPrimary -> palette.primaryAccentBackground
            isFunctional -> palette.functionalKeyBackground
            else -> palette.keyBackground
        }
        val textColor = when {
            isPrimary -> palette.primaryAccentText
            isFunctional -> palette.functionalKeyText
            else -> palette.keyText
        }

        return TextView(context).apply {
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight).apply {
                marginStart = dp(2.5f)
                marginEnd = dp(2.5f)
            }
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(textColor)
            setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                when (spec) {
                    is KeySpec.Emoji -> 22f
                    is KeySpec.Space -> 13f
                    is KeySpec.LayerSwitch -> 13f
                    is KeySpec.Enter -> 15f
                    else -> 19f
                }
            )
            typeface = if (isFunctional || isPrimary) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            background = roundedRippleDrawable(bg, palette.keyRipple, radiusDp = 8f)

            text = when (spec) {
                is KeySpec.Character -> spec.label
                is KeySpec.Shift -> "⇧"
                is KeySpec.Backspace -> "⌫"
                is KeySpec.LayerSwitch -> spec.label
                is KeySpec.GlobeSwitch -> "🌐"
                is KeySpec.Space -> "HindiMate"
                is KeySpec.Enter -> "↵"
                is KeySpec.Emoji -> spec.glyph
                is KeySpec.Spacer -> ""
            }
            contentDescription = when (spec) {
                is KeySpec.Character -> spec.label
                is KeySpec.Shift -> "Shift"
                is KeySpec.Backspace -> "Backspace"
                is KeySpec.LayerSwitch -> "Switch to ${spec.label}"
                is KeySpec.GlobeSwitch -> "Switch input method"
                is KeySpec.Space -> "Space"
                is KeySpec.Enter -> "Enter"
                is KeySpec.Emoji -> "Emoji ${spec.glyph}"
                is KeySpec.Spacer -> null
            }

            when (spec) {
                is KeySpec.Backspace -> wireBackspaceTouch(this)
                is KeySpec.Shift -> setOnClickListener {
                    emitFeedback(this)
                    val now = System.currentTimeMillis()
                    val doubleTap = (now - lastShiftTapTime) < 320L
                    lastShiftTapTime = if (doubleTap) 0L else now
                    listener.onShift(doubleTap)
                }
                is KeySpec.Character -> setOnClickListener {
                    emitFeedback(this)
                    val out = if (currentState.layer == KeyboardLayer.ALPHA && currentState.isShifted) {
                        spec.value.uppercase()
                    } else {
                        spec.value
                    }
                    listener.onCharacter(out)
                }
                is KeySpec.Space -> {
                    setOnClickListener {
                        emitFeedback(this)
                        listener.onSpace()
                    }
                    setOnLongClickListener {
                        emitFeedback(this)
                        listener.onSwitchKeyboard()
                        true
                    }
                }
                is KeySpec.Enter -> setOnClickListener {
                    emitFeedback(this)
                    listener.onEnter()
                }
                is KeySpec.LayerSwitch -> setOnClickListener {
                    emitFeedback(this)
                    listener.onSwitchLayer(spec.targetLayer)
                }
                is KeySpec.GlobeSwitch -> {
                    setOnClickListener {
                        emitFeedback(this)
                        listener.onSwitchKeyboard()
                    }
                }
                is KeySpec.Emoji -> setOnClickListener {
                    emitFeedback(this)
                    listener.onEmojiClick(spec.glyph)
                }
                is KeySpec.Spacer -> Unit
            }
        }
    }

    private fun wireBackspaceTouch(button: TextView) {
        button.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    view.isPressed = true
                    emitFeedback(view)
                    listener.onBackspace()
                    startRepeatDelete(view)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.isPressed = false
                    stopRepeatDelete()
                    true
                }
                else -> false
            }
        }
    }

    private fun startRepeatDelete(view: View) {
        stopRepeatDelete()
        val runnable = object : Runnable {
            override fun run() {
                if (!view.isPressed) return
                emitFeedback(view)
                listener.onBackspace()
                mainHandler.postDelayed(this, 65L)
            }
        }
        repeatDeleteRunnable = runnable
        mainHandler.postDelayed(runnable, 380L)
    }

    private fun stopRepeatDelete() {
        repeatDeleteRunnable?.let { mainHandler.removeCallbacks(it) }
        repeatDeleteRunnable = null
    }

    private fun updateDynamicKeyLabels(state: KeyboardState, palette: KeyboardThemePalette) {
        for ((spec, view) in keyViews) {
            when (spec) {
                is KeySpec.Character -> {
                    if (state.layer == KeyboardLayer.ALPHA) {
                        view.text = if (state.isShifted) spec.label.uppercase() else spec.label
                    }
                }
                is KeySpec.Shift -> {
                    view.text = when (state.shiftState) {
                        ShiftState.OFF -> "⇧"
                        ShiftState.ONCE -> "⬆"
                        ShiftState.CAPS_LOCK -> "⇪"
                    }
                    val fill = if (state.shiftState == ShiftState.CAPS_LOCK) {
                        palette.primaryAccentBackground
                    } else {
                        palette.functionalKeyBackground
                    }
                    val color = if (state.shiftState == ShiftState.CAPS_LOCK) {
                        palette.primaryAccentText
                    } else {
                        palette.functionalKeyText
                    }
                    view.setTextColor(color)
                    view.background = roundedRippleDrawable(fill, palette.keyRipple, 8f)
                }
                is KeySpec.Space -> {
                    view.text = if (state.isSensitiveField) {
                        "HindiMate • Private"
                    } else if (state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI) {
                        "HindiMate • Hinglish"
                    } else {
                        "HindiMate • English"
                    }
                }
                is KeySpec.Enter -> {
                    view.text = when (state.imeAction) {
                        EditorInfo.IME_ACTION_SEND -> "Send"
                        EditorInfo.IME_ACTION_SEARCH -> "Search"
                        EditorInfo.IME_ACTION_GO -> "Go"
                        EditorInfo.IME_ACTION_NEXT -> "Next"
                        EditorInfo.IME_ACTION_DONE -> if (state.isMultiLine) "↵" else "Done"
                        else -> "↵"
                    }
                }
                else -> Unit
            }
        }
    }

    private fun renderSuggestionStrip(state: KeyboardState, palette: KeyboardThemePalette) {
        suggestionRow.removeAllViews()

        if (state.isSensitiveField) {
            suggestionRow.addView(TextView(context).apply {
                text = "🔒 Private field — suggestions paused"
                textSize = 13f
                setTextColor(palette.secondaryHintText)
                setPadding(dp(8), 0, dp(8), 0)
            })
            return
        }

        if (state.shouldShowSuggestions && state.suggestions.isNotEmpty()) {
            state.suggestions.forEachIndexed { index, suggestion ->
                val isPrimary = index == 0
                val chip = TextView(context).apply {
                    text = suggestion.converted
                    textSize = 15f
                    typeface = if (isPrimary) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    setTextColor(palette.suggestionText)
                    gravity = Gravity.CENTER
                    setPadding(dp(12), dp(5), dp(12), dp(5))
                    layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                        marginEnd = dp(6)
                    }
                    background = if (isPrimary) {
                        roundedRippleDrawable(
                            fillColor = palette.suggestionPrimaryBackground,
                            rippleColor = palette.keyRipple,
                            radiusDp = 12f,
                            strokeColor = palette.suggestionPrimaryBorder,
                            strokeWidthDp = 1
                        )
                    } else {
                        roundedRippleDrawable(
                            fillColor = palette.suggestionChipBackground,
                            rippleColor = palette.keyRipple,
                            radiusDp = 12f
                        )
                    }
                    setOnClickListener {
                        emitFeedback(this)
                        listener.onSuggestionClick(suggestion)
                    }
                }
                suggestionRow.addView(chip)
            }
            suggestionScroll.scrollTo(0, 0)
            return
        }

        // Idle toolbar shortcuts: Emoji toggle + Switch IME
        val emojiToggle = TextView(context).apply {
            text = if (state.layer == KeyboardLayer.EMOJI) "ABC" else "☺ Emoji"
            textSize = 13f
            setTextColor(palette.functionalKeyText)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(8)
            }
            background = roundedRippleDrawable(palette.suggestionChipBackground, palette.keyRipple, 12f)
            setOnClickListener {
                emitFeedback(this)
                val target = if (state.layer == KeyboardLayer.EMOJI) KeyboardLayer.ALPHA else KeyboardLayer.EMOJI
                listener.onSwitchLayer(target)
            }
        }
        suggestionRow.addView(emojiToggle)

        val hintLabel = TextView(context).apply {
            text = if (state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI) {
                "Type Hinglish for Hindi suggestions"
            } else {
                "English mode active"
            }
            textSize = 12.5f
            setTextColor(palette.secondaryHintText)
            setPadding(dp(4), 0, dp(4), 0)
        }
        suggestionRow.addView(hintLabel)
    }

    private fun emitFeedback(view: View) {
        if (currentState.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (currentState.soundEnabled) {
            audioManager?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        }
    }

    private fun roundedRippleDrawable(
        fillColor: Int,
        rippleColor: Int,
        radiusDp: Float,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 0
    ): RippleDrawable {
        val shape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpFloat(radiusDp)
            setColor(fillColor)
            if (strokeColor != null && strokeWidthDp > 0) {
                setStroke(dp(strokeWidthDp.toFloat()), strokeColor)
            }
        }
        return RippleDrawable(ColorStateList.valueOf(rippleColor), shape, null)
    }

    private fun dp(value: Int): Int = dp(value.toFloat())

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

    private fun dpFloat(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    override fun onDetachedFromWindow() {
        stopRepeatDelete()
        super.onDetachedFromWindow()
    }
}
