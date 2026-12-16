package com.sirniya.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NightBlue = Color(0xFF0A0F1C)
val Surface1 = Color(0xFF16233F)
val AccentBlue = Color(0xFF4C9AFF)
val FocusPink = Color(0xFFFF4D9D)
val LiveRed = Color(0xFFFF4D4D)
val TextSoft = Color(0xFFB8C2D9)

private val scheme = darkColorScheme(
    primary = AccentBlue,
    background = NightBlue,
    surface = Surface1,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun SirNiyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
