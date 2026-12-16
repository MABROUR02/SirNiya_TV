package com.sirniya.tv.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Favoris locaux (chaînes, films, séries). Peu sensibles : SharedPreferences simples. */
class FavoritesRepository(context: Context) {

    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    private val _ids = MutableStateFlow(
        prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet()
    )
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(key: String) {
        val next = _ids.value.toMutableSet()
        if (!next.add(key)) next.remove(key)
        _ids.value = next
        prefs.edit().putStringSet(KEY, next).apply()
    }

    fun isFavorite(key: String): Boolean = key in _ids.value

    private companion object {
        const val KEY = "favorite_keys"
    }
}
