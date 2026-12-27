package com.hindimate.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.hindimate.core.designsystem.icon.HindiMateIcons

enum class HindiMateDestination(val route: String) {
    ONBOARDING("onboarding"),
    HOME("home"),
    TRANSLITERATION("transliteration"),
    TRANSLATION("translation"),
    KEYBOARD_SETUP("keyboard_setup"),
    HISTORY("history"),
    SETTINGS("settings"),
    PRIVACY("privacy"),
    NOTIFICATION_TRANSLATION("notification_translation"),
    WRITING_ASSISTANT("writing_assistant"),
    PRO("pro")
}

data class TopLevelTab(
    val destination: HindiMateDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val topLevelTabs = listOf(
    TopLevelTab(
        destination = HindiMateDestination.HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    TopLevelTab(
        destination = HindiMateDestination.TRANSLITERATION,
        label = "Hinglish",
        selectedIcon = HindiMateIcons.Keyboard,
        unselectedIcon = HindiMateIcons.KeyboardOutlined
    ),
    TopLevelTab(
        destination = HindiMateDestination.TRANSLATION,
        label = "Translate",
        selectedIcon = HindiMateIcons.Translate,
        unselectedIcon = HindiMateIcons.Translate
    ),
    TopLevelTab(
        destination = HindiMateDestination.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
