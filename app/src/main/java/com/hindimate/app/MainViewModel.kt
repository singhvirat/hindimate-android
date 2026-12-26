package com.hindimate.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.app.share.SharedTextEvent
import com.hindimate.app.share.SharedTextPayload
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.core.preferences.NotificationFilterMode
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

data class MainUiState(
    val isLoading: Boolean = true,
    val preferences: AppFoundationPreferences = AppFoundationPreferences()
) {
    val themeMode: AppThemeMode get() = preferences.themeMode
    val onboardingCompleted: Boolean get() = preferences.onboardingCompleted
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferencesRepository: AppPreferencesRepository
) : ViewModel() {

    private val shareEventCounter = AtomicLong(0L)
    private val _pendingShareEvent = MutableStateFlow<SharedTextEvent?>(null)
    val pendingShareEvent: StateFlow<SharedTextEvent?> = _pendingShareEvent.asStateFlow()

    private val openNotificationsCounter = AtomicLong(0L)
    private val _pendingOpenNotificationsEvent = MutableStateFlow<Long?>(null)
    val pendingOpenNotificationsEvent: StateFlow<Long?> = _pendingOpenNotificationsEvent.asStateFlow()

    val uiState: StateFlow<MainUiState> = preferencesRepository.foundationPreferences
        .map { prefs: AppFoundationPreferences ->
            MainUiState(
                isLoading = false,
                preferences = prefs
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(isLoading = true)
        )

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setKeyboardThemeStyle(style: KeyboardThemeStyle) {
        viewModelScope.launch {
            preferencesRepository.setKeyboardThemeStyle(style)
        }
    }

    fun setIndicLanguage(language: IndicLanguage) {
        viewModelScope.launch {
            preferencesRepository.setIndicLanguage(language)
        }
    }

    fun setDoubleSpacePeriodEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDoubleSpacePeriodEnabled(enabled)
        }
    }

    fun setAdaptiveLearningEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAdaptiveLearningEnabled(enabled)
        }
    }

    fun clearAdaptiveWordSelections() {
        viewModelScope.launch {
            preferencesRepository.clearAdaptiveWordSelections()
        }
    }

    fun setDefaultScriptMode(mode: InputScriptMode) {
        viewModelScope.launch {
            preferencesRepository.setDefaultScriptMode(mode)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHapticsEnabled(enabled)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(enabled)
        }
    }

    fun setSuggestionsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSuggestionsEnabled(enabled)
        }
    }

    fun setAutoCapitalizeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCapitalizeEnabled(enabled)
        }
    }

    fun setKeyboardHeightMode(mode: KeyboardHeightMode) {
        viewModelScope.launch {
            preferencesRepository.setKeyboardHeightMode(mode)
        }
    }

    fun setShowNumberRow(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowNumberRow(show)
        }
    }

    fun setHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHistoryEnabled(enabled)
        }
    }

    fun setNotificationTranslationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationTranslationEnabled(enabled)
        }
    }

    fun setNotificationAppAllowed(packageName: String, allowed: Boolean) {
        viewModelScope.launch {
            val current = uiState.value.preferences.notificationAllowedPackages
            val updated = if (allowed) current + packageName else current - packageName
            preferencesRepository.setNotificationAllowedPackages(updated)
        }
    }

    fun setNotificationShowAlert(showAlert: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationShowAlert(showAlert)
        }
    }

    fun setNotificationFilterMode(mode: NotificationFilterMode) {
        viewModelScope.launch {
            preferencesRepository.setNotificationFilterMode(mode)
        }
    }

    fun addNotificationFilterTerm(rawTerm: String) {
        val cleaned = rawTerm.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.preferences.notificationFilterTerms
            if (current.none { it.equals(cleaned, ignoreCase = true) }) {
                preferencesRepository.setNotificationFilterTerms(current + cleaned)
            }
        }
    }

    fun removeNotificationFilterTerm(term: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.notificationFilterTerms
            preferencesRepository.setNotificationFilterTerms(current - term)
        }
    }

    fun onIncomingShare(payload: SharedTextPayload) {
        _pendingShareEvent.value = SharedTextEvent(
            id = shareEventCounter.incrementAndGet(),
            payload = payload
        )
    }

    fun consumeIncomingShare(eventId: Long) {
        if (_pendingShareEvent.value?.id == eventId) {
            _pendingShareEvent.value = null
        }
    }

    fun onOpenNotificationsFromShade() {
        _pendingOpenNotificationsEvent.value = openNotificationsCounter.incrementAndGet()
    }

    fun consumeOpenNotificationsEvent(eventId: Long) {
        if (_pendingOpenNotificationsEvent.value == eventId) {
            _pendingOpenNotificationsEvent.value = null
        }
    }
}
