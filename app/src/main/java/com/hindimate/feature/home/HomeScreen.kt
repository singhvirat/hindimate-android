package com.hindimate.feature.home

import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.model.TranslationLanguage

@Composable
fun HomeScreen(
    onNavigateToKeyboardSetup: () -> Unit,
    onNavigateToTransliteration: () -> Unit,
    onNavigateToTranslation: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val recentTranslations by viewModel.recentTranslations.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var keyboardStatus by remember { mutableStateOf(readKeyboardActivationStatus(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                keyboardStatus = readKeyboardActivationStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HomeScreenContent(
        keyboardStatus = keyboardStatus,
        recentTranslations = recentTranslations,
        onNavigateToKeyboardSetup = onNavigateToKeyboardSetup,
        onNavigateToTransliteration = onNavigateToTransliteration,
        onNavigateToTranslation = onNavigateToTranslation,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToPrivacy = onNavigateToPrivacy,
        onNavigateToSettings = onNavigateToSettings
    )
}

@Composable
internal fun HomeScreenContent(
    keyboardStatus: KeyboardActivationStatus,
    recentTranslations: List<TranslationHistoryItem>,
    onNavigateToKeyboardSetup: () -> Unit,
    onNavigateToTransliteration: () -> Unit,
    onNavigateToTranslation: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val spacing = HindiMateTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.md)
    ) {
        Text(
            text = "Namaste 🙏",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        Text(
            text = "Type naturally in Hinglish or translate between English and Hindi.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(spacing.md))

        // Priority Card: Keyboard Activation Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = if (keyboardStatus.isDefault) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            )
        ) {
            Column(modifier = Modifier.padding(spacing.md)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (keyboardStatus.isDefault) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.Outlined.Info
                        },
                        contentDescription = null,
                        tint = if (keyboardStatus.isDefault) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Text(
                        text = when {
                            keyboardStatus.isDefault -> "HindiMate Keyboard is Active"
                            keyboardStatus.isEnabled -> "Keyboard Enabled — Select as Default"
                            else -> "Set up HindiMate Keyboard"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (keyboardStatus.isDefault) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = when {
                        keyboardStatus.isDefault ->
                            "Ready to use in WhatsApp, Telegram, Instagram, and SMS."
                        keyboardStatus.isEnabled ->
                            "Switch your input method to HindiMate to start typing Hinglish anywhere."
                        else ->
                            "Enable HindiMate in Android keyboard settings to type Hindi directly inside your messaging apps."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (keyboardStatus.isDefault) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                PrimaryButton(
                    text = if (keyboardStatus.isDefault) "Manage Keyboard" else "Open Keyboard Setup",
                    onClick = onNavigateToKeyboardSetup,
                    leadingIcon = Icons.Filled.Keyboard
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        Text(
            text = "Quick Tools",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            FeatureShortcutCard(
                icon = Icons.Filled.Keyboard,
                title = "Hinglish → Hindi",
                subtitle = "Instant offline Devanagari",
                onClick = onNavigateToTransliteration,
                modifier = Modifier.weight(1f)
            )
            FeatureShortcutCard(
                icon = Icons.Filled.Translate,
                title = "Translate",
                subtitle = "English ↔ Hindi",
                onClick = onNavigateToTranslation,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Translations",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (recentTranslations.isNotEmpty()) {
                TextButton(onClick = onNavigateToHistory) {
                    Text("View All")
                }
            }
        }
        Spacer(modifier = Modifier.height(spacing.xs))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            if (recentTranslations.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = "No saved translations yet",
                    description = "Your optional translation history will appear here once enabled and used.",
                    actionLabel = "View History",
                    onActionClick = onNavigateToHistory
                )
            } else {
                Column(modifier = Modifier.padding(vertical = spacing.xs)) {
                    recentTranslations.forEachIndexed { index, item ->
                        val src = TranslationLanguage.fromCode(item.sourceLanguage)?.displayName
                            ?: item.sourceLanguage.uppercase()
                        val tgt = TranslationLanguage.fromCode(item.targetLanguage)?.displayName
                            ?: item.targetLanguage.uppercase()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.xs)
                        ) {
                            Text(
                                text = "$src → $tgt",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.sourceText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.translatedText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (index < recentTranslations.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        Text(
            text = "Preferences & Trust",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.sm))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                SettingsItem(
                    title = "Keyboard & Language Settings",
                    subtitle = "Default script, theme, haptics, and suggestions",
                    icon = Icons.Filled.Settings,
                    onClick = onNavigateToSettings
                )
                SettingsItem(
                    title = "Privacy & Data Safety",
                    subtitle = "Zero keystroke logging • On-device first",
                    icon = Icons.Filled.Security,
                    onClick = onNavigateToPrivacy
                )
            }
        }
    }
}

@Composable
private fun FeatureShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = HindiMateTheme.spacing
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(spacing.xs)
                        .size(22.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class KeyboardActivationStatus(
    val isEnabled: Boolean,
    val isDefault: Boolean
)

fun readKeyboardActivationStatus(context: Context): KeyboardActivationStatus {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    val packageName = context.packageName
    val isEnabled = imm?.enabledInputMethodList?.any { it.packageName == packageName } == true
    val defaultIme = runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
    }.getOrNull().orEmpty()
    val isDefault = defaultIme.startsWith("$packageName/")
    return KeyboardActivationStatus(isEnabled = isEnabled, isDefault = isDefault)
}
