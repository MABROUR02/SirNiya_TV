package com.sirniya.tv.domain.provider

import com.sirniya.tv.data.getString
import com.sirniya.tv.data.safeCall
import com.sirniya.tv.data.strOrNull
import com.sirniya.tv.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Portail Stalker / Ministra, émulation d'un boîtier MAG250.
 * Session : handshake → token → get_profile. Le token est renouvelé automatiquement si le portail le refuse.
 */
class StalkerProvider(
    private val st: StalkerServer,
    http: OkHttpClient,
) : BaseProvider(st, http) {

    // Certaines listes de chaînes sont énormes : délai de lecture élargi.
    private val client: OkHttpClient = http.newBuilder().readTimeout(90, TimeUnit.SECONDS).build()

    // ---- adresses ----
    private val root: String = run {
        var b = st.portalUrl.trim()
        if (!b.startsWith("http://", true) && !b.startsWith("https://", true)) b = "http://$b"
        b.trimEnd('/')
    }
    private val directEndpoint = root.endsWith(".php")
    private val base: String = if (directEndpoint) root.substringBeforeLast('/') else root.removeSuffix("/c")
    private fun candidateEndpoints(): List<String> =
        if (directEndpoint) listOf(root) else listOf("$base/server/load.php", "$base/portal.php")

    // ---- identité du faux boîtier ----
    private val mac = st.macAddress.trim().uppercase()
    private val serial = st.serialNumber?.takeIf { it.isNotBlank() } ?: digest("MD5", mac).take(13)
    private val deviceId = st.deviceId?.takeIf { it.isNotBlank() } ?: digest("SHA-256", mac)
    private val deviceId2 = st.deviceId2?.takeIf { it.isNotBlank() } ?: deviceId

    private fun digest(algo: String, s: String): String =
        MessageDigest.getInstance(algo).digest(s.toByteArray()).joinToString("") { "%02X".format(it) }

    private val userAgent =
        "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"

    private fun headers(token: String?): Map<String, String> = buildMap {
        put("User-Agent", userAgent)
        put("X-User-Agent", "Model: MAG250; Link: WiFi")
        put("Accept", "*/*")
        put("Cookie", "mac=$mac; stb_lang=en; timezone=${st.timezone}")
        if (token != null) put("Authorization", "Bearer $token")
    }

    // ---- session ----
    private val sessionMutex = Mutex()
    @Volatile private var token: String? = null
    @Volatile private var endpoint: String? = null

    private suspend fun ensureSession(force: Boolean = false) {
        sessionMutex.withLock {
            if (!force && token != null) return
            var lastError: Throwable? = null
            for (ep in endpoint?.let { listOf(it) } ?: candidateEndpoints()) {
                try {
                    val hs = rawJs(ep, null, "stb", "handshake", "token" to "")
                    val tk = (hs as? JSONObject)?.strOrNull("token") ?: throw IOException("Handshake sans token")
                    rawJs(ep, tk, "stb", "get_profile", *profileParams())
                    endpoint = ep
                    token = tk
                    return
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                }
            }
            throw lastError ?: IOException("Portail injoignable")
        }
    }

    private fun profileParams(): Array<Pair<String, String>> = arrayOf(
        "hd" to "1",
        "ver" to "ImageDescription: 0.2.18-r14-pub-250; PORTAL version: 5.6.1; API Version: JS API version: 328; STB API version: 134",
        "num_banks" to "2",
        "sn" to serial,
        "stb_type" to "MAG250",
        "client_type" to "STB",
        "image_version" to "218",
        "video_out" to "hdmi",
        "device_id" to deviceId,
        "device_id2" to deviceId2,
        "signature" to "",
        "auth_second_step" to "1",
        "hw_version" to "1.7-BD-00",
        "not_valid_token" to "0",
        "metrics" to "{\"mac\":\"$mac\",\"sn\":\"$serial\",\"type\":\"STB\",\"model\":\"MAG250\",\"uid\":\"\",\"random\":\"\"}",
        "api_signature" to "263",
        "prehash" to "",
    )

    /** Appel brut : renvoie le contenu de la clé "js" de la réponse. */
    private suspend fun rawJs(
        ep: String,
        tk: String?,
        type: String,
        action: String,
        vararg extra: Pair<String, String>,
    ): Any {
        val b = ep.toHttpUrl().newBuilder()
            .addQueryParameter("type", type)
            .addQueryParameter("action", action)
        extra.forEach { (k, v) -> b.addQueryParameter(k, v) }
        b.addQueryParameter("JsHttpRequest", "1-xml")

        val text = client.getString(b.build().toString(), headers(tk)).trim().removePrefix("\uFEFF")
        val json = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw IOException("Réponse non valide du portail (adresse MAC refusée ?)")
        }
        return json.opt("js") ?: throw IOException("Réponse du portail sans données")
    }

    /** Appel avec session ; en cas d'échec réseau/autorisation, une seule reconnexion puis nouvel essai. */
    private suspend fun js(type: String, action: String, vararg extra: Pair<String, String>): Any {
        ensureSession()
        return try {
            rawJs(endpoint!!, token, type, action, *extra)
        } catch (e: IOException) {
            ensureSession(force = true)
            rawJs(endpoint!!, token, type, action, *extra)
        }
    }

    // ---- API ----
    override suspend fun authenticate(): Result<AccountInfo> = safeCall {
        ensureSession(force = true)
        val info = safeCall { js("account_info", "get_main_info") as? JSONObject }.getOrNull()
        AccountInfo(
            username = mac,
            active = true,
            expiresAtMillis = parseDate(info?.strOrNull("end_date") ?: info?.strOrNull("expire_billing_date")),
        )
    }

    override suspend fun categories(type: ContentType): Result<List<Category>> = safeCall {
        val (t, a) = when (type) {
            ContentType.LIVE -> "itv" to "get_genres"
            ContentType.VOD -> "vod" to "get_categories"
            ContentType.SERIES -> "series" to "get_categories"
        }
        val arr = js(t, a) as? JSONArray ?: JSONArray()
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (id == "*" || id.isBlank()) null else Category(id, o.optString("title"), type)
        }
    }

    private val channelMutex = Mutex()
    private var channelCache: List<Channel>? = null

    private suspend fun allChannels(): List<Channel> = channelMutex.withLock {
        channelCache ?: loadChannels().also { channelCache = it }
    }

    private suspend fun loadChannels(): List<Channel> {
        val res = js("itv", "get_all_channels")
        val data = (res as? JSONObject)?.optJSONArray("data") ?: (res as? JSONArray) ?: return emptyList()
        return (0 until data.length()).mapNotNull { i ->
            val o = data.optJSONObject(i) ?: return@mapNotNull null
            Channel(
                id = o.optString("id"),
                serverId = st.id,
                name = o.optString("name"),
                logoUrl = logoUrl(o.strOrNull("logo")),
                categoryId = o.strOrNull("tv_genre_id"),
                number = o.strOrNull("number")?.toIntOrNull(),
                epgChannelId = o.strOrNull("xmltv_id"),
                cmd = o.strOrNull("cmd"),
            )
        }
    }

    override suspend fun channels(categoryId: String?): Result<List<Channel>> = safeCall {
        allChannels().filter { categoryId == null || it.categoryId == categoryId }
    }

    override suspend fun movies(categoryId: String?): Result<List<VodItem>> = safeCall {
        fetchOrdered("vod", categoryId).map {
            VodItem(
                id = it.optString("id"),
                serverId = st.id,
                title = it.optString("name"),
                posterUrl = absoluteUrl(it.strOrNull("screenshot_uri")),
                categoryId = it.strOrNull("category_id"),
                year = it.strOrNull("year"),
                rating = it.strOrNull("rating_imdb")?.toFloatOrNull(),
                plot = it.strOrNull("description"),
                cmd = it.strOrNull("cmd"),
            )
        }
    }

    override suspend fun series(categoryId: String?): Result<List<SeriesItem>> = safeCall {
        fetchOrdered("series", categoryId).map {
            SeriesItem(
                id = it.optString("id"),
                serverId = st.id,
                title = it.optString("name"),
                posterUrl = absoluteUrl(it.strOrNull("screenshot_uri")),
                categoryId = it.strOrNull("category_id"),
                year = it.strOrNull("year"),
                plot = it.strOrNull("description"),
            )
        }
    }

    /**
     * Les saisons arrivent avec la liste de leurs épisodes (champ "series").
     * L'id d'un épisode est "<idSaison>:<numéro>" et sa commande est celle de la saison.
     */
    override suspend fun episodes(seriesId: String): Result<List<Episode>> = safeCall {
        val res = js(
            "series", "get_ordered_list",
            "movie_id" to seriesId, "season_id" to "0", "episode_id" to "0", "p" to "1",
        ) as? JSONObject
        val data = res?.optJSONArray("data") ?: return@safeCall emptyList<Episode>()

        val out = mutableListOf<Episode>()
        for (i in 0 until data.length()) {
            val season = data.optJSONObject(i) ?: continue
            val seasonNo = Regex("(\\d+)").find(season.optString("name"))?.value?.toIntOrNull() ?: (i + 1)
            val cmd = season.strOrNull("cmd")
            val eps = season.optJSONArray("series")
            if (eps != null && eps.length() > 0) {
                for (j in 0 until eps.length()) {
                    val n = eps.optInt(j, j + 1)
                    out += Episode(
                        id = "${season.optString("id")}:$n",
                        seriesId = seriesId,
                        season = seasonNo,
                        number = n,
                        title = "Épisode $n",
                        cmd = cmd,
                    )
                }
            } else {
                out += Episode(
                    id = season.optString("id"),
                    seriesId = seriesId,
                    season = 1,
                    number = i + 1,
                    title = season.optString("name"),
                    cmd = cmd,
                )
            }
        }
        out.sortedWith(compareBy({ it.season }, { it.number }))
    }

    override suspend fun epg(channelId: String): Result<List<EpgEntry>> = safeCall {
        val arr = js("itv", "get_short_epg", "ch_id" to channelId, "size" to "10") as? JSONArray
            ?: return@safeCall emptyList<EpgEntry>()
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val start = o.optLong("start_timestamp")
            val stop = o.optLong("stop_timestamp")
            if (start <= 0 || stop <= 0) null
            else EpgEntry(
                channelId = channelId,
                title = o.optString("name"),
                description = o.strOrNull("descr"),
                startMillis = start * 1000,
                endMillis = stop * 1000,
            )
        }
    }

    override suspend fun resolveStream(ref: PlayableRef): Result<StreamRequest> = safeCall {
        val cmd = ref.cmd ?: error("Commande du portail manquante")
        val (type, series) = when (ref.kind) {
            ContentType.LIVE -> "itv" to ""
            ContentType.VOD -> "vod" to ""
            ContentType.SERIES -> "vod" to ref.id.substringAfter(':', "")
        }
        val res = js(
            type, "create_link",
            "cmd" to cmd, "series" to series,
            "forced_storage" to "undefined", "disable_ad" to "0", "download" to "0",
        ) as? JSONObject
        val raw = res?.strOrNull("cmd") ?: cmd
        val playUrl = Regex("https?://\\S+").find(raw)?.value ?: error("Aucune URL de flux reçue du portail")
        if (playUrl.contains("://localhost")) error("Lien non résolu par le portail (abonnement ou MAC non autorisé ?)")

        val (url, bypassVpn) = resolvePlayUrl(playUrl)
        if (url.contains("://localhost")) {
            error("Lien non résolu par le portail (abonnement ou MAC non autorisé ?)")
        }
        StreamRequest(
            url = url,
            headers = mapOf("User-Agent" to userAgent, "X-User-Agent" to "Model: MAG250; Link: WiFi"),
            isLive = ref.kind == ContentType.LIVE,
            bypassVpn = bypassVpn,
        )
    }

    /**
     * Certains portails répondent 302 vers le vrai serveur de diffusion (souvent
     * une IP distincte que le fournisseur refuse si le VPN est actif). On résout
     * la redirection ici, via le réseau par défaut (VPN) : le lecteur ne joindra
     * plus que le serveur final et pourra basculer sur le réseau sous-jacent.
     */
    private suspend fun resolvePlayUrl(playUrl: String): Pair<String, Boolean> =
        withContext(Dispatchers.IO) {
            val noRedirects = client.newBuilder()
                .followRedirects(false)
                .followSslRedirects(false)
                .build()
            val request = Request.Builder()
                .url(playUrl)
                .header("User-Agent", userAgent)
                .header("X-User-Agent", "Model: MAG250; Link: WiFi")
                .build()

            val location = runCatching {
                noRedirects.newCall(request).execute().use { resp ->
                    resp.header("Location")?.let { loc ->
                        resp.request.url.resolve(loc)?.toString() ?: loc
                    }
                }
            }.getOrNull()

            if (location.isNullOrBlank()) return@withContext playUrl to false

            val portalHost = runCatching { root.toHttpUrl().host }.getOrDefault("")
            val targetHost = runCatching { location.toHttpUrl().host }.getOrDefault("")
            val bypass = portalHost.isNotBlank() && targetHost.isNotBlank() && targetHost != portalHost
            location to bypass
        }

    // ---- utilitaires ----

    /** Parcourt les pages d'une liste (films/séries) ; plafonné pour ne pas saturer la mémoire. */
    private suspend fun fetchOrdered(type: String, categoryId: String?): List<JSONObject> {
        val out = ArrayList<JSONObject>()
        var page = 1
        var maxPage = 1
        while (page <= maxPage && page <= MAX_PAGES) {
            val obj = js(
                type, "get_ordered_list",
                "category" to (categoryId ?: "*"), "sortby" to "added", "p" to page.toString(),
            ) as? JSONObject ?: break
            val data = obj.optJSONArray("data") ?: break
            if (data.length() == 0) break
            for (i in 0 until data.length()) data.optJSONObject(i)?.let { out.add(it) }
            val total = obj.optInt("total_items", 0)
            val perPage = obj.optInt("max_page_items", data.length())
            if (perPage <= 0) break
            maxPage = (total + perPage - 1) / perPage
            page++
        }
        return out
    }

    private fun logoUrl(logo: String?): String? = when {
        logo == null -> null
        logo.startsWith("http", true) -> logo
        else -> "$base/misc/logos/320/$logo"
    }

    private fun absoluteUrl(u: String?): String? = u?.takeIf { it.startsWith("http", true) }

    private fun parseDate(raw: String?): Long? {
        val s = raw?.trim().orEmpty()
        if (s.isEmpty()) return null
        if (s.all { it.isDigit() }) {
            val n = s.toLongOrNull() ?: return null
            return if (n < 100_000_000_000L) n * 1000 else n
        }
        for (pattern in listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "MMMM d, yyyy", "dd.MM.yyyy")) {
            try {
                val f = SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
                f.parse(s)?.let { return it.time }
            } catch (e: Exception) {
                // format suivant
            }
        }
        return null
    }

    private companion object {
        const val MAX_PAGES = 10
    }
}
