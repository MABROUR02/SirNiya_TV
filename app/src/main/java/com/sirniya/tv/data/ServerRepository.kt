package com.sirniya.tv.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.sirniya.tv.domain.model.ServerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Stocke les serveurs (identifiants inclus) dans des SharedPreferences chiffrées. */
class ServerRepository(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "servers_secure",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(ServerProfile.serializer())

    private val _servers = MutableStateFlow(readServers())
    val servers: StateFlow<List<ServerProfile>> = _servers.asStateFlow()

    private val _activeId = MutableStateFlow(prefs.getString(KEY_ACTIVE, null))
    val activeId: StateFlow<String?> = _activeId.asStateFlow()

    /** Serveur actif ; à défaut, le premier serveur activé. */
    val activeServer: Flow<ServerProfile?> = combine(_servers, _activeId) { list, id ->
        list.firstOrNull { it.id == id && it.enabled } ?: list.firstOrNull { it.enabled }
    }

    fun upsert(server: ServerProfile) {
        val list = _servers.value.toMutableList()
        val i = list.indexOfFirst { it.id == server.id }
        if (i >= 0) list[i] = server else list += server
        _servers.value = list
        persist()
        if (_activeId.value == null) setActive(server.id)
    }

    fun delete(id: String) {
        _servers.value = _servers.value.filterNot { it.id == id }
        persist()
        if (_activeId.value == id) setActive(_servers.value.firstOrNull()?.id)
    }

    fun setActive(id: String?) {
        _activeId.value = id
        prefs.edit().putString(KEY_ACTIVE, id).apply()
    }

    private fun persist() {
        prefs.edit().putString(KEY_SERVERS, json.encodeToString(listSerializer, _servers.value)).apply()
    }

    private fun readServers(): List<ServerProfile> = runCatching {
        prefs.getString(KEY_SERVERS, null)?.let { json.decodeFromString(listSerializer, it) }
    }.getOrNull() ?: emptyList()

    private companion object {
        const val KEY_SERVERS = "servers_json"
        const val KEY_ACTIVE = "active_server_id"
    }
}
