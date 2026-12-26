package com.hindimate.ime.suggestion

import com.hindimate.domain.model.TransliterationSuggestion

/**
 * Promotes the user's most frequently chosen conversion for a given Roman word
 * to slot #1 while preserving relative order of remaining candidates.
 * Strictly skipped for sensitive/password fields.
 */
object AdaptiveSuggestionRanker {

    fun rerank(
        romanWord: String,
        suggestions: List<TransliterationSuggestion>,
        learnedFrequencies: Map<String, Map<String, Int>>,
        enabled: Boolean,
        isSensitiveField: Boolean
    ): List<TransliterationSuggestion> {
        if (!enabled || isSensitiveField || suggestions.size <= 1) return suggestions
        val key = romanWord.trim().lowercase()
        val counts = learnedFrequencies[key] ?: return suggestions
        if (counts.isEmpty()) return suggestions

        val rankedByUsage = suggestions.sortedWith(
            compareByDescending<TransliterationSuggestion> { counts[it.converted] ?: 0 }
                .thenByDescending { it.confidence ?: 0f }
        )

        val topLearned = rankedByUsage.firstOrNull()?.takeIf { (counts[it.converted] ?: 0) > 0 }
        if (topLearned != null) {
            return rankedByUsage
        }

        // If user previously chose a custom spelling not in candidate list, insert it first cleanly
        val bestStored = counts.maxByOrNull { it.value }?.key ?: return suggestions
        val injected = TransliterationSuggestion(
            original = romanWord,
            converted = bestStored,
            confidence = 0.99f
        )
        return (listOf(injected) + suggestions).distinctBy { it.converted }
    }
}
