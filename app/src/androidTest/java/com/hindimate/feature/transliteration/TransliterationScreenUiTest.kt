package com.hindimate.feature.transliteration

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TransliterationSuggestion
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransliterationScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun suggestionsAndOutputCardRenderAndRespondToSelection() {
        var selectedIdx = -1
        composeRule.setContent {
            HindiMateTheme {
                TransliterationScreenContent(
                    uiState = TransliterationUiState(
                        inputText = "namaste",
                        outputText = "नमस्ते",
                        suggestions = listOf(
                            TransliterationSuggestion("namaste", "नमस्ते", 0.96f),
                            TransliterationSuggestion("namaste", "नमसते", 0.72f)
                        ),
                        selectedSuggestionIndex = 0
                    ),
                    snackbarHostState = SnackbarHostState(),
                    onInputChanged = {},
                    onScriptModeChanged = {},
                    onSuggestionSelected = { selectedIdx = it },
                    onConvertNow = {},
                    onClear = {},
                    onApplySample = {},
                    onCopyOutput = {},
                    onShareOutput = {}
                )
            }
        }

        composeRule.onNodeWithText("Hindi Output (Offline)").assertIsDisplayed()
        composeRule.onNodeWithText("नमसते").assertIsDisplayed().performClick()
        assertEquals(1, selectedIdx)
    }
}
