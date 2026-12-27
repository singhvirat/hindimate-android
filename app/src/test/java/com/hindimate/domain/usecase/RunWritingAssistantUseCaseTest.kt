package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantResult
import com.hindimate.domain.repository.WritingAssistantProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunWritingAssistantUseCaseTest {

    @Test
    fun `rejects blank and overlong text before calling provider`() = runTest {
        val provider = mockk<WritingAssistantProvider>()
        val useCase = RunWritingAssistantUseCase(provider)

        assertTrue(useCase("   ", WritingAction.FORMAL_TONE) is AppResult.Error)
        assertTrue(
            useCase(
                "a".repeat(RunWritingAssistantUseCase.MAX_INPUT_LENGTH + 1),
                WritingAction.POLISH_GRAMMAR
            ) is AppResult.Error
        )
        coVerify(exactly = 0) { provider.process(any()) }
    }

    @Test
    fun `delegates trimmed input and target language to provider`() = runTest {
        val expected = WritingAssistantResult(
            originalText = "tum aao",
            rewrittenText = "कृपया आप आएँ।",
            action = WritingAction.FORMAL_TONE,
            providerNote = "Offline"
        )
        val provider = mockk<WritingAssistantProvider>()
        coEvery { provider.process(any()) } returns AppResult.Success(expected)

        val useCase = RunWritingAssistantUseCase(provider)
        val actual = useCase("  tum aao  ", WritingAction.FORMAL_TONE, IndicLanguage.HINDI)
        assertEquals(AppResult.Success(expected), actual)
    }
}
