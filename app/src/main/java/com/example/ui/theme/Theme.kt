package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LayarKitaDarkColorScheme = darkColorScheme(
    primary = TealAccent,
    onPrimary = OnTealAccent,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SeafoamSecondary,
    onSecondary = OnSeafoamSecondary,
    secondaryContainer = SeafoamContainer,
    onSecondaryContainer = OnSeafoamContainer,
    tertiary = CinemaGold,
    onTertiary = OnCinemaGold,
    tertiaryContainer = CinemaGoldContainer,
    onTertiaryContainer = OnCinemaGoldContainer,
    background = NightAbyss,
    onBackground = MoonlitText,
    surface = NightSurface,
    onSurface = MoonlitText,
    surfaceVariant = NightContainer,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = NightContainerLowest,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = CoralError,
    onError = OnCoralError
)

private val LayarKitaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LayarKitaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LayarKitaDarkColorScheme,
        typography = LayarKitaTypography,
        shapes = LayarKitaShapes,
        content = content
    )
}
