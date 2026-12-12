package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.settings.AccentColor
import com.example.data.settings.ThemeMode

// Netral elegan ala grouped-list iOS: gelap #121212 / terang #FAFAFA,
// kartu kelompok surfaceVariant, aksen lembut pilihan pengguna.
private fun darkScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color(0xFF0B1210),
    primaryContainer = accent.copy(alpha = 0.22f),
    onPrimaryContainer = Color(0xFFE8F4F4),
    secondary = SeafoamSecondary,
    onSecondary = OnSeafoamSecondary,
    secondaryContainer = SeafoamContainer,
    onSecondaryContainer = OnSeafoamContainer,
    tertiary = CinemaGold,
    onTertiary = OnCinemaGold,
    tertiaryContainer = CinemaGoldContainer,
    onTertiaryContainer = OnCinemaGoldContainer,
    background = Color(0xFF0A1116),
    onBackground = MoonlitText,
    surface = Color(0xFF101A21),
    onSurface = MoonlitText,
    surfaceVariant = Color(0xFF1B2831),
    onSurfaceVariant = MistText,
    surfaceContainerLowest = Color(0xFF060D12),
    surfaceContainerLow = Color(0xFF0E1921),
    surfaceContainer = Color(0xFF14222C),
    surfaceContainerHigh = Color(0xFF1B2E3B),
    surfaceContainerHighest = Color(0xFF243B4A),
    outline = Color(0xFF33454F),
    outlineVariant = NightOutlineVariant,
    error = CoralError,
    onError = OnCoralError
)

private fun lightScheme(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFF10201D),
    secondary = Color(0xFF2E7D78),
    onSecondary = Color.White,
    tertiary = Color(0xFF9A6A1F),
    onTertiary = Color.White,
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF101418),
    surface = Color(0xFFFAFAFA),
    onSurface = Color(0xFF101418),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF6B7680),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7FA),
    surfaceContainer = Color(0xFFEFF0F4),
    surfaceContainerHigh = Color(0xFFE7E8EE),
    surfaceContainerHighest = Color(0xFFDEDFE7),
    outline = Color(0xFFC9CCD4),
    outlineVariant = Color(0xFFE1E3EA),
    error = Color(0xFFC62828),
    onError = Color.White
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
    themeMode: ThemeMode = ThemeMode.DARK,
    accent: AccentColor = AccentColor.TEAL,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val accentColor = Color(accent.argb)
    MaterialTheme(
        colorScheme = if (dark) darkScheme(accentColor) else lightScheme(accentColor),
        typography = LayarKitaTypography,
        shapes = LayarKitaShapes,
        content = content
    )
}
