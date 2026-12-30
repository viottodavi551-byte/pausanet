package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PausaNetDarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = TextPrimary,
    primaryContainer = BrandBlueContainer,
    onPrimaryContainer = BrandBlueSoft,
    secondary = StatusCyan,
    onSecondary = BgGraphite,
    secondaryContainer = SurfaceControl,
    onSecondaryContainer = TextPrimary,
    tertiary = StatusActiveGreen,
    onTertiary = BgGraphite,
    background = BgGraphite,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BgGraphite,
    surfaceContainerLow = NavBarBg,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardElevated,
    surfaceContainerHighest = SurfaceControl,
    outline = BorderSubtle,
    outlineVariant = BorderStrong,
    error = StatusPausedRed,
    onError = TextPrimary
)

val PausaNetShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun PausaNetTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PausaNetDarkColorScheme,
        typography = AppTypography,
        shapes = PausaNetShapes,
        content = content
    )
}
