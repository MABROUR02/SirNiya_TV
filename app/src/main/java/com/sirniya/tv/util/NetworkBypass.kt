package com.sirniya.tv.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.SocketFactory

/**
 * Contournement du VPN pour la lecture.
 *
 * Certains fournisseurs bloquent le serveur de diffusion (IP résidentielle
 * uniquement) tout en exigeant le VPN pour joindre le portail. Quand c'est
 * nécessaire, les sockets du lecteur sont liées au réseau sous-jacent
 * (Wi-Fi ou données mobiles) : la vidéo sort sans VPN, le reste de
 * l'application continue d'utiliser le VPN.
 */
object NetworkBypass {

    private const val TAG = "SirNiyaStream"

    /** Réseau sous-jacent à utiliser pour la lecture, ou null si aucun VPN n'est actif. */
    fun underlyingNetwork(context: Context): Network? {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val networks = cm.allNetworks
        val capabilities = networks.associateWith { cm.getNetworkCapabilities(it) }

        val vpnActive = capabilities.values.any {
            it?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        }
        if (!vpnActive) return null

        return networks.firstOrNull { network ->
            val caps = capabilities[network] ?: return@firstOrNull false
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
        }
    }

    /**
     * Fabrique de sockets liés à un réseau précis. OkHttp passe par elle pour
     * chaque connexion, y compris après une redirection.
     */
    class BoundSocketFactory(private val network: Network) : SocketFactory() {

        private fun bound(): Socket = Socket().also { socket ->
            // Un VPN équipé d'un « Kill Switch » peut refuser la liaison :
            // la socket reste alors sur le routage par défaut (VPN).
            runCatching { network.bindSocket(socket) }
                .onFailure { android.util.Log.w(TAG, "Liaison au réseau sous-jacent refusée, repli sur le VPN") }
        }

        override fun createSocket(): Socket = bound()

        override fun createSocket(host: String, port: Int): Socket =
            bound().apply { connect(InetSocketAddress(host, port)) }

        override fun createSocket(
            host: String,
            port: Int,
            localHost: InetAddress,
            localPort: Int,
        ): Socket = bound().apply {
            bind(InetSocketAddress(localHost, localPort))
            connect(InetSocketAddress(host, port))
        }

        override fun createSocket(host: InetAddress, port: Int): Socket =
            bound().apply { connect(InetSocketAddress(host, port)) }

        override fun createSocket(
            address: InetAddress,
            port: Int,
            localAddress: InetAddress,
            localPort: Int,
        ): Socket = bound().apply {
            bind(InetSocketAddress(localAddress, localPort))
            connect(InetSocketAddress(address, port))
        }
    }
}
