package com.hindimate.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class BrandPalette(
    val heroNavyStart: Color,
    val heroNavyMid: Color,
    val heroNavyEnd: Color,
    val heroBarAccent: Color,
    val heroActionFill: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val hairline: Color,
    val badgeFill: Color,
    val onBadge: Color
)

private val LightBrandPalette = BrandPalette(
    heroNavyStart = HeroNavyStartLight,
    heroNavyMid = HeroNavyMidLight,
    heroNavyEnd = HeroNavyEndLight,
    heroBarAccent = HeroBarAccentLight,
    heroActionFill = HeroActionFillLight,
    onHero = Color.White,
    onHeroMuted = Color(0xFFD6DFFF),
    hairline = LightOutlineVariant,
    badgeFill = CobaltPrimary,
    onBadge = Color.White
)

private val DarkBrandPalette = BrandPalette(
    heroNavyStart = HeroNavyStartDark,
    heroNavyMid = HeroNavyMidDark,
    heroNavyEnd = HeroNavyEndDark,
    heroBarAccent = HeroBarAccentDark,
    heroActionFill = HeroActionFillDark,
    onHero = Color.White,
    onHeroMuted = Color(0xFFC8D4FF),
    hairline = DarkOutlineVariant,
    badgeFill = CobaltPrimary,
    onBadge = Color.White
)

private val LocalBrandPalette = staticCompositionLocalOf { LightBrandPalette }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = CobaltOnPrimary,
    primaryContainer = CobaltPrimaryContainer,
    onPrimaryContainer = CobaltOnPrimaryContainer,
    secondary = NavySecondary,
    onSecondary = NavyOnSecondary,
    secondaryContainer = NavySecondaryContainer,
    onSecondaryContainer = NavyOnSecondaryContainer,
    tertiary = EmeraldTertiary,
    onTertiary = EmeraldOnTertiary,
    tertiaryContainer = EmeraldTertiaryContainer,
    onTertiaryContainer = EmeraldOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltDarkPrimary,
    onPrimary = CobaltDarkOnPrimary,
    primaryContainer = CobaltDarkPrimaryContainer,
    onPrimaryContainer = CobaltDarkOnPrimaryContainer,
    secondary = NavyDarkSecondary,
    onSecondary = NavyDarkOnSecondary,
    secondaryContainer = NavyDarkSecondaryContainer,
    onSecondaryContainer = NavyDarkOnSecondaryContainer,
    tertiary = EmeraldDarkTertiary,
    onTertiary = EmeraldDarkOnTertiary,
    tertiaryContainer = EmeraldDarkTertiaryContainer,
    onTertiaryContainer = EmeraldDarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedDark,
    onError = OnErrorRedDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

object HindiMateTheme {
    val spacing: Spacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val brand: BrandPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandPalette.current
}

@Composable
fun HindiMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val brandPalette = if (darkTheme) DarkBrandPalette else LightBrandPalette

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalBrandPalette provides brandPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HindiMateTypography,
            shapes = HindiMateShapes,
            content = content
        )
    }
}
