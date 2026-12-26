package com.hindimate.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.component.CobaltNumberBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.feature.keyboardsetup.HinglishDemoIllustration

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
    onOpenKeyboardSetup: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand
    val gradient = Brush.linearGradient(
        colors = listOf(brand.heroNavyStart, brand.heroNavyMid, brand.heroNavyEnd)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Midnight Navy Hero with live visual Hinglish -> Hindi demo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .statusBarsPadding()
                    .padding(horizontal = spacing.lg, vertical = spacing.lg)
            ) {
                Column {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = brand.onHero.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "नमस्ते • HindiMate",
                            style = MaterialTheme.typography.labelLarge,
                            color = brand.onHero,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    Text(
                        text = "Type naturally.\nCommunicate in your language.",
                        style = MaterialTheme.typography.displaySmall,
                        color = brand.onHero
                    )

                    Spacer(modifier = Modifier.height(spacing.xs))

                    Text(
                        text = "Type Hinglish in WhatsApp, Telegram, or SMS and get instant Hindi script — completely offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.onHeroMuted
                    )

                    Spacer(modifier = Modifier.height(spacing.md))

                    HinglishDemoIllustration()
                }
            }

            // Clear 3-step visual overview of what the user needs to do
            Column(modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.lg)) {
                EditorialSectionHeader(title = "Quick 2-Minute Setup")
                Spacer(modifier = Modifier.height(spacing.sm))

                OnboardingStepRow(
                    stepNumber = "01",
                    stepCaption = "ENABLE",
                    title = "Turn on HindiMate in Android Settings",
                    description = "Allow HindiMate as an on-screen keyboard so other apps can use it."
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(vertical = spacing.sm))
                OnboardingStepRow(
                    stepNumber = "02",
                    stepCaption = "SELECT",
                    title = "Switch your active keyboard to HindiMate",
                    description = "Pick HindiMate from the input popup so it opens when you tap any chat box."
                )
                HorizontalDivider(color = brand.hairline, modifier = Modifier.padding(vertical = spacing.sm))
                OnboardingStepRow(
                    stepNumber = "03",
                    stepCaption = "TYPE",
                    title = "Chat & translate privately offline",
                    description = "Zero keystroke logging, instant Hinglish → Hindi, plus offline English ↔ Hindi translation."
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.lg, vertical = spacing.md)
        ) {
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
private fun OnboardingStepRow(
    stepNumber: String,
    stepCaption: String,
    title: String,
    description: String
) {
    val spacing = HindiMateTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xxs),
        verticalAlignment = Alignment.Top
    ) {
        CobaltNumberBadge(
            numberText = stepNumber,
            captionText = stepCaption,
            size = 42.dp
        )
        Spacer(modifier = Modifier.width(spacing.md))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
