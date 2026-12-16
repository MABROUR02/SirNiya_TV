package com.sirniya.tv.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.domain.model.favoriteKey
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.TileCard
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.TextSoft

/** « Favoris » : chaînes, films et séries mis en favori, avec retrait par le cœur. */
@Composable
fun FavoritesScreen(
    state: CatalogUiState,
    onPlayChannel: (Channel, List<Channel>) -> Unit,
    onPlayMovie: (VodItem) -> Unit,
    onOpenSeries: (SeriesItem) -> Unit,
    onOpenVod: () -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val channels = state.channels.filter { it.favoriteKey() in state.favorites }
    val movies = state.movies.filter { it.favoriteKey() in state.favorites }
    val series = state.series.filter { it.favoriteKey() in state.favorites }
    val total = channels.size + movies.size + series.size

    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(total, channels.size, movies.size, series.size) {
        if (total > 0) requestTvFocus(firstFocus)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 10.dp)) {
            Text(t("Favoris"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(tf("%d élément(s) enregistré(s)", total), color = TextSoft, fontSize = 12.sp)
        }

        if (total == 0) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text(
                    t("Aucun favori pour l'instant.\nAppuyez sur ★ dans Televisión ou A la carte."),
                    color = TextSoft,
                    fontSize = 14.sp,
                )
            }
            return@Column
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (channels.isNotEmpty()) {
                item(key = "fav-live-title") { FavTitle(t("Chaînes en direct")) }
                item(key = "fav-live-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(channels, key = { _, ch -> "fc-" + ch.id }) { index, ch ->
                            Box {
                                TileCard(
                                    title = ch.name,
                                    imageUrl = ch.logoUrl,
                                    isLive = true,
                                    modifier = Modifier
                                        .width(170.dp)
                                        .then(if (index == 0) Modifier.focusRequester(firstFocus) else Modifier),
                                    onClick = { onPlayChannel(ch, channels) },
                                )
                                RemoveFavoriteButton(onClick = { onToggleFavorite(ch.favoriteKey()) })
                            }
                        }
                    }
                }
            }

            if (movies.isNotEmpty()) {
                item(key = "fav-movie-title") { FavTitle(t("Películas")) }
                item(key = "fav-movie-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(movies, key = { _, movie -> "fm-" + movie.id }) { index, movie ->
                            Box {
                                TileCard(
                                    title = movie.title,
                                    subtitle = movie.year,
                                    imageUrl = movie.posterUrl,
                                    aspectRatio = 2f / 3f,
                                    modifier = Modifier
                                        .width(118.dp)
                                        .then(
                                            if (index == 0 && channels.isEmpty() && movies.isNotEmpty()) {
                                                Modifier.focusRequester(firstFocus)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    onClick = { onPlayMovie(movie) },
                                )
                                RemoveFavoriteButton(onClick = { onToggleFavorite(movie.favoriteKey()) })
                            }
                        }
                    }
                }
            }

            if (series.isNotEmpty()) {
                item(key = "fav-series-title") { FavTitle(t("Series")) }
                item(key = "fav-series-row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(series, key = { _, serie -> "fs-" + serie.id }) { index, serie ->
                            Box {
                                TileCard(
                                    title = serie.title,
                                    subtitle = serie.year,
                                    imageUrl = serie.posterUrl,
                                    aspectRatio = 2f / 3f,
                                    modifier = Modifier
                                        .width(118.dp)
                                        .then(
                                            if (index == 0 && channels.isEmpty() && movies.isEmpty()) {
                                                Modifier.focusRequester(firstFocus)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    onClick = { onOpenSeries(serie) },
                                )
                                RemoveFavoriteButton(onClick = { onToggleFavorite(serie.favoriteKey()) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavTitle(title: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun RemoveFavoriteButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.padding(2.dp).tvFocusBorder(shape = RoundedCornerShape(50)),
    ) {
        Icon(Icons.Default.Favorite, contentDescription = t("Retirer des favoris"), tint = LiveRed)
    }
}
