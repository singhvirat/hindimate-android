package com.hindimate.ime.suggestion

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Coordinates asynchronous, debounced, and cancellable transliteration lookups
 * for the keyboard suggestion strip so keystrokes never block the main thread.
 */
class SuggestionCoordinator(
    private val scope: CoroutineScope,
    private val dispatchers: AppDispatchers,
    private val getSuggestionsUseCase: GetTransliterationSuggestionsUseCase,
    private val debounceMs: Long = DEFAULT_DEBOUNCE_MS
) {
    private var activeJob: Job? = null

    fun requestSuggestions(
        word: String,
        context: String?,
        isSensitiveField: Boolean,
        targetLanguage: IndicLanguage = IndicLanguage.HINDI,
        learnedFrequencies: Map<String, Map<String, Int>> = emptyMap(),
        adaptiveLearningEnabled: Boolean = true,
        onResult: (word: String, suggestions: List<TransliterationSuggestion>) -> Unit
    ) {
        activeJob?.cancel()

        if (isSensitiveField || word.isBlank()) {
            onResult(word, emptyList())
            return
        }

        activeJob = scope.launch(dispatchers.main) {
            if (debounceMs > 0) {
                delay(debounceMs)
            }
            when (
                val result = getSuggestionsUseCase(
                    input = word,
                    context = context,
                    maxSuggestions = MAX_KEYBOARD_SUGGESTIONS,
                    targetLanguage = targetLanguage
                )
            ) {
                is AppResult.Success -> {
                    val ranked = AdaptiveSuggestionRanker.rerank(
                        romanWord = word,
                        suggestions = result.data,
                        learnedFrequencies = learnedFrequencies,
                        enabled = adaptiveLearningEnabled,
                        isSensitiveField = isSensitiveField
                    )
                    onResult(word, ranked)
                }
                is AppResult.Error -> onResult(word, emptyList())
            }
        }
    }

    fun cancelPending() {
        activeJob?.cancel()
        activeJob = null
    }

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 8L
        const val MAX_KEYBOARD_SUGGESTIONS = 5
    }
}
