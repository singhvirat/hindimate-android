package com.hindimate.domain.repository

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.WritingAssistantRequest
import com.hindimate.domain.model.WritingAssistantResult

/**
 * Provider contract for Phase 3 writing polish, tone rewriting, and smart replies.
 * Implementations can run purely offline or delegate to an authenticated Pro FastAPI backend.
 */
interface WritingAssistantProvider {
    suspend fun process(request: WritingAssistantRequest): AppResult<WritingAssistantResult>
}
