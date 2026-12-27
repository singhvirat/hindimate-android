package com.hindimate.app.navigation

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hindimate.app.share.SharedTextEvent
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppThemeMode
import com.hindimate.core.preferences.KeyboardHeightMode
import com.hindimate.core.preferences.KeyboardThemeStyle
import com.hindimate.core.preferences.NotificationFilterMode
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.feature.history.HistoryScreen
import com.hindimate.feature.home.HomeScreen
import com.hindimate.feature.keyboardsetup.KeyboardSetupScreen
import com.hindimate.feature.notifications.NotificationTranslationScreen
import com.hindimate.feature.onboarding.OnboardingScreen
import com.hindimate.feature.privacy.PrivacyScreen
import com.hindimate.feature.pro.ProScreen
import com.hindimate.feature.settings.SettingsScreen
import com.hindimate.feature.translation.TranslationScreen
import com.hindimate.feature.transliteration.TransliterationScreen
import com.hindimate.feature.writing.WritingAssistantScreen

private val NAVY_HEADER_ROUTES = setOf(
    HindiMateDestination.ONBOARDING.route,
    HindiMateDestination.TRANSLITERATION.route,
    HindiMateDestination.TRANSLATION.route,
    HindiMateDestination.KEYBOARD_SETUP.route,
    HindiMateDestination.HISTORY.route,
    HindiMateDestination.PRIVACY.route,
    HindiMateDestination.NOTIFICATION_TRANSLATION.route,
    HindiMateDestination.WRITING_ASSISTANT.route,
    HindiMateDestination.PRO.route
)

@Composable
fun HindiMateAppShell(
    onboardingCompleted: Boolean,
    preferences: AppFoundationPreferences,
    pendingShareEvent: SharedTextEvent? = null,
    onConsumeShareEvent: (Long) -> Unit = {},
    pendingOpenNotificationsEvent: Long? = null,
    onConsumeOpenNotificationsEvent: (Long) -> Unit = {},
    onCompleteOnboarding: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onKeyboardThemeStyleChange: (KeyboardThemeStyle) -> Unit = {},
    onDefaultScriptModeChange: (InputScriptMode) -> Unit = {},
    onIndicLanguageChange: (IndicLanguage) -> Unit = {},
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    onSoundEnabledChange: (Boolean) -> Unit = {},
    onSuggestionsEnabledChange: (Boolean) -> Unit = {},
    onAutoCapitalizeEnabledChange: (Boolean) -> Unit = {},
    onDoubleSpacePeriodEnabledChange: (Boolean) -> Unit = {},
    onAdaptiveLearningEnabledChange: (Boolean) -> Unit = {},
    onClearAdaptiveWordSelections: () -> Unit = {},
    onKeyboardHeightModeChange: (KeyboardHeightMode) -> Unit = {},
    onShowNumberRowChange: (Boolean) -> Unit = {},
    onHistoryEnabledChange: (Boolean) -> Unit = {},
    onNotificationTranslationEnabledChange: (Boolean) -> Unit = {},
    onNotificationAppAllowedChange: (String, Boolean) -> Unit = { _, _ -> },
    onNotificationShowAlertChange: (Boolean) -> Unit = {},
    onNotificationFilterModeChange: (NotificationFilterMode) -> Unit = {},
    onAddNotificationFilterTerm: (String) -> Unit = {},
    onRemoveNotificationFilterTerm: (String) -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSystemDark = isSystemInDarkTheme()
    val isDarkTheme = when (preferences.themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        val hasNavyHeader = currentRoute in NAVY_HEADER_ROUTES
        val useLightStatusBars = !hasNavyHeader && !isDarkTheme
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            WindowCompat.getInsetsController(activity.window, view).isAppearanceLightStatusBars =
                useLightStatusBars
        }
    }

    val showBottomBar = topLevelTabs.any { it.destination.route == currentRoute }
    val startDestination = when {
        pendingShareEvent != null -> HindiMateDestination.TRANSLATION.route
        pendingOpenNotificationsEvent != null -> HindiMateDestination.NOTIFICATION_TRANSLATION.route
        onboardingCompleted -> HindiMateDestination.HOME.route
        else -> HindiMateDestination.ONBOARDING.route
    }

    LaunchedEffect(pendingShareEvent?.id) {
        if (pendingShareEvent != null && currentRoute != HindiMateDestination.TRANSLATION.route) {
            navController.navigate(HindiMateDestination.TRANSLATION.route) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(pendingOpenNotificationsEvent) {
        val eventId = pendingOpenNotificationsEvent
        if (eventId != null) {
            if (currentRoute != HindiMateDestination.NOTIFICATION_TRANSLATION.route) {
                navController.navigate(HindiMateDestination.NOTIFICATION_TRANSLATION.route) {
                    launchSingleTop = true
                }
            }
            onConsumeOpenNotificationsEvent(eventId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = HindiMateTheme.brand.hairline)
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
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val bottomBarPadding = innerPadding.calculateBottomPadding()
        val navHostInsetsModifier = if (showBottomBar) {
            Modifier
                .padding(bottom = bottomBarPadding)
                .consumeWindowInsets(PaddingValues(bottom = bottomBarPadding))
                .imePadding()
        } else {
            Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        }

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = navHostInsetsModifier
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
                    },
                    onNavigateToWritingAssistant = {
                        navController.navigate(HindiMateDestination.WRITING_ASSISTANT.route)
                    },
                    onNavigateToPro = {
                        navController.navigate(HindiMateDestination.PRO.route)
                    }
                )
            }

            composable(HindiMateDestination.TRANSLITERATION.route) {
                TransliterationScreen()
            }

            composable(HindiMateDestination.TRANSLATION.route) {
                TranslationScreen(
                    pendingShareEvent = pendingShareEvent,
                    onConsumeShareEvent = onConsumeShareEvent
                )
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
                    historyEnabled = preferences.historyEnabled,
                    onHistoryEnabledChange = onHistoryEnabledChange,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HindiMateDestination.SETTINGS.route) {
                SettingsScreen(
                    preferences = preferences,
                    onThemeModeChange = onThemeModeChange,
                    onKeyboardThemeStyleChange = onKeyboardThemeStyleChange,
                    onDefaultScriptModeChange = onDefaultScriptModeChange,
                    onIndicLanguageChange = onIndicLanguageChange,
                    onHapticsEnabledChange = onHapticsEnabledChange,
                    onSoundEnabledChange = onSoundEnabledChange,
                    onSuggestionsEnabledChange = onSuggestionsEnabledChange,
                    onAutoCapitalizeEnabledChange = onAutoCapitalizeEnabledChange,
                    onDoubleSpacePeriodEnabledChange = onDoubleSpacePeriodEnabledChange,
                    onAdaptiveLearningEnabledChange = onAdaptiveLearningEnabledChange,
                    onKeyboardHeightModeChange = onKeyboardHeightModeChange,
                    onShowNumberRowChange = onShowNumberRowChange,
                    onHistoryEnabledChange = onHistoryEnabledChange,
                    onNavigateToKeyboardSetup = {
                        navController.navigate(HindiMateDestination.KEYBOARD_SETUP.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(HindiMateDestination.HISTORY.route)
                    },
                    onNavigateToPrivacy = {
                        navController.navigate(HindiMateDestination.PRIVACY.route)
                    },
                    onNavigateToNotificationTranslation = {
                        navController.navigate(HindiMateDestination.NOTIFICATION_TRANSLATION.route)
                    },
                    onNavigateToWritingAssistant = {
                        navController.navigate(HindiMateDestination.WRITING_ASSISTANT.route)
                    },
                    onNavigateToPro = {
                        navController.navigate(HindiMateDestination.PRO.route)
                    }
                )
            }

            composable(HindiMateDestination.PRIVACY.route) {
                PrivacyScreen(
                    historyEnabled = preferences.historyEnabled,
                    learnedWordCount = preferences.adaptiveWordFrequencies.size,
                    onHistoryEnabledChange = onHistoryEnabledChange,
                    onClearAdaptiveWordSelections = onClearAdaptiveWordSelections,
                    onNavigateToNotificationTranslation = {
                        navController.navigate(HindiMateDestination.NOTIFICATION_TRANSLATION.route)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HindiMateDestination.NOTIFICATION_TRANSLATION.route) {
                NotificationTranslationScreen(
                    preferences = preferences,
                    onEnabledChange = onNotificationTranslationEnabledChange,
                    onAppAllowedChange = onNotificationAppAllowedChange,
                    onShowAlertChange = onNotificationShowAlertChange,
                    onFilterModeChange = onNotificationFilterModeChange,
                    onAddFilterTerm = onAddNotificationFilterTerm,
                    onRemoveFilterTerm = onRemoveNotificationFilterTerm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HindiMateDestination.WRITING_ASSISTANT.route) {
                WritingAssistantScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPro = {
                        navController.navigate(HindiMateDestination.PRO.route)
                    }
                )
            }

            composable(HindiMateDestination.PRO.route) {
                ProScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToWritingAssistant = {
                        navController.navigate(HindiMateDestination.WRITING_ASSISTANT.route)
                    }
                )
            }
        }
    }
}
