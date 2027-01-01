package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class AlimentsRecentsTest {
    private val aujourdHui = LocalDate.of(2026, 12, 31)

    @Test
    fun `sans entrée il n'y a ni récents ni fréquents`() {
        val historique = alimentsRecentsEtFrequents(emptyList(), aujourdHui)

        assertEquals(emptyList<String>(), historique.recents)
        assertEquals(emptyList<String>(), historique.frequents)
    }

    @Test
    fun `les récents sont les 5 derniers aliments distincts, du plus récent au plus ancien`() {
        val entrees = listOf(
            entree("a", id = 1, jour = LocalDate.of(2026, 12, 20)),
            entree("b", id = 2, jour = LocalDate.of(2026, 12, 21)),
            entree("b", id = 3, jour = LocalDate.of(2026, 12, 25)),
            entree("c", id = 4, jour = LocalDate.of(2026, 12, 22)),
            entree("d", id = 5, jour = LocalDate.of(2026, 12, 23)),
            entree("e", id = 6, jour = LocalDate.of(2026, 12, 24)),
            entree("f", id = 7, jour = LocalDate.of(2026, 12, 26)),
        )

        val historique = alimentsRecentsEtFrequents(entrees, aujourdHui)

        assertEquals(listOf("f", "b", "e", "d", "c"), historique.recents)
    }

    @Test
    fun `deux entrées du même jour classent la plus récente en tête`() {
        val entrees = listOf(
            entree("a", id = 1, jour = aujourdHui),
            entree("b", id = 2, jour = aujourdHui),
        )

        val historique = alimentsRecentsEtFrequents(entrees, aujourdHui)

        assertEquals(listOf("b", "a"), historique.recents)
    }

    @Test
    fun `les fréquents comptent les ajouts des 30 derniers jours, bornes comprises`() {
        val recents = (1..5).map { numero ->
            entree("recent$numero", id = 100L + numero, jour = aujourdHui.minusDays(numero.toLong()))
        }
        val entrees = recents + listOf(
            entree("a", id = 1, jour = aujourdHui.minusDays(29)),
            entree("c", id = 2, jour = aujourdHui.minusDays(30)),
        )

        val historique = alimentsRecentsEtFrequents(entrees, aujourdHui)

        assertEquals(listOf("recent1", "recent2", "recent3", "recent4", "recent5"), historique.recents)
        assertEquals(listOf("a"), historique.frequents)
    }

    @Test
    fun `les fréquents trient par nombre d'ajouts puis par ajout le plus récent`() {
        val recents = listOf("x1", "x2", "x3", "x4", "x5").mapIndexed { index, id ->
            entree(id, id = 100L + index, jour = aujourdHui)
        }
        val candidats = listOf(
            entree("a", id = 1, jour = aujourdHui.minusDays(3)),
            entree("b", id = 2, jour = aujourdHui.minusDays(2)),
            entree("b", id = 3, jour = aujourdHui.minusDays(2)),
            entree("c", id = 4, jour = aujourdHui.minusDays(4)),
            entree("c", id = 5, jour = aujourdHui.minusDays(1)),
            entree("d", id = 6, jour = aujourdHui.minusDays(1)),
        )

        val historique = alimentsRecentsEtFrequents(recents + candidats, aujourdHui)

        assertEquals(listOf("x5", "x4", "x3", "x2", "x1"), historique.recents)
        assertEquals(listOf("c", "b", "d", "a"), historique.frequents)
    }

    @Test
    fun `les fréquents gardent les 5 plus ajoutés hors récents`() {
        val recents = listOf("r1", "r2", "r3", "r4", "r5").mapIndexed { index, id ->
            entree(id, id = 100L + index, jour = aujourdHui)
        }
        val candidats = (1..6).flatMap { numero ->
            List(numero) { index ->
                entree("f$numero", id = 200L + numero * 10 + index, jour = aujourdHui.minusDays(1))
            }
        }

        val historique = alimentsRecentsEtFrequents(recents + candidats, aujourdHui)

        assertEquals(listOf("f6", "f5", "f4", "f3", "f2"), historique.frequents)
    }

    @Test
    fun `un aliment récent n'apparaît jamais dans les fréquents`() {
        val entrees = listOf(
            entree("a", id = 1, jour = aujourdHui.minusDays(5)),
            entree("a", id = 2, jour = aujourdHui.minusDays(4)),
            entree("a", id = 3, jour = aujourdHui.minusDays(3)),
            entree("a", id = 4, jour = aujourdHui.minusDays(2)),
            entree("a", id = 5, jour = aujourdHui.minusDays(1)),
            entree("a", id = 6, jour = aujourdHui),
        )

        val historique = alimentsRecentsEtFrequents(entrees, aujourdHui)

        assertEquals(listOf("a"), historique.recents)
        assertEquals(emptyList<String>(), historique.frequents)
    }

    @Test
    fun `les ajouts après la date ne comptent pas dans les fréquents`() {
        val futurs = (1..6).map { numero ->
            entree("futur$numero", id = numero.toLong(), jour = aujourdHui.plusDays(1))
        }
        val passe = entree("passe", id = 10, jour = aujourdHui.minusDays(1))

        val historique = alimentsRecentsEtFrequents(futurs + passe, aujourdHui)

        assertEquals(listOf("futur6", "futur5", "futur4", "futur3", "futur2"), historique.recents)
        assertEquals(listOf("passe"), historique.frequents)
    }

    private fun entree(alimentId: String, id: Long, jour: LocalDate): Entree = Entree(
        id = id,
        jour = jour,
        creneau = Creneau.DEJEUNER,
        alimentId = alimentId,
        alimentNom = "Aliment $alimentId",
        quantiteG = 100.0,
        kcalPour100g = 100.0,
        proteinesPour100g = 1.0,
        glucidesPour100g = 1.0,
        lipidesPour100g = 1.0,
    )
}
