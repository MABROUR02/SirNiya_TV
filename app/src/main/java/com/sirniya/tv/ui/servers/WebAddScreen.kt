package com.sirniya.tv.ui.servers

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Écran « Code QR » : affiche un QR code qui ouvre le portail web local de
 * l'application. Un téléphone / tablette / TV Android connecté au même réseau
 * peut ainsi ajouter les serveurs depuis son navigateur.
 */
@Composable
fun WebAddScreen(
    onBack: () -> Unit,
    onScanProvider: () -> Unit,
    onManual: () -> Unit,
) {
    val context = LocalContext.current
    val portal = (context.applicationContext as SirNiyaApp).container.webPortal
    val info by portal.info.collectAsState()
    val clipboard = LocalClipboardManager.current
    val qr = rememberQrBitmap(info?.url)

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(2_500)
            portal.refresh()
        }
    }

    DisposableEffect(Unit) {
        portal.start()
        onDispose { portal.stop() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(NightBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.tvFocusBorder()) { Text(t("← Retour")) }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    t("Ajouter des serveurs"),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    t("Scannez le code avec un téléphone, une tablette ou une TV Android"),
                    color = TextSoft,
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val compact = maxWidth < 700.dp
            if (compact) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Spacer(Modifier.height(4.dp))
                    PortalQrCard(qr)
                    PortalInfo(
                        info = info,
                        modifier = Modifier.fillMaxWidth(),
                        onRetry = { portal.start() },
                        onCopy = {
                            info?.let {
                                clipboard.setText(AnnotatedString(it.url))
                                Toast.makeText(context, t("Lien copié"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }
            } else {
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(30.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PortalQrCard(qr)
                    PortalInfo(
                        info = info,
                        modifier = Modifier.weight(1f),
                        onRetry = { portal.start() },
                        onCopy = {
                            info?.let {
                                clipboard.setText(AnnotatedString(it.url))
                                Toast.makeText(context, t("Lien copié"), Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onScanProvider,
                modifier = Modifier.weight(1f).tvFocusBorder(),
            ) { Text(t("Scanner un QR de fournisseur")) }
            TextButton(
                onClick = onManual,
                modifier = Modifier.weight(1f).tvFocusBorder(),
            ) { Text(t("Saisir manuellement")) }
        }
    }
}

@Composable
private fun PortalQrCard(qr: ImageBitmap?) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 10.dp,
        modifier = Modifier.size(286.dp),
    ) {
        if (qr != null) {
            Image(
                bitmap = qr,
                contentDescription = t("Code QR du portail d'ajout de serveurs"),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(14.dp),
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentOrange)
            }
        }
    }
}

@Composable
private fun PortalInfo(
    info: com.sirniya.tv.web.LanWebPortal.Info?,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit,
    onCopy: () -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (info == null) {
            Text(
                t("Réseau local indisponible"),
                color = Color(0xFFFFB4B4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                t("Connectez cet appareil au Wi-Fi ou à Ethernet, puis réessayez. Le téléphone qui scanne le code doit être sur le même réseau."),
                color = TextSoft,
                fontSize = 13.sp,
            )
            Button(onClick = onRetry, modifier = Modifier.tvFocusBorder()) { Text(t("Réessayer")) }
            Text(
                t("Vous pouvez aussi utiliser « Saisir manuellement »."),
                color = TextSoft,
                fontSize = 12.sp,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Color(0xFF37D67A), CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    t("Portail actif sur le réseau local"),
                    color = Color(0xFF7DFFB2),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                t("Scannez ce code QR puis remplissez le formulaire depuis l'autre appareil."),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                info.shortUrl,
                color = AccentOrange,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
            SelectionContainer {
                Text(info.url, color = TextSoft, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onCopy, modifier = Modifier.tvFocusBorder()) { Text(t("Copier le lien")) }

            Text(
                t("1. Scannez le QR avec un téléphone, une tablette ou une TV Android.\n2. Choisissez Xtream, Stalker ou M3U et saisissez vos identifiants.\n3. Validez : le serveur apparaît ici et devient actif."),
                color = TextSoft,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Start,
            )
        }
    }
}
