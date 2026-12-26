package com.hindimate.ime.ui

import android.graphics.Color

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
            background = Color.parseColor("#ECEFF7"),
            stripBackground = Color.parseColor("#FFFFFF"),
            keyBackground = Color.parseColor("#FFFFFF"),
            keyPressedBackground = Color.parseColor("#DFE5F7"),
            keyShadow = Color.parseColor("#C2CAE0"),
            keyRipple = Color.parseColor("#242B4EFF"),
            keyText = Color.parseColor("#0E1328"),
            keyHintText = Color.parseColor("#667085"),
            functionalKeyBackground = Color.parseColor("#D9E0F2"),
            functionalKeyPressedBackground = Color.parseColor("#C4CFE9"),
            functionalKeyText = Color.parseColor("#141C4C"),
            primaryAccentBackground = Color.parseColor("#2B4EFF"),
            primaryAccentPressedBackground = Color.parseColor("#1A35CC"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            previewBackground = Color.parseColor("#10163E"),
            previewBorder = Color.parseColor("#2B4EFF"),
            previewText = Color.parseColor("#FFFFFF"),
            suggestionChipBackground = Color.parseColor("#FFFFFF"),
            suggestionPrimaryBackground = Color.parseColor("#EEF1FF"),
            suggestionPrimaryBorder = Color.parseColor("#2B4EFF"),
            suggestionText = Color.parseColor("#0E1328"),
            secondaryHintText = Color.parseColor("#667085")
        )

        val Dark = KeyboardThemePalette(
            background = Color.parseColor("#0B0E1A"),
            stripBackground = Color.parseColor("#12172A"),
            keyBackground = Color.parseColor("#1E2540"),
            keyPressedBackground = Color.parseColor("#2E3861"),
            keyShadow = Color.parseColor("#060812"),
            keyRipple = Color.parseColor("#386E86FF"),
            keyText = Color.parseColor("#F1F4FB"),
            keyHintText = Color.parseColor("#8D99BC"),
            functionalKeyBackground = Color.parseColor("#151B30"),
            functionalKeyPressedBackground = Color.parseColor("#252F54"),
            functionalKeyText = Color.parseColor("#D2DAF2"),
            primaryAccentBackground = Color.parseColor("#2B4EFF"),
            primaryAccentPressedBackground = Color.parseColor("#1F3AD6"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            previewBackground = Color.parseColor("#2B4EFF"),
            previewBorder = Color.parseColor("#6E86FF"),
            previewText = Color.parseColor("#FFFFFF"),
            suggestionChipBackground = Color.parseColor("#1E2540"),
            suggestionPrimaryBackground = Color.parseColor("#1B276B"),
            suggestionPrimaryBorder = Color.parseColor("#6E86FF"),
            suggestionText = Color.parseColor("#F1F4FB"),
            secondaryHintText = Color.parseColor("#9BA6C4")
        )
    }
}
