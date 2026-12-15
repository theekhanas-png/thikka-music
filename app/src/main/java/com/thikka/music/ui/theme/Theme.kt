package com.thikka.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ThikkaDarkColors = darkColorScheme(
    primary = Color(0xFFFF4D6D),
    onPrimary = Color.White,
    secondary = Color(0xFF7B61FF),
    onSecondary = Color.White,
    background = Color(0xFF0B0B0F),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF14141C),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF1E1E2A),
    onSurfaceVariant = Color(0xFFB4B4C2)
)

@Composable
fun ThikkaMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ThikkaDarkColors,
        typography = ThikkaTypography,
        content = content
    )
}
