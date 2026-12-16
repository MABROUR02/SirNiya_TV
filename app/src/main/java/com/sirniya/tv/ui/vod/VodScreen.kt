package com.sirniya.tv.ui.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sirniya.tv.domain.model.Category
import com.sirniya.tv.domain.model.SeriesItem
import com.sirniya.tv.domain.model.VodItem
import com.sirniya.tv.ui.catalog.CatalogUiState
import com.sirniya.tv.ui.components.TileCard
import com.sirniya.tv.ui.components.requestTvFocus
import com.sirniya.tv.ui.components.tvFocusBorder
import com.sirniya.tv.ui.i18n.t
import com.sirniya.tv.ui.i18n.tf
import com.sirniya.tv.ui.theme.AccentOrange
import com.sirniya.tv.ui.theme.NightBlack
import com.sirniya.tv.ui.theme.Surface1
import com.sirniya.tv.ui.theme.TextSoft

/**
 * « A la carte » : catalogue VOD chargé **par catégorie** (et non en totalité)
 * pour éviter les OutOfMemoryError sur les gros serveurs.
 */
@Composable
fun VodScreen(
    state: CatalogUiState,
    onPlayMovie: (VodItem) -> Unit,
    onOpenSeries: (SeriesItem) -> Unit,
    onEnsureVod: () -> Unit,
    onSelectVodCategory: (String) -> Unit,
    onEnsureSeries: () -> Unit,
    onSelectSeriesCategory: (String) -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var focusPosters by remember { mutableStateOf(false) }
    val categoryFocus = remember { FocusRequester() }
    val posterFocus = remember { FocusRequester() }

    LaunchedEffect(tab, state.vodCategories, state.seriesCategories) {
        val cats = if (tab == 0) state.vodCategories else state.seriesCategories
        if (cats.isNotEmpty()) requestTvFocus(categoryFocus)
    }

    LaunchedEffect(tab, state.vodLoading, state.seriesLoading, state.movies, state.series, focusPosters) {
        if (!focusPosters) return@LaunchedEffect
        val items = if (tab == 0) state.movies else state.series
        val loading = if (tab == 0) state.vodLoading else state.seriesLoading
        if (!loading && items.isNotEmpty() && requestTvFocus(posterFocus)) focusPosters = false
    }

    LaunchedEffect(tab, state.vodCategories.isEmpty(), state.seriesCategories.isEmpty(), state.demo) {
        if (tab == 0) onEnsureVod() else onEnsureSeries()
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 8.dp)) {
            Text(t("A la carte"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(t("Films et séries du catalogue (chargés par catégorie)"), color = TextSoft, fontSize = 12.sp)
        }

        TabRow(
            selectedTabIndex = tab,
            containerColor = NightBlack,
            contentColor = AccentOrange,
        ) {
            Tab(
                selected = tab == 0,
                onClick = {
                    tab = 0
                    focusPosters = false
                },
                modifier = Modifier.tvFocusBorder(),
                text = { Text(t("Películas")) },
            )
            Tab(
                selected = tab == 1,
                onClick = {
                    tab = 1
                    focusPosters = false
                },
                modifier = Modifier.tvFocusBorder(),
                text = { Text(t("Series")) },
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize()) {
                if (tab == 0) {
                    CategoryStrip(state.vodCategories, state.vodCategoryId, categoryFocus, onSelect = {
                        onSelectVodCategory(it)
                        focusPosters = true
                    })
                    VodContent(
                        loading = state.vodLoading,
                        error = state.vodError,
                        count = state.movies.size,
                        emptyText = t("Aucun film dans cette catégorie."),
                        firstItemModifier = Modifier.focusRequester(posterFocus),
                    ) { firstItem ->
                        itemsIndexed(state.movies, key = { _, m -> "m-" + m.id }) { index, movie ->
                            TileCard(
                                title = movie.title,
                                subtitle = listOfNotNull(
                                    movie.year,
                                    movie.rating?.let { r -> "★ %.1f".format(r) },
                                ).joinToString(" · ").ifBlank { null },
                                imageUrl = movie.posterUrl,
                                aspectRatio = 2f / 3f,
                                modifier = Modifier.fillMaxWidth().then(if (index == 0) firstItem else Modifier),
                                onClick = { onPlayMovie(movie) },
                            )
                        }
                    }
                } else {
                    CategoryStrip(state.seriesCategories, state.seriesCategoryId, categoryFocus, onSelect = {
                        onSelectSeriesCategory(it)
                        focusPosters = true
                    })
                    VodContent(
                        loading = state.seriesLoading,
                        error = state.seriesError,
                        count = state.series.size,
                        emptyText = t("Aucune série dans cette catégorie."),
                        firstItemModifier = Modifier.focusRequester(posterFocus),
                    ) { firstItem ->
                        itemsIndexed(state.series, key = { _, s -> "s-" + s.id }) { index, serie ->
                            TileCard(
                                title = serie.title,
                                subtitle = serie.year,
                                imageUrl = serie.posterUrl,
                                aspectRatio = 2f / 3f,
                                modifier = Modifier.fillMaxWidth().then(if (index == 0) firstItem else Modifier),
                                onClick = { onOpenSeries(serie) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryStrip(
    categories: List<Category>,
    selectedId: String?,
    firstFocus: FocusRequester? = null,
    onSelect: (String) -> Unit,
) {
    if (categories.isEmpty()) return
    LazyRow(
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(categories, key = { _, cat -> "cat-" + cat.id }) { index, cat ->
            val selected = cat.id == selectedId
            Text(
                cat.name,
                color = if (selected) Color.Black else Color.White,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .then(if (index == 0 && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) AccentOrange else Surface1)
                    .tvFocusBorder(shape = RoundedCornerShape(18.dp))
                    .clickable { onSelect(cat.id) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun VodContent(
    loading: Boolean,
    error: String?,
    count: Int,
    emptyText: String,
    firstItemModifier: Modifier = Modifier,
    content: LazyGridScope.(Modifier) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        when {
            loading -> CircularProgressIndicator(
                color = AccentOrange,
                modifier = Modifier.align(Alignment.Center),
            )

            error != null && count == 0 -> Text(
                tf("Impossible de charger cette catégorie :\n%s", error),
                color = TextSoft,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )

            count == 0 -> Text(
                emptyText,
                color = TextSoft,
                modifier = Modifier.align(Alignment.Center),
            )

            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                content(firstItemModifier)
            }
        }
    }
}

