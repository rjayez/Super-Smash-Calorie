package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PortionParDefautTest {
    private fun aliment(categorie: String?): Aliment = Aliment(
        id = "ciqual:9811",
        source = Source.CIQUAL,
        nom = "Pâtes sèches, standard, cuites, sans sel ajouté",
        nomNormalise = "pates seches, standard, cuites, sans sel ajoute",
        marque = null,
        codeBarres = null,
        categorie = categorie,
        kcal = 167.0,
        proteines = 6.1,
        glucides = 31.4,
        lipides = 1.1,
    )

    @Test
    fun `chaque portion de la table a un nom et des grammes strictement positifs`() {
        assertTrue(tablePortionsParDefaut.isNotEmpty())
        tablePortionsParDefaut.forEach { (categorie, portion) ->
            assertEquals(categorie, normaliser(categorie))
            assertTrue(portion.nom.isNotBlank())
            assertTrue(portion.grammes.isFinite() && portion.grammes > 0.0)
        }
    }

    @Test
    fun `un aliment de catégorie connue propose sa portion par défaut`() {
        val portion = portionParDefaut(aliment("pâtes, riz et céréales"))

        assertEquals(PortionParDefaut("1 bol", 250.0), portion)
    }

    @Test
    fun `la catégorie est reconnue sans tenir compte des accents ni des majuscules`() {
        val portion = portionParDefaut(aliment("LÉGUMES"))

        assertEquals(PortionParDefaut("1 portion de légumes", 200.0), portion)
    }

    @Test
    fun `les fruits, les charcuteries et les boissons alcoolisées ont leur portion dédiée`() {
        assertEquals(PortionParDefaut("1 fruit", 120.0), portionParDefaut(aliment("fruits")))
        assertEquals(PortionParDefaut("1 portion", 50.0), portionParDefaut(aliment("charcuteries")))
        assertEquals(PortionParDefaut("1 bière", 330.0), portionParDefaut(aliment("bières")))
        assertEquals(PortionParDefaut("1 verre de vin", 150.0), portionParDefaut(aliment("vins")))
        assertEquals(PortionParDefaut("1 verre", 150.0), portionParDefaut(aliment("boisson alcoolisées")))
    }

    @Test
    fun `une catégorie hiérarchique Open Food Facts trouve sa portion par un segment`() {
        val portion = portionParDefaut(aliment("Snacks, Snacks sucrés, Biscuits et gâteaux"))

        assertEquals(PortionParDefaut("1 portion", 30.0), portion)
    }

    @Test
    fun `un aliment sans catégorie n'a pas de portion par défaut`() {
        assertNull(portionParDefaut(aliment(null)))
    }

    @Test
    fun `un aliment de catégorie inconnue n'a pas de portion par défaut`() {
        assertNull(portionParDefaut(aliment("catégorie inconnue")))
        assertNull(portionParDefaut(aliment("en:mystery-food")))
    }

    @Test
    fun `chaque règle du mapping vise une clé de la table`() {
        assertTrue(reglesSegments.isNotEmpty())
        reglesSegments.forEach { regle ->
            assertTrue("clé absente de la table : ${regle.cle}", tablePortionsParDefaut.containsKey(regle.cle))
            assertEquals(regle.cle, normaliser(regle.cle))
        }
    }

    @Test
    fun `le segment le plus spécifique d'une catégorie Open Food Facts gagne`() {
        assertEquals(
            PortionParDefaut("1 bière", 330.0),
            portionParDefaut(aliment("Boissons, Boissons alcoolisées, Bières")),
        )
        assertEquals(
            PortionParDefaut("1 verre de vin", 150.0),
            portionParDefaut(aliment("Boissons, Boissons alcoolisées, Vins, Vins français, Bordeaux")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 50.0),
            portionParDefaut(aliment("Viandes et dérivés, Viandes, Charcuteries, Jambons, Jambons blancs")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 125.0),
            portionParDefaut(aliment("Viandes et dérivés, Viandes, Poulet et dérivés, Volailles, Poulets, Filets de poulet")),
        )
        assertEquals(
            PortionParDefaut("1 part", 100.0),
            portionParDefaut(aliment("Snacks, Snacks sucrés, Biscuits et gâteaux, Gâteaux, Donuts")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 125.0),
            portionParDefaut(aliment("Produits de la mer, Poissons et dérivés, Poissons, Saumons, Poissons fumés, Saumons fumés")),
        )
        assertEquals(
            PortionParDefaut("1 bol", 250.0),
            portionParDefaut(aliment("Aliments et boissons à base de végétaux, Aliments d'origine végétale, Céréales et pommes de terre, Pâtes alimentaires")),
        )
    }

    @Test
    fun `les mots-clés français et anglais reconnaissent les catégories Open Food Facts`() {
        assertEquals(
            PortionParDefaut("1 portion", 30.0),
            portionParDefaut(aliment("en:cheeses")),
        )
        assertEquals(
            PortionParDefaut("1 pot", 125.0),
            portionParDefaut(aliment("Dairies, Fermented foods, Fermented milk products")),
        )
        assertEquals(
            PortionParDefaut("1 pot", 125.0),
            portionParDefaut(aliment("Desserts lactés au chocolat")),
        )
        assertEquals(
            PortionParDefaut("1 cuillère à soupe", 10.0),
            portionParDefaut(aliment("en:extra-virgin-olive-oils")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 30.0),
            portionParDefaut(aliment("en:shortbread-cookies")),
        )
        assertEquals(
            PortionParDefaut("1 pièce", 60.0),
            portionParDefaut(aliment("Snacks, Snacks sucrés, Viennoiseries, Pains au chocolat")),
        )
        assertEquals(
            PortionParDefaut("1 bol", 250.0),
            portionParDefaut(aliment("Riz au lait")),
        )
        assertEquals(
            PortionParDefaut("1 portion de légumes", 200.0),
            portionParDefaut(aliment("Aliments à base de fruits et de légumes, Haricots verts fins")),
        )
        assertEquals(
            PortionParDefaut("1 verre", 200.0),
            portionParDefaut(aliment("Boissons, Boissons aux fruits, Jus de pomme")),
        )
        assertEquals(
            PortionParDefaut("1 fruit", 120.0),
            portionParDefaut(aliment("Fruits et produits dérivés, Pommes")),
        )
    }

    @Test
    fun `les segments fourre-tout sont ignorés`() {
        assertNull(portionParDefaut(aliment(" , ")))
        assertNull(portionParDefaut(aliment("Aliments et boissons à base de végétaux, Aliments d'origine végétale")))
        assertNull(portionParDefaut(aliment("Produits laitiers")))
        assertNull(portionParDefaut(aliment("Matières grasses")))
        assertNull(portionParDefaut(aliment("Poissons et viandes et oeufs")))
        assertNull(portionParDefaut(aliment("Fruits et légumes")))
    }

    @Test
    fun `les cas ambigus prennent la bonne portion`() {
        assertEquals(
            PortionParDefaut("1 cuillère à soupe", 15.0),
            portionParDefaut(aliment("Condiments, Vinaigres, Vinaigres de vin, Vinaigres de vins blancs")),
        )
        assertEquals(
            PortionParDefaut("1 fruit", 120.0),
            portionParDefaut(aliment("Fruits et produits dérivés, Salades de fruits")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 125.0),
            portionParDefaut(aliment("Produits de la mer, Salades de fruits de mer")),
        )
        assertEquals(
            PortionParDefaut("1 portion", 50.0),
            portionParDefaut(aliment("Viandes et dérivés, Charcuteries, Lard gras")),
        )
    }
}
