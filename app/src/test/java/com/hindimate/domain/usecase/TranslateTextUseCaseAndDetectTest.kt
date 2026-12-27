package com.hindimate.domain.usecase

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.TranslationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TranslateTextUseCaseAndDetectTest {

    private lateinit var repository: TranslationRepository
    private lateinit var detectLanguageUseCase: DetectLanguageUseCase
    private lateinit var translateTextUseCase: TranslateTextUseCase

    @Before
    fun setUp() {
        repository = mockk()
        detectLanguageUseCase = DetectLanguageUseCase(repository)
        translateTextUseCase = TranslateTextUseCase(repository, detectLanguageUseCase)
    }

    @Test
    fun `blank or overlong text fails validation without calling provider`() = runTest {
        val blank = translateTextUseCase("   ", "en", "hi")
        assertTrue(blank is AppResult.Error)

        val tooLong = translateTextUseCase("a".repeat(TranslateTextUseCase.MAX_INPUT_LENGTH + 1), "en", "hi")
        assertTrue(tooLong is AppResult.Error)

        coVerify(exactly = 0) { repository.translate(any(), any(), any()) }
    }

    @Test
    fun `unsupported language returns error`() = runTest {
        val badSource = translateTextUseCase("bonjour", "fr", "hi")
        assertTrue(badSource is AppResult.Error)

        val badTarget = translateTextUseCase("hello", "en", "fr")
        assertTrue(badTarget is AppResult.Error)
    }

    @Test
    fun `auto detect routes English to Hindi and Hindi to English`() = runTest {
        coEvery { repository.detectLanguage("I will reach home by 7 PM.") } returns AppResult.Success("en")
        coEvery {
            repository.translate("I will reach home by 7 PM.", "en", "hi")
        } returns AppResult.Success(
            TranslationResult(
                sourceText = "I will reach home by 7 PM.",
                translatedText = "मैं शाम 7 बजे तक घर पहुँच जाऊँगा।",
                sourceLanguage = "en",
                targetLanguage = "hi"
            )
        )

        val enToHi = translateTextUseCase("I will reach home by 7 PM.", "auto", "hi")
        assertTrue(enToHi is AppResult.Success)
        val okEn = enToHi as AppResult.Success
        assertEquals("मैं शाम 7 बजे तक घर पहुँच जाऊँगा।", okEn.data.translatedText)
        assertEquals("en", okEn.data.detectedSourceLanguage)

        // When AUTO detects Hindi and target was also set to Hindi, flips target to English
        coEvery { repository.detectLanguage("नमस्ते") } returns AppResult.Success("hi")
        coEvery { repository.translate("नमस्ते", "hi", "en") } returns AppResult.Success(
            TranslationResult("नमस्ते", "Hello", "hi", "en")
        )
        val hiToEn = translateTextUseCase("नमस्ते", "auto", "hi")
        assertTrue(hiToEn is AppResult.Success)
        assertEquals("Hello", (hiToEn as AppResult.Success).data.translatedText)
        assertEquals("en", hiToEn.data.targetLanguage)
    }

    @Test
    fun `detectLanguage falls back to Hindi when Devanagari script is present and detector returns und`() = runTest {
        coEvery { repository.detectLanguage("कैसे हो") } returns AppResult.Success("und")
        val detected = detectLanguageUseCase("कैसे हो")
        assertEquals(AppResult.Success(TranslationLanguage.HINDI.code), detected)
    }

    @Test
    fun `unsupported detected language returns clear message`() = runTest {
        coEvery { repository.detectLanguage("Bonjour tout le monde") } returns AppResult.Success("fr")
        val result = translateTextUseCase("Bonjour tout le monde", "auto", "hi")
        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).message.contains("fr"))
    }

    @Test
    fun `phase 2 Indic scripts fallback cleanly when detector returns und and translate`() = runTest {
        coEvery { repository.detectLanguage(any()) } returns AppResult.Success("und")
        assertEquals(AppResult.Success("gu"), detectLanguageUseCase("કેમ છો"))
        assertEquals(AppResult.Success("bn"), detectLanguageUseCase("নমস্কার"))
        assertEquals(AppResult.Success("ta"), detectLanguageUseCase("வணக்கம்"))
        assertEquals(AppResult.Success("te"), detectLanguageUseCase("నమస్కారం"))

        coEvery { repository.translate("Hello", "en", "mr") } returns AppResult.Success(
            TranslationResult("Hello", "नमस्कार", "en", "mr")
        )
        val mrResult = translateTextUseCase("Hello", "en", "mr")
        assertTrue(mrResult is AppResult.Success)
        assertEquals("नमस्कार", (mrResult as AppResult.Success).data.translatedText)
    }
}
