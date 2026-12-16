package com.sirniya.tv.ui.servers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.*
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.UUID

private val MAC_REGEX = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")

@Composable
fun ServerEditScreen(serverId: String?, onDone: () -> Unit) {
    val container = (LocalContext.current.applicationContext as SirNiyaApp).container
    val scope = rememberCoroutineScope()

    val existing = remember(serverId) {
        serverId?.let { id -> container.servers.servers.value.firstOrNull { it.id == id } }
    }
    val x = existing as? XtreamServer
    val s = existing as? StalkerServer
    val m = existing as? M3uServer

    var type by remember { mutableStateOf(existing?.type ?: ServerType.XTREAM) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var host by remember { mutableStateOf(x?.host ?: "") }
    var user by remember { mutableStateOf(x?.username ?: "") }
    var pass by remember { mutableStateOf(x?.password ?: "") }
    var portal by remember { mutableStateOf(s?.portalUrl ?: "") }
    var mac by remember { mutableStateOf(s?.macAddress ?: "00:1A:79:") }
    var m3uUrl by remember { mutableStateOf(m?.url ?: "") }
    var epgUrl by remember { mutableStateOf(m?.epgUrl ?: "") }

    var testing by remember { mutableStateOf(false) }
    var testMsg by remember { mutableStateOf<String?>(null) }
    var testOk by remember { mutableStateOf(false) }

    // TV : focus initial sur « Annuler » pour que le D-pad fonctionne sans clavier.
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { cancelFocus.requestFocus() } }

    fun build(): ServerProfile? {
        val id = existing?.id ?: UUID.randomUUID().toString()
        val enabled = existing?.enabled ?: true
        val n = name.trim()
        if (n.isEmpty()) return null
        return when (type) {
            ServerType.XTREAM ->
                if (host.isBlank() || user.isBlank() || pass.isBlank()) null
                else XtreamServer(id, n, enabled, host.trim(), user.trim(), pass.trim())
            ServerType.STALKER ->
                if (portal.isBlank() || !MAC_REGEX.matches(mac.trim())) null
                else StalkerServer(id = id, name = n, enabled = enabled, portalUrl = portal.trim(), macAddress = mac.trim().uppercase())
            ServerType.M3U ->
                if (m3uUrl.isBlank()) null
                else M3uServer(id = id, name = n, enabled = enabled, url = m3uUrl.trim(), epgUrl = epgUrl.trim().ifBlank { null })
        }
    }

    Column(
        Modifier.fillMaxSize().background(NightBlack).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(if (existing == null) t("Ajouter un serveur") else t("Modifier le serveur"), color = Color.White, fontSize = 24.sp)

        if (existing == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ServerType.entries.forEach { st ->
                    FilterChip(
                        selected = type == st,
                        onClick = { type = st; testMsg = null },
                        label = { Text(st.label()) },
                        modifier = Modifier.tvFocusBorder(shape = RoundedCornerShape(8.dp)),
                    )
                }
            }
        } else {
            Text(tf("Type : %s", type.label()), color = TextSoft)
        }

        Field(t("Nom du serveur"), name) { name = it }

        when (type) {
            ServerType.XTREAM -> {
                Field(t("Hôte (ex: http://exemple.tv:8080)"), host) { host = it }
                Field(t("Nom d'utilisateur"), user) { user = it }
                Field(t("Mot de passe"), pass, secret = true) { pass = it }
            }
            ServerType.STALKER -> {
                Field(t("URL du portail (ex: http://portail.tv/c/)"), portal) { portal = it }
                Field(t("Adresse MAC (00:1A:79:XX:XX:XX)"), mac) { mac = it }
            }
            ServerType.M3U -> {
                Field(t("URL de la playlist M3U"), m3uUrl) { m3uUrl = it }
                Field(t("URL EPG XMLTV (optionnel)"), epgUrl) { epgUrl = it }
            }
        }

        testMsg?.let { Text(it, color = if (testOk) AccentOrange else Color(0xFFFF6B6B)) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(enabled = !testing, modifier = Modifier.tvFocusBorder(), onClick = {
                val srv = build()
                if (srv == null) {
                    testOk = false
                    testMsg = t("Champs incomplets ou invalides")
                } else {
                    testing = true
                    testOk = false
                    testMsg = t("Test en cours…")
                    scope.launch {
                        val r = container.providers.create(srv).authenticate()
                        testMsg = r.fold(
                            onSuccess = { info ->
                                testOk = true
                                buildString {
                                    append(t("Connexion OK"))
                                    info.expiresAtMillis?.let { append(tf(" · expire le %s", DateFormat.getDateInstance().format(Date(it)))) }
                                    info.channelCount?.let { append(tf(" · %s entrées", it)) }
                                    info.maxConnections?.let { append(tf(" · %s connexion(s) max", it)) }
                                }
                            },
                            onFailure = {
                                testOk = false
                                tf("Échec : %s", it.message ?: it.javaClass.simpleName)
                            },
                        )
                        testing = false
                    }
                }
            }) { Text(t("Tester la connexion")) }

            Button(onClick = {
                val srv = build()
                if (srv == null) testMsg = t("Champs incomplets ou invalides")
                else { container.servers.upsert(srv); onDone() }
            }, modifier = Modifier.tvFocusBorder()) { Text(t("Enregistrer")) }

            TextButton(onClick = onDone, modifier = Modifier.tvFocusBorder().focusRequester(cancelFocus)) { Text(t("Annuler")) }
        }
    }
}

@Composable
private fun Field(label: String, value: String, secret: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
    )
}

private fun ServerType.label() = when (this) {
    ServerType.XTREAM -> "Xtream"
    ServerType.STALKER -> "Stalker"
    ServerType.M3U -> "M3U"
}
