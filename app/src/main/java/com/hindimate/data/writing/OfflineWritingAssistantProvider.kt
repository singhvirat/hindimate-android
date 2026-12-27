package com.hindimate.data.writing

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantRequest
import com.hindimate.domain.model.WritingAssistantResult
import com.hindimate.domain.repository.TransliterationProvider
import com.hindimate.domain.repository.WritingAssistantProvider
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline rule-based Writing, Register/Tone, and Smart-Reply assistant.
 * Normalizes Hinglish into target Indic script via [TransliterationProvider] first when needed,
 * then applies Hindi formal/casual register shifts, punctuation cleanup, and contextual reply templates.
 * Designed to be swapped/augmented by a Pro FastAPI cloud LLM adapter later.
 */
@Singleton
class OfflineWritingAssistantProvider @Inject constructor(
    private val transliterationProvider: TransliterationProvider,
    private val dispatchers: AppDispatchers
) : WritingAssistantProvider {

    override suspend fun process(
        request: WritingAssistantRequest
    ): AppResult<WritingAssistantResult> = withContext(dispatchers.default) {
        val raw = request.inputText.trim()
        if (raw.isEmpty()) {
            return@withContext AppResult.Error("Enter Hinglish or Hindi text first.")
        }

        val normalized = normalizeToIndicIfRoman(raw, request.targetLanguage)

        val rewritten = when (request.action) {
            WritingAction.POLISH_GRAMMAR -> polishText(normalized, request.targetLanguage)
            WritingAction.FORMAL_TONE -> shiftToFormal(polishText(normalized, request.targetLanguage))
            WritingAction.CASUAL_TONE -> shiftToCasual(polishText(normalized, request.targetLanguage))
            WritingAction.SMART_REPLY -> polishText(normalized, request.targetLanguage)
        }

        val replies = if (request.action == WritingAction.SMART_REPLY) {
            buildSmartReplies(raw = raw, normalized = normalized, targetLanguage = request.targetLanguage)
        } else {
            emptyList()
        }

        AppResult.Success(
            WritingAssistantResult(
                originalText = raw,
                rewrittenText = rewritten,
                action = request.action,
                smartReplies = replies,
                providerNote = "On-device Offline Assistant • Cloud AI upgrade ready in HindiMate Pro",
                isCloudEnhanced = false
            )
        )
    }

    private suspend fun normalizeToIndicIfRoman(text: String, language: IndicLanguage): String {
        val hasIndicChars = text.any { ch ->
            ch in '\u0900'..'\u097F' ||
                ch in '\u0980'..'\u09FF' ||
                ch in '\u0A80'..'\u0AFF' ||
                ch in '\u0B80'..'\u0BFF' ||
                ch in '\u0C00'..'\u0C7F'
        }
        if (hasIndicChars) return text
        val suggestions = transliterationProvider.getSuggestions(
            input = text,
            targetLanguage = language,
            context = null
        )
        return suggestions.firstOrNull()?.converted ?: text
    }

    private fun polishText(text: String, language: IndicLanguage): String {
        var cleaned = text.trim()
            .replace(Regex("\\s+"), " ")
            .replace(Regex("\\s+([,।.!?])"), "$1")

        // Ensure terminal sentence mark matches script if ending with a letter/matra
        val last = cleaned.lastOrNull()
        if (last != null && last !in setOf('।', '.', '!', '?')) {
            val endsWithDevanagariOrBengali = last in '\u0900'..'\u097F' || last in '\u0980'..'\u09FF'
            cleaned += if (endsWithDevanagariOrBengali && language.sentenceTerminator == "।") "।" else "."
        } else if (cleaned.endsWith(".") && language.sentenceTerminator == "।" &&
            cleaned.any { it in '\u0900'..'\u097F' || it in '\u0980'..'\u09FF' }
        ) {
            cleaned = cleaned.dropLast(1) + "।"
        }
        return cleaned
    }

    private fun shiftToFormal(text: String): String {
        var out = text
        FORMAL_REPLACEMENTS.forEach { (pattern, replacement) ->
            out = pattern.replace(out, replacement)
        }
        if (!out.contains("कृपया") && !out.contains("जी") &&
            (out.contains("करें") || out.contains("बताएँ") || out.contains("आएँ"))
        ) {
            out = "कृपया $out"
        }
        return out
    }

    private fun shiftToCasual(text: String): String {
        var out = text.replace(Regex("^कृपया\\s+"), "")
        CASUAL_REPLACEMENTS.forEach { (pattern, replacement) ->
            out = pattern.replace(out, replacement)
        }
        return out
    }

    private fun buildSmartReplies(
        raw: String,
        normalized: String,
        targetLanguage: IndicLanguage
    ): List<String> {
        val combined = "${raw.lowercase()} $normalized"
        return when {
            containsAny(combined, "namaste", "namaskar", "hello", "hi ", "good morning", "नमस्ते", "नमस्कार") ->
                listOf("नमस्ते जी! बताइए कैसे मदद करूँ?", "नमस्ते, मैं बिल्कुल ठीक हूँ। आप कैसे हैं?", "Hello! Kaise hain aap?")
            containsAny(combined, "kaise", "how are", "कैसे", "कैसी", "kaisa") ->
                listOf("मैं बिल्कुल ठीक हूँ, धन्यवाद! आप कैसे हैं?", "सब बढ़िया है भाई, अपना बताओ?", "Sab theek hai, aap batao!")
            containsAny(combined, "meeting", "pm", "am", "time", "kal", "baje", "aaoge", "reach", "मीटिंग", "बजे", "कल") ->
                listOf("जी ठीक है, मैं समय पर पहुँच जाऊँगा।", "ठीक है, 5 मिनट में कन्फर्म करता हूँ।", "Okay, noted. See you then!")
            containsAny(combined, "thank", "dhanyawad", "dhanyavad", "thanks", "शुक्रिया", "धन्यवाद") ->
                listOf("आपका स्वागत है! 🙏", "कोई बात नहीं, कभी भी बताइए।", "You're welcome!")
            containsAny(combined, "call", "phone", "baat", "कॉल", "फोन") ->
                listOf("मैं थोड़ी देर में कॉल करता हूँ।", "अभी मीटिंग में हूँ, 10 मिनट में बात करते हैं।", "Calling you in 10 mins.")
            targetLanguage != IndicLanguage.HINDI -> listOf(
                "जी बिल्कुल, ठीक है।",
                "धन्यवाद! अभी देखता हूँ।",
                "Got it, thanks!"
            )
            else -> listOf(
                "जी बिल्कुल, ठीक है।",
                "मैं थोड़ी देर में रिप्लाई करता हूँ।",
                "Theek hai, dhanyawad!"
            )
        }
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it) }

    companion object {
        private val FORMAL_REPLACEMENTS = listOf(
            Regex("(?<!\\p{L})तुम(?![\\p{L}])") to "आप",
            Regex("(?<!\\p{L})तू(?![\\p{L}])") to "आप",
            Regex("(?<!\\p{L})तुम्हें(?![\\p{L}])") to "आपको",
            Regex("(?<!\\p{L})तुम्हारा(?![\\p{L}])") to "आपका",
            Regex("(?<!\\p{L})तुम्हारी(?![\\p{L}])") to "आपकी",
            Regex("(?<!\\p{L})तुम्हारे(?![\\p{L}])") to "आपके",
            Regex("(?<!\\p{L})तेरा(?![\\p{L}])") to "आपका",
            Regex("(?<!\\p{L})हो(?![\\p{L}\\u0900-\\u097F])") to "हैं",
            Regex("हो([।.?!])") to "हैं$1",
            Regex("करो([।.?!\\s])") to "करें$1",
            Regex("बताओ([।.?!\\s])") to "बताएँ$1",
            Regex("आओ([।.?!\\s])") to "आएँ$1",
            Regex("भेजो([।.?!\\s])") to "भेजें$1"
        )

        private val CASUAL_REPLACEMENTS = listOf(
            Regex("(?<!\\p{L})आप(?![\\p{L}])") to "तुम",
            Regex("(?<!\\p{L})आपको(?![\\p{L}])") to "तुम्हें",
            Regex("(?<!\\p{L})आपका(?![\\p{L}])") to "तुम्हारा",
            Regex("(?<!\\p{L})आपकी(?![\\p{L}])") to "तुम्हारी",
            Regex("(?<!\\p{L})आपके(?![\\p{L}])") to "तुम्हारे",
            Regex("हैं([।.?!])") to "हो$1",
            Regex("करें([।.?!\\s])") to "करो$1",
            Regex("कीजिए([।.?!\\s])") to "करो$1",
            Regex("बताएँ([।.?!\\s])") to "बताओ$1",
            Regex("आएँ([।.?!\\s])") to "आओ$1",
            Regex("भेजें([।.?!\\s])") to "भेजो$1"
        )
    }
}
