package com.sirniya.tv.ui.nav

import android.app.UiModeManager
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sirniya.tv.BuildConfig
import com.sirniya.tv.LocalTvKeyHandler
import com.sirniya.tv.data.WatchEntry
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.Episode
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.domain.model.favoriteKey
import com.sirniya.tv.ui.catalog.CatalogViewModel
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.favorites.FavoritesScreen
import com.sirniya.tv.ui.home.InicioScreen
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.settings.SettingsScreen
import com.sirniya.tv.ui.settings.AboutOverlay
import com.sirniya.tv.ui.sports.SportsScreen
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.FocusOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import com.sirniya.tv.ui.tv.TvScreen
import com.sirniya.tv.ui.vod.MovieDetailOverlay
import com.sirniya.tv.ui.vod.SeriesDetailOverlay
import com.sirniya.tv.ui.vod.VodScreen
import com.sirniya.tv.util.exitApplication

/**
 * Coquille principale : rail vertical sur tablette/TV, barre inférieure sur téléphone.
 * Le catalogue est chargé une seule fois et partagé entre tous les écrans.
 */
@Composable
fun MainShell(
    widthClass: WindowWidthSizeClass,
    resumeTick: Int = 0,
    history: List<WatchEntry> = emptyList(),
    onResume: (WatchEntry) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onPlayChannel: (Channel, List<Channel>) -> Unit,
    onPlayMovie: (VodItem) -> Unit,
    onPlaySeriesEpisode: (SeriesItem, Episode) -> Unit,
    onOpenServers: () -> Unit,
    onCheckUpdates: () -> Unit = {},
    vm: CatalogViewModel = viewModel(factory = CatalogViewModel.Factory),
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val seriesDetail by vm.seriesDetail.collectAsStateWithLifecycle()
    val movieDetail by vm.movieDetail.collectAsStateWithLifecycle()
    var selectedName by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // Tolérant aux états sauvegardés d'anciennes versions (ex. « Bientôt » supprimé).
    val selected = AppDestination.entries.firstOrNull { it.name == selectedName } ?: AppDestination.HOME
    val compact = widthClass == WindowWidthSizeClass.Compact

    // Sur Android TV, aucun élément n'a le focus au démarrage : la télécommande
    // semble alors ne rien faire. On place le focus sur l'onglet actif du rail.
    // Certaines boxes Android TV (Mi Box S…) signalent un mode UI « normal » via
    // l'UiModeManager / le détecteur LEANBACK : on se base donc sur la présence du
    // layout rail (écran large) pour garantir le focus D-pad dès le démarrage.
    val isTelevision = remember(context) {
        val pm = context.packageManager
        pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            context.getSystemService(UiModeManager::class.java)?.currentModeType ==
            Configuration.UI_MODE_TYPE_TELEVISION
    }
    val startFocus = remember { FocusRequester() }
    LaunchedEffect(selected, isTelevision, compact) {
        // Le rail (1re colonne) garde le focus sur l'accueil et au retour (Back).
        // Pour les autres écrans, c'est l'écran ouvert qui place le focus sur son
        // premier élément interactif (Paquetes, catégories, réglages…).
        if ((isTelevision || !compact) && selected == AppDestination.HOME) {
            requestTvFocus(startFocus)
        }
    }

    val select: (AppDestination) -> Unit = { selectedName = it.name }

    BackHandler(enabled = selected != AppDestination.HOME) {
        selectedName = AppDestination.HOME.name
    }
    BackHandler(enabled = movieDetail != null) {
        vm.closeMovie()
    }
    BackHandler(enabled = seriesDetail != null) {
        vm.closeSeries()
    }

    // Fallback TV : toute touche D-pad / OK (KEYCODE_DPAD_*, KEYCODE_OK = KEYCODE_DPAD_CENTER)
    // qui n'a pas été consommée par le focus interne (Compose) est déléguée au
    // FocusManager Compose via moveFocus, puis consommée (évite les "Unhandled key").
    val focusManager = LocalFocusManager.current
    val tvKeyHandler: (Int) -> Boolean = { keyCode ->
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_DOWN -> { runCatching { focusManager.moveFocus(FocusDirection.Down) }; true }
            KeyEvent.KEYCODE_DPAD_UP -> { runCatching { focusManager.moveFocus(FocusDirection.Up) }; true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { runCatching { focusManager.moveFocus(FocusDirection.Left) }; true }
            KeyEvent.KEYCODE_DPAD_RIGHT -> { runCatching { focusManager.moveFocus(FocusDirection.Right) }; true }
            else -> false
        }
    }
    CompositionLocalProvider(LocalTvKeyHandler provides tvKeyHandler) {

    val content: @Composable () -> Unit = {
        when (selected) {
            AppDestination.HOME -> InicioScreen(
                state = state,
                resumeItems = history,
                onResume = onResume,
                onClearHistory = onClearHistory,
                onPlayChannel = onPlayChannel,                onOpenMovie = vm::openMovie,
                onOpenSeries = vm::openSeries,
                onOpenTv = { select(AppDestination.TV) },
                onOpenVod = { select(AppDestination.VOD) },
                onOpenSports = { select(AppDestination.SPORTS) },
            )

            AppDestination.SPORTS -> SportsScreen(
                events = state.sports,
                onPlayChannel = onPlayChannel,
            )

            AppDestination.TV -> TvScreen(
                state = state,
                resumeTick = resumeTick,
                onPlayChannel = onPlayChannel,
                onToggleFavorite = vm::toggleFavorite,
            )

            AppDestination.VOD -> VodScreen(
                state = state,
                onPlayMovie = vm::openMovie,
                onOpenSeries = vm::openSeries,
                onEnsureVod = vm::ensureVod,
                onSelectVodCategory = vm::selectVodCategory,
                onEnsureSeries = vm::ensureSeries,
                onSelectSeriesCategory = vm::selectSeriesCategory,
            )

            AppDestination.FAVORITES -> FavoritesScreen(
                state = state,
                onPlayChannel = onPlayChannel,
                onPlayMovie = vm::openMovie,
                onOpenSeries = vm::openSeries,
                onOpenVod = { select(AppDestination.VOD) },
                onToggleFavorite = vm::toggleFavorite,
            )

            AppDestination.SETTINGS -> SettingsScreen(
                state = state,
                onOpenServers = onOpenServers,
                onRefresh = vm::refresh,
                onCheckUpdate = onCheckUpdates,
                onOpenAbout = { showAbout = true },
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (compact) {
            Column(Modifier.fillMaxSize().background(NightBlack).statusBarsPadding()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
                NavigationBar(
                    containerColor = Surface1,
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    AppDestination.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = dest == selected,
                            onClick = { select(dest) },
                            icon = { Icon(dest.icon, contentDescription = dest.label()) },
                            label = { Text(dest.shortLabel(), fontSize = 9.sp, maxLines = 1) },
                        )
                    }
                }
            }
        } else {
            Row(
                Modifier
                    .fillMaxSize()
                    .background(NightBlack)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                NavigationRailMenu(
                    selected = selected,
                    onSelect = select,
                    onOpenAbout = { showAbout = true },
                    onExit = { showExitDialog = true },
                    startFocus = startFocus,
                )
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        }

        val detail = movieDetail
        if (detail != null) {
            Dialog(
                onDismissRequest = vm::closeMovie,
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
            ) {
                MovieDetailOverlay(
                    movie = detail.movie,
                    loading = detail.loading,
                    isFavorite = detail.movie.favoriteKey() in state.favorites,
                    onPlay = {
                        vm.closeMovie()
                        onPlayMovie(detail.movie)
                    },
                    onToggleFavorite = { vm.toggleFavorite(detail.movie.favoriteKey()) },
                    onClose = vm::closeMovie,
                )
            }
        }

        val seriesInfo = seriesDetail
        if (seriesInfo != null) {
            Dialog(
                onDismissRequest = vm::closeSeries,
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
            ) {
                SeriesDetailOverlay(
                    series = seriesInfo.series,
                    episodes = seriesInfo.episodes,
                    loading = seriesInfo.loading,
                    error = seriesInfo.error,
                    isFavorite = seriesInfo.series.favoriteKey() in state.favorites,
                    onPlayEpisode = { episode ->
                        vm.closeSeries()
                        onPlaySeriesEpisode(seriesInfo.series, episode)
                    },
                    onToggleFavorite = { vm.toggleFavorite(seriesInfo.series.favoriteKey()) },
                    onClose = vm::closeSeries,
                )
            }
        }

        if (showAbout) {
            Dialog(
                onDismissRequest = { showAbout = false },
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
            ) {
                AboutOverlay(onClose = { showAbout = false })
            }
        }
    }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(t("Quitter SirNiya_TV ?")) },
            text = { Text(t("L'application va se fermer.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        context.exitApplication()
                    },
                    modifier = Modifier.tvFocusBorder(),
                ) {
                    Text(t("Quitter"), color = Color(0xFFFF2B2B))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }, modifier = Modifier.tvFocusBorder()) {
                    Text(t("Annuler"))
                }
            },
        )
    }
}

@Composable
private fun NavigationRailMenu(
    selected: AppDestination,
    onSelect: (AppDestination) -> Unit,
    onOpenAbout: () -> Unit,
    onExit: () -> Unit,
    startFocus: FocusRequester? = null,
) {
    Column(
        Modifier
            .width(224.dp)
            .fillMaxHeight()
            .background(Color(0xFF14110D))
            .padding(horizontal = 12.dp, vertical = 18.dp),
    ) {
        Text(
            "SirNiya_TV",
            color = Color(0xFF00E676),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 18.dp),
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AppDestination.entries.forEach { dest ->
                RailItem(
                    dest = dest,
                    selected = dest == selected,
                    onClick = { onSelect(dest) },
                    focusRequester = if (dest == selected) startFocus else null,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        var aboutFocused by remember { mutableStateOf(false) }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (aboutFocused) FocusOrange.copy(alpha = 0.30f) else Surface1)
                .tvFocusBorder(shape = RoundedCornerShape(10.dp))
                .onFocusChanged { aboutFocused = it.isFocused }
                .clickable(onClick = onOpenAbout)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = t("À propos"),
                tint = if (aboutFocused) FocusOrange else TextSoft,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                t("À propos"),
                color = if (aboutFocused) FocusOrange else Color.White,
                fontSize = 14.sp,
                fontWeight = if (aboutFocused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(8.dp))
        var exitFocused by remember { mutableStateOf(false) }
        val exitColor = Color(0xFFFF2B2B)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (exitFocused) FocusOrange.copy(alpha = 0.30f) else Surface1)
                .tvFocusBorder(shape = RoundedCornerShape(10.dp))
                .onFocusChanged { exitFocused = it.isFocused }
                .clickable(onClick = onExit)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = t("Exit"),
                tint = exitColor,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                t("Exit"),
                color = exitColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "v${BuildConfig.VERSION_NAME}",
            color = Color(0xFF00E676),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun RailItem(
    dest: AppDestination,
    selected: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val active = selected || focused
    val tint = when {
        focused -> FocusOrange
        selected -> AccentOrange
        else -> TextSoft
    }
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    focused -> FocusOrange.copy(alpha = 0.30f)
                    selected -> AccentOrange.copy(alpha = 0.16f)
                    else -> Color.Transparent
                },
            )
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = FocusOrange,
                shape = RoundedCornerShape(10.dp),
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(dest.icon, contentDescription = null, tint = tint)
        Spacer(Modifier.width(12.dp))
        Text(
            dest.label(),
            color = when {
                focused -> FocusOrange
                selected -> AccentOrange
                else -> Color.White
            },
            fontSize = 14.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
        )
    }
}
