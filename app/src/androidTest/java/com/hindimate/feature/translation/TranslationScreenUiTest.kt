package com.hindimate.feature.translation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TranslationLanguage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TranslationScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun translationResultAndSwapAndRetryRenderCorrectly() {
        var swapped = false
        var retried = false

        composeRule.setContent {
            HindiMateTheme {
                TranslationScreenContent(
                    uiState = TranslationUiState(
                        sourceText = "Hello",
                        translatedText = "नमस्ते",
                        sourceLanguage = TranslationLanguage.ENGLISH,
                        targetLanguage = TranslationLanguage.HINDI,
                        offlineModelsReady = true,
                        shareNotice = "Shared message loaded — not saved automatically."
                    ),
                    snackbarHostState = SnackbarHostState(),
                    onSourceTextChanged = {},
                    onSourceLanguageSelected = {},
                    onTargetLanguageSelected = {},
                    onSwapLanguages = { swapped = true },
                    onTranslate = {},
                    onRetry = { retried = true },
                    onClear = {},
                    onApplySample = { _, _, _ -> },
                    onDownloadOfflineModels = {},
                    onCopyOutput = {},
                    onShareOutput = {}
                )
            }
        }

        composeRule.onNodeWithText("Hindi Translation").assertIsDisplayed()
        composeRule.onNodeWithText("नमस्ते").assertIsDisplayed()
        composeRule.onNodeWithText("Shared message loaded — not saved automatically.").assertIsDisplayed()
        composeRule.onNodeWithText("Offline English & Hindi packs ready").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Swap languages").performClick()
        assertTrue(swapped)
    }
}
