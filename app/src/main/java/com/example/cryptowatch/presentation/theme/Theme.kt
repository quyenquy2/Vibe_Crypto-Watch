package com.example.cryptowatch.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BitFundsDark,
    onPrimary = Color.White,
    primaryContainer = BitFundsSoftSky,
    onPrimaryContainer = BitFundsDark,
    secondary = AccentBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E40AF),
    tertiary = CryptoGreen,
    onTertiary = Color.White,
    background = BitFundsCanvas,
    onBackground = BitFundsDark,
    surface = BitFundsCard,
    onSurface = BitFundsDark,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = BitFundsMuted,
    outline = BitFundsBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = BitFundsDark,
    primaryContainer = BitFundsDarkSurface,
    onPrimaryContainer = Color.White,
    secondary = AccentBlue,
    onSecondary = Color.White,
    background = Color(0xFF0B0F19),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF131B2E),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

@Composable
fun CryptoWatchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
