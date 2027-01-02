package fr.rjayez.supersmashcalorie.app.data.aliments

import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ResultatAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.apport
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.creerEntreesCombinaison
import fr.rjayez.supersmashcalorie.domain.valeursPour100g
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.LocalDate
import java.util.zip.GZIPInputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MiseAJourBaseAlimentsTest {
    @get:Rule
    val folder = TemporaryFolder()

    @After
    fun makeFilesWritable() {
        folder.root.walkBottomUp().forEach { it.setWritable(true) }
    }

    /**
     * Données du domaine créées sur l'ancienne base puis relues dans la nouvelle.
     * La persistance Room de ces données est couverte par les tests instrumentés.
     */
    @Test
    fun `les données utilisateur existantes pointent vers les bons aliments après la mise à jour de la base livrée`() {
        val database = creerAncienneBase()
        File(database.parentFile, FOOD_DATABASE_VERSION_NAME).writeText("ancienne-version")
        val jour = LocalDate.of(2027, 1, 2)

        val bananeAvant = DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { connexion ->
            connexion.trouverAliment("ciqual:13005")!!
        }
        val entree = creerEntree(jour, Creneau.PETIT_DEJEUNER, bananeAvant, 150.0)
        val combinaison = Combinaison(
            nom = "Déjeuner",
            lignes = listOf(
                LigneCombinaison("ciqual:9811", "Pâtes", 200.0),
                LigneCombinaison("ciqual:36018", "Poulet", 150.0),
            ),
        )
        val recette = Recette(
            nom = "Omelette aux pâtes",
            ingredients = listOf(
                Ingredient("ciqual:22010", "Oeuf dur", 100.0),
                Ingredient("ciqual:9811", "Pâtes", 100.0),
            ),
            poidsCuitG = 200.0,
            nombreParts = 2,
        )
        val portion = PortionPersonnelle(alimentId = "ciqual:13005", nom = "Ma banane", grammes = 120.0)

        val preparation = DatabasePreparation(
            databaseFile = database,
            bundledVersion = { "nouvelle-version" },
            copyDatabase = { target -> nouvelleBase.copyTo(target, overwrite = true) },
        )
        assertFalse(preparation.isPrepared())

        preparation.prepare()

        assertTrue(preparation.isPrepared())

        DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { connexion ->
            val trouverAliment: (String) -> Aliment? = { id -> connexion.trouverAliment(id) }

            val bananeApres = trouverAliment(entree.alimentId)
            assertNotNull(bananeApres)
            assertEquals("Banane, chair sans peau, crue", bananeApres!!.nom)
            assertEquals(87.6, bananeApres.kcal!!, 0.0)
            assertEquals(120.0, apport(entree).kcal!!, 1e-9)
            assertEquals(0.6, apport(entree).lipides!!, 1e-9)

            val entrees = (creerEntreesCombinaison(jour, Creneau.DEJEUNER, combinaison, trouverAliment)
                as ResultatAjoutCombinaison.Valide).entrees
            assertEquals(listOf("ciqual:9811", "ciqual:36018"), entrees.map { it.alimentId })
            assertEquals(
                listOf(
                    "Pâtes sèches, standard, cuites, sans sel ajouté",
                    "Poulet, filet sans peau grillé/poêlé",
                ),
                entrees.map { it.alimentNom },
            )
            assertEquals(listOf(167.0, 141.0), entrees.map { it.kcalPour100g!! })

            assertTrue(recette.ingredients.all { trouverAliment(it.alimentId) != null })
            assertEquals(150.5, valeursPour100g(recette, trouverAliment).kcal!!, 1e-9)

            val alimentPortion = trouverAliment(portion.alimentId)
            assertNotNull(alimentPortion)
            assertEquals("Banane, chair sans peau, crue", alimentPortion!!.nom)
        }
    }

    private fun creerAncienneBase(): File {
        val fichier = File(folder.root, FOOD_DATABASE_NAME)
        DriverManager.getConnection("jdbc:sqlite:${fichier.absolutePath}").use { connexion ->
            connexion.createStatement().use { instruction ->
                instruction.executeUpdate(
                    """
                    CREATE TABLE aliment (
                        id TEXT PRIMARY KEY NOT NULL,
                        source TEXT NOT NULL,
                        nom TEXT NOT NULL,
                        nom_normalise TEXT NOT NULL,
                        marque TEXT,
                        code_barres TEXT,
                        categorie TEXT,
                        kcal REAL,
                        proteines REAL,
                        glucides REAL,
                        lipides REAL,
                        liquide INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
                instruction.executeUpdate(
                    """
                    INSERT INTO aliment (id, source, nom, nom_normalise, marque, code_barres,
                                         categorie, kcal, proteines, glucides, lipides, liquide) VALUES
                        ('ciqual:13005', 'CIQUAL', 'Banane, chair sans peau, crue', 'banane, chair sans peau, crue', NULL, NULL, 'fruits', 80.0, 1.0, 18.0, 0.4, 0),
                        ('ciqual:9811', 'CIQUAL', 'Pâtes sèches, standard, cuites, sans sel ajouté', 'pates seches, standard, cuites, sans sel ajoute', NULL, NULL, 'pâtes, riz et céréales', 150.0, 5.0, 28.0, 0.5, 0),
                        ('ciqual:36018', 'CIQUAL', 'Poulet, filet sans peau grillé/poêlé', 'poulet, filet sans peau grille/poele', NULL, NULL, 'viandes cuites', 140.0, 29.0, 0.0, 2.0, 0),
                        ('ciqual:22010', 'CIQUAL', 'Oeuf dur', 'oeuf dur', NULL, NULL, 'oeufs', 130.0, 13.0, 0.5, 8.0, 0)
                    """.trimIndent(),
                )
            }
        }
        return fichier
    }

    private fun Connection.trouverAliment(id: String): Aliment? =
        prepareStatement(
            "SELECT id, source, nom, nom_normalise, marque, code_barres, categorie, " +
                "kcal, proteines, glucides, lipides, liquide FROM aliment WHERE id = ?",
        ).use { requete ->
            requete.setString(1, id)
            requete.executeQuery().use { curseur ->
                if (!curseur.next()) return null
                rowToAliment(
                    id = curseur.getString("id"),
                    source = curseur.getString("source"),
                    nom = curseur.getString("nom"),
                    nomNormalise = curseur.getString("nom_normalise"),
                    marque = curseur.getString("marque"),
                    codeBarres = curseur.getString("code_barres"),
                    categorie = curseur.getString("categorie"),
                    kcal = curseur.valeur("kcal"),
                    proteines = curseur.valeur("proteines"),
                    glucides = curseur.valeur("glucides"),
                    lipides = curseur.valeur("lipides"),
                    liquide = curseur.getInt("liquide") != 0,
                )
            }
        }

    private fun ResultSet.valeur(colonne: String): Double? =
        getDouble(colonne).takeUnless { wasNull() }

    companion object {
        private lateinit var nouvelleBase: File

        @JvmStatic
        @BeforeClass
        fun extraireNouvelleBase() {
            val archive = File("src/main/assets/aliments.db.gz")
            assertTrue("Base absente : lancer tools/build_food_db.py", archive.exists())
            nouvelleBase = File.createTempFile("aliments-nouvelle", ".db")
            nouvelleBase.deleteOnExit()
            GZIPInputStream(archive.inputStream()).use { entree ->
                nouvelleBase.outputStream().use { sortie -> entree.copyTo(sortie) }
            }
        }
    }
}
