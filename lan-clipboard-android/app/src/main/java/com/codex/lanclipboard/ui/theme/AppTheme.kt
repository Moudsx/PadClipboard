package com.codex.lanclipboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ScreenBackground = Color(0xFF0F1115)
val SurfacePrimary = Color(0xFF151922)
val SurfaceSecondary = Color(0xFF11151D)
val TextPrimary = Color(0xFFEEF2F7)
val TextSecondary = Color(0xFF96A0AF)
val AccentBlue = Color(0xFF5AA2FF)
val AccentBlueSoft = Color(0xFF1A2A42)
val CodeBackground = Color(0xFF0D1219)
val RowBackground = Color(0xFF171C25)
val RowActiveBackground = Color(0xFF1D2430)

private val LanClipboardColorScheme = darkColorScheme(
    primary = AccentBlue,
    background = ScreenBackground,
    surface = SurfacePrimary,
    onSurface = TextPrimary,
    onBackground = TextPrimary
)

@Composable
fun LanClipboardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LanClipboardColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
