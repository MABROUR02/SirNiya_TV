package com.sirniya.tv.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector
import com.sirniya.tv.ui.i18n.t

/**
 * Les 7 entrées du menu principal, dans l'ordre demandé :
 * Inicio, Deporte en directo, Televisión, Próximamente, A la carte, Favoris, Ajustes.
 * Les libellés sont des clés traduites via [label] / [shortLabel].
 */
enum class AppDestination(
    val labelKey: String,
    val shortLabelKey: String,
    val icon: ImageVector,
) {
    HOME("Inicio", "Inicio", Icons.Default.Home),
    SPORTS("Deporte en directo", "Deporte", Icons.Default.SportsSoccer),
    TV("Televisión", "TV", Icons.Default.LiveTv),
    UPCOMING("Próximamente", "Próx.", Icons.Default.Schedule),
    VOD("A la carte", "A la carte", Icons.Default.Movie),
    FAVORITES("Favoris", "Favoris", Icons.Default.Favorite),
    SETTINGS("Ajustes", "Ajustes", Icons.Default.Settings),
}

fun AppDestination.label(): String = t(labelKey)
fun AppDestination.shortLabel(): String = t(shortLabelKey)
