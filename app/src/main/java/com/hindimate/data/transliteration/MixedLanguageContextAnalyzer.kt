package com.hindimate.data.transliteration

sealed interface TextSegment {
    data class Word(
        val raw: String,
        val leadingPunctuation: String,
        val core: String,
        val trailingPunctuation: String
    ) : TextSegment

    data class Literal(val raw: String) : TextSegment
}

/**
 * Tokenizes mixed Hinglish/English text while preserving exact spacing, numbers,
 * URLs, handles, punctuation, and existing Devanagari segments.
 */
class MixedLanguageContextAnalyzer(
    private val lexicon: HinglishLexicon
) {

    fun tokenize(input: String): List<TextSegment> {
        val segments = mutableListOf<TextSegment>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch.isWhitespace()) {
                val start = i
                while (i < input.length && input[i].isWhitespace()) i++
                segments.add(TextSegment.Literal(input.substring(start, i)))
            } else {
                val start = i
                while (i < input.length && !input[i].isWhitespace()) i++
                val token = input.substring(start, i)
                segments.add(classifyRawToken(token))
            }
        }
        return segments
    }

    private fun classifyRawToken(token: String): TextSegment {
        if (looksLikeProtectedLiteral(token)) {
            return TextSegment.Literal(token)
        }

        var start = 0
        var end = token.length
        while (start < end && !isAsciiLetterOrDigit(token[start])) start++
        while (end > start && !isAsciiLetterOrDigit(token[end - 1])) end--

        if (start >= end) {
            return TextSegment.Literal(token)
        }

        val core = token.substring(start, end)
        // Preserve numbers, mixed alphanumeric tokens (e.g., 7pm, v2, 100%)
        if (core.any { it.isDigit() } || !core.all { isLatinWordChar(it) }) {
            return TextSegment.Literal(token)
        }

        return TextSegment.Word(
            raw = token,
            leadingPunctuation = token.substring(0, start),
            core = core,
            trailingPunctuation = token.substring(end)
        )
    }

    /**
     * Decides whether each [TextSegment.Word] should be transliterated to Devanagari
     * or kept as English based on lexicon tags, Hinglish morphology, and local clause context.
     */
    fun shouldTransliterateWords(
        segments: List<TextSegment>,
        externalContext: String?
    ): List<Boolean> {
        val wordIndices = segments.indices.filter { segments[it] is TextSegment.Word }
        if (wordIndices.isEmpty()) return List(segments.size) { false }

        val externalHints = externalContext
            ?.lowercase()
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            .orEmpty()

        // Pass 1: intrinsic per-word language score (+ = Hindi, - = English)
        val intrinsicScores = FloatArray(segments.size)
        for (idx in wordIndices) {
            val word = (segments[idx] as TextSegment.Word).core.lowercase()
            intrinsicScores[idx] = computeIntrinsicHindiScore(word)
        }

        // Pass 2: clause-aware contextual propagation (stops at strong punctuation like ',', '.', '!', '?')
        val result = BooleanArray(segments.size)
        for ((pos, idx) in wordIndices.withIndex()) {
            val word = (segments[idx] as TextSegment.Word).core.lowercase()
            val entry = lexicon.lookupExact(word)
            val isEng = lexicon.isCommonEnglishWord(word)

            // Aggregate local clause signal across all words in the same clause
            var clauseScore = 0f
            var clauseNeighbors = 0
            var clauseHasPureHindiWord = (entry?.tag == LexiconTag.HI && !isEng)
            for (otherPos in wordIndices.indices) {
                if (otherPos == pos) continue
                val otherIdx = wordIndices[otherPos]
                val low = minOf(idx, otherIdx)
                val high = maxOf(idx, otherIdx)
                if (!hasAnyClauseBreakBetween(segments, low, high)) {
                    clauseScore += intrinsicScores[otherIdx]
                    clauseNeighbors++
                    val otherWord = (segments[otherIdx] as TextSegment.Word).core.lowercase()
                    val otherEntry = lexicon.lookupExact(otherWord)
                    if (otherEntry?.tag == LexiconTag.HI && !lexicon.isCommonEnglishWord(otherWord)) {
                        clauseHasPureHindiWord = true
                    }
                }
            }

            var score = intrinsicScores[idx]
            if (clauseNeighbors > 0) {
                score += (clauseScore / clauseNeighbors) * 0.85f
            } else if (externalHints.isNotEmpty()) {
                val prevExt = externalHints.last()
                score += computeIntrinsicHindiScore(prevExt) * 0.60f
                val extEntry = lexicon.lookupExact(prevExt)
                if (extEntry?.tag == LexiconTag.HI && !lexicon.isCommonEnglishWord(prevExt)) {
                    clauseHasPureHindiWord = true
                }
            }

            // Pure common English words stay English unless explicitly LOAN inside a clear Hindi clause
            result[idx] = when {
                entry?.tag == LexiconTag.HI && !isEng -> true
                clauseNeighbors > 0 && !clauseHasPureHindiWord && isEng -> false
                entry?.tag == LexiconTag.LOAN -> score > 0.15f
                entry?.tag == LexiconTag.AMBIG -> score > 0.05f
                isEng -> false
                else -> true // Unknown Latin word in Hindi/Hinglish keyboard -> transliterate
            }
        }

        return result.toList()
    }

    /**
     * Re-ranks word candidates using preceding words as Hindi grammatical context.
     */
    fun rankWordCandidatesWithContext(
        wordLower: String,
        candidates: List<String>,
        previousWordsLower: List<String>
    ): List<String> {
        if (candidates.size <= 1) return candidates
        val prev = previousWordsLower.lastOrNull() ?: ""
        val prevSet = previousWordsLower.takeLast(4).toSet()

        return when (wordLower) {
            "hai" -> {
                val pluralCue = prevSet.any { it in PLURAL_OR_HONORIFIC_CUES }
                if (pluralCue) promoteCandidate(candidates, "हैं") else promoteCandidate(candidates, "है")
            }
            "main", "me" -> {
                val postpositionCue = prevSet.any { it in LOCATIVE_PRECEDING_CUES } && prev !in SUBJECT_START_CUES
                if (postpositionCue) promoteCandidate(candidates, "में") else promoteCandidate(candidates, "मैं")
            }
            "ki" -> {
                val verbClauseCue = prev in CLAUSE_COMPLEMENT_VERBS
                if (verbClauseCue) promoteCandidate(candidates, "कि") else promoteCandidate(candidates, "की")
            }
            else -> candidates
        }
    }

    private fun computeIntrinsicHindiScore(wordLower: String): Float {
        val entry = lexicon.lookupExact(wordLower)
        val isEng = lexicon.isCommonEnglishWord(wordLower)

        return when {
            entry?.tag == LexiconTag.HI && !isEng -> 1.0f
            entry?.tag == LexiconTag.HI && isEng -> 0.4f
            entry?.tag == LexiconTag.LOAN -> 0.0f
            entry?.tag == LexiconTag.AMBIG -> 0.15f
            isEng -> -1.0f
            wordLower.any { it in DEVANAGARI_RANGE } -> 1.0f
            else -> 0.35f
        }
    }

    private fun hasAnyClauseBreakBetween(
        segments: List<TextSegment>,
        leftIdx: Int,
        rightIdx: Int
    ): Boolean {
        val leftWord = segments[leftIdx] as? TextSegment.Word
        if (leftWord != null && leftWord.trailingPunctuation.any { it in CLAUSE_BREAK_CHARS }) {
            return true
        }
        val rightWord = segments[rightIdx] as? TextSegment.Word
        if (rightWord != null && rightWord.leadingPunctuation.any { it in CLAUSE_BREAK_CHARS }) {
            return true
        }
        for (i in (leftIdx + 1) until rightIdx) {
            when (val seg = segments[i]) {
                is TextSegment.Literal -> if (seg.raw.any { it in CLAUSE_BREAK_CHARS }) return true
                is TextSegment.Word -> if (seg.leadingPunctuation.any { it in CLAUSE_BREAK_CHARS } ||
                    seg.trailingPunctuation.any { it in CLAUSE_BREAK_CHARS }
                ) return true
            }
        }
        return false
    }

    private fun promoteCandidate(candidates: List<String>, preferred: String): List<String> {
        if (preferred !in candidates) return candidates
        return listOf(preferred) + candidates.filter { it != preferred }
    }

    private fun looksLikeProtectedLiteral(token: String): Boolean {
        return token.startsWith("http://", ignoreCase = true) ||
            token.startsWith("https://", ignoreCase = true) ||
            token.startsWith("@") ||
            token.startsWith("#") ||
            ("@" in token && "." in token) ||
            token.any { it in DEVANAGARI_RANGE }
    }

    private fun isAsciiLetterOrDigit(c: Char): Boolean {
        return (c in 'a'..'z') || (c in 'A'..'Z') || (c in '0'..'9')
    }

    private fun isLatinWordChar(c: Char): Boolean {
        return (c in 'a'..'z') || (c in 'A'..'Z') || c == '\''
    }

    companion object {
        private val DEVANAGARI_RANGE = '\u0900'..'\u097F'
        private val CLAUSE_BREAK_CHARS = setOf(',', '.', '!', '?', ';', ':', '\n')
        private val PLURAL_OR_HONORIFIC_CUES = setOf(
            "aap", "hum", "ve", "ye", "sab", "log", "milte", "rahe", "karte", "hote", "jaaoge", "aaoge"
        )
        private val LOCATIVE_PRECEDING_CUES = setOf(
            "ghar", "office", "der", "kamre", "shehar", "dilli", "mumbai", "hindi", "english", "baare"
        )
        private val SUBJECT_START_CUES = setOf("main", "mai")
        private val CLAUSE_COMPLEMENT_VERBS = setOf(
            "kaha", "bola", "bata", "bataya", "lagta", "socha", "pata", "samjha"
        )
    }
}
