package com.hindimate.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.ui.graphics.vector.ImageVector

enum class HindiMateDestination(val route: String) {
    ONBOARDING("onboarding"),
    HOME("home"),
    TRANSLITERATION("transliteration"),
    TRANSLATION("translation"),
    KEYBOARD_SETUP("keyboard_setup"),
    HISTORY("history"),
    SETTINGS("settings"),
    PRIVACY("privacy"),
    NOTIFICATION_TRANSLATION("notification_translation")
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
        selectedIcon = Icons.Filled.Keyboard,
        unselectedIcon = Icons.Outlined.Keyboard
    ),
    TopLevelTab(
        destination = HindiMateDestination.TRANSLATION,
        label = "Translate",
        selectedIcon = Icons.Filled.Translate,
        unselectedIcon = Icons.Outlined.Translate
    ),
    TopLevelTab(
        destination = HindiMateDestination.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
