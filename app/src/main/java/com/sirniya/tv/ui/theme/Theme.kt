package com.sirniya.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palette SirNiya_TV : orange et noir.
val NightBlack = Color(0xFF0A0806)
val Surface1 = Color(0xFF1E1812)
val AccentOrange = Color(0xFFFFA400)
val FocusOrange = Color(0xFFFFC94D)
val LiveRed = Color(0xFFFF4D4D)
val TextSoft = Color(0xFFC9C0B6)

private val scheme = darkColorScheme(
    primary = AccentOrange,
    background = NightBlack,
    surface = Surface1,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun SirNiyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
