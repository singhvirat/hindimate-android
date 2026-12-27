package com.hindimate.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.component.SuggestionChip
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: AppFoundationPreferences,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDefaultScriptModeChange: (InputScriptMode) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onSuggestionsEnabledChange: (Boolean) -> Unit,
    onAutoCapitalizeEnabledChange: (Boolean) -> Unit,
    onKeyboardHeightModeChange: (KeyboardHeightMode) -> Unit,
    onShowNumberRowChange: (Boolean) -> Unit,
    onHistoryEnabledChange: (Boolean) -> Unit,
    onNavigateToKeyboardSetup: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToNotificationTranslation: () -> Unit,
    onKeyboardThemeStyleChange: (KeyboardThemeStyle) -> Unit = {},
    onIndicLanguageChange: (IndicLanguage) -> Unit = {},
    onDoubleSpacePeriodEnabledChange: (Boolean) -> Unit = {},
    onAdaptiveLearningEnabledChange: (Boolean) -> Unit = {},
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
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Keyboard ergonomics, script defaults & privacy",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(title = "Appearance & Language")
        Spacer(modifier = Modifier.height(spacing.xs))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.hairline)
        ) {
            Column(modifier = Modifier.padding(spacing.md)) {
                Text(
                    text = "App & Keyboard Theme",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        SuggestionChip(
                            text = when (mode) {
                                AppThemeMode.SYSTEM -> "System"
                                AppThemeMode.LIGHT -> "Light"
                                AppThemeMode.DARK -> "Dark"
                            },
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeModeChange(mode) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = brand.hairline)
                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = "Keyboard Color Style",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    KeyboardThemeStyle.entries.forEach { style ->
                        SuggestionChip(
                            text = style.label,
                            selected = preferences.keyboardThemeStyle == style,
                            onClick = { onKeyboardThemeStyleChange(style) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = brand.hairline)
                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = "Default Keyboard Language",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    SuggestionChip(
                        text = "Hinglish → ${preferences.indicLanguage.displayName}",
                        selected = preferences.defaultScriptMode == InputScriptMode.HINGLISH_TO_HINDI,
                        onClick = { onDefaultScriptModeChange(InputScriptMode.HINGLISH_TO_HINDI) }
                    )
                    SuggestionChip(
                        text = "English",
                        selected = preferences.defaultScriptMode == InputScriptMode.ENGLISH,
                        onClick = { onDefaultScriptModeChange(InputScriptMode.ENGLISH) }
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = brand.hairline)
                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = "Indic Script Language",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    IndicLanguage.entries.forEach { lang ->
                        SuggestionChip(
                            text = "${lang.displayName} (${lang.nativeName})",
                            selected = preferences.indicLanguage == lang,
                            onClick = { onIndicLanguageChange(lang) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(title = "Keyboard Behavior")
        Spacer(modifier = Modifier.height(spacing.xs))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.hairline)
        ) {
            Column {
                SettingsItem(
                    title = "Transliteration Suggestions",
                    subtitle = "Show live Hindi suggestions above keyboard",
                    checked = preferences.suggestionsEnabled,
                    onCheckedChange = onSuggestionsEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Haptic Feedback",
                    subtitle = "Vibrate gently on key press",
                    checked = preferences.hapticsEnabled,
                    onCheckedChange = onHapticsEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Key Sound",
                    subtitle = "Play subtle tap sound on key press",
                    checked = preferences.soundEnabled,
                    onCheckedChange = onSoundEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Auto-Capitalization",
                    subtitle = "Capitalize first letter in English sentences",
                    checked = preferences.autoCapitalizeEnabled,
                    onCheckedChange = onAutoCapitalizeEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Show Number Row",
                    subtitle = "Always show 1–0 row above letters (long-press q–p also types digits)",
                    checked = preferences.showNumberRow,
                    onCheckedChange = onShowNumberRowChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Double-Space Period",
                    subtitle = "Tap Spacebar twice quickly to insert ${preferences.indicLanguage.sentenceTerminator} (or . in English)",
                    checked = preferences.doubleSpacePeriodEnabled,
                    onCheckedChange = onDoubleSpacePeriodEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Adaptive Suggestion Ranking",
                    subtitle = "Promote words you tap most often to slot #1 (disabled in password fields)",
                    checked = preferences.adaptiveLearningEnabled,
                    onCheckedChange = onAdaptiveLearningEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                Column(modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm)) {
                    Text(
                        text = "Keyboard Key Height",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        KeyboardHeightMode.entries.forEach { mode ->
                            SuggestionChip(
                                text = mode.label,
                                selected = preferences.keyboardHeightMode == mode,
                                onClick = { onKeyboardHeightModeChange(mode) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))

        EditorialSectionHeader(title = "Setup, History & Privacy")
        Spacer(modifier = Modifier.height(spacing.xs))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, brand.hairline)
        ) {
            Column {
                SettingsItem(
                    title = "Keyboard Setup",
                    subtitle = "Enable & select HindiMate keyboard",
                    icon = HindiMateIcons.Keyboard,
                    onClick = onNavigateToKeyboardSetup
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Save Translation History",
                    subtitle = "Store manual translations locally on device",
                    checked = preferences.historyEnabled,
                    onCheckedChange = onHistoryEnabledChange
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Translation History",
                    subtitle = "Search, copy, or delete saved translations",
                    icon = HindiMateIcons.History,
                    onClick = onNavigateToHistory
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Notification Translation (Optional)",
                    subtitle = if (preferences.notificationTranslationEnabled) {
                        "Enabled for ${preferences.notificationAllowedPackages.size} app(s)"
                    } else {
                        "Disabled • Memory-only opt-in translator"
                    },
                    icon = Icons.Filled.Notifications,
                    onClick = onNavigateToNotificationTranslation
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Writing & Tone Helper",
                    subtitle = "Formal (आप) / casual (तुम) rewrite & smart replies",
                    icon = Icons.Filled.Edit,
                    onClick = onNavigateToWritingAssistant
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "HindiMate Pro (Preview)",
                    subtitle = "Cloud AI & billing roadmap (Core keyboard stays free)",
                    icon = HindiMateIcons.Translate,
                    onClick = onNavigateToPro
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(horizontal = spacing.md))
                SettingsItem(
                    title = "Privacy & Security",
                    subtitle = "How HindiMate protects your typing",
                    icon = HindiMateIcons.Security,
                    onClick = onNavigateToPrivacy
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))
    }
}
