package com.hindimate.data.repository

import com.hindimate.core.common.AppResult
import com.hindimate.data.translation.OfflineModelController
import com.hindimate.domain.model.TranslationException
import com.hindimate.domain.model.TranslationResult
import com.hindimate.domain.repository.LanguageDetectionProvider
import com.hindimate.domain.repository.TranslationProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TranslationRepositoryImplTest {

    private lateinit var translationProvider: TranslationProvider
    private lateinit var detectionProvider: LanguageDetectionProvider
    private lateinit var modelController: OfflineModelController
    private lateinit var repository: TranslationRepositoryImpl

    @Before
    fun setUp() {
        translationProvider = mockk()
        detectionProvider = mockk()
        modelController = mockk()
        repository = TranslationRepositoryImpl(
            translationProvider = translationProvider,
            languageDetectionProvider = detectionProvider,
            offlineModelController = modelController
        )
    }

    @Test
    fun `translate returns Success on provider result and Error on TranslationException`() = runTest {
        val expected = TranslationResult("Hello", "नमस्ते", "en", "hi")
        coEvery { translationProvider.translate("Hello", "en", "hi") } returns expected

        val ok = repository.translate("Hello", "en", "hi")
        assertEquals(AppResult.Success(expected), ok)

        coEvery {
            translationProvider.translate("Hello", "en", "hi")
        } throws TranslationException.ModelDownloadRequired("Offline model missing")

        val err = repository.translate("Hello", "en", "hi")
        assertTrue(err is AppResult.Error)
        assertEquals("Offline model missing", (err as AppResult.Error).message)
    }

    @Test(expected = CancellationException::class)
    fun `translate rethrows CancellationException`() = runTest {
        coEvery { translationProvider.translate(any(), any(), any()) } throws CancellationException("cancel")
        repository.translate("Hello", "en", "hi")
    }

    @Test
    fun `offline model checks and downloads delegate to controller`() = runTest {
        coEvery { modelController.isModelDownloaded("hi") } returns true
        coEvery { modelController.isModelDownloaded("xx") } returns false
        coEvery { modelController.downloadModels("en", "hi") } returns Unit

        assertTrue(repository.isOfflineModelReady("hi"))
        assertFalse(repository.isOfflineModelReady("xx"))
        assertEquals(AppResult.Success(Unit), repository.downloadOfflineModels("en", "hi"))
        coVerify { modelController.downloadModels("en", "hi") }
    }
}
