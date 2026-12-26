package com.hindimate.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hindimate.core.designsystem.theme.HindiMateTheme

/**
 * Full-bleed Midnight Navy -> Electric Cobalt header inspired by editorial fitness/productivity dashboards.
 */
@Composable
fun NavyHeroHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    includeStatusBarPadding: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val brand = HindiMateTheme.brand
    val spacing = HindiMateTheme.spacing
    val gradient = Brush.linearGradient(
        colors = listOf(brand.heroNavyStart, brand.heroNavyMid, brand.heroNavyEnd)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(gradient)
    ) {
        SteppedBarsBackdrop(
            barColor = brand.heroBarAccent.copy(alpha = 0.22f),
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(
                    start = spacing.md,
                    end = spacing.md,
                    top = spacing.sm,
                    bottom = spacing.md
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onNavigateBack != null) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Navigate back",
                                tint = brand.onHero
                            )
                        }
                        Spacer(modifier = Modifier.width(spacing.xs))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = brand.onHero,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = brand.onHeroMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }

            if (bottomContent != null) {
                Spacer(modifier = Modifier.height(spacing.sm))
                bottomContent()
            }
        }
    }
}

/**
 * Signature Midnight Navy hero card with stepped geometric accent bars and an optional crisp action button.
 */
@Composable
fun HeroSteppedCard(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    footerContent: (@Composable RowScope.() -> Unit)? = null
) {
    val brand = HindiMateTheme.brand
    val spacing = HindiMateTheme.spacing
    val shape = RoundedCornerShape(12.dp)
    val gradient = Brush.linearGradient(
        colors = listOf(brand.heroNavyStart, brand.heroNavyMid, brand.heroNavyEnd)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gradient)
            .then(if (onCardClick != null) Modifier.clickable(onClick = onCardClick) else Modifier)
    ) {
        SteppedBarsBackdrop(
            barColor = brand.heroBarAccent.copy(alpha = 0.30f),
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md)
        ) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = brand.onHeroMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = brand.onHero
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = brand.onHeroMuted
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (footerContent != null) {
                        footerContent()
                    }
                }
                if (actionLabel != null && onActionClick != null) {
                    Button(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brand.heroActionFill,
                            contentColor = brand.onHero
                        )
                    ) {
                        Text(
                            text = actionLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Cobalt square badge inspired by date/workout chips in editorial dashboards.
 */
@Composable
fun CobaltSquareBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = HindiMateTheme.brand.badgeFill,
    contentColor: Color = HindiMateTheme.brand.onBadge
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun CobaltNumberBadge(
    numberText: String,
    captionText: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = HindiMateTheme.brand.badgeFill,
    contentColor: Color = HindiMateTheme.brand.onBadge
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = numberText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 17.sp
                ),
                color = contentColor
            )
            Text(
                text = captionText.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                ),
                color = contentColor.copy(alpha = 0.86f)
            )
        }
    }
}

/**
 * Micro-uppercase section header with optional right-aligned cobalt action link.
 */
@Composable
fun EditorialSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SteppedBarsBackdrop(
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barFractions = listOf(0.28f, 0.44f, 0.62f, 0.48f, 0.78f, 0.92f)
        val totalBars = barFractions.size
        val gap = 6.dp.toPx()
        val barWidth = (size.width * 0.56f) / totalBars
        val startX = size.width - (barWidth + gap) * totalBars - 8.dp.toPx()

        barFractions.forEachIndexed { index, heightFrac ->
            val barH = size.height * heightFrac
            val left = startX + index * (barWidth + gap)
            val top = size.height - barH
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, barH + 8.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}
