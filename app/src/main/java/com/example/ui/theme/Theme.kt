package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CricketMotionColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = OnElectricBlue,
    primaryContainer = ElectricBlueDim,
    onPrimaryContainer = ElectricBlueBright,
    secondary = NeonGreen,
    onSecondary = OnNeonGreen,
    secondaryContainer = NeonGreenDim,
    onSecondaryContainer = NeonGreenBright,
    tertiary = CyberCyan,
    onTertiary = ObsidianVoid,
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceElevated,
    surfaceContainerHighest = StudioSurfaceHigh,
    outline = StudioBorder,
    outlineVariant = StudioBorderBright,
    error = CoralError,
    onError = ObsidianVoid,
    errorContainer = CoralSurface,
    onErrorContainer = CoralError,
)

private val CricketMotionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun CricketMotionTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CricketMotionColorScheme,
        typography = CricketMotionTypography,
        shapes = CricketMotionShapes,
        content = content,
    )
}
