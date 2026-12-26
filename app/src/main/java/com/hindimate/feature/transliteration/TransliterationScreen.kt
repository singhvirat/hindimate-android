package com.hindimate.feature.transliteration

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.LoadingIndicator
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SuggestionChip
import com.hindimate.core.designsystem.component.TranslationCard
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.InputScriptMode
import kotlinx.coroutines.launch

@Composable
fun TransliterationScreen(
    viewModel: TransliterationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    TransliterationScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onInputChanged = viewModel::onInputChanged,
        onScriptModeChanged = viewModel::onScriptModeChanged,
        onSuggestionSelected = viewModel::onSuggestionSelected,
        onConvertNow = viewModel::onConvertNow,
        onClear = viewModel::onClear,
        onApplySample = viewModel::onApplySample,
        onCopyOutput = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Transliteration", text))
            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
        },
        onShareOutput = { text ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Hindi text"))
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TransliterationScreenContent(
    uiState: TransliterationUiState,
    snackbarHostState: SnackbarHostState,
    onInputChanged: (String) -> Unit,
    onScriptModeChanged: (InputScriptMode) -> Unit,
    onSuggestionSelected: (Int) -> Unit,
    onConvertNow: () -> Unit,
    onClear: () -> Unit,
    onApplySample: (String) -> Unit,
    onCopyOutput: (String) -> Unit,
    onShareOutput: (String) -> Unit
) {
    val spacing = HindiMateTheme.spacing

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Hinglish → Hindi",
                subtitle = "Offline Devanagari transliteration"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    SuggestionChip(
                        text = "Hindi (Devanagari)",
                        selected = uiState.scriptMode == InputScriptMode.HINGLISH_TO_HINDI,
                        onNavySurface = true,
                        onClick = { onScriptModeChanged(InputScriptMode.HINGLISH_TO_HINDI) }
                    )
                    SuggestionChip(
                        text = "English",
                        selected = uiState.scriptMode == InputScriptMode.ENGLISH,
                        onNavySurface = true,
                        onClick = { onScriptModeChanged(InputScriptMode.ENGLISH) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            AppTextField(
                value = uiState.inputText,
                onValueChange = onInputChanged,
                label = "Type in Hinglish",
                placeholder = "Example: namaste, aap kaise ho",
                minLines = 3,
                maxLines = 7,
                isError = uiState.errorMessage != null,
                supportingText = uiState.errorMessage
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                PrimaryButton(
                    text = "Convert",
                    onClick = onConvertNow,
                    enabled = uiState.inputText.isNotBlank(),
                    isLoading = uiState.isLoading,
                    leadingIcon = Icons.Filled.Translate,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Clear",
                    onClick = onClear,
                    enabled = uiState.inputText.isNotEmpty() || uiState.outputText.isNotEmpty(),
                    leadingIcon = Icons.Filled.Clear
                )
            }

            if (uiState.suggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(spacing.lg))
                EditorialSectionHeader(title = "Suggestions")
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    uiState.suggestions.forEachIndexed { index, suggestion ->
                        SuggestionChip(
                            text = suggestion.converted,
                            selected = index == uiState.selectedSuggestionIndex,
                            onClick = { onSuggestionSelected(index) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading && uiState.outputText.isBlank() -> {
                    LoadingIndicator(message = "Converting to Hindi...")
                }
                uiState.outputText.isNotBlank() -> {
                    TranslationCard(
                        title = if (uiState.scriptMode == InputScriptMode.HINGLISH_TO_HINDI) {
                            "Hindi Output (Offline)"
                        } else {
                            "English Output"
                        },
                        subtitle = "Tap Copy or Share to use anywhere",
                        outputText = uiState.outputText,
                        onCopyClick = { onCopyOutput(uiState.outputText) },
                        onShareClick = { onShareOutput(uiState.outputText) }
                    )
                }
                else -> {
                    EmptyState(
                        icon = Icons.Filled.Keyboard,
                        title = "Type Hinglish naturally",
                        description = "Try a sample below to test offline Devanagari conversion and mixed English preservation."
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    EditorialSectionHeader(title = "Try Samples")
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        SAMPLE_PHRASES.forEach { sample ->
                            SuggestionChip(
                                text = sample,
                                onClick = { onApplySample(sample) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private val SAMPLE_PHRASES = listOf(
    "namaste",
    "aap kaise ho",
    "mujhe ghar jana hai",
    "Main office ja raha hoon, please call me later."
)
