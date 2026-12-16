package com.sirniya.tv.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sirniya.tv.AppContainer
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.data.WatchEntry
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.ContentType
import com.sirniya.tv.domain.model.NowPlaying
import com.sirniya.tv.domain.model.StreamRequest
import com.sirniya.tv.domain.model.playableRef
import com.sirniya.tv.domain.provider.ProviderFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PlayerUiState {
    data object Loading : PlayerUiState
    data class Ready(val request: StreamRequest) : PlayerUiState
    data class Error(val message: String) : PlayerUiState
}

class PlayerViewModel(
    private val servers: ServerRepository,
    private val providers: ProviderFactory,
    private val container: AppContainer,
) : ViewModel() {

    /** Chaîne / film / épisode en cours de lecture. */
    var nowPlaying: NowPlaying? = container.nowPlaying
        private set

    /** Chaînes du bouquet courant : sert à la liste de zapping du lecteur. */
    val queue: List<Channel> = container.liveQueue

    private val history = container.history

    private val _state = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init { load() }

    /** Change de chaîne sans quitter le lecteur (liste de zapping). */
    fun playChannel(channel: Channel) {
        val np = NowPlaying(channel.playableRef(), channel.name, imageUrl = channel.logoUrl)
        container.nowPlaying = np
        nowPlaying = np
        load()
    }

    /** Position de reprise pour le film / l'épisode courant (0 en direct). */
    fun savedPositionMs(): Long {
        val np = nowPlaying ?: return 0
        if (np.ref.kind == ContentType.LIVE) return 0
        return history.positionFor(np.ref)
    }

    /** Mémorise l'avancement pour « Continuer à regarder » (films et séries uniquement). */
    fun saveProgress(positionMs: Long, durationMs: Long) {
        val np = nowPlaying ?: return
        if (np.ref.kind == ContentType.LIVE) return
        history.record(
            WatchEntry(
                ref = np.ref,
                title = np.title,
                subtitle = np.subtitle,
                imageUrl = np.imageUrl,
                positionMs = positionMs,
                durationMs = durationMs,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    /** (Re)résout le lien de lecture : utile pour Stalker, dont les liens expirent. */
    fun load() {
        _state.value = PlayerUiState.Loading
        viewModelScope.launch {
            val np = nowPlaying
            if (np == null) {
                _state.value = PlayerUiState.Error("Rien à lire")
                return@launch
            }
            val server = servers.servers.value.firstOrNull { it.id == np.ref.serverId }
            if (server == null) {
                _state.value = PlayerUiState.Error("Serveur introuvable")
                return@launch
            }
            providers.create(server).resolveStream(np.ref).fold(
                onSuccess = { _state.value = PlayerUiState.Ready(it) },
                onFailure = { _state.value = PlayerUiState.Error(it.message ?: "Lecture impossible") },
            )
        }
    }

    fun onPlaybackError(message: String) {
        _state.value = PlayerUiState.Error(message)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SirNiyaApp
                PlayerViewModel(app.container.servers, app.container.providers, app.container)
            }
        }
    }
}
