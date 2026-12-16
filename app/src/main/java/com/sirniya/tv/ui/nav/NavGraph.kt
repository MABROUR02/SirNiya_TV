package com.sirniya.tv.ui.nav

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.NowPlaying
import com.sirniya.tv.domain.model.PlayableRef
import com.sirniya.tv.domain.model.ContentType
import com.sirniya.tv.domain.model.playableRef
import com.sirniya.tv.ui.player.PlayerScreen
import com.sirniya.tv.ui.servers.QrScanScreen
import com.sirniya.tv.ui.servers.ServerEditScreen
import com.sirniya.tv.ui.servers.ServersScreen
import com.sirniya.tv.ui.servers.WebAddScreen

object Routes {
    const val MAIN = "main"
    const val SERVERS = "servers"
    const val SERVERS_WEB = "servers/web"
    const val SERVERS_QR = "servers/qr"
    const val SERVER_EDIT = "server_edit/{id}"
    const val PLAYER = "player"
    fun serverEdit(id: String?) = "server_edit/${id ?: "new"}"
}

@Composable
fun SirNiyaNavHost(widthClass: WindowWidthSizeClass) {
    val nav = rememberNavController()
    val container = (LocalContext.current.applicationContext as SirNiyaApp).container

    // Incrémenté chaque fois qu'on revient sur l'écran principal (ex. sortie du
    // lecteur avec RETOUR) : permet aux écrans de replacer le focus D-pad.
    val entry by nav.currentBackStackEntryAsState()
    var mainResumeTick by remember { mutableIntStateOf(0) }
    val onMain = entry?.destination?.route == Routes.MAIN
    LaunchedEffect(onMain) { if (onMain) mainResumeTick++ }

    // Films / épisodes commencés : alimentent « Continuer à regarder ».
    val history by container.history.entries.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) {
            MainShell(
                widthClass = widthClass,
                resumeTick = mainResumeTick,
                history = history,
                onResume = { entry ->
                    container.liveQueue = emptyList()
                    container.nowPlaying = NowPlaying(entry.ref, entry.title, entry.subtitle, entry.imageUrl)
                    nav.navigate(Routes.PLAYER)
                },
                onClearHistory = { container.history.clear() },
                onPlayChannel = { channel, queue ->
                    container.liveQueue = queue
                    container.nowPlaying = NowPlaying(channel.playableRef(), channel.name, imageUrl = channel.logoUrl)
                    nav.navigate(Routes.PLAYER)
                },
                onPlayMovie = { movie ->
                    container.nowPlaying = NowPlaying(
                        movie.playableRef(),
                        movie.title,
                        subtitle = movie.year,
                        imageUrl = movie.posterUrl,
                    )
                    nav.navigate(Routes.PLAYER)
                },
                onPlaySeriesEpisode = { series, episode ->
                    val ref = PlayableRef(
                        serverId = series.serverId,
                        kind = ContentType.SERIES,
                        id = episode.id,
                        extension = episode.containerExtension,
                        directUrl = episode.directUrl,
                        cmd = episode.cmd,
                    )
                    container.nowPlaying = NowPlaying(
                        ref,
                        "${series.title} · ${episode.title}",
                        subtitle = "S${episode.season} · E${episode.number}",
                        imageUrl = series.posterUrl,
                    )
                    nav.navigate(Routes.PLAYER)
                },
                onOpenServers = { nav.navigate(Routes.SERVERS) },
                onCheckUpdates = { container.updates.check(force = true) },
            )
        }
        composable(Routes.SERVERS) {
            ServersScreen(
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.serverEdit(null)) },
                onQr = { nav.navigate(Routes.SERVERS_WEB) },
                onEdit = { id -> nav.navigate(Routes.serverEdit(id)) },
            )
        }
        composable(Routes.SERVERS_WEB) {
            WebAddScreen(
                onBack = { nav.popBackStack() },
                onScanProvider = { nav.navigate(Routes.SERVERS_QR) },
                onManual = { nav.navigate(Routes.serverEdit(null)) },
            )
        }
        composable(Routes.SERVERS_QR) {
            QrScanScreen(
                onBack = { nav.popBackStack() },
                onDone = { nav.popBackStack(Routes.SERVERS, false) },
                onManual = {
                    nav.popBackStack(Routes.SERVERS, false)
                    nav.navigate(Routes.serverEdit(null))
                },
            )
        }
        composable(
            route = Routes.SERVER_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("id")?.takeIf { it != "new" }
            ServerEditScreen(
                serverId = id,
                onDone = { nav.popBackStack(Routes.SERVERS, false) },
                onScanQr = { nav.navigate(Routes.SERVERS_QR) },
            )
        }
        composable(Routes.PLAYER) {
            PlayerScreen(onBack = { nav.popBackStack() })
        }
    }
}
