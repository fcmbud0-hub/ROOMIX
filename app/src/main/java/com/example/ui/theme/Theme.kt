package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoomixDarkColorScheme = darkColorScheme(
    primary = SoftPurple,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepViolet.copy(alpha = 0.28f),
    onPrimaryContainer = LavenderGlow,
    secondary = LavenderGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = PureWhite,
    tertiary = AmberWarm,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = SilverMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepSpace,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = GraphiteSurface,
    surfaceContainerHighest = SlateElevated,
    outline = GlassBorderBright,
    outlineVariant = GlassBorderSubtle,
    error = RoseDanger,
    onError = ObsidianBlack
)

val RoomixShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RoomixTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoomixDarkColorScheme,
        typography = RoomixTypography,
        shapes = RoomixShapes,
        content = content
    )
}
