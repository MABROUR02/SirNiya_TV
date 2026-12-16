package com.sirniya.tv.data

import android.content.Context
import com.sirniya.tv.domain.model.ContentType
import com.sirniya.tv.domain.model.PlayableRef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Position de lecture mémorisée pour un film ou un épisode de série.
 *
 * Sert à la rangée « Continuer à regarder » de l'accueil : un clic reprend le
 * flux exactement là où l'utilisateur s'était arrêté. Les chaînes en direct ne
 * sont volontairement pas mémorisées (pas de position pertinente).
 */
@Serializable
data class WatchEntry(
    val ref: PlayableRef,
    val title: String,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val updatedAt: Long = 0,
) {
    /** Avancement entre 0 et 1 (0 si la durée du flux n'est pas connue). */
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    /** Vrai lorsque la lecture est arrivée à la fin (à 30 s près). */
    val isFinished: Boolean
        get() = durationMs > 0 && positionMs >= durationMs - 30_000L

    /** Position restante en minutes, ou null si la durée est inconnue. */
    val remainingMinutes: Int?
        get() = if (durationMs > positionMs && durationMs > 0) {
            ((durationMs - positionMs) / 60_000L).toInt().coerceAtLeast(1)
        } else {
            null
        }

    val key: String
        get() = "${ref.serverId}|${ref.kind}|${ref.id}"
}

/**
 * Historique de lecture local (SharedPreferences + JSON).
 *
 * Volontairement léger : au plus [MAX_ENTRIES] entrées, les plus récentes
 * d'abord. Aucun envoi réseau, aucune donnée ne quitte l'appareil.
 */
class WatchHistoryRepository(context: Context) {

    private val prefs = context.getSharedPreferences("watch_history", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val serializer = ListSerializer(WatchEntry.serializer())

    private val _entries = MutableStateFlow(load())
    val entries: StateFlow<List<WatchEntry>> = _entries.asStateFlow()

    fun positionFor(ref: PlayableRef): Long =
        _entries.value.firstOrNull { it.ref.serverId == ref.serverId && it.ref.kind == ref.kind && it.ref.id == ref.id }
            ?.positionMs ?: 0L

    fun record(entry: WatchEntry) {
        if (entry.ref.kind == ContentType.LIVE) return
        val startsAtZero = entry.positionMs < MIN_POSITION_MS
        // Un film terminé (ou presque) n'a plus rien à reprendre : on retire l'entrée.
        val current = _entries.value
        val withoutSame = current.filterNot { it.key == entry.key }
        val next = when {
            startsAtZero || entry.isFinished -> withoutSame
            else -> (withoutSame + entry).sortedByDescending { it.updatedAt }
        }.take(MAX_ENTRIES)
        if (next == current) return
        _entries.value = next
        persist(next)
    }

    fun remove(entry: WatchEntry) {
        val next = _entries.value.filterNot { it.key == entry.key }
        if (next.size == _entries.value.size) return
        _entries.value = next
        persist(next)
    }

    fun clear() {
        if (_entries.value.isEmpty()) return
        _entries.value = emptyList()
        persist(emptyList())
    }

    private fun load(): List<WatchEntry> = runCatching {
        prefs.getString(KEY, null)
            ?.let { json.decodeFromString(serializer, it) }
            ?.filter { it.positionMs >= MIN_POSITION_MS && !it.isFinished }
            ?.sortedByDescending { it.updatedAt }
            ?: emptyList()
    }.getOrDefault(emptyList())

    private fun persist(list: List<WatchEntry>) {
        runCatching {
            prefs.edit().putString(KEY, json.encodeToString(serializer, list)).apply()
        }
    }

    private companion object {
        const val KEY = "entries"
        const val MAX_ENTRIES = 20

        /** En dessous, la lecture vient de commencer : ce n'est pas une reprise utile. */
        const val MIN_POSITION_MS = 20_000L
    }
}
