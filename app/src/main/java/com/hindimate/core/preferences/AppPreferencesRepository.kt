package com.hindimate.core.preferences

import com.hindimate.domain.model.InputScriptMode
import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {
    val foundationPreferences: Flow<AppFoundationPreferences>
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setDefaultScriptMode(mode: InputScriptMode)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setSuggestionsEnabled(enabled: Boolean)
    suspend fun setAutoCapitalizeEnabled(enabled: Boolean)
    suspend fun setKeyboardHeightMode(mode: KeyboardHeightMode)
    suspend fun setShowNumberRow(show: Boolean)
    suspend fun setHistoryEnabled(enabled: Boolean)
    suspend fun setNotificationTranslationEnabled(enabled: Boolean)
    suspend fun setNotificationAllowedPackages(packages: Set<String>)
    suspend fun setNotificationShowAlert(showAlert: Boolean)
    suspend fun setNotificationFilterMode(mode: NotificationFilterMode)
    suspend fun setNotificationFilterTerms(terms: Set<String>)
}
