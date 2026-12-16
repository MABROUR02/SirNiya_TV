package com.sirniya.tv.ui.sports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import com.sirniya.tv.domain.model.SportEvent
import com.sirniya.tv.ui.components.MatchPosterCard
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.TextSoft

/** « Deporte en directo » : affiches des matchs détectés dans les chaînes. */
@Composable
fun SportsScreen(
    events: List<SportEvent>,
    onPlayChannel: (Channel, List<Channel>) -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(events.isNotEmpty()) {
        if (events.isNotEmpty()) requestTvFocus(firstFocus)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 10.dp)) {
            Text(t("Deporte en directo"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                if (events.isEmpty()) t("Aucun match détecté dans les chaînes.")
                else tf("%d affiche(s) · appuyez pour regarder", events.size),
                color = TextSoft,
                fontSize = 12.sp,
            )
        }

        if (events.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                Text(
                    t("Les matchs apparaissent ici dès qu'une chaîne\ncontient « Équipe A vs Équipe B »."),
                    color = TextSoft,
                    fontSize = 14.sp,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(250.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(events, key = { _, event -> event.id }) { index, event ->
                    MatchPosterCard(
                        event = event,
                        onPlay = { event.channels.firstOrNull()?.let { onPlayChannel(it, event.channels) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (index == 0) Modifier.focusRequester(firstFocus) else Modifier),
                    )
                }
            }
        }
    }
}
