package com.hindimate.feature.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hindimate.core.designsystem.component.CobaltSquareBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.icon.HindiMateIcons
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.domain.model.EntitlementStatus
import com.hindimate.domain.model.ProPlan

@Composable
fun ProScreen(
    onNavigateBack: () -> Unit,
    onNavigateToWritingAssistant: () -> Unit,
    viewModel: ProViewModel = hiltViewModel()
) {
    val entitlement by viewModel.entitlement.collectAsStateWithLifecycle()
    ProScreenContent(
        entitlement = entitlement,
        plans = viewModel.plans,
        onNavigateBack = onNavigateBack,
        onNavigateToWritingAssistant = onNavigateToWritingAssistant
    )
}

@Composable
internal fun ProScreenContent(
    entitlement: EntitlementStatus,
    plans: List<ProPlan>,
    onNavigateBack: () -> Unit,
    onNavigateToWritingAssistant: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val brand = HindiMateTheme.brand

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "HindiMate Pro",
                subtitle = "Phase 3 & 4 subscription blueprint • Core app stays free",
                onNavigateBack = onNavigateBack
            )
        },
        contentWindowInsets = WindowInsets(0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CobaltSquareBadge(
                        icon = if (entitlement.isPro) Icons.Filled.CheckCircle else HindiMateIcons.Security,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entitlement.isPro) "Pro Active" else "Current Plan: Free Forever (On-Device)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = entitlement.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            EditorialSectionHeader(title = "Included Free (Always ₹0)")
            Spacer(modifier = Modifier.height(spacing.xs))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, brand.hairline)
            ) {
                Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "6-language offline Hinglish/Indic keyboard (HI, MR, GU, TA, TE, BN)",
                        "Adaptive word ranking, next-word predictions & double-space ।",
                        "Midnight Navy, AMOLED Black, Light & Dark keyboard themes",
                        "On-device ML Kit translation, Share-to-HindiMate & WhatsApp Filter"
                    ).forEach { feature ->
                        FeatureCheckRow(text = feature)
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            EditorialSectionHeader(title = "Planned Pro Subscription Tiers")
            Spacer(modifier = Modifier.height(spacing.xs))

            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                plans.forEach { plan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = if (plan.badge != null) 1.5.dp else 1.dp,
                            color = if (plan.badge != null) MaterialTheme.colorScheme.primary else brand.hairline
                        )
                    ) {
                        Column(modifier = Modifier.padding(spacing.md)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (plan.badge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = plan.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = plan.priceDisplay,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(spacing.sm))
                            HorizontalDivider(color = brand.hairline)
                            Spacer(modifier = Modifier.height(spacing.sm))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                plan.highlights.forEach { line ->
                                    FeatureCheckRow(text = line)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))
            SecondaryButton(
                text = "Try Offline Writing & Tone Helper Now",
                onClick = onNavigateToWritingAssistant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Privacy pledge: Regular keyboard keystrokes never leave your phone. Cloud AI activates strictly on explicit Pro rewrite taps once billing launches.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeatureCheckRow(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
