package fr.rjayez.supersmashcalorie.domain

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RechercheAlimentsTest {
    @Test
    fun `la normalisation du domaine correspond au fichier de référence`() {
        val texte = File("../tools/normalisation_reference.json").readText(Charsets.UTF_8)
        val paires = texte.lineSequence().mapNotNull { ligne ->
            val entree = Regex(""""entree":\s*"([^"]*)"""").find(ligne)?.groupValues?.get(1)
            val normalise = Regex(""""normalise":\s*"([^"]*)"""").find(ligne)?.groupValues?.get(1)
            if (entree != null && normalise != null) entree to normalise else null
        }.toList()

        assertTrue(paires.size >= 5)
        paires.forEach { (entree, normalise) ->
            assertEquals(normalise, normaliser(entree))
        }
        assertEquals("", normaliser("   "))
        assertEquals("yaourt nature", normaliser("Yaourt\u00a0nature"))
    }

    @Test
    fun `la recherche ignore les accents et l'ordre des mots`() {
        val aliments = listOf(yaourtCiqual(nom = "Yaourt nature"))

        assertEquals(listOf("ciqual:1"), rechercherAliments(aliments, "yaourt nature").map { it.id })
        assertEquals(listOf("ciqual:1"), rechercherAliments(aliments, "YAOURT NATURE").map { it.id })
        assertEquals(listOf("ciqual:1"), rechercherAliments(aliments, "nature yaourt").map { it.id })
        assertEquals(
            listOf("ciqual:1"),
            rechercherAliments(listOf(yaourtCiqual(nom = "Yaourt à la grecque nature")), "yaourt nature grecque")
                .map { it.id },
        )
    }

    @Test
    fun `tous les mots de la requête doivent correspondre`() {
        val aliments = listOf(
            yaourtCiqual(nom = "Yaourt nature"),
            produitOff(nom = "Yaourt nature sucré", marque = "Danone"),
        )

        val resultats = rechercherAliments(aliments, "yaourt chocolat")

        assertTrue(resultats.isEmpty())
    }

    @Test
    fun `une requête vide ne retourne aucun résultat`() {
        val aliments = listOf(yaourtCiqual(nom = "Yaourt nature"))

        assertTrue(rechercherAliments(aliments, "").isEmpty())
        assertTrue(rechercherAliments(aliments, "   ").isEmpty())
    }

    @Test
    fun `la recherche bornée garde les meilleurs résultats`() {
        val aliments = sequenceOf(
            yaourtCiqual(id = "ciqual:3", nom = "Yaourt au lait de brebis, nature"),
            yaourtCiqual(id = "ciqual:2", nom = "Yaourt nature sucré"),
            yaourtCiqual(id = "ciqual:1", nom = "Yaourt nature"),
            produitOff(id = "off:1", nom = "Yaourt nature", marque = "Danone"),
            yaourtCiqual(id = "ciqual:4", nom = "Pain complet"),
        )

        val resultats = rechercherAliments(aliments, "yaourt nature", limite = 2)

        assertEquals(listOf("ciqual:1", "ciqual:2"), resultats.map { it.id })
    }

    @Test
    fun `la recherche bornée gère une requête vide et une limite non positive`() {
        val aliments = sequenceOf(yaourtCiqual(nom = "Yaourt nature"))

        assertTrue(rechercherAliments(aliments, "", 10).isEmpty())
        assertTrue(rechercherAliments(aliments, "   ", 10).isEmpty())
        assertTrue(rechercherAliments(aliments, "yaourt", 0).isEmpty())
        assertTrue(rechercherAliments(aliments, "yaourt", -1).isEmpty())
    }

    @Test
    fun `la recherche bornée supporte un grand volume de correspondances`() {
        val aliments = sequence {
            repeat(100_000) { index ->
                yield(
                    yaourtCiqual(
                        id = "ciqual:${index.toString().padStart(6, '0')}",
                        nom = "Yaourt nature numéro $index",
                    )
                )
            }
        }

        val resultats = rechercherAliments(aliments, "yaourt nature", limite = 50)

        assertEquals(50, resultats.size)
    }

    @Test
    fun `la recherche bornée retourne tous les résultats quand la limite est plus grande`() {
        val aliments = sequenceOf(
            yaourtCiqual(id = "ciqual:1", nom = "Yaourt nature"),
            produitOff(id = "off:1", nom = "Yaourt nature", marque = "Danone"),
        )

        val resultats = rechercherAliments(aliments, "yaourt", limite = 10)

        assertEquals(listOf("ciqual:1", "off:1"), resultats.map { it.id })
    }

    @Test
    fun `les aliments Ciqual arrivent avant les produits de marque`() {
        val aliments = listOf(
            produitOff(nom = "Yaourt nature", marque = "Danone"),
            yaourtCiqual(nom = "Yaourt ou lait fermenté, nature"),
        )

        val resultats = rechercherAliments(aliments, "yaourt nature")

        assertEquals(listOf("ciqual:1", "off:1"), resultats.map { it.id })
    }

    @Test
    fun `la pertinence classe le nom exact puis le préfixe puis le reste`() {
        val aliments = listOf(
            yaourtCiqual(id = "ciqual:3", nom = "Yaourt au lait de brebis, nature"),
            yaourtCiqual(id = "ciqual:2", nom = "Yaourt nature sucré"),
            yaourtCiqual(id = "ciqual:1", nom = "Yaourt nature"),
        )

        val resultats = rechercherAliments(aliments, "yaourt nature")
        val ordreLibre = rechercherAliments(aliments, "nature yaourt")

        assertEquals(listOf("ciqual:1", "ciqual:2", "ciqual:3"), resultats.map { it.id })
        assertEquals(resultats.map { it.id }, ordreLibre.map { it.id })
    }

    @Test
    fun `à pertinence égale le nom le plus court passe avant`() {
        val aliments = listOf(
            yaourtCiqual(id = "ciqual:2", nom = "Yaourt nature au lait entier"),
            yaourtCiqual(id = "ciqual:1", nom = "Yaourt nature bio"),
        )

        val resultats = rechercherAliments(aliments, "yaourt nature")

        assertEquals(listOf("ciqual:1", "ciqual:2"), resultats.map { it.id })
    }

    @Test
    fun `une valeur kcal inconnue reste inconnue dans les résultats`() {
        val aliment = yaourtCiqual(nom = "Yaourt nature", kcal = null)

        val resultat = rechercherAliments(listOf(aliment), "yaourt")

        assertEquals(listOf(aliment), resultat)
    }

    private fun yaourtCiqual(id: String = "ciqual:1", nom: String, kcal: Double? = 50.0): Aliment =
        Aliment(
            id = id,
            source = Source.CIQUAL,
            nom = nom,
            nomNormalise = normaliser(nom),
            marque = null,
            codeBarres = null,
            categorie = "produits laitiers",
            kcal = kcal,
            proteines = 4.0,
            glucides = 5.0,
            lipides = 2.0,
        )

    private fun produitOff(id: String = "off:1", nom: String, marque: String): Aliment =
        Aliment(
            id = id,
            source = Source.OPEN_FOOD_FACTS,
            nom = nom,
            nomNormalise = normaliser(nom),
            marque = marque,
            codeBarres = "3017620422003",
            categorie = null,
            kcal = 45.0,
            proteines = 4.0,
            glucides = 5.0,
            lipides = 2.0,
        )
}
