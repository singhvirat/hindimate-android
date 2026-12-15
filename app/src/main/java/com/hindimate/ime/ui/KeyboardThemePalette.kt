package com.hindimate.ime.ui

import android.graphics.Color

data class KeyboardThemePalette(
    val background: Int,
    val stripBackground: Int,
    val keyBackground: Int,
    val keyRipple: Int,
    val keyText: Int,
    val functionalKeyBackground: Int,
    val functionalKeyText: Int,
    val primaryAccentBackground: Int,
    val primaryAccentText: Int,
    val suggestionChipBackground: Int,
    val suggestionPrimaryBackground: Int,
    val suggestionPrimaryBorder: Int,
    val suggestionText: Int,
    val secondaryHintText: Int
) {
    companion object {
        val Light = KeyboardThemePalette(
            background = Color.parseColor("#EAEEF6"),
            stripBackground = Color.parseColor("#F5F7FC"),
            keyBackground = Color.parseColor("#FFFFFF"),
            keyRipple = Color.parseColor("#22283593"),
            keyText = Color.parseColor("#151821"),
            functionalKeyBackground = Color.parseColor("#D8E0F0"),
            functionalKeyText = Color.parseColor("#22283B"),
            primaryAccentBackground = Color.parseColor("#283593"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            suggestionChipBackground = Color.parseColor("#FFFFFF"),
            suggestionPrimaryBackground = Color.parseColor("#FFF2EA"),
            suggestionPrimaryBorder = Color.parseColor("#E65100"),
            suggestionText = Color.parseColor("#151821"),
            secondaryHintText = Color.parseColor("#5B6378")
        )

        val Dark = KeyboardThemePalette(
            background = Color.parseColor("#12151C"),
            stripBackground = Color.parseColor("#191C24"),
            keyBackground = Color.parseColor("#262B38"),
            keyRipple = Color.parseColor("#33B5C1FF"),
            keyText = Color.parseColor("#EEF0F8"),
            functionalKeyBackground = Color.parseColor("#1D212C"),
            functionalKeyText = Color.parseColor("#D0D6E6"),
            primaryAccentBackground = Color.parseColor("#4C5FD5"),
            primaryAccentText = Color.parseColor("#FFFFFF"),
            suggestionChipBackground = Color.parseColor("#262B38"),
            suggestionPrimaryBackground = Color.parseColor("#3B2418"),
            suggestionPrimaryBorder = Color.parseColor("#FF8F52"),
            suggestionText = Color.parseColor("#EEF0F8"),
            secondaryHintText = Color.parseColor("#9AA3B8")
        )
    }
}
