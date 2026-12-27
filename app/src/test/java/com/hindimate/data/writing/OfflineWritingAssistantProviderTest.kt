package com.hindimate.data.writing

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantRequest
import com.hindimate.domain.repository.TransliterationProvider
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineWritingAssistantProviderTest {

    @Test
    fun `shifts casual Hindi to formal aap register and back to casual tum`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val main: CoroutineDispatcher = testDispatcher
            override val io: CoroutineDispatcher = testDispatcher
            override val default: CoroutineDispatcher = testDispatcher
        }
        val transliterationProvider = mockk<TransliterationProvider>()
        val provider = OfflineWritingAssistantProvider(transliterationProvider, dispatchers)

        val formal = provider.process(
            WritingAssistantRequest(
                inputText = "तुम यह काम करो",
                action = WritingAction.FORMAL_TONE
            )
        ) as AppResult.Success
        assertTrue(formal.data.rewrittenText.contains("आप"))
        assertTrue(formal.data.rewrittenText.contains("करें"))
        assertTrue(formal.data.rewrittenText.endsWith("।"))
        assertFalse(formal.data.isCloudEnhanced)

        val casual = provider.process(
            WritingAssistantRequest(
                inputText = "कृपया आप यह काम करें।",
                action = WritingAction.CASUAL_TONE
            )
        ) as AppResult.Success
        assertTrue(casual.data.rewrittenText.contains("तुम"))
        assertTrue(casual.data.rewrittenText.contains("करो"))
    }

    @Test
    fun `converts Roman Hinglish first and generates contextual smart replies`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val main: CoroutineDispatcher = testDispatcher
            override val io: CoroutineDispatcher = testDispatcher
            override val default: CoroutineDispatcher = testDispatcher
        }
        val transliterationProvider = mockk<TransliterationProvider>()
        coEvery {
            transliterationProvider.getSuggestions("Meeting at 7 PM", IndicLanguage.HINDI, null)
        } returns listOf(TransliterationSuggestion("Meeting at 7 PM", "मीटिंग एट 7 पीएम", 0.9f))

        val provider = OfflineWritingAssistantProvider(transliterationProvider, dispatchers)
        val result = provider.process(
            WritingAssistantRequest(
                inputText = "Meeting at 7 PM",
                action = WritingAction.SMART_REPLY
            )
        ) as AppResult.Success

        assertTrue(result.data.smartReplies.size >= 3)
        assertTrue(result.data.smartReplies.any { it.contains("समय") || it.contains("कन्फर्म") })
    }
}
