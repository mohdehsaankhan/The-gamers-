package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GamersColorScheme = darkColorScheme(
    primary = CyberGreen,
    secondary = CyberOrange,
    tertiary = AccentBlue,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = RiskRed,
    onError = Color.White,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    outline = GridBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the cool cyber-gaming vibe
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve our tailored branding
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GamersColorScheme,
        typography = Typography,
        content = content
    )
}
