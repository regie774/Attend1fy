package com.attendify.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = Blue100,
    onPrimaryContainer = Blue900,
    secondary = Blue800,
    background = Color(0xFFF6F8FC),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = Color(0xFF47536B)
)

private val DarkColors = darkColorScheme(
    primary = Blue500,
    onPrimary = Color(0xFF00225A),
    primaryContainer = Blue800,
    onPrimaryContainer = Blue100,
    secondary = Blue200,
    background = Color(0xFF0E1420),
    surface = Color(0xFF161E2E),
    surfaceVariant = Color(0xFF232D42),
    onSurfaceVariant = Color(0xFFB4BFD6)
)

@Composable
fun AttendifyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}