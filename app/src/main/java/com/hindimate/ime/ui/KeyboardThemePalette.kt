package com.hindimate.ime.ui

import androidx.core.graphics.toColorInt
import com.hindimate.core.preferences.KeyboardThemeStyle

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

        val MidnightNavy = KeyboardThemePalette(
            background = "#0C1233".toColorInt(),
            stripBackground = "#111945".toColorInt(),
            keyBackground = "#19245E".toColorInt(),
            keyPressedBackground = "#26368A".toColorInt(),
            keyShadow = "#060A1E".toColorInt(),
            keyRipple = "#406E86FF".toColorInt(),
            keyText = "#FFFFFF".toColorInt(),
            keyHintText = "#9AAAE6".toColorInt(),
            functionalKeyBackground = "#131C4A".toColorInt(),
            functionalKeyPressedBackground = "#1F2D75".toColorInt(),
            functionalKeyText = "#D6DFFF".toColorInt(),
            primaryAccentBackground = "#2B4EFF".toColorInt(),
            primaryAccentPressedBackground = "#1E3AD4".toColorInt(),
            primaryAccentText = "#FFFFFF".toColorInt(),
            previewBackground = "#2B4EFF".toColorInt(),
            previewBorder = "#8CA2FF".toColorInt(),
            previewText = "#FFFFFF".toColorInt(),
            suggestionChipBackground = "#19245E".toColorInt(),
            suggestionPrimaryBackground = "#213385".toColorInt(),
            suggestionPrimaryBorder = "#738CFF".toColorInt(),
            suggestionText = "#FFFFFF".toColorInt(),
            secondaryHintText = "#A6B5EC".toColorInt()
        )

        val AmoledDark = KeyboardThemePalette(
            background = "#000000".toColorInt(),
            stripBackground = "#050507".toColorInt(),
            keyBackground = "#12131A".toColorInt(),
            keyPressedBackground = "#222536".toColorInt(),
            keyShadow = "#000000".toColorInt(),
            keyRipple = "#402B4EFF".toColorInt(),
            keyText = "#F5F7FF".toColorInt(),
            keyHintText = "#7C859E".toColorInt(),
            functionalKeyBackground = "#0B0C11".toColorInt(),
            functionalKeyPressedBackground = "#181B28".toColorInt(),
            functionalKeyText = "#C8D1EB".toColorInt(),
            primaryAccentBackground = "#2B4EFF".toColorInt(),
            primaryAccentPressedBackground = "#1D38CC".toColorInt(),
            primaryAccentText = "#FFFFFF".toColorInt(),
            previewBackground = "#2B4EFF".toColorInt(),
            previewBorder = "#6E86FF".toColorInt(),
            previewText = "#FFFFFF".toColorInt(),
            suggestionChipBackground = "#12131A".toColorInt(),
            suggestionPrimaryBackground = "#111B4D".toColorInt(),
            suggestionPrimaryBorder = "#2B4EFF".toColorInt(),
            suggestionText = "#F5F7FF".toColorInt(),
            secondaryHintText = "#8B94AD".toColorInt()
        )

        fun resolve(style: KeyboardThemeStyle, isSystemOrAppDark: Boolean): KeyboardThemePalette {
            return when (style) {
                KeyboardThemeStyle.MATCH_APP -> if (isSystemOrAppDark) Dark else Light
                KeyboardThemeStyle.LIGHT -> Light
                KeyboardThemeStyle.DARK -> Dark
                KeyboardThemeStyle.MIDNIGHT_NAVY -> MidnightNavy
                KeyboardThemeStyle.AMOLED_DARK -> AmoledDark
            }
        }
    }
}
