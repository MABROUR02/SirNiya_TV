package com.sirniya.tv.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.data.FavoritesRepository
import com.sirniya.tv.data.ServerRepository
import com.sirniya.tv.domain.model.Category
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.ContentType
import com.sirniya.tv.domain.model.EpgEntry
import com.sirniya.tv.domain.model.Episode
import com.sirniya.tv.domain.model.HeroContent
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.domain.model.ServerProfile
import com.sirniya.tv.domain.model.SportEvent
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.domain.model.splitMatchName
import com.sirniya.tv.domain.provider.ProviderFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val loading: Boolean = true,
    val server: ServerProfile? = null,
    val message: String? = null,
    val demo: Boolean = false,
    val categories: List<Category> = emptyList(),
    val channels: List<Channel> = emptyList(),
    val sports: List<SportEvent> = emptyList(),
    val hero: HeroContent? = null,
    val epg: List<EpgEntry> = emptyList(),
    val epgChannel: Channel? = null,
    val favorites: Set<String> = emptySet(),
    // VOD/séries : chargés à la demande, une catégorie à la fois (évite les OOM sur gros catalogues).
    val vodCategories: List<Category> = emptyList(),
    val vodCategoryId: String? = null,
    val vodLoading: Boolean = false,
    val vodError: String? = null,
    val movies: List<VodItem> = emptyList(),
    val seriesCategories: List<Category> = emptyList(),
    val seriesCategoryId: String? = null,
    val seriesLoading: Boolean = false,
    val seriesError: String? = null,
    val series: List<SeriesItem> = emptyList(),
)

/** Fiche série : infos + liste des épisodes, affichée avant lecture. */
data class SeriesDetailState(
    val series: SeriesItem,
    val loading: Boolean = true,
    val episodes: List<Episode> = emptyList(),
    val error: String? = null,
)

/** Fiche film : affichée immédiatement, puis enrichie avec le résumé/casting du serveur. */
data class MovieDetailState(
    val movie: VodItem,
    val loading: Boolean = false,
    val error: String? = null,
)

class CatalogViewModel(
    private val servers: ServerRepository,
    private val providers: ProviderFactory,
    private val favorites: FavoritesRepository,
) : ViewModel() {

    private val _ui = MutableStateFlow(CatalogUiState())
    val ui: StateFlow<CatalogUiState> = _ui.asStateFlow()

    private val _seriesDetail = MutableStateFlow<SeriesDetailState?>(null)
    val seriesDetail: StateFlow<SeriesDetailState?> = _seriesDetail.asStateFlow()

    private val _movieDetail = MutableStateFlow<MovieDetailState?>(null)
    val movieDetail: StateFlow<MovieDetailState?> = _movieDetail.asStateFlow()

    private var seriesDetailJob: Job? = null
    private var movieDetailJob: Job? = null

    private var vodJob: Job? = null
    private var seriesJob: Job? = null

    init {
        viewModelScope.launch {
            servers.activeServer.collectLatest { load(it) }
        }
        viewModelScope.launch {
            favorites.ids.collectLatest { ids -> _ui.update { it.copy(favorites = ids) } }
        }
    }

    fun refresh() {
        viewModelScope.launch { load(servers.activeServer.first()) }
    }

    fun toggleFavorite(key: String) = favorites.toggle(key)

    /** Charge les catégories VOD puis la première catégorie seulement. */
    fun ensureVod() {
        val s = _ui.value
        if (s.demo || s.vodLoading || s.vodCategories.isNotEmpty() || s.movies.isNotEmpty()) return
        startVod(null)
    }

    fun selectVodCategory(categoryId: String) {
        if (_ui.value.vodCategoryId == categoryId && !_ui.value.vodLoading) return
        startVod(categoryId)
    }

    /** Charge les catégories de séries puis la première catégorie seulement. */
    fun ensureSeries() {
        val s = _ui.value
        if (s.demo || s.seriesLoading || s.seriesCategories.isNotEmpty() || s.series.isNotEmpty()) return
        startSeries(null)
    }

    fun selectSeriesCategory(categoryId: String) {
        if (_ui.value.seriesCategoryId == categoryId && !_ui.value.seriesLoading) return
        startSeries(categoryId)
    }

    private fun startVod(categoryId: String?) {
        vodJob?.cancel()
        vodJob = viewModelScope.launch {
            _ui.update { it.copy(vodLoading = true, vodError = null) }
            val server = servers.activeServer.first()
            if (server == null) {
                _ui.update { it.copy(vodLoading = false, vodError = "Aucun serveur actif") }
                return@launch
            }
            val provider = providers.create(server)
            val cats = _ui.value.vodCategories.ifEmpty {
                provider.categories(ContentType.VOD).getOrDefault(emptyList())
            }
            if (cats.isEmpty()) {
                _ui.update {
                    it.copy(
                        vodLoading = false,
                        vodCategories = emptyList(),
                        vodCategoryId = null,
                        movies = emptyList(),
                        vodError = "Aucune catégorie VOD disponible.",
                    )
                }
                return@launch
            }
            val target = categoryId?.takeIf { id -> cats.any { it.id == id } } ?: cats.first().id
            val result = provider.movies(target)
            _ui.update {
                it.copy(
                    vodLoading = false,
                    vodCategories = cats,
                    vodCategoryId = target,
                    movies = result.getOrDefault(emptyList()),
                    vodError = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    private fun startSeries(categoryId: String?) {
        seriesJob?.cancel()
        seriesJob = viewModelScope.launch {
            _ui.update { it.copy(seriesLoading = true, seriesError = null) }
            val server = servers.activeServer.first()
            if (server == null) {
                _ui.update { it.copy(seriesLoading = false, seriesError = "Aucun serveur actif") }
                return@launch
            }
            val provider = providers.create(server)
            val cats = _ui.value.seriesCategories.ifEmpty {
                provider.categories(ContentType.SERIES).getOrDefault(emptyList())
            }
            if (cats.isEmpty()) {
                _ui.update {
                    it.copy(
                        seriesLoading = false,
                        seriesCategories = emptyList(),
                        seriesCategoryId = null,
                        series = emptyList(),
                        seriesError = "Aucune série disponible sur ce serveur.",
                    )
                }
                return@launch
            }
            val target = categoryId?.takeIf { id -> cats.any { it.id == id } } ?: cats.first().id
            val result = provider.series(target)
            _ui.update {
                it.copy(
                    seriesLoading = false,
                    seriesCategories = cats,
                    seriesCategoryId = target,
                    series = result.getOrDefault(emptyList()),
                    seriesError = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    /** Ouvre la fiche d'une série (infos + épisodes) avant lecture. */
    fun openSeries(series: SeriesItem) {
        seriesDetailJob?.cancel()
        _seriesDetail.value = SeriesDetailState(series = series, loading = true)

        if (_ui.value.demo) {
            _seriesDetail.value = SeriesDetailState(
                series = series,
                loading = false,
                episodes = demoEpisodes(series),
            )
            return
        }

        seriesDetailJob = viewModelScope.launch {
            val server = servers.activeServer.first()
            if (server == null) {
                _seriesDetail.value = SeriesDetailState(
                    series = series,
                    loading = false,
                    error = "Aucun serveur actif",
                )
                return@launch
            }
            val provider = providers.create(server)
            val details = provider.seriesDetails(series).getOrDefault(series)
            val result = provider.episodes(series.id)
            _seriesDetail.value = SeriesDetailState(
                series = details,
                loading = false,
                episodes = result.getOrDefault(emptyList())
                    .sortedWith(compareBy({ it.season }, { it.number })),
                error = result.exceptionOrNull()?.message,
            )
        }
    }

    fun closeSeries() {
        seriesDetailJob?.cancel()
        _seriesDetail.value = null
    }

    /** Épisodes de démonstration (2 saisons de 6) pour tester la fiche sans serveur. */
    private fun demoEpisodes(series: SeriesItem): List<Episode> {
        val plots = listOf(
            "Un nouvel indice refait surface et oblige l'équipe à revoir ses certitudes.",
            "Une rencontre inattendue change la donne et rapproche les protagonistes du but.",
            "Le passé resurgit au pire moment : personne n'est vraiment à l'abri.",
            "Une décision difficile divise le groupe alors que le temps presse.",
            "La vérité éclate au grand jour et personne n'en sortira indemne.",
            "Un final sous tension où chaque choix peut tout faire basculer.",
        )
        val base = series.id.hashCode() and 0x7fffffff
        return (1..2).flatMap { season ->
            (1..6).map { n ->
                val index = (base + season * 10 + n) % plots.size
                Episode(
                    id = "demo-ep-${series.id}-$season-$n",
                    seriesId = series.id,
                    season = season,
                    number = n,
                    title = "Épisode $n",
                    plot = plots[index],
                    duration = "${38 + (n * 3) % 20} min",
                    airDate = "2026-0$season-${(n * 4 + 3).toString().padStart(2, '0')}",
                )
            }
        }
    }

    /** Ouvre la fiche d'un film (affiche + résumé) avant lecture. */
    fun openMovie(movie: VodItem) {
        movieDetailJob?.cancel()
        _movieDetail.value = MovieDetailState(movie = movie, loading = true)
        movieDetailJob = viewModelScope.launch {
            val server = servers.activeServer.first()
            if (server == null) {
                _movieDetail.value = MovieDetailState(movie = movie, loading = false)
                return@launch
            }
            val result = providers.create(server).movieDetails(movie)
            _movieDetail.value = MovieDetailState(
                movie = result.getOrDefault(movie),
                loading = false,
                error = result.exceptionOrNull()?.message,
            )
        }
    }

    fun closeMovie() {
        movieDetailJob?.cancel()
        _movieDetail.value = null
    }

    private suspend fun load(server: ServerProfile?) {
        vodJob?.cancel()
        seriesJob?.cancel()
        seriesDetailJob?.cancel()
        _seriesDetail.value = null
        movieDetailJob?.cancel()
        _movieDetail.value = null
        _ui.update {
            it.copy(
                loading = true,
                server = server,
                message = null,
                demo = false,
                vodCategories = emptyList(),
                vodCategoryId = null,
                vodLoading = false,
                vodError = null,
                movies = emptyList(),
                seriesCategories = emptyList(),
                seriesCategoryId = null,
                seriesLoading = false,
                seriesError = null,
                series = emptyList(),
            )
        }

        if (server == null) {
            showDemo("Mode démonstration — ajoutez un serveur dans Ajustes.")
            return
        }

        val provider = providers.create(server)
        val cats = provider.categories(ContentType.LIVE).getOrDefault(emptyList())
        val chansResult = provider.channels()
        val chans = chansResult.getOrDefault(emptyList())

        if (chans.isEmpty()) {
            val error = chansResult.exceptionOrNull()?.message ?: "aucune chaîne reçue"
            showDemo("Serveur « ${server.name} » : $error")
            return
        }

        val catsWithOther = if (chans.any { it.categoryId == null }) {
            cats + Category(OTHER_CATEGORY, "Autres", ContentType.LIVE)
        } else {
            cats
        }
        val sports = buildSports(chans, catsWithOther)
        // La carte « EN DIRECT » de l'accueil reprend le premier match de
        // l'écran Sport en direct : une seule source de données, donc toujours
        // synchronisée avec ce que l'utilisateur voit dans cette interface.
        val firstSport = sports.firstOrNull()
        val top = firstSport?.channels?.firstOrNull() ?: pickHeroChannel(chans, sports)
        val epg = top?.let { provider.epg(it.id).getOrDefault(emptyList()) }.orEmpty()
        val hero = if (firstSport != null) buildSportHero(firstSport, epg) else buildHero(top, catsWithOther, epg)

        _ui.update {
            it.copy(
                loading = false,
                message = null,
                demo = false,
                categories = catsWithOther,
                channels = chans,
                sports = sports,
                hero = hero,
                epg = epg,
                epgChannel = hero?.channel,
            )
        }
    }

    private fun pickHeroChannel(channels: List<Channel>, sports: List<SportEvent>): Channel? =
        channels.firstOrNull { splitMatchName(it.name).first != null }
            ?: sports.firstOrNull()?.channels?.firstOrNull()
            ?: channels.firstOrNull()

    private fun buildHero(
        top: Channel?,
        categories: List<Category>,
        epg: List<EpgEntry>,
    ): HeroContent? {
        if (top == null) return null
        val catNames = categories.associate { it.id to it.name }
        val now = System.currentTimeMillis()
        val current = epg.firstOrNull { it.isLiveAt(now) }
        val channelNameIsMatch = splitMatchName(top.name).first != null
        val title = if (channelNameIsMatch) top.name else (current?.title ?: top.name)

        return HeroContent(
            channel = top,
            title = title,
            subtitle = catNames[top.categoryId],
            league = catNames[top.categoryId],
            imageUrl = top.logoUrl,
            isLive = true,
            epg = current,
        )
    }

    /** Carte EN DIRECT de l'accueil : exactement le premier élément de « Sport en direct ». */
    private fun buildSportHero(event: SportEvent, epg: List<EpgEntry>): HeroContent {
        val channel = event.channels.firstOrNull()
        val now = System.currentTimeMillis()
        return HeroContent(
            channel = channel,
            title = if (event.away != null) "${event.home} vs ${event.away}" else event.home,
            subtitle = event.league,
            league = event.league,
            imageUrl = channel?.logoUrl,
            isLive = true,
            epg = epg.firstOrNull { it.isLiveAt(now) },
        )
    }

    private fun buildSports(channels: List<Channel>, categories: List<Category>): List<SportEvent> {
        val catNames = categories.associate { it.id to it.name }
        val words = listOf(
            "sport", "deporte", "foot", "fútbol", "futbol", "liga", "champions", "copa", "uefa",
            "nba", "nfl", "tennis", "tenis", "basket", "baloncesto", "formula", "motogp", "ufc",
            "boxe", "boxeo", "golf", "rugby", "bein", "dazn", "eurosport", "espn", "sky sport",
            "canal+ sport", "match", "vs",
        )
        val seen = mutableSetOf<String>()
        val out = mutableListOf<SportEvent>()
        for (ch in channels) {
            val haystack = (ch.name + " " + (ch.categoryId?.let { catNames[it] } ?: "")).lowercase()
            if (words.none { haystack.contains(it) }) continue
            val (home, away) = splitMatchName(ch.name)
            val key = (home ?: ch.name) + "|" + (away ?: "")
            if (!seen.add(key)) continue
            out += SportEvent(
                id = ch.id,
                league = ch.categoryId?.let { catNames[it] },
                home = home ?: ch.name,
                away = away,
                startMillis = null,
                isLive = true,
                channels = listOf(ch),
            )
        }
        return out
            .sortedByDescending { if (it.away != null) 1 else 0 }
            .take(60)
    }

    private fun showDemo(message: String) {
        val now = System.currentTimeMillis()
        val categories = listOf("Deportes", "Cine", "Documentales", "Música")
            .mapIndexed { i, name -> Category("demo-cat-$i", name, ContentType.LIVE) }

        val names = listOf(
            "Vissel Kobe vs Newcastle Jets" to "demo-cat-0",
            "Real Madrid vs Barcelona" to "demo-cat-0",
            "PSG vs Marseille" to "demo-cat-0",
            "Canal+ Sport" to "demo-cat-0",
            "Canal+ Cinéma" to "demo-cat-1",
            "OCS Max" to "demo-cat-1",
            "Discovery Channel" to "demo-cat-2",
            "National Geographic" to "demo-cat-2",
            "MTV Live" to "demo-cat-3",
            "Trace Urban" to "demo-cat-3",
        )
        val channels = names.mapIndexed { i, (name, cat) ->
            Channel(id = "demo-ch-$i", serverId = "demo", name = name, categoryId = cat, number = i + 1)
        }
        val sports = buildSports(channels, categories)
        val demoTitles = listOf(
            "Black Harbor", "Le Dernier Rivage", "Nuit Blanche", "La Ligne Rouge",
            "Ocean Drive", "Station 9", "L'Ombre du Port", "Minuit à Marseille",
            "Le Silence des Vagues", "Contre-Courant", "Horizon Perdu", "Dernier Espoir",
        )
        val demoPlots = listOf(
            "Chaque nuit, un cargo arrive au port de Black Harbor. Une inspectrice découvre un carnet qui annonce les départs du lendemain…",
            "Après une tempête, un gardien de phare recueille un naufragé amnésique. Peu à peu, les secrets du village refont surface.",
            "Une nuit sans électricité, sept inconnus se retrouvent bloqués dans un hôtel isolé. L'un d'eux n'est pas venu par hasard.",
            "Un ancien pilote est rappelé pour une dernière mission humanitaire. Sur place, la ligne rouge entre devoir et survie disparaît.",
            "Un chauffeur de nuit à Ocean Drive prend une passagère qui ne veut pas dire où elle va. La course devient une fuite.",
            "À la station 9, une équipe de secours reçoit un appel impossible : la victime est déjà morte depuis un an.",
            "Dans les docks, une avocate défend un jeune homme accusé d'un crime qu'il jure n'avoir pas commis. L'ombre du port cache la vérité.",
            "Minuit à Marseille, un flic incorruptible et une journaliste enquêtent sur un réseau qui remonte bien plus haut qu'ils ne pensaient.",
            "Sur une île battue par les vagues, deux sœurs se retrouvent pour vendre la maison familiale et rouvrent une blessure jamais refermée.",
            "Une océanographe découvre que les courants cachent un message. Contre-courant, elle remonte la piste jusqu'à un secret d'État.",
            "Après le crash, un survivant cherche un horizon perdu. Chaque pas le rapproche d'une vérité qu'il aurait préféré oublier.",
            "Dernier espoir : une poignée de résistants tente l'impossible pour sauver une ville au bord du gouffre.",
        )
        val demoGenres = listOf("Thriller", "Action", "Drame", "Aventure")
        val movies = (1..12).map { i ->
            VodItem(
                id = "demo-m-$i",
                serverId = "demo",
                title = demoTitles[i - 1],
                year = "2026",
                rating = 6.5f + (i % 4),
                plot = demoPlots[i - 1],
                genre = demoGenres[(i - 1) % demoGenres.size],
                duration = "${1 + (i % 2)} h ${5 + (i * 4) % 55} min",
                cast = "Nadia Rook, Mare Vane, Tomas Bell",
                director = if (i % 2 == 0) "Mare Vane" else "Nadia Rook",
            )
        }
        val seriesTitles = listOf(
            "Les Veilleurs", "Port de Nuit", "Signal Perdu", "La Maison du Large",
            "Brigade 7", "Les Éclipses", "Rive Gauche", "Dernier Réseau",
        )
        val seriesPlots = listOf(
            "Une unité de veille nocturne surveille la ville pendant que tout le monde dort. Un appel anonyme va bouleverser leur routine.",
            "Dans un port qui ne dort jamais, une famille de dockers tente de garder la tête hors de l'eau face à un trafic qui la dépasse.",
            "Après la disparition d'un satellite, une ingénieure capte un signal qu'elle seule semble entendre. Et il connaît son nom.",
            "Trois générations de femmes se retrouvent dans une maison au bord de l'océan pour un été qui révèle les secrets de la famille.",
            "Une brigade d'intervention enchaîne les missions impossibles. Entre fraternité et tensions, chaque nuit peut être la dernière.",
            "Lors d'une éclipse, huit habitants d'un village isolé se réveillent avec un don qu'ils n'ont pas demandé.",
            "Sur la rive gauche, un libraire et une avocate se croisent chaque matin sans se parler. Un dossier les réunira.",
            "Un réseau de hackers démantelé refait surface sous une nouvelle identité. La seule personne capable de l'arrêter a disparu.",
        )
        val seriesGenres = listOf("Thriller", "Drame", "Science-fiction", "Aventure")
        val series = (1..8).map { i ->
            SeriesItem(
                id = "demo-s-$i",
                serverId = "demo",
                title = seriesTitles[i - 1],
                year = "2025",
                rating = 7.0f + (i % 3) * 0.4f,
                plot = seriesPlots[i - 1],
                genre = seriesGenres[(i - 1) % seriesGenres.size],
                duration = "${40 + (i * 2) % 12} min",
                cast = "Nadia Rook, Mare Vane, Tomas Bell",
                director = if (i % 2 == 0) "Mare Vane" else "Nadia Rook",
            )
        }
        val vodCategories = listOf(Category("demo-vod-0", "Películas", ContentType.VOD))
        val seriesCategories = listOf(Category("demo-series-0", "Series", ContentType.SERIES))
        val epg = buildList {
            add(EpgEntry("demo-ch-0", "Vissel Kobe vs Newcastle Jets", "AFC Champions", now - 25 * 60_000, now + 65 * 60_000))
            add(EpgEntry("demo-ch-0", "Real Madrid vs Barcelona", "La Liga", now + 70 * 60_000, now + 190 * 60_000))
            add(EpgEntry("demo-ch-0", "PSG vs Marseille", "Ligue 1", now + 200 * 60_000, now + 320 * 60_000))
            channels.drop(1).take(6).forEachIndexed { i, ch ->
                val start = now + (i + 1) * 30 * 60_000
                add(
                    EpgEntry(
                        channelId = ch.id,
                        title = "${ch.name} — programme ${i + 1}",
                        description = null,
                        startMillis = start,
                        endMillis = start + 90 * 60_000,
                    )
                )
            }
        }
        val hero = HeroContent(
            channel = channels.first(),
            title = channels.first().name,
            subtitle = "AFC Champions",
            league = "Deportes",
            imageUrl = null,
            isLive = true,
            epg = epg.first(),
        )

        _ui.update {
            it.copy(
                loading = false,
                demo = true,
                message = message,
                categories = categories,
                channels = channels,
                sports = sports,
                hero = hero,
                epg = epg,
                epgChannel = channels.first(),
                vodCategories = vodCategories,
                vodCategoryId = vodCategories.first().id,
                movies = movies,
                seriesCategories = seriesCategories,
                seriesCategoryId = seriesCategories.first().id,
                series = series,
            )
        }
    }

    companion object {
        const val OTHER_CATEGORY = "__other"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SirNiyaApp
                CatalogViewModel(app.container.servers, app.container.providers, app.container.favorites)
            }
        }
    }
}
