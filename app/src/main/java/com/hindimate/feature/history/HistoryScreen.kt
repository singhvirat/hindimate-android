package com.hindimate.feature.history

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationLanguage
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(
    historyEnabled: Boolean,
    onHistoryEnabledChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    HistoryScreenContent(
        uiState = uiState,
        historyEnabled = historyEnabled,
        snackbarHostState = snackbarHostState,
        onHistoryEnabledChange = onHistoryEnabledChange,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onDeleteItem = viewModel::onDeleteItem,
        onClearAll = viewModel::onClearAll,
        onCopyItem = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate History", text))
            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
        },
        onNavigateBack = onNavigateBack
    )
}

@Composable
internal fun HistoryScreenContent(
    uiState: HistoryUiState,
    historyEnabled: Boolean,
    snackbarHostState: SnackbarHostState,
    onHistoryEnabledChange: (Boolean) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onCopyItem: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear translation history?") },
            text = { Text("All saved translations on this device will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    }
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Translation History",
                subtitle = "${uiState.items.size} saved entries",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.items.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear all history",
                                tint = brand.onHero
                            )
                        }
                    }
                }
            ) {
                AppTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = "Search saved translations...",
                    singleLine = true,
                    onNavySurface = true
                )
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
                .navigationBarsPadding()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                SettingsItem(
                    title = "Save Manual Translations",
                    subtitle = if (historyEnabled) {
                        "Enabled • Shared messages are never auto-saved"
                    } else {
                        "Paused • New translations won't be stored"
                    },
                    checked = historyEnabled,
                    onCheckedChange = onHistoryEnabledChange
                )
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs)
                )
            }

            if (uiState.items.isEmpty()) {
                EmptyState(
                    icon = if (uiState.searchQuery.isNotBlank()) Icons.Filled.Search else Icons.Filled.History,
                    title = if (uiState.searchQuery.isNotBlank()) {
                        "No matching translations"
                    } else {
                        "No translation history"
                    },
                    description = if (uiState.searchQuery.isNotBlank()) {
                        "Try a different search keyword."
                    } else {
                        "Your manual translations will appear here when history storage is enabled."
                    },
                    modifier = Modifier.padding(spacing.md)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    items(uiState.items, key = { it.id }) { item ->
                        HistoryItemCard(
                            item = item,
                            onCopy = { onCopyItem(item.translatedText) },
                            onDelete = { onDeleteItem(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    item: TranslationHistoryItem,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val sourceLabel = TranslationLanguage.fromCode(item.sourceLanguage)?.displayName
        ?: item.sourceLanguage.uppercase()
    val targetLabel = TranslationLanguage.fromCode(item.targetLanguage)?.displayName
        ?: item.targetLanguage.uppercase()
    val formattedDate = remember(item.createdAt) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(item.createdAt))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, HindiMateTheme.brand.hairline)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$sourceLabel → $targetLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy translation",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete translation",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            HorizontalDivider(color = HindiMateTheme.brand.hairline)
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = item.sourceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
