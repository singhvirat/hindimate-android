package com.hindimate.data.transliteration

import kotlin.math.abs
import kotlin.math.min

enum class LexiconTag {
    HI,
    LOAN,
    AMBIG
}

data class LexiconEntry(
    val roman: String,
    val candidates: List<String>,
    val tag: LexiconTag
)

/**
 * In-memory Hinglish lexicon + common English vocabulary + fuzzy spelling corrector.
 * Loaded lazily once from bundled assets.
 */
class HinglishLexicon(
    private val dataSource: LexiconDataSource
) {
    private val lock = Any()
    @Volatile
    private var loaded = false

    private var entriesByWord: Map<String, LexiconEntry> = emptyMap()
    private var entriesBySkeleton: Map<String, List<LexiconEntry>> = emptyMap()
    private var englishWords: Set<String> = emptySet()

    fun lookupExact(wordLower: String): LexiconEntry? {
        ensureLoaded()
        return entriesByWord[wordLower]
    }

    fun isCommonEnglishWord(wordLower: String): Boolean {
        ensureLoaded()
        return wordLower in englishWords
    }

    /**
     * Finds spelling corrections for slightly misspelled Hinglish words
     * (e.g., "nmaste" -> "namaste", "dhnyawad" -> "dhanyawad", "kese" -> "kaise").
     */
    fun lookupFuzzy(wordLower: String, maxResults: Int = 3): List<Pair<LexiconEntry, Float>> {
        ensureLoaded()
        if (wordLower.length < 3) return emptyList()

        val targetSkeleton = consonantSkeleton(wordLower)
        val candidates = LinkedHashMap<String, Pair<LexiconEntry, Float>>()

        // 1. Fast consonant-skeleton bucket lookup
        if (targetSkeleton.length >= 2) {
            entriesBySkeleton[targetSkeleton].orEmpty().forEach { entry ->
                val dist = levenshtein(wordLower, entry.roman)
                if (dist <= maxAllowedDistance(wordLower.length)) {
                    val score = 0.88f - (dist * 0.08f)
                    candidates[entry.roman] = entry to score.coerceAtLeast(0.55f)
                }
            }
        }

        // 2. Prefix / bounded edit-distance scan across lexicon entries of similar length
        if (candidates.size < maxResults) {
            val maxDist = maxAllowedDistance(wordLower.length)
            for (entry in entriesByWord.values) {
                if (entry.roman in candidates) continue
                if (abs(entry.roman.length - wordLower.length) > maxDist) continue
                if (entry.roman.firstOrNull() != wordLower.firstOrNull()) continue

                val dist = levenshtein(wordLower, entry.roman)
                if (dist <= maxDist) {
                    val score = 0.84f - (dist * 0.09f)
                    candidates[entry.roman] = entry to score.coerceAtLeast(0.50f)
                }
            }
        }

        return candidates.values
            .sortedByDescending { it.second }
            .take(maxResults)
    }

    /**
     * Returns prefix matches for incomplete words being typed (e.g. "nam" -> "namaste").
     */
    fun lookupPrefix(prefixLower: String, maxResults: Int = 3): List<LexiconEntry> {
        ensureLoaded()
        if (prefixLower.length < 2) return emptyList()

        return entriesByWord.values
            .asSequence()
            .filter { it.tag == LexiconTag.HI && it.roman.startsWith(prefixLower) && it.roman != prefixLower }
            .sortedBy { it.roman.length }
            .take(maxResults)
            .toList()
    }

    private fun ensureLoaded() {
        if (loaded) return
        synchronized(lock) {
            if (loaded) return

            val wordMap = LinkedHashMap<String, LexiconEntry>(512)
            val skeletonMap = HashMap<String, MutableList<LexiconEntry>>(512)

            dataSource.openHinglishLexicon().bufferedReader().useLines { lines ->
                lines.forEach { rawLine ->
                    val line = rawLine.trim()
                    if (line.isEmpty() || line.startsWith("#")) return@forEach
                    val parts = line.split('\t')
                    if (parts.size < 3) return@forEach

                    val roman = parts[0].trim().lowercase()
                    val candidates = parts[1].split('|').map { it.trim() }.filter { it.isNotEmpty() }
                    val tag = runCatching { LexiconTag.valueOf(parts[2].trim()) }
                        .getOrDefault(LexiconTag.HI)

                    if (roman.isNotEmpty() && candidates.isNotEmpty()) {
                        val entry = LexiconEntry(roman = roman, candidates = candidates, tag = tag)
                        wordMap[roman] = entry
                        val skeleton = consonantSkeleton(roman)
                        if (skeleton.isNotEmpty()) {
                            skeletonMap.getOrPut(skeleton) { mutableListOf() }.add(entry)
                        }
                    }
                }
            }

            val engSet = HashSet<String>(512)
            dataSource.openEnglishCommonWords().bufferedReader().useLines { lines ->
                lines.forEach { rawLine ->
                    val w = rawLine.trim().lowercase()
                    if (w.isNotEmpty() && !w.startsWith("#")) {
                        engSet.add(w)
                    }
                }
            }

            entriesByWord = wordMap
            entriesBySkeleton = skeletonMap
            englishWords = engSet
            loaded = true
        }
    }

    private fun maxAllowedDistance(length: Int): Int = when {
        length <= 4 -> 1
        else -> 2
    }

    private fun consonantSkeleton(word: String): String {
        val sb = StringBuilder(word.length)
        var prev = '\u0000'
        for (ch in word) {
            val normalized = when (ch) {
                'w' -> 'v'
                'z' -> 'j'
                'q' -> 'k'
                else -> ch
            }
            if (normalized !in VOWELS && normalized != prev) {
                sb.append(normalized)
                prev = normalized
            }
        }
        return sb.toString()
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }

    companion object {
        private val VOWELS = setOf('a', 'e', 'i', 'o', 'u')
    }
}
