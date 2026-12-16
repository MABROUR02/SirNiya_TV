package com.sirniya.tv.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.R
import com.sirniya.tv.data.WatchEntry
import com.sirniya.tv.domain.model.Category
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.MatchHero
import com.sirniya.tv.ui.components.TileCard
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * « Inicio » : affiche du match en cours, liste des bouquets,
 * puis étagères « En directo », « Películas » et « Series ».
 */
@Composable
fun InicioScreen(
    state: CatalogUiState,
    resumeItems: List<WatchEntry> = emptyList(),
    onResume: (WatchEntry) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onPlayChannel: (Channel, List<Channel>) -> Unit,
    onOpenMovie: (VodItem) -> Unit,
    onOpenSeries: (SeriesItem) -> Unit,
    onOpenTv: () -> Unit,
    onOpenVod: () -> Unit,
    onOpenSports: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        if (state.loading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = AccentOrange)
            }
            return@Column
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") { HomeHeader(serverName = state.server?.name, demo = state.demo) }

            item(key = "hero") {
                val hero = state.hero
                if (hero != null) {
                    MatchHero(hero = hero, onPlay = { hero.channel?.let { onPlayChannel(it, state.channels) } })
                } else {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp), Alignment.Center) {
                        Text(t("Aucun programme en direct pour le moment."), color = TextSoft)
                    }
                }
            }

            if (resumeItems.isNotEmpty()) {
                item(key = "resume-title") {
                    SectionHeader(
                        title = t("Continuer à regarder"),
                        actionLabel = t("Effacer"),
                        onAction = onClearHistory,
                    )
                }
                item(key = "resume-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(resumeItems.take(12), key = { "r-" + it.key }) { entry ->
                            TileCard(
                                title = entry.title,
                                subtitle = entry.remainingMinutes?.let { tf("reste %d min", it) }
                                    ?: t("Reprendre"),
                                imageUrl = entry.imageUrl,
                                progress = entry.progress,
                                modifier = Modifier.width(250.dp),
                                onClick = { onResume(entry) },
                            )
                        }
                    }
                }
            }

            item(key = "bouquets") {
                BouquetStrip(
                    categories = state.categories,
                    channels = state.channels,
                    onOpenTv = onOpenTv,
                    onOpenSports = onOpenSports,
                )
            }
            if (state.channels.isNotEmpty()) {
                item(key = "live-title") {
                    SectionHeader(
                        title = t("En directo ahora"),
                        actionLabel = t("Tout voir"),
                        onAction = onOpenTv,
                    )
                }
                item(key = "live-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.channels.take(30), key = { it.id }) { ch ->
                            TileCard(
                                title = ch.name,
                                imageUrl = ch.logoUrl,
                                isLive = true,
                                modifier = Modifier.width(170.dp),
                                onClick = { onPlayChannel(ch, state.channels.take(30)) },
                            )
                        }
                    }
                }
            }

            if (state.movies.isNotEmpty()) {
                item(key = "movies-title") {
                    SectionHeader(
                        title = t("Películas"),
                        actionLabel = t("A la carte"),
                        onAction = onOpenVod,
                    )
                }
                item(key = "movies-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.movies.take(30), key = { "m-" + it.id }) { movie ->
                            TileCard(
                                title = movie.title,
                                subtitle = movie.year,
                                imageUrl = movie.posterUrl,
                                aspectRatio = 2f / 3f,
                                modifier = Modifier.width(118.dp),
                                onClick = { onOpenMovie(movie) },
                            )
                        }
                    }
                }
            }

            if (state.series.isNotEmpty()) {
                item(key = "series-title") {
                    SectionHeader(
                        title = t("Series"),
                        actionLabel = t("A la carte"),
                        onAction = onOpenVod,
                    )
                }
                item(key = "series-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.series.take(30), key = { "s-" + it.id }) { serie ->
                            TileCard(
                                title = serie.title,
                                subtitle = serie.year,
                                imageUrl = serie.posterUrl,
                                aspectRatio = 2f / 3f,
                                modifier = Modifier.width(118.dp),
                                onClick = { onOpenSeries(serie) },
                            )
                        }
                    }
                }
            }

            state.message?.let { msg ->
                item(key = "message") {
                    Text(
                        msg,
                        color = TextSoft,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(serverName: String?, demo: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Signature discrète en haut à droite, plus petite sur téléphone.
        val signatureHeight = if (maxWidth < 600.dp) 20.dp else 26.dp

        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t("Inicio"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    serverName ?: t("Mode démonstration"),
                    color = TextSoft,
                    fontSize = 12.sp,
                )
            }
            if (demo) {
                Text(
                    t("DÉMO"),
                    color = AccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Surface1)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Image(
                bitmap = ImageBitmap.imageResource(R.drawable.signature_menu),
                contentDescription = "Signature Said M.S",
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None,
                modifier = Modifier.height(signatureHeight),
            )
        }
    }
}

/** Liste des bouquets (catégories de chaînes) : répond à « pas de liste des bouquets ». */
@Composable
private fun BouquetStrip(
    categories: List<Category>,
    channels: List<Channel>,
    onOpenTv: () -> Unit,
    onOpenSports: () -> Unit,
) {
    Column {
        SectionHeader(
            title = t("Bouquets"),
            actionLabel = t("Televisión"),
            onAction = onOpenTv,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "bouquet-sports") {
                BouquetChip(
                    name = t("Deporte en directo"),
                    count = channels.count { it.name.contains(" vs ", ignoreCase = true) },
                    onClick = onOpenSports,
                )
            }
            items(categories, key = { "cat-" + it.id }) { cat ->
                BouquetChip(
                    name = cat.name,
                    count = channels.count { it.categoryId == cat.id },
                    onClick = onOpenTv,
                )
            }
        }
    }
}

@Composable
private fun BouquetChip(name: String, count: Int, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Surface1)
            .tvFocusBorder(shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, color = Color.White, fontSize = 13.sp, maxLines = 1)
        if (count > 0) {
            Spacer(Modifier.width(8.dp))
            Text(count.toString(), color = AccentOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String?, onAction: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, modifier = Modifier.tvFocusBorder()) {
                Text(actionLabel, color = AccentOrange, fontSize = 13.sp)
            }
        }
    }
}
