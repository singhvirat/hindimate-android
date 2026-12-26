package com.hindimate.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hindimate.app.navigation.HindiMateAppShell
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppThemeMode
import org.junit.Rule
import org.junit.Test

class HindiMateShellUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboardingNavigatesToHomeAndBottomTabsWork() {
        composeRule.setContent {
            HindiMateTheme {
                HindiMateAppShell(
                    onboardingCompleted = false,
                    preferences = AppFoundationPreferences(themeMode = AppThemeMode.LIGHT),
                    onCompleteOnboarding = {},
                    onThemeModeChange = {}
                )
            }
        }

        composeRule.onNodeWithText("Explore App First").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Namaste 🙏").assertIsDisplayed()

        composeRule.onNodeWithText("Hinglish").performClick()
        composeRule.onNodeWithText("Hinglish → Hindi").assertIsDisplayed()

        composeRule.onNodeWithText("Translate").performClick()
        composeRule.onNodeWithText("Auto-detect").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("App & Keyboard Theme").assertIsDisplayed()
    }
}
