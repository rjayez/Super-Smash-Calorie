package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CombinaisonTest {
    private val pain = LigneCombinaison("ciqual:7003", "Pain baguette", 60.0)
    private val beurre = LigneCombinaison("ciqual:17001", "Beurre doux", 10.0)
    private val cafe = LigneCombinaison("ciqual:18001", "Café noir", 200.0)

    @Test
    fun `une combinaison avec un nom et des lignes valides est acceptée`() {
        val combinaison = Combinaison(id = 3, nom = "Petit-déjeuner", lignes = listOf(pain, beurre, cafe))

        val resultat = validerCombinaison(combinaison)

        assertEquals(ResultatCombinaison.Valide(combinaison), resultat)
    }

    @Test
    fun `le nom valide est débarrassé de ses espaces de bord`() {
        val combinaison = Combinaison(nom = "  Petit-déjeuner  ", lignes = listOf(pain))

        val resultat = validerCombinaison(combinaison)

        assertEquals(
            ResultatCombinaison.Valide(Combinaison(nom = "Petit-déjeuner", lignes = listOf(pain))),
            resultat,
        )
    }

    @Test
    fun `un nom vide ou composé d'espaces donne l'erreur NOM_VIDE`() {
        assertEquals(
            ResultatCombinaison.Invalide(ErreurCombinaison.NOM_VIDE),
            validerCombinaison(Combinaison(nom = "", lignes = listOf(pain))),
        )
        assertEquals(
            ResultatCombinaison.Invalide(ErreurCombinaison.NOM_VIDE),
            validerCombinaison(Combinaison(nom = "   ", lignes = listOf(pain))),
        )
    }

    @Test
    fun `une combinaison sans ligne donne l'erreur SANS_LIGNE`() {
        assertEquals(
            ResultatCombinaison.Invalide(ErreurCombinaison.SANS_LIGNE),
            validerCombinaison(Combinaison(nom = "Petit-déjeuner", lignes = emptyList())),
        )
    }

    @Test
    fun `une ligne avec une quantité nulle, négative ou non finie donne l'erreur QUANTITE_INVALIDE`() {
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { quantite ->
            assertEquals(
                "Quantité $quantite",
                ResultatCombinaison.Invalide(ErreurCombinaison.QUANTITE_INVALIDE),
                validerCombinaison(
                    Combinaison(
                        nom = "Petit-déjeuner",
                        lignes = listOf(pain, beurre.copy(quantiteG = quantite)),
                    ),
                ),
            )
        }
    }

    @Test
    fun `ajouter une combinaison crée une entrée par ligne dans le créneau du jour`() {
        val jour = LocalDate.of(2026, 12, 28)
        val combinaison = Combinaison(nom = "Petit-déjeuner", lignes = listOf(pain, beurre, cafe))
        val aliments = mapOf(
            pain.alimentId to aliment(pain.alimentId, kcal = 280.0, lipides = 1.5),
            beurre.alimentId to aliment(beurre.alimentId, kcal = 750.0, lipides = 83.0),
            cafe.alimentId to aliment(cafe.alimentId, kcal = 2.0, lipides = null),
        )

        val resultat = creerEntreesCombinaison(jour, Creneau.DEJEUNER, combinaison) { aliments[it] }

        val entrees = (resultat as ResultatAjoutCombinaison.Valide).entrees
        assertEquals(listOf(pain.alimentId, beurre.alimentId, cafe.alimentId), entrees.map { it.alimentId })
        assertTrue(entrees.all { it.jour == jour && it.creneau == Creneau.DEJEUNER })
        assertEquals(listOf(60.0, 10.0, 200.0), entrees.map { it.quantiteG })
        assertEquals(168.0, apport(entrees[0]).kcal!!, 1e-9)
        assertEquals(75.0, apport(entrees[1]).kcal!!, 1e-9)
        assertEquals(4.0, apport(entrees[2]).kcal!!, 1e-9)
        assertNull(apport(entrees[2]).lipides)
    }

    @Test
    fun `une valeur inconnue d'une ligne reste inconnue et n'est pas comptée dans le total`() {
        val jour = LocalDate.of(2026, 12, 28)
        val combinaison = Combinaison(nom = "Collation", lignes = listOf(pain, cafe))
        val aliments = mapOf(
            pain.alimentId to aliment(pain.alimentId, kcal = 280.0, lipides = 1.5),
            cafe.alimentId to aliment(cafe.alimentId, kcal = null, lipides = 0.0),
        )

        val resultat = creerEntreesCombinaison(jour, Creneau.COLLATION, combinaison) { aliments[it] }

        val entrees = (resultat as ResultatAjoutCombinaison.Valide).entrees
        assertNull(apport(entrees[1]).kcal)
        assertEquals(168.0, totalApport(entrees).kcal!!, 1e-9)
        assertEquals(0.9, totalApport(entrees).lipides!!, 1e-9)
    }

    @Test
    fun `ajouter une combinaison dont un aliment est introuvable donne l'erreur typée`() {
        val combinaison = Combinaison(nom = "Petit-déjeuner", lignes = listOf(pain, beurre))

        val resultat = creerEntreesCombinaison(LocalDate.of(2026, 12, 28), Creneau.DINER, combinaison) { id ->
            if (id == pain.alimentId) aliment(id, kcal = 280.0, lipides = 1.5) else null
        }

        assertEquals(ResultatAjoutCombinaison.Invalide(ErreurAjoutCombinaison.ALIMENT_INTROUVABLE), resultat)
    }

    @Test
    fun `ajouter une combinaison avec une quantité invalide donne l'erreur typée`() {
        val aliment = aliment(pain.alimentId, kcal = 280.0, lipides = 1.5)

        val zero = creerEntreesCombinaison(
            LocalDate.of(2026, 12, 28),
            Creneau.DINER,
            Combinaison(nom = "Vide", lignes = listOf(pain.copy(quantiteG = 0.0))),
        ) { aliment }
        val negative = creerEntreesCombinaison(
            LocalDate.of(2026, 12, 28),
            Creneau.DINER,
            Combinaison(nom = "Vide", lignes = listOf(pain.copy(quantiteG = -10.0))),
        ) { aliment }

        assertEquals(ResultatAjoutCombinaison.Invalide(ErreurAjoutCombinaison.QUANTITE_INVALIDE), zero)
        assertEquals(ResultatAjoutCombinaison.Invalide(ErreurAjoutCombinaison.QUANTITE_INVALIDE), negative)
    }

    @Test
    fun `ajouter une combinaison sans ligne ne crée aucune entrée`() {
        val resultat = creerEntreesCombinaison(
            LocalDate.of(2026, 12, 28),
            Creneau.DINER,
            Combinaison(nom = "Vide", lignes = emptyList()),
        ) { null }

        assertEquals(ResultatAjoutCombinaison.Valide(emptyList()), resultat)
    }

    @Test
    fun `un nom vide est signalé avant l'absence de ligne`() {
        assertEquals(
            ResultatCombinaison.Invalide(ErreurCombinaison.NOM_VIDE),
            validerCombinaison(Combinaison(nom = "", lignes = emptyList())),
        )
    }

    private fun aliment(id: String, kcal: Double?, lipides: Double?): Aliment = Aliment(
        id = id,
        source = Source.CIQUAL,
        nom = "Aliment $id",
        nomNormalise = "aliment $id",
        marque = null,
        codeBarres = null,
        categorie = null,
        kcal = kcal,
        proteines = 1.0,
        glucides = 10.0,
        lipides = lipides,
    )
}
