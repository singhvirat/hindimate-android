package com.hindimate.feature.notifications

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.notifications.TransientNotificationTranslation
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotificationTranslationScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun disclosureAndTransientNotificationsRenderCorrectly() {
        var cleared = false

        composeRule.setContent {
            HindiMateTheme {
                NotificationTranslationScreenContent(
                    preferences = AppFoundationPreferences(
                        notificationTranslationEnabled = true,
                        notificationAllowedPackages = setOf("com.whatsapp")
                    ),
                    hasNotificationAccess = true,
                    hasPostPermission = true,
                    translations = listOf(
                        TransientNotificationTranslation(
                            id = 1L,
                            packageName = "com.whatsapp",
                            appName = "WhatsApp",
                            senderTitle = "Priya",
                            originalSnippet = "Meeting moved to 4 PM",
                            translatedText = "मीटिंग शाम 4 बजे कर दी गई है",
                            detectedSourceLanguage = "en",
                            receivedAt = 1_700_000_000_000L
                        )
                    ),
                    snackbarHostState = SnackbarHostState(),
                    onOpenNotificationSettings = {},
                    onRequestPostPermission = {},
                    onEnabledChange = {},
                    onShowAlertChange = {},
                    onAppAllowedChange = { _, _ -> },
                    onClearTransient = { cleared = true },
                    onCopyTranslation = {},
                    onNavigateBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Notification Access Granted").assertIsDisplayed()
        composeRule.onNodeWithText("WhatsApp • Priya").assertIsDisplayed()
        composeRule.onNodeWithText("मीटिंग शाम 4 बजे कर दी गई है").assertIsDisplayed()

        composeRule.onNodeWithText("Clear").performClick()
        assertTrue(cleared)
    }
}
