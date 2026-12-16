package com.sirniya.tv.ui.i18n

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/** Langues proposées dans Ajustes. */
enum class Lang(
    val code: String,
    val nativeLabel: String,
    val rtl: Boolean,
) {
    FR("fr", "Français", false),
    EN("en", "English", false),
    ES("es", "Español", false),
    DE("de", "Deutsch", false),
    AR("ar", "العربية", true);

    companion object {
        fun fromCode(code: String?): Lang = entries.firstOrNull { it.code == code } ?: FR
    }
}

/**
 * Langue courante de l'application. [lang] est un état Compose : tout écran qui
 * appelle [t] se recompose automatiquement quand l'utilisateur change de langue.
 */
object I18n {
    private const val PREFS = "sirniya_settings"
    private const val KEY_LANG = "lang"

    val lang = mutableStateOf(Lang.FR)

    fun load(context: Context) {
        val code = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANG, null)
        lang.value = Lang.fromCode(code)
    }

    fun set(context: Context, value: Lang) {
        lang.value = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, value.code)
            .apply()
    }
}

/** Traduit un texte source (français) dans la langue courante. */
fun t(fr: String): String {
    val table = when (I18n.lang.value) {
        Lang.FR -> FR
        Lang.EN -> EN
        Lang.ES -> ES
        Lang.DE -> DE
        Lang.AR -> AR
    }
    return table[fr] ?: fr
}

/** Traduit puis remplace les jetons %s / %d dans l'ordre des arguments. */
fun tf(fr: String, vararg args: Any): String {
    var s = t(fr)
    for (a in args) {
        s = when {
            s.contains("%d") -> s.replaceFirst("%d", a.toString())
            s.contains("%s") -> s.replaceFirst("%s", a.toString())
            else -> s
        }
    }
    return s
}
