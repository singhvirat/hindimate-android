package com.hindimate.feature.notifications

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.AppTopBar
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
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
    viewModel: NotificationTranslationViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val translations by viewModel.translations.collectAsStateWithLifecycle()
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

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = NotificationPermissionHelper.isNotificationAccessGranted(context)
                hasPostPermission = NotificationPermissionHelper.isPostNotificationGranted(context)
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
        snackbarHostState = snackbarHostState,
        onOpenNotificationSettings = {
            context.startActivity(NotificationPermissionHelper.createNotificationSettingsIntent())
        },
        onRequestPostPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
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
        onClearTransient = viewModel::onClearTransientTranslations,
        onCopyTranslation = { text ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Notification Translation", text))
            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
        },
        onNavigateBack = onNavigateBack
    )
}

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
    onNavigateBack: () -> Unit
) {
    val spacing = HindiMateTheme.spacing

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Notification Translation",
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
                colors = CardDefaults.cardColors(
                    containerColor = if (hasNotificationAccess) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Column(modifier = Modifier.padding(spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (hasNotificationAccess) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.NotificationsOff
                            },
                            contentDescription = null,
                            tint = if (hasNotificationAccess) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            text = if (hasNotificationAccess) {
                                "Notification Access Granted"
                            } else {
                                "Notification Access Disabled"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hasNotificationAccess) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = "When enabled, HindiMate reads notification text only from the apps you select below, translates it on-device in memory, and posts a silent Hindi translation notification right below it (Android does not allow editing WhatsApp's notification directly).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasNotificationAccess) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))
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

            Spacer(modifier = Modifier.height(spacing.md))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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

            Text(
                text = "Supported Applications",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SupportedNotificationApps.all.forEach { app ->
                        SettingsItem(
                            title = app.displayName,
                            subtitle = app.packageName,
                            checked = app.packageName in preferences.notificationAllowedPackages,
                            onCheckedChange = { checked -> onAppAllowedChange(app.packageName, checked) }
                        )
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
                    text = "Live Memory-Only Translations",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (translations.isNotEmpty()) {
                    TextButton(onClick = onClearTransient) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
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
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(spacing.md)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = listOfNotNull(item.appName, item.senderTitle).joinToString(" • "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onCopyTranslation(item.translatedText) }) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy translated notification"
                                        )
                                    }
                                }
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
}
