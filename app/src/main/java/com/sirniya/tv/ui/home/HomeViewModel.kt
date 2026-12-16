package com.sirniya.tv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.data.SampleData
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.domain.model.*
import com.sirniya.tv.domain.provider.ProviderFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val activeServer: ServerProfile? = null,
    val hero: MediaCard? = null,
    val shelves: List<Shelf> = emptyList(),
    val message: String? = null,
)

class HomeViewModel(
    private val servers: ServerRepository,
    private val providers: ProviderFactory,
) : ViewModel() {

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { servers.activeServer.collectLatest { load(it) } }
    }

    private suspend fun load(server: ServerProfile?) {
        _ui.value = HomeUiState(loading = true, activeServer = server)

        if (server == null) {
            showDemo(null, "Aucun serveur configuré — données de démonstration")
            return
        }

        providers.create(server).channels().fold(
            onSuccess = { channels ->
                val cards = channels.take(30).map { it.toCard() }
                val shelves = listOf(Shelf("Chaînes", cards))
                _ui.value = HomeUiState(
                    loading = false,
                    activeServer = server,
                    hero = cards.firstOrNull(),
                    shelves = shelves,
                )
            },
            onFailure = { showDemo(server, "Serveur « ${server.name} » : ${it.message ?: "erreur"}") },
        )
    }

    private fun showDemo(server: ServerProfile?, message: String) {
        val shelves = SampleData.shelves()
        _ui.value = HomeUiState(
            loading = false,
            activeServer = server,
            hero = shelves.first().items.first(),
            shelves = shelves,
            message = message,
        )
    }

    private fun Channel.toCard() = MediaCard(
        id = id,
        serverId = serverId,
        title = name,
        imageUrl = logoUrl,
        isLive = true,
        ref = PlayableRef(serverId, ContentType.LIVE, id, directUrl = directUrl, cmd = cmd),
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SirNiyaApp
                HomeViewModel(app.container.servers, app.container.providers)
            }
        }
    }
}
