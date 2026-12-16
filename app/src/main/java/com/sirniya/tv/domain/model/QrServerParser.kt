package com.sirniya.tv.domain.model

import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder

/**
 * Convertit le contenu d'un code QR en serveur IPTV.
 *
 * Formats acceptés :
 *  - xtream://utilisateur:motdepasse@hote:port   (xtreams:// pour HTTPS)
 *  - http://hote:port/get.php?username=…&password=…&type=m3u_plus
 *  - http://hote:port/player_api.php?username=…&password=…
 *  - http://hote/playlist.m3u (ou .m3u8)
 *  - stalker://…?portal=http://…&mac=00:1A:79:…
 *  - JSON : {"type":"xtream","name":"…","host":"…","username":"…","password":"…"}
 *  - Lignes clé=valeur : host=… / username=… / password=…
 */
object QrServerParser {

    class QrParseException(message: String) : IllegalArgumentException(message)

    fun parse(raw: String): Result<ServerProfile> = runCatching {
        val text = raw.trim()
        if (text.isEmpty()) throw QrParseException("Le code QR est vide.")

        when {
            text.startsWith("{") -> parseJson(text)
            text.startsWith("xtream://", true) || text.startsWith("xtreams://", true) -> parseXtreamUri(text)
            text.startsWith("stalker://", true) || text.startsWith("ministra://", true) -> parseStalkerUri(text)
            text.startsWith("m3u://", true) || text.startsWith("m3u8://", true) -> parseM3uUri(text)
            text.startsWith("http://", true) || text.startsWith("https://", true) -> parseHttp(text)
            looksLikeKeyValues(text) -> parseKeyValues(text)
            else -> throw QrParseException(
                "Format de code QR non reconnu.\n" +
                    "Essayez : xtream://user:pass@hote:8080\n" +
                    "ou http://hote:8080/get.php?username=…&password=…"
            )
        }
    }

    // ---------------------------------------------------------------- Xtream

    private fun parseXtreamUri(text: String): ServerProfile {
        val https = text.startsWith("xtreams://", true)
        val uri = try {
            URI(text)
        } catch (e: Exception) {
            throw QrParseException("Lien Xtream invalide.")
        }
        val userInfo = uri.userInfo ?: throw QrParseException("Identifiants absents du lien Xtream.")
        val cut = userInfo.indexOf(':')
        if (cut <= 0) throw QrParseException("Mot de passe absent du lien Xtream.")
        val user = decode(userInfo.substring(0, cut))
        val pass = decode(userInfo.substring(cut + 1))
        val host = uri.host ?: throw QrParseException("Hôte absent du lien Xtream.")
        val port = if (uri.port > 0) ":${uri.port}" else ""
        val scheme = if (https) "https" else "http"
        if (user.isBlank() || pass.isBlank()) throw QrParseException("Identifiants Xtream incomplets.")
        return XtreamServer(
            name = "Xtream · $host",
            host = "$scheme://$host$port",
            username = user,
            password = pass,
        )
    }

    // ---------------------------------------------------------------- Stalker

    private fun parseStalkerUri(text: String): ServerProfile {
        val params = runCatching { queryParams(URI(text)) }.getOrDefault(emptyMap())
        val portal = params["portal"] ?: params["url"] ?: params["host"]
            ?: throw QrParseException("Portail Stalker absent du code QR.")
        val macRaw = params["mac"] ?: params["macaddress"] ?: params["mac_address"]
            ?: throw QrParseException("Adresse MAC absente du code QR.")
        val mac = normalizeMac(macRaw) ?: throw QrParseException("Adresse MAC invalide.")
        return StalkerServer(
            name = params["name"] ?: "Portail Stalker",
            portalUrl = portal,
            macAddress = mac,
        )
    }

    // -------------------------------------------------------------------- M3U

    private fun parseM3uUri(text: String): ServerProfile {
        val rest = text.substringAfter("://")
        val url = if (rest.startsWith("http://", true) || rest.startsWith("https://", true)) rest else "http://$rest"
        return M3uServer(name = "Playlist M3U", url = url)
    }

    // ------------------------------------------------------------------- HTTP

    private fun parseHttp(text: String): ServerProfile {
        val uri = try {
            URI(text)
        } catch (e: Exception) {
            throw QrParseException("Lien invalide.")
        }
        val params = queryParams(uri)
        val user = params["username"] ?: params["user"]
        val pass = params["password"] ?: params["pass"]
        val typeHint = params["type"]?.lowercase()

        if (!user.isNullOrBlank() && !pass.isNullOrBlank() && typeHint != "m3u" && typeHint != "m3u_plus") {
            val host = uri.host ?: throw QrParseException("Hôte absent du lien.")
            val port = if (uri.port > 0) ":${uri.port}" else ""
            val scheme = uri.scheme ?: "http"
            return XtreamServer(
                name = params["name"] ?: "Xtream · $host",
                host = "$scheme://$host$port",
                username = user,
                password = pass,
                output = if (params["output"] == "m3u8") "m3u8" else "ts",
            )
        }

        val path = uri.path.orEmpty().lowercase()
        val looksPlaylist = path.endsWith(".m3u") || path.endsWith(".m3u8") ||
            text.contains("get.php", true) || text.contains("/playlist", true)
        if (looksPlaylist) {
            val owner = params["username"] ?: params["user"]
            val name = when {
                !owner.isNullOrBlank() -> "Playlist · $owner"
                !uri.host.isNullOrBlank() -> "Playlist · ${uri.host}"
                else -> "Playlist M3U"
            }
            return M3uServer(name = name, url = text)
        }

        throw QrParseException("Ce lien ne contient pas d'identifiants IPTV exploitables.")
    }

    // ------------------------------------------------------------------- JSON

    private fun parseJson(text: String): ServerProfile {
        val json = try {
            JSONObject(text)
        } catch (e: Exception) {
            throw QrParseException("JSON invalide dans le code QR.")
        }

        fun value(vararg keys: String): String? =
            keys.firstNotNullOfOrNull { k ->
                val v = json.optString(k, "")
                v.takeIf { it.isNotBlank() }
            }

        val declaredType = value("type", "kind")?.lowercase()
        val portal = value("portal", "portalUrl", "portal_url")
        val mac = value("mac", "macAddress", "mac_address")
        val url = value("url", "playlist", "m3u", "m3uUrl")
        val host = value("host", "server", "serverUrl", "server_url")
        val user = value("username", "user", "login")
        val pass = value("password", "pass")
        val name = value("name", "title")
        val epg = value("epg", "epgUrl", "epg_url", "xmltv")

        val type = declaredType ?: when {
            portal != null && mac != null -> "stalker"
            url != null && user == null -> "m3u"
            else -> "xtream"
        }

        return when (type) {
            "stalker", "ministra" -> {
                val m = normalizeMac(mac ?: throw QrParseException("Adresse MAC absente."))
                    ?: throw QrParseException("Adresse MAC invalide.")
                StalkerServer(
                    name = name ?: "Portail Stalker",
                    portalUrl = portal ?: throw QrParseException("Portail Stalker absent."),
                    macAddress = m,
                )
            }
            "m3u", "playlist" -> {
                val u = url ?: host ?: throw QrParseException("URL M3U absente.")
                M3uServer(name = name ?: "Playlist M3U", url = u, epgUrl = epg)
            }
            else -> {
                val h = host ?: throw QrParseException("Hôte Xtream absent.")
                val u = user ?: throw QrParseException("Nom d'utilisateur absent.")
                val p = pass ?: throw QrParseException("Mot de passe absent.")
                XtreamServer(
                    name = name ?: "Xtream",
                    host = withScheme(h),
                    username = u,
                    password = p,
                )
            }
        }
    }

    // -------------------------------------------------------------- Clé=valeur

    private val KNOWN_KEYS = setOf(
        "host", "url", "portal", "username", "user", "password", "pass", "name", "type",
        "mac", "macaddress", "mac_address", "epg", "epgurl", "epg_url", "playlist",
    )

    private fun looksLikeKeyValues(text: String): Boolean =
        text.lineSequence().any { line ->
            val m = KEY_VALUE.find(line) ?: return@any false
            m.groupValues[1].lowercase() in KNOWN_KEYS
        }

    private fun parseKeyValues(text: String): ServerProfile {
        val map = text.lineSequence().mapNotNull { line ->
            val m = KEY_VALUE.find(line) ?: return@mapNotNull null
            val key = m.groupValues[1].lowercase()
            if (key !in KNOWN_KEYS) return@mapNotNull null
            key to m.groupValues[2].trim()
        }.toMap()

        val type = map["type"]?.lowercase()
        if (type == "stalker" || type == "ministra" || map.containsKey("mac")) {
            val mac = normalizeMac(map["mac"] ?: map["macaddress"] ?: map["mac_address"] ?: "")
                ?: throw QrParseException("Adresse MAC invalide.")
            val portal = map["portal"] ?: map["url"] ?: map["host"]
                ?: throw QrParseException("Portail Stalker absent.")
            return StalkerServer(name = map["name"] ?: "Portail Stalker", portalUrl = portal, macAddress = mac)
        }

        if (type == "m3u" || type == "playlist" || map.containsKey("playlist")) {
            val url = map["playlist"] ?: map["url"] ?: map["host"]
                ?: throw QrParseException("URL M3U absente.")
            return M3uServer(name = map["name"] ?: "Playlist M3U", url = url, epgUrl = map["epg"] ?: map["epgurl"] ?: map["epg_url"])
        }

        val host = map["host"] ?: map["url"] ?: throw QrParseException("Hôte absent.")
        val user = map["username"] ?: map["user"] ?: throw QrParseException("Nom d'utilisateur absent.")
        val pass = map["password"] ?: map["pass"] ?: throw QrParseException("Mot de passe absent.")
        return XtreamServer(
            name = map["name"] ?: "Xtream",
            host = withScheme(host),
            username = user,
            password = pass,
        )
    }

    // ------------------------------------------------------------------ Outils

    private val KEY_VALUE = Regex("""^\s*([A-Za-z_][A-Za-z0-9_ ]*?)\s*[:=]\s*(.+?)\s*$""")

    private fun withScheme(host: String): String =
        if (host.startsWith("http://", true) || host.startsWith("https://", true)) host.trimEnd('/')
        else "http://${host.trim().trimEnd('/')}"

    private fun normalizeMac(raw: String): String? {
        val hex = raw.replace(Regex("[^0-9A-Fa-f]"), "").uppercase()
        if (hex.length != 12) return null
        return hex.chunked(2).joinToString(":")
    }

    private fun queryParams(uri: URI): Map<String, String> {
        val query = uri.rawQuery ?: return emptyMap()
        return query.split("&").mapNotNull { part ->
            val cut = part.indexOf('=')
            if (cut <= 0) return@mapNotNull null
            decode(part.substring(0, cut)).lowercase() to decode(part.substring(cut + 1))
        }.toMap()
    }

    private fun decode(value: String): String = try {
        URLDecoder.decode(value, "UTF-8")
    } catch (e: Exception) {
        value
    }
}
