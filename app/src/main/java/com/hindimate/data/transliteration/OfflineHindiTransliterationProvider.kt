package com.hindimate.data.transliteration

import com.hindimate.core.common.AppDispatchers
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationProvider
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline, low-latency Hinglish-to-Hindi transliteration engine combining:
 * 1. Frequency-ranked Hinglish lexicon + loanword table
 * 2. Fuzzy spelling correction & prefix completion
 * 3. Pure-Kotlin phonetic beam-search converter for arbitrary unseen words
 * 4. Mixed-language clause analyzer so English words aren't forced into Hindi
 */
@Singleton
class OfflineHindiTransliterationProvider @Inject constructor(
    lexiconDataSource: LexiconDataSource,
    private val dispatchers: AppDispatchers
) : TransliterationProvider {

    private val lexicon = HinglishLexicon(lexiconDataSource)
    private val phoneticConverter = DevanagariPhoneticConverter()
    private val indicTransliterator = IndicPhoneticTransliterator(phoneticConverter)
    private val analyzer = MixedLanguageContextAnalyzer(lexicon)
    private val cache = SynchronizedLruCache<String, List<TransliterationSuggestion>>(CACHE_SIZE)

    override suspend fun getSuggestions(
        input: String,
        context: String?
    ): List<TransliterationSuggestion> = getSuggestions(
        input = input,
        targetLanguage = IndicLanguage.HINDI,
        context = context
    )

    override suspend fun getSuggestions(
        input: String,
        targetLanguage: IndicLanguage,
        context: String?
    ): List<TransliterationSuggestion> = withContext(dispatchers.default) {
        if (input.isBlank()) return@withContext emptyList()

        val cacheKey = "${targetLanguage.code}|${context.orEmpty()}|$input"
        cache.get(cacheKey)?.let { return@withContext it }

        val segments = analyzer.tokenize(input)
        val shouldTransliterate = analyzer.shouldTransliterateWords(segments, context)
        val wordIndices = segments.indices.filter { segments[it] is TextSegment.Word }

        val suggestions = if (wordIndices.size <= 1) {
            buildSingleWordSuggestions(input, segments, shouldTransliterate, context, targetLanguage)
        } else {
            buildSentenceSuggestions(input, segments, shouldTransliterate, context, targetLanguage)
        }

        if (input.length <= MAX_CACHEABLE_LENGTH) {
            cache.put(cacheKey, suggestions)
        }
        suggestions
    }

    private fun buildSingleWordSuggestions(
        originalInput: String,
        segments: List<TextSegment>,
        shouldTransliterate: List<Boolean>,
        context: String?,
        targetLanguage: IndicLanguage
    ): List<TransliterationSuggestion> {
        val wordIdx = segments.indexOfFirst { it is TextSegment.Word }
        if (wordIdx == -1) {
            return listOf(
                TransliterationSuggestion(
                    original = originalInput,
                    converted = originalInput,
                    confidence = 1.0f
                )
            )
        }

        val wordSeg = segments[wordIdx] as TextSegment.Word
        val previousWords = context
            ?.lowercase()
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            .orEmpty()

        val prefix = segments.subList(0, wordIdx).joinToString("") { segmentRaw(it) }
        val suffix = segments.subList(wordIdx + 1, segments.size).joinToString("") { segmentRaw(it) }

        val rawCandidates = if (targetLanguage == IndicLanguage.HINDI) {
            generateCandidatesForWord(
                wordLower = wordSeg.core.lowercase(),
                rawWord = wordSeg.core,
                transliterateFirst = shouldTransliterate[wordIdx],
                previousWordsLower = previousWords
            )
        } else {
            indicTransliterator.generateCandidatesForWord(
                wordLower = wordSeg.core.lowercase(),
                rawWord = wordSeg.core,
                targetLanguage = targetLanguage,
                transliterateFirst = shouldTransliterate[wordIdx]
            )
        }

        return rawCandidates.map { (convertedCore, confidence) ->
            val converted = prefix + wordSeg.leadingPunctuation + convertedCore + wordSeg.trailingPunctuation + suffix
            TransliterationSuggestion(
                original = originalInput,
                converted = converted,
                confidence = confidence
            )
        }.distinctBy { it.converted }
    }

    private fun buildSentenceSuggestions(
        originalInput: String,
        segments: List<TextSegment>,
        shouldTransliterate: List<Boolean>,
        context: String?,
        targetLanguage: IndicLanguage
    ): List<TransliterationSuggestion> {
        val previousWords = context
            ?.lowercase()
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            ?.toMutableList()
            ?: mutableListOf()

        // Per-segment candidate lists
        val segmentChoices = ArrayList<List<Pair<String, Float>>>(segments.size)

        for (i in segments.indices) {
            when (val seg = segments[i]) {
                is TextSegment.Literal -> {
                    segmentChoices.add(listOf(seg.raw to 1.0f))
                }
                is TextSegment.Word -> {
                    val wordLower = seg.core.lowercase()
                    val baseCandidates = if (targetLanguage == IndicLanguage.HINDI) {
                        generateCandidatesForWord(
                            wordLower = wordLower,
                            rawWord = seg.core,
                            transliterateFirst = shouldTransliterate[i],
                            previousWordsLower = previousWords
                        )
                    } else {
                        indicTransliterator.generateCandidatesForWord(
                            wordLower = wordLower,
                            rawWord = seg.core,
                            targetLanguage = targetLanguage,
                            transliterateFirst = shouldTransliterate[i]
                        )
                    }
                    val choices = baseCandidates.map { (coreCandidate, conf) ->
                        "${seg.leadingPunctuation}$coreCandidate${seg.trailingPunctuation}" to conf
                    }
                    segmentChoices.add(choices)
                    previousWords.add(wordLower)
                }
            }
        }

        // Primary full-sentence output
        val primaryBuilder = StringBuilder()
        var totalConfidence = 0f
        var wordCount = 0
        for (i in segments.indices) {
            val top = segmentChoices[i].first()
            primaryBuilder.append(top.first)
            if (segments[i] is TextSegment.Word) {
                totalConfidence += top.second
                wordCount++
            }
        }
        val primaryText = primaryBuilder.toString()
        val avgConfidence = if (wordCount > 0) (totalConfidence / wordCount) else 1.0f

        val results = mutableListOf(
            TransliterationSuggestion(
                original = originalInput,
                converted = primaryText,
                confidence = avgConfidence.coerceIn(0.1f, 0.99f)
            )
        )

        // Generate up to 2 meaningful sentence-level alternatives by varying the most ambiguous word(s)
        val wordAlternatives = segments.indices
            .filter { segments[it] is TextSegment.Word && segmentChoices[it].size > 1 }
            .sortedByDescending { idx ->
                val choices = segmentChoices[idx]
                1.0f - (choices[0].second - choices[1].second)
            }

        for (altIdx in wordAlternatives.take(2)) {
            val altChoice = segmentChoices[altIdx][1]
            val altSentence = buildString {
                for (i in segments.indices) {
                    if (i == altIdx) append(altChoice.first)
                    else append(segmentChoices[i].first().first)
                }
            }
            if (altSentence != primaryText) {
                results.add(
                    TransliterationSuggestion(
                        original = originalInput,
                        converted = altSentence,
                        confidence = (avgConfidence - 0.08f).coerceAtLeast(0.2f)
                    )
                )
            }
        }

        // Always keep original Roman text as final fallback option if different
        if (results.none { it.converted == originalInput }) {
            results.add(
                TransliterationSuggestion(
                    original = originalInput,
                    converted = originalInput,
                    confidence = 0.25f
                )
            )
        }

        return results.distinctBy { it.converted }.take(MAX_SENTENCE_SUGGESTIONS)
    }

    private fun generateCandidatesForWord(
        wordLower: String,
        rawWord: String,
        transliterateFirst: Boolean,
        previousWordsLower: List<String>
    ): List<Pair<String, Float>> {
        val ordered = LinkedHashMap<String, Float>()

        if (!transliterateFirst) {
            // Preserve English word as top candidate
            ordered[rawWord] = 0.97f
        }

        // 1. Exact lexicon match + context re-ranking
        val exact = lexicon.lookupExact(wordLower)
        if (exact != null) {
            val ranked = analyzer.rankWordCandidatesWithContext(
                wordLower = wordLower,
                candidates = exact.candidates,
                previousWordsLower = previousWordsLower
            )
            ranked.forEachIndexed { index, candidate ->
                val score = (0.96f - index * 0.06f).coerceAtLeast(0.55f)
                ordered.putIfAbsent(candidate, score)
            }
        }

        // 2. Phonetic beam-search conversion (always available for unseen words or variants)
        val phonetic = phoneticConverter.transliterateWord(wordLower, maxCandidates = 4)
        phonetic.forEachIndexed { index, (candidate, rawScore) ->
            val base = if (exact != null) 0.78f else 0.90f
            val score = (base - index * 0.06f) * rawScore.coerceIn(0.5f, 1.0f)
            ordered.putIfAbsent(candidate, score.coerceIn(0.35f, 0.94f))
        }

        // 3. Fuzzy spelling correction when no exact lexicon match exists
        if (exact == null) {
            lexicon.lookupFuzzy(wordLower, maxResults = 2).forEach { (fuzzyEntry, fuzzyScore) ->
                fuzzyEntry.candidates.firstOrNull()?.let { correction ->
                    ordered.putIfAbsent(correction, fuzzyScore)
                }
            }
        }

        // 4. Prefix completions for partial word typing
        if (wordLower.length in 2..6 && exact == null) {
            lexicon.lookupPrefix(wordLower, maxResults = 2).forEachIndexed { idx, prefixEntry ->
                prefixEntry.candidates.firstOrNull()?.let { completion ->
                    ordered.putIfAbsent(completion, (0.66f - idx * 0.05f))
                }
            }
        }

        // 5. Original raw word as fallback if transliterating
        if (transliterateFirst) {
            ordered.putIfAbsent(rawWord, 0.25f)
        }

        return ordered.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    private fun segmentRaw(segment: TextSegment): String = when (segment) {
        is TextSegment.Word -> segment.raw
        is TextSegment.Literal -> segment.raw
    }

    companion object {
        private const val CACHE_SIZE = 512
        private const val MAX_CACHEABLE_LENGTH = 160
        private const val MAX_SENTENCE_SUGGESTIONS = 5
    }
}

private class SynchronizedLruCache<K, V>(private val maxSize: Int) {
    private val map = object : LinkedHashMap<K, V>(maxSize, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>): Boolean {
            return size > maxSize
        }
    }

    @Synchronized
    fun get(key: K): V? = map[key]

    @Synchronized
    fun put(key: K, value: V) {
        map[key] = value
    }
}
