package com.sirniya.tv.domain.model

import kotlinx.serialization.Serializable

enum class ContentType { LIVE, VOD, SERIES }

data class Category(
    val id: String,
    val name: String,
    val type: ContentType,
)

data class Channel(
    val id: String,
    val serverId: String,
    val name: String,
    val logoUrl: String? = null,
    val categoryId: String? = null,
    val number: Int? = null,
    val epgChannelId: String? = null,
    /** Pour M3U : URL directe. Pour Xtream/Stalker : null, résolue via resolveStream(). */
    val directUrl: String? = null,
    /** Pour Stalker : commande du portail (ex: "ffrt http://localhost/ch/123"). */
    val cmd: String? = null,
)

data class VodItem(
    val id: String,
    val serverId: String,
    val title: String,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val categoryId: String? = null,
    val year: String? = null,
    val rating: Float? = null,
    val plot: String? = null,
    val genre: String? = null,
    val duration: String? = null,
    val cast: String? = null,
    val director: String? = null,
    val containerExtension: String? = null,
    val directUrl: String? = null,
    val cmd: String? = null,
)

data class SeriesItem(
    val id: String,
    val serverId: String,
    val title: String,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val categoryId: String? = null,
    val year: String? = null,
    val rating: Float? = null,
    val plot: String? = null,
    val genre: String? = null,
    /** Durée moyenne d'un épisode (ex. « 45 min »). */
    val duration: String? = null,
    val cast: String? = null,
    val director: String? = null,
)

data class Episode(
    val id: String,
    val seriesId: String,
    val season: Int,
    val number: Int,
    val title: String,
    val plot: String? = null,
    val duration: String? = null,
    val imageUrl: String? = null,
    val airDate: String? = null,
    val rating: Float? = null,
    val containerExtension: String? = null,
    val directUrl: String? = null,
    val cmd: String? = null,
)

data class EpgEntry(
    val channelId: String,
    val title: String,
    val description: String? = null,
    val startMillis: Long,
    val endMillis: Long,
) {
    fun isLiveAt(now: Long) = now in startMillis until endMillis
}

/** Informations de compte affichées en en-tête (ex: « 38032 canaux · expire 2027-10-15 »). */
data class AccountInfo(
    val username: String? = null,
    val active: Boolean = true,
    val expiresAtMillis: Long? = null,
    val maxConnections: Int? = null,
    val channelCount: Int? = null,
)

/** Référence unique vers un élément lisible, indépendante du type de serveur. */
@Serializable
data class PlayableRef(
    val serverId: String,
    val kind: ContentType,
    val id: String,
    val extension: String? = null,
    val directUrl: String? = null,
    val cmd: String? = null,
)

/** Requête de lecture prête pour Media3 (URL + en-têtes HTTP éventuels). */
data class StreamRequest(
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val isLive: Boolean = true,
    /** Force la lecture à sortir par le réseau sous-jacent (contourne le VPN). */
    val bypassVpn: Boolean = false,
)

/** Match sportif pour l'écran « Deporte en directo » (déduit des noms de chaînes). */
data class SportEvent(
    val id: String,
    val league: String?,
    val home: String,
    val away: String?,
    val startMillis: Long?,
    val isLive: Boolean,
    val channels: List<Channel>,
)

/**
 * Sépare « Équipe A vs Équipe B » (ou « - », « contra »...) en deux noms.
 * Retourne (null, null) si le libellé ne ressemble pas à un match.
 */
fun splitMatchName(name: String): Pair<String?, String?> {
    val clean = name.substringAfterLast(':', name).trim().ifBlank { name.trim() }
    for (sep in listOf(" vs ", " VS ", " v ", " - ", " – ", " contra ", " c. ")) {
        val i = clean.indexOf(sep, ignoreCase = true)
        if (i > 0 && i + sep.length < clean.length) {
            val home = clean.substring(0, i).trim()
            val away = clean.substring(i + sep.length).trim()
            if (home.isNotBlank() && away.isNotBlank()) return home to away
        }
    }
    return null to null
}
