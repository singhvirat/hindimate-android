package com.hindimate.ime.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hindimate.R
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.ime.KeyboardLayer
import com.hindimate.ime.KeyboardState
import com.hindimate.ime.ShiftState
import kotlin.math.abs

/**
 * Lightweight, tactile Android View-based keyboard layout host.
 * Features floating key previews, immediate ACTION_DOWN haptics, 3D keycap depth,
 * zero dead-gap row hit testing, long-press digits/punctuation, and spacebar cursor swipe.
 */
@SuppressLint("ClickableViewAccessibility", "ViewConstructor")
class HindiMateKeyboardView(
    context: Context,
    private val listener: KeyboardActionListener
) : LinearLayout(context) {

    interface KeyboardActionListener {
        fun onCharacter(text: String)
        fun onSpace()
        fun onBackspace()
        fun onDeleteWord()
        fun onCursorMove(deltaSteps: Int)
        fun onEnter()
        fun onShift(doubleTap: Boolean)
        fun onToggleScriptMode()
        fun onCycleIndicLanguage()
        fun onQuickTranslate()
        fun onDismissQuickTranslateStatus()
        fun onSwitchLayer(layer: KeyboardLayer)
        fun onSelectEmojiCategory(category: EmojiCategory)
        fun onSuggestionClick(suggestion: TransliterationSuggestion)
        fun onEmojiClick(emoji: String)
        fun onVoiceInput()
        fun onSwitchKeyboard()
        fun onOpenSettings()
    }

    private class KeyCapView(
        context: Context,
        val spec: KeySpec,
        val mainLabel: TextView,
        val hintLabel: TextView?
    ) : FrameLayout(context)

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val stripContainer: LinearLayout
    private val languagePill: TextView
    private val suggestionScroll: HorizontalScrollView
    private val suggestionRow: LinearLayout
    private val micButton: TextView
    private val settingsButton: TextView
    private val keysContainer: LinearLayout

    private val previewContainer: LinearLayout
    private val previewPopup: PopupWindow
    private var previewPopupAnchorX = 0
    private var previewPopupAnchorY = 0
    private var previewOptionViews = mutableListOf<TextView>()

    private var currentState = KeyboardState()
    private var renderedLayer: KeyboardLayer? = null
    private var renderedEmojiCategory: EmojiCategory? = null
    private var renderedThemeStyle: KeyboardThemeStyle? = null
    private var renderedDarkTheme: Boolean? = null
    private var renderedHeightMode: KeyboardHeightMode? = null
    private var renderedShowNumberRow: Boolean? = null
    private var lastShiftTapTime = 0L

    private val keyViews = mutableListOf<KeyCapView>()
    private var repeatDeleteRunnable: Runnable? = null

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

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
            contentDescription = context.getString(R.string.switch_lang_cd)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            setOnClickListener {
                emitFeedback(this)
                listener.onToggleScriptMode()
            }
            setOnLongClickListener {
                emitLongPressHaptic(this)
                listener.onCycleIndicLanguage()
                true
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

        micButton = TextView(context).apply {
            text = "🎤"
            textSize = 15.5f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(4), dp(8), dp(4))
            contentDescription = context.getString(R.string.voice_typing_cd)
            setOnClickListener {
                emitFeedback(this)
                listener.onVoiceInput()
            }
        }

        settingsButton = TextView(context).apply {
            text = "⚙"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(4), dp(10), dp(4))
            contentDescription = context.getString(R.string.keyboard_settings_cd)
            setOnClickListener {
                emitFeedback(this)
                listener.onOpenSettings()
            }
        }

        stripContainer.addView(languagePill)
        stripContainer.addView(suggestionScroll)
        stripContainer.addView(micButton)
        stripContainer.addView(settingsButton)

        keysContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            setPadding(dp(4), dp(4), dp(4), dp(2))
        }

        addView(stripContainer)
        addView(keysContainer)

        previewContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(4), dp(6), dp(4))
            elevation = dpFloat(8f)
        }
        previewPopup = PopupWindow(
            previewContainer,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            false
        ).apply {
            isTouchable = false
            isFocusable = false
            isClippingEnabled = false
        }

        render(currentState)
    }

    fun render(state: KeyboardState) {
        currentState = state
        val palette = KeyboardThemePalette.resolve(state.themeStyle, state.isDarkTheme)

        setBackgroundColor(palette.background)
        stripContainer.setBackgroundColor(palette.stripBackground)
        micButton.setTextColor(palette.secondaryHintText)
        settingsButton.setTextColor(palette.secondaryHintText)

        val isIndicMode = state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI
        languagePill.text = if (isIndicMode) state.indicLanguage.shortBadge else "EN"
        languagePill.setTextColor(
            if (isIndicMode) palette.primaryAccentText else palette.functionalKeyText
        )
        languagePill.background = roundedRippleDrawable(
            fillColor = if (isIndicMode) palette.primaryAccentBackground else palette.functionalKeyBackground,
            rippleColor = palette.keyRipple,
            radiusDp = 14f
        )

        val needsRebuild = renderedLayer != state.layer ||
            (state.layer == KeyboardLayer.EMOJI && renderedEmojiCategory != state.emojiCategory) ||
            renderedThemeStyle != state.themeStyle ||
            renderedDarkTheme != state.isDarkTheme ||
            renderedHeightMode != state.keyboardHeightMode ||
            renderedShowNumberRow != state.showNumberRow

        if (needsRebuild) {
            dismissPreview()
            rebuildKeys(state, palette)
            renderedLayer = state.layer
            renderedEmojiCategory = state.emojiCategory
            renderedThemeStyle = state.themeStyle
            renderedDarkTheme = state.isDarkTheme
            renderedHeightMode = state.keyboardHeightMode
            renderedShowNumberRow = state.showNumberRow
        }

        updateDynamicKeyLabels(state, palette)
        renderSuggestionStrip(state, palette)
    }

    private fun rebuildKeys(state: KeyboardState, palette: KeyboardThemePalette) {
        keysContainer.removeAllViews()
        keyViews.clear()

        val rows = when (state.layer) {
            KeyboardLayer.ALPHA -> KeyboardLayouts.alphaRowsWithOptionalNumbers(state.showNumberRow)
            KeyboardLayer.SYMBOLS_PRIMARY -> KeyboardLayouts.symbolsPrimaryRows
            KeyboardLayer.SYMBOLS_SECONDARY -> KeyboardLayouts.symbolsSecondaryRows
            KeyboardLayer.EMOJI -> KeyboardLayouts.emojiRowsFor(state.emojiCategory)
        }

        val baseHeightDp = state.keyboardHeightMode.keyHeightDp
        val keyHeight = when {
            state.layer == KeyboardLayer.EMOJI -> dp((baseHeightDp - 4).coerceAtLeast(38))
            state.layer == KeyboardLayer.ALPHA && state.showNumberRow -> dp((baseHeightDp - 4).coerceAtLeast(38))
            else -> dp(baseHeightDp)
        }

        for (row in rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, keyHeight).apply {
                    topMargin = dp(2.5f)
                    bottomMargin = dp(2.5f)
                }
            }

            val rowKeyCaps = mutableListOf<KeyCapView>()
            for (spec in row) {
                if (spec is KeySpec.Spacer) {
                    rowLayout.addView(View(context).apply {
                        layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight)
                    })
                    continue
                }

                val keyCap = createKeyCapView(spec, palette)
                keyViews.add(keyCap)
                rowKeyCaps.add(keyCap)
                rowLayout.addView(keyCap)
            }

            wireRowTouch(rowLayout, rowKeyCaps, palette)
            keysContainer.addView(rowLayout)
        }
    }

    private fun createKeyCapView(spec: KeySpec, palette: KeyboardThemePalette): KeyCapView {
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
        val pressedBg = when {
            isPrimary -> palette.primaryAccentPressedBackground
            isFunctional -> palette.functionalKeyPressedBackground
            else -> palette.keyPressedBackground
        }
        val textColor = when {
            isPrimary -> palette.primaryAccentText
            isFunctional -> palette.functionalKeyText
            else -> palette.keyText
        }

        val mainLabel = TextView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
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
        }

        val hintText = (spec as? KeySpec.Character)?.longPressHint
        val hintLabel = if (hintText != null) {
            TextView(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP or Gravity.END
                ).apply {
                    topMargin = dp(2)
                    marginEnd = dp(4)
                }
                text = hintText
                setTextColor(palette.keyHintText)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                typeface = Typeface.DEFAULT_BOLD
            }
        } else {
            null
        }

        val cap = KeyCapView(context, spec, mainLabel, hintLabel).apply {
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight).apply {
                marginStart = dp(2.5f)
                marginEnd = dp(2.5f)
            }
            background = tactileKeyDrawable(
                normalColor = bg,
                pressedColor = pressedBg,
                shadowColor = palette.keyShadow
            )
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
            addView(mainLabel)
            if (hintLabel != null) addView(hintLabel)
        }
        return cap
    }

    /**
     * Unified row-level touch handling eliminates dead zones between keys,
     * fires haptics immediately on ACTION_DOWN, supports key preview popups,
     * long-press numbers/punctuation, and spacebar cursor swipe.
     */
    private fun wireRowTouch(
        rowLayout: LinearLayout,
        rowCaps: List<KeyCapView>,
        palette: KeyboardThemePalette
    ) {
        var activeCap: KeyCapView? = null
        var longPressTriggered = false
        var multiOptionsActive = false
        var activeMultiOptions: List<String> = emptyList()
        var selectedMultiIndex = 0
        var longPressRunnable: Runnable? = null

        var downX = 0f
        var lastCursorX = 0f
        var isCursorDragging = false
        var wordDeletedBySwipe = false
        var backspaceRepeatCount = 0

        val cursorStepPx = dpFloat(16f)
        val backspaceSwipePx = dpFloat(36f)

        fun cancelLongPress() {
            longPressRunnable?.let { mainHandler.removeCallbacks(it) }
            longPressRunnable = null
        }

        fun resetTouchState() {
            cancelLongPress()
            stopRepeatDelete()
            activeCap?.isPressed = false
            activeCap = null
            longPressTriggered = false
            multiOptionsActive = false
            activeMultiOptions = emptyList()
            selectedMultiIndex = 0
            isCursorDragging = false
            wordDeletedBySwipe = false
            backspaceRepeatCount = 0
            dismissPreview()
        }

        fun activateKeyCap(cap: KeyCapView) {
            if (activeCap === cap) return
            cancelLongPress()
            stopRepeatDelete()
            activeCap?.isPressed = false
            activeCap = cap
            cap.isPressed = true

            when (val spec = cap.spec) {
                is KeySpec.Backspace -> {
                    emitFeedback(cap)
                    listener.onBackspace()
                    backspaceRepeatCount = 0
                    val runnable = object : Runnable {
                        override fun run() {
                            if (activeCap !== cap) return
                            backspaceRepeatCount++
                            emitFeedback(cap)
                            if (backspaceRepeatCount >= 10) {
                                listener.onDeleteWord()
                                mainHandler.postDelayed(this, 160L)
                            } else {
                                listener.onBackspace()
                                mainHandler.postDelayed(this, 60L)
                            }
                        }
                    }
                    repeatDeleteRunnable = runnable
                    mainHandler.postDelayed(runnable, 380L)
                }

                is KeySpec.Space -> {
                    emitFeedback(cap)
                    val runnable = Runnable {
                        if (activeCap === cap && !isCursorDragging) {
                            longPressTriggered = true
                            emitLongPressHaptic(cap)
                            listener.onSwitchKeyboard()
                        }
                    }
                    longPressRunnable = runnable
                    mainHandler.postDelayed(runnable, 520L)
                }

                is KeySpec.Character -> {
                    emitFeedback(cap)
                    val displayGlyph = if (currentState.layer == KeyboardLayer.ALPHA && currentState.isShifted) {
                        spec.label.uppercase()
                    } else {
                        spec.label
                    }
                    showSinglePreview(cap, displayGlyph, palette)

                    if (spec.longPressOptions.isNotEmpty()) {
                        val runnable = Runnable {
                            if (activeCap !== cap) return@Runnable
                            longPressTriggered = true
                            emitLongPressHaptic(cap)
                            if (spec.longPressOptions.size == 1) {
                                showSinglePreview(cap, spec.longPressOptions.first(), palette)
                            } else {
                                multiOptionsActive = true
                                activeMultiOptions = spec.longPressOptions
                                selectedMultiIndex = 0
                                showMultiOptionPreview(cap, spec.longPressOptions, 0, palette)
                            }
                        }
                        longPressRunnable = runnable
                        mainHandler.postDelayed(runnable, 380L)
                    }
                }

                is KeySpec.Emoji -> {
                    emitFeedback(cap)
                    showSinglePreview(cap, spec.glyph, palette)
                }

                else -> {
                    emitFeedback(cap)
                }
            }
        }

        rowLayout.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    lastCursorX = event.x
                    isCursorDragging = false
                    longPressTriggered = false
                    multiOptionsActive = false
                    wordDeletedBySwipe = false
                    val cap = findNearestKeyCap(rowCaps, event.x) ?: return@setOnTouchListener false
                    activateKeyCap(cap)
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val current = activeCap ?: return@setOnTouchListener false
                    if (multiOptionsActive && activeMultiOptions.isNotEmpty()) {
                        val idx = resolvePopupOptionIndex(event.rawX, activeMultiOptions.size)
                        if (idx != selectedMultiIndex) {
                            selectedMultiIndex = idx
                            emitFeedback(current)
                            updateMultiOptionSelection(idx, palette)
                        }
                        return@setOnTouchListener true
                    }

                    when (current.spec) {
                        is KeySpec.Space -> {
                            val totalDx = event.x - downX
                            if (!isCursorDragging && abs(totalDx) >= cursorStepPx) {
                                isCursorDragging = true
                                cancelLongPress()
                                current.mainLabel.text = context.getString(R.string.cursor_swipe_hint)
                            }
                            if (isCursorDragging) {
                                val stepDx = event.x - lastCursorX
                                val steps = (stepDx / cursorStepPx).toInt()
                                if (steps != 0) {
                                    lastCursorX += steps * cursorStepPx
                                    emitFeedback(current)
                                    listener.onCursorMove(steps)
                                }
                            }
                        }

                        is KeySpec.Backspace -> {
                            if (!wordDeletedBySwipe && (downX - event.x) >= backspaceSwipePx) {
                                wordDeletedBySwipe = true
                                stopRepeatDelete()
                                emitLongPressHaptic(current)
                                listener.onDeleteWord()
                            }
                        }

                        is KeySpec.Character, is KeySpec.Emoji -> {
                            if (!longPressTriggered) {
                                val hovered = findNearestKeyCap(rowCaps, event.x)
                                if (hovered != null && hovered !== current &&
                                    (hovered.spec is KeySpec.Character || hovered.spec is KeySpec.Emoji)
                                ) {
                                    activateKeyCap(hovered)
                                }
                            }
                        }

                        else -> Unit
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    val current = activeCap
                    if (current != null) {
                        when (val spec = current.spec) {
                            is KeySpec.Character -> {
                                val textToCommit = when {
                                    multiOptionsActive && activeMultiOptions.isNotEmpty() ->
                                        activeMultiOptions[selectedMultiIndex]
                                    longPressTriggered && spec.longPressOptions.isNotEmpty() ->
                                        spec.longPressOptions.first()
                                    currentState.layer == KeyboardLayer.ALPHA && currentState.isShifted ->
                                        spec.value.uppercase()
                                    else -> spec.value
                                }
                                listener.onCharacter(textToCommit)
                            }
                            is KeySpec.Emoji -> listener.onEmojiClick(spec.glyph)
                            is KeySpec.Space -> {
                                if (isCursorDragging) {
                                    updateDynamicKeyLabels(currentState, palette)
                                } else if (!longPressTriggered) {
                                    listener.onSpace()
                                }
                            }
                            is KeySpec.Shift -> {
                                val now = System.currentTimeMillis()
                                val doubleTap = (now - lastShiftTapTime) < 320L
                                lastShiftTapTime = if (doubleTap) 0L else now
                                listener.onShift(doubleTap)
                            }
                            is KeySpec.Enter -> listener.onEnter()
                            is KeySpec.LayerSwitch -> listener.onSwitchLayer(spec.targetLayer)
                            is KeySpec.GlobeSwitch -> listener.onSwitchKeyboard()
                            is KeySpec.Backspace, is KeySpec.Spacer -> Unit
                        }
                    }
                    resetTouchState()
                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    if (isCursorDragging) {
                        updateDynamicKeyLabels(currentState, palette)
                    }
                    resetTouchState()
                    true
                }

                else -> false
            }
        }
    }

    private fun findNearestKeyCap(rowCaps: List<KeyCapView>, x: Float): KeyCapView? {
        if (rowCaps.isEmpty()) return null
        var closest: KeyCapView? = null
        var minDistance = Float.MAX_VALUE
        for (cap in rowCaps) {
            if (x >= cap.left && x <= cap.right) {
                return cap
            }
            val center = (cap.left + cap.right) / 2f
            val dist = abs(x - center)
            if (dist < minDistance) {
                minDistance = dist
                closest = cap
            }
        }
        return closest
    }

    private fun showSinglePreview(anchor: View, glyph: String, palette: KeyboardThemePalette) {
        if (windowToken == null) return
        previewContainer.removeAllViews()
        previewOptionViews.clear()

        previewContainer.background = previewCardDrawable(palette)
        val label = TextView(context).apply {
            text = glyph
            setTextColor(palette.previewText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minWidth = dp(46)
            minHeight = dp(52)
        }
        previewContainer.addView(label)

        showPreviewAtAnchor(anchor)
    }

    private fun showMultiOptionPreview(
        anchor: View,
        options: List<String>,
        selectedIdx: Int,
        palette: KeyboardThemePalette
    ) {
        if (windowToken == null) return
        previewContainer.removeAllViews()
        previewOptionViews.clear()

        previewContainer.background = previewCardDrawable(palette)
        options.forEachIndexed { index, option ->
            val optView = TextView(context).apply {
                text = option
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                minWidth = dp(36)
                minHeight = dp(46)
                setPadding(dp(8), dp(4), dp(8), dp(4))
            }
            previewOptionViews.add(optView)
            previewContainer.addView(optView)
        }
        updateMultiOptionSelection(selectedIdx, palette)
        showPreviewAtAnchor(anchor)
    }

    private fun updateMultiOptionSelection(selectedIdx: Int, palette: KeyboardThemePalette) {
        previewOptionViews.forEachIndexed { idx, tv ->
            val selected = idx == selectedIdx
            tv.setTextColor(if (selected) palette.primaryAccentText else palette.previewText)
            tv.background = if (selected) {
                GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpFloat(8f)
                    setColor(palette.primaryAccentBackground)
                }
            } else {
                null
            }
        }
    }

    private fun resolvePopupOptionIndex(rawX: Float, optionCount: Int): Int {
        if (optionCount <= 1 || previewContainer.width <= 0) return 0
        val loc = IntArray(2)
        previewContainer.getLocationOnScreen(loc)
        val relX = (rawX - loc[0]).coerceIn(0f, (previewContainer.width - 1).toFloat())
        val idx = ((relX / previewContainer.width) * optionCount).toInt()
        return idx.coerceIn(0, optionCount - 1)
    }

    private fun showPreviewAtAnchor(anchor: View) {
        previewContainer.measure(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val popupW = previewContainer.measuredWidth
        val popupH = previewContainer.measuredHeight

        val anchorLoc = IntArray(2)
        anchor.getLocationInWindow(anchorLoc)
        val rootWidth = width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels

        val x = (anchorLoc[0] + (anchor.width - popupW) / 2)
            .coerceIn(dp(4), (rootWidth - popupW - dp(4)).coerceAtLeast(dp(4)))
        val y = (anchorLoc[1] - popupH - dp(6)).coerceAtLeast(0)

        previewPopupAnchorX = x
        previewPopupAnchorY = y

        runCatching {
            if (previewPopup.isShowing) {
                previewPopup.update(x, y, popupW, popupH)
            } else {
                previewPopup.showAtLocation(this, Gravity.NO_GRAVITY, x, y)
            }
        }
    }

    private fun dismissPreview() {
        runCatching {
            if (previewPopup.isShowing) {
                previewPopup.dismiss()
            }
        }
    }

    private fun stopRepeatDelete() {
        repeatDeleteRunnable?.let { mainHandler.removeCallbacks(it) }
        repeatDeleteRunnable = null
    }

    private fun updateDynamicKeyLabels(state: KeyboardState, palette: KeyboardThemePalette) {
        for (cap in keyViews) {
            when (val spec = cap.spec) {
                is KeySpec.Character -> {
                    if (state.layer == KeyboardLayer.ALPHA) {
                        cap.mainLabel.text = if (state.isShifted) spec.label.uppercase() else spec.label
                    }
                }
                is KeySpec.Shift -> {
                    cap.mainLabel.text = when (state.shiftState) {
                        ShiftState.OFF -> "⇧"
                        ShiftState.ONCE -> "⬆"
                        ShiftState.CAPS_LOCK -> "⇪"
                    }
                    val fill = if (state.shiftState == ShiftState.CAPS_LOCK) {
                        palette.primaryAccentBackground
                    } else {
                        palette.functionalKeyBackground
                    }
                    val pressedFill = if (state.shiftState == ShiftState.CAPS_LOCK) {
                        palette.primaryAccentPressedBackground
                    } else {
                        palette.functionalKeyPressedBackground
                    }
                    val color = if (state.shiftState == ShiftState.CAPS_LOCK) {
                        palette.primaryAccentText
                    } else {
                        palette.functionalKeyText
                    }
                    cap.mainLabel.setTextColor(color)
                    cap.background = tactileKeyDrawable(fill, pressedFill, palette.keyShadow)
                }
                is KeySpec.Space -> {
                    cap.mainLabel.text = when {
                        state.isSensitiveField -> context.getString(R.string.space_private)
                        state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI ->
                            context.getString(R.string.space_indic_format, state.indicLanguage.displayName)
                        else -> context.getString(R.string.space_english)
                    }
                }
                is KeySpec.Enter -> {
                    cap.mainLabel.text = when (state.imeAction) {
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
                text = context.getString(R.string.private_field_notice)
                textSize = 13f
                setTextColor(palette.secondaryHintText)
                setPadding(dp(8), 0, dp(8), 0)
            })
            return
        }

        if (state.layer == KeyboardLayer.EMOJI) {
            val abcBtn = TextView(context).apply {
                text = context.getString(R.string.emoji_back_abc)
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(palette.functionalKeyText)
                setPadding(dp(10), dp(5), dp(10), dp(5))
                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(6)
                }
                background = roundedRippleDrawable(palette.functionalKeyBackground, palette.keyRipple, 10f)
                setOnClickListener {
                    emitFeedback(this)
                    listener.onSwitchLayer(KeyboardLayer.ALPHA)
                }
            }
            suggestionRow.addView(abcBtn)

            EmojiCategory.entries.forEach { category ->
                val isSelected = category == state.emojiCategory
                val catChip = TextView(context).apply {
                    text = context.getString(R.string.emoji_cat_format, category.icon, category.label)
                    textSize = 12.5f
                    typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                    setTextColor(if (isSelected) palette.primaryAccentText else palette.suggestionText)
                    setPadding(dp(10), dp(5), dp(10), dp(5))
                    layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                        marginEnd = dp(6)
                    }
                    background = if (isSelected) {
                        roundedRippleDrawable(
                            fillColor = palette.primaryAccentBackground,
                            rippleColor = palette.keyRipple,
                            radiusDp = 12f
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
                        listener.onSelectEmojiCategory(category)
                    }
                }
                suggestionRow.addView(catChip)
            }
            return
        }

        if (state.isTranslatingInKeyboard) {
            suggestionRow.addView(TextView(context).apply {
                text = context.getString(R.string.quick_translate_busy)
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(palette.primaryAccentBackground)
                setPadding(dp(10), dp(5), dp(10), dp(5))
            })
            return
        }

        val activeSuggestions = when {
            state.hasQuickTranslationSuggestion -> state.suggestions
            state.shouldShowSuggestions && state.suggestions.isNotEmpty() -> state.suggestions
            state.shouldShowSuggestions && state.nextWordSuggestions.isNotEmpty() -> state.nextWordSuggestions
            else -> emptyList()
        }

        if (activeSuggestions.isNotEmpty()) {
            activeSuggestions.forEachIndexed { index, suggestion ->
                val isPrimary = index == 0
                val chip = TextView(context).apply {
                    text = suggestion.converted
                    textSize = 15.5f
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

        val statusMessage = state.quickTranslateStatus
        if (!statusMessage.isNullOrBlank()) {
            val statusChip = TextView(context).apply {
                text = statusMessage
                textSize = 12.5f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(palette.secondaryHintText)
                setPadding(dp(10), dp(5), dp(10), dp(5))
                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(6)
                }
                background = roundedRippleDrawable(palette.suggestionChipBackground, palette.keyRipple, 12f)
                setOnClickListener {
                    emitFeedback(this)
                    listener.onDismissQuickTranslateStatus()
                }
            }
            suggestionRow.addView(statusChip)
            return
        }

        val emojiToggle = TextView(context).apply {
            text = context.getString(R.string.emoji_strip_button)
            textSize = 13f
            setTextColor(palette.functionalKeyText)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(6)
            }
            background = roundedRippleDrawable(palette.suggestionChipBackground, palette.keyRipple, 12f)
            setOnClickListener {
                emitFeedback(this)
                listener.onSwitchLayer(KeyboardLayer.EMOJI)
            }
        }
        suggestionRow.addView(emojiToggle)

        val cycleIndicChip = TextView(context).apply {
            text = context.getString(R.string.indic_cycle_strip_format, state.indicLanguage.displayName)
            textSize = 12.5f
            setTextColor(palette.functionalKeyText)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(6)
            }
            background = roundedRippleDrawable(palette.suggestionChipBackground, palette.keyRipple, 12f)
            setOnClickListener {
                emitFeedback(this)
                listener.onCycleIndicLanguage()
            }
        }
        suggestionRow.addView(cycleIndicChip)

        val quickTranslateChip = TextView(context).apply {
            text = context.getString(R.string.quick_translate_strip_btn)
            textSize = 12.5f
            contentDescription = context.getString(R.string.quick_translate_strip_btn)
            setTextColor(palette.functionalKeyText)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(6)
            }
            background = roundedRippleDrawable(palette.suggestionChipBackground, palette.keyRipple, 12f)
            setOnClickListener {
                emitFeedback(this)
                listener.onQuickTranslate()
            }
        }
        suggestionRow.addView(quickTranslateChip)

        val hintLabel = TextView(context).apply {
            text = if (state.scriptMode == InputScriptMode.HINGLISH_TO_HINDI) {
                context.getString(R.string.strip_hint_indic, state.indicLanguage.displayName)
            } else {
                context.getString(R.string.strip_hint_english)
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

    private fun emitLongPressHaptic(view: View) {
        if (currentState.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }

    private fun tactileKeyDrawable(
        normalColor: Int,
        pressedColor: Int,
        shadowColor: Int
    ): Drawable {
        val radius = dpFloat(8f)
        val shadow = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(shadowColor)
        }
        val topNormal = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(normalColor)
        }
        val normalLayer = LayerDrawable(arrayOf(shadow, topNormal)).apply {
            setLayerInset(1, 0, 0, 0, dp(2))
        }

        val topPressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(pressedColor)
        }
        val pressedLayer = LayerDrawable(arrayOf(shadow, topPressed)).apply {
            setLayerInset(1, 0, dp(1.5f), 0, dp(0.5f))
        }

        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedLayer)
            addState(intArrayOf(), normalLayer)
        }
    }

    private fun previewCardDrawable(palette: KeyboardThemePalette): Drawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpFloat(12f)
            setColor(palette.previewBackground)
            setStroke(dp(1), palette.previewBorder)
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
        dismissPreview()
        super.onDetachedFromWindow()
    }
}
