package fr.rjayez.supersmashcalorie.app.data.aliments

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.rjayez.supersmashcalorie.app.data.journal.JournalDatabase
import fr.rjayez.supersmashcalorie.app.data.journal.RoomJournalRepository
import fr.rjayez.supersmashcalorie.app.data.journal.RoomProfilRepository
import fr.rjayez.supersmashcalorie.app.feature.day.DayScreen
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ResultatAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.creerEntree
import fr.rjayez.supersmashcalorie.domain.creerEntreesCombinaison
import fr.rjayez.supersmashcalorie.domain.valeursPour100g
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MiseAJourBaseAlimentsInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var dossier: File
    private lateinit var databaseFile: File
    private lateinit var journalName: String
    private var journal: JournalDatabase? = null

    @Before
    fun creerDossier() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        dossier = File(context.cacheDir, "aliments-mise-a-jour-${System.nanoTime()}")
        databaseFile = File(dossier, FOOD_DATABASE_NAME)
        journalName = "journal-aliments-test-${System.nanoTime()}.db"
    }

    @After
    fun nettoyer() {
        fermerJournal()
        context.deleteDatabase(journalName)
        if (dossier.exists()) {
            dossier.walkBottomUp().forEach { it.setWritable(true) }
            dossier.deleteRecursively()
        }
    }

    @Test
    fun les_données_créées_avec_l_ancienne_base_restent_valides_après_la_mise_à_jour() {
        preparerAncienneBase()

        val journalInitial = ouvrirJournal()
        val journalRepository = journalRepository(journalInitial)
        val aliments = LocalAlimentRepository(databaseFile, journalInitial.portionPersonnelleDao())
        val bananeAvant = aliments.trouverParId("ciqual:13005")
        assertNotNull(bananeAvant)
        val entree = creerEntree(jour, Creneau.PETIT_DEJEUNER, bananeAvant!!, 150.0)
        journalRepository.enregistrerEntree(entree)
        val idCombinaison = journalRepository.enregistrerCombinaison(combinaison)
        val idRecette = journalRepository.enregistrerRecette(recette)
        aliments.enregistrerPortionPersonnelle(portion)
        fermerJournal()

        val preparation = DatabasePreparation(
            databaseFile = databaseFile,
            bundledVersion = { readBundledDatabaseVersion(context) },
            copyDatabase = { cible -> copyBundledDatabase(context, cible) },
        )
        assertFalse(preparation.isPrepared())

        preparation.prepare()

        assertTrue(preparation.isPrepared())

        val journalFinal = ouvrirJournal()
        val journalApres = journalRepository(journalFinal)
        val alimentsApres = LocalAlimentRepository(databaseFile, journalFinal.portionPersonnelleDao())

        val entreeRelue = journalApres.entreesDuJour(jour).single()
        assertEquals(entree.copy(id = entreeRelue.id), entreeRelue)
        val bananeApres = alimentsApres.trouverParId(entreeRelue.alimentId)
        assertNotNull(bananeApres)
        assertEquals("Banane, chair sans peau, crue", bananeApres!!.nom)
        assertEquals(87.6, bananeApres.kcal!!, 0.0)

        val combinaisonRelue = journalApres.combinaisons().single()
        assertEquals(combinaison.copy(id = idCombinaison), combinaisonRelue)
        val entreesCombinaison = (creerEntreesCombinaison(
            jour,
            Creneau.DEJEUNER,
            combinaisonRelue,
            alimentsApres::trouverParId,
        ) as ResultatAjoutCombinaison.Valide).entrees
        assertEquals(
            listOf(
                "Pâtes sèches, standard, cuites, sans sel ajouté",
                "Poulet, filet sans peau grillé/poêlé",
            ),
            entreesCombinaison.map { it.alimentNom },
        )

        val recetteRelue = journalApres.recettes().single()
        assertEquals(recette.copy(id = idRecette), recetteRelue)
        assertTrue(recetteRelue.ingredients.all { alimentsApres.trouverParId(it.alimentId) != null })
        assertNotNull(valeursPour100g(recetteRelue, alimentsApres::trouverParId).kcal)

        assertEquals(portion, alimentsApres.portionPersonnelle(portion.alimentId))
    }

    @Test
    fun une_portion_personnelle_dont_l_aliment_disparait_reste_stockée_puis_redevient_active() {
        preparerAncienneBase()
        val journal = ouvrirJournal()
        val aliments = LocalAlimentRepository(databaseFile, journal.portionPersonnelleDao())
        aliments.enregistrerPortionPersonnelle(portionRetiree)

        val baseLivree = baseLivreeCopiee()
        installerBase("sans-aliment", baseLivree)

        // L'aliment absent rend la portion sans effet, mais elle reste dans la base utilisateur.
        assertNull(aliments.trouverParId(ALIMENT_RETIRE))
        assertEquals(portionRetiree, aliments.portionPersonnelle(ALIMENT_RETIRE))

        installerBase("avec-aliment", baseAvecAlimentRetire(baseLivree))

        val alimentRevenu = aliments.trouverParId(ALIMENT_RETIRE)
        assertNotNull(alimentRevenu)
        assertEquals("Yaourt maison", alimentRevenu!!.nom)
        assertEquals(60.0, alimentRevenu.kcal!!, 0.0)
        assertEquals(portionRetiree, aliments.portionPersonnelle(ALIMENT_RETIRE))
    }

    @Test
    fun une_portion_personnelle_orpheline_n_est_pas_affichée_puis_réapparaît_quand_l_aliment_revient() {
        preparerAncienneBase()
        val journal = ouvrirJournal()
        val journalRepository = journalRepository(journal)
        val aliments = LocalAlimentRepository(databaseFile, journal.portionPersonnelleDao())
        val yaourtAvant = aliments.trouverParId(ALIMENT_RETIRE)
        assertNotNull(yaourtAvant)
        val entree = creerEntree(jour, Creneau.PETIT_DEJEUNER, yaourtAvant!!, 100.0)
        journalRepository.enregistrerEntree(entree)
        aliments.enregistrerPortionPersonnelle(portionRetiree)

        val baseLivree = baseLivreeCopiee()
        installerBase("sans-aliment", baseLivree)

        val viewModel = DayViewModel(
            journalRepository = journalRepository,
            profilRepository = RoomProfilRepository(journal.profilDao()),
            alimentRepository = aliments,
            dispatcher = Dispatchers.Unconfined,
            clock = { jour.atTime(12, 0) },
        )
        composeRule.setContent {
            SmashTheme {
                val state by viewModel.state.collectAsState()
                DayScreen(
                    state = state,
                    onEditClick = viewModel::onEditClick,
                    onEditQuantityChange = viewModel::onEditQuantityChange,
                    onEditConfirm = viewModel::onEditConfirm,
                    onEditCancel = viewModel::onEditCancel,
                    onDeleteClick = viewModel::onDeleteClick,
                )
            }
        }

        composeRule.onNodeWithText("Yaourt maison").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Enregistrer").assertIsDisplayed()
        composeRule.onAllNodesWithText("Portion", substring = true).assertCountEquals(0)

        composeRule.runOnUiThread { viewModel.onEditCancel() }
        installerBase("avec-aliment", baseAvecAlimentRetire(baseLivree))
        composeRule.onNodeWithText("Yaourt maison").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Portion personnelle : Mon yaourt (125 g)").assertIsDisplayed()
    }

    private fun baseLivreeCopiee(): File =
        File(dossier, "aliments-livres.db").also { copyBundledDatabase(context, it) }

    private fun baseAvecAlimentRetire(baseLivree: File): File {
        val baseRetour = File(dossier, "aliments-retour.db")
        baseLivree.copyTo(baseRetour, overwrite = true)
        SQLiteDatabase.openDatabase(baseRetour.path, null, SQLiteDatabase.OPEN_READWRITE).use { base ->
            insererAlimentRetire(base)
        }
        return baseRetour
    }

    private fun preparerAncienneBase() {
        installerBase("ancienne-version", creerAncienneBase(File(dossier, "aliments-anciens.db")))
    }

    private fun installerBase(version: String, source: File) {
        DatabasePreparation(
            databaseFile = databaseFile,
            bundledVersion = { version },
            copyDatabase = { cible -> source.copyTo(cible, overwrite = true) },
        ).prepare()
    }

    private fun creerAncienneBase(fichier: File): File {
        fichier.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(fichier, null).use { base ->
            base.execSQL(
                "CREATE TABLE aliment (" +
                    "id TEXT PRIMARY KEY NOT NULL, source TEXT NOT NULL, nom TEXT NOT NULL, " +
                    "nom_normalise TEXT NOT NULL, marque TEXT, code_barres TEXT, categorie TEXT, " +
                    "kcal REAL, proteines REAL, glucides REAL, lipides REAL, " +
                    "liquide INTEGER NOT NULL DEFAULT 0)",
            )
            base.execSQL(
                "INSERT INTO aliment (id, source, nom, nom_normalise, marque, code_barres, " +
                    "categorie, kcal, proteines, glucides, lipides, liquide) VALUES " +
                    "('ciqual:13005', 'CIQUAL', 'Banane, chair sans peau, crue', " +
                    "'banane, chair sans peau, crue', NULL, NULL, 'fruits', 80.0, 1.0, 18.0, 0.4, 0), " +
                    "('ciqual:9811', 'CIQUAL', 'Pâtes sèches, standard, cuites, sans sel ajouté', " +
                    "'pates seches, standard, cuites, sans sel ajoute', NULL, NULL, " +
                    "'pâtes, riz et céréales', 150.0, 5.0, 28.0, 0.5, 0), " +
                    "('ciqual:36018', 'CIQUAL', 'Poulet, filet sans peau grillé/poêlé', " +
                    "'poulet, filet sans peau grille/poele', NULL, NULL, 'viandes cuites', " +
                    "140.0, 29.0, 0.0, 2.0, 0), " +
                    "('ciqual:22010', 'CIQUAL', 'Oeuf dur', 'oeuf dur', NULL, NULL, 'oeufs', " +
                    "130.0, 13.0, 0.5, 8.0, 0)",
            )
            insererAlimentRetire(base)
        }
        return fichier
    }

    private fun insererAlimentRetire(base: SQLiteDatabase) {
        base.execSQL(
            "INSERT INTO aliment (id, source, nom, nom_normalise, marque, code_barres, " +
                "categorie, kcal, proteines, glucides, lipides, liquide) VALUES " +
                "('$ALIMENT_RETIRE', 'CIQUAL', 'Yaourt maison', 'yaourt maison', NULL, NULL, " +
                "'produits laitiers', 60.0, 4.0, 5.0, 2.5, 0)",
        )
    }

    private fun ouvrirJournal(): JournalDatabase =
        Room.databaseBuilder(context, JournalDatabase::class.java, journalName)
            .allowMainThreadQueries()
            .build()
            .also { journal = it }

    private fun fermerJournal() {
        journal?.close()
        journal = null
    }

    private fun journalRepository(database: JournalDatabase): RoomJournalRepository =
        RoomJournalRepository(database.entreeDao(), database.combinaisonDao(), database.recetteDao())

    private companion object {
        const val ALIMENT_RETIRE = "ciqual:99999"
        val jour: LocalDate = LocalDate.of(2027, 1, 2)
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
        val portionRetiree = PortionPersonnelle(
            alimentId = ALIMENT_RETIRE,
            nom = "Mon yaourt",
            grammes = 125.0,
        )
    }
}
