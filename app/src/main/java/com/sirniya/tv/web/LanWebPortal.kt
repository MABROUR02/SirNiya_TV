package com.sirniya.tv.web

import android.content.Context
import android.net.ConnectivityManager
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.domain.model.M3uServer
import com.sirniya.tv.domain.model.ServerProfile
import com.sirniya.tv.domain.model.StalkerServer
import com.sirniya.tv.domain.model.XtreamServer
import com.sirniya.tv.domain.model.type
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.util.UUID

/**
 * Petit portail web servi par l'appareil sur le réseau local.
 *
 * L'application affiche un QR code qui pointe vers http://<ip>:<port>/?t=<jeton>.
 * Un téléphone, une tablette ou une TV Android connecté au même Wi-Fi ouvre la
 * page et ajoute un serveur Xtream / Stalker / M3U. Le serveur est enregistré
 * immédiatement dans l'application et activé.
 *
 * Aucune dépendance externe : ServerSocket + HTML généré côté Kotlin.
 */
class LanWebPortal(context: Context, private val repository: ServerRepository) {

    data class Info(val ip: String, val port: Int, val token: String) {
        /** Lien complet encodé dans le QR code. */
        val url: String get() = "http://$ip:$port/?t=$token"

        /** Adresse courte affichée sous le QR code. */
        val shortUrl: String get() = "http://$ip:$port"
    }

    private val appContext = context.applicationContext
    private val token = UUID.randomUUID().toString().replace("-", "").take(12)

    private var scope: CoroutineScope? = null
    private var socket: ServerSocket? = null
    private var port: Int = 0

    private val _info = MutableStateFlow<Info?>(null)
    val info: StateFlow<Info?> = _info.asStateFlow()

    /** Démarre le portail (sans effet s'il tourne déjà). */
    @Synchronized
    fun start() {
        if (socket != null) {
            refresh()
            return
        }
        val ip = localIpv4() ?: run {
            _info.value = null
            return
        }
        val server = openSocket() ?: run {
            _info.value = null
            return
        }
        socket = server
        port = server.localPort
        _info.value = Info(ip, port, token)

        val newScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = newScope
        newScope.launch {
            while (isActive) {
                val client = try {
                    server.accept()
                } catch (t: Throwable) {
                    break
                }
                launch { runCatching { handle(client) } }
            }
        }
    }

    /** Arrête le portail et libère le port. */
    @Synchronized
    fun stop() {
        runCatching { socket?.close() }
        socket = null
        scope?.cancel()
        scope = null
        _info.value = null
    }

    /** Recalcule l'IP locale (changement de Wi-Fi, d'Ethernet, etc.). */
    @Synchronized
    fun refresh() {
        val current = _info.value ?: return
        val ip = localIpv4() ?: return
        if (ip != current.ip) _info.value = current.copy(ip = ip)
    }

    // --------------------------------------------------------------- Sockets

    private fun openSocket(): ServerSocket? {
        for (candidate in 8089..8099) {
            try {
                return ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(candidate), 8)
                }
            } catch (_: Exception) {
                // Port occupé : on essaie le suivant.
            }
        }
        return null
    }

    private fun localIpv4(): String? {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork
        if (cm != null && network != null) {
            val address = cm.getLinkProperties(network)?.linkAddresses
                ?.asSequence()
                ?.map { it.address }
                ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress && it.isSiteLocalAddress }
            if (address != null) return address.hostAddress
        }
        return runCatching {
            NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
                .asSequence()
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.inetAddresses.toList().asSequence() }
                .filterIsInstance<Inet4Address>()
                .firstOrNull { it.isSiteLocalAddress && !it.isLoopbackAddress }
                ?.hostAddress
        }.getOrNull()
    }

    // ------------------------------------------------------------ HTTP simple

    private fun handle(client: Socket) {
        client.use { s ->
            s.soTimeout = 10_000
            val input = BufferedInputStream(s.getInputStream())
            val out = s.getOutputStream()

            val requestLine = readLine(input) ?: return
            val parts = requestLine.split(' ')
            if (parts.size < 2) {
                respond(out, 400, messagePage("Requête invalide."))
                return
            }
            val method = parts[0].uppercase()
            val target = parts[1]
            val path = target.substringBefore('?')
            val query = if ('?' in target) target.substringAfter('?') else ""

            var contentLength = 0
            while (true) {
                val line = readLine(input) ?: break
                if (line.isEmpty()) break
                if (line.startsWith("Content-Length:", ignoreCase = true)) {
                    contentLength = line.substringAfter(':').trim().toIntOrNull() ?: 0
                }
            }
            val body = if (contentLength in 1..65_536) readBody(input, contentLength) else ""

            when {
                method == "GET" && (path == "/" || path == "/index.html") -> {
                    val ok = parseQuery(query)["ok"] == "1"
                    respond(out, 200, formPage(ok))
                }
                method == "POST" && path == "/add" -> addServer(body, out)
                method == "GET" && path == "/health" -> respond(out, 200, "ok")
                else -> respond(out, 404, messagePage("Page introuvable."))
            }
        }
    }

    private fun addServer(body: String, out: OutputStream) {
        val f = parseQuery(body)
        if (f["token"] != token) {
            respond(out, 403, messagePage("Jeton invalide : rouvrez la page depuis le code QR."))
            return
        }

        val type = f["type"].orEmpty().uppercase()
        val name = f["name"].orEmpty().trim()

        val profile: ServerProfile? = when (type) {
            "STALKER" -> {
                val portal = withScheme(f["portal"].orEmpty())
                val mac = normalizeMac(f["mac"].orEmpty())
                if (portal.isBlank() || mac == null) null
                else StalkerServer(
                    name = name.ifBlank { "Portail Stalker" },
                    portalUrl = portal,
                    macAddress = mac,
                )
            }
            "M3U" -> {
                val url = withScheme(f["url"].orEmpty())
                if (url.isBlank()) null
                else M3uServer(
                    name = name.ifBlank { "Playlist M3U" },
                    url = url,
                    epgUrl = f["epg"].orEmpty().trim().ifBlank { null },
                )
            }
            else -> {
                val host = withScheme(f["host"].orEmpty())
                val user = f["username"].orEmpty().trim()
                val pass = f["password"].orEmpty()
                if (host.isBlank() || user.isBlank() || pass.isBlank()) null
                else XtreamServer(
                    name = name.ifBlank { "Xtream · ${host.substringAfter("://")}" },
                    host = host,
                    username = user,
                    password = pass,
                )
            }
        }

        if (profile == null) {
            respond(
                out,
                400,
                messagePage("Champs incomplets ou invalides. Vérifiez l'hôte, l'identifiant, le mot de passe ou l'adresse MAC."),
            )
            return
        }

        repository.upsert(profile)
        repository.setActive(profile.id)
        respond(out, 303, "", "Location: /?t=$token&ok=1\r\n")
    }

    private fun readLine(input: InputStream): String? {
        val sb = StringBuilder()
        while (true) {
            val b = input.read()
            if (b == -1) return if (sb.isEmpty()) null else sb.toString()
            if (b == '\n'.code) return sb.toString().trimEnd('\r')
            if (sb.length >= 8_192) return null
            sb.append(b.toChar())
        }
    }

    private fun readBody(input: InputStream, length: Int): String {
        val bytes = ByteArray(length)
        var read = 0
        while (read < length) {
            val n = input.read(bytes, read, length - read)
            if (n <= 0) break
            read += n
        }
        return String(bytes, 0, read, Charsets.UTF_8)
    }

    private fun respond(out: OutputStream, status: Int, body: String, extraHeaders: String = "") {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val head = buildString {
            append("HTTP/1.1 ").append(status).append(' ').append(reason(status)).append("\r\n")
            append("Content-Type: text/html; charset=utf-8\r\n")
            append("Content-Length: ").append(bytes.size).append("\r\n")
            append("Cache-Control: no-store\r\n")
            append("Connection: close\r\n")
            if (extraHeaders.isNotEmpty()) append(extraHeaders)
            append("\r\n")
        }
        out.write(head.toByteArray(Charsets.US_ASCII))
        if (bytes.isNotEmpty()) out.write(bytes)
        out.flush()
    }

    private fun reason(status: Int) = when (status) {
        200 -> "OK"
        303 -> "See Other"
        400 -> "Bad Request"
        403 -> "Forbidden"
        404 -> "Not Found"
        else -> "OK"
    }

    private fun parseQuery(raw: String): Map<String, String> =
        raw.split('&').mapNotNull { part ->
            if (part.isEmpty()) return@mapNotNull null
            val cut = part.indexOf('=')
            if (cut < 0) return@mapNotNull null
            decode(part.substring(0, cut)) to decode(part.substring(cut + 1))
        }.toMap()

    private fun decode(value: String): String = runCatching {
        URLDecoder.decode(value, "UTF-8")
    }.getOrDefault(value)

    // ------------------------------------------------------------------ Outils

    private fun withScheme(value: String): String {
        val v = value.trim()
        if (v.isEmpty()) return ""
        return if (v.startsWith("http://", true) || v.startsWith("https://", true)) {
            v.trimEnd('/')
        } else {
            "http://${v.trimEnd('/')}"
        }
    }

    private fun normalizeMac(raw: String): String? {
        val hex = raw.replace(Regex("[^0-9A-Fa-f]"), "").uppercase()
        if (hex.length != 12) return null
        return hex.chunked(2).joinToString(":")
    }

    private fun esc(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    // ------------------------------------------------------------------- HTML

    private fun messagePage(message: String): String = """
<!doctype html>
<html lang="fr"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>SirNiya_TV</title>
<style>
  body{margin:0;background:#0A0F1C;color:#fff;font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,Arial,sans-serif}
  .wrap{max-width:520px;margin:0 auto;padding:26px 18px}
  .brand{color:#4C9AFF;font-size:20px;font-weight:800;margin-bottom:18px}
  .card{background:#16233F;border-radius:16px;padding:20px}
  p{font-size:14px;line-height:1.5;color:#B8C2D9;margin:0 0 14px}
  a{color:#4C9AFF;font-weight:700;text-decoration:none}
</style></head>
<body><div class="wrap"><div class="brand">SirNiya_TV</div>
<div class="card"><p>${esc(message)}</p>
<p><a href="/?t=$token">Retour au formulaire</a></p></div></div></body></html>
"""

    private fun formPage(ok: Boolean): String {
        val servers = repository.servers.value
        val active = repository.activeId.value
        val list = if (servers.isEmpty()) {
            """<div class="muted">Aucun serveur enregistré pour le moment.</div>"""
        } else {
            servers.joinToString("") { s ->
                val isActive = s.id == active
                buildString {
                    append("""<div class="srv"><span class="dot""")
                    if (isActive) append(" on")
                    append(""""></span><span class="nm">${esc(s.name)}</span>""")
                    append("""<span class="tag">${s.type.name}</span>""")
                    if (isActive) append("""<span class="act">ACTIF</span>""")
                    append("</div>")
                }
            }
        }
        val banner = if (ok) """<div class="ok">✓ Serveur ajouté et activé dans l'application.</div>""" else ""

        return """
<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="theme-color" content="#0A0F1C">
<title>SirNiya_TV · Ajouter un serveur</title>
<style>
  :root{color-scheme:dark}
  *{box-sizing:border-box}
  body{margin:0;background:#0A0F1C;color:#fff;font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,Arial,sans-serif}
  .wrap{max-width:560px;margin:0 auto;padding:22px 18px 44px}
  .brand{color:#4C9AFF;font-size:20px;font-weight:800;letter-spacing:.3px}
  h1{font-size:23px;margin:8px 0 4px}
  .sub{color:#B8C2D9;font-size:13px;margin-bottom:16px}
  .card{background:#16233F;border-radius:16px;padding:18px}
  .card + .card{margin-top:14px}
  .ok{background:rgba(46,204,113,.14);border:1px solid rgba(46,204,113,.45);color:#7DFFB2;
    border-radius:12px;padding:12px 14px;font-size:14px;margin-bottom:14px}
  .types{display:flex;gap:8px;margin-bottom:16px}
  .types label{flex:1;text-align:center;padding:10px 6px;border-radius:10px;background:#0F1930;
    border:1px solid #223252;font-size:13px;font-weight:700;color:#B8C2D9;cursor:pointer}
  .types label.on{background:#4C9AFF;border-color:#4C9AFF;color:#000}
  .types input{display:none}
  label.f{display:block;margin-bottom:12px;font-size:12px;color:#B8C2D9}
  label.f input{display:block;width:100%;margin-top:6px;padding:12px;border-radius:10px;
    border:1px solid #2A3B5E;background:#0C1424;color:#fff;font-size:15px}
  label.f input:focus{outline:2px solid #4C9AFF;border-color:#4C9AFF}
  button{width:100%;padding:14px;border:0;border-radius:12px;background:#4C9AFF;color:#000;
    font-size:16px;font-weight:800;margin-top:4px;cursor:pointer}
  .muted{color:#B8C2D9;font-size:12px}
  .srv{display:flex;align-items:center;gap:10px;padding:9px 0;border-top:1px solid #223252;font-size:14px}
  .srv:first-of-type{border-top:0}
  .nm{flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
  .dot{width:9px;height:9px;border-radius:50%;border:1px solid #5b6b8c;flex:0 0 9px}
  .dot.on{background:#4C9AFF;border-color:#4C9AFF}
  .tag{color:#B8C2D9;font-size:10px;background:#0F1930;padding:3px 7px;border-radius:6px;letter-spacing:.4px}
  .act{color:#4C9AFF;font-size:10px;font-weight:800;letter-spacing:.4px}
</style>
</head>
<body>
<div class="wrap">
  <div class="brand">SirNiya_TV</div>
  <h1>Ajouter un serveur</h1>
  <div class="sub">Page servie par cet appareil sur votre réseau local.</div>
  $banner
  <form class="card" method="post" action="/add" autocomplete="off">
    <input type="hidden" name="token" value="$token">
    <div class="types">
      <label class="on"><input type="radio" name="type" value="XTREAM" checked onchange="sync()"><span>Xtream</span></label>
      <label><input type="radio" name="type" value="STALKER" onchange="sync()"><span>Stalker</span></label>
      <label><input type="radio" name="type" value="M3U" onchange="sync()"><span>M3U</span></label>
    </div>
    <label class="f">Nom du serveur<input name="name" placeholder="Mon fournisseur" maxlength="80"></label>
    <div data-type="XTREAM">
      <label class="f">Hôte<input name="host" placeholder="http://exemple.tv:8080" inputmode="url" maxlength="200"></label>
      <label class="f">Nom d'utilisateur<input name="username" maxlength="120"></label>
      <label class="f">Mot de passe<input name="password" type="password" maxlength="120"></label>
    </div>
    <div data-type="STALKER" hidden>
      <label class="f">URL du portail<input name="portal" placeholder="http://portail.tv/c/" inputmode="url" maxlength="200"></label>
      <label class="f">Adresse MAC<input name="mac" placeholder="00:1A:79:12:34:56" maxlength="17"></label>
    </div>
    <div data-type="M3U" hidden>
      <label class="f">URL de la playlist<input name="url" placeholder="http://exemple.tv/playlist.m3u" inputmode="url" maxlength="300"></label>
      <label class="f">URL EPG (optionnel)<input name="epg" placeholder="http://exemple.tv/epg.xml" inputmode="url" maxlength="300"></label>
    </div>
    <button type="submit">Enregistrer le serveur</button>
    <div class="muted" style="margin-top:10px">Le serveur sera ajouté et activé immédiatement dans l'application.</div>
  </form>
  <div class="card">
    <div class="muted" style="font-weight:800;color:#4C9AFF;letter-spacing:.6px;margin-bottom:8px">SERVEURS DE L'APPLICATION</div>
    $list
  </div>
</div>
<script>
  function sync() {
    var t = document.querySelector('input[name="type"]:checked').value;
    document.querySelectorAll('[data-type]').forEach(function (el) {
      el.hidden = el.getAttribute('data-type') !== t;
    });
    document.querySelectorAll('.types label').forEach(function (el) {
      el.classList.toggle('on', el.querySelector('input').checked);
    });
  }
  sync();
</script>
</body>
</html>
"""
    }
}
