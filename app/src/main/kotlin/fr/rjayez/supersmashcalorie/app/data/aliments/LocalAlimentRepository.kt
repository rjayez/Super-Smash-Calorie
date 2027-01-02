package fr.rjayez.supersmashcalorie.app.data.aliments

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import fr.rjayez.supersmashcalorie.app.data.journal.PortionPersonnelleDao
import fr.rjayez.supersmashcalorie.app.data.journal.toPortionPersonnelle
import fr.rjayez.supersmashcalorie.app.data.journal.toPortionPersonnelleEntity
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Source
import fr.rjayez.supersmashcalorie.domain.normaliser
import fr.rjayez.supersmashcalorie.domain.rechercherAliments
import java.io.File

/**
 * Lecture hors ligne de la base d'aliments copiée sur le téléphone, et portions personnelles
 * stockées dans la base utilisateur Room.
 */
class LocalAlimentRepository(
    private val databaseFile: File,
    private val portionPersonnelleDao: PortionPersonnelleDao,
) : DepotAliments {
    override fun trouverParId(id: String): Aliment? = trouverParRequete(QUERY_BY_ID, arrayOf(id))

    override fun trouverParCodeBarres(code: String): Aliment? =
        trouverParRequete(QUERY_BY_CODE_BARRES, arrayOf(code))

    private fun trouverParRequete(requete: String, args: Array<String>): Aliment? {
        SQLiteDatabase.openDatabase(databaseFile.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.rawQuery(requete, args).use { cursor ->
                if (!cursor.moveToFirst()) return null
                return cursor.toAliment()
            }
        }
    }

    override fun portionPersonnelle(alimentId: String): PortionPersonnelle? =
        portionPersonnelleDao.portion(alimentId)?.toPortionPersonnelle()

    override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) =
        portionPersonnelleDao.enregistrer(portion.toPortionPersonnelleEntity())

    override fun rechercher(requete: String): List<Aliment> {
        val terms = normaliser(requete).split(' ').filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        val where = terms.joinToString(" AND ") { "nom_normalise LIKE ? ESCAPE '\\'" }
        val args = terms.map { "%${escapeLike(it)}%" }.toTypedArray()
        // Préfiltre SQL et plafond pour borner la mémoire ; la correspondance et le tri restent dans le domaine.
        // shortcut: LIKE '%...%' scanne toute la table, passer à FTS si la recherche est trop lente sur téléphone.
        // shortcut: plafond fixe à 50 résultats, ajouter une pagination si l'interface doit en montrer plus.
        SQLiteDatabase.openDatabase(databaseFile.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.rawQuery("$SELECT_COLUMNS FROM aliment WHERE $where LIMIT $MAX_SEARCH_RESULTS", args).use { cursor ->
                val aliments = mutableListOf<Aliment>()
                while (cursor.moveToNext()) {
                    aliments += cursor.toAliment()
                }
                return rechercherAliments(candidats, requete, SEARCH_RESULT_LIMIT)
            }
        }
    }

    private fun Cursor.toAliment(): Aliment = rowToAliment(
        id = getString(0),
        source = getString(1),
        nom = getString(2),
        nomNormalise = getString(3),
        marque = getString(4),
        codeBarres = getString(5),
        categorie = getString(6),
        kcal = nullableDouble(7),
        proteines = nullableDouble(8),
        glucides = nullableDouble(9),
        lipides = nullableDouble(10),
        liquide = getInt(11) != 0,
    )

    private fun Cursor.nullableDouble(index: Int): Double? =
        if (isNull(index)) null else getDouble(index)

    private fun escapeLike(term: String): String =
        term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

    private companion object {
        const val SELECT_COLUMNS =
            "SELECT id, source, nom, nom_normalise, marque, code_barres, categorie, " +
                "kcal, proteines, glucides, lipides, liquide"
        const val QUERY_BY_ID = "$SELECT_COLUMNS FROM aliment WHERE id = ?"
        const val QUERY_BY_CODE_BARRES = "$SELECT_COLUMNS FROM aliment WHERE code_barres = ? LIMIT 1"
        // A broad search must not materialize the entire Open Food Facts database on a phone.
        const val MAX_SEARCH_RESULTS = 100
    }
}

/** Convertit une ligne de la base en aliment du domaine. */
internal fun rowToAliment(
    id: String,
    source: String,
    nom: String,
    nomNormalise: String,
    marque: String?,
    codeBarres: String?,
    categorie: String?,
    kcal: Double?,
    proteines: Double?,
    glucides: Double?,
    lipides: Double?,
    liquide: Boolean = false,
): Aliment = Aliment(
    id = id,
    source = Source.valueOf(source),
    nom = nom,
    nomNormalise = nomNormalise,
    marque = marque,
    codeBarres = codeBarres,
    categorie = categorie,
    kcal = kcal,
    proteines = proteines,
    glucides = glucides,
    lipides = lipides,
    liquide = liquide,
)
