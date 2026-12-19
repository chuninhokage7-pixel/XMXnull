package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val NexusShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun MyApplicationTheme(
    accentPreset: AccentPreset = AccentPreset.CYAN,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = Color(0xFF04090F),
        primaryContainer = accentPreset.container,
        onPrimaryContainer = accentPreset.bright,
        secondary = AccentAmber,
        onSecondary = Color(0xFF1A1204),
        secondaryContainer = AccentAmberDim,
        onSecondaryContainer = AccentAmber,
        tertiary = AccentEmerald,
        onTertiary = Color(0xFF041A10),
        tertiaryContainer = AccentEmeraldDim,
        onTertiaryContainer = AccentEmerald,
        error = AccentCoral,
        onError = Color(0xFFFFFFFF),
        errorContainer = AccentCoralDim,
        onErrorContainer = AccentCoral,
        background = VoidBlack,
        onBackground = TextPrimary,
        surface = SurfaceObsidian,
        onSurface = TextPrimary,
        surfaceVariant = CardGraphite,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = VoidBlack,
        surfaceContainerLow = SurfaceObsidian,
        surfaceContainer = PanelObsidian,
        surfaceContainerHigh = CardGraphite,
        surfaceContainerHighest = CardElevated,
        outline = BorderHairline,
        outlineVariant = BorderSubtle
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NexusTypography,
        shapes = NexusShapes,
        content = content
    )
}
