package com.novamind.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val NovaBg = Color(0xFF0B0D17)
val NovaSurface = Color(0xFF151828)
val NovaViolet = Color(0xFF8B7CFF)
val NovaCyan = Color(0xFF5EE6D8)
val NovaText = Color(0xFFECEEFA)
val NovaMuted = Color(0xFF8A90AB)

val NovaGradient = Brush.linearGradient(listOf(NovaViolet, NovaCyan))

private val Scheme = darkColorScheme(
    primary = NovaViolet,
    onPrimary = Color(0xFF12102B),
    secondary = NovaCyan,
    background = NovaBg,
    onBackground = NovaText,
    surface = NovaSurface,
    onSurface = NovaText,
    surfaceVariant = Color(0xFF1E2237),
    onSurfaceVariant = NovaMuted,
    error = Color(0xFFFF7A8A),
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
