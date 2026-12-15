package com.hindimate.data.transliteration

import org.junit.Assert.assertTrue
import org.junit.Test

class DevanagariPhoneticConverterTest {

    private val converter = DevanagariPhoneticConverter()

    @Test
    fun `empty or symbol-only input returns empty list`() {
        assertTrue(converter.transliterateWord("").isEmpty())
        assertTrue(converter.transliterateWord("123!").isEmpty())
    }

    @Test
    fun `converts standard words phonetically without lexicon`() {
        val namaste = converter.transliterateWord("namaste").map { it.first }
        assertTrue("Expected नमस्ते in $namaste", "नमस्ते" in namaste)

        val bharat = converter.transliterateWord("bharat").map { it.first }
        assertTrue("Expected भारत in $bharat", "भारत" in bharat)

        val prakash = converter.transliterateWord("prakash").map { it.first }
        assertTrue("Expected प्रकाश in $prakash", "प्रकाश" in prakash)

        val sangeet = converter.transliterateWord("sangeet").map { it.first }
        assertTrue("Expected संगीत in $sangeet", "संगीत" in sangeet)

        val swagat = converter.transliterateWord("swagat").map { it.first }
        assertTrue("Expected स्वागत in $swagat", "स्वागत" in swagat)
    }

    @Test
    fun `returns multiple distinct candidates ordered by descending score`() {
        val results = converter.transliterateWord("kisan", maxCandidates = 4)
        assertTrue(results.isNotEmpty())
        assertTrue("Expected किसान in ${results.map { it.first }}", results.any { it.first == "किसान" })
        for (i in 0 until results.size - 1) {
            assertTrue(results[i].second >= results[i + 1].second)
        }
    }
}
