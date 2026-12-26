package com.hindimate.data.transliteration

import com.hindimate.domain.model.IndicLanguage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicPhoneticTransliteratorTest {

    private val transliterator = IndicPhoneticTransliterator(DevanagariPhoneticConverter())

    @Test
    fun `transliterates Marathi Gujarati Tamil and Bengali lexicon and unseen words`() {
        val marathi = transliterator.generateCandidatesForWord("namaskar", "namaskar", IndicLanguage.MARATHI, true)
        assertTrue(marathi.first().first.contains("नमस्कार"))

        val gujarati = transliterator.generateCandidatesForWord("namaste", "namaste", IndicLanguage.GUJARATI, true)
        assertTrue(gujarati.first().first.any { it in '\u0A80'..'\u0AFF' })

        val tamil = transliterator.generateCandidatesForWord("vanakkam", "vanakkam", IndicLanguage.TAMIL, true)
        assertTrue(tamil.first().first.any { it in '\u0B80'..'\u0BFF' })

        val bengali = transliterator.generateCandidatesForWord("nomoshkar", "nomoshkar", IndicLanguage.BENGALI, true)
        assertTrue(bengali.first().first.any { it in '\u0980'..'\u09FF' })

        // Unseen phonetic word still generates target script rather than English pass-through
        val gujaratiPhonetic = transliterator.generateCandidatesForWord("bharat", "bharat", IndicLanguage.GUJARATI, true)
        assertTrue(gujaratiPhonetic.first().first.any { it in '\u0A80'..'\u0AFF' })
        assertFalse(gujaratiPhonetic.first().first == "bharat")
    }
}
