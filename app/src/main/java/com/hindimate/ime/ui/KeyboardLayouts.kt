package com.hindimate.ime.ui

import com.hindimate.ime.KeyboardLayer

sealed interface KeySpec {
    val weight: Float

    data class Character(
        val label: String,
        val value: String = label,
        override val weight: Float = 1f
    ) : KeySpec

    data class Spacer(override val weight: Float = 0.5f) : KeySpec

    data class Shift(override val weight: Float = 1.5f) : KeySpec
    data class Backspace(override val weight: Float = 1.5f) : KeySpec
    data class LayerSwitch(
        val label: String,
        val targetLayer: KeyboardLayer,
        override val weight: Float = 1.35f
    ) : KeySpec

    data class GlobeSwitch(override val weight: Float = 1.1f) : KeySpec
    data class Space(override val weight: Float = 4.2f) : KeySpec
    data class Enter(override val weight: Float = 1.7f) : KeySpec
    data class Emoji(val glyph: String, override val weight: Float = 1f) : KeySpec
}

object KeyboardLayouts {

    val alphaRows: List<List<KeySpec>> = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map { KeySpec.Character(it) },
        buildList {
            add(KeySpec.Spacer(0.5f))
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").forEach { add(KeySpec.Character(it)) }
            add(KeySpec.Spacer(0.5f))
        },
        buildList {
            add(KeySpec.Shift(1.5f))
            listOf("z", "x", "c", "v", "b", "n", "m").forEach { add(KeySpec.Character(it)) }
            add(KeySpec.Backspace(1.5f))
        },
        listOf(
            KeySpec.LayerSwitch("?123", KeyboardLayer.SYMBOLS_PRIMARY, weight = 1.4f),
            KeySpec.Character(",", weight = 1.0f),
            KeySpec.GlobeSwitch(weight = 1.1f),
            KeySpec.Space(weight = 4.0f),
            KeySpec.Character(".", weight = 1.0f),
            KeySpec.Enter(weight = 1.5f)
        )
    )

    val symbolsPrimaryRows: List<List<KeySpec>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec.Character(it) },
        listOf("@", "#", "₹", "_", "&", "-", "+", "(", ")", "/").map { KeySpec.Character(it) },
        buildList {
            add(KeySpec.LayerSwitch("=\\<", KeyboardLayer.SYMBOLS_SECONDARY, weight = 1.5f))
            listOf("*", "\"", "'", ":", ";", "!", "?").forEach { add(KeySpec.Character(it)) }
            add(KeySpec.Backspace(1.5f))
        },
        listOf(
            KeySpec.LayerSwitch("ABC", KeyboardLayer.ALPHA, weight = 1.5f),
            KeySpec.Character(",", weight = 1.0f),
            KeySpec.Space(weight = 5.0f),
            KeySpec.Character(".", weight = 1.0f),
            KeySpec.Enter(weight = 1.5f)
        )
    )

    val symbolsSecondaryRows: List<List<KeySpec>> = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ").map { KeySpec.Character(it) },
        listOf("£", "€", "$", "¢", "^", "°", "=", "{", "}", "\\").map { KeySpec.Character(it) },
        buildList {
            add(KeySpec.LayerSwitch("?123", KeyboardLayer.SYMBOLS_PRIMARY, weight = 1.5f))
            listOf("%", "©", "®", "™", "✓", "[", "]").forEach { add(KeySpec.Character(it)) }
            add(KeySpec.Backspace(1.5f))
        },
        listOf(
            KeySpec.LayerSwitch("ABC", KeyboardLayer.ALPHA, weight = 1.5f),
            KeySpec.Character("<", weight = 1.0f),
            KeySpec.Space(weight = 5.0f),
            KeySpec.Character(">", weight = 1.0f),
            KeySpec.Enter(weight = 1.5f)
        )
    )

    val emojiRows: List<List<KeySpec>> = listOf(
        listOf("🙏", "😊", "😂", "❤️", "👍", "🎉", "🔥", "👌").map { KeySpec.Emoji(it) },
        listOf("🥳", "😎", "😢", "🤔", "✨", "💯", "🙌", "☕").map { KeySpec.Emoji(it) },
        listOf("😍", "😅", "🤝", "🎂", "🌟", "🇮🇳", "👏", "💬").map { KeySpec.Emoji(it) },
        listOf(
            KeySpec.LayerSwitch("ABC", KeyboardLayer.ALPHA, weight = 1.8f),
            KeySpec.Space(weight = 4.9f),
            KeySpec.Backspace(1.6f),
            KeySpec.Enter(weight = 1.7f)
        )
    )
}
