package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class EntreeTest {
    private val jour = LocalDate.of(2026, 12, 27)

    // Valeurs de la table Ciqual 2025 (ciqual:13005), lipides inconnus.
    private val banane = Aliment(
        id = "ciqual:13005",
        source = Source.CIQUAL,
        nom = "Banane, chair sans peau, crue",
        nomNormalise = "banane, chair sans peau, crue",
        marque = null,
        codeBarres = null,
        categorie = "fruits",
        kcal = 87.6,
        proteines = 1.06,
        glucides = 19.7,
        lipides = null,
    )

    @Test
    fun `150 g de banane Ciqual donnent les kcal et macros attendues`() {
        val entree = creerEntree(jour, Creneau.COLLATION, banane, 150.0)

        val apport = apport(entree)

        assertEquals(131.4, apport.kcal!!, 1e-9)
        assertEquals(1.59, apport.proteines!!, 1e-9)
        assertEquals(29.55, apport.glucides!!, 1e-9)
        assertNull(apport.lipides)
        assertEquals(150.0, entree.quantiteG, 0.0)
        assertEquals("ciqual:13005", entree.alimentId)
        assertEquals("Banane, chair sans peau, crue", entree.alimentNom)
        assertEquals(jour, entree.jour)
        assertEquals(Creneau.COLLATION, entree.creneau)
        assertEquals(0L, entree.id)
    }

    @Test
    fun `une entrée fige les valeurs de l'aliment au moment de l'ajout`() {
        val entree = creerEntree(jour, Creneau.DEJEUNER, banane, 100.0)
        val alimentMisAJour = banane.copy(kcal = 200.0, proteines = 9.9, glucides = 1.0, lipides = 8.0)

        assertEquals(87.6, entree.kcalPour100g!!, 0.0)
        assertEquals(1.06, entree.proteinesPour100g!!, 0.0)
        assertEquals(19.7, entree.glucidesPour100g!!, 0.0)
        assertNull(entree.lipidesPour100g)
        assertEquals(87.6, apport(entree).kcal!!, 1e-9)
        assertEquals(200.0, alimentMisAJour.kcal!!, 0.0)
    }

    @Test
    fun `une valeur inconnue reste inconnue dans l'apport`() {
        val entree = creerEntree(
            jour = jour,
            creneau = Creneau.DINER,
            aliment = banane.copy(kcal = null, glucides = null),
            grammes = 150.0,
        )

        val apport = apport(entree)

        assertNull(apport.kcal)
        assertNull(apport.glucides)
        assertEquals(1.59, apport.proteines!!, 1e-9)
        assertNull(apport.lipides)
    }

    @Test
    fun `le total ignore une valeur inconnue sans la compter comme zéro`() {
        val connue = creerEntree(jour, Creneau.DEJEUNER, banane.copy(lipides = 0.3), 100.0)
        val inconnue = creerEntree(
            jour = jour,
            creneau = Creneau.DEJEUNER,
            aliment = banane.copy(kcal = null, lipides = null),
            grammes = 200.0,
        )

        val total = totalApport(listOf(connue, inconnue))

        assertEquals(87.6, total.kcal!!, 1e-9)
        assertEquals(3.18, total.proteines!!, 1e-9)
        assertEquals(59.1, total.glucides!!, 1e-9)
        assertEquals(0.3, total.lipides!!, 1e-9)
    }

    @Test
    fun `le total reste inconnu si aucune entrée ne donne de valeur`() {
        val inconnue = creerEntree(jour, Creneau.COLLATION, banane.copy(kcal = null), 100.0)

        val total = totalApport(listOf(inconnue))

        assertNull(total.kcal)
        assertNull(total.lipides)
        assertEquals(1.06, total.proteines!!, 1e-9)
        assertEquals(19.7, total.glucides!!, 1e-9)
    }

    @Test
    fun `sans entrée le total vaut zéro`() {
        val total = totalApport(emptyList())

        assertEquals(0.0, total.kcal!!, 0.0)
        assertEquals(0.0, total.proteines!!, 0.0)
        assertEquals(0.0, total.glucides!!, 0.0)
        assertEquals(0.0, total.lipides!!, 0.0)
    }

    @Test
    fun `valider une quantité en grammes accepte entier et décimal`() {
        assertEquals(ResultatQuantite.Valide(150.0), validerQuantiteG("150"))
        assertEquals(ResultatQuantite.Valide(42.5), validerQuantiteG(" 42,5 "))
        assertEquals(ResultatQuantite.Valide(42.5), validerQuantiteG("42.5"))
    }

    @Test
    fun `valider une quantité vide donne l'erreur VIDE`() {
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.VIDE), validerQuantiteG(""))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.VIDE), validerQuantiteG("   "))
    }

    @Test
    fun `valider une quantité non numérique donne l'erreur NON_NUMERIQUE`() {
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE), validerQuantiteG("abc"))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE), validerQuantiteG("12 g"))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE), validerQuantiteG("NaN"))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE), validerQuantiteG("Infinity"))
    }

    @Test
    fun `valider une quantité nulle ou négative donne l'erreur NON_POSITIVE`() {
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_POSITIVE), validerQuantiteG("0"))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_POSITIVE), validerQuantiteG("-5"))
    }

    @Test
    fun `créer une entrée avec une quantité nulle ou négative est refusé`() {
        assertThrows(IllegalArgumentException::class.java) {
            creerEntree(jour, Creneau.DINER, banane, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            creerEntree(jour, Creneau.DINER, banane, -10.0)
        }
    }

    @Test
    fun `la journée de 23 h 59 est le jour en cours et celle de 00 h 01 le jour suivant`() {
        assertEquals(LocalDate.of(2026, 12, 27), journeeDe(LocalDateTime.of(2026, 12, 27, 23, 59)))
        assertEquals(LocalDate.of(2026, 12, 28), journeeDe(LocalDateTime.of(2026, 12, 28, 0, 1)))
    }

    @Test
    fun `une journée regroupe ses entrées par créneau et totalise chaque créneau`() {
        val dejeuner1 = creerEntree(jour, Creneau.DEJEUNER, banane, 100.0)
        val dejeuner2 = creerEntree(jour, Creneau.DEJEUNER, banane, 50.0)
        val diner = creerEntree(jour, Creneau.DINER, banane, 200.0)
        val journee = Journee(jour, listOf(dejeuner1, dejeuner2, diner))

        assertEquals(listOf(dejeuner1, dejeuner2), journee.entreesDuCreneau(Creneau.DEJEUNER))
        assertEquals(131.4, journee.totalDuCreneau(Creneau.DEJEUNER).kcal!!, 1e-9)
        assertEquals(175.2, journee.totalDuCreneau(Creneau.DINER).kcal!!, 1e-9)
        assertEquals(0.0, journee.totalDuCreneau(Creneau.PETIT_DEJEUNER).kcal!!, 0.0)
    }

    @Test
    fun `33 cl de soda donnent les apports de 330 g`() {
        val soda = banane.copy(
            id = "off:5449000000996",
            nom = "Soda au cola",
            nomNormalise = "soda au cola",
            categorie = "Boissons, Boissons gazeuses, Sodas",
            kcal = 42.0,
            proteines = 0.0,
            glucides = 10.6,
            lipides = 0.0,
            liquide = true,
        )
        val entree = creerEntree(jour, Creneau.DEJEUNER, soda, 330.0, Unite.CL)

        val apport = apport(entree)

        assertEquals(Unite.CL, entree.unite)
        assertEquals(330.0, entree.quantiteG, 0.0)
        assertEquals(33.0, quantiteDansUnite(entree), 1e-9)
        assertEquals(138.6, apport.kcal!!, 1e-9)
        assertEquals(34.98, apport.glucides!!, 1e-9)
    }

    @Test
    fun `valider une quantité en centilitres la convertit en grammes`() {
        assertEquals(ResultatQuantite.Valide(330.0), validerQuantite("33", Unite.CL))
        assertEquals(ResultatQuantite.Valide(125.0), validerQuantite(" 12,5 ", Unite.CL))
        assertEquals(ResultatQuantite.Valide(150.0), validerQuantite("150", Unite.G))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.VIDE), validerQuantite("", Unite.CL))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_NUMERIQUE), validerQuantite("abc", Unite.CL))
        assertEquals(ResultatQuantite.Invalide(ErreurQuantite.NON_POSITIVE), validerQuantite("0", Unite.CL))
    }

    @Test
    fun `quantiteDansUnite exprime l'entrée dans son unité`() {
        val enG = creerEntree(jour, Creneau.DINER, banane, 150.0)
        val enCl = creerEntree(jour, Creneau.DINER, banane.copy(liquide = true), 330.0, Unite.CL)

        assertEquals(Unite.G, enG.unite)
        assertEquals(150.0, quantiteDansUnite(enG), 0.0)
        assertEquals(33.0, quantiteDansUnite(enCl), 1e-9)
    }

    @Test
    fun `un aliment solide ne peut pas être saisi en centilitres`() {
        assertThrows(IllegalArgumentException::class.java) {
            creerEntree(jour, Creneau.DINER, banane, 330.0, Unite.CL)
        }
    }
}
