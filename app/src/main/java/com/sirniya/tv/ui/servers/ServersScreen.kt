package com.sirniya.tv.ui.servers

import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.ServerProfile
import com.sirniya.tv.domain.model.type
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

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

    // « Activer » teste d'abord le serveur : il n'est activé que si le test de
    // connexion réussit. L'identifiant en cours de test affiche un indicateur.
    var testingId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusOk by remember { mutableStateOf(false) }

    // Sauvegarde / restauration de la liste des serveurs dans un fichier JSON
    // choisi par l'utilisateur (aucune permission nécessaire, tous Android).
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

    // TV : sans focus initial, la télécommande ne pilote pas l'écran.
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { backFocus.requestFocus() } }

    Column(Modifier.fillMaxSize().background(NightBlack).statusBarsPadding().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.tvFocusBorder().focusRequester(backFocus),
            ) { Text(t("← Retour")) }
            Spacer(Modifier.width(12.dp))
            Text(t("Serveurs"), color = Color.White, fontSize = 24.sp, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onQr, modifier = Modifier.tvFocusBorder()) { Text(t("▣ Code QR")) }
            Spacer(Modifier.width(10.dp))
            Button(onClick = onAdd, modifier = Modifier.tvFocusBorder()) { Text(t("+ Ajouter")) }
            Spacer(Modifier.width(10.dp))
            OutlinedButton(
                onClick = {
                    val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        .format(java.util.Date())
                    backupLauncher.launch("SirNiya_TV_servers_$stamp.json")
                },
                modifier = Modifier.tvFocusBorder(),
            ) { Text(t("Backup")) }
            Spacer(Modifier.width(10.dp))
            OutlinedButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                modifier = Modifier.tvFocusBorder(),
            ) { Text(t("Récupérer")) }
        }

        status?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = if (statusOk) Color(0xFF7FD67F) else Color(0xFFFF6B6B), fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))

        if (servers.isEmpty()) {
            Text(t("Aucun serveur. Ajoutez un serveur Xtream, Stalker ou M3U."), color = TextSoft)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onAdd, modifier = Modifier.tvFocusBorder()) { Text(t("+ Ajouter manuellement")) }
                OutlinedButton(onClick = onQr, modifier = Modifier.tvFocusBorder()) { Text(t("▣ Scanner un code QR")) }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(servers, key = { it.id }) { srv ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Indicateur du serveur actif (l'activation passe par « Activer »).
                    RadioButton(selected = srv.id == activeId, onClick = null)
                    Column(Modifier.weight(1f)) {
                        Text(srv.name, color = Color.White)
                        Text(srv.type.name, color = TextSoft, fontSize = 12.sp)
                    }
                    TextButton(
                        enabled = testingId == null,
                        onClick = {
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
                        },
                        modifier = Modifier.tvFocusBorder(),
                    ) {
                        if (testingId == srv.id) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(t("Activer"))
                        }
                    }
                    TextButton(onClick = { onEdit(srv.id) }, modifier = Modifier.tvFocusBorder()) { Text(t("Modifier")) }
                    TextButton(onClick = { repo.delete(srv.id) }, modifier = Modifier.tvFocusBorder()) { Text(t("Supprimer")) }
                }
            }
        }
    }
}
