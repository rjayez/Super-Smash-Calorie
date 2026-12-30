package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PeseeTest {
    private val aujourdhui = LocalDate.of(2026, 12, 30)

    @Test
    fun `une saisie valide construit la Pesée avec une virgule ou un point`() {
        val virgule = validerSaisiePesee("2026-12-30", "72,5")
        val point = validerSaisiePesee(" 2026-12-30 ", " 72.5 ")

        assertEquals(ResultatPesee.Valide(Pesee(date = aujourdhui, poidsKg = 72.5)), virgule)
        assertEquals(virgule, point)
    }

    @Test
    fun `une date invalide est refusée avec l'erreur typée`() {
        listOf("", "30/12/2026", "2026-13-01", "2026-02-30", "abc").forEach { saisie ->
            assertEquals(
                "Saisie '$saisie'",
                ResultatPesee.Invalide(ErreurPesee.DATE_INVALIDE),
                validerSaisiePesee(saisie, "72"),
            )
        }
    }

    @Test
    fun `un poids invalide est refusé avec l'erreur typée`() {
        listOf("", "abc", "0", "-1", "NaN", "Infinity").forEach { saisie ->
            assertEquals(
                "Saisie '$saisie'",
                ResultatPesee.Invalide(ErreurPesee.POIDS_INVALIDE),
                validerSaisiePesee("2026-12-30", saisie),
            )
        }
    }

    @Test
    fun `trois Pesées sur trois semaines donnent la pente attendue en kg par semaine`() {
        val pesees = listOf(
            Pesee(date = aujourdhui.minusDays(14), poidsKg = 80.0),
            Pesee(date = aujourdhui.minusDays(7), poidsKg = 79.75),
            Pesee(date = aujourdhui, poidsKg = 79.5),
        )

        assertEquals(-0.25, tendancePoids(pesees, aujourdhui)!!, 1e-9)
    }

    @Test
    fun `une prise de poids donne une pente positive`() {
        val pesees = listOf(
            Pesee(date = aujourdhui.minusDays(14), poidsKg = 70.0),
            Pesee(date = aujourdhui.minusDays(7), poidsKg = 70.5),
            Pesee(date = aujourdhui, poidsKg = 71.0),
        )

        assertEquals(0.5, tendancePoids(pesees, aujourdhui)!!, 1e-9)
    }

    @Test
    fun `la pente ne dépend pas de l'ordre des Pesées`() {
        val pesees = listOf(
            Pesee(date = aujourdhui, poidsKg = 79.5),
            Pesee(date = aujourdhui.minusDays(14), poidsKg = 80.0),
            Pesee(date = aujourdhui.minusDays(7), poidsKg = 79.75),
        )

        assertEquals(-0.25, tendancePoids(pesees, aujourdhui)!!, 1e-9)
    }

    @Test
    fun `moins de trois Pesées sur 21 jours ne donnent aucune tendance`() {
        val deux = listOf(
            Pesee(date = aujourdhui.minusDays(7), poidsKg = 80.0),
            Pesee(date = aujourdhui, poidsKg = 79.0),
        )

        assertNull(tendancePoids(emptyList(), aujourdhui))
        assertNull(tendancePoids(deux, aujourdhui))
    }

    @Test
    fun `les Pesées hors de la fenêtre de 21 jours sont ignorées`() {
        val debut = aujourdhui.minusDays(FENETRE_TENDANCE_JOURS - 1)
        val troisDansFenetre = listOf(
            Pesee(date = debut, poidsKg = 80.0),
            Pesee(date = debut.plusDays(7), poidsKg = 79.75),
            Pesee(date = debut.plusDays(14), poidsKg = 79.5),
        )
        val avecTropAncienne = troisDansFenetre.drop(1) + Pesee(date = debut.minusDays(1), poidsKg = 90.0)

        assertEquals(-0.25, tendancePoids(troisDansFenetre, aujourdhui)!!, 1e-9)
        assertNull(tendancePoids(avecTropAncienne, aujourdhui))
    }

    @Test
    fun `une Pesée postérieure à la date de référence est ignorée`() {
        val pesees = listOf(
            Pesee(date = aujourdhui.minusDays(14), poidsKg = 80.0),
            Pesee(date = aujourdhui.minusDays(7), poidsKg = 79.75),
            Pesee(date = aujourdhui.plusDays(1), poidsKg = 60.0),
        )

        assertNull(tendancePoids(pesees, aujourdhui))
    }

    @Test
    fun `des Pesées du même jour ne donnent pas de tendance`() {
        val pesees = listOf(
            Pesee(date = aujourdhui, poidsKg = 80.0),
            Pesee(date = aujourdhui, poidsKg = 79.75),
            Pesee(date = aujourdhui, poidsKg = 79.5),
        )

        assertNull(tendancePoids(pesees, aujourdhui))
        assertTrue(true)
    }
}
