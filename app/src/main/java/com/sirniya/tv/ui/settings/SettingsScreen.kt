package com.sirniya.tv.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.SirNiyaApp
import com.sirniya.tv.domain.model.type
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.I18n
import com.sirniya.tv.ui.i18n.Lang
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.AppPalette
import com.sirniya.tv.ui.theme.AppTheme
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.launch

/**
 * « Ajustes » : serveur actif et langues à gauche, catalogue à droite,
 * informations de l'application en bas (disposition de référence).
 */
@Composable
fun SettingsScreen(
    state: CatalogUiState,
    onOpenServers: () -> Unit,
    onRefresh: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    // Focus D-pad sur la première action utile à l'ouverture de l'écran.
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { requestTvFocus(firstFocus) }

    // Mise à jour de la liste des serveurs depuis le fichier publié en ligne.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var listBusy by remember { mutableStateOf(false) }
    var listStatus by remember { mutableStateOf<String?>(null) }
    var listOk by remember { mutableStateOf(false) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
    ) {
        Text(t("Ajustes"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(t("Serveur, catalogue et application"), color = TextSoft, fontSize = 11.sp)

        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                SettingsCard {
                    Text(t("Serveur actif"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        state.server?.name ?: t("Aucun serveur — mode démonstration"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    state.server?.let {
                        Text(it.type.name, color = TextSoft, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton(
                            label = t("Gérer les serveurs"),
                            onClick = onOpenServers,
                            modifier = Modifier.focusRequester(firstFocus),
                        )
                        PillButton(
                            label = t("Actualiser"),
                            onClick = onRefresh,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                SettingsCard {
                    Text(t("Langue"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LanguageChips()
                    Spacer(Modifier.height(10.dp))
                    Text(t("Thème"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    ThemeChips()
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                SettingsCard {
                    Text(t("Catalogue"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    StatRow(t("Bouquets"), state.categories.size)
                    StatRow(t("Chaînes"), state.channels.size)
                    StatRow(t("Películas"), state.movies.size)
                    StatRow(t("Series"), state.series.size)
                    StatRow(t("Événements sportifs"), state.sports.size)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        SettingsCard {
            if (state.demo) {
                Text(
                    t("Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes."),
                    color = TextSoft,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(8.dp))
            }
            PillButton(
                label = t("Mettre à jour l'application"),
                onClick = onCheckUpdate,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            PillButton(
                label = t("Mettre à jour liste Serveur"),
                onClick = {
                    if (!listBusy) {
                        otpCode = ""
                        showOtpDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !listBusy,
                loading = listBusy,
            )
            listStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (listOk) Color(0xFF7FD67F) else Color(0xFFFF6B6B), fontSize = 12.sp)
            }
        }

        state.message?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = TextSoft, fontSize = 11.sp)
        }
    }

    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { if (!listBusy) showOtpDialog = false },
            title = { Text(t("Code OTA")) },
            text = {
                Column {
                    Text(t("Entrez le code à 4 chiffres pour autoriser la mise à jour des serveurs."))
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { v -> otpCode = v.filter { it.isDigit() }.take(4) },
                        singleLine = true,
                        label = { Text(t("Code (4 chiffres)")) },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !listBusy && otpCode.length == 4,
                    onClick = {
                        val code = otpCode
                        showOtpDialog = false
                        listBusy = true
                        listStatus = null
                        scope.launch {
                            val container = (context.applicationContext as SirNiyaApp).container
                            container.serverList.update(code).fold(
                                onSuccess = { added ->
                                    listOk = true
                                    listStatus = tf("%d serveur(s) ajouté(s) depuis la liste en ligne.", added)
                                },
                                onFailure = {
                                    listOk = false
                                    listStatus = tf("Échec de la mise à jour de la liste : %s", it.message ?: it.javaClass.simpleName)
                                },
                            )
                            listBusy = false
                        }
                    },
                ) { Text(t("Valider")) }
            },
            dismissButton = {
                TextButton(onClick = { if (!listBusy) showOtpDialog = false }) { Text(t("Annuler")) }
            },
        )
    }
}

/** Carte de section commune aux Réglages (compacte pour tenir sur un écran). */
@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Surface1.copy(alpha = 0.55f))
            .padding(12.dp),
    ) {
        content()
    }
}

@Composable
private fun StatRow(label: String, value: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, color = TextSoft, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Sélecteur de langue : chaque libellé est affiché dans sa propre langue, sur une seule ligne. */
@Composable
private fun LanguageChips() {
    val context = LocalContext.current
    val current = I18n.lang.value
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Lang.entries.forEach { lang ->
            val on = lang == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (on) AccentOrange else Surface1)
                    .tvFocusBorder(shape = RoundedCornerShape(16.dp))
                    .clickable { I18n.set(context, lang) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    lang.nativeLabel,
                    color = if (on) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

/** Sélecteur de thème : Signature / Cinema Night / Stadium Neon. */
@Composable
private fun ThemeChips() {
    val context = LocalContext.current
    val current = AppTheme.palette.value
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppPalette.entries.forEach { palette ->
            val on = palette == current
            val label = when (palette) {
                AppPalette.SIGNATURE -> "Signature"
                AppPalette.CINEMA_NIGHT -> "Cinema Night"
                AppPalette.STADIUM_NEON -> "Stadium Neon"
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (on) AccentOrange else Surface1)
                    .tvFocusBorder(shape = RoundedCornerShape(16.dp))
                    .clickable { AppTheme.set(context, palette) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (on) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }
    }
}

/** Bouton style "chip" (comme les boutons Langue/Thème) : fond, pas de contour permanent. */
@Composable
private fun PillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Surface1)
            .tvFocusBorder(shape = RoundedCornerShape(18.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AccentOrange)
        } else {
            Text(
                label,
                color = if (enabled) Color.White else TextSoft,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }
    }
}
