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
        assertTrue(emojis.any { it.glyph == "🙏" })
    }
}
