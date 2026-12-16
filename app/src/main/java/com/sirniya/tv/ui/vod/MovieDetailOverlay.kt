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
import androidx.compose.runtime.remember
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
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * Fiche film plein écran : affiche, métadonnées et résumé avant lecture.
 * Affichée par-dessus l'écran courant (VOD, Accueil, Favoris).
 */
@Composable
fun MovieDetailOverlay(
    movie: VodItem,
    loading: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(movie.id) {
        runCatching { playFocus.requestFocus() }
    }

    Box(modifier.fillMaxSize().background(NightBlack)) {
        // Image d'ambiance (backdrop) ou affiche en fond très sombre.
        val backdrop = movie.backdropUrl ?: movie.posterUrl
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
                    listOf(Color(0xE6100D0A), Color(0x33100D0A), Color(0xD9100D0A)),
                ),
            ),
        )

        // Bouton retour.
        Row(
            Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 22.dp),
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

        Row(
            Modifier
                .fillMaxSize()
                .padding(start = 56.dp, end = 56.dp, top = 74.dp, bottom = 42.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Affiche du film.
            val posterShape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .width(250.dp)
                    .aspectRatio(2f / 3f)
                    .clip(posterShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF3A2C1F), Color(0xFF14110D))))
                    .border(1.dp, Color(0x33FFFFFF), posterShape),
            ) {
                if (movie.posterUrl != null) {
                    AsyncImage(
                        model = movie.posterUrl,
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            movie.title.take(2).uppercase(),
                            color = AccentOrange,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }

            Spacer(Modifier.width(38.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    t("FILM"),
                    color = AccentOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    movie.title,
                    color = Color.White,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))

                val meta = listOfNotNull(
                    movie.year,
                    movie.duration,
                    movie.genre,
                    movie.rating?.let { "★ %.1f".format(it) },
                )
                if (meta.isNotEmpty()) {
                    Text(
                        meta.joinToString("   ·   "),
                        color = Color(0xFFEAE2D8),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(18.dp))

                if (loading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = AccentOrange,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(t("Chargement du résumé…"), color = TextSoft, fontSize = 14.sp)
                    }
                } else {
                    Text(
                        movie.plot?.takeIf { it.isNotBlank() } ?: t("Résumé indisponible pour ce film."),
                        color = Color(0xFFF2EBE2),
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        maxLines = 7,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 780.dp),
                    )
                }

                if (!movie.cast.isNullOrBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "${t("Distribution")} : ${movie.cast}",
                        color = TextSoft,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 780.dp),
                    )
                }
                if (!movie.director.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${t("Réalisation")} : ${movie.director}",
                        color = TextSoft,
                        fontSize = 13.sp,
                    )
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .focusRequester(playFocus)
                            .tvFocusBorder(shape = RoundedCornerShape(24.dp)),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text(t("Regarder"), fontWeight = FontWeight.Bold, color = Color.Black)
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
    }
}
