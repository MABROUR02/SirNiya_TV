package com.sirniya.tv.ui.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sirniya.tv.update.UpdateInfo
import com.sirniya.tv.update.UpdateUiState
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * Dialogue de confirmation affiché dès qu'une version plus récente est trouvée.
 * L'utilisateur choisit d'installer, de reporter ou d'ignorer cette version.
 */
@Composable
fun UpdateDialog(
    state: UpdateUiState,
    currentVersion: String,
    onInstall: () -> Unit,
    onInstallNow: () -> Unit,
    onLater: () -> Unit,
    onIgnore: () -> Unit,
    onRetry: () -> Unit,
) {
    val info = when (state) {
        is UpdateUiState.Available -> state.info
        is UpdateUiState.Downloading -> state.info
        is UpdateUiState.Ready -> state.info
        is UpdateUiState.Failed -> state.info
        else -> null
    } ?: return

    val downloading = state is UpdateUiState.Downloading

    Dialog(
        onDismissRequest = { if (!downloading) onLater() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !downloading,
            dismissOnClickOutside = !downloading,
        ),
    ) {
        Surface(
            color = Color(0xFF1B1611),
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 26.dp,
            modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(0.92f),
        ) {
            Column(Modifier.padding(24.dp)) {
                Header(state = state, info = info, currentVersion = currentVersion)
                Spacer(Modifier.height(18.dp))

                when (state) {
                    is UpdateUiState.Available -> {
                        Changelog(info)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onInstall,
                            modifier = Modifier.fillMaxWidth().tvFocusBorder(),
                        ) { Text(t("Installer la mise à jour")) }
                        Spacer(Modifier.height(6.dp))
                        if (info.mandatory) {
                            Text(
                                t("Cette mise à jour est obligatoire pour continuer."),
                                color = Color(0xFFFFB4B4),
                                fontSize = 11.sp,
                            )
                        } else {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                TextButton(onClick = onLater, modifier = Modifier.tvFocusBorder()) { Text(t("Plus tard (24 h)")) }
                                TextButton(onClick = onIgnore, modifier = Modifier.tvFocusBorder()) { Text(t("Ignorer cette version")) }
                            }
                        }
                    }

                    is UpdateUiState.Downloading -> {
                        Text(
                            t("Téléchargement de l'APK…"),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(10.dp))
                        val progress = state.progress
                        if (progress >= 0f) {
                            LinearProgressIndicator(
                                progress = progress.coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                color = AccentOrange,
                                trackColor = Surface1,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "${(progress * 100).toInt()} %",
                                color = AccentOrange,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                color = AccentOrange,
                                trackColor = Surface1,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(t("Connexion au serveur…"), color = TextSoft, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            t("Ne fermez pas l'application pendant le téléchargement."),
                            color = TextSoft,
                            fontSize = 11.sp,
                        )
                    }

                    is UpdateUiState.Ready -> {
                        Text(
                            t("Le fichier est téléchargé et vérifié. Android va afficher sa propre confirmation d'installation."),
                            color = TextSoft,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onInstallNow,
                            modifier = Modifier.fillMaxWidth().tvFocusBorder(),
                        ) { Text(t("Installer maintenant")) }
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = onLater, modifier = Modifier.fillMaxWidth().tvFocusBorder()) {
                            Text(t("Plus tard (24 h)"))
                        }
                    }

                    is UpdateUiState.Failed -> {
                        Text(
                            tf("Échec : %s", state.message),
                            color = Color(0xFFFF9A9A),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(onClick = onRetry, modifier = Modifier.weight(1f).tvFocusBorder()) {
                                Text(t("Réessayer"))
                            }
                            OutlinedButton(onClick = onLater, modifier = Modifier.weight(1f).tvFocusBorder()) {
                                Text(t("Plus tard (24 h)"))
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun Header(
    state: UpdateUiState,
    info: UpdateInfo,
    currentVersion: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).background(AccentOrange.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("↑", color = AccentOrange, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                when (state) {
                    is UpdateUiState.Ready -> t("Mise à jour prête")
                    is UpdateUiState.Failed -> t("Mise à jour interrompue")
                    else -> t("Mise à jour disponible")
                },
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                tf("SirNiya_TV %s · installée : v%s", info.versionName, currentVersion),
                color = TextSoft,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun Changelog(info: UpdateInfo) {
    Surface(
        color = Surface1.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    t("NOUVEAUTÉS"),
                    color = AccentOrange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.weight(1f))
                info.sizeBytes?.let { bytes ->
                    Text(formatSize(bytes), color = TextSoft, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                info.changelog.ifBlank { t("Améliorations et corrections diverses.") },
                color = TextSoft,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
        }
    }
}

private fun formatSize(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) "%.1f ".format(mb) + t("Mo") else "${bytes / 1024} " + t("Ko")
}
