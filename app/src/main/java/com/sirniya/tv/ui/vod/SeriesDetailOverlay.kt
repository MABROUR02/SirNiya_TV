package com.sirniya.tv.ui.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sirniya.tv.domain.model.Episode
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * Fiche série plein écran : affiche, résumé, casting, saisons et épisodes.
 * Affichée par-dessus l'écran courant (A la carte, Accueil, Favoris) avant lecture.
 */
@Composable
fun SeriesDetailOverlay(
    series: SeriesItem,
    episodes: List<Episode>,
    loading: Boolean,
    error: String?,
    isFavorite: Boolean,
    onPlayEpisode: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(series.id) {
        runCatching { playFocus.requestFocus() }
    }

    val seasons = remember(episodes) { episodes.map { it.season }.distinct().sorted() }
    var selectedSeason by remember(series.id) { mutableIntStateOf(seasons.firstOrNull() ?: 1) }
    LaunchedEffect(series.id, seasons) {
        if (seasons.isNotEmpty() && selectedSeason !in seasons) selectedSeason = seasons.first()
    }
    val visibleEpisodes = remember(episodes, selectedSeason) {
        episodes.filter { it.season == selectedSeason }
    }
    val firstEpisode = episodes.minWithOrNull(compareBy({ it.season }, { it.number }))

    Box(modifier.fillMaxSize().background(NightBlack)) {
        // Image d'ambiance (backdrop) ou affiche en fond très sombre.
        val backdrop = series.backdropUrl ?: series.posterUrl
        if (backdrop != null) {
            AsyncImage(
                model = backdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(Color(0xF5100D0A), Color(0xE6100D0A), Color(0x99100D0A), Color(0x44100D0A)),
                ),
            ),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xD9100D0A), Color(0x33100D0A), Color(0xF2100D0A)),
                ),
            ),
        )

        // Bouton retour.
        Row(
            Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .tvFocusBorder(shape = RoundedCornerShape(10.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = t("Retour"),
                    tint = Color.White,
                )
                Spacer(Modifier.width(8.dp))
                Text(t("Retour"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(start = 56.dp, end = 56.dp, top = 68.dp, bottom = 18.dp),
        ) {
            Row {
                // Affiche de la série.
                val posterShape = RoundedCornerShape(14.dp)
                Box(
                    Modifier
                        .width(182.dp)
                        .aspectRatio(2f / 3f)
                        .clip(posterShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF3A2C1F), Color(0xFF14110D))))
                        .border(1.dp, Color(0x33FFFFFF), posterShape),
                ) {
                    if (series.posterUrl != null) {
                        AsyncImage(
                            model = series.posterUrl,
                            contentDescription = series.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                series.title.take(2).uppercase(),
                                color = AccentOrange,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(32.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        t("SÉRIE"),
                        color = AccentOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        series.title,
                        color = Color.White,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))

                    val meta = listOfNotNull(
                        series.year,
                        series.genre,
                        series.duration,
                        series.rating?.let { "★ %.1f".format(it) },
                        if (seasons.isNotEmpty()) tf("%d saison(s)", seasons.size) else null,
                        if (episodes.isNotEmpty()) tf("%d épisode(s)", episodes.size) else null,
                    )
                    if (meta.isNotEmpty()) {
                        Text(
                            meta.joinToString("   ·   "),
                            color = Color(0xFFEAE2D8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    if (loading && series.plot.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = AccentOrange,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(t("Chargement du résumé…"), color = TextSoft, fontSize = 14.sp)
                        }
                    } else {
                        Text(
                            series.plot?.takeIf { it.isNotBlank() }
                                ?: t("Résumé indisponible pour cette série."),
                            color = Color(0xFFF2EBE2),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 820.dp),
                        )
                    }

                    if (!series.cast.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "${t("Distribution")} : ${series.cast}",
                            color = TextSoft,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 820.dp),
                        )
                    }
                    if (!series.director.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${t("Réalisation")} : ${series.director}",
                            color = TextSoft,
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { firstEpisode?.let(onPlayEpisode) },
                            enabled = firstEpisode != null,
                            modifier = Modifier
                                .focusRequester(playFocus)
                                .tvFocusBorder(shape = RoundedCornerShape(24.dp)),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
                            Spacer(Modifier.width(6.dp))
                            Text(t("Regarder"), fontWeight = FontWeight.Bold, color = Color.Black)
                            if (firstEpisode != null) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "S%02d E%02d".format(firstEpisode.season, firstEpisode.number),
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xCC000000),
                                    fontSize = 12.sp,
                                )
                            }
                        }

                        Row(
                            Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Surface1)
                                .tvFocusBorder(shape = RoundedCornerShape(24.dp))
                                .clickable(onClick = onToggleFavorite)
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) LiveRed else Color.White,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isFavorite) t("Retirer des favoris") else t("Ajouter aux favoris"),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            when {
                loading -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = AccentOrange,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(t("Chargement des épisodes…"), color = TextSoft, fontSize = 14.sp)
                    }
                }

                episodes.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                    Text(
                        error?.let { tf("Erreur : %s", it) } ?: t("Aucun épisode disponible."),
                        color = TextSoft,
                        fontSize = 14.sp,
                    )
                }

                else -> {
                    if (seasons.size > 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 2.dp),
                        ) {
                            items(seasons, key = { "season-$it" }) { season ->
                                val active = season == selectedSeason
                                Text(
                                    tf("Saison %d", season),
                                    color = if (active) Color.Black else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (active) AccentOrange else Surface1)
                                        .tvFocusBorder(shape = RoundedCornerShape(18.dp))
                                        .clickable { selectedSeason = season }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    LazyColumn(
                        Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 10.dp),
                    ) {
                        items(visibleEpisodes, key = { "ep-" + it.id + "-" + it.season + "-" + it.number }) { ep ->
                            EpisodeRow(episode = ep, onClick = { onPlayEpisode(ep) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: Episode,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Surface1.copy(alpha = 0.55f))
            .tvFocusBorder(shape = shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(104.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3A2C1F), Color(0xFF171310)))),
            contentAlignment = Alignment.Center,
        ) {
            if (episode.imageUrl != null) {
                AsyncImage(
                    model = episode.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    "S%02d E%02d".format(episode.season, episode.number),
                    color = AccentOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "S%02d E%02d".format(episode.season, episode.number),
                    color = AccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    episode.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!episode.plot.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    episode.plot,
                    color = TextSoft,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(horizontalAlignment = Alignment.End) {
            episode.duration?.let {
                Text(it, color = Color(0xFFEAE2D8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            episode.airDate?.let {
                Text(it, color = TextSoft, fontSize = 11.sp)
            }
            episode.rating?.let {
                Text("★ %.1f".format(it), color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.width(14.dp))
        Icon(
            Icons.Filled.PlayArrow,
            contentDescription = t("Regarder"),
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}
