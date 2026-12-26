package com.hindimate.feature.history

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TranslationHistoryItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun historyItemsRenderAndDeleteAndClearConfirmationWork() {
        var deletedId = -1L
        var cleared = false

        composeRule.setContent {
            HindiMateTheme {
                HistoryScreenContent(
                    uiState = HistoryUiState(
                        items = listOf(
                            TranslationHistoryItem(
                                id = 42L,
                                sourceText = "Hello",
                                translatedText = "नमस्ते",
                                sourceLanguage = "en",
                                targetLanguage = "hi",
                                createdAt = 1_700_000_000_000L
                            )
                        )
                    ),
                    historyEnabled = true,
                    snackbarHostState = SnackbarHostState(),
                    onHistoryEnabledChange = {},
                    onSearchQueryChanged = {},
                    onDeleteItem = { deletedId = it },
                    onClearAll = { cleared = true },
                    onCopyItem = {},
                    onNavigateBack = {}
                )
            }
        }

        composeRule.onNodeWithText("English → Hindi").assertIsDisplayed()
        composeRule.onNodeWithText("नमस्ते").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Delete translation").performClick()
        assertEquals(42L, deletedId)

        composeRule.onNodeWithContentDescription("Clear all history").performClick()
        composeRule.onNodeWithText("Clear All").performClick()
        assertTrue(cleared)
    }
}
