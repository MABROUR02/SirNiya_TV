package com.sirniya.tv.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Tv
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.BuildConfig
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

private data class AboutFeature(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
)

private data class AboutPillar(
    val title: String,
    val subtitle: String,
)

/**
 * « À propos » : résumé de SirNiya_TV, fonctionnalités et compatibilités.
 * Plein écran par-dessus Réglages (même traitement que les fiches film/série).
 */
@Composable
fun AboutOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { backFocus.requestFocus() }
    }

    // Touche Retour de la télécommande : ferme l'écran À propos.
    BackHandler(enabled = true) { onClose() }

    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0806), Color(0xFF120E0A), Color(0xFF0E0B08)),
                ),
            ),
    ) {
        // Halos colorés discrets.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(560.dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x33FF7A00), Color.Transparent)),
                ),
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .size(520.dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x22FF7A00), Color.Transparent)),
                ),
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val compact = maxWidth < 720.dp
            val side = if (compact) 20.dp else 56.dp

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = side, end = side, top = 62.dp, bottom = 24.dp),
            ) {
                // En-tête.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(if (compact) 64.dp else 88.dp)
                            .clip(RoundedCornerShape(if (compact) 16.dp else 21.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFFB347), Color(0xFFFF8A00), Color(0xFFD96B00)),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "CZ",
                            color = Color(0xFF1A1206),
                            fontSize = if (compact) 24.sp else 32.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp,
                        )
                    }

                    Spacer(Modifier.width(if (compact) 16.dp else 24.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            "SirNiya_TV",
                            color = Color.White,
                            fontSize = if (compact) 32.sp else 50.sp,
                            lineHeight = if (compact) 36.sp else 52.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            t("Tout votre contenu IPTV, sur un seul écran."),
                            color = AccentOrange,
                            fontSize = if (compact) 12.sp else 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(AccentOrange.copy(alpha = 0.14f))
                                .border(1.dp, AccentOrange.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        ) {
                            Text(
                                "v${BuildConfig.VERSION_NAME}",
                                color = AccentOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                // Résumé.
                Spacer(Modifier.height(22.dp))
                Text(
                    t(
                        "SirNiya_TV est un lecteur IPTV complet pour Android : regardez vos chaînes en direct, " +
                            "vos films et vos séries depuis un serveur Xtream, un portail Stalker ou une liste M3U. " +
                            "Retrouvez le sport en direct, le guide des programmes, vos favoris et les fiches " +
                            "détaillées avant lecture, avec une interface pensée pour la télécommande et disponible " +
                            "en français, anglais, espagnol, allemand et arabe.",
                    ),
                    color = Color(0xFFF2EBE2),
                    fontSize = if (compact) 14.sp else 16.sp,
                    lineHeight = if (compact) 22.sp else 26.sp,
                )

                // Fonctionnalités.
                Spacer(Modifier.height(22.dp))
                Text(
                    t("FONCTIONNALITÉS"),
                    color = AccentOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.4.sp,
                )
                Spacer(Modifier.height(10.dp))

                val features = listOf(
                    AboutFeature(
                        Icons.Outlined.Tv,
                        t("Chaînes en direct"),
                        t("Vos bouquets et chaînes en direct"),
                    ),
                    AboutFeature(
                        Icons.Outlined.Movie,
                        t("Films & Séries"),
                        t("Affiches, résumés, casting et épisodes"),
                    ),
                    AboutFeature(
                        Icons.Outlined.SportsSoccer,
                        t("Sport en direct"),
                        t("Les matchs repérés dans vos chaînes"),
                    ),
                    AboutFeature(
                        Icons.Filled.Favorite,
                        t("Favoris"),
                        t("Vos contenus préférés en un geste"),
                    ),
                    AboutFeature(
                        Icons.Outlined.Schedule,
                        t("Programme TV"),
                        t("Le guide des programmes (EPG)"),
                    ),
                    AboutFeature(
                        Icons.Outlined.Layers,
                        t("Toutes vos sources"),
                        "Xtream · Stalker · M3U · Android TV",
                    ),
                )

                val columns = if (compact) 1 else 3
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    features.chunked(columns).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowItems.forEach { feature ->
                                FeatureCard(feature, Modifier.weight(1f))
                            }
                            repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                // Points forts.
                Spacer(Modifier.height(14.dp))
                val pillars = listOf(
                    AboutPillar(t("Simple"), t("Ajoutez votre serveur, choisissez et regardez.")),
                    AboutPillar(t("Rapide"), t("Catalogue chargé par catégorie, sans ralentir.")),
                    AboutPillar(t("Prêt pour la TV"), t("Télécommande, focus coloré et Android TV.")),
                )
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pillars.forEach { Pillar(it, Modifier.fillMaxWidth()) }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pillars.forEach { Pillar(it, Modifier.weight(1f)) }
                    }
                }

                // Pied de page.
                Spacer(Modifier.height(20.dp))
                val footer = t("Conçu pour Android TV, tablette et téléphone · Mises à jour intégrées")
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(footer, color = TextSoft, fontSize = 11.5.sp)
                        LanguageBadges()
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(footer, color = TextSoft, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        LanguageBadges()
                    }
                }

                Spacer(Modifier.height(10.dp))
            }
        }

        // Retour : placé APRÈS le contenu défilant pour recevoir les clics
        // (sinon la colonne scrollable le recouvre et absorbe le clic).
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 28.dp, top = 16.dp)
                .clip(RoundedCornerShape(10.dp))
                .focusRequester(backFocus)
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
}

@Composable
private fun FeatureCard(
    feature: AboutFeature,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .clip(shape)
            .background(Surface1.copy(alpha = 0.72f))
            .border(1.dp, Color(0xFF2A241E), shape)
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AccentOrange.copy(alpha = 0.14f))
                .border(1.dp, AccentOrange.copy(alpha = 0.34f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                feature.icon,
                contentDescription = null,
                tint = AccentOrange,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(13.dp))
        Column {
            Text(
                feature.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                feature.subtitle,
                color = TextSoft,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Pillar(
    pillar: AboutPillar,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x9E14110D))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(42.dp)
                .background(AccentOrange, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(pillar.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(3.dp))
            Text(pillar.subtitle, color = TextSoft, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageBadges() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        listOf("Français", "English", "Español", "Deutsch", "العربية").forEach { label ->
            Text(
                label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .background(Surface1)
                    .border(1.dp, Color(0xFF2A241E), RoundedCornerShape(15.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}
