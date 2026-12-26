package com.hindimate.feature.privacy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.notifications.NotificationPermissionHelper
import kotlinx.coroutines.launch

@Composable
fun PrivacyScreen(
    historyEnabled: Boolean,
    onHistoryEnabledChange: (Boolean) -> Unit,
    onNavigateToNotificationTranslation: () -> Unit,
    onNavigateBack: () -> Unit,
    learnedWordCount: Int = 0,
    onClearAdaptiveWordSelections: () -> Unit = {},
    viewModel: PrivacyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var notificationAccessGranted by remember {
        mutableStateOf(NotificationPermissionHelper.isNotificationAccessGranted(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationAccessGranted = NotificationPermissionHelper.isNotificationAccessGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.message) {
        val msg = uiState.message
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    PrivacyScreenContent(
        uiState = uiState,
        historyEnabled = historyEnabled,
        learnedWordCount = learnedWordCount,
        notificationAccessGranted = notificationAccessGranted,
        snackbarHostState = snackbarHostState,
        onHistoryEnabledChange = onHistoryEnabledChange,
        onClearAdaptiveWordSelections = {
            onClearAdaptiveWordSelections()
            scope.launch {
                snackbarHostState.showSnackbar("Cleared learned keyboard word rankings")
            }
        },
        onDeleteAllHistory = viewModel::onDeleteAllHistory,
        onNavigateToNotificationTranslation = onNavigateToNotificationTranslation,
        onNavigateBack = onNavigateBack
    )
}

@Composable
internal fun PrivacyScreenContent(
    uiState: PrivacyUiState,
    historyEnabled: Boolean,
    notificationAccessGranted: Boolean,
    snackbarHostState: SnackbarHostState,
    onHistoryEnabledChange: (Boolean) -> Unit,
    onDeleteAllHistory: () -> Unit,
    onNavigateToNotificationTranslation: () -> Unit,
    onNavigateBack: () -> Unit,
    learnedWordCount: Int = 0,
    onClearAdaptiveWordSelections: () -> Unit = {}
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand
    var showConfirmDelete by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = { Text("HindiMate Privacy Policy") },
            text = {
                Text(
                    "• Keyboard Privacy: HindiMate never logs raw keystrokes, never captures password/PIN fields, and never transmits keyboard typing.\n\n" +
                        "• Offline Transliteration: Hinglish-to-Hindi suggestions run locally on your device.\n\n" +
                        "• Translation: Runs on-device via Google ML Kit. Internet is used only once to download offline English/Hindi language packs (~30 MB).\n\n" +
                        "• Shared & Notification Text: Translated in memory only and never auto-saved.\n\n" +
                        "• Optional History: Local translation history is stored only on your device and can be deleted anytime."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyPolicyDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Delete all history?") },
            text = { Text("This will remove all ${uiState.savedHistoryCount} saved translation entries from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDelete = false
                        onDeleteAllHistory()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Privacy & Data Safety",
                subtitle = "On-device first • Zero tracking",
                onNavigateBack = onNavigateBack
            )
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
            EditorialSectionHeader(title = "Privacy Guarantees")
            Spacer(modifier = Modifier.height(spacing.xs))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column {
                    SettingsItem(
                        title = "No Password or Sensitive Field Capture",
                        subtitle = "HindiMate detects password and private fields and disables learning and suggestions.",
                        icon = HindiMateIcons.Security
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "Zero Raw Keystroke Logging",
                        subtitle = "What you type on the keyboard is never stored or uploaded."
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "On-Device First",
                        subtitle = "Transliteration runs offline. Translation runs on-device via Google ML Kit (internet is used only once to download offline language packs)."
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "Shared Messages Never Auto-Saved",
                        subtitle = "Text shared via Android Share is translated in memory only."
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            EditorialSectionHeader(title = "Controls & Permissions")
            Spacer(modifier = Modifier.height(spacing.xs))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column {
                    SettingsItem(
                        title = "Notification Access Permission",
                        subtitle = if (notificationAccessGranted) {
                            "Granted • Optional memory-only notification translation"
                        } else {
                            "Disabled • HindiMate cannot read notifications"
                        },
                        icon = Icons.Filled.Notifications,
                        onClick = onNavigateToNotificationTranslation
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "Save Translation History",
                        subtitle = "Currently storing ${uiState.savedHistoryCount} local translation(s)",
                        checked = historyEnabled,
                        onCheckedChange = onHistoryEnabledChange
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "Privacy Policy",
                        subtitle = "Read how HindiMate handles your data",
                        icon = HindiMateIcons.Description,
                        onClick = { showPrivacyPolicyDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            SecondaryButton(
                text = "Delete All Translation History (${uiState.savedHistoryCount})",
                onClick = { showConfirmDelete = true },
                enabled = uiState.savedHistoryCount > 0,
                leadingIcon = HindiMateIcons.DeleteSweep,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            SecondaryButton(
                text = "Reset Learned Keyboard Words ($learnedWordCount)",
                onClick = onClearAdaptiveWordSelections,
                enabled = learnedWordCount > 0,
                leadingIcon = HindiMateIcons.DeleteSweep,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            Text(
                text = "HindiMate never uses AccessibilityService to read your messages.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
