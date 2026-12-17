package com.sirniya.tv.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/** Exécute une requête GET sur le thread IO et passe la réponse (déjà vérifiée) à [block]. */
suspend fun <T> OkHttpClient.fetch(
    url: String,
    headers: Map<String, String> = emptyMap(),
    block: (Response) -> T,
): T = withContext(Dispatchers.IO) {
    val request = Request.Builder().url(url).apply {
        headers.forEach { (k, v) -> header(k, v) }
    }.build()
    newCall(request).execute().use { resp ->
        if (!resp.isSuccessful) {
            // Message lisible : la passerelle du fournisseur explique souvent le vrai problème.
            val hint = when (resp.code) {
                401, 403 -> " - accès refusé (identifiants ou autorisation)"
                404 -> " - adresse introuvable"
                502, 504 -> " - le serveur ne répond pas (délai dépassé)"
                else -> ""
            }
            throw IOException("HTTP ${resp.code}$hint")
        }
        block(resp)
    }
}

suspend fun OkHttpClient.getString(url: String, headers: Map<String, String> = emptyMap()): String =
    fetch(url, headers) { it.body?.string() ?: throw IOException("Réponse vide") }

suspend fun OkHttpClient.getBytes(url: String, headers: Map<String, String> = emptyMap()): ByteArray =
    fetch(url, headers) { it.body?.bytes() ?: throw IOException("Réponse vide") }

/** Comme runCatching, mais laisse passer l'annulation des coroutines. */
inline fun <T> safeCall(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: OutOfMemoryError) {
    // Certains catalogues Xtream renvoient des réponses énormes : on rend la main
    // proprement au lieu de laisser l'app se faire tuer par le système.
    Result.failure(IllegalStateException("Mémoire insuffisante pour traiter cette réponse. Réessayez ou choisissez une catégorie plus petite.", e))
} catch (e: Exception) {
    Result.failure(e)
}
