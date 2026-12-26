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
            background = Color.parseColor("#E6EBF5"),
            stripBackground = Color.parseColor("#F4F6FB"),
            keyBackground = Color.parseColor("#FFFFFF"),
            keyPressedBackground = Color.parseColor("#DCE3F4"),
            keyShadow = Color.parseColor("#B9C3D8"),
            keyRipple = Color.parseColor("#24283593"),
            keyText = Color.parseColor("#141824"),
            keyHintText = Color.parseColor("#6A738A"),
            functionalKeyBackground = Color.parseColor("#D2DCF0"),
            functionalKeyPressedBackground = Color.parseColor("#BAC8E4"),
            functionalKeyText = Color.parseColor("#1E2538"),
            primaryAccentBackground = Color.parseColor("#283593"),
            primaryAccentPressedBackground = Color.parseColor("#1A237E"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            previewBackground = Color.parseColor("#FFFFFF"),
            previewBorder = Color.parseColor("#B9C3D8"),
            previewText = Color.parseColor("#141824"),
            suggestionChipBackground = Color.parseColor("#FFFFFF"),
            suggestionPrimaryBackground = Color.parseColor("#FFF2EA"),
            suggestionPrimaryBorder = Color.parseColor("#E65100"),
            suggestionText = Color.parseColor("#141824"),
            secondaryHintText = Color.parseColor("#555E73")
        )

        val Dark = KeyboardThemePalette(
            background = Color.parseColor("#11141B"),
            stripBackground = Color.parseColor("#191D26"),
            keyBackground = Color.parseColor("#282E3D"),
            keyPressedBackground = Color.parseColor("#3B4459"),
            keyShadow = Color.parseColor("#090B10"),
            keyRipple = Color.parseColor("#38B5C1FF"),
            keyText = Color.parseColor("#F0F2FA"),
            keyHintText = Color.parseColor("#8D97B0"),
            functionalKeyBackground = Color.parseColor("#1D222E"),
            functionalKeyPressedBackground = Color.parseColor("#2D3446"),
            functionalKeyText = Color.parseColor("#D3D9E9"),
            primaryAccentBackground = Color.parseColor("#4C5FD5"),
            primaryAccentPressedBackground = Color.parseColor("#3849B8"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            previewBackground = Color.parseColor("#353C4F"),
            previewBorder = Color.parseColor("#4C556E"),
            previewText = Color.parseColor("#FFFFFF"),
            suggestionChipBackground = Color.parseColor("#282E3D"),
            suggestionPrimaryBackground = Color.parseColor("#3B2418"),
            suggestionPrimaryBorder = Color.parseColor("#FF8F52"),
            suggestionText = Color.parseColor("#F0F2FA"),
            secondaryHintText = Color.parseColor("#98A2B8")
        )
    }
}
