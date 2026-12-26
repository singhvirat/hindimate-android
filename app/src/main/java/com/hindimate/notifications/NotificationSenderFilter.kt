package com.hindimate.notifications

import com.hindimate.core.preferences.NotificationFilterMode

/**
 * Privacy-safe in-memory sender, group, and phone number matcher.
 * Matches only against user-configured text/number rules without needing READ_CONTACTS.
 */
object NotificationSenderFilter {

    fun shouldTranslate(
        mode: NotificationFilterMode,
        filterTerms: Set<String>,
        senderTitle: String?,
        conversationTitle: String? = null
    ): Boolean {
        val cleanedTerms = filterTerms.map { it.trim() }.filter { it.isNotEmpty() }
        return when (mode) {
            NotificationFilterMode.ALL -> true
            NotificationFilterMode.ONLY_SELECTED -> {
                if (cleanedTerms.isEmpty()) false
                else matchesAny(cleanedTerms, senderTitle, conversationTitle)
            }
            NotificationFilterMode.EXCLUDE_SELECTED -> {
                if (cleanedTerms.isEmpty()) true
                else !matchesAny(cleanedTerms, senderTitle, conversationTitle)
            }
        }
    }

    private fun matchesAny(
        terms: List<String>,
        senderTitle: String?,
        conversationTitle: String?
    ): Boolean {
        val candidates = listOfNotNull(senderTitle, conversationTitle)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (candidates.isEmpty()) return false

        return terms.any { term ->
            val lowerTerm = term.lowercase()
            val termDigits = extractPhoneDigits(term)
            candidates.any { candidate ->
                if (candidate.lowercase().contains(lowerTerm)) {
                    return@any true
                }
                if (termDigits.length >= MIN_PHONE_DIGITS) {
                    val candidateDigits = extractPhoneDigits(candidate)
                    if (candidateDigits.contains(termDigits)) {
                        return@any true
                    }
                }
                false
            }
        }
    }

    private fun extractPhoneDigits(raw: String): String {
        return raw.filter { it.isDigit() }
    }

    private const val MIN_PHONE_DIGITS = 5
}
