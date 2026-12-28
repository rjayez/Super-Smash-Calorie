package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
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
    fun `un nom vide est signalé avant l'absence de ligne`() {
        assertEquals(
            ResultatCombinaison.Invalide(ErreurCombinaison.NOM_VIDE),
            validerCombinaison(Combinaison(nom = "", lignes = emptyList())),
        )
    }
}
