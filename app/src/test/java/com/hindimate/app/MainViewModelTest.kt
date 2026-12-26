package com.hindimate.app

import app.cash.turbine.test
import com.hindimate.app.share.SharedTextPayload
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.core.preferences.NotificationFilterMode
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val prefsFlow = MutableStateFlow(AppFoundationPreferences())
    private val repository: AppPreferencesRepository = mockk(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { repository.foundationPreferences } returns prefsFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState reflects repository preferences updates`() = runTest {
        val viewModel = MainViewModel(repository)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue(initial.isLoading)

            testDispatcher.scheduler.advanceUntilIdle()
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(AppThemeMode.SYSTEM, loaded.themeMode)
            assertFalse(loaded.onboardingCompleted)

            prefsFlow.value = AppFoundationPreferences(
                themeMode = AppThemeMode.DARK,
                onboardingCompleted = true
            )
            val updated = awaitItem()
            assertEquals(AppThemeMode.DARK, updated.themeMode)
            assertTrue(updated.onboardingCompleted)
        }
    }

    @Test
    fun `setThemeMode delegates to repository`() = runTest {
        val viewModel = MainViewModel(repository)
        viewModel.setThemeMode(AppThemeMode.LIGHT)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.setThemeMode(AppThemeMode.LIGHT) }
    }

    @Test
    fun `completeOnboarding delegates to repository`() = runTest {
        val viewModel = MainViewModel(repository)
        viewModel.completeOnboarding()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.setOnboardingCompleted(true) }
    }

    @Test
    fun `keyboard preference setters delegate to repository`() = runTest {
        val viewModel = MainViewModel(repository)
        viewModel.setDefaultScriptMode(InputScriptMode.ENGLISH)
        viewModel.setHapticsEnabled(false)
        viewModel.setSoundEnabled(true)
        viewModel.setSuggestionsEnabled(false)
        viewModel.setAutoCapitalizeEnabled(false)
        viewModel.setKeyboardHeightMode(KeyboardHeightMode.TALL)
        viewModel.setShowNumberRow(true)
        viewModel.setHistoryEnabled(false)
        viewModel.setNotificationTranslationEnabled(true)
        viewModel.setNotificationAppAllowed("com.whatsapp", true)
        viewModel.setNotificationShowAlert(false)
        viewModel.setNotificationFilterMode(NotificationFilterMode.ONLY_SELECTED)
        viewModel.addNotificationFilterTerm("  Office Group ")
        viewModel.removeNotificationFilterTerm("Office Group")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.setDefaultScriptMode(InputScriptMode.ENGLISH) }
        coVerify { repository.setHapticsEnabled(false) }
        coVerify { repository.setSoundEnabled(true) }
        coVerify { repository.setSuggestionsEnabled(false) }
        coVerify { repository.setAutoCapitalizeEnabled(false) }
        coVerify { repository.setKeyboardHeightMode(KeyboardHeightMode.TALL) }
        coVerify { repository.setShowNumberRow(true) }
        coVerify { repository.setHistoryEnabled(false) }
        coVerify { repository.setNotificationTranslationEnabled(true) }
        coVerify { repository.setNotificationAllowedPackages(setOf("com.whatsapp")) }
        coVerify { repository.setNotificationShowAlert(false) }
        coVerify { repository.setNotificationFilterMode(NotificationFilterMode.ONLY_SELECTED) }
        coVerify { repository.setNotificationFilterTerms(setOf("Office Group")) }
        coVerify { repository.setNotificationFilterTerms(emptySet()) }
    }

    @Test
    fun `incoming share event is emitted transiently and consumed cleanly`() = runTest {
        val viewModel = MainViewModel(repository)
        val payload = SharedTextPayload.Valid("Hello from WhatsApp", wasTruncated = false, originalLength = 19)

        viewModel.onIncomingShare(payload)
        val event = viewModel.pendingShareEvent.value
        assertEquals(payload, event?.payload)

        viewModel.consumeIncomingShare(event!!.id)
        assertEquals(null, viewModel.pendingShareEvent.value)
    }

    @Test
    fun `theme style language smart keyboard toggles and shade route work`() = runTest {
        val viewModel = MainViewModel(repository)

        viewModel.setKeyboardThemeStyle(KeyboardThemeStyle.MIDNIGHT_NAVY)
        viewModel.setIndicLanguage(IndicLanguage.MARATHI)
        viewModel.setDoubleSpacePeriodEnabled(false)
        viewModel.setAdaptiveLearningEnabled(false)
        viewModel.clearAdaptiveWordSelections()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.setKeyboardThemeStyle(KeyboardThemeStyle.MIDNIGHT_NAVY) }
        coVerify { repository.setIndicLanguage(IndicLanguage.MARATHI) }
        coVerify { repository.setDoubleSpacePeriodEnabled(false) }
        coVerify { repository.setAdaptiveLearningEnabled(false) }
        coVerify { repository.clearAdaptiveWordSelections() }

        viewModel.onOpenNotificationsFromShade()
        val navEventId = viewModel.pendingOpenNotificationsEvent.value
        assertTrue(navEventId != null)
        viewModel.consumeOpenNotificationsEvent(navEventId!!)
        assertEquals(null, viewModel.pendingOpenNotificationsEvent.value)
    }
}
