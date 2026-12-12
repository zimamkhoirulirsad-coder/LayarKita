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

// Palet netral elegan semirip BitChord: gelap #121212, kartu #1C1C1E,
// terang #F2F2F7 / permukaan #FAFAFA, teks #F5F5F7 / #1C1C1E,
// kartu kelompok surfaceVariant, aksen lembut pilihan pengguna.
private fun darkScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.22f),
    onPrimaryContainer = Color(0xFFF5F5F7),
    secondary = Color(0xFF98989F),
    onSecondary = Color(0xFF1C1C1E),
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFFF5F5F7),
    tertiary = CinemaGold,
    onTertiary = OnCinemaGold,
    tertiaryContainer = CinemaGoldContainer,
    onTertiaryContainer = OnCinemaGoldContainer,
    background = Color(0xFF121212),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF98989F),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF161618),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF242426),
    surfaceContainerHighest = Color(0xFF2C2C2E),
    outline = Color(0xFF48484A),
    outlineVariant = Color(0xFF2C2C2E),
    error = CoralError,
    onError = OnCoralError
)

private fun lightScheme(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFF10201D),
    secondary = Color(0xFF8E8E93),
    onSecondary = Color.White,
    tertiary = Color(0xFF9A6A1F),
    onTertiary = Color.White,
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF1C1C1E),
    surface = Color(0xFFFAFAFA),
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF8E8E93),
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
    accent: AccentColor = AccentColor.BLUE,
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
