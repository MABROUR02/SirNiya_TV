package com.sirniya.tv.update

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.data.getString
import com.sirniya.tv.domain.model.ServerProfile
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient

/**
 * Récupère la liste de serveurs publiée en ligne et l'ajoute à la liste locale.
 *
 * Fichier `servers.json` (à la racine du dépôt GitHub) :
 * {
 *   "all": [ { "type": "xtream", "name": "...", "host": "...", ... } ],
 *   "targets": {
 *     "<numéro de série ou Android ID>": [ { "type": "m3u", ... } ]
 *   }
 * }
 *
 * `all` s'applique à toutes les boxes ; `targets` ne s'applique qu'aux boxes
 * dont le numéro de série ou l'Android ID correspond. Les serveurs déjà
 * présents (même id, ou même type et même nom) ne sont pas dupliqués.
 */
class ServerListUpdater(
    private val context: Context,
    private val http: OkHttpClient,
    private val servers: ServerRepository,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val listSerializer = ListSerializer(ServerProfile.serializer())

    /** Ajoute les serveurs publiés en ligne ; renvoie le nombre ajouté. */
    suspend fun update(): Result<Int> = runCatching {
        val body = http.getString(cacheBusted(SERVERS_URL))
        val root = json.parseToJsonElement(body).jsonObject

        val entries = mutableListOf<ServerProfile>()
        root["all"]?.let { entries += json.decodeFromJsonElement(listSerializer, it) }
        val ids = deviceIdentifiers()
        root["targets"]?.jsonObject?.forEach { (key, value) ->
            if (key in ids) entries += json.decodeFromJsonElement(listSerializer, value)
        }

        var added = 0
        entries.forEach { remote ->
            val exists = servers.servers.value.any { local ->
                local.id == remote.id ||
                    (local.name == remote.name && local::class == remote::class)
            }
            if (!exists) {
                servers.upsert(remote)
                added++
            }
        }
        added
    }

    /** Numéro de série et Android ID de cette box, utilisés par `targets`. */
    private fun deviceIdentifiers(): Set<String> {
        val ids = mutableSetOf<String>()
        runCatching { Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) }
            .getOrNull()?.takeIf { it.isNotBlank() }?.let { ids += it }
        @Suppress("DEPRECATION")
        val serial = runCatching { Build.SERIAL }.getOrNull()
        if (!serial.isNullOrBlank() && !serial.equals("unknown", ignoreCase = true)) ids += serial
        return ids
    }

    private fun cacheBusted(url: String): String {
        val separator = if ('?' in url) '&' else '?'
        return "$url${separator}ts=${System.currentTimeMillis()}"
    }

    companion object {
        /** Liste de serveurs publiée sur GitHub (modifiable avant de reconstruire l'APK). */
        const val SERVERS_URL =
            "https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/servers.json"
    }
}
