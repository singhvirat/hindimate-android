package com.hindimate.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.NotificationFilterMode
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.notifications.SupportedNotificationApps
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hindimate_preferences"
)

@Singleton
class DataStoreAppPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : AppPreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEFAULT_SCRIPT_MODE = stringPreferencesKey("default_script_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SUGGESTIONS_ENABLED = booleanPreferencesKey("suggestions_enabled")
        val AUTO_CAPITALIZE_ENABLED = booleanPreferencesKey("auto_capitalize_enabled")
        val KEYBOARD_HEIGHT_MODE = stringPreferencesKey("keyboard_height_mode")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val HISTORY_ENABLED = booleanPreferencesKey("history_enabled")
        val NOTIFICATION_TRANSLATION_ENABLED = booleanPreferencesKey("notification_translation_enabled")
        val NOTIFICATION_ALLOWED_PACKAGES = stringSetPreferencesKey("notification_allowed_packages")
        val NOTIFICATION_SHOW_ALERT = booleanPreferencesKey("notification_show_alert")
        val NOTIFICATION_FILTER_MODE = stringPreferencesKey("notification_filter_mode")
        val NOTIFICATION_FILTER_TERMS = stringSetPreferencesKey("notification_filter_terms")
    }

    override val foundationPreferences: Flow<AppFoundationPreferences> =
        context.appPreferencesDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                val themeName = prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
                val themeMode = runCatching { AppThemeMode.valueOf(themeName) }
                    .getOrDefault(AppThemeMode.SYSTEM)
                val scriptName = prefs[Keys.DEFAULT_SCRIPT_MODE] ?: InputScriptMode.HINGLISH_TO_HINDI.name
                val scriptMode = runCatching { InputScriptMode.valueOf(scriptName) }
                    .getOrDefault(InputScriptMode.HINGLISH_TO_HINDI)
                val heightName = prefs[Keys.KEYBOARD_HEIGHT_MODE] ?: KeyboardHeightMode.NORMAL.name
                val heightMode = runCatching { KeyboardHeightMode.valueOf(heightName) }
                    .getOrDefault(KeyboardHeightMode.NORMAL)
                val filterModeName = prefs[Keys.NOTIFICATION_FILTER_MODE] ?: NotificationFilterMode.ALL.name
                val filterMode = runCatching { NotificationFilterMode.valueOf(filterModeName) }
                    .getOrDefault(NotificationFilterMode.ALL)

                AppFoundationPreferences(
                    themeMode = themeMode,
                    onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                    defaultScriptMode = scriptMode,
                    hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                    soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
                    suggestionsEnabled = prefs[Keys.SUGGESTIONS_ENABLED] ?: true,
                    autoCapitalizeEnabled = prefs[Keys.AUTO_CAPITALIZE_ENABLED] ?: true,
                    keyboardHeightMode = heightMode,
                    showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: false,
                    historyEnabled = prefs[Keys.HISTORY_ENABLED] ?: true,
                    notificationTranslationEnabled = prefs[Keys.NOTIFICATION_TRANSLATION_ENABLED] ?: false,
                    notificationAllowedPackages = prefs[Keys.NOTIFICATION_ALLOWED_PACKAGES]
                        ?: SupportedNotificationApps.defaultAllowedPackages,
                    notificationShowAlert = prefs[Keys.NOTIFICATION_SHOW_ALERT] ?: true,
                    notificationFilterMode = filterMode,
                    notificationFilterTerms = prefs[Keys.NOTIFICATION_FILTER_TERMS] ?: emptySet()
                )
            }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.appPreferencesDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun setDefaultScriptMode(mode: InputScriptMode) {
        context.appPreferencesDataStore.edit { it[Keys.DEFAULT_SCRIPT_MODE] = mode.name }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    override suspend fun setSuggestionsEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.SUGGESTIONS_ENABLED] = enabled }
    }

    override suspend fun setAutoCapitalizeEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.AUTO_CAPITALIZE_ENABLED] = enabled }
    }

    override suspend fun setKeyboardHeightMode(mode: KeyboardHeightMode) {
        context.appPreferencesDataStore.edit { it[Keys.KEYBOARD_HEIGHT_MODE] = mode.name }
    }

    override suspend fun setShowNumberRow(show: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = show }
    }

    override suspend fun setHistoryEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.HISTORY_ENABLED] = enabled }
    }

    override suspend fun setNotificationTranslationEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.NOTIFICATION_TRANSLATION_ENABLED] = enabled }
    }

    override suspend fun setNotificationAllowedPackages(packages: Set<String>) {
        context.appPreferencesDataStore.edit { it[Keys.NOTIFICATION_ALLOWED_PACKAGES] = packages }
    }

    override suspend fun setNotificationShowAlert(showAlert: Boolean) {
        context.appPreferencesDataStore.edit { it[Keys.NOTIFICATION_SHOW_ALERT] = showAlert }
    }

    override suspend fun setNotificationFilterMode(mode: NotificationFilterMode) {
        context.appPreferencesDataStore.edit { it[Keys.NOTIFICATION_FILTER_MODE] = mode.name }
    }

    override suspend fun setNotificationFilterTerms(terms: Set<String>) {
        context.appPreferencesDataStore.edit { it[Keys.NOTIFICATION_FILTER_TERMS] = terms }
    }
}
