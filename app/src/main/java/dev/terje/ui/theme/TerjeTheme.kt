package dev.terje.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TerjeColors = darkColorScheme(
    primary = Color(0xFFD7D7D2),
    onPrimary = Color(0xFF171816),
    secondary = Color(0xFFAAAFA8),
    background = Color(0xFF10110F),
    onBackground = Color(0xFFE8E9E3),
    surface = Color(0xFF1A1C19),
    onSurface = Color(0xFFE8E9E3),
    surfaceVariant = Color(0xFF292C27),
    onSurfaceVariant = Color(0xFFB2B6AD),
    outline = Color(0xFF42463F)
)

@Composable
fun TerjeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TerjeColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
