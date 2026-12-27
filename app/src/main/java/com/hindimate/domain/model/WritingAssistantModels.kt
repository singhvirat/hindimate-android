package com.hindimate.domain.model

enum class WritingAction(
    val displayName: String,
    val description: String
) {
    FORMAL_TONE(
        displayName = "Formal (आप)",
        description = "Respectful register suitable for office, clients & elders"
    ),
    CASUAL_TONE(
        displayName = "Casual (तुम)",
        description = "Friendly conversational Hindi for friends & family"
    ),
    POLISH_GRAMMAR(
        displayName = "Polish & ।",
        description = "Convert Hinglish, clean spacing & normalize sentence endings"
    ),
    SMART_REPLY(
        displayName = "Smart Replies",
        description = "Generate quick Hindi & bilingual reply options"
    )
}

data class WritingAssistantRequest(
    val inputText: String,
    val action: WritingAction,
    val targetLanguage: IndicLanguage = IndicLanguage.HINDI
)

data class WritingAssistantResult(
    val originalText: String,
    val rewrittenText: String,
    val action: WritingAction,
    val smartReplies: List<String> = emptyList(),
    val providerNote: String,
    val isCloudEnhanced: Boolean = false
)
