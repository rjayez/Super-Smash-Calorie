package fr.rjayez.supersmashcalorie.app.data.aliments

import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Source
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAlimentRepositoryTest {
    @Test
    fun `la conversion préserve une valeur inconnue sans la remplacer par zéro`() {
        val aliment = rowToAliment(
            id = "ciqual:25035",
            source = "CIQUAL",
            nom = "Sauté d'agneau au curry, préemballé",
            nomNormalise = "saute d'agneau au curry, preemballe",
            marque = null,
            codeBarres = null,
            categorie = "plats composés",
            kcal = null,
            proteines = 10.5,
            glucides = null,
            lipides = 13.9,
        )

        assertEquals(
            Aliment(
                id = "ciqual:25035",
                source = Source.CIQUAL,
                nom = "Sauté d'agneau au curry, préemballé",
                nomNormalise = "saute d'agneau au curry, preemballe",
                marque = null,
                codeBarres = null,
                categorie = "plats composés",
                kcal = null,
                proteines = 10.5,
                glucides = null,
                lipides = 13.9,
            ),
            aliment,
        )
        assertNull(aliment.kcal)
        assertNull(aliment.glucides)
        assertFalse(aliment.liquide)
    }

    @Test
    fun `la conversion lit l'indicateur liquide`() {
        val aliment = rowToAliment(
            id = "off:5449000000996",
            source = "OPEN_FOOD_FACTS",
            nom = "Soda au cola",
            nomNormalise = "soda au cola",
            marque = "Marque",
            codeBarres = "5449000000996",
            categorie = "Boissons, Boissons gazeuses, Sodas",
            kcal = 42.0,
            proteines = 0.0,
            glucides = 10.6,
            lipides = 0.0,
            liquide = true,
        )

        assertTrue(aliment.liquide)
        assertEquals(42.0, aliment.kcal!!, 0.0)
    }

    @Test
    fun `la conversion lit la source, la marque et le code-barres d'un produit`() {
        val aliment = rowToAliment(
            id = "off:3017620422003",
            source = "OPEN_FOOD_FACTS",
            nom = "Pâte à tartiner aux noisettes",
            nomNormalise = "pate a tartiner aux noisettes",
            marque = "Ferrero",
            codeBarres = "3017620422003",
            categorie = "Pâtes à tartiner",
            kcal = 539.0,
            proteines = 6.3,
            glucides = 57.5,
            lipides = 30.9,
        )

        assertEquals(Source.OPEN_FOOD_FACTS, aliment.source)
        assertEquals("Ferrero", aliment.marque)
        assertEquals("3017620422003", aliment.codeBarres)
        assertEquals(539.0, aliment.kcal!!, 0.0)
        assertEquals(6.3, aliment.proteines!!, 0.0)
        assertEquals(57.5, aliment.glucides!!, 0.0)
        assertEquals(30.9, aliment.lipides!!, 0.0)
    }

    @Test
    fun `une source inconnue est refusée`() {
        assertThrows(IllegalArgumentException::class.java) {
            rowToAliment(
                id = "x:1",
                source = "UNKNOWN",
                nom = "Aliment",
                nomNormalise = "aliment",
                marque = null,
                codeBarres = null,
                categorie = null,
                kcal = null,
                proteines = null,
                glucides = null,
                lipides = null,
            )
        }
    }
}
