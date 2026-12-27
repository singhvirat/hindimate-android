package com.hindimate.ime.suggestion

import com.hindimate.domain.model.IndicLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NextWordPredictorTest {

    @Test
    fun `predicts contextual Hindi next words after committed word`() {
        val predictions = NextWordPredictor.predict("कैसे", IndicLanguage.HINDI)
        assertTrue(predictions.isNotEmpty())
        assertEquals("हो", predictions.first().converted)
        assertTrue(predictions.all { it.original.isEmpty() })
    }

    @Test
    fun `strips trailing punctuation before matching transitions`() {
        val predictions = NextWordPredictor.predict("कैसे।", IndicLanguage.HINDI)
        assertEquals("हो", predictions.first().converted)
    }

    @Test
    fun `predicts next words for Phase 2 Indic languages`() {
        assertEquals("आहेस", NextWordPredictor.predict("कसा", IndicLanguage.MARATHI).first().converted)
        assertEquals("છો", NextWordPredictor.predict("કેમ", IndicLanguage.GUJARATI).first().converted)
        assertEquals("আছো", NextWordPredictor.predict("কেমন", IndicLanguage.BENGALI).first().converted)
        assertEquals("இருக்கீங்க", NextWordPredictor.predict("எப்படி", IndicLanguage.TAMIL).first().converted)
        assertEquals("ఉన్నారు", NextWordPredictor.predict("ఎలా", IndicLanguage.TELUGU).first().converted)
    }

    @Test
    fun `returns empty predictions in sensitive fields`() {
        val predictions = NextWordPredictor.predict(
            lastCommittedToken = "कैसे",
            language = IndicLanguage.HINDI,
            isSensitiveField = true
        )
        assertTrue(predictions.isEmpty())
    }
}
