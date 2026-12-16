package com.sirniya.tv.util

import android.content.Context
import com.sirniya.tv.R
import okhttp3.OkHttpClient
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * Confiance TLS pour les anciens Android.
 *
 * La box Mi Box S tourne sous Android 6 : son magasin de CA est figé et ne
 * connaît pas les autorités utilisées aujourd'hui par les serveurs (GitHub,
 * affiches et logos IPTV, etc.). On combine donc les CA système avec un bundle
 * Mozilla embarqué (res/raw/cacert.pem) : la chaîne est acceptée dès qu'un des
 * deux magasins la valide, et rien n'est accepté sans vérification.
 */
object TlsTrust {

    /** Client OkHttp (ou constructeur) configuré avec les CA système + embarquées. */
    fun configure(context: Context, builder: OkHttpClient.Builder): OkHttpClient.Builder {
        val trustManager = trustManager(context) ?: return builder
        return runCatching {
            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, arrayOf<TrustManager>(trustManager), null)
            }
            builder.sslSocketFactory(sslContext.socketFactory, trustManager)
        }.getOrDefault(builder)
    }

    private fun trustManager(context: Context): X509TrustManager? {
        val delegates = listOfNotNull(systemTrustManager(), bundledTrustManager(context))
        return when {
            delegates.isEmpty() -> null
            delegates.size == 1 -> delegates.first()
            else -> CompositeTrustManager(delegates)
        }
    }

    /** CA système de l'appareil (souvent obsolètes sur Android 6/7). */
    private fun systemTrustManager(): X509TrustManager? = runCatching {
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            .apply { init(null as KeyStore?) }
            .trustManagers
            .filterIsInstance<X509TrustManager>()
            .firstOrNull()
    }.getOrNull()

    /** CA modernes embarqués dans l'APK (res/raw/cacert.pem, bundle Mozilla). */
    private fun bundledTrustManager(context: Context): X509TrustManager? = runCatching {
        // Le parseur PEM d'Android 6 ignore les blocs précédés de commentaires :
        // on découpe donc le bundle nous-mêmes avant de décoder chaque certificat.
        val pem = context.resources.openRawResource(R.raw.cacert)
            .bufferedReader()
            .use { it.readText() }
        val blocks = Regex(
            "-----BEGIN CERTIFICATE-----(.*?)-----END CERTIFICATE-----",
            RegexOption.DOT_MATCHES_ALL,
        ).findAll(pem).map { match ->
            android.util.Base64.decode(match.groupValues[1], android.util.Base64.DEFAULT)
        }.toList()
        require(blocks.isNotEmpty()) { "cacert.pem illisible" }

        val factory = CertificateFactory.getInstance("X.509")
        val keyStore = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null) }
        blocks.forEachIndexed { index, der ->
            val certificate = factory.generateCertificate(der.inputStream())
            keyStore.setCertificateEntry("ca$index", certificate)
        }
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            .apply { init(keyStore) }
            .trustManagers
            .filterIsInstance<X509TrustManager>()
            .first()
    }.getOrNull()

    /**
     * Combine plusieurs magasins : accepte la chaîne dès que l'un d'eux la
     * valide. Le réseau de l'application fonctionne ainsi sur un appareil
     * récent (CA système à jour) comme sur un ancien (CA embarqués).
     */
    private class CompositeTrustManager(
        private val delegates: List<X509TrustManager>,
    ) : X509TrustManager {

        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
            delegates.first().checkClientTrusted(chain, authType)
        }

        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
            var lastError: CertificateException? = null
            for (delegate in delegates) {
                try {
                    delegate.checkServerTrusted(chain, authType)
                    return
                } catch (error: CertificateException) {
                    lastError = error
                }
            }
            throw lastError ?: CertificateException("Aucune autorité de confiance")
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> =
            delegates.flatMap { it.acceptedIssuers.asList() }.toTypedArray()
    }
}
