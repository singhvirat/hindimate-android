package com.hindimate.ime.suggestion

import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationRepository
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SuggestionCoordinatorTest {

    @Test
    fun `rapid typing cancels obsolete suggestion requests`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val main: CoroutineDispatcher = dispatcher
            override val io: CoroutineDispatcher = dispatcher
            override val default: CoroutineDispatcher = dispatcher
        }
        val repo = mockk<TransliterationRepository>()
        coEvery { repo.getSuggestions("namaste", null) } returns AppResult.Success(
            listOf(TransliterationSuggestion("namaste", "नमस्ते", 0.96f))
        )

        val coordinator = SuggestionCoordinator(
            scope = TestScope(dispatcher),
            dispatchers = dispatchers,
            getSuggestionsUseCase = GetTransliterationSuggestionsUseCase(repo),
            debounceMs = 30L
        )

        val delivered = mutableListOf<String>()
        coordinator.requestSuggestions("n", null, isSensitiveField = false) { w, _ -> delivered.add(w) }
        advanceTimeBy(10L)
        coordinator.requestSuggestions("na", null, isSensitiveField = false) { w, _ -> delivered.add(w) }
        advanceTimeBy(10L)
        coordinator.requestSuggestions("namaste", null, isSensitiveField = false) { w, _ -> delivered.add(w) }

        advanceUntilIdle()

        assertEquals(listOf("namaste"), delivered)
        coVerify(exactly = 0) { repo.getSuggestions("n", any<String>()) }
        coVerify(exactly = 0) { repo.getSuggestions("na", any<String>()) }
        coVerify(exactly = 1) { repo.getSuggestions("namaste", null) }
    }

    @Test
    fun `sensitive field returns empty immediately without querying repository`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val main: CoroutineDispatcher = dispatcher
            override val io: CoroutineDispatcher = dispatcher
            override val default: CoroutineDispatcher = dispatcher
        }
        val repo = mockk<TransliterationRepository>()
        val coordinator = SuggestionCoordinator(
            scope = TestScope(dispatcher),
            dispatchers = dispatchers,
            getSuggestionsUseCase = GetTransliterationSuggestionsUseCase(repo),
            debounceMs = 30L
        )

        var resultCount = -1
        coordinator.requestSuggestions("secret", null, isSensitiveField = true) { _, list ->
            resultCount = list.size
        }

        assertEquals(0, resultCount)
        assertTrue(true)
        coVerify(exactly = 0) { repo.getSuggestions(any<String>(), any<String>()) }
    }
}
