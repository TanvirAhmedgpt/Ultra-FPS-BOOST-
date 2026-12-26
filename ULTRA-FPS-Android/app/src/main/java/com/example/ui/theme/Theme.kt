package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val UltraFpsColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidBlack,
    primaryContainer = HudCardElevated,
    onPrimaryContainer = ElectricCyan,
    secondary = NeonBlue,
    onSecondary = TextPrimary,
    secondaryContainer = HudCard,
    onSecondaryContainer = TextPrimary,
    tertiary = PlasmaPurple,
    onTertiary = TextPrimary,
    tertiaryContainer = Color(0xFF1F1638),
    onTertiaryContainer = CyberMagenta,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = HudCard,
    onSurfaceVariant = TextSecondary,
    outline = HudBorder,
    outlineVariant = HudBorderBright,
    error = CrimsonAlert,
    onError = TextPrimary
)

private val UltraFpsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UltraFpsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltraFpsColorScheme,
        typography = AppTypography,
        shapes = UltraFpsShapes,
        content = content
    )
}
