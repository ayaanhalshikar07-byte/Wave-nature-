package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val WaveLabColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = SlateVoid,
    primaryContainer = ElectricCyanDim,
    onPrimaryContainer = TextPrimary,
    secondary = AmberVector,
    onSecondary = SlateVoid,
    tertiary = CoralRose,
    onTertiary = TextPrimary,
    background = SlateVoid,
    onBackground = TextPrimary,
    surface = SlatePanel,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextMuted,
    outline = SlateBorder,
    outlineVariant = SlateBorder
)

val WaveLabShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun WaveLabTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WaveLabColorScheme,
        typography = WaveLabTypography,
        shapes = WaveLabShapes,
        content = content
    )
}
