package com.hindimate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.app.navigation.HindiMateAppShell
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppThemeMode
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            mainViewModel.uiState.value.isLoading
        }

        enableEdgeToEdge()

        setContent {
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            HindiMateTheme(darkTheme = darkTheme) {
                if (!uiState.isLoading) {
                    HindiMateAppShell(
                        onboardingCompleted = uiState.onboardingCompleted,
                        preferences = uiState.preferences,
                        onCompleteOnboarding = mainViewModel::completeOnboarding,
                        onThemeModeChange = mainViewModel::setThemeMode,
                        onDefaultScriptModeChange = mainViewModel::setDefaultScriptMode,
                        onHapticsEnabledChange = mainViewModel::setHapticsEnabled,
                        onSoundEnabledChange = mainViewModel::setSoundEnabled,
                        onSuggestionsEnabledChange = mainViewModel::setSuggestionsEnabled,
                        onAutoCapitalizeEnabledChange = mainViewModel::setAutoCapitalizeEnabled
                    )
                }
            }
        }
    }
}
