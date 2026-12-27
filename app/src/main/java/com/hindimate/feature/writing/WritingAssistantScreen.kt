package com.hindimate.feature.writing

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SuggestionChip
import com.hindimate.core.designsystem.component.TranslationCard
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.usecase.RunWritingAssistantUseCase
import kotlinx.coroutines.launch

@Composable
fun WritingAssistantScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPro: () -> Unit,
    viewModel: WritingAssistantViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    WritingAssistantScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onInputChanged = viewModel::onInputChanged,
        onActionSelected = viewModel::onActionSelected,
        onLanguageSelected = viewModel::onLanguageSelected,
        onApplySample = viewModel::onApplySample,
        onRun = viewModel::onRunAssistant,
        onClear = viewModel::onClear,
        onCopyText = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Writing Helper", text))
            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
        },
        onShareText = { text ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share text"))
        },
        onNavigateBack = onNavigateBack,
        onNavigateToPro = onNavigateToPro
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WritingAssistantScreenContent(
    uiState: WritingAssistantUiState,
    snackbarHostState: SnackbarHostState,
    onInputChanged: (String) -> Unit,
    onActionSelected: (WritingAction) -> Unit,
    onLanguageSelected: (IndicLanguage) -> Unit,
    onApplySample: (String, WritingAction) -> Unit,
    onRun: () -> Unit,
    onClear: () -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPro: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Writing & Tone Helper",
                subtitle = "Formal, casual & smart-reply tools (Phase 3 Foundation)",
                onNavigateBack = onNavigateBack
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    WritingAction.entries.forEach { action ->
                        SuggestionChip(
                            text = action.displayName,
                            selected = uiState.selectedAction == action,
                            onNavySurface = true,
                            onClick = { onActionSelected(action) }
                        )
                    }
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
            EditorialSectionHeader(title = "Script Target")
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                IndicLanguage.entries.forEach { lang ->
                    SuggestionChip(
                        text = lang.displayName,
                        selected = uiState.targetLanguage == lang,
                        onClick = { onLanguageSelected(lang) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            AppTextField(
                value = uiState.inputText,
                onValueChange = onInputChanged,
                label = "Enter Hinglish or Hindi message",
                placeholder = "Example: tum kal office aao",
                minLines = 3,
                maxLines = 7,
                isError = uiState.errorMessage != null,
                supportingText = uiState.errorMessage
                    ?: "${uiState.inputText.length} / ${RunWritingAssistantUseCase.MAX_INPUT_LENGTH}"
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                PrimaryButton(
                    text = uiState.selectedAction.displayName,
                    onClick = onRun,
                    enabled = uiState.inputText.isNotBlank(),
                    isLoading = uiState.isLoading,
                    leadingIcon = Icons.Filled.Edit,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Clear",
                    onClick = onClear,
                    enabled = uiState.inputText.isNotEmpty() || uiState.result != null,
                    leadingIcon = Icons.Filled.Clear
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            val result = uiState.result
            if (result != null) {
                TranslationCard(
                    title = "${result.action.displayName} Output",
                    subtitle = result.providerNote,
                    outputText = result.rewrittenText,
                    onCopyClick = { onCopyText(result.rewrittenText) },
                    onShareClick = { onShareText(result.rewrittenText) }
                )

                if (result.smartReplies.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(spacing.lg))
                    EditorialSectionHeader(title = "Suggested Replies")
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        result.smartReplies.forEach { reply ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCopyText(reply) },
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, brand.hairline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = reply,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onCopyText(reply) }) {
                                        Icon(
                                            imageVector = HindiMateIcons.ContentCopy,
                                            contentDescription = "Copy reply",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                EmptyState(
                    icon = Icons.Filled.Edit,
                    title = "Tone & Grammar Helper",
                    description = uiState.selectedAction.description
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                EditorialSectionHeader(title = "Try Samples")
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    SuggestionChip(
                        text = "तुम कल ऑफिस आओ",
                        onClick = { onApplySample("तुम कल ऑफिस आओ", WritingAction.FORMAL_TONE) }
                    )
                    SuggestionChip(
                        text = "आप कृपया काम करें।",
                        onClick = { onApplySample("आप कृपया काम करें।", WritingAction.CASUAL_TONE) }
                    )
                    SuggestionChip(
                        text = "Meeting moved to 7 PM",
                        onClick = { onApplySample("Meeting moved to 7 PM", WritingAction.SMART_REPLY) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToPro),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cloud AI Writing Upgrade (HindiMate Pro)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "View planned ₹49/mo & ₹399/yr Pro architecture and privacy rules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Icon(
                        imageVector = HindiMateIcons.ChevronRight,
                        contentDescription = "Open HindiMate Pro",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
