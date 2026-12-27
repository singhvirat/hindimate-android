package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantRequest
import com.hindimate.domain.model.WritingAssistantResult
import com.hindimate.domain.repository.WritingAssistantProvider
import javax.inject.Inject

class RunWritingAssistantUseCase @Inject constructor(
    private val provider: WritingAssistantProvider
) {
    suspend operator fun invoke(
        text: String,
        action: WritingAction,
        targetLanguage: IndicLanguage = IndicLanguage.HINDI
    ): AppResult<WritingAssistantResult> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return AppResult.Error("Please enter text to process.")
        }
        if (trimmed.length > MAX_INPUT_LENGTH) {
            return AppResult.Error("Please keep writing helper text under $MAX_INPUT_LENGTH characters.")
        }
        return provider.process(
            WritingAssistantRequest(
                inputText = trimmed,
                action = action,
                targetLanguage = targetLanguage
            )
        )
    }

    companion object {
        const val MAX_INPUT_LENGTH = 1_500
    }
}
