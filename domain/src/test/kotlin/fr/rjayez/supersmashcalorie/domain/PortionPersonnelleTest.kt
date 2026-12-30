package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PortionPersonnelleTest {
    @Test
    fun `une portion personnelle valide garde l'aliment, le nom sans espaces et les grammes`() {
        val resultat = validerPortionPersonnelle("ciqual:9811", "  mon bol de pâtes  ", 280.0)

        assertEquals(
            ResultatPortionPersonnelle.Valide(
                PortionPersonnelle("ciqual:9811", "mon bol de pâtes", 280.0),
            ),
            resultat,
        )
    }

    @Test
    fun `un nom vide ou blanc est refusé`() {
        assertEquals(
            ResultatPortionPersonnelle.Invalide(ErreurPortionPersonnelle.NOM_VIDE),
            validerPortionPersonnelle("ciqual:9811", "", 280.0),
        )
        assertEquals(
            ResultatPortionPersonnelle.Invalide(ErreurPortionPersonnelle.NOM_VIDE),
            validerPortionPersonnelle("ciqual:9811", "   ", 0.0),
        )
    }

    @Test
    fun `une quantité nulle, négative ou non finie est refusée`() {
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { grammes ->
            assertEquals(
                "Grammes $grammes",
                ResultatPortionPersonnelle.Invalide(ErreurPortionPersonnelle.QUANTITE_INVALIDE),
                validerPortionPersonnelle("ciqual:9811", "mon bol", grammes),
            )
        }
    }
}
