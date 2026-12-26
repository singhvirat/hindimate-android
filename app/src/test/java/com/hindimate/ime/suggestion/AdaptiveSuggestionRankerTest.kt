package com.hindimate.ime.suggestion

import com.hindimate.domain.model.TransliterationSuggestion
import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveSuggestionRankerTest {

    private val candidates = listOf(
        TransliterationSuggestion(original = "mein", converted = "में", confidence = 0.92f),
        TransliterationSuggestion(original = "mein", converted = "मैं", confidence = 0.85f),
        TransliterationSuggestion(original = "mein", converted = "मीन", confidence = 0.70f)
    )

    @Test
    fun `promotes most frequently tapped candidate to slot 1`() {
        val learned = mapOf(
            "mein" to mapOf("मैं" to 5, "में" to 1)
        )
        val ranked = AdaptiveSuggestionRanker.rerank(
            romanWord = "mein",
            suggestions = candidates,
            learnedFrequencies = learned,
            enabled = true,
            isSensitiveField = false
        )
        assertEquals(listOf("मैं", "में", "मीन"), ranked.map { it.converted })
    }

    @Test
    fun `never reranks in sensitive password fields or when disabled`() {
        val learned = mapOf(
            "mein" to mapOf("मैं" to 10)
        )
        val sensitiveRanked = AdaptiveSuggestionRanker.rerank(
            romanWord = "mein",
            suggestions = candidates,
            learnedFrequencies = learned,
            enabled = true,
            isSensitiveField = true
        )
        assertEquals(candidates, sensitiveRanked)

        val disabledRanked = AdaptiveSuggestionRanker.rerank(
            romanWord = "mein",
            suggestions = candidates,
            learnedFrequencies = learned,
            enabled = false,
            isSensitiveField = false
        )
        assertEquals(candidates, disabledRanked)
    }

    @Test
    fun `injects stored spelling when absent from current candidate list`() {
        val learned = mapOf(
            "mein" to mapOf("मैंजी" to 4)
        )
        val ranked = AdaptiveSuggestionRanker.rerank(
            romanWord = "mein",
            suggestions = candidates,
            learnedFrequencies = learned,
            enabled = true,
            isSensitiveField = false
        )
        assertEquals("मैंजी", ranked.first().converted)
    }
}
