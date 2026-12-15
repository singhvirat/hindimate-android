package com.hindimate.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.domain.model.InputScriptMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
}
