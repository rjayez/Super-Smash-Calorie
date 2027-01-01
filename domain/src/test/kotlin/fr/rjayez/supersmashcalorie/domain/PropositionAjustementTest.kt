package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PropositionAjustementTest {
    private val aujourdhui = LocalDate.of(2026, 12, 30)
    private val homme = Profil(
        sexe = Sexe.HOMME,
        age = 35,
        tailleCm = 175.0,
        poidsKg = 80.0,
        activite = NiveauActivite.LEGERE,
    )

    private fun pesees(poids: List<Double>): List<Pesee> = poids.mapIndexed { index, kg ->
        Pesee(
            id = (index + 1).toLong(),
            date = aujourdhui.minusDays((poids.size - 1 - index) * 7L),
            poidsKg = kg,
        )
    }

    @Test
    fun `une perte trop lente propose un Écart augmenté de 100 kcal et un objectif plus bas`() {
        val proposition = propositionAjustement(homme, pesees(listOf(80.0, 80.0, 80.0)), aujourdhui)

        assertNotNull(proposition)
        assertEquals(SensAjustement.BAISSER_OBJECTIF, proposition!!.sens)
        assertEquals(0.0, proposition.tendance, 1e-9)
        assertEquals(350.0, proposition.nouvelEcart, 0.0)
        assertEquals(2120, proposition.objectifActuel)
        assertEquals(2020, proposition.nouvelObjectif)
        assertEquals(250.0, homme.ecart, 0.0)
    }

    @Test
    fun `une prise de poids est une perte trop lente et propose un objectif plus bas`() {
        val proposition = propositionAjustement(homme, pesees(listOf(80.0, 80.25, 80.5)), aujourdhui)

        assertNotNull(proposition)
        assertEquals(SensAjustement.BAISSER_OBJECTIF, proposition!!.sens)
        assertEquals(0.25, proposition.tendance, 1e-9)
    }

    @Test
    fun `une perte trop rapide propose un Écart diminué de 100 kcal et un objectif plus haut`() {
        val proposition = propositionAjustement(homme, pesees(listOf(80.0, 79.25, 78.5)), aujourdhui)

        assertNotNull(proposition)
        assertEquals(SensAjustement.AUGMENTER_OBJECTIF, proposition!!.sens)
        assertEquals(-0.75, proposition.tendance, 1e-9)
        assertEquals(150.0, proposition.nouvelEcart, 0.0)
        assertEquals(2120, proposition.objectifActuel)
        assertEquals(2220, proposition.nouvelObjectif)
        assertEquals(250.0, homme.ecart, 0.0)
    }

    @Test
    fun `une tendance proche de la cible ne propose rien`() {
        assertNull(propositionAjustement(homme, pesees(listOf(80.0, 79.75, 79.5)), aujourdhui))
        assertNull(propositionAjustement(homme, pesees(listOf(80.0, 79.95, 79.9)), aujourdhui))
        assertNull(propositionAjustement(homme, pesees(listOf(80.0, 79.5, 79.0)), aujourdhui))
    }

    @Test
    fun `sans tendance aucune proposition n'est faite`() {
        assertNull(propositionAjustement(homme, emptyList(), aujourdhui))
        assertNull(propositionAjustement(homme, pesees(listOf(80.0, 79.25)), aujourdhui))
    }

    @Test
    fun `avec un objectif déjà au Plancher aucune baisse n'est proposée`() {
        val femme = Profil(
            sexe = Sexe.FEMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1200, objectifCalorique(femme))

        val proposition = propositionAjustement(femme, pesees(listOf(50.0, 50.0, 50.0)), aujourdhui)

        assertNull(proposition)
    }

    @Test
    fun `une baisse proposée respecte le Plancher`() {
        val hommeProche = Profil(
            sexe = Sexe.HOMME,
            age = 40,
            tailleCm = 170.0,
            poidsKg = 60.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1511, objectifCalorique(hommeProche))

        val proposition = propositionAjustement(hommeProche, pesees(listOf(60.0, 60.0, 60.0)), aujourdhui)

        assertNotNull(proposition)
        assertEquals(1511, proposition!!.objectifActuel)
        assertEquals(1500, proposition.nouvelObjectif)
    }

    @Test
    fun `une hausse au Plancher n'est proposée que si elle change l'objectif`() {
        val hommeAuPlancher = Profil(
            sexe = Sexe.HOMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1500, objectifCalorique(hommeAuPlancher))
        assertNull(propositionAjustement(hommeAuPlancher, pesees(listOf(50.0, 49.25, 48.5)), aujourdhui))

        val femmeAuPlancher = Profil(
            sexe = Sexe.FEMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1200, objectifCalorique(femmeAuPlancher))
        val proposition = propositionAjustement(
            femmeAuPlancher,
            pesees(listOf(50.0, 49.25, 48.5)),
            aujourdhui,
        )
        assertNotNull(proposition)
        assertEquals(SensAjustement.AUGMENTER_OBJECTIF, proposition!!.sens)
        assertEquals(1217, proposition.nouvelObjectif)
    }

    @Test
    fun `accepter une proposition change l'Écart et recalcule l'objectif`() {
        val proposition = propositionAjustement(homme, pesees(listOf(80.0, 79.25, 78.5)), aujourdhui)!!
        val accepte = accepterProposition(homme, proposition)

        assertEquals(150.0, accepte.ecart, 0.0)
        assertEquals(proposition.nouvelObjectif, objectifCalorique(accepte))
        assertEquals(250.0, homme.ecart, 0.0)
    }
}
