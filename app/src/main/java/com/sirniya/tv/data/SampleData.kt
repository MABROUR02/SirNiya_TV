package com.sirniya.tv.data

import com.sirniya.tv.domain.model.MediaCard
import com.sirniya.tv.domain.model.Shelf

/** Données de démonstration tant qu'aucun serveur n'est configuré. */
object SampleData {
    private fun card(i: Int, title: String, sub: String?, live: Boolean) =
        MediaCard(id = "demo-$i", serverId = "demo", title = title, subtitle = sub, isLive = live)

    fun shelves(): List<Shelf> = listOf(
        Shelf("En direct maintenant", listOf(
            card(1, "Vissel Kobe vs Newcastle Jets", "AFC Champions", true),
            card(2, "Pohang Steelers vs Shanghai Port", "AFC Champions", true),
            card(3, "Match de démonstration 3", "Football", true),
            card(4, "Match de démonstration 4", "Tennis", true),
            card(5, "Match de démonstration 5", "Basket", true),
        )),
        Shelf("Reprendre", listOf(
            card(6, "(TR) S Sport+ 1 4K+", "Continuer", true),
            card(7, "|FR| MONTREAL", "Disponible", false),
        )),
        Shelf("Films", (8..14).map { card(it, "Film $it", "2026", false) }),
        Shelf("Séries", (15..21).map { card(it, "Série $it", "Saison 1", false) }),
    )
}
