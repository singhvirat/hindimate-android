package com.hindimate.feature.privacy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.component.AppTopBar
import com.hindimate.core.designsystem.component.SettingsItem
import com.hindimate.core.designsystem.theme.HindiMateTheme

@Composable
fun PrivacyScreen(
    onNavigateBack: () -> Unit
) {
    val spacing = HindiMateTheme.spacing

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Privacy & Data Safety",
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SettingsItem(
                        title = "No Password or Sensitive Field Capture",
                        subtitle = "HindiMate detects password and private fields and disables learning and suggestions.",
                        icon = Icons.Filled.Security
                    )
                    SettingsItem(
                        title = "Zero Raw Keystroke Logging",
                        subtitle = "What you type on the keyboard is never stored or uploaded."
                    )
                    SettingsItem(
                        title = "On-Device First",
                        subtitle = "Hinglish-to-Hindi transliteration runs offline on your phone."
                    )
                    SettingsItem(
                        title = "Optional History",
                        subtitle = "Translation history is optional and can be deleted anytime."
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            Text(
                text = "HindiMate never uses AccessibilityService to read your messages.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
