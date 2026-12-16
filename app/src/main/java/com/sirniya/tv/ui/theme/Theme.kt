package com.sirniya.tv.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

/** Palettes de couleurs disponibles. */
enum class AppPalette(
    val code: String,
    val label: String,
    val bg: Color,
    val surface: Color,
    val accent: Color,
    val focus: Color,
    val live: Color,
    val soft: Color,
) {
    SIGNATURE(
        code = "signature",
        label = "Signature",
        bg = Color(0xFF0A0806),
        surface = Color(0xFF1E1812),
        accent = Color(0xFFFFA400),
        focus = Color(0xFFFFC94D),
        live = Color(0xFFFF4D4D),
        soft = Color(0xFFC9C0B6),
    ),
    CINEMA_NIGHT(
        code = "cinema_night",
        label = "Cinema Night",
        bg = Color(0xFF0A0F1A),
        surface = Color(0xFF141C2B),
        accent = Color(0xFFF5A623),
        focus = Color(0xFF4FC3F7),
        live = Color(0xFFFF4D4F),
        soft = Color(0xFF9AA7BD),
    ),
    STADIUM_NEON(
        code = "stadium_neon",
        label = "Stadium Neon",
        bg = Color(0xFF070B10),
        surface = Color(0xFF111922),
        accent = Color(0xFF00D084),
        focus = Color(0xFF7CFF6B),
        live = Color(0xFFFF3B3B),
        soft = Color(0xFFA8B8C8),
    );

    companion object {
        fun fromCode(code: String?): AppPalette =
            entries.firstOrNull { it.code == code } ?: SIGNATURE
    }
}

/** Thème courant (état Compose) : changer la valeur recompose toute l'app. */
object AppTheme {
    private const val PREFS = "sirniya_settings"
    private const val KEY_THEME = "theme"

    val palette = mutableStateOf(AppPalette.SIGNATURE)

    fun load(context: Context) {
        val code = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, null)
        palette.value = AppPalette.fromCode(code)
    }

    fun set(context: Context, value: AppPalette) {
        palette.value = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, value.code)
            .apply()
    }
}

// Accesseurs conservés pour compatibilité avec les imports existants.
val NightBlack: Color get() = AppTheme.palette.value.bg
val Surface1: Color get() = AppTheme.palette.value.surface
val AccentOrange: Color get() = AppTheme.palette.value.accent
val FocusOrange: Color get() = AppTheme.palette.value.focus
val LiveRed: Color get() = AppTheme.palette.value.live
val TextSoft: Color get() = AppTheme.palette.value.soft

@Composable
fun SirNiyaTheme(content: @Composable () -> Unit) {
    val p = AppTheme.palette.value
    val scheme = darkColorScheme(
        primary = p.accent,
        background = p.bg,
        surface = p.surface,
        onPrimary = Color.Black,
        onBackground = Color.White,
        onSurface = Color.White,
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
