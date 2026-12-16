package com.sirniya.tv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sirniya.tv.domain.model.HeroContent
import com.sirniya.tv.domain.model.SportEvent
import com.sirniya.tv.domain.model.splitMatchName
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Terrain de football stylisé, utilisé comme affiche de match. */
@Composable
fun PitchBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF0E4636), Color(0xFF061A15))))
        val line = Color.White.copy(alpha = 0.14f)
        val stroke = 2.dp.toPx()
        drawLine(line, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), stroke)
        drawCircle(line, radius = size.minDimension * 0.17f, center = center, style = Stroke(stroke))
        drawCircle(line, radius = size.minDimension * 0.035f, center = center, style = Stroke(stroke))
        drawRect(
            color = line,
            topLeft = Offset(0f, size.height * 0.27f),
            size = Size(size.width * 0.13f, size.height * 0.46f),
            style = Stroke(stroke),
        )
        drawRect(
            color = line,
            topLeft = Offset(size.width * 0.87f, size.height * 0.27f),
            size = Size(size.width * 0.13f, size.height * 0.46f),
            style = Stroke(stroke),
        )
    }
}

/** Bandeau principal : affiche du match / programme en cours. */
@Composable
fun MatchHero(hero: HeroContent, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    val teams = splitMatchName(hero.title)
    val home = teams.first
    val away = teams.second
    val isMatch = home != null && away != null

    BoxWithConstraints(modifier.fillMaxWidth().height(300.dp)) {
        val wide = maxWidth > 700.dp
        if (isMatch) {
            PitchBackground(Modifier.fillMaxSize())
        } else {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF33261A), Color(0xFF14110D)))
                )
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(NightBlack, NightBlack.copy(alpha = 0.90f), NightBlack.copy(alpha = 0.25f), Color.Transparent)
                )
            )
        )

        if (hero.imageUrl != null) {
            AsyncImage(
                model = hero.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Surface1),
            )
        }

        if (home != null && away != null && wide) {
            Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamCrest(home, 86.dp, 24.sp)
                Text(
                    "VS",
                    color = TextSoft,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                TeamCrest(away, 86.dp, 24.sp)
            }
        }

        Column(
            Modifier.align(Alignment.CenterStart).padding(start = 32.dp).widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(t("● EN DIRECT"), color = LiveRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                hero.title,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 34.sp,
                maxLines = 2,
            )
            hero.subtitle?.let { Text(it, color = TextSoft, fontSize = 15.sp) }
            hero.epg?.let {
                Text("${formatTime(it.startMillis)} – ${formatTime(it.endMillis)}", color = TextSoft, fontSize = 13.sp)
            }
            Spacer(Modifier.height(2.dp))
            Button(onClick = onPlay, modifier = Modifier.tvFocusBorder()) { Text(t("▶  Regarder")) }
        }
    }
}

/** Carte compacte représentant un match (écran Deporte en directo). */
@Composable
fun MatchPosterCard(event: SportEvent, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Surface1)
            .tvFocusBorder(shape = RoundedCornerShape(14.dp))
            .clickable(onClick = onPlay),
    ) {
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            PitchBackground(Modifier.fillMaxSize())
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))
                )
            )
            Text(
                t("● EN DIRECT"),
                color = LiveRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(10.dp),
            )
            Row(
                Modifier.align(Alignment.Center).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamCrestSmall(event.home)
                Text(
                    "VS",
                    color = TextSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
                event.away?.let { TeamCrestSmall(it) }
            }
        }
        Column(Modifier.padding(12.dp)) {
            event.league?.let {
                Text(it, color = AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                if (event.away != null) "${event.home} vs ${event.away}" else event.home,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TeamCrest(name: String, crestSize: Dp, font: TextUnit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 130.dp),
    ) {
        Box(
            Modifier
                .size(crestSize)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(AccentOrange, Color(0xFF3A2600)))),
            contentAlignment = Alignment.Center,
        ) {
            Text(teamInitials(name), color = Color.Black, fontSize = font, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            name,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TeamCrestSmall(name: String) {
    Box(
        Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(AccentOrange, Color(0xFF3A2600)))),
        contentAlignment = Alignment.Center,
    ) {
        Text(teamInitials(name), color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

fun teamInitials(name: String): String =
    name.split(' ', '-', '.')
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

private fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
