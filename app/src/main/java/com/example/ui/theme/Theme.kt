package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HoloDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = SpaceBlack,
    primaryContainer = DeepCobaltShadow,
    onPrimaryContainer = IceCyanCore,
    secondary = NeonPurple,
    onSecondary = SpaceBlack,
    secondaryContainer = DeepPlumShadow,
    onSecondaryContainer = VioletCore,
    tertiary = VictoryGold,
    onTertiary = SpaceBlack,
    background = SpaceBlack,
    onBackground = PrismWhite,
    surface = VoidNavy,
    onSurface = PrismWhite,
    surfaceVariant = GlassPanelSurface,
    onSurfaceVariant = MistSilver,
    surfaceContainerHigh = GlassElevatedSurface,
    outline = GlassBorderSoft,
    outlineVariant = SlateDim,
)

val HoloShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HoloGridTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HoloDarkColorScheme,
        typography = HoloTypography,
        shapes = HoloShapes,
        content = content,
    )
}
