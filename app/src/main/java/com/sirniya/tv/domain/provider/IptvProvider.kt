package com.sirniya.tv.domain.provider

import com.sirniya.tv.domain.model.*

/**
 * Contrat commun à Xtream, Stalker et M3U.
 * L'UI ne connaît que cette interface : changer de serveur ne change rien à l'écran.
 */
interface IptvProvider {
    val server: ServerProfile

    suspend fun authenticate(): Result<AccountInfo>
    suspend fun categories(type: ContentType): Result<List<Category>>
    suspend fun channels(categoryId: String? = null): Result<List<Channel>>
    suspend fun movies(categoryId: String? = null): Result<List<VodItem>>
    /** Complète un film avec son résumé/casting (Xtream : get_vod_info). Par défaut : renvoie le film tel quel. */
    suspend fun movieDetails(movie: VodItem): Result<VodItem> = Result.success(movie)
    suspend fun series(categoryId: String? = null): Result<List<SeriesItem>>
    /** Complète une série avec son résumé/casting (Xtream : get_series_info). Par défaut : renvoie la série telle quelle. */
    suspend fun seriesDetails(series: SeriesItem): Result<SeriesItem> = Result.success(series)
    suspend fun episodes(seriesId: String): Result<List<Episode>>
    suspend fun epg(channelId: String): Result<List<EpgEntry>>

    /** Obtient l'URL finale (Stalker : create_link ; Xtream : construction ; M3U : directe). */
    suspend fun resolveStream(ref: PlayableRef): Result<StreamRequest>
}
