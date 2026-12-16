package com.sirniya.tv.ui.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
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

/** Nombre d'affiches par page : 4 colonnes × 2 lignes. */
private const val PAGE_SIZE = 8
private const val PAGE_COLUMNS = 4
private const val PAGE_ROWS = 2

/**
 * « A la carte » : catalogue VOD chargé **par catégorie** (et non en totalité)
 * pour éviter les OutOfMemoryError sur les gros serveurs.
 * Les affiches sont paginées par 8 (2 lignes de 4) pour rester lisibles.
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
    var page by rememberSaveable { mutableStateOf(0) }
    var focusPosters by remember { mutableStateOf(false) }
    val categoryFocus = remember { FocusRequester() }
    val posterFocus = remember { FocusRequester() }

    LaunchedEffect(tab, state.vodCategories, state.seriesCategories) {
        val cats = if (tab == 0) state.vodCategories else state.seriesCategories
        if (cats.isNotEmpty()) requestTvFocus(categoryFocus)
    }

    // Nouvel onglet ou nouvelle catégorie : retour à la première page.
    LaunchedEffect(tab, state.vodCategoryId, state.seriesCategoryId) { page = 0 }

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
                    PagedVodContent(
                        loading = state.vodLoading,
                        error = state.vodError,
                        items = state.movies,
                        emptyText = t("Aucun film dans cette catégorie."),
                        page = page,
                        onPage = {
                            page = it
                            focusPosters = true
                        },
                        firstItemFocus = posterFocus,
                    ) { movie, modifier ->
                        TileCard(
                            title = movie.title,
                            subtitle = listOfNotNull(
                                movie.year,
                                movie.rating?.let { r -> "★ %.1f".format(r) },
                            ).joinToString(" · ").ifBlank { null },
                            imageUrl = movie.posterUrl,
                            aspectRatio = 2f / 3f,
                            modifier = modifier,
                            onClick = { onPlayMovie(movie) },
                        )
                    }
                } else {
                    CategoryStrip(state.seriesCategories, state.seriesCategoryId, categoryFocus, onSelect = {
                        onSelectSeriesCategory(it)
                        focusPosters = true
                    })
                    PagedVodContent(
                        loading = state.seriesLoading,
                        error = state.seriesError,
                        items = state.series,
                        emptyText = t("Aucune série dans cette catégorie."),
                        page = page,
                        onPage = {
                            page = it
                            focusPosters = true
                        },
                        firstItemFocus = posterFocus,
                    ) { serie, modifier ->
                        TileCard(
                            title = serie.title,
                            subtitle = serie.year,
                            imageUrl = serie.posterUrl,
                            aspectRatio = 2f / 3f,
                            modifier = modifier,
                            onClick = { onOpenSeries(serie) },
                        )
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

/**
 * Grille paginée 4 × 2 : chaque page affiche exactement [PAGE_SIZE] affiches
 * (la dernière page peut en avoir moins) avec une barre de navigation.
 */
@Composable
private fun <T> PagedVodContent(
    loading: Boolean,
    error: String?,
    items: List<T>,
    emptyText: String,
    page: Int,
    onPage: (Int) -> Unit,
    firstItemFocus: FocusRequester,
    card: @Composable (item: T, modifier: Modifier) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        when {
            loading -> CircularProgressIndicator(
                color = AccentOrange,
                modifier = Modifier.align(Alignment.Center),
            )

            error != null && items.isEmpty() -> Text(
                tf("Impossible de charger cette catégorie :\n%s", error),
                color = TextSoft,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )

            items.isEmpty() -> Text(
                emptyText,
                color = TextSoft,
                modifier = Modifier.align(Alignment.Center),
            )

            else -> {
                val pageCount = ((items.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)
                val current = page.coerceIn(0, pageCount - 1)
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 14.dp),
                ) {
                    Column(
                        Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        repeat(PAGE_ROWS) { row ->
                            Row(
                                Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                repeat(PAGE_COLUMNS) { col ->
                                    val index = current * PAGE_SIZE + row * PAGE_COLUMNS + col
                                    Box(
                                        Modifier.weight(1f).fillMaxHeight(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (index < items.size) {
                                            card(
                                                items[index],
                                                Modifier
                                                    .fillMaxHeight()
                                                    .then(
                                                        if (index == current * PAGE_SIZE) {
                                                            Modifier.focusRequester(firstItemFocus)
                                                        } else {
                                                            Modifier
                                                        },
                                                    ),
                                            )
                                        } else {
                                            Spacer(Modifier.fillMaxSize())
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PaginationBar(current, pageCount, items.size, onPage)
                }
            }
        }
    }
}

@Composable
private fun PaginationBar(page: Int, pageCount: Int, total: Int, onPage: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = { onPage(page - 1) },
            enabled = page > 0,
            modifier = Modifier.tvFocusBorder(),
        ) { Text(t("‹ Page précédente"), fontSize = 13.sp) }

        Text(tf("Page %d / %d", page + 1, pageCount), color = TextSoft, fontSize = 13.sp)

        OutlinedButton(
            onClick = { onPage(page + 1) },
            enabled = page < pageCount - 1,
            modifier = Modifier.tvFocusBorder(),
        ) { Text(t("Page suivante ›"), fontSize = 13.sp) }

        Spacer(Modifier.weight(1f))
        Text(tf("%d titre(s)", total), color = TextSoft, fontSize = 12.sp)
    }
}
