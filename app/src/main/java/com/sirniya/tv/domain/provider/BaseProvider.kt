package com.sirniya.tv.domain.provider

import com.sirniya.tv.domain.model.*
import okhttp3.OkHttpClient

/** Base : toutes les méthodes échouent proprement tant qu'un fournisseur ne les implémente pas. */
abstract class BaseProvider(
    final override val server: ServerProfile,
    protected val http: OkHttpClient,
) : IptvProvider {

    protected fun <T> notYet(what: String): Result<T> =
        Result.failure(NotImplementedError("${server.javaClass.simpleName}.$what pas encore implémenté"))

    override suspend fun authenticate(): Result<AccountInfo> = notYet("authenticate")
    override suspend fun categories(type: ContentType): Result<List<Category>> = notYet("categories")
    override suspend fun channels(categoryId: String?): Result<List<Channel>> = notYet("channels")
    override suspend fun movies(categoryId: String?): Result<List<VodItem>> = notYet("movies")
    override suspend fun series(categoryId: String?): Result<List<SeriesItem>> = notYet("series")
    override suspend fun episodes(seriesId: String): Result<List<Episode>> = notYet("episodes")
    override suspend fun epg(channelId: String): Result<List<EpgEntry>> = notYet("epg")
    override suspend fun resolveStream(ref: PlayableRef): Result<StreamRequest> = notYet("resolveStream")
}
