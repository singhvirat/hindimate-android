package com.hindimate.feature.onboarding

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
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.theme.HindiMateTheme

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
    onOpenKeyboardSetup: () -> Unit
) {
    val spacing = HindiMateTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(spacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(spacing.lg))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "नमस्ते • HindiMate",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xxs + 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            Text(
                text = "Type naturally.\nCommunicate in your language.",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = "Write Hindi effortlessly using English alphabets, translate messages offline, and chat seamlessly across your favorite apps.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            BenefitCard(
                icon = Icons.Filled.Keyboard,
                title = "Type Hindi using English alphabets",
                description = "Write \"aap kaise ho\" and pick \"आप कैसे हो\" instantly—even offline."
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            BenefitCard(
                icon = Icons.Filled.Translate,
                title = "Translate messages instantly",
                description = "Switch between English and Hindi with private on-device translation."
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            BenefitCard(
                icon = Icons.AutoMirrored.Filled.Message,
                title = "Use HindiMate in messaging apps",
                description = "Works inside WhatsApp, Telegram, Instagram, and SMS with zero tracking."
            )
        }

        Column(modifier = Modifier.padding(top = spacing.lg)) {
            PrimaryButton(
                text = "Set up HindiMate Keyboard",
                onClick = onOpenKeyboardSetup,
                leadingIcon = Icons.Filled.Keyboard,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            SecondaryButton(
                text = "Explore App First",
                onClick = onFinishOnboarding,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BenefitCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    val spacing = HindiMateTheme.spacing
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(spacing.xs + 2.dp)
                        .size(22.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(spacing.md))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
