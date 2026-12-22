package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkGlassColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = OnAccentDark,
    primaryContainer = TurquoiseDeep,
    onPrimaryContainer = TextPrimary,
    secondary = CyanAccent,
    onSecondary = OnAccentDark,
    secondaryContainer = BgNavySurface,
    onSecondaryContainer = TextPrimary,
    tertiary = SkyCyan,
    onTertiary = OnAccentDark,
    background = BgObsidian,
    onBackground = TextPrimary,
    surface = BgNavyDeep,
    onSurface = TextPrimary,
    surfaceVariant = BgNavySurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderIdle,
    outlineVariant = GlassBorderHighlight,
    error = CoralError,
    onError = TextPrimary,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SyrianConverterTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkGlassColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
