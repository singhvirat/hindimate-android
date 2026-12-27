package com.hindimate.feature.home

import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.CobaltNumberBadge
import com.hindimate.core.designsystem.component.CobaltSquareBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.HeroSteppedCard
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.icon.HindiMateIcons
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
    onNavigateToWritingAssistant: () -> Unit = {},
    onNavigateToPro: () -> Unit = {},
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
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToWritingAssistant = onNavigateToWritingAssistant,
        onNavigateToPro = onNavigateToPro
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
    onNavigateToSettings: () -> Unit,
    onNavigateToWritingAssistant: () -> Unit = {},
    onNavigateToPro: () -> Unit = {}
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = spacing.md, vertical = spacing.md)
    ) {
        // Editorial Top Header ("Dashboard" + quick Settings avatar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Namaste 🙏",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Surface(
                onClick = onNavigateToSettings,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Open Settings",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(9.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        // Open 3-Column Editorial Stat Strip with hairline vertical dividers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardStatColumn(
                value = when {
                    keyboardStatus.isDefault -> "Active"
                    keyboardStatus.isEnabled -> "Ready"
                    else -> "Setup"
                },
                caption = "keyboard\nstatus",
                accent = keyboardStatus.isDefault,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                color = brand.hairline,
                modifier = Modifier.height(44.dp)
            )
            DashboardStatColumn(
                value = "100%",
                caption = "offline\nHinglish",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                color = brand.hairline,
                modifier = Modifier.height(44.dp)
            )
            DashboardStatColumn(
                value = recentTranslations.size.toString(),
                caption = "saved\nphrases",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))
        HorizontalDivider(color = brand.hairline)
        Spacer(modifier = Modifier.height(spacing.md))

        // Keyboard Status Row with iconic Cobalt Square Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onNavigateToKeyboardSetup)
                .padding(vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (keyboardStatus.isDefault) {
                CobaltSquareBadge(
                    icon = Icons.Filled.CheckCircle,
                    size = 44.dp,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            } else {
                CobaltNumberBadge(
                    numberText = if (keyboardStatus.isEnabled) "02" else "01",
                    captionText = "STEP"
                )
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        keyboardStatus.isDefault -> "HindiMate Keyboard is Active"
                        keyboardStatus.isEnabled -> "Keyboard Enabled — Select as Default"
                        else -> "Set up HindiMate Keyboard"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = when {
                        keyboardStatus.isDefault -> "Ready in WhatsApp, Telegram, Instagram & SMS"
                        keyboardStatus.isEnabled -> "Tap to switch your active Android keyboard"
                        else -> "2 quick steps to start typing Hinglish anywhere"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(spacing.xs))
            Icon(
                imageVector = HindiMateIcons.ChevronRight,
                contentDescription = if (keyboardStatus.isDefault) "Manage Keyboard" else "Open Keyboard Setup",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(title = "Primary Workspace")
        Spacer(modifier = Modifier.height(spacing.xs))

        // Signature Midnight Navy Hero Card with stepped bars + sharp dark CTA
        HeroSteppedCard(
            eyebrow = "Offline Transliteration",
            title = "Hinglish → Hindi",
            subtitle = "Convert \"namaste\" or mixed sentences into Devanagari with zero latency.",
            actionLabel = "Start",
            onActionClick = onNavigateToTransliteration,
            onCardClick = onNavigateToTransliteration
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = brand.onHero.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "नमस्ते • 100% ON-DEVICE",
                    style = MaterialTheme.typography.labelSmall,
                    color = brand.onHero,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))

        // Secondary Quick Tools Row (Clean hairline cards with Cobalt square icon badges)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            FeatureShortcutCard(
                icon = HindiMateIcons.Translate,
                title = "Translate",
                subtitle = "English ↔ Hindi",
                onClick = onNavigateToTranslation,
                modifier = Modifier.weight(1f)
            )
            FeatureShortcutCard(
                icon = HindiMateIcons.Keyboard,
                title = if (keyboardStatus.isDefault) "Manage Keyboard" else "Open Keyboard Setup",
                subtitle = if (keyboardStatus.isDefault) "Active default IME" else "Enable in Android",
                onClick = onNavigateToKeyboardSetup,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(
            title = "Recent Translations",
            actionLabel = if (recentTranslations.isNotEmpty()) "View All" else null,
            onActionClick = if (recentTranslations.isNotEmpty()) onNavigateToHistory else null
        )
        Spacer(modifier = Modifier.height(spacing.xs))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.hairline)
        ) {
            if (recentTranslations.isEmpty()) {
                EmptyState(
                    icon = HindiMateIcons.History,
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToHistory)
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${item.sourceLanguage.uppercase()}→${item.targetLanguage.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(spacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$src → $tgt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        }
                        if (index < recentTranslations.lastIndex) {
                            HorizontalDivider(
                                color = brand.hairline,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(title = "Preferences & Trust")
        Spacer(modifier = Modifier.height(spacing.xs))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.hairline)
        ) {
            Column {
                SettingsItem(
                    title = "Writing & Tone Helper",
                    subtitle = "Formal/casual tone shift & smart replies (Phase 3 offline)",
                    icon = Icons.Filled.Edit,
                    onClick = onNavigateToWritingAssistant
                )
                HorizontalDivider(
                    color = brand.hairline,
                    modifier = Modifier.padding(horizontal = spacing.md)
                )
                SettingsItem(
                    title = "HindiMate Pro",
                    subtitle = "Upcoming cloud AI & sync plans (₹49/mo • ₹399/yr)",
                    icon = HindiMateIcons.Translate,
                    onClick = onNavigateToPro
                )
                HorizontalDivider(
                    color = brand.hairline,
                    modifier = Modifier.padding(horizontal = spacing.md)
                )
                SettingsItem(
                    title = "Keyboard & Language Settings",
                    subtitle = "Default script, theme, haptics, and key height",
                    icon = Icons.Filled.Settings,
                    onClick = onNavigateToSettings
                )
                HorizontalDivider(
                    color = brand.hairline,
                    modifier = Modifier.padding(horizontal = spacing.md)
                )
                SettingsItem(
                    title = "Privacy & Data Safety",
                    subtitle = "Zero keystroke logging • On-device first",
                    icon = HindiMateIcons.Security,
                    onClick = onNavigateToPrivacy
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))
    }
}

@Composable
private fun DashboardStatColumn(
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2
        )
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
        border = BorderStroke(1.dp, HindiMateTheme.brand.hairline)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            CobaltSquareBadge(
                icon = icon,
                size = 38.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
    val defaultIme = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD
    ) ?: ""
    val isDefault = defaultIme.startsWith("$packageName/")
    return KeyboardActivationStatus(
        isEnabled = isEnabled,
        isDefault = isDefault
    )
}
