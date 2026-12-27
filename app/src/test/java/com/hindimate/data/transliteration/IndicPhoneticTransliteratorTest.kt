package com.hindimate.data.transliteration

import com.hindimate.domain.model.IndicLanguage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicPhoneticTransliteratorTest {

    private val transliterator = IndicPhoneticTransliterator(DevanagariPhoneticConverter())

    @Test
    fun `transliterates Marathi Gujarati Tamil Telugu and Bengali lexicon and unseen words`() {
        val marathi = transliterator.generateCandidatesForWord("namaskar", "namaskar", IndicLanguage.MARATHI, true)
        assertTrue(marathi.first().first.contains("नमस्कार"))

        val gujarati = transliterator.generateCandidatesForWord("namaste", "namaste", IndicLanguage.GUJARATI, true)
        assertTrue(gujarati.first().first.any { it in '\u0A80'..'\u0AFF' })

        val tamil = transliterator.generateCandidatesForWord("vanakkam", "vanakkam", IndicLanguage.TAMIL, true)
        assertTrue(tamil.first().first.any { it in '\u0B80'..'\u0BFF' })

        val telugu = transliterator.generateCandidatesForWord("namaskaram", "namaskaram", IndicLanguage.TELUGU, true)
        assertTrue(telugu.first().first.any { it in '\u0C00'..'\u0C7F' })

        val bengali = transliterator.generateCandidatesForWord("nomoshkar", "nomoshkar", IndicLanguage.BENGALI, true)
        assertTrue(bengali.first().first.any { it in '\u0980'..'\u09FF' })

        // Unseen phonetic words still generate target scripts rather than English pass-through
        val gujaratiPhonetic = transliterator.generateCandidatesForWord("bharat", "bharat", IndicLanguage.GUJARATI, true)
        assertTrue(gujaratiPhonetic.first().first.any { it in '\u0A80'..'\u0AFF' })
        assertFalse(gujaratiPhonetic.first().first == "bharat")

        val teluguPhonetic = transliterator.generateCandidatesForWord("bharat", "bharat", IndicLanguage.TELUGU, true)
        assertTrue(teluguPhonetic.first().first.any { it in '\u0C00'..'\u0C7F' })
        assertFalse(teluguPhonetic.first().first == "bharat")
    }
}
