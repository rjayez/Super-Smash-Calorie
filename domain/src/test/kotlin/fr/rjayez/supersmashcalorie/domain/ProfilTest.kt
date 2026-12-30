package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfilTest {
    private val homme = Profil(
        sexe = Sexe.HOMME,
        age = 35,
        tailleCm = 175.0,
        poidsKg = 80.0,
        activite = NiveauActivite.LEGERE,
    )

    @Test
    fun `le test de référence donne le métabolisme, la dépense et l'objectif attendus`() {
        assertEquals(1723.75, metabolismeRepos(homme), 1e-9)
        assertEquals(1724L, Math.round(metabolismeRepos(homme)))
        assertEquals(2370.15625, depense(homme), 1e-9)
        assertEquals(2370L, Math.round(depense(homme)))
        assertEquals(2120, objectifCalorique(homme))
    }

    @Test
    fun `le profil a un écart initial de 250 kcal`() {
        assertEquals(250.0, homme.ecart, 0.0)
        assertEquals(2120, objectifCalorique(homme))
    }

    @Test
    fun `la formule d'une femme retire 161`() {
        val femme = Profil(
            sexe = Sexe.FEMME,
            age = 30,
            tailleCm = 165.0,
            poidsKg = 60.0,
            activite = NiveauActivite.MODEREE,
        )
        val metabolisme = 10.0 * 60.0 + 6.25 * 165.0 - 5.0 * 30.0 - 161.0
        assertEquals(metabolisme, metabolismeRepos(femme), 1e-9)
        assertEquals(metabolisme * 1.55, depense(femme), 1e-9)
        assertEquals(Math.round(metabolisme * 1.55 - 250.0).toInt(), objectifCalorique(femme))
    }

    @Test
    fun `chaque niveau d'activité a son coefficient`() {
        assertEquals(1.2, NiveauActivite.SEDENTAIRE.coefficient, 0.0)
        assertEquals(1.375, NiveauActivite.LEGERE.coefficient, 0.0)
        assertEquals(1.55, NiveauActivite.MODEREE.coefficient, 0.0)
        assertEquals(1.725, NiveauActivite.ACTIVE.coefficient, 0.0)
        assertEquals(1.9, NiveauActivite.TRES_ACTIVE.coefficient, 0.0)
    }

    @Test
    fun `le plancher s'applique quand l'écart ferait passer sous 1200 kcal pour une femme`() {
        val femme = Profil(
            sexe = Sexe.FEMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1200, plancher(Sexe.FEMME))
        assertEquals(1116.8, depense(femme) - femme.ecart, 1e-9)
        assertEquals(1200, objectifCalorique(femme))
    }

    @Test
    fun `le plancher s'applique quand l'écart ferait passer sous 1500 kcal pour un homme`() {
        val hommeLeger = Profil(
            sexe = Sexe.HOMME,
            age = 40,
            tailleCm = 160.0,
            poidsKg = 50.0,
            activite = NiveauActivite.SEDENTAIRE,
        )
        assertEquals(1500, plancher(Sexe.HOMME))
        assertEquals(1316.0, depense(hommeLeger) - hommeLeger.ecart, 1e-9)
        assertEquals(1500, objectifCalorique(hommeLeger))
    }

    @Test
    fun `un écart plus faible donne un objectif plus élevé`() {
        assertEquals(2220, objectifCalorique(homme.copy(ecart = 150.0)))
    }

    @Test
    fun `un profil valide est accepté tel quel`() {
        assertEquals(ResultatProfil.Valide(homme), validerProfil(homme))
    }

    @Test
    fun `un âge nul ou négatif est refusé`() {
        assertEquals(
            ResultatProfil.Invalide(ErreurProfil.AGE_INVALIDE),
            validerProfil(homme.copy(age = 0)),
        )
        assertEquals(
            ResultatProfil.Invalide(ErreurProfil.AGE_INVALIDE),
            validerProfil(homme.copy(age = -5)),
        )
    }

    @Test
    fun `une taille nulle, négative ou non finie est refusée`() {
        listOf(0.0, -10.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { taille ->
            assertEquals(
                "Taille $taille",
                ResultatProfil.Invalide(ErreurProfil.TAILLE_INVALIDE),
                validerProfil(homme.copy(tailleCm = taille)),
            )
        }
    }

    @Test
    fun `un poids nul, négatif ou non fini est refusé`() {
        listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY).forEach { poids ->
            assertEquals(
                "Poids $poids",
                ResultatProfil.Invalide(ErreurProfil.POIDS_INVALIDE),
                validerProfil(homme.copy(poidsKg = poids)),
            )
        }
    }

    @Test
    fun `un écart non fini est refusé`() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY).forEach { ecart ->
            assertEquals(
                "Écart $ecart",
                ResultatProfil.Invalide(ErreurProfil.ECART_INVALIDE),
                validerProfil(homme.copy(ecart = ecart)),
            )
        }
    }

    @Test
    fun `la saisie valide construit le profil avec des décimales à virgule`() {
        val resultat = validerSaisieProfil(
            sexe = Sexe.HOMME,
            ageSaisie = " 35 ",
            tailleSaisie = "175",
            poidsSaisie = "80,5",
            activite = NiveauActivite.LEGERE,
            ecartSaisie = "250",
        )
        assertEquals(
            ResultatProfil.Valide(homme.copy(poidsKg = 80.5)),
            resultat,
        )
    }

    @Test
    fun `la saisie sans sexe est refusée`() {
        assertEquals(
            ResultatProfil.Invalide(ErreurProfil.SEXE_MANQUANT),
            validerSaisieProfil(null, "35", "175", "80", NiveauActivite.LEGERE, "250"),
        )
    }

    @Test
    fun `la saisie d'un âge non entier ou nul est refusée`() {
        listOf("", "0", "-3", "abc", "2.5").forEach { saisie ->
            assertEquals(
                "Saisie '$saisie'",
                ResultatProfil.Invalide(ErreurProfil.AGE_INVALIDE),
                validerSaisieProfil(Sexe.HOMME, saisie, "175", "80", NiveauActivite.LEGERE, "250"),
            )
        }
    }

    @Test
    fun `la saisie d'une taille ou d'un poids invalide est refusée`() {
        listOf("", "0", "-1", "abc", "Infinity").forEach { saisie ->
            assertEquals(
                "Taille '$saisie'",
                ResultatProfil.Invalide(ErreurProfil.TAILLE_INVALIDE),
                validerSaisieProfil(Sexe.HOMME, "35", saisie, "80", NiveauActivite.LEGERE, "250"),
            )
            assertEquals(
                "Poids '$saisie'",
                ResultatProfil.Invalide(ErreurProfil.POIDS_INVALIDE),
                validerSaisieProfil(Sexe.HOMME, "35", "175", saisie, NiveauActivite.LEGERE, "250"),
            )
        }
    }

    @Test
    fun `la saisie d'un écart invalide est refusée`() {
        listOf("", "abc", "NaN", "Infinity").forEach { saisie ->
            assertEquals(
                "Écart '$saisie'",
                ResultatProfil.Invalide(ErreurProfil.ECART_INVALIDE),
                validerSaisieProfil(Sexe.HOMME, "35", "175", "80", NiveauActivite.LEGERE, saisie),
            )
        }
    }
}
