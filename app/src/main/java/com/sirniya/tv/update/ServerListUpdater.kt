package com.sirniya.tv.update

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Base64
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.data.getBytes
import com.sirniya.tv.data.getString
import com.sirniya.tv.domain.model.ServerProfile
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Récupère la liste de serveurs publiée en ligne et l'ajoute à la liste locale.
 *
 * La liste est publiée en version chiffrée (`servers.enc`, AES-GCM) pour éviter
 * d'exposer les identifiants en clair. L'app accepte aussi l'ancien `servers.json`.
 *
 * Mise à jour protégée par un code OTA à 4 chiffres (généré par l'outil Windows).
 */
class ServerListUpdater(
    private val context: Context,
    private val http: OkHttpClient,
    private val servers: ServerRepository,
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val listSerializer = ListSerializer(ServerProfile.serializer())

    /** Vérifie le code OTA à 4 chiffres (change toutes les 5 minutes). */
    fun isCodeValid(code: String): Boolean {
        val clean = code.trim()
        if (!clean.matches(Regex("\\d{4}"))) return false
        val now = System.currentTimeMillis() / SLOT_MS
        return clean == otpForSlot(now) || clean == otpForSlot(now - 1)
    }

    /** Ajoute les serveurs publiés en ligne ; renvoie le nombre ajouté. */
    suspend fun update(code: String): Result<Int> = runCatching {
        require(isCodeValid(code)) { "Code OTA invalide." }
        val body = fetchPayload()
        val element = json.parseToJsonElement(body)

        val entries = mutableListOf<ServerProfile>()
        if (element is kotlinx.serialization.json.JsonArray) {
            entries += json.decodeFromJsonElement(listSerializer, element)
        } else {
            val root = element.jsonObject
            root["all"]?.let { entries += json.decodeFromJsonElement(listSerializer, it) }
            val ids = deviceIdentifiers()
            root["targets"]?.jsonObject?.forEach { (key, value) ->
                if (key in ids) entries += json.decodeFromJsonElement(listSerializer, value)
            }
        }

        var added = 0
        entries.forEach { remote ->
            val exists = servers.servers.value.any { local ->
                local.id == remote.id ||
                    (local.name == remote.name && local::class == remote::class)
            }
            if (!exists) {
                servers.upsert(remote)
                added++
            }
        }
        added
    }

    private suspend fun fetchPayload(): String {
        // Priorité au fichier chiffré.
        runCatching {
            val bytes = http.getBytes(cacheBusted(SERVERS_ENC_URL))
            return decrypt(bytes)
        }
        // Compatibilité : ancien fichier en clair.
        return http.getString(cacheBusted(SERVERS_URL))
    }

    private fun decrypt(bytes: ByteArray): String {
        val raw = if (bytes.size > 2 && bytes[0] == '{'.code.toByte()) bytes else Base64.decode(bytes, Base64.DEFAULT)
        require(raw.size > 48) { "Payload serveur invalide." }
        val iv = raw.copyOfRange(0, 16)
        val mac = raw.copyOfRange(raw.size - 32, raw.size)
        val cipherText = raw.copyOfRange(16, raw.size - 32)
        val h = Mac.getInstance("HmacSHA256")
        h.init(SecretKeySpec(MAC_KEY, "HmacSHA256"))
        val expected = h.doFinal(raw.copyOfRange(0, raw.size - 32))
        require(expected.contentEquals(mac)) { "Signature invalide." }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(FILE_KEY, "AES"), javax.crypto.spec.IvParameterSpec(iv))
        return String(cipher.doFinal(cipherText), StandardCharsets.UTF_8)
    }

    /** Numéro de série et Android ID de cette box, utilisés par `targets`. */
    private fun deviceIdentifiers(): Set<String> {
        val ids = mutableSetOf<String>()
        runCatching { Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) }
            .getOrNull()?.takeIf { it.isNotBlank() }?.let { ids += it }
        @Suppress("DEPRECATION")
        val serial = runCatching { Build.SERIAL }.getOrNull()
        if (!serial.isNullOrBlank() && !serial.equals("unknown", ignoreCase = true)) ids += serial
        return ids
    }

    private fun cacheBusted(url: String): String {
        val separator = if ('?' in url) '&' else '?'
        return "$url${separator}ts=${System.currentTimeMillis()}"
    }

    companion object {
        /** Liste de serveurs publiée sur GitHub. */
        const val SERVERS_URL =
            "https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/servers.json"
        const val SERVERS_ENC_URL =
            "https://raw.githubusercontent.com/MABROUR02/SirNiya_TV/main/servers.enc"

        private const val SLOT_MS = 5L * 60L * 1000L
        // Secret partagé (app + outil Windows) pour code OTA 4 chiffres.
        private val OTP_SECRET = "SirNiya_TV_OTA_2026_SECRET".toByteArray(StandardCharsets.UTF_8)
        // Clés pour chiffrer/déchiffrer servers.enc.
        private val FILE_KEY = "SirNiyaTV-OTA-24".toByteArray(StandardCharsets.UTF_8) // 16 bytes
        private val MAC_KEY = "SirNiyaTV-OTA-HMAC-2026!!".toByteArray(StandardCharsets.UTF_8)

        /** Génère le code OTA 4 chiffres pour un créneau de 5 minutes. */
        fun otpForSlot(slot: Long): String {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(OTP_SECRET, "HmacSHA256"))
            val bytes = mac.doFinal(slot.toString().toByteArray(StandardCharsets.UTF_8))
            val value = ((bytes[0].toInt() and 0x7f) shl 24) or
                ((bytes[1].toInt() and 0xff) shl 16) or
                ((bytes[2].toInt() and 0xff) shl 8) or
                (bytes[3].toInt() and 0xff)
            val code = ((value % 10000) + 10000) % 10000
            return code.toString().padStart(4, '0')
        }
    }
}
