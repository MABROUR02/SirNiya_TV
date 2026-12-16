package com.sirniya.tv.domain.provider

import android.net.Uri
import android.util.Base64
import com.sirniya.tv.data.getString
import com.sirniya.tv.data.safeCall
import com.sirniya.tv.domain.model.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject

/** Xtream Codes : API player_api.php + URLs de flux construites localement. */
class XtreamProvider(
    private val xt: XtreamServer,
    http: OkHttpClient,
) : BaseProvider(xt, http) {

    private val base: String = normalizeHost(xt.host)

    private fun api(action: String? = null, vararg params: Pair<String, String>): String {
        val b = "$base/player_api.php".toHttpUrl().newBuilder()
            .addQueryParameter("username", xt.username)
            .addQueryParameter("password", xt.password)
        action?.let { b.addQueryParameter("action", it) }
        params.forEach { (k, v) -> b.addQueryParameter(k, v) }
        return b.build().toString()
    }

    override suspend fun authenticate(): Result<AccountInfo> = safeCall {
        val obj = JSONObject(http.getString(api()))
        val ui = obj.optJSONObject("user_info") ?: error("Réponse invalide (user_info manquant)")
        if (ui.optInt("auth", 1) == 0) error("Authentification refusée")
        AccountInfo(
            username = ui.str("username"),
            active = ui.optString("status", "Active").equals("Active", ignoreCase = true),
            expiresAtMillis = ui.str("exp_date")?.toLongOrNull()?.times(1000),
            maxConnections = ui.str("max_connections")?.toIntOrNull(),
        )
    }

    override suspend fun categories(type: ContentType): Result<List<Category>> = safeCall {
        val action = when (type) {
            ContentType.LIVE -> "get_live_categories"
            ContentType.VOD -> "get_vod_categories"
            ContentType.SERIES -> "get_series_categories"
        }
        parseArray(http.getString(api(action))).mapObjects {
            Category(it.optString("category_id"), it.optString("category_name"), type)
        }
    }

    override suspend fun channels(categoryId: String?): Result<List<Channel>> = safeCall {
        val url = if (categoryId == null) api("get_live_streams")
        else api("get_live_streams", "category_id" to categoryId)
        parseArray(http.getString(url)).mapObjects {
            Channel(
                id = it.optString("stream_id"),
                serverId = xt.id,
                name = it.optString("name"),
                logoUrl = it.str("stream_icon"),
                categoryId = it.str("category_id"),
                number = it.str("num")?.toIntOrNull(),
                epgChannelId = it.str("epg_channel_id"),
            )
        }
    }

    override suspend fun movies(categoryId: String?): Result<List<VodItem>> = safeCall {
        val url = if (categoryId == null) api("get_vod_streams")
        else api("get_vod_streams", "category_id" to categoryId)
        parseArray(http.getString(url)).mapObjects {
            VodItem(
                id = it.optString("stream_id"),
                serverId = xt.id,
                title = it.optString("name"),
                posterUrl = it.str("stream_icon"),
                categoryId = it.str("category_id"),
                rating = it.str("rating")?.toFloatOrNull(),
                containerExtension = it.str("container_extension"),
            )
        }
    }

    override suspend fun movieDetails(movie: VodItem): Result<VodItem> = safeCall {
        val obj = JSONObject(http.getString(api("get_vod_info", "vod_id" to movie.id)))
        val info = obj.optJSONObject("info") ?: obj
        val released = info.str("releasedate") ?: info.str("release_date")
        movie.copy(
            title = info.str("name") ?: movie.title,
            posterUrl = info.str("movie_image") ?: movie.posterUrl,
            backdropUrl = backdropUrl(info.opt("backdrop_path")) ?: movie.backdropUrl,
            plot = info.str("plot") ?: info.str("description") ?: movie.plot,
            year = released?.take(4) ?: info.str("year") ?: movie.year,
            rating = info.str("rating")?.toFloatOrNull() ?: movie.rating,
            genre = info.str("genre") ?: movie.genre,
            duration = info.str("duration") ?: movie.duration,
            cast = info.str("cast") ?: info.str("actors") ?: movie.cast,
            director = info.str("director") ?: movie.director,
        )
    }

    override suspend fun series(categoryId: String?): Result<List<SeriesItem>> = safeCall {
        val url = if (categoryId == null) api("get_series")
        else api("get_series", "category_id" to categoryId)
        parseArray(http.getString(url)).mapObjects {
            val released = it.str("releaseDate") ?: it.str("releasedate")
            SeriesItem(
                id = it.optString("series_id"),
                serverId = xt.id,
                title = it.optString("name"),
                posterUrl = it.str("cover"),
                backdropUrl = backdropUrl(it.opt("backdrop_path")),
                categoryId = it.str("category_id"),
                year = it.str("year") ?: released?.take(4),
                rating = it.str("rating")?.toFloatOrNull() ?: it.str("rating_5based")?.toFloatOrNull(),
                plot = it.str("plot"),
                genre = it.str("genre"),
                duration = it.str("episode_run_time") ?: it.str("duration"),
                cast = it.str("cast") ?: it.str("actors"),
                director = it.str("director"),
            )
        }
    }

    override suspend fun seriesDetails(series: SeriesItem): Result<SeriesItem> = safeCall {
        val obj = JSONObject(http.getString(api("get_series_info", "series_id" to series.id)))
        val info = obj.optJSONObject("info") ?: obj
        val released = info.str("releaseDate") ?: info.str("releasedate") ?: info.str("release_date")
        series.copy(
            title = info.str("name") ?: series.title,
            posterUrl = info.str("cover") ?: series.posterUrl,
            backdropUrl = backdropUrl(info.opt("backdrop_path")) ?: series.backdropUrl,
            plot = info.str("plot") ?: info.str("description") ?: series.plot,
            year = released?.take(4) ?: info.str("year") ?: series.year,
            rating = info.str("rating")?.toFloatOrNull()
                ?: info.str("rating_5based")?.toFloatOrNull()
                ?: series.rating,
            genre = info.str("genre") ?: series.genre,
            duration = info.str("episode_run_time") ?: info.str("duration") ?: series.duration,
            cast = info.str("cast") ?: info.str("actors") ?: series.cast,
            director = info.str("director") ?: series.director,
        )
    }

    override suspend fun episodes(seriesId: String): Result<List<Episode>> = safeCall {
        val obj = JSONObject(http.getString(api("get_series_info", "series_id" to seriesId)))
        val out = mutableListOf<Episode>()

        fun addSeason(seasonHint: Int, arr: JSONArray) {
            for (i in 0 until arr.length()) {
                val e = arr.optJSONObject(i) ?: continue
                val info = e.optJSONObject("info")
                val number = e.optInt("episode_num", i + 1)
                out += Episode(
                    id = e.optString("id"),
                    seriesId = seriesId,
                    season = e.optInt("season", seasonHint),
                    number = number,
                    title = e.optString("title").ifBlank {
                        info?.str("name") ?: "Épisode $number"
                    },
                    plot = info?.str("plot") ?: e.str("plot"),
                    duration = info?.str("duration") ?: e.str("duration"),
                    imageUrl = info?.str("movie_image") ?: e.str("movie_image"),
                    airDate = info?.str("releasedate") ?: e.str("releasedate"),
                    rating = info?.str("rating")?.toFloatOrNull(),
                    containerExtension = e.str("container_extension"),
                )
            }
        }

        when (val eps = obj.opt("episodes")) {
            is JSONObject -> eps.keys().forEach { key ->
                eps.optJSONArray(key)?.let { addSeason(key.toIntOrNull() ?: 1, it) }
            }
            is JSONArray -> for (i in 0 until eps.length()) {
                eps.optJSONArray(i)?.let { addSeason(i + 1, it) }
            }
        }
        out.sortedWith(compareBy({ it.season }, { it.number }))
    }

    override suspend fun epg(channelId: String): Result<List<EpgEntry>> = safeCall {
        val obj = JSONObject(http.getString(api("get_short_epg", "stream_id" to channelId, "limit" to "10")))
        val arr = obj.optJSONArray("epg_listings") ?: return@safeCall emptyList<EpgEntry>()
        arr.mapObjects {
            EpgEntry(
                channelId = channelId,
                title = decodeB64(it.optString("title")),
                description = it.str("description")?.let(::decodeB64),
                startMillis = it.optLong("start_timestamp") * 1000,
                endMillis = it.optLong("stop_timestamp") * 1000,
            )
        }
    }

    override suspend fun resolveStream(ref: PlayableRef): Result<StreamRequest> = safeCall {
        val (folder, ext) = when (ref.kind) {
            ContentType.LIVE -> "live" to (ref.extension ?: xt.output)
            ContentType.VOD -> "movie" to (ref.extension ?: "mp4")
            ContentType.SERIES -> "series" to (ref.extension ?: "mp4")
        }
        val user = Uri.encode(xt.username)
        val pass = Uri.encode(xt.password)
        val streamUrl = "$base/$folder/$user/$pass/${ref.id}.$ext"
        StreamRequest(
            url = streamUrl,
            isLive = ref.kind == ContentType.LIVE,
        )
    }

    // ---- utilitaires ----
    private fun parseArray(text: String): JSONArray {
        val t = text.trim()
        return if (t.startsWith("[")) JSONArray(t) else JSONArray()   // certains serveurs renvoient {} si vide
    }

    private inline fun <T> JSONArray.mapObjects(f: (JSONObject) -> T): List<T> =
        List(length()) { f(getJSONObject(it)) }

    private fun JSONObject.str(name: String): String? =
        if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }

    private fun decodeB64(s: String): String = try {
        String(Base64.decode(s, Base64.DEFAULT), Charsets.UTF_8)
    } catch (e: IllegalArgumentException) {
        s
    }

    private fun backdropUrl(v: Any?): String? = when (v) {
        is String -> v.takeIf { it.isNotBlank() && it != "null" }
        is JSONArray -> (0 until v.length())
            .mapNotNull { i -> v.optString(i).takeIf { it.isNotBlank() && it != "null" } }
            .firstOrNull()
        else -> null
    }

    private companion object {
        fun normalizeHost(raw: String): String {
            var h = raw.trim().trimEnd('/')
            if (!h.startsWith("http://", true) && !h.startsWith("https://", true)) h = "http://$h"
            return h
        }
    }
}
