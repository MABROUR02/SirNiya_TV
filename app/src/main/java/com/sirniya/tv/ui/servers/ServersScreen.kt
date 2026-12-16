package com.sirniya.tv.ui.servers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.M3uServer
import com.sirniya.tv.domain.model.ServerProfile
import com.sirniya.tv.domain.model.ServerType
import com.sirniya.tv.domain.model.StalkerServer
import com.sirniya.tv.domain.model.XtreamServer
import com.sirniya.tv.domain.model.type
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Cartes visibles par page : 3 colonnes × 2 lignes (comme l'écran Serveurs de référence). */
private const val CELLS_PER_PAGE = 6
private const val GRID_COLUMNS = 3
private const val GRID_ROWS = 2

/**
 * Gestion des serveurs : grille paginée de cartes (type, état, adresse),
 * carte « Ajouter un serveur », barre d'actions (Supprimer / Ajouter /
 * Modifier / Filtrer) et sauvegarde de la liste.
 */
@Composable
fun ServersScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onQr: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val container = (LocalContext.current.applicationContext as SirNiyaApp).container
    val repo = container.servers
    val servers by repo.servers.collectAsState()
    val activeId by repo.activeId.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val json = remember { Json { encodeDefaults = true; ignoreUnknownKeys = true } }
    val listSerializer = remember { ListSerializer(ServerProfile.serializer()) }

    var page by rememberSaveable { mutableStateOf(0) }
    var filterName by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<ServerProfile?>(null) }
    var testingId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusOk by remember { mutableStateOf(false) }

    // Sauvegarde / restauration de la liste des serveurs dans un fichier JSON.
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.encodeToString(listSerializer, servers).toByteArray())
            } ?: error("flux impossible")
        }.onSuccess {
            statusOk = true
            status = tf("Sauvegarde effectuée : %d serveur(s).", servers.size)
        }.onFailure {
            statusOk = false
            status = tf("Échec de la sauvegarde : %s", it.message ?: it.javaClass.simpleName)
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.reader().readText()
            } ?: error("fichier illisible")
            val restored = json.decodeFromString(listSerializer, text)
            require(restored.isNotEmpty()) { "aucun serveur dans le fichier" }
            restored.forEach { repo.upsert(it) }
            restored.size
        }.onSuccess { count ->
            statusOk = true
            status = tf("%d serveur(s) récupéré(s).", count)
        }.onFailure {
            statusOk = false
            status = tf("Échec de la récupération : %s", it.message ?: it.javaClass.simpleName)
        }
    }

    val filter = filterName?.let { runCatching { ServerType.valueOf(it) }.getOrNull() }
    val filtered = servers.filter { filter == null || it.type == filter }
    // Dernière cellule de la grille : la carte « Ajouter un serveur ».
    val cells: List<ServerProfile?> = filtered + listOf(null)
    val pageCount = ((cells.size + CELLS_PER_PAGE - 1) / CELLS_PER_PAGE).coerceAtLeast(1)
    val pageStart = page * CELLS_PER_PAGE
    val pageCellCount = (cells.size - pageStart).coerceIn(0, CELLS_PER_PAGE)

    LaunchedEffect(pageCount) { if (page > pageCount - 1) page = pageCount - 1 }

    // Curseur de la grille : déplacé par les 4 flèches, OK active la carte.
    var cursor by remember { mutableStateOf(0) }
    LaunchedEffect(page, cells.size) {
        cursor = cursor.coerceIn(0, (pageCellCount - 1).coerceAtLeast(0))
    }
    val selectedServer = cells.getOrNull(pageStart + cursor) as? ServerProfile

    val gridFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { requestTvFocus(gridFocus) }

    fun cycleFilter() {
        val next = when (filter) {
            null -> ServerType.XTREAM
            ServerType.XTREAM -> ServerType.STALKER
            ServerType.STALKER -> ServerType.M3U
            ServerType.M3U -> null
        }
        filterName = next?.name
        page = 0
    }

    fun activate(srv: ServerProfile) {
        if (testingId != null) return
        testingId = srv.id
        status = null
        scope.launch {
            val result = container.providers.create(srv).authenticate()
            result.fold(
                onSuccess = {
                    repo.setActive(srv.id)
                    statusOk = true
                    status = tf("Connexion OK · %s activé", srv.name)
                },
                onFailure = {
                    statusOk = false
                    status = tf("Échec : %s", it.message ?: it.javaClass.simpleName)
                },
            )
            testingId = null
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(NightBlack)
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp)
            // Page Up / Page Down (et P+/P- canal) : une page de serveurs à la fois.
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.PageUp, Key.ChannelUp -> {
                        if (page > 0) page--
                        true
                    }
                    Key.PageDown, Key.ChannelDown -> {
                        if (page < pageCount - 1) page++
                        true
                    }
                    else -> false
                }
            },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.tvFocusBorder()) { Text(t("← Retour")) }
            Spacer(Modifier.width(8.dp))
            Text(
                t("Serveurs"),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onQr, modifier = Modifier.tvFocusBorder()) { Text(t("▣ Code QR"), fontSize = 12.sp) }
            TextButton(
                onClick = {
                    val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        .format(java.util.Date())
                    backupLauncher.launch("SirNiya_TV_servers_$stamp.json")
                },
                modifier = Modifier.tvFocusBorder(),
            ) { Text(t("Backup"), fontSize = 12.sp) }
            TextButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                modifier = Modifier.tvFocusBorder(),
            ) { Text(t("Récupérer"), fontSize = 12.sp) }
        }

        status?.let {
            Text(it, color = if (statusOk) Color(0xFF7FD67F) else Color(0xFFFF6B6B), fontSize = 12.sp)
        }

        Spacer(Modifier.height(6.dp))

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(gridFocus)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val col = cursor % GRID_COLUMNS
                    when (event.key) {
                        Key.DirectionLeft ->
                            if (col > 0) { cursor--; true } else false
                        Key.DirectionRight ->
                            if (col < GRID_COLUMNS - 1 && cursor + 1 < pageCellCount) { cursor++; true } else false
                        Key.DirectionUp ->
                            if (cursor >= GRID_COLUMNS) { cursor -= GRID_COLUMNS; true } else false
                        Key.DirectionDown ->
                            if (cursor + GRID_COLUMNS < pageCellCount) { cursor += GRID_COLUMNS; true } else false
                        Key.DirectionCenter, Key.Enter -> {
                            val cell = cells.getOrNull(pageStart + cursor)
                            when {
                                cell != null -> activate(cell)
                                pageStart + cursor == filtered.size -> onAdd()
                            }
                            true
                        }
                        else -> false
                    }
                },
        ) {
            Column(Modifier.fillMaxSize()) {
                repeat(GRID_ROWS) { row ->
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        repeat(GRID_COLUMNS) { col ->
                            val local = row * GRID_COLUMNS + col
                            val index = pageStart + local
                            Box(Modifier.weight(1f).fillMaxHeight().padding(5.dp)) {
                                val cell = cells.getOrNull(index)
                                when {
                                    cell != null -> ServerCard(
                                        server = cell,
                                        active = cell.id == activeId,
                                        selected = local == cursor,
                                        testing = testingId == cell.id,
                                        onClick = { activate(cell) },
                                    )
                                    index == filtered.size -> AddServerCard(
                                        selected = local == cursor,
                                        onClick = onAdd,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = { if (page > 0) page-- },
                enabled = page > 0,
                modifier = Modifier.tvFocusBorder(),
            ) { Text("‹") }
            Text(tf("Page %d / %d", page + 1, pageCount), color = TextSoft, fontSize = 12.sp)
            TextButton(
                onClick = { if (page < pageCount - 1) page++ },
                enabled = page < pageCount - 1,
                modifier = Modifier.tvFocusBorder(),
            ) { Text("›") }
        }

        Spacer(Modifier.height(4.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FooterAction(
                label = t("Supprimer"),
                color = Color(0xFFFF5A5A),
                enabled = selectedServer != null,
                onClick = { selectedServer?.let { pendingDelete = it } },
            )
            FooterAction(
                label = t("Ajouter"),
                color = Color(0xFF37D67A),
                onClick = onAdd,
            )
            FooterAction(
                label = t("Modifier"),
                color = Color(0xFFFFC94D),
                enabled = selectedServer != null,
                onClick = { selectedServer?.let { onEdit(it.id) } },
            )
            FooterAction(
                label = if (filter != null) "${t("Filtrer")} · ${filterLabel(filter)}" else t("Filtrer"),
                color = Color(0xFF4FA3FF),
                onClick = { cycleFilter() },
            )
        }
    }

    pendingDelete?.let { srv ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(t("Supprimer le serveur ?")) },
            text = { Text(tf("%s sera retiré de la liste.", srv.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        repo.delete(srv.id)
                        pendingDelete = null
                        statusOk = true
                        status = tf("Serveur supprimé : %s", srv.name)
                    },
                    modifier = Modifier.tvFocusBorder(),
                ) { Text(t("Supprimer"), color = Color(0xFFFF5A5A)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }, modifier = Modifier.tvFocusBorder()) {
                    Text(t("Annuler"))
                }
            },
        )
    }
}

/** Carte d'un serveur : badge du type, nom, état, expiration et adresse. */
@Composable
private fun ServerCard(
    server: ServerProfile,
    active: Boolean,
    selected: Boolean,
    testing: Boolean,
    onClick: () -> Unit,
) {
    val type = server.type
    val accent = typeColor(type)
    Column(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface1.copy(alpha = 0.6f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else accent.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
            )
            .pointerInput(onClick) { detectTapGestures { onClick() } }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TypeBadge(type, accent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    server.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(typeLabel(type), color = accent, fontSize = 11.sp)
                Spacer(Modifier.height(3.dp))
                if (testing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(11.dp), strokeWidth = 1.5.dp, color = accent)
                        Spacer(Modifier.width(6.dp))
                        Text(t("Test en cours…"), color = TextSoft, fontSize = 10.sp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .background(
                                    if (active) Color(0xFF37D67A) else if (server.enabled) Color(0xFF7FD67F) else Color(0xFF8A8A8A),
                                    CircleShape,
                                ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                active -> t("Actif")
                                server.enabled -> t("Configuré")
                                else -> t("Désactivé")
                            },
                            color = if (active || server.enabled) Color(0xFF7FD67F) else TextSoft,
                            fontSize = 10.sp,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(t("Expire : ---"), color = TextSoft, fontSize = 10.sp)
                Text(
                    server.address(),
                    color = TextSoft.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Row {
            Text(t("JAUNE Modifier"), color = Color(0xFFFFC94D), fontSize = 8.sp)
            Text(" · ", color = TextSoft, fontSize = 8.sp)
            Text(t("ROUGE Supprimer"), color = Color(0xFFFF5A5A), fontSize = 8.sp)
            Text(" · ", color = TextSoft, fontSize = 8.sp)
            Text(t("OK Activer"), color = TextSoft, fontSize = 8.sp)
        }
    }
}

/** Carte « Ajouter un serveur » (dernière cellule de la grille). */
@Composable
private fun AddServerCard(
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface1.copy(alpha = 0.6f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) AccentOrange else AccentOrange.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
            )
            .pointerInput(onClick) { detectTapGestures { onClick() } }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .border(2.dp, AccentOrange, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("+", color = AccentOrange, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    t("Ajouter un serveur").uppercase(),
                    color = AccentOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text("Xtream Codes", color = TextSoft, fontSize = 10.sp)
                Text("Stalker Portal", color = TextSoft, fontSize = 10.sp)
                Text("M3U Playlist", color = TextSoft, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(t("OK · Sélectionner"), color = AccentOrange, fontSize = 9.sp)
    }
}

@Composable
private fun TypeBadge(type: ServerType, accent: Color) {
    Box(
        Modifier.size(52.dp).border(2.dp, accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            when (type) {
                ServerType.XTREAM -> "XC"
                ServerType.STALKER -> "ST"
                ServerType.M3U -> "M3U"
            },
            color = accent,
            fontSize = if (type == ServerType.M3U) 12.sp else 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun RowScope.FooterAction(
    label: String,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        border = BorderStroke(1.5.dp, if (enabled) color else color.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = Modifier.weight(1f).tvFocusBorder(shape = RoundedCornerShape(50)),
    ) {
        Box(Modifier.size(9.dp).background(if (enabled) color else color.copy(alpha = 0.3f), CircleShape))
        Spacer(Modifier.width(7.dp))
        Text(
            label,
            color = if (enabled) Color.White else TextSoft.copy(alpha = 0.5f),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun typeColor(type: ServerType): Color = when (type) {
    ServerType.XTREAM -> Color(0xFF4FA3FF)
    ServerType.STALKER -> Color(0xFFB07CFF)
    ServerType.M3U -> Color(0xFF37D67A)
}

private fun typeLabel(type: ServerType): String = when (type) {
    ServerType.XTREAM -> "Xtream Codes"
    ServerType.STALKER -> "Stalker Portal"
    ServerType.M3U -> "M3U Playlist"
}

private fun filterLabel(type: ServerType): String = when (type) {
    ServerType.XTREAM -> "Xtream"
    ServerType.STALKER -> "Stalker"
    ServerType.M3U -> "M3U"
}

private fun ServerProfile.address(): String = when (this) {
    is XtreamServer -> host
    is StalkerServer -> portalUrl
    is M3uServer -> url
}
