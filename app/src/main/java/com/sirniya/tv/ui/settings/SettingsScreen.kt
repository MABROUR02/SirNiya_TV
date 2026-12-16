package com.sirniya.tv.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.BuildConfig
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
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import kotlinx.coroutines.launch

/** « Ajustes » : serveur actif, rafraîchissement et informations de l'application. */
@Composable
fun SettingsScreen(
    state: CatalogUiState,
    onOpenServers: () -> Unit,
    onRefresh: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenAbout: () -> Unit,
    onRequestExit: () -> Unit,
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

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 28.dp),
    ) {
        Text(t("Ajustes"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(t("Serveur, catalogue et application"), color = TextSoft, fontSize = 12.sp)

        Spacer(Modifier.height(18.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1.copy(alpha = 0.55f))
                .padding(18.dp),
        ) {
            Text(t("Serveur actif"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                state.server?.name ?: t("Aucun serveur — mode démonstration"),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            state.server?.let {
                Text(it.type.name, color = TextSoft, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenServers,
                    modifier = Modifier.focusRequester(firstFocus).tvFocusBorder(),
                ) { Text(t("Gérer les serveurs")) }
                OutlinedButton(onClick = onRefresh, modifier = Modifier.tvFocusBorder()) { Text(t("Actualiser")) }
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1.copy(alpha = 0.55f))
                .padding(18.dp),
        ) {
            Text(t("Catalogue"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            StatRow(t("Bouquets"), state.categories.size)
            StatRow(t("Chaînes"), state.channels.size)
            StatRow(t("Películas"), state.movies.size)
            StatRow(t("Series"), state.series.size)
            StatRow(t("Événements sportifs"), state.sports.size)
        }

        Spacer(Modifier.height(16.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1.copy(alpha = 0.55f))
                .padding(18.dp),
        ) {
            Text(t("Langue"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LanguageChips()
        }

        Spacer(Modifier.height(16.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1.copy(alpha = 0.55f))
                .padding(18.dp),
        ) {
            Text(t("Application"), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("SirNiya_TV ${BuildConfig.VERSION_NAME}", color = Color.White, fontSize = 15.sp)
            Text(t("Lecteur IPTV · Xtream, Stalker, M3U"), color = TextSoft, fontSize = 12.sp)
            if (state.demo) {
                Spacer(Modifier.height(8.dp))
                Text(
                    t("Mode démonstration : ajoutez un serveur dans Ajustes pour afficher vos chaînes."),
                    color = TextSoft,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onCheckUpdate,
                modifier = Modifier.fillMaxWidth().tvFocusBorder(),
            ) {
                Text(t("Mettre à jour l'application"))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    if (listBusy) return@OutlinedButton
                    listBusy = true
                    listStatus = null
                    scope.launch {
                        val container = (context.applicationContext as SirNiyaApp).container
                        container.serverList.update().fold(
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
                enabled = !listBusy,
                modifier = Modifier.fillMaxWidth().tvFocusBorder(),
            ) {
                if (listBusy) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(t("Mettre à jour liste Serveur"))
                }
            }
            listStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (listOk) Color(0xFF7FD67F) else Color(0xFFFF6B6B), fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenAbout,
                modifier = Modifier.fillMaxWidth().tvFocusBorder(),
            ) {
                Text(t("À propos de SirNiya_TV"))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRequestExit,
                modifier = Modifier.fillMaxWidth().tvFocusBorder(),
            ) {
                Text(t("Quitter l'application"), color = Color(0xFFFF2B2B))
            }
        }

        state.message?.let {
            Spacer(Modifier.height(14.dp))
            Text(it, color = TextSoft, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StatRow(label: String, value: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, color = TextSoft, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value.toString(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Sélecteur de langue : chaque libellé est affiché dans sa propre langue. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageChips() {
    val context = LocalContext.current
    val current = I18n.lang.value
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Lang.entries.forEach { lang ->
            val on = lang == current
            Text(
                lang.nativeLabel,
                color = if (on) Color.Black else Color.White,
                fontSize = 13.sp,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (on) AccentOrange else Surface1)
                    .tvFocusBorder(shape = RoundedCornerShape(18.dp))
                    .clickable { I18n.set(context, lang) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
            )
        }
    }
}
