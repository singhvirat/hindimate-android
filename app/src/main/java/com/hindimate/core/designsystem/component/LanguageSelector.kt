package com.hindimate.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.theme.HindiMateTheme

@Composable
fun LanguageSelector(
    sourceLabel: String,
    targetLabel: String,
    onSwapClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNavySurface: Boolean = false,
    onSourceClick: (() -> Unit)? = null,
    onTargetClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = if (onNavySurface) {
            Color.White.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = if (onNavySurface) {
            BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HindiMateTheme.spacing.xs, vertical = HindiMateTheme.spacing.xxs + 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LanguagePill(
                label = sourceLabel,
                onClick = onSourceClick,
                onNavySurface = onNavySurface,
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(
                onClick = onSwapClick,
                modifier = Modifier.padding(horizontal = HindiMateTheme.spacing.xs),
                colors = if (onNavySurface) {
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White,
                        contentColor = HindiMateTheme.brand.heroNavyStart
                    )
                } else {
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapHoriz,
                    contentDescription = "Swap languages",
                    modifier = Modifier.size(20.dp)
                )
            }
            LanguagePill(
                label = targetLabel,
                onClick = onTargetClick,
                onNavySurface = onNavySurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LanguagePill(
    label: String,
    onClick: (() -> Unit)?,
    onNavySurface: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = if (onNavySurface) {
            Color.White.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (onNavySurface) Color.White else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
