package com.hindimate.ime.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutsTest {

    @Test
    fun `all keyboard layers have four rows and expected essential keys`() {
        assertEquals(4, KeyboardLayouts.alphaRows.size)
        assertEquals(4, KeyboardLayouts.symbolsPrimaryRows.size)
        assertEquals(4, KeyboardLayouts.symbolsSecondaryRows.size)
        assertEquals(4, KeyboardLayouts.emojiRows.size)

        val alphaChars = KeyboardLayouts.alphaRows.flatten()
            .filterIsInstance<KeySpec.Character>()
            .map { it.value }
        assertTrue(alphaChars.containsAll(listOf("q", "a", "z", "m", ".", ",")))

        val symbolChars = KeyboardLayouts.symbolsPrimaryRows.flatten()
            .filterIsInstance<KeySpec.Character>()
            .map { it.value }
        assertTrue("Expected Indian Rupee symbol ₹", "₹" in symbolChars)
        assertTrue(symbolChars.containsAll(listOf("1", "0", "@", "?")))

        val emojis = KeyboardLayouts.emojiRows.flatten().filterIsInstance<KeySpec.Emoji>()
        assertTrue(emojis.any { it.glyph == "😊" })
        val greetingEmojis = KeyboardLayouts.emojiRowsFor(EmojiCategory.GREETINGS)
            .flatten()
            .filterIsInstance<KeySpec.Emoji>()
        assertTrue(greetingEmojis.any { it.glyph == "🙏" })

        val withNumbers = KeyboardLayouts.alphaRowsWithOptionalNumbers(true)
        assertEquals(5, withNumbers.size)
        val firstRowDigits = withNumbers.first().filterIsInstance<KeySpec.Character>().map { it.value }
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), firstRowDigits)

        val topAlphaHints = KeyboardLayouts.alphaRows.first()
            .filterIsInstance<KeySpec.Character>()
            .mapNotNull { it.longPressHint }
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), topAlphaHints)

        assertTrue(EmojiCategory.entries.size >= 4)
        EmojiCategory.entries.forEach { category ->
            val rows = KeyboardLayouts.emojiRowsFor(category)
            assertEquals(4, rows.size)
            assertTrue(rows.flatten().filterIsInstance<KeySpec.Emoji>().isNotEmpty())
        }
    }
}
