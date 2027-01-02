package fr.rjayez.supersmashcalorie.domain

import java.io.File
import java.security.MessageDigest
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.LocalDate
import java.util.zip.GZIPInputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test

class BaseAlimentsContratTest {
    private lateinit var connexion: Connection

    companion object {
        private lateinit var base: File

        @JvmStatic
        @BeforeClass
        fun extraireBase() {
            val archive = File("../app/src/main/assets/aliments.db.gz")
            assertTrue("Base absente : lancer tools/build_food_db.py", archive.exists())
            base = File.createTempFile("aliments", ".db")
            base.deleteOnExit()
            GZIPInputStream(archive.inputStream()).use { entree ->
                base.outputStream().use { sortie -> entree.copyTo(sortie) }
            }
        }
    }

    @Before
    fun ouvrirBase() {
        connexion = DriverManager.getConnection("jdbc:sqlite:${base.absolutePath}")
    }

    @After
    fun fermerBase() {
        connexion.close()
    }

    private fun trouver(id: String): Aliment? {
        val requete = """
            SELECT id, source, nom, nom_normalise, marque, code_barres, categorie,
                   kcal, proteines, glucides, lipides, liquide
            FROM aliment
            WHERE id = ?
        """.trimIndent()
        connexion.prepareStatement(requete).use { instruction ->
            instruction.setString(1, id)
            instruction.executeQuery().use { curseur ->
                if (!curseur.next()) return null
                return curseur.toAliment()
            }
        }
    }

    private fun rechercher(requete: String): List<Aliment> {
        val termes = normaliser(requete).split(' ').filter { it.isNotEmpty() }
        if (termes.isEmpty()) return emptyList()
        val where = termes.joinToString(" AND ") { "nom_normalise LIKE ?" }
        val requeteSql = """
            SELECT id, source, nom, nom_normalise, marque, code_barres, categorie,
                   kcal, proteines, glucides, lipides, liquide
            FROM aliment
            WHERE $where
        """.trimIndent()
        val aliments = mutableListOf<Aliment>()
        connexion.prepareStatement(requeteSql).use { instruction ->
            termes.forEachIndexed { index, terme -> instruction.setString(index + 1, "%$terme%") }
            instruction.executeQuery().use { curseur ->
                while (curseur.next()) aliments += curseur.toAliment()
            }
        }
        return rechercherAliments(aliments, requete)
    }

    private fun ResultSet.toAliment(): Aliment = Aliment(
        id = getString("id"),
        source = Source.valueOf(getString("source")),
        nom = getString("nom"),
        nomNormalise = getString("nom_normalise"),
        marque = getString("marque"),
        codeBarres = getString("code_barres"),
        categorie = getString("categorie"),
        kcal = valeur("kcal"),
        proteines = valeur("proteines"),
        glucides = valeur("glucides"),
        lipides = valeur("lipides"),
        liquide = getInt("liquide") != 0,
    )

    private fun ResultSet.valeur(colonne: String): Double? =
        getDouble(colonne).takeUnless { wasNull() }

    private fun compter(requete: String): Int =
        connexion.createStatement().use { instruction ->
            instruction.executeQuery(requete).use { curseur ->
                curseur.next()
                curseur.getInt(1)
            }
        }

    private fun identifiantParCategorie(categorie: String): String =
        connexion.prepareStatement(
            "SELECT id FROM aliment WHERE source = 'CIQUAL' AND categorie = ? LIMIT 1",
        ).use { instruction ->
            instruction.setString(1, categorie)
            instruction.executeQuery().use { curseur ->
                assertTrue(curseur.next())
                curseur.getString(1)
            }
        }

    @Test
    fun `la version embarquée est l'empreinte SHA-256 de la base livrée`() {
        val version = File("../app/src/main/assets/aliments.db.version")
        assertTrue("Version absente : lancer tools/build_food_db.py", version.exists())
        val empreinte = MessageDigest.getInstance("SHA-256")
            .digest(base.readBytes())
            .joinToString("") { "%02x".format(it) }

        assertEquals(empreinte, version.readText().trim())
    }

    @Test
    fun `chaque identifiant suit le schéma stable ciqual ou off`() {
        val invalides = compter(
            """
            SELECT COUNT(*) FROM aliment
            WHERE (source = 'CIQUAL' AND id NOT LIKE 'ciqual:%')
               OR (source = 'OPEN_FOOD_FACTS' AND (code_barres IS NULL OR id <> 'off:' || code_barres))
            """.trimIndent(),
        )

        assertEquals(0, invalides)
    }

    @Test
    fun `la base marque les aliments liquides et les solides`() {
        val eau = trouver(identifiantParCategorie("eaux"))!!
        val boisson = trouver(identifiantParCategorie("boissons sans alcool"))!!

        assertTrue(eau.liquide)
        assertTrue(boisson.liquide)
        assertFalse(trouver("ciqual:13005")!!.liquide)
        assertTrue(compter("SELECT COUNT(*) FROM aliment WHERE source = 'OPEN_FOOD_FACTS' AND liquide = 1") > 0)
    }

    @Test
    fun `les cinq aliments Ciqual connus ont les valeurs de la table`() {
        val attendus = listOf(
            Aliment(
                id = "ciqual:22010",
                source = Source.CIQUAL,
                nom = "Oeuf dur",
                nomNormalise = "oeuf dur",
                marque = null,
                codeBarres = null,
                categorie = "oeufs",
                kcal = 134.0,
                proteines = 13.5,
                glucides = 0.52,
                lipides = 8.62,
            ),
            Aliment(
                id = "ciqual:9104",
                source = Source.CIQUAL,
                nom = "Riz blanc, cuit, sans sel ajouté",
                nomNormalise = "riz blanc, cuit, sans sel ajoute",
                marque = null,
                codeBarres = null,
                categorie = "pâtes, riz et céréales",
                kcal = 155.0,
                proteines = 3.15,
                glucides = 33.2,
                lipides = 0.7,
            ),
            Aliment(
                id = "ciqual:36018",
                source = Source.CIQUAL,
                nom = "Poulet, filet sans peau grillé/poêlé",
                nomNormalise = "poulet, filet sans peau grille/poele",
                marque = null,
                codeBarres = null,
                categorie = "viandes cuites",
                kcal = 141.0,
                proteines = 30.1,
                glucides = 0.0,
                lipides = 2.0,
            ),
            Aliment(
                id = "ciqual:9811",
                source = Source.CIQUAL,
                nom = "Pâtes sèches, standard, cuites, sans sel ajouté",
                nomNormalise = "pates seches, standard, cuites, sans sel ajoute",
                marque = null,
                codeBarres = null,
                categorie = "pâtes, riz et céréales",
                kcal = 167.0,
                proteines = 6.1,
                glucides = 31.4,
                lipides = 1.1,
            ),
            Aliment(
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
            ),
        )

        attendus.forEach { attendu ->
            assertEquals(attendu, trouver(attendu.id))
        }
    }

    @Test
    fun `une valeur absente de Ciqual est inconnue et jamais zéro`() {
        val aliment = trouver("ciqual:25035")

        assertNotNull(aliment)
        assertEquals("Sauté d'agneau au curry, préemballé", aliment!!.nom)
        assertNull(aliment.kcal)
        assertNull(aliment.glucides)
        assertEquals(10.5, aliment.proteines)
        assertEquals(13.9, aliment.lipides)
    }

    @Test
    fun `ajouter 150 g de banane Ciqual donne les kcal et macros attendues pour 150 g`() {
        val banane = trouver("ciqual:13005")!!
        val entree = creerEntree(LocalDate.of(2026, 12, 27), Creneau.COLLATION, banane, 150.0)

        val apport = apport(entree)

        assertEquals(131.4, apport.kcal!!, 1e-9)
        assertEquals(1.59, apport.proteines!!, 1e-9)
        assertEquals(29.55, apport.glucides!!, 1e-9)
        assertNull(apport.lipides)
        assertNull(entree.lipidesPour100g)
    }

    @Test
    fun `la recherche yaourt nature donne les Ciqual avant les produits de marque`() {
        val resultats = rechercher("Yaourt nature")

        val premierProduit = resultats.indexOfFirst { it.source == Source.OPEN_FOOD_FACTS }
        assertTrue(premierProduit > 0)
        assertTrue(resultats.take(premierProduit).all { it.source == Source.CIQUAL })
        assertTrue(resultats.drop(premierProduit).all { it.source == Source.OPEN_FOOD_FACTS })

        val ordreLibre = rechercher("nature yaourt")
        assertEquals(resultats.map { it.id }, ordreLibre.map { it.id })
        val avecAccents = rechercher("yaourt à la grecque nature").map { it.id }
        val sansAccents = rechercher("yaourt a la grecque nature").map { it.id }
        assertEquals(avecAccents, sansAccents)
        assertTrue(avecAccents.isNotEmpty())
    }

    @Test
    fun `la table contient les 3484 aliments Ciqual`() {
        assertEquals(3484, compter("SELECT COUNT(*) FROM aliment WHERE source = 'CIQUAL'"))
    }

    @Test
    fun `chaque aliment porte sa source et les produits ont marque et code-barres`() {
        val sources = mutableSetOf<String>()
        connexion.createStatement().use { instruction ->
            instruction.executeQuery("SELECT DISTINCT source FROM aliment").use { curseur ->
                while (curseur.next()) sources += curseur.getString(1)
            }
        }
        assertEquals(setOf("CIQUAL", "OPEN_FOOD_FACTS"), sources)
        assertTrue(compter("SELECT COUNT(*) FROM aliment WHERE source = 'OPEN_FOOD_FACTS'") > 0)

        val produit = connexion.createStatement().use { instruction ->
            instruction.executeQuery(
                """
                SELECT id, nom, nom_normalise, marque, code_barres, kcal, proteines, glucides, lipides
                FROM aliment
                WHERE source = 'OPEN_FOOD_FACTS' AND marque <> '' AND code_barres IS NOT NULL
                LIMIT 1
                """.trimIndent(),
            ).use { curseur ->
                assertTrue(curseur.next())
                Aliment(
                    id = curseur.getString("id"),
                    source = Source.OPEN_FOOD_FACTS,
                    nom = curseur.getString("nom"),
                    nomNormalise = curseur.getString("nom_normalise"),
                    marque = curseur.getString("marque"),
                    codeBarres = curseur.getString("code_barres"),
                    categorie = null,
                    kcal = curseur.valeur("kcal"),
                    proteines = curseur.valeur("proteines"),
                    glucides = curseur.valeur("glucides"),
                    lipides = curseur.valeur("lipides"),
                )
            }
        }

        assertTrue(produit.id.startsWith("off:"))
        assertTrue(produit.nom.isNotBlank())
        assertTrue(produit.nomNormalise.isNotBlank())
        assertNotNull(produit.marque)
        assertNotNull(produit.codeBarres)
        assertNotNull(produit.kcal)
        assertNotNull(produit.proteines)
        assertNotNull(produit.glucides)
        assertNotNull(produit.lipides)
    }
}
