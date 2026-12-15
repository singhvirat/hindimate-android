package com.hindimate.feature.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hindimate.core.designsystem.component.AppTopBar
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.theme.HindiMateTheme

@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Translation History",
            onNavigateBack = onNavigateBack
        )
        EmptyState(
            icon = Icons.Filled.History,
            title = "No translation history",
            description = "Optional local Room history, search, and one-tap deletion will be connected in Milestone 6.",
            modifier = Modifier.padding(HindiMateTheme.spacing.md)
        )
    }
}
