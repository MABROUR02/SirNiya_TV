package com.sirniya.tv.ui.upcoming

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.domain.model.Channel
import com.sirniya.tv.domain.model.EpgEntry
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.LiveRed
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** « Próximamente » : programme en cours puis émissions à venir (EPG). */
@Composable
fun UpcomingScreen(
    state: CatalogUiState,
    onPlayChannel: (Channel, List<Channel>) -> Unit,
) {
    val now = remember { System.currentTimeMillis() }
    val current = state.epg.firstOrNull { now in it.startMillis until it.endMillis }
    val upcoming = state.epg.filter { it.startMillis > now }.sortedBy { it.startMillis }
    val channel = state.epgChannel ?: state.hero?.channel
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(current != null, upcoming.size) {
        if (current != null || upcoming.isNotEmpty()) requestTvFocus(firstFocus)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 10.dp)) {
            Text(t("Próximamente"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                channel?.name ?: t("Programme TV"),
                color = TextSoft,
                fontSize = 12.sp,
            )
        }

        if (current == null && upcoming.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text(t("Aucun guide des programmes disponible."), color = TextSoft)
            }
            return@Column
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            current?.let { entry ->
                item(key = "current") {
                    Text(
                        t("En directo"),
                        color = LiveRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                    )
                    ProgrammeRow(
                        entry = entry,
                        highlighted = true,
                        modifier = Modifier.focusRequester(firstFocus),
                        onClick = { channel?.let { onPlayChannel(it, listOf(it)) } },
                    )
                }
            }
            if (upcoming.isNotEmpty()) {
                item(key = "upcoming-title") {
                    Text(
                        t("À venir"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
                    )
                }
                itemsIndexed(
                    upcoming,
                    key = { _, entry -> "epg-" + entry.channelId + "-" + entry.startMillis },
                ) { index, entry ->
                    ProgrammeRow(
                        entry = entry,
                        highlighted = false,
                        modifier = if (index == 0 && current == null) {
                            Modifier.focusRequester(firstFocus)
                        } else {
                            Modifier
                        },
                        onClick = { channel?.let { onPlayChannel(it, listOf(it)) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgrammeRow(
    entry: EpgEntry,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) AccentOrange.copy(alpha = 0.14f) else Surface1.copy(alpha = 0.55f))
            .tvFocusBorder(shape = RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(64.dp)) {
            Text(formatTime(entry.startMillis), color = AccentOrange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(formatTime(entry.endMillis), color = TextSoft, fontSize = 11.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            entry.description?.let {
                Text(it, color = TextSoft, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text("▶", color = if (highlighted) AccentOrange else TextSoft, fontSize = 16.sp)
    }
}

private fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
