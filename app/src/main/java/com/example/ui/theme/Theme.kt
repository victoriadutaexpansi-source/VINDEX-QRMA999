package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VitaScanColorScheme = darkColorScheme(
    primary = SurgicalCyan,
    onPrimary = ClinicalBackground,
    primaryContainer = SurgicalCyanContainer,
    onPrimaryContainer = SurgicalCyan,
    secondary = VitalEmerald,
    onSecondary = ClinicalBackground,
    secondaryContainer = VitalEmeraldContainer,
    onSecondaryContainer = VitalEmerald,
    tertiary = ArterialAmber,
    onTertiary = ClinicalBackground,
    tertiaryContainer = ArterialAmberContainer,
    onTertiaryContainer = ArterialAmber,
    error = PulseRose,
    onError = TextPrimary,
    errorContainer = PulseRoseContainer,
    onErrorContainer = PulseRose,
    background = ClinicalBackground,
    onBackground = TextPrimary,
    surface = ClinicalSurface,
    onSurface = TextPrimary,
    surfaceVariant = ClinicalSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = ClinicalBorder,
    outlineVariant = ClinicalGridMajor,
)

private val VitaScanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VitaScanTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VitaScanColorScheme,
        typography = VitaScanTypography,
        shapes = VitaScanShapes,
        content = content,
    )
}
