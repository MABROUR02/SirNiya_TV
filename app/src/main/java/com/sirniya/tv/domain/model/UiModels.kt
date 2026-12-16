package com.sirniya.tv.domain.model

/** Carte affichée dans les carrousels de l'accueil. */
data class MediaCard(
    val id: String,
    val serverId: String,
    val title: String,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val isLive: Boolean = false,
    val ref: PlayableRef? = null,
)

/** Une rangée horizontale (« étagère ») de l'accueil. */
data class Shelf(
    val title: String,
    val items: List<MediaCard>,
)

/** Ce que le lecteur doit lire (transmis via AppContainer, sans passer par l'URL de navigation). */
data class NowPlaying(
    val ref: PlayableRef,
    val title: String,
    /** Complément affiché dans « Continuer à regarder » (année, saison/épisode…). */
    val subtitle: String? = null,
    /** Affiche / logo conservé pour la carte de reprise. */
    val imageUrl: String? = null,
)

/** Bandeau principal : affiche du match / programme en cours. */
data class HeroContent(
    val channel: Channel?,
    val title: String,
    val subtitle: String? = null,
    val league: String? = null,
    val imageUrl: String? = null,
    val isLive: Boolean = true,
    val epg: EpgEntry? = null,
)

fun Channel.playableRef(): PlayableRef =
    PlayableRef(serverId = serverId, kind = ContentType.LIVE, id = id, directUrl = directUrl, cmd = cmd)

fun VodItem.playableRef(): PlayableRef =
    PlayableRef(
        serverId = serverId,
        kind = ContentType.VOD,
        id = id,
        extension = containerExtension,
        directUrl = directUrl,
        cmd = cmd,
    )

fun Channel.favoriteKey(): String = "live:$id"
fun VodItem.favoriteKey(): String = "vod:$id"
fun SeriesItem.favoriteKey(): String = "series:$id"
