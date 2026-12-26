package com.hindimate.core.preferences

import com.hindimate.domain.model.InputScriptMode

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class KeyboardHeightMode(val keyHeightDp: Int, val label: String) {
    COMPACT(42, "Compact"),
    NORMAL(48, "Normal"),
    TALL(54, "Tall")
}

enum class NotificationFilterMode(val label: String, val description: String) {
    ALL(
        label = "All Chats",
        description = "Translate every non-Hindi message from selected apps"
    ),
    ONLY_SELECTED(
        label = "Only Selected",
        description = "Translate only chats, groups, or numbers matching your list"
    ),
    EXCLUDE_SELECTED(
        label = "Mute Selected",
        description = "Translate everything except chats, groups, or numbers in your list"
    )
}

data class AppFoundationPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val defaultScriptMode: InputScriptMode = InputScriptMode.HINGLISH_TO_HINDI,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val suggestionsEnabled: Boolean = true,
    val autoCapitalizeEnabled: Boolean = true,
    val keyboardHeightMode: KeyboardHeightMode = KeyboardHeightMode.NORMAL,
    val showNumberRow: Boolean = false,
    val historyEnabled: Boolean = true,
    val notificationTranslationEnabled: Boolean = false,
    val notificationAllowedPackages: Set<String> = emptySet(),
    val notificationShowAlert: Boolean = true,
    val notificationFilterMode: NotificationFilterMode = NotificationFilterMode.ALL,
    val notificationFilterTerms: Set<String> = emptySet()
)
