package com.example.mydscumi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00C853), // A vibrant green for primary actions
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF005020),
    onPrimaryContainer = Color(0xFFB9FFC8),
    secondary = Color(0xFF00B0FF), // A bright blue for secondary elements
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003F5C),
    onSecondaryContainer = Color(0xFFB3E0FF),
    tertiary = Color(0xFFEEFF41), // A bright yellow for tertiary elements
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF5C6000),
    onTertiaryContainer = Color(0xFFF0FF8C),
    error = Color(0xFFCF6679),
    onError = Color.Black,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF121212), // Dark background
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E), // Slightly lighter surface than background
    onSurface = Color.White,
    surfaceVariant = Color(0xFF424242),
    onSurfaceVariant = Color(0xFFCCCCCC),
    outline = Color(0xFF888888)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF008030), // A darker green for primary actions
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9FFC8),
    onPrimaryContainer = Color(0xFF002108),
    secondary = Color(0xFF006080), // A darker blue for secondary elements
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB3E0FF),
    onSecondaryContainer = Color(0xFF001D2B),
    tertiary = Color(0xFFB0C000), // A darker yellow for tertiary elements
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0FF8C),
    onTertiaryContainer = Color(0xFF333600),
    error = Color(0xFFB00020),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F7FA), // Light background
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF424242),
    outline = Color(0xFFB0B0B0)
)

@Composable
fun MYDSCUMITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}