package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.data.repository.TransliterationRepositoryImpl
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransliterationUseCaseAndRepositoryTest {

    @Test
    fun `repository wraps provider success and maps failures`() = runTest {
        val provider: TransliterationProvider = mockk()
        val repo = TransliterationRepositoryImpl(provider)

        coEvery { provider.getSuggestions("namaste", null) } returns listOf(
            TransliterationSuggestion("namaste", "नमस्ते", 0.96f)
        )
        val ok = repo.getSuggestions("namaste")
        assertTrue(ok is AppResult.Success)
        assertEquals("नमस्ते", (ok as AppResult.Success).data.first().converted)

        coEvery { provider.getSuggestions("boom", null) } throws IllegalStateException("Engine error")
        val err = repo.getSuggestions("boom")
        assertTrue(err is AppResult.Error)
    }

    @Test(expected = CancellationException::class)
    fun `repository rethrows CancellationException`() = runTest {
        val provider: TransliterationProvider = mockk()
        val repo = TransliterationRepositoryImpl(provider)
        coEvery { provider.getSuggestions(any<String>(), any<String>()) } throws CancellationException("cancelled")

        repo.getSuggestions("test")
    }

    @Test
    fun `use case skips blank input and caps suggestion count`() = runTest {
        val repo = mockk<com.hindimate.domain.repository.TransliterationRepository>()
        val useCase = GetTransliterationSuggestionsUseCase(repo)

        val blankResult = useCase("   ")
        assertTrue(blankResult is AppResult.Success)
        assertTrue((blankResult as AppResult.Success).data.isEmpty())
        coVerify(exactly = 0) { repo.getSuggestions(any<String>(), any<String>()) }

        val many = (1..8).map { TransliterationSuggestion("w", "क$it", 0.9f) }
        coEvery { repo.getSuggestions("w", null) } returns AppResult.Success(many)

        val capped = useCase("w", maxSuggestions = 3)
        assertEquals(3, (capped as AppResult.Success).data.size)
    }

    @Test
    fun `convert use case keeps text unchanged in English mode`() = runTest {
        val getSuggestions = mockk<GetTransliterationSuggestionsUseCase>()
        val convert = ConvertHinglishTextUseCase(getSuggestions)

        val result = convert("hello world", InputScriptMode.ENGLISH)
        assertEquals(AppResult.Success("hello world"), result)
        coVerify(exactly = 0) { getSuggestions.invoke(any(), any(), any()) }
    }
}
