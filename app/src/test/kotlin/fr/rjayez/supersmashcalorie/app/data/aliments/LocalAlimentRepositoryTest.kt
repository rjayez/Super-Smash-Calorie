package fr.rjayez.supersmashcalorie.app.data.aliments

import fr.rjayez.supersmashcalorie.app.data.journal.PortionPersonnelleDao
import fr.rjayez.supersmashcalorie.app.data.journal.PortionPersonnelleEntity
import fr.rjayez.supersmashcalorie.app.data.journal.toPortionPersonnelle
import fr.rjayez.supersmashcalorie.app.data.journal.toPortionPersonnelleEntity
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Source
import java.io.File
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

    @Test
    fun `sans portion personnelle le dépôt retourne null`() {
        val repository = LocalAlimentRepository(File("aliments-test.db"), FakePortionDao())

        assertNull(repository.portionPersonnelle("ciqual:9811"))
    }

    @Test
    fun `le dépôt enregistre puis relit une portion personnelle pour un aliment`() {
        val dao = FakePortionDao()
        val repository = LocalAlimentRepository(File("aliments-test.db"), dao)
        val portion = PortionPersonnelle("ciqual:9811", "mon bol de pâtes", 280.0)

        repository.enregistrerPortionPersonnelle(portion)

        assertEquals(portion, repository.portionPersonnelle("ciqual:9811"))
        assertTrue(dao.enregistrees.single().let { it.alimentId == portion.alimentId && it.grammes == portion.grammes })
    }

    @Test
    fun `enregistrer une portion personnelle remplace celle du même aliment`() {
        val dao = FakePortionDao()
        val repository = LocalAlimentRepository(File("aliments-test.db"), dao)
        val premiere = PortionPersonnelle("ciqual:9811", "mon bol", 280.0)
        val seconde = PortionPersonnelle("ciqual:9811", "grand bol", 300.0)

        repository.enregistrerPortionPersonnelle(premiere)
        repository.enregistrerPortionPersonnelle(seconde)

        assertEquals(seconde, repository.portionPersonnelle("ciqual:9811"))
        assertEquals(1, dao.entites.size)
    }

    @Test
    fun `la conversion préserve tous les champs de la portion personnelle`() {
        val portion = PortionPersonnelle("ciqual:9811", "mon bol de pâtes", 280.5)

        val entite = portion.toPortionPersonnelleEntity()
        val relue = entite.toPortionPersonnelle()

        assertEquals("ciqual:9811", entite.alimentId)
        assertEquals("mon bol de pâtes", entite.nom)
        assertEquals(280.5, entite.grammes, 0.0)
        assertEquals(portion, relue)
    }

    private class FakePortionDao : PortionPersonnelleDao {
        val entites = mutableMapOf<String, PortionPersonnelleEntity>()
        val enregistrees = mutableListOf<PortionPersonnelleEntity>()

        override fun portion(alimentId: String): PortionPersonnelleEntity? = entites[alimentId]

        override fun enregistrer(portion: PortionPersonnelleEntity) {
            entites[portion.alimentId] = portion
            enregistrees += portion
        }
    }
}
