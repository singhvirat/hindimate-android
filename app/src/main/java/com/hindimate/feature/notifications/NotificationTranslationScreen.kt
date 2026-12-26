package com.hindimate.feature.notifications

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.CobaltSquareBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.component.SuggestionChip
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.NotificationFilterMode
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.notifications.NotificationPermissionHelper
import com.hindimate.notifications.SupportedNotificationApps
import com.hindimate.notifications.TransientNotificationTranslation
import kotlinx.coroutines.launch

@Composable
fun NotificationTranslationScreen(
    preferences: AppFoundationPreferences,
    onEnabledChange: (Boolean) -> Unit,
    onAppAllowedChange: (String, Boolean) -> Unit,
    onShowAlertChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    onFilterModeChange: (NotificationFilterMode) -> Unit = {},
    onAddFilterTerm: (String) -> Unit = {},
    onRemoveFilterTerm: (String) -> Unit = {},
    viewModel: NotificationTranslationViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val recentSenders by viewModel.recentSenders.collectAsStateWithLifecycle()
    val lastDiagnostic by viewModel.lastDiagnostic.collectAsStateWithLifecycle()
    val offlineModelsReady by viewModel.offlineModelsReady.collectAsStateWithLifecycle()
    val isDownloadingModels by viewModel.isDownloadingModels.collectAsStateWithLifecycle()
    val downloadError by viewModel.downloadError.collectAsStateWithLifecycle()
    val quickReplyState by viewModel.quickReplyState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var hasNotificationAccess by remember {
        mutableStateOf(NotificationPermissionHelper.isNotificationAccessGranted(context))
    }
    var hasPostPermission by remember {
        mutableStateOf(NotificationPermissionHelper.isPostNotificationGranted(context))
    }

    val postPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPostPermission = granted
        if (granted) {
            onShowAlertChange(true)
        }
    }

    LaunchedEffect(hasNotificationAccess) {
        if (hasNotificationAccess) {
            NotificationPermissionHelper.requestListenerRebind(context)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = NotificationPermissionHelper.isNotificationAccessGranted(context)
                hasPostPermission = NotificationPermissionHelper.isPostNotificationGranted(context)
                if (hasNotificationAccess) {
                    NotificationPermissionHelper.requestListenerRebind(context)
                }
                viewModel.refreshOfflineModelStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    NotificationTranslationScreenContent(
        preferences = preferences,
        hasNotificationAccess = hasNotificationAccess,
        hasPostPermission = hasPostPermission,
        translations = translations,
        recentSenders = recentSenders,
        offlineModelsReady = offlineModelsReady,
        isDownloadingModels = isDownloadingModels,
        diagnosticMessage = downloadError ?: lastDiagnostic,
        snackbarHostState = snackbarHostState,
        onOpenNotificationSettings = {
            context.startActivity(NotificationPermissionHelper.createNotificationSettingsIntent())
        },
        onRequestPostPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onDownloadOfflineModels = viewModel::onDownloadOfflineModels,
        onEnabledChange = { enabled ->
            if (!enabled) {
                viewModel.onClearTransientTranslations()
            } else if (!hasPostPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            onEnabledChange(enabled)
        },
        onShowAlertChange = { wantShow ->
            if (wantShow && !hasPostPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onShowAlertChange(wantShow)
            }
        },
        onAppAllowedChange = onAppAllowedChange,
        onFilterModeChange = onFilterModeChange,
        onAddFilterTerm = onAddFilterTerm,
        onRemoveFilterTerm = onRemoveFilterTerm,
        onClearTransient = viewModel::onClearTransientTranslations,
        onCopyTranslation = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Notification Translation", text))
            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
        },
        quickReplyState = quickReplyState,
        onOpenQuickReply = { item ->
            viewModel.openQuickReply(item, preferences.indicLanguage)
        },
        onCloseQuickReply = viewModel::closeQuickReply,
        onQuickReplyDraftChanged = viewModel::onQuickReplyDraftChanged,
        onQuickReplyModeChanged = viewModel::onQuickReplyModeChanged,
        onQuickReplyLanguageChanged = viewModel::onQuickReplyLanguageChanged,
        onQuickReplyTemplateSelected = viewModel::onQuickReplyTemplateSelected,
        onPrepareQuickReply = viewModel::prepareQuickReply,
        onCopyQuickReply = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Quick Reply", text))
            viewModel.closeQuickReply()
            scope.launch { snackbarHostState.showSnackbar("Reply copied — paste it in your chat app") }
        },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NotificationTranslationScreenContent(
    preferences: AppFoundationPreferences,
    hasNotificationAccess: Boolean,
    hasPostPermission: Boolean,
    translations: List<TransientNotificationTranslation>,
    snackbarHostState: SnackbarHostState,
    onOpenNotificationSettings: () -> Unit,
    onRequestPostPermission: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onShowAlertChange: (Boolean) -> Unit,
    onAppAllowedChange: (String, Boolean) -> Unit,
    onClearTransient: () -> Unit,
    onCopyTranslation: (String) -> Unit,
    onNavigateBack: () -> Unit,
    recentSenders: List<String> = emptyList(),
    offlineModelsReady: Boolean? = true,
    isDownloadingModels: Boolean = false,
    diagnosticMessage: String? = null,
    onDownloadOfflineModels: () -> Unit = {},
    onFilterModeChange: (NotificationFilterMode) -> Unit = {},
    onAddFilterTerm: (String) -> Unit = {},
    onRemoveFilterTerm: (String) -> Unit = {},
    quickReplyState: QuickReplyUiState = QuickReplyUiState(),
    onOpenQuickReply: (TransientNotificationTranslation) -> Unit = {},
    onCloseQuickReply: () -> Unit = {},
    onQuickReplyDraftChanged: (String) -> Unit = {},
    onQuickReplyModeChanged: (QuickReplyMode) -> Unit = {},
    onQuickReplyLanguageChanged: (IndicLanguage) -> Unit = {},
    onQuickReplyTemplateSelected: (String) -> Unit = {},
    onPrepareQuickReply: () -> Unit = {},
    onCopyQuickReply: (String) -> Unit = {}
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand
    var filterInput by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Notification Translation",
                subtitle = "Opt-in memory-only incoming message preview",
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
            // Permission Status & Explicit Disclosure Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column(modifier = Modifier.padding(spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CobaltSquareBadge(
                            icon = if (hasNotificationAccess) {
                                Icons.Filled.CheckCircle
                            } else {
                                HindiMateIcons.NotificationsOff
                            },
                            size = 40.dp,
                            containerColor = if (hasNotificationAccess) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = if (hasNotificationAccess) {
                                MaterialTheme.colorScheme.onTertiary
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        )
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text(
                            text = if (hasNotificationAccess) {
                                "Notification Access Granted"
                            } else {
                                "Notification Access Disabled"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.sm))
                    Text(
                        text = "When enabled, HindiMate reads notification text only from the apps you select below, translates it on-device in memory, and posts a silent Hindi translation notification right below it (Android does not allow editing WhatsApp's notification directly).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                    PrimaryButton(
                        text = if (hasNotificationAccess) {
                            "Manage Notification Access"
                        } else {
                            "Grant Notification Access"
                        },
                        onClick = onOpenNotificationSettings,
                        leadingIcon = Icons.Filled.Notifications,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!hasPostPermission) {
                        Spacer(modifier = Modifier.height(spacing.xs))
                        SecondaryButton(
                            text = "Allow Notification Shade Popups",
                            onClick = onRequestPostPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (offlineModelsReady == false) {
                Spacer(modifier = Modifier.height(spacing.md))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(spacing.md)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CobaltSquareBadge(
                                icon = HindiMateIcons.CloudDownload,
                                size = 36.dp
                            )
                            Spacer(modifier = Modifier.width(spacing.sm))
                            Text(
                                text = "Download Offline English & Hindi Packs",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = "WhatsApp notifications translate offline using Google ML Kit (~30 MB). Download the packs once so incoming messages translate reliably.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                        PrimaryButton(
                            text = if (isDownloadingModels) "Downloading Offline Packs..." else "Download Packs (~30 MB)",
                            onClick = onDownloadOfflineModels,
                            enabled = !isDownloadingModels,
                            isLoading = isDownloadingModels,
                            leadingIcon = HindiMateIcons.CloudDownload,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (!diagnosticMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.md))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text(
                            text = diagnosticMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column {
                    SettingsItem(
                        title = "Enable Notification Translation",
                        subtitle = when {
                            !hasNotificationAccess -> "Requires Notification Access permission above"
                            preferences.notificationAllowedPackages.isEmpty() ->
                                "Select at least one app below to start"
                            preferences.notificationTranslationEnabled ->
                                "Active • Translating selected app previews in memory"
                            else -> "Paused • Notifications are not read"
                        },
                        checked = preferences.notificationTranslationEnabled && hasNotificationAccess,
                        onCheckedChange = { wantEnable ->
                            if (!hasNotificationAccess) {
                                onOpenNotificationSettings()
                            } else {
                                onEnabledChange(wantEnable)
                            }
                        }
                    )
                    HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                    SettingsItem(
                        title = "Show on Notification Shade",
                        subtitle = if (hasPostPermission) {
                            "Posts a silent Hindi notification with Copy action"
                        } else {
                            "Allow notification permission above to show in shade"
                        },
                        checked = preferences.notificationShowAlert && hasPostPermission,
                        onCheckedChange = onShowAlertChange
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Simple Privacy-Safe Sender / Group / Number Filter
            EditorialSectionHeader(title = "Contact, Group & Number Filter")
            Spacer(modifier = Modifier.height(spacing.xs))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column(modifier = Modifier.padding(spacing.md)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        NotificationFilterMode.entries.forEach { mode ->
                            SuggestionChip(
                                text = mode.label,
                                selected = preferences.notificationFilterMode == mode,
                                onClick = { onFilterModeChange(mode) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = preferences.notificationFilterMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (preferences.notificationFilterMode != NotificationFilterMode.ALL) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            AppTextField(
                                value = filterInput,
                                onValueChange = { filterInput = it },
                                placeholder = "Name, group, or number (e.g. Mom, +9198765...)",
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (filterInput.isNotBlank()) {
                                            onAddFilterTerm(filterInput)
                                            filterInput = ""
                                        }
                                    }
                                )
                            )
                            PrimaryButton(
                                text = "Add",
                                onClick = {
                                    onAddFilterTerm(filterInput)
                                    filterInput = ""
                                },
                                enabled = filterInput.isNotBlank()
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.sm))

                        if (preferences.notificationFilterTerms.isEmpty()) {
                            Text(
                                text = if (preferences.notificationFilterMode == NotificationFilterMode.ONLY_SELECTED) {
                                    "Add at least one contact name, WhatsApp group, or phone number above (matches without needing Contacts permission)."
                                } else {
                                    "No excluded chats yet. Add any noisy group or sender to mute it from translation."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.xs)
                            ) {
                                preferences.notificationFilterTerms.sorted().forEach { term ->
                                    RemovableFilterChip(
                                        text = term,
                                        onRemove = { onRemoveFilterTerm(term) }
                                    )
                                }
                            }
                        }

                        val quickSuggestions = recentSenders.filter { recent ->
                            preferences.notificationFilterTerms.none { it.equals(recent, ignoreCase = true) }
                        }
                        if (quickSuggestions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(spacing.md))
                            Text(
                                text = "TAP TO ADD RECENT CHATS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(spacing.xs))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.xs)
                            ) {
                                quickSuggestions.forEach { sender ->
                                    QuickAddChip(
                                        text = sender,
                                        onClick = { onAddFilterTerm(sender) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            EditorialSectionHeader(title = "Supported Applications")
            Spacer(modifier = Modifier.height(spacing.xs))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column {
                    SupportedNotificationApps.all.forEachIndexed { index, app ->
                        SettingsItem(
                            title = app.displayName,
                            subtitle = app.packageName,
                            checked = app.packageName in preferences.notificationAllowedPackages,
                            onCheckedChange = { checked -> onAppAllowedChange(app.packageName, checked) }
                        )
                        if (index < SupportedNotificationApps.all.lastIndex) {
                            HorizontalDivider(
                                color = brand.hairline,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE MEMORY-ONLY TRANSLATIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (translations.isNotEmpty()) {
                    TextButton(onClick = onClearTransient) {
                        Icon(
                            imageVector = HindiMateIcons.DeleteSweep,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.xs))

            if (translations.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, brand.hairline)
                ) {
                    EmptyState(
                        icon = Icons.Filled.Notifications,
                        title = "No live translations yet",
                        description = "Incoming notifications from selected apps will appear here temporarily and are never saved to storage."
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    translations.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, brand.hairline)
                        ) {
                            Column(modifier = Modifier.padding(spacing.md)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = listOfNotNull(item.appName, item.senderTitle).joinToString(" • "),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onOpenQuickReply(item) }) {
                                            Text("Reply")
                                        }
                                        IconButton(onClick = { onCopyTranslation(item.translatedText) }) {
                                            Icon(
                                                imageVector = HindiMateIcons.ContentCopy,
                                                contentDescription = "Copy translated notification",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(spacing.xs))
                                Text(
                                    text = item.originalSnippet,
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
                }
            }
        }
    }

    val activeNotification = quickReplyState.activeNotification
    if (activeNotification != null) {
        QuickReplyDialog(
            state = quickReplyState,
            activeNotification = activeNotification,
            onDismiss = onCloseQuickReply,
            onDraftChanged = onQuickReplyDraftChanged,
            onModeChanged = onQuickReplyModeChanged,
            onLanguageChanged = onQuickReplyLanguageChanged,
            onTemplateSelected = onQuickReplyTemplateSelected,
            onPrepare = onPrepareQuickReply,
            onCopyReply = onCopyQuickReply
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickReplyDialog(
    state: QuickReplyUiState,
    activeNotification: TransientNotificationTranslation,
    onDismiss: () -> Unit,
    onDraftChanged: (String) -> Unit,
    onModeChanged: (QuickReplyMode) -> Unit,
    onLanguageChanged: (IndicLanguage) -> Unit,
    onTemplateSelected: (String) -> Unit,
    onPrepare: () -> Unit,
    onCopyReply: (String) -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val quickTemplates = listOf(
        "Theek hai",
        "Haan, aa raha hoon",
        "5 min mein call karta hoon",
        "Dhanyawad"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = listOfNotNull("Quick Reply", activeNotification.senderTitle)
                    .joinToString(" • "),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = activeNotification.translatedText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(spacing.sm)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    SuggestionChip(
                        text = "Hinglish → Script",
                        selected = state.mode == QuickReplyMode.HINGLISH_TO_INDIC,
                        onClick = { onModeChanged(QuickReplyMode.HINGLISH_TO_INDIC) }
                    )
                    SuggestionChip(
                        text = "Translate → English",
                        selected = state.mode == QuickReplyMode.TO_ENGLISH,
                        onClick = { onModeChanged(QuickReplyMode.TO_ENGLISH) }
                    )
                }

                if (state.mode == QuickReplyMode.HINGLISH_TO_INDIC) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        IndicLanguage.entries.forEach { lang ->
                            SuggestionChip(
                                text = lang.displayName,
                                selected = state.targetIndicLanguage == lang,
                                onClick = { onLanguageChanged(lang) }
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    quickTemplates.forEach { template ->
                        QuickAddChip(
                            text = template,
                            onClick = { onTemplateSelected(template) }
                        )
                    }
                }

                AppTextField(
                    value = state.draftInput,
                    onValueChange = onDraftChanged,
                    label = if (state.mode == QuickReplyMode.HINGLISH_TO_INDIC) {
                        "Type Hinglish reply"
                    } else {
                        "Type Hindi or Hinglish reply"
                    },
                    placeholder = "e.g. main 10 min mein ghar aaunga",
                    minLines = 2,
                    maxLines = 4
                )

                if (state.mode == QuickReplyMode.TO_ENGLISH) {
                    SecondaryButton(
                        text = if (state.isPreparing) "Translating…" else "Translate to English",
                        onClick = onPrepare,
                        enabled = state.draftInput.isNotBlank() && !state.isPreparing
                    )
                }

                if (!state.errorMessage.isNullOrBlank()) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (state.preparedOutput.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(spacing.sm)) {
                            Text(
                                text = "READY TO PASTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.preparedOutput,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCopyReply(state.preparedOutput) },
                enabled = state.preparedOutput.isNotBlank()
            ) {
                Text("Copy Reply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun RemovableFilterChip(
    text: String,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.clickable(onClick = onRemove)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove $text",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun QuickAddChip(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
