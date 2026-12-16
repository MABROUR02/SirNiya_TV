@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.sirniya.tv.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.KeyEvent
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.ContentType
import com.sirniya.tv.domain.model.StreamRequest
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.TextSoft
import com.sirniya.tv.util.NetworkBypass
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    vm: PlayerViewModel = viewModel(factory = PlayerViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    ImmersiveMode()

    // Liste des chaînes du bouquet courant : ouverte avec OK ou les flèches haut/bas.
    var showChannels by remember { mutableStateOf(false) }
    val playerViewRef = remember { mutableStateOf<PlayerView?>(null) }
    val queue = vm.queue
    val canZap = queue.isNotEmpty() && vm.nowPlaying?.ref?.kind == ContentType.LIVE

    // Après fermeture du panneau, le focus doit revenir au lecteur : sinon la
    // télécommande n'envoie plus les touches au PlayerView et la liste ne
    // s'ouvrirait qu'une seule fois. La fermeture du dialogue étant asynchrone,
    // on réessaie sur plusieurs frames tant que le lecteur n'a pas le focus.
    LaunchedEffect(showChannels) {
        if (showChannels) return@LaunchedEffect
        val view = playerViewRef.value ?: return@LaunchedEffect
        repeat(40) {
            withFrameNanos { }
            if (view.hasFocus()) return@LaunchedEffect
            view.requestFocus()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when (val s = state) {
            PlayerUiState.Loading ->
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = AccentOrange)

            is PlayerUiState.Ready ->
                VideoSurface(
                    request = s.request,
                    title = vm.nowPlaying?.title,
                    startPositionMs = vm.savedPositionMs(),
                    onSaveProgress = vm::saveProgress,
                    canZap = canZap,
                    onShowChannels = { showChannels = true },
                    onPlayerViewCreated = { playerViewRef.value = it },
                    onError = vm::onPlaybackError,
                )

            is PlayerUiState.Error ->
                Column(
                    Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(s.message, color = Color.White, fontSize = 18.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = vm::load, modifier = Modifier.tvFocusBorder()) { Text(t("Réessayer")) }
                        OutlinedButton(onClick = onBack, modifier = Modifier.tvFocusBorder()) { Text(t("Retour"), color = TextSoft) }
                    }
                }
        }
    }

    if (showChannels && canZap) {
        ChannelListOverlay(
            channels = queue,
            currentId = vm.nowPlaying?.ref?.id,
            // La liste reste ouverte après OK : on peut enchaîner ↑/↓ + OK
            // pour zapper plusieurs chaînes. « Retour » ferme le panneau.
            onSelect = { ch -> vm.playChannel(ch) },
            onClose = { showChannels = false },
        )
    }
}

@Composable
private fun VideoSurface(
    request: StreamRequest,
    title: String?,
    startPositionMs: Long,
    onSaveProgress: (Long, Long) -> Unit,
    canZap: Boolean,
    onShowChannels: () -> Unit,
    onPlayerViewCreated: (PlayerView) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var controllerVisible by remember { mutableStateOf(true) }

    // Valeurs toujours à jour lues depuis la vue Android (focus hors Compose).
    val canZapState = rememberUpdatedState(canZap)
    val showChannelsState = rememberUpdatedState(onShowChannels)

    val player = remember(request) {
        val ua = request.headers["User-Agent"]
        val network = if (request.bypassVpn) NetworkBypass.underlyingNetwork(context) else null
        val dataSource: DataSource.Factory = if (network != null) {
            // Le fournisseur refuse le VPN sur son serveur de diffusion : on
            // sort uniquement les connexions du lecteur par le Wi-Fi / mobile.
            val client = OkHttpClient.Builder()
                .socketFactory(NetworkBypass.BoundSocketFactory(network))
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            OkHttpDataSource.Factory(client)
                .setDefaultRequestProperties(request.headers - "User-Agent")
                .apply { if (ua != null) setUserAgent(ua) }
        } else {
            DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(30_000)
                .setDefaultRequestProperties(request.headers - "User-Agent")
                .apply { if (ua != null) setUserAgent(ua) }
        }

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(dataSource))
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(request.url))
                // Reprise : la position est appliquée avant prepare(), sans flash au début.
                if (startPositionMs > 0) seekTo(startPositionMs)
                playWhenReady = true
                prepare()
            }
    }

    // Sauvegarde régulière de la position (films / séries) pour « Continuer à regarder ».
    val saveProgress = rememberUpdatedState(onSaveProgress)
    LaunchedEffect(player) {
        while (true) {
            delay(5_000)
            val duration = player.duration
            if (player.isPlaying) {
                saveProgress.value(player.currentPosition, if (duration > 0) duration else 0L)
            }
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                val http = error.cause as? HttpDataSource.InvalidResponseCodeException
                onError(
                    http?.let { tf("Le serveur a répondu HTTP %s", it.responseCode) }
                        ?: tf("Lecture impossible (%s)", error.errorCodeName)
                )
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> player.pause()
                Lifecycle.Event.ON_START -> player.play()
                else -> Unit
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            // Dernière position mémorisée même si l'utilisateur quitte avant le
            // prochain enregistrement périodique.
            runCatching {
                val duration = player.duration
                saveProgress.value(player.currentPosition, if (duration > 0) duration else 0L)
            }
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                object : PlayerView(ctx) {
                    /**
                     * Télécommande : OK et flèche haut ouvrent la liste des chaînes
                     * du bouquet au lieu des commandes de lecture.
                     */
                    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                        if (canZapState.value && event.action == KeyEvent.ACTION_DOWN) {
                            when (event.keyCode) {
                                KeyEvent.KEYCODE_DPAD_UP,
                                KeyEvent.KEYCODE_DPAD_DOWN,
                                KeyEvent.KEYCODE_DPAD_CENTER,
                                KeyEvent.KEYCODE_ENTER -> {
                                    showChannelsState.value()
                                    return true
                                }
                            }
                        }
                        return super.dispatchKeyEvent(event)
                    }
                }.apply {
                    this.player = player
                    useController = true
                    controllerShowTimeoutMs = 4000
                    keepScreenOn = true
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    isFocusable = true
                    isFocusableInTouchMode = true
                    setControllerVisibilityListener(
                        PlayerView.ControllerVisibilityListener { v -> controllerVisible = (v == View.VISIBLE) }
                    )
                    onPlayerViewCreated(this)
                    post { requestFocus() }   // la télécommande (D-pad) pilote les commandes
                }
            },
            update = { it.player = player },
        )
        if (controllerVisible) {
            Column(Modifier.align(Alignment.TopStart).padding(24.dp)) {
                if (title != null) {
                    Text(title, color = Color.White, fontSize = 16.sp)
                }
                Text(
                    t("RETOUR : bouquets · OK : liste des chaînes"),
                    color = TextSoft,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/**
 * Panneau de zapping : liste des chaînes du bouquet courant.
 * S'ouvre avec OK / flèche haut, se navigue au D-pad, se valide avec OK.
 */
@Composable
private fun ChannelListOverlay(
    channels: List<Channel>,
    currentId: String?,
    onSelect: (Channel) -> Unit,
    onClose: () -> Unit,
) {
    val currentIndex = channels.indexOfFirst { it.id == currentId }.let { if (it < 0) 0 else it }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentIndex)
    val focus = remember { FocusRequester() }

    BackHandler(onBack = onClose)
    LaunchedEffect(currentIndex) {
        runCatching { focus.requestFocus() }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f))) {
            val panelWidth = (maxWidth * 0.44f).coerceIn(300.dp, 480.dp)
            Column(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(panelWidth)
                    .background(Color(0xF214110D))
                    .padding(vertical = 18.dp),
            ) {
                Text(
                    t("Chaînes"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Text(
                    t("OK : regarder · ↑/↓ : chaînes · Retour : fermer"),
                    color = TextSoft,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).padding(top = 8.dp),
                ) {
                    itemsIndexed(channels, key = { _, ch -> ch.id }) { index, ch ->
                        val isCurrent = ch.id == currentId
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                .then(
                                    if (index == currentIndex) Modifier.focusRequester(focus)
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCurrent) AccentOrange.copy(alpha = 0.18f)
                                    else Color.Transparent
                                )
                                .tvFocusBorder(shape = RoundedCornerShape(8.dp))
                                .clickable { onSelect(ch) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                ch.number?.toString() ?: "•",
                                color = if (isCurrent) AccentOrange else TextSoft,
                                fontSize = 12.sp,
                                modifier = Modifier.width(38.dp),
                            )
                            Text(
                                ch.name,
                                color = if (isCurrent) AccentOrange else Color.White,
                                fontSize = 15.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Plein écran immersif pendant la lecture ; les barres système reviennent en quittant l'écran. */
@Composable
private fun ImmersiveMode() {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
