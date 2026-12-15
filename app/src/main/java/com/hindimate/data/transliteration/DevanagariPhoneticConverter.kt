package com.hindimate.data.transliteration

import kotlin.math.min

/**
 * Pure-Kotlin phonetic beam-search converter for Romanized Hindi (Hinglish) to Devanagari.
 * Handles arbitrary unseen words without relying on hardcoded phrase tables.
 */
class DevanagariPhoneticConverter {

    private data class PhonemeStep(
        val consumedLength: Int,
        val options: List<Pair<String, Float>>
    )

    private data class BeamState(
        val text: String,
        val score: Float,
        val endsWithConsonant: Boolean
    )

    fun transliterateWord(rawWord: String, maxCandidates: Int = 4): List<Pair<String, Float>> {
        val word = normalizeInput(rawWord)
        if (word.isEmpty()) return emptyList()
        return runIndexedBeam(word, maxCandidates)
    }

    private fun runIndexedBeam(word: String, maxCandidates: Int): List<Pair<String, Float>> {
        val n = word.length
        val buckets = Array(n + 1) { mutableListOf<BeamState>() }
        buckets[0].add(BeamState(text = "", score = 1.0f, endsWithConsonant = false))

        for (index in 0 until n) {
            val currentBeams = deduplicateAndPrune(buckets[index], BEAM_WIDTH)
            if (currentBeams.isEmpty()) continue

            val isWordStart = index == 0
            val steps = matchAt(word, index, isWordStart)

            for (step in steps) {
                val nextIndex = index + step.consumedLength
                val isAtEnd = nextIndex >= n
                val nextChar = if (!isAtEnd) word[nextIndex] else null
                val nextIsVowel = nextChar != null && isVowelChar(nextChar)
                val rawSeg = word.substring(index, nextIndex)

                for (beam in currentBeams) {
                    for ((output, weight) in step.options) {
                        val transitions = applyTransition(
                            beam = beam,
                            segment = output,
                            rawSegment = rawSeg,
                            isWordStart = isWordStart,
                            isAtEnd = isAtEnd,
                            nextIsVowel = nextIsVowel,
                            nextChar = nextChar
                        )
                        for ((newText, newEndsConsonant, bonus) in transitions) {
                            buckets[nextIndex].add(
                                BeamState(
                                    text = newText,
                                    score = beam.score * weight * bonus,
                                    endsWithConsonant = newEndsConsonant
                                )
                            )
                        }
                    }
                }
            }
        }

        val completed = deduplicateAndPrune(buckets[n], maxCandidates * 3)
        val merged = LinkedHashMap<String, Float>()
        for (state in completed) {
            val existing = merged[state.text]
            if (existing == null || state.score > existing) {
                merged[state.text] = state.score
            }
        }
        return merged.entries
            .sortedByDescending { it.value }
            .take(maxCandidates)
            .map { it.key to it.value }
    }

    private fun applyTransition(
        beam: BeamState,
        segment: String,
        rawSegment: String,
        isWordStart: Boolean,
        isAtEnd: Boolean,
        nextIsVowel: Boolean,
        nextChar: Char?
    ): List<Triple<String, Boolean, Float>> {
        // Vowel marker tokens start with "V:"
        if (segment.startsWith("V:")) {
            val vowelKey = segment.removePrefix("V:")
            return if (!beam.endsWithConsonant) {
                val indep = INDEPENDENT_VOWELS[vowelKey] ?: listOf("" to 1.0f)
                indep.map { (ch, w) -> Triple(beam.text + ch, false, w) }
            } else {
                val matras = if (isAtEnd) {
                    FINAL_MATRAS[vowelKey] ?: MEDIAL_MATRAS[vowelKey]
                } else {
                    MEDIAL_MATRAS[vowelKey]
                } ?: listOf("" to 1.0f)
                matras.map { (m, w) -> Triple(beam.text + m, false, w) }
            }
        }

        // Nasalization marker token "N:" (for n/m)
        if (segment == "N:n" || segment == "N:m") {
            val nasalChar = if (segment == "N:n") "न" else "म"
            val results = mutableListOf<Triple<String, Boolean, Float>>()

            if (!beam.endsWithConsonant) {
                // Preceded by vowel or start of word
                if (!isWordStart && isAtEnd) {
                    // Word-final nasalized vowel (e.g., hoon -> हूँ, hain -> हैं, mein -> में)
                    results.add(Triple(beam.text + "ं", false, 0.92f))
                    results.add(Triple(beam.text + "ँ", false, 0.85f))
                    results.add(Triple(beam.text + nasalChar, true, 0.96f))
                } else if (!isWordStart && nextChar != null && !isVowelChar(nextChar)) {
                    // Nasal before consonant (e.g., sangeet, hindi, samajh/sampark, bharat/chanda)
                    results.add(Triple(beam.text + "ं", false, 0.96f))
                    results.add(Triple(beam.text + nasalChar + "्", false, 0.78f))
                } else {
                    results.add(Triple(beam.text + nasalChar, true, 1.0f))
                }
            } else {
                // Consonant followed directly by n/m (e.g., nm in janma/nam, km)
                results.add(Triple(beam.text + "्" + nasalChar, true, 0.95f))
                results.add(Triple(beam.text + nasalChar, true, 0.70f))
            }
            return results
        }

        // Consonant token
        if (!beam.endsWithConsonant) {
            return listOf(Triple(beam.text + segment, true, 1.0f))
        }

        // Consonant directly following another consonant (conjunct cluster with halant or schwa)
        val results = mutableListOf<Triple<String, Boolean, Float>>()
        if (rawSegment.isNotEmpty() && !isVowelChar(rawSegment[0])) {
            // Avoid splitting aspirated digraphs like bh/kh/gh/ch/jh/th/dh/ph/sh into b+्+h
            val clusterWeight = if (rawSegment == "h" && beam.text.lastOrNull() in ASPIRABLE_CONSONANTS) {
                0.30f
            } else {
                0.96f
            }
            results.add(Triple(beam.text + "्" + segment, true, clusterWeight))
            // Allow weak schwa-preserved fallback for multi-syllable compounds
            if (!isAtEnd && rawSegment != "h") {
                results.add(Triple(beam.text + segment, true, 0.74f))
            }
        } else {
            results.add(Triple(beam.text + segment, true, 1.0f))
        }
        return results
    }

    private fun matchAt(word: String, index: Int, isWordStart: Boolean): List<PhonemeStep> {
        val steps = mutableListOf<PhonemeStep>()
        val rem = word.length - index

        // 3-char matches
        if (rem >= 3) {
            val tri = word.substring(index, index + 3)
            TRIGRAPH_RULES[tri]?.let { opts ->
                steps.add(PhonemeStep(3, opts))
            }
        }

        // 2-char matches
        if (rem >= 2) {
            val di = word.substring(index, index + 2)
            DIGRAPH_RULES[di]?.let { opts ->
                steps.add(PhonemeStep(2, opts))
            }
            // Geminate doubled consonants (e.g., kk, tt, ll, nn, mm, pp, ss)
            if (di[0] == di[1] && !isVowelChar(di[0])) {
                SINGLE_CONSONANTS[di[0]]?.let { singleOpts ->
                    val geminated = singleOpts.map { (c, w) -> "${c}्$c" to (w * 0.94f) }
                    steps.add(PhonemeStep(2, geminated))
                }
            }
        }

        // 1-char match
        val ch = word[index]
        if (isVowelChar(ch)) {
            val key = ch.toString()
            steps.add(PhonemeStep(1, listOf("V:$key" to 1.0f)))
        } else if (ch == 'n') {
            steps.add(PhonemeStep(1, listOf("N:n" to 1.0f)))
        } else if (ch == 'm') {
            steps.add(PhonemeStep(1, listOf("N:m" to 1.0f)))
        } else {
            val single = SINGLE_CONSONANTS[ch] ?: listOf(ch.toString() to 0.5f)
            steps.add(PhonemeStep(1, single))
        }

        return steps
    }

    private fun deduplicateAndPrune(states: List<BeamState>, limit: Int): List<BeamState> {
        if (states.isEmpty()) return emptyList()
        val bestByKey = HashMap<Pair<String, Boolean>, BeamState>(states.size)
        for (state in states) {
            val key = state.text to state.endsWithConsonant
            val current = bestByKey[key]
            if (current == null || state.score > current.score) {
                bestByKey[key] = state
            }
        }
        return bestByKey.values
            .sortedByDescending { it.score }
            .take(min(limit, bestByKey.size))
    }

    private fun normalizeInput(raw: String): String {
        return raw.lowercase()
            .replace(NON_ASCII_LETTERS, "")
            .trim()
    }

    private fun isVowelChar(c: Char): Boolean {
        return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u'
    }

    companion object {
        private const val BEAM_WIDTH = 12
        private val NON_ASCII_LETTERS = Regex("[^a-z]")
        private val ASPIRABLE_CONSONANTS = setOf('क', 'ग', 'च', 'ज', 'त', 'ट', 'द', 'ड', 'प', 'ब', 'स')

        private val TRIGRAPH_RULES: Map<String, List<Pair<String, Float>>> = mapOf(
            "chh" to listOf("छ" to 1.0f),
            "ksh" to listOf("क्ष" to 1.0f),
            "gya" to listOf("ज्ञ" to 0.95f),
            "shr" to listOf("श्र" to 0.98f),
            "sch" to listOf("श्च" to 0.9f),
            "aai" to listOf("V:aai" to 0.98f),
            "aan" to listOf("V:aa" to 0.85f),
            "oon" to listOf("V:oo" to 0.9f),
            "ain" to listOf("V:ai" to 0.9f)
        )

        private val DIGRAPH_RULES: Map<String, List<Pair<String, Float>>> = mapOf(
            // Consonants
            "kh" to listOf("ख" to 1.0f, "ख़" to 0.72f),
            "gh" to listOf("घ" to 1.0f),
            "ch" to listOf("च" to 1.0f),
            "jh" to listOf("झ" to 1.0f),
            "th" to listOf("थ" to 0.98f, "ठ" to 0.90f),
            "dh" to listOf("ध" to 0.98f, "ढ" to 0.88f),
            "ph" to listOf("फ" to 0.96f, "फ़" to 0.86f),
            "bh" to listOf("भ" to 1.0f),
            "sh" to listOf("श" to 0.98f, "ष" to 0.80f),
            "gy" to listOf("ज्ञ" to 0.92f),
            "zh" to listOf("झ" to 0.85f),
            // Vowel digraphs
            "aa" to listOf("V:aa" to 1.0f),
            "ee" to listOf("V:ee" to 1.0f),
            "ii" to listOf("V:ee" to 0.95f),
            "oo" to listOf("V:oo" to 1.0f),
            "uu" to listOf("V:oo" to 0.95f),
            "ai" to listOf("V:ai" to 1.0f),
            "ae" to listOf("V:ai" to 0.90f, "V:e" to 0.82f),
            "au" to listOf("V:au" to 1.0f),
            "ou" to listOf("V:au" to 0.94f),
            "ei" to listOf("V:e" to 0.88f, "V:ai" to 0.84f),
            "ri" to listOf("V:ri" to 0.45f)
        )

        private val SINGLE_CONSONANTS: Map<Char, List<Pair<String, Float>>> = mapOf(
            'b' to listOf("ब" to 1.0f),
            'c' to listOf("क" to 0.88f, "स" to 0.80f, "च" to 0.70f),
            'd' to listOf("द" to 0.96f, "ड" to 0.90f, "ड़" to 0.72f),
            'f' to listOf("फ" to 0.92f, "फ़" to 0.90f),
            'g' to listOf("ग" to 1.0f, "ग़" to 0.65f),
            'h' to listOf("ह" to 1.0f),
            'j' to listOf("ज" to 0.98f, "ज़" to 0.78f),
            'k' to listOf("क" to 1.0f),
            'l' to listOf("ल" to 1.0f),
            'm' to listOf("म" to 1.0f),
            'n' to listOf("न" to 0.98f, "ण" to 0.74f),
            'p' to listOf("प" to 1.0f),
            'q' to listOf("क" to 0.88f, "क़" to 0.86f),
            'r' to listOf("र" to 1.0f),
            's' to listOf("स" to 0.98f, "श" to 0.74f),
            't' to listOf("त" to 0.96f, "ट" to 0.90f),
            'v' to listOf("व" to 1.0f),
            'w' to listOf("व" to 1.0f),
            'x' to listOf("क्स" to 0.92f, "क्ष" to 0.80f),
            'y' to listOf("य" to 1.0f),
            'z' to listOf("ज़" to 0.94f, "ज" to 0.88f)
        )

        private val INDEPENDENT_VOWELS: Map<String, List<Pair<String, Float>>> = mapOf(
            "a" to listOf("अ" to 0.96f, "आ" to 0.86f),
            "aa" to listOf("आ" to 1.0f),
            "aai" to listOf("आई" to 1.0f),
            "i" to listOf("इ" to 0.96f, "ई" to 0.84f),
            "ee" to listOf("ई" to 1.0f),
            "u" to listOf("उ" to 0.96f, "ऊ" to 0.82f),
            "oo" to listOf("ऊ" to 1.0f),
            "e" to listOf("ए" to 1.0f),
            "ai" to listOf("ऐ" to 0.96f, "ए" to 0.75f),
            "o" to listOf("ओ" to 1.0f),
            "au" to listOf("औ" to 1.0f),
            "ri" to listOf("ऋ" to 0.90f)
        )

        private val MEDIAL_MATRAS: Map<String, List<Pair<String, Float>>> = mapOf(
            "a" to listOf("" to 1.0f, "ा" to 0.86f),
            "aa" to listOf("ा" to 1.0f),
            "aai" to listOf("ाई" to 1.0f),
            "i" to listOf("ि" to 0.98f, "ी" to 0.84f),
            "ee" to listOf("ी" to 1.0f, "ि" to 0.72f),
            "u" to listOf("ु" to 0.96f, "ू" to 0.80f),
            "oo" to listOf("ू" to 1.0f, "ु" to 0.70f),
            "e" to listOf("े" to 1.0f),
            "ai" to listOf("ै" to 0.98f, "े" to 0.76f),
            "o" to listOf("ो" to 1.0f),
            "au" to listOf("ौ" to 1.0f),
            "ri" to listOf("ृ" to 0.95f)
        )

        private val FINAL_MATRAS: Map<String, List<Pair<String, Float>>> = mapOf(
            "a" to listOf("ा" to 0.94f, "" to 0.86f),
            "aa" to listOf("ा" to 1.0f),
            "aai" to listOf("ाई" to 1.0f),
            "i" to listOf("ी" to 0.96f, "ि" to 0.82f),
            "ee" to listOf("ी" to 1.0f),
            "u" to listOf("ु" to 0.90f, "ू" to 0.88f),
            "oo" to listOf("ू" to 1.0f),
            "e" to listOf("े" to 1.0f),
            "ai" to listOf("ै" to 0.98f, "े" to 0.75f),
            "o" to listOf("ो" to 1.0f),
            "au" to listOf("ौ" to 1.0f),
            "ri" to listOf("ृ" to 0.95f)
        )
    }
}
