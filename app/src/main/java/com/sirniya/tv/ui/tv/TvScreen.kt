package com.sirniya.tv.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.domain.model.Category
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.favoriteKey
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.TileCard
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.FocusOrange
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * « Televisión » : liste des bouquets à gauche, chaînes du bouquet à droite.
 */
@Composable
fun TvScreen(
    state: CatalogUiState,
    resumeTick: Int = 0,
    onPlayChannel: (Channel, List<Channel>) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    var selectedCat by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = state.categories
    val visible = state.channels.filter { selectedCat == null || it.categoryId == selectedCat }
    val activeName = categories.firstOrNull { it.id == selectedCat }?.name ?: t("Toutes les chaînes")

    // Navigation télécommande : on arrive du rail sur la colonne « Paquetes »,
    // OK ouvre le bouquet et place le focus sur la première chaîne.
    val bouquetFocusByKey = remember { mutableMapOf<String, FocusRequester>() }
    val channelFocus = remember { FocusRequester() }
    var focusChannelTick by remember { mutableIntStateOf(0) }
    var tvHasFocus by remember { mutableStateOf(false) }

    // Au retour dans l'app (ex. RETOUR depuis le lecteur), on remet le focus sur
    // le bouquet sélectionné pour retrouver immédiatement la colonne « Paquetes ».
    // Compose peut replacer le focus sur le rail juste après notre demande : on
    // réaffirme donc le focus tant qu'il n'est pas revenu dans l'écran TV.
    LaunchedEffect(resumeTick) {
        val key = selectedCat ?: "all"
        val requester = bouquetFocusByKey.getOrPut(key) { FocusRequester() }
        requestTvFocus(requester)
        if (resumeTick == 0) return@LaunchedEffect
        repeat(40) {
            withFrameNanos { }
            if (tvHasFocus) return@LaunchedEffect
            runCatching { requester.requestFocus() }
        }
    }
    LaunchedEffect(focusChannelTick) {
        if (focusChannelTick > 0 && visible.isNotEmpty()) requestTvFocus(channelFocus)
    }

    Row(
        Modifier
            .fillMaxSize()
            .onFocusChanged { tvHasFocus = it.hasFocus },
    ) {
        Column(
            Modifier
                .width(238.dp)
                .fillMaxHeight()
                .background(Surface1.copy(alpha = 0.30f))
                .padding(vertical = 14.dp),
        ) {
            Text(
                t("Bouquets"),
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            LazyColumn(Modifier.fillMaxHeight()) {
                item(key = "all") {
                    BouquetRow(
                        name = t("Toutes les chaînes"),
                        count = state.channels.size,
                        selected = selectedCat == null,
                        modifier = Modifier.focusRequester(bouquetFocusByKey.getOrPut("all") { FocusRequester() }),
                        onClick = {
                            selectedCat = null
                            focusChannelTick++
                        },
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    BouquetRow(
                        name = cat.name,
                        count = state.channels.count { it.categoryId == cat.id },
                        selected = selectedCat == cat.id,
                        modifier = Modifier.focusRequester(bouquetFocusByKey.getOrPut(cat.id) { FocusRequester() }),
                        onClick = {
                            selectedCat = cat.id
                            focusChannelTick++
                        },
                    )
                }
            }
        }

        Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF2A241E)))

        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(activeName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(tf("%d chaîne(s)", visible.size), color = TextSoft, fontSize = 12.sp)
                }
            }

            if (visible.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                    Text(t("Aucune chaîne dans ce bouquet."), color = TextSoft)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(180.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(visible, key = { _, ch -> ch.id }) { index, ch ->
                        Column {
                            TileCard(
                                title = ch.name,
                                imageUrl = ch.logoUrl,
                                isLive = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (index == 0) Modifier.focusRequester(channelFocus) else Modifier),
                                onClick = { onPlayChannel(ch, visible) },
                            )
                            Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                ch.number?.let {
                                    Text(
                                        "n° $it",
                                        color = TextSoft,
                                        fontSize = 10.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                } ?: Spacer(Modifier.weight(1f))
                                Text(
                                    "★",
                                    color = AccentOrange,
                                    fontSize = 16.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .tvFocusBorder(shape = RoundedCornerShape(6.dp))
                                        // L'étoile reste tactile mais ne capte plus le D-pad :
                                        // la navigation télécommande passe de tuile en tuile.
                                        .focusProperties { canFocus = false }
                                        .clickable { onToggleFavorite(ch.favoriteKey()) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BouquetRow(
    name: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // La surbrillance suit le focus de la télécommande : elle se déplace à chaque
    // appui sur les flèches et indique donc où se trouve la flèche (rose), tandis
    // que le bouquet affiché à droite garde un léger repère bleu.
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .clip(shape)
            .background(
                when {
                    focused -> FocusOrange.copy(alpha = 0.32f)
                    selected -> AccentOrange.copy(alpha = 0.10f)
                    else -> Color.Transparent
                },
            )
            .border(if (focused) 2.dp else 0.dp, FocusOrange, shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            name,
            color = when {
                focused -> FocusOrange
                selected -> AccentOrange
                else -> Color.White
            },
            fontSize = 13.sp,
            fontWeight = if (focused || selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(count.toString(), color = if (focused) FocusOrange else TextSoft, fontSize = 11.sp)
    }
}
