package com.hindimate.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.feature.history.HistoryScreen
import com.hindimate.feature.home.HomeScreen
import com.hindimate.feature.keyboardsetup.KeyboardSetupScreen
import com.hindimate.feature.onboarding.OnboardingScreen
import com.hindimate.feature.privacy.PrivacyScreen
import com.hindimate.feature.settings.SettingsScreen
import com.hindimate.feature.translation.TranslationScreen
import com.hindimate.feature.transliteration.TransliterationScreen

@Composable
fun HindiMateAppShell(
    onboardingCompleted: Boolean,
    preferences: AppFoundationPreferences,
    onCompleteOnboarding: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDefaultScriptModeChange: (InputScriptMode) -> Unit = {},
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    onSoundEnabledChange: (Boolean) -> Unit = {},
    onSuggestionsEnabledChange: (Boolean) -> Unit = {},
    onAutoCapitalizeEnabledChange: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = topLevelTabs.any { it.destination.route == currentRoute }
    val startDestination = if (onboardingCompleted) {
        HindiMateDestination.HOME.route
    } else {
        HindiMateDestination.ONBOARDING.route
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    topLevelTabs.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any {
                            it.route == tab.destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(HindiMateDestination.ONBOARDING.route) {
                OnboardingScreen(
                    onFinishOnboarding = {
                        onCompleteOnboarding()
                        navController.navigate(HindiMateDestination.HOME.route) {
                            popUpTo(HindiMateDestination.ONBOARDING.route) { inclusive = true }
                        }
                    },
                    onOpenKeyboardSetup = {
                        onCompleteOnboarding()
                        navController.navigate(HindiMateDestination.KEYBOARD_SETUP.route) {
                            popUpTo(HindiMateDestination.ONBOARDING.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(HindiMateDestination.HOME.route) {
                HomeScreen(
                    onNavigateToKeyboardSetup = {
                        navController.navigate(HindiMateDestination.KEYBOARD_SETUP.route)
                    },
                    onNavigateToTransliteration = {
                        navController.navigate(HindiMateDestination.TRANSLITERATION.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToTranslation = {
                        navController.navigate(HindiMateDestination.TRANSLATION.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToHistory = {
                        navController.navigate(HindiMateDestination.HISTORY.route)
                    },
                    onNavigateToPrivacy = {
                        navController.navigate(HindiMateDestination.PRIVACY.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(HindiMateDestination.SETTINGS.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(HindiMateDestination.TRANSLITERATION.route) {
                TransliterationScreen()
            }

            composable(HindiMateDestination.TRANSLATION.route) {
                TranslationScreen()
            }

            composable(HindiMateDestination.KEYBOARD_SETUP.route) {
                KeyboardSetupScreen(
                    onNavigateBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(HindiMateDestination.HOME.route)
                        }
                    }
                )
            }

            composable(HindiMateDestination.HISTORY.route) {
                HistoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HindiMateDestination.SETTINGS.route) {
                SettingsScreen(
                    preferences = preferences,
                    onThemeModeChange = onThemeModeChange,
                    onDefaultScriptModeChange = onDefaultScriptModeChange,
                    onHapticsEnabledChange = onHapticsEnabledChange,
                    onSoundEnabledChange = onSoundEnabledChange,
                    onSuggestionsEnabledChange = onSuggestionsEnabledChange,
                    onAutoCapitalizeEnabledChange = onAutoCapitalizeEnabledChange,
                    onNavigateToKeyboardSetup = {
                        navController.navigate(HindiMateDestination.KEYBOARD_SETUP.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(HindiMateDestination.HISTORY.route)
                    },
                    onNavigateToPrivacy = {
                        navController.navigate(HindiMateDestination.PRIVACY.route)
                    }
                )
            }

            composable(HindiMateDestination.PRIVACY.route) {
                PrivacyScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
