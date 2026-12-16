package com.sirniya.tv.data

import org.json.JSONObject

/** Valeur texte non vide, ou null si absente / JSON null / vide. */
fun JSONObject.strOrNull(name: String): String? =
    if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }
