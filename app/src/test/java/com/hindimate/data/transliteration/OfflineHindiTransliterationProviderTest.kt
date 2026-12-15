package com.hindimate.data.transliteration

import com.hindimate.core.common.AppDispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.InputStream

class OfflineHindiTransliterationProviderTest {

    private val testDispatchers = object : AppDispatchers {
        override val main: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
    }

    private val fileDataSource = object : LexiconDataSource {
        private fun resolveAsset(relative: String): File {
            val direct = File("src/main/assets/transliteration/$relative")
            if (direct.exists()) return direct
            val fromRoot = File("app/src/main/assets/transliteration/$relative")
            if (fromRoot.exists()) return fromRoot
            error("Asset file not found: $relative from ${File(".").absolutePath}")
        }

        override fun openHinglishLexicon(): InputStream =
            resolveAsset("hinglish_lexicon.tsv").inputStream()

        override fun openEnglishCommonWords(): InputStream =
            resolveAsset("english_common.txt").inputStream()
    }

    private val provider = OfflineHindiTransliterationProvider(
        lexiconDataSource = fileDataSource,
        dispatchers = testDispatchers
    )

    @Test
    fun `benchmark Hinglish phrases convert accurately`() = runTest {
        val cases = listOf(
            "namaste" to "नमस्ते",
            "kaise ho" to "कैसे हो",
            "aap kaise ho" to "आप कैसे हो",
            "mujhe ghar jana hai" to "मुझे घर जाना है",
            "kal milte hain" to "कल मिलते हैं",
            "kya kar rahe ho" to "क्या कर रहे हो",
            "main office mein hoon" to "मैं ऑफिस में हूँ",
            "dhanyawad" to "धन्यवाद",
            "shubh ratri" to "शुभ रात्रि"
        )

        for ((input, expected) in cases) {
            val suggestions = provider.getSuggestions(input)
            assertTrue("Expected suggestions for '$input'", suggestions.isNotEmpty())
            assertEquals("Mismatch for '$input'", expected, suggestions.first().converted)
        }
    }

    @Test
    fun `mixed Hindi English sentence preserves English clause`() = runTest {
        val input = "Main office ja raha hoon, please call me later."
        val suggestions = provider.getSuggestions(input)

        assertTrue(suggestions.isNotEmpty())
        assertEquals(
            "मैं ऑफिस जा रहा हूँ, please call me later.",
            suggestions.first().converted
        )
    }

    @Test
    fun `pure English sentence is not forced into Devanagari`() = runTest {
        val input = "Please call me tomorrow morning."
        val suggestions = provider.getSuggestions(input)

        assertTrue(suggestions.isNotEmpty())
        assertEquals(input, suggestions.first().converted)

        assertEquals("main road", provider.getSuggestions("main road").first().converted)
    }

    @Test
    fun `punctuation and numbers are preserved`() = runTest {
        assertEquals("नमस्ते!", provider.getSuggestions("namaste!").first().converted)
        assertEquals("कल ऑफिस आओगे?", provider.getSuggestions("kal office aaoge?").first().converted)
        assertEquals("7 बजे मिलते हैं", provider.getSuggestions("7 baje milte hain").first().converted)
        assertEquals("2026 में", provider.getSuggestions("2026 mein").first().converted)
    }

    @Test
    fun `fuzzy spelling correction suggests intended Hindi word`() = runTest {
        val nmaste = provider.getSuggestions("nmaste").map { it.converted }
        assertTrue("Expected नमस्ते in $nmaste", "नमस्ते" in nmaste)

        val dhnyawad = provider.getSuggestions("dhnyawad").map { it.converted }
        assertTrue("Expected धन्यवाद in $dhnyawad", "धन्यवाद" in dhnyawad)
    }

    @Test
    fun `context disambiguates ambiguous words`() = runTest {
        val honorificHai = provider.getSuggestions(input = "hai", context = "aap kaise").first().converted
        assertEquals("हैं", honorificHai)

        val locativeMain = provider.getSuggestions(input = "main", context = "ghar").first().converted
        assertEquals("में", locativeMain)
    }

    @Test
    fun `empty and protected tokens behave safely`() = runTest {
        assertTrue(provider.getSuggestions("   ").isEmpty())
        assertEquals("https://hindimate.app", provider.getSuggestions("https://hindimate.app").first().converted)
        assertEquals("@virat", provider.getSuggestions("@virat").first().converted)
        assertEquals("नमस्ते", provider.getSuggestions("नमस्ते").first().converted)
    }
}
