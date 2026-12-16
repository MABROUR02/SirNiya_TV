package com.sirniya.tv.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

/** Un serveur IPTV configuré par l'utilisateur. Trois types supportés. */
@Serializable
sealed interface ServerProfile {
    val id: String
    val name: String
    val enabled: Boolean
}

@Serializable
@SerialName("xtream")
data class XtreamServer(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String,
    override val enabled: Boolean = true,
    val host: String,                 // ex: http://exemple.tv:8080
    val username: String,
    val password: String,
    val output: String = "ts",        // ts | m3u8
) : ServerProfile

@Serializable
@SerialName("stalker")
data class StalkerServer(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String,
    override val enabled: Boolean = true,
    val portalUrl: String,            // ex: http://portail.tv/c/
    val macAddress: String,           // 00:1A:79:XX:XX:XX
    val serialNumber: String? = null,
    val deviceId: String? = null,
    val deviceId2: String? = null,
    val timezone: String = "Europe/Madrid",
) : ServerProfile

@Serializable
@SerialName("m3u")
data class M3uServer(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String,
    override val enabled: Boolean = true,
    val url: String,                  // URL http(s) de la playlist M3U/M3U8
    val epgUrl: String? = null,       // XMLTV optionnel
    val userAgent: String? = null,
) : ServerProfile

enum class ServerType { XTREAM, STALKER, M3U }

val ServerProfile.type: ServerType
    get() = when (this) {
        is XtreamServer -> ServerType.XTREAM
        is StalkerServer -> ServerType.STALKER
        is M3uServer -> ServerType.M3U
    }
