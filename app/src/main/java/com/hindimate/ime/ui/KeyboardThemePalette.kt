package com.hindimate.ime.ui

import androidx.core.graphics.toColorInt

data class KeyboardThemePalette(
    val background: Int,
    val stripBackground: Int,
    val keyBackground: Int,
    val keyPressedBackground: Int,
    val keyShadow: Int,
    val keyRipple: Int,
    val keyText: Int,
    val keyHintText: Int,
    val functionalKeyBackground: Int,
    val functionalKeyPressedBackground: Int,
    val functionalKeyText: Int,
    val primaryAccentBackground: Int,
    val primaryAccentPressedBackground: Int,
    val primaryAccentText: Int,
    val previewBackground: Int,
    val previewBorder: Int,
    val previewText: Int,
    val suggestionChipBackground: Int,
    val suggestionPrimaryBackground: Int,
    val suggestionPrimaryBorder: Int,
    val suggestionText: Int,
    val secondaryHintText: Int
) {
    companion object {
        val Light = KeyboardThemePalette(
            background = "#ECEFF7".toColorInt(),
            stripBackground = "#FFFFFF".toColorInt(),
            keyBackground = "#FFFFFF".toColorInt(),
            keyPressedBackground = "#DFE5F7".toColorInt(),
            keyShadow = "#C2CAE0".toColorInt(),
            keyRipple = "#242B4EFF".toColorInt(),
            keyText = "#0E1328".toColorInt(),
            keyHintText = "#667085".toColorInt(),
            functionalKeyBackground = "#D9E0F2".toColorInt(),
            functionalKeyPressedBackground = "#C4CFE9".toColorInt(),
            functionalKeyText = "#141C4C".toColorInt(),
            primaryAccentBackground = "#2B4EFF".toColorInt(),
            primaryAccentPressedBackground = "#1A35CC".toColorInt(),
            primaryAccentText = "#FFFFFF".toColorInt(),
            previewBackground = "#10163E".toColorInt(),
            previewBorder = "#2B4EFF".toColorInt(),
            previewText = "#FFFFFF".toColorInt(),
            suggestionChipBackground = "#FFFFFF".toColorInt(),
            suggestionPrimaryBackground = "#EEF1FF".toColorInt(),
            suggestionPrimaryBorder = "#2B4EFF".toColorInt(),
            suggestionText = "#0E1328".toColorInt(),
            secondaryHintText = "#667085".toColorInt()
        )

        val Dark = KeyboardThemePalette(
            background = "#0B0E1A".toColorInt(),
            stripBackground = "#12172A".toColorInt(),
            keyBackground = "#1E2540".toColorInt(),
            keyPressedBackground = "#2E3861".toColorInt(),
            keyShadow = "#060812".toColorInt(),
            keyRipple = "#386E86FF".toColorInt(),
            keyText = "#F1F4FB".toColorInt(),
            keyHintText = "#8D99BC".toColorInt(),
            functionalKeyBackground = "#151B30".toColorInt(),
            functionalKeyPressedBackground = "#252F54".toColorInt(),
            functionalKeyText = "#D2DAF2".toColorInt(),
            primaryAccentBackground = "#2B4EFF".toColorInt(),
            primaryAccentPressedBackground = "#1F3AD6".toColorInt(),
            primaryAccentText = "#FFFFFF".toColorInt(),
            previewBackground = "#2B4EFF".toColorInt(),
            previewBorder = "#6E86FF".toColorInt(),
            previewText = "#FFFFFF".toColorInt(),
            suggestionChipBackground = "#1E2540".toColorInt(),
            suggestionPrimaryBackground = "#1B276B".toColorInt(),
            suggestionPrimaryBorder = "#6E86FF".toColorInt(),
            suggestionText = "#F1F4FB".toColorInt(),
            secondaryHintText = "#9BA6C4".toColorInt()
        )
    }
}
