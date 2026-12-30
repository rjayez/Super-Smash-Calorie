package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjectifsMacrosTest {
    private val homme = Profil(
        sexe = Sexe.HOMME,
        age = 35,
        tailleCm = 175.0,
        poidsKg = 80.0,
        activite = NiveauActivite.LEGERE,
    )

    @Test
    fun `le test de référence donne 96 g de protéines, 88 g de lipides et 235 g de glucides`() {
        assertEquals(2120, objectifCalorique(homme))

        assertEquals(
            ObjectifsMacros(proteines = 96, lipides = 88, glucides = 235),
            objectifsMacros(homme),
        )
    }

    @Test
    fun `les protéines au-dessus de 20 pour cent sont plafonnées et les glucides restent à 40 pour cent ou plus`() {
        val lourd = homme.copy(poidsKg = 105.0)
        val objectif = objectifCalorique(lourd)
        val objectifs = objectifsMacros(lourd)

        // Sans garde-fou : 126 g de protéines = 504 kcal, soit plus de 20 % de 2464 kcal.
        assertEquals(2464, objectif)
        assertEquals(ObjectifsMacros(proteines = 123, lipides = 103, glucides = 262), objectifs)
        assertTrue(objectifs.proteines * 4 <= objectif * 0.20 + 0.5)
        assertTrue(objectifs.glucides * 4 >= objectif * 0.40)
    }

    @Test
    fun `des glucides sous 40 pour cent déclenchent le garde-fou et remontent à 40 pour cent ou plus`() {
        val tresLourd = homme.copy(poidsKg = 140.0)
        val objectif = objectifCalorique(tresLourd)
        val objectifs = objectifsMacros(tresLourd)

        assertEquals(2945, objectif)
        assertEquals(ObjectifsMacros(proteines = 147, lipides = 123, glucides = 313), objectifs)
        assertTrue(objectifs.proteines * 4 <= objectif * 0.20 + 0.5)
        assertTrue(objectifs.glucides * 4 >= objectif * 0.40)
    }
}
