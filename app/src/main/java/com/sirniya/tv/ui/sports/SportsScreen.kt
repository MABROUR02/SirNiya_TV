package com.sirniya.tv.ui.sports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.SportEvent
import com.sirniya.tv.ui.components.MatchPosterCard
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.FocusOrange
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

private const val COLUMNS = 2
private const val ROWS = 2
private const val PAGE_SIZE = COLUMNS * ROWS

/** « Live Sport » : panneau gauche + grille droite des matchs en direct/temps réel. */
@Composable
fun SportsScreen(
    events: List<SportEvent>,
    onPlayChannel: (Channel, List<Channel>) -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    var page by rememberSaveable { mutableStateOf(0) }
    var filter by rememberSaveable { mutableStateOf("live") }

    val filtered = when (filter) {
        "live" -> events
        else -> events
    }
    val pageCount = ((filtered.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)
    LaunchedEffect(pageCount) { if (page > pageCount - 1) page = pageCount - 1 }
    LaunchedEffect(filtered.isNotEmpty(), filter) {
        if (filtered.isNotEmpty()) requestTvFocus(firstFocus)
    }

    val pageItems = filtered.drop(page * PAGE_SIZE).take(PAGE_SIZE)

    Row(Modifier.fillMaxSize()) {
        // Panneau gauche
        Column(
            Modifier
                .width(238.dp)
                .fillMaxHeight()
                .background(Surface1.copy(alpha = 0.30f))
                .padding(vertical = 14.dp),
        ) {
            Text(
                t("Deporte en directo"),
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            FilterRow(
                name = t("En direct"),
                count = events.size,
                selected = filter == "live",
                onClick = { filter = "live"; page = 0 },
            )
            FilterRow(
                name = t("Tous les matchs"),
                count = events.size,
                selected = filter == "all",
                onClick = { filter = "all"; page = 0 },
            )
        }

        Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF2A241E)))

        // Grille droite
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(t("Deporte en directo"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (filtered.isEmpty()) t("Aucun match détecté dans les chaînes.")
                        else tf("%d match(s) en direct · temps réel", filtered.size),
                        color = TextSoft,
                        fontSize = 12.sp,
                    )
                }
                if (pageCount > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PagerArrow("<", enabled = page > 0) { page-- }
                        Spacer(Modifier.width(8.dp))
                        Text("${page + 1} / $pageCount", color = TextSoft, fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        PagerArrow(">", enabled = page < pageCount - 1) { page++ }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                    Text(
                        t("Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »."),
                        color = TextSoft,
                        fontSize = 14.sp,
                    )
                }
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
                ) {
                    repeat(ROWS) { row ->
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            repeat(COLUMNS) { col ->
                                val index = row * COLUMNS + col
                                val event = pageItems.getOrNull(index)
                                Box(Modifier.weight(1f).fillMaxHeight().padding(6.dp)) {
                                    if (event != null) {
                                        MatchPosterCard(
                                            event = event,
                                            onPlay = { event.channels.firstOrNull()?.let { onPlayChannel(it, event.channels) } },
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .then(if (index == 0) Modifier.focusRequester(firstFocus) else Modifier),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    Row(
        Modifier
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

@Composable
private fun PagerArrow(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(32.dp)
            .width(32.dp)
            .then(
                if (enabled) Modifier
                    .tvFocusBorder(shape = RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (enabled) Color.White else TextSoft.copy(alpha = 0.35f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
