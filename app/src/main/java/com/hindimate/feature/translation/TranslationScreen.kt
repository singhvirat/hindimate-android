package com.hindimate.feature.translation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.app.share.SharedTextEvent
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.CobaltSquareBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.LanguageSelector
import com.hindimate.core.designsystem.component.LoadingIndicator
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SuggestionChip
import com.hindimate.core.designsystem.component.TranslationCard
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.usecase.TranslateTextUseCase
import kotlinx.coroutines.launch

@Composable
fun TranslationScreen(
    pendingShareEvent: SharedTextEvent? = null,
    onConsumeShareEvent: (Long) -> Unit = {},
    viewModel: TranslationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pendingShareEvent?.id) {
        if (pendingShareEvent != null) {
            viewModel.onSharedTextReceived(pendingShareEvent)
            onConsumeShareEvent(pendingShareEvent.id)
        }
    }

    TranslationScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSourceTextChanged = viewModel::onSourceTextChanged,
        onSourceLanguageSelected = viewModel::onSourceLanguageSelected,
        onTargetLanguageSelected = viewModel::onTargetLanguageSelected,
        onSwapLanguages = viewModel::onSwapLanguages,
        onTranslate = viewModel::onTranslate,
        onRetry = viewModel::onRetry,
        onClear = viewModel::onClear,
        onApplySample = viewModel::onApplySample,
        onDownloadOfflineModels = viewModel::onDownloadOfflineModels,
        onCopyOutput = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Translation", text))
            scope.launch { snackbarHostState.showSnackbar("Translation copied to clipboard") }
        },
        onShareOutput = { text ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share translation"))
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TranslationScreenContent(
    uiState: TranslationUiState,
    snackbarHostState: SnackbarHostState,
    onSourceTextChanged: (String) -> Unit,
    onSourceLanguageSelected: (TranslationLanguage) -> Unit,
    onTargetLanguageSelected: (TranslationLanguage) -> Unit,
    onSwapLanguages: () -> Unit,
    onTranslate: () -> Unit,
    onRetry: () -> Unit,
    onClear: () -> Unit,
    onApplySample: (String, TranslationLanguage, TranslationLanguage) -> Unit,
    onDownloadOfflineModels: () -> Unit,
    onCopyOutput: (String) -> Unit,
    onShareOutput: (String) -> Unit
) {
    val spacing = HindiMateTheme.spacing
    var showSourceMenu by remember { mutableStateOf(false) }
    var showTargetMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Translate",
                subtitle = "On-device English ↔ Hindi"
            ) {
                Column {
                    LanguageSelector(
                        sourceLabel = uiState.sourceLanguage.displayName,
                        targetLabel = uiState.targetLanguage.displayName,
                        onSwapClick = onSwapLanguages,
                        onNavySurface = true,
                        onSourceClick = { showSourceMenu = true },
                        onTargetClick = { showTargetMenu = true }
                    )

                    DropdownMenu(
                        expanded = showSourceMenu,
                        onDismissRequest = { showSourceMenu = false }
                    ) {
                        TranslationLanguage.selectableSources.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.displayName) },
                                onClick = {
                                    showSourceMenu = false
                                    onSourceLanguageSelected(lang)
                                }
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showTargetMenu,
                        onDismissRequest = { showTargetMenu = false }
                    ) {
                        TranslationLanguage.selectableTargets.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.displayName) },
                                onClick = {
                                    showTargetMenu = false
                                    onTargetLanguageSelected(lang)
                                }
                            )
                        }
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
            if (uiState.shareNotice != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CobaltSquareBadge(
                            icon = Icons.Filled.Share,
                            size = 32.dp
                        )
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text(
                            text = uiState.shareNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(spacing.md))
            }

            AppTextField(
                value = uiState.sourceText,
                onValueChange = onSourceTextChanged,
                label = when (uiState.sourceLanguage) {
                    TranslationLanguage.AUTO -> "Enter English or Hindi text"
                    else -> "Enter ${uiState.sourceLanguage.displayName} text"
                },
                placeholder = if (uiState.targetLanguage == TranslationLanguage.HINDI) {
                    "Example: I will reach home by 7 PM."
                } else {
                    "उदाहरण: मैं शाम 7 बजे तक घर पहुँच जाऊँगा।"
                },
                minLines = 4,
                maxLines = 8,
                supportingText = "${uiState.sourceText.length} / ${TranslateTextUseCase.MAX_INPUT_LENGTH}"
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                PrimaryButton(
                    text = "Translate",
                    onClick = onTranslate,
                    enabled = uiState.sourceText.isNotBlank() && !uiState.isDownloadingModels,
                    isLoading = uiState.isLoading,
                    leadingIcon = HindiMateIcons.Translate,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Clear",
                    onClick = onClear,
                    enabled = uiState.sourceText.isNotEmpty() || uiState.translatedText.isNotEmpty(),
                    leadingIcon = Icons.Filled.Clear
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading -> {
                    val loadingMsg = if (uiState.offlineModelsReady == false) {
                        "Downloading offline language pack (~30 MB on first use) and translating..."
                    } else {
                        "Translating on-device..."
                    }
                    LoadingIndicator(message = loadingMsg)
                }

                uiState.errorMessage != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(spacing.md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = HindiMateIcons.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(spacing.xs))
                                Text(
                                    text = "Translation unavailable",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(spacing.xs))
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(spacing.sm))
                            SecondaryButton(
                                text = "Retry",
                                onClick = onRetry,
                                leadingIcon = Icons.Filled.Refresh
                            )
                        }
                    }
                }

                uiState.translatedText.isNotBlank() -> {
                    val subtitle = buildString {
                        if (uiState.detectedSourceLanguage != null) {
                            append("Detected: ${uiState.detectedSourceLanguage.displayName} • ")
                        }
                        append("Target: ${uiState.targetLanguage.displayName}")
                    }
                    TranslationCard(
                        title = "${uiState.targetLanguage.displayName} Translation",
                        subtitle = subtitle,
                        outputText = uiState.translatedText,
                        onCopyClick = { onCopyOutput(uiState.translatedText) },
                        onShareClick = { onShareOutput(uiState.translatedText) }
                    )
                }

                else -> {
                    EmptyState(
                        icon = HindiMateIcons.Translate,
                        title = "Instant English ↔ Hindi Translation",
                        description = "Works on-device and offline once language packs are downloaded."
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    EditorialSectionHeader(title = "Sample Phrases")
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        SAMPLE_TRANSLATIONS.forEach { sample ->
                            SuggestionChip(
                                text = sample.text,
                                onClick = { onApplySample(sample.text, sample.source, sample.target) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            OfflineModelBanner(
                sourceLanguage = uiState.sourceLanguage,
                targetLanguage = uiState.targetLanguage,
                offlineModelsReady = uiState.offlineModelsReady,
                isDownloading = uiState.isDownloadingModels,
                onDownloadClick = onDownloadOfflineModels
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = "On-device translation powered by Google ML Kit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OfflineModelBanner(
    sourceLanguage: TranslationLanguage,
    targetLanguage: TranslationLanguage,
    offlineModelsReady: Boolean?,
    isDownloading: Boolean,
    onDownloadClick: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val effectiveSource = if (sourceLanguage == TranslationLanguage.AUTO) {
        if (targetLanguage == TranslationLanguage.ENGLISH) {
            TranslationLanguage.HINDI
        } else {
            TranslationLanguage.ENGLISH
        }
    } else {
        sourceLanguage
    }
    val isEnglishHindiPair =
        (effectiveSource == TranslationLanguage.ENGLISH && targetLanguage == TranslationLanguage.HINDI) ||
            (effectiveSource == TranslationLanguage.HINDI && targetLanguage == TranslationLanguage.ENGLISH)
    val pairLabel = if (isEnglishHindiPair) {
        "English & Hindi"
    } else {
        "${effectiveSource.displayName} & ${targetLanguage.displayName}"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, HindiMateTheme.brand.hairline)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CobaltSquareBadge(
                    icon = if (offlineModelsReady == true) {
                        Icons.Filled.CheckCircle
                    } else {
                        HindiMateIcons.CloudDownload
                    },
                    size = 36.dp,
                    containerColor = if (offlineModelsReady == true) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (offlineModelsReady == true) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                Spacer(modifier = Modifier.width(spacing.sm))
                Text(
                    text = when (offlineModelsReady) {
                        true -> "Offline $pairLabel packs ready"
                        false -> "Offline $pairLabel packs not downloaded yet"
                        null -> "Checking offline translation packs..."
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (offlineModelsReady == false) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = "Download once (~30 MB) so $pairLabel translation works without internet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                SecondaryButton(
                    text = if (isDownloading) "Downloading..." else "Download Offline Packs",
                    onClick = onDownloadClick,
                    enabled = !isDownloading,
                    leadingIcon = HindiMateIcons.CloudDownload,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private data class SampleTranslation(
    val text: String,
    val source: TranslationLanguage,
    val target: TranslationLanguage
)

private val SAMPLE_TRANSLATIONS = listOf(
    SampleTranslation(
        text = "I will reach home by 7 PM.",
        source = TranslationLanguage.ENGLISH,
        target = TranslationLanguage.HINDI
    ),
    SampleTranslation(
        text = "Please call me when you are free.",
        source = TranslationLanguage.ENGLISH,
        target = TranslationLanguage.HINDI
    ),
    SampleTranslation(
        text = "मैं शाम 7 बजे तक घर पहुँच जाऊँगा।",
        source = TranslationLanguage.HINDI,
        target = TranslationLanguage.ENGLISH
    )
)
