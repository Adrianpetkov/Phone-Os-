package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OsosDarkColorScheme = darkColorScheme(
    primary = OsosCyan,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF004D5A),
    onPrimaryContainer = Color(0xFFE0F7FA),
    secondary = OsosElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0D47A1),
    onSecondaryContainer = Color(0xFFE3F2FD),
    tertiary = OsosEmerald,
    onTertiary = Color.Black,
    background = OsosOledBlack,
    onBackground = OsosTextPrimary,
    surface = OsosDarkSurface,
    onSurface = OsosTextPrimary,
    surfaceVariant = OsosCardSurface,
    onSurfaceVariant = OsosTextSecondary,
    outline = OsosDivider,
    outlineVariant = Color(0xFF2C394E)
)

private val OsosLightColorScheme = lightColorScheme(
    primary = OsosCyanDark,
    onPrimary = Color.White,
    secondary = OsosElectricBlue,
    onSecondary = Color.White,
    background = Color(0xFF0A0E17),
    onBackground = OsosTextPrimary,
    surface = OsosDarkSurface,
    onSurface = OsosTextPrimary,
    surfaceVariant = OsosCardSurface,
    onSurfaceVariant = OsosTextSecondary
)

@Composable
fun OsosTheme(
    darkTheme: Boolean = true, // Osos is always ultra-dark OLED by default
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OsosDarkColorScheme,
        typography = Typography,
        content = content
    )
}
