package com.sirniya.tv.domain.provider

import com.sirniya.tv.data.fetch
import com.sirniya.tv.data.safeCall
import com.sirniya.tv.domain.model.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import okio.BufferedSource

/** Playlist M3U/M3U8 : téléchargée une fois, analysée en flux, gardée en mémoire. */
class M3uProvider(
    private val m3u: M3uServer,
    http: OkHttpClient,
) : BaseProvider(m3u, http) {

    private data class Entry(
        val index: Int,
        val name: String,
        val logo: String?,
        val group: String?,
        val tvgId: String?,
        val url: String,
    ) {
        val isMovie get() = url.contains("/movie/")
        val isSeries get() = url.contains("/series/")
        val isLive get() = !isMovie && !isSeries
    }

    private var cache: List<Entry>? = null
    private val mutex = Mutex()

    private val headers: Map<String, String>
        get() = m3u.userAgent?.takeIf { it.isNotBlank() }?.let { mapOf("User-Agent" to it) } ?: emptyMap()

    private suspend fun entries(force: Boolean = false): List<Entry> = mutex.withLock {
        val cached = cache
        if (!force && cached != null) {
            cached
        } else {
            http.fetch(m3u.url.trim(), headers) { resp ->
                parse(resp.body?.source() ?: error("Réponse vide"))
            }.also { cache = it }
        }
    }

    private fun parse(source: BufferedSource): List<Entry> {
        val out = ArrayList<Entry>()
        var name: String? = null
        var attrs: Map<String, String> = emptyMap()
        var extGroup: String? = null
        var firstLine = true

        while (true) {
            val line = (source.readUtf8Line() ?: break).trim()
            if (line.isEmpty()) continue
            if (firstLine) {
                firstLine = false
                // Un portail bloqué renvoie parfois une page HTML avec un code 200 :
                // on le signale clairement au lieu de « playlist vide ».
                if (line.startsWith("<")) {
                    error(
                        "Le serveur a renvoyé une page web au lieu de la playlist " +
                            "(domaine bloqué par le fournisseur d'accès ou adresse incorrecte)",
                    )
                }
            }
            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    attrs = ATTR.findAll(line).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                    val lastQuote = line.lastIndexOf('"')
                    val comma = line.indexOf(',', if (lastQuote >= 0) lastQuote else 0)
                    name = if (comma >= 0) line.substring(comma + 1).trim() else ""
                }
                line.startsWith("#EXTGRP:", ignoreCase = true) -> extGroup = line.substringAfter(':').trim()
                line.startsWith("#") -> Unit   // #EXTM3U, #EXTVLCOPT, ...
                else -> if (name != null) {
                    out += Entry(
                        index = out.size,
                        name = name.ifBlank { attrs["tvg-name"] ?: "Sans nom" },
                        logo = attrs["tvg-logo"]?.takeIf { it.isNotBlank() },
                        group = (attrs["group-title"]?.takeIf { it.isNotBlank() } ?: extGroup),
                        tvgId = attrs["tvg-id"]?.takeIf { it.isNotBlank() },
                        url = line,
                    )
                    name = null
                    attrs = emptyMap()
                    extGroup = null
                }
            }
        }
        return out
    }

    override suspend fun authenticate(): Result<AccountInfo> = safeCall {
        val all = entries(force = true)
        if (all.isEmpty()) error("Playlist vide ou format non reconnu")
        AccountInfo(channelCount = all.size)
    }

    override suspend fun categories(type: ContentType): Result<List<Category>> = safeCall {
        val source = when (type) {
            ContentType.LIVE -> entries().filter { it.isLive }
            ContentType.VOD -> entries().filter { it.isMovie }
            ContentType.SERIES -> emptyList()
        }
        source.mapNotNull { it.group }.distinct().map { Category(it, it, type) }
    }

    override suspend fun channels(categoryId: String?): Result<List<Channel>> = safeCall {
        entries().filter { it.isLive && (categoryId == null || it.group == categoryId) }.map {
            Channel(
                id = it.index.toString(),
                serverId = m3u.id,
                name = it.name,
                logoUrl = it.logo,
                categoryId = it.group,
                number = it.index + 1,
                epgChannelId = it.tvgId,
                directUrl = it.url,
            )
        }
    }

    override suspend fun movies(categoryId: String?): Result<List<VodItem>> = safeCall {
        entries().filter { it.isMovie && (categoryId == null || it.group == categoryId) }.map {
            VodItem(
                id = it.index.toString(),
                serverId = m3u.id,
                title = it.name,
                posterUrl = it.logo,
                categoryId = it.group,
                directUrl = it.url,
            )
        }
    }

    override suspend fun series(categoryId: String?): Result<List<SeriesItem>> = Result.success(emptyList())
    override suspend fun episodes(seriesId: String): Result<List<Episode>> = Result.success(emptyList())

    // TODO : lecture XMLTV (m3u.epgUrl) à l'étape EPG.
    override suspend fun epg(channelId: String): Result<List<EpgEntry>> = Result.success(emptyList())

    override suspend fun resolveStream(ref: PlayableRef): Result<StreamRequest> = safeCall {
        val url = ref.directUrl ?: error("URL directe manquante")
        StreamRequest(url = url, headers = headers, isLive = ref.kind == ContentType.LIVE)
    }

    private companion object {
        val ATTR = Regex("([\\w-]+)=\"([^\"]*)\"")
    }
}
