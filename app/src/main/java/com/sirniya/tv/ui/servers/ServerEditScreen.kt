package com.sirniya.tv.ui.servers

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.*
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import com.sirniya.tv.web.LanWebPortal
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.UUID

private val MAC_REGEX = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")

/**
 * Ajout / modification d'un serveur. En mode ajout, la moitié gauche affiche le
 * QR code du portail web local (ajout depuis un téléphone) et la moitié droite
 * le formulaire Xtream / Stalker / M3U.
 */
@Composable
fun ServerEditScreen(
    serverId: String?,
    onDone: () -> Unit,
    onScanQr: () -> Unit = {},
) {
    val container = (LocalContext.current.applicationContext as SirNiyaApp).container
    val scope = rememberCoroutineScope()

    val existing = remember(serverId) {
        serverId?.let { id -> container.servers.servers.value.firstOrNull { it.id == id } }
    }
    val x = existing as? XtreamServer
    val s = existing as? StalkerServer
    val m = existing as? M3uServer
    val isNew = existing == null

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

    // Portail web local : uniquement nécessaire à l'ajout (QR à scanner).
    val portalService = container.webPortal
    val portalInfo by portalService.info.collectAsState()
    val qr = rememberQrBitmap(portalInfo?.url)
    LaunchedEffect(isNew) {
        if (!isNew) return@LaunchedEffect
        while (isActive) {
            delay(2_500)
            portalService.refresh()
        }
    }
    DisposableEffect(isNew) {
        if (isNew) portalService.start()
        onDispose { if (isNew) portalService.stop() }
    }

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

    fun testConnection() {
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
    }

    fun save() {
        val srv = build()
        if (srv == null) testMsg = t("Champs incomplets ou invalides")
        else {
            container.servers.upsert(srv)
            onDone()
        }
    }

    val formContent: @Composable () -> Unit = {
        Text(
            if (isNew) t("Ajouter un serveur") else t("Modifier le serveur"),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        if (isNew) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ServerType.entries.forEach { st ->
                    TypeTab(st, selected = type == st) { type = it; testMsg = null }
                }
            }
        } else {
            Text(tf("Type : %s", type.label()), color = TextSoft, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))

        Field(t("Nom du serveur"), name) { name = it }
        when (type) {
            ServerType.XTREAM -> {
                Field(t("Hôte"), host, placeholder = "http://exemple.tv:8080") { host = it }
                Field(t("Nom d'utilisateur"), user) { user = it }
                Field(t("Mot de passe"), pass, secret = true) { pass = it }
            }
            ServerType.STALKER -> {
                Field(t("URL du portail"), portal, placeholder = "http://portail.tv/c/") { portal = it }
                Field(t("Adresse MAC"), mac, placeholder = "00:1A:79:XX:XX:XX") { mac = it }
            }
            ServerType.M3U -> {
                Field(t("URL de la playlist M3U"), m3uUrl) { m3uUrl = it }
                Field(t("URL EPG XMLTV (optionnel)"), epgUrl) { epgUrl = it }
            }
        }

        testMsg?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = if (testOk) AccentOrange else Color(0xFFFF6B6B), fontSize = 12.sp)
        }
    }

    val actions: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                enabled = !testing,
                onClick = { testConnection() },
                modifier = Modifier.tvFocusBorder(),
            ) {
                if (testing) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(t("Tester la connexion"))
            }
            Button(onClick = { save() }, modifier = Modifier.tvFocusBorder()) { Text(t("Enregistrer")) }
            TextButton(
                onClick = onDone,
                modifier = Modifier.tvFocusBorder().focusRequester(cancelFocus),
            ) { Text(t("Annuler")) }
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(NightBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        val compact = maxWidth < 760.dp
        if (compact) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (isNew) PortalPanel(qr, portalInfo, onRetry = { portalService.start() }, onScanQr = onScanQr)
                formContent()
                Spacer(Modifier.height(4.dp))
                actions()
            }
        } else {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                if (isNew) {
                    PortalPanel(
                        qr = qr,
                        info = portalInfo,
                        modifier = Modifier.weight(0.85f).fillMaxSize(),
                        onRetry = { portalService.start() },
                        onScanQr = onScanQr,
                    )
                }
                Column(Modifier.weight(if (isNew) 1.15f else 1f).fillMaxSize()) {
                    formContent()
                    Spacer(Modifier.weight(1f))
                    actions()
                }
            }
        }
    }
}

/** Onglet de type de serveur (Xtream / Stalker / M3U), style « barre d'onglets ». */
@Composable
private fun RowScope.TypeTab(type: ServerType, selected: Boolean, onSelect: (ServerType) -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) AccentOrange else Surface1)
            .tvFocusBorder(shape = RoundedCornerShape(6.dp))
            .clickable { onSelect(type) }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            type.label(),
            color = if (selected) Color.Black else Color.White,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

/**
 * Panneau gauche de l'ajout : QR code du portail web local, adresse à ouvrir
 * depuis un autre appareil, et accès au scan d'un QR de fournisseur.
 */
@Composable
private fun PortalPanel(
    qr: ImageBitmap?,
    info: LanWebPortal.Info?,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit,
    onScanQr: () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Surface1.copy(alpha = 0.55f))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(250.dp),
        ) {
            if (qr != null) {
                Image(
                    bitmap = qr,
                    contentDescription = t("Code QR du portail d'ajout de serveurs"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentOrange)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (info == null) {
            Text(
                t("Réseau local indisponible"),
                color = Color(0xFFFFB4B4),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                t("Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau."),
                color = TextSoft,
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onRetry, modifier = Modifier.tvFocusBorder()) { Text(t("Réessayer")) }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Color(0xFF37D67A), CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    t("Portail actif sur le réseau local"),
                    color = Color(0xFF7DFFB2),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                info.shortUrl,
                color = AccentOrange,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
            Text(
                info.url,
                color = TextSoft,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                t("Scannez ce code QR avec votre téléphone."),
                color = Color.White,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                t("Ou ouvrez cette adresse dans un navigateur :"),
                color = TextSoft,
                fontSize = 11.sp,
            )
            Text(
                t("Serveurs acceptés : Xtream, Stalker, M3U"),
                color = TextSoft,
                fontSize = 11.sp,
            )
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onScanQr, modifier = Modifier.tvFocusBorder()) {
            Text(t("▣ Scanner un QR de fournisseur"), fontSize = 12.sp)
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    placeholder: String? = null,
    secret: Boolean = false,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = TextSoft.copy(alpha = 0.6f)) } },
        singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun ServerType.label() = when (this) {
    ServerType.XTREAM -> "Xtream"
    ServerType.STALKER -> "Stalker"
    ServerType.M3U -> "M3U"
}
