package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintSageContainer,
    onPrimaryContainer = ForestGreen,
    secondary = ForestGreenDark,
    onSecondary = Color.White,
    secondaryContainer = SoftSageTint,
    onSecondaryContainer = ForestGreen,
    tertiary = GoldAccent,
    background = BackgroundWarmCream,
    onBackground = TextPrimaryInk,
    surface = SurfacePureWhite,
    onSurface = TextPrimaryInk,
    surfaceVariant = SoftSageTint,
    onSurfaceVariant = TextSecondaryMuted,
    outline = DividerSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryGreen,
    onPrimary = DarkBackground,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkPrimaryGreen,
    secondary = DarkPrimaryGreen,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = GoldAccent,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = Color(0xFF2E3D33)
)

@Composable
fun AlQuranTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
