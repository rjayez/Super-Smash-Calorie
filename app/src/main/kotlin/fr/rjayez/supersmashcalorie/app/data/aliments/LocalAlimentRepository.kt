package fr.rjayez.supersmashcalorie.app.data.aliments

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.Source
import java.io.File

/** Lecture hors ligne de la base d'aliments copiée sur le téléphone. */
class LocalAlimentRepository(private val databaseFile: File) : DepotAliments {
    override fun trouverParId(id: String): Aliment? {
        SQLiteDatabase.openDatabase(databaseFile.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
            database.rawQuery(QUERY_BY_ID, arrayOf(id)).use { cursor ->
                if (!cursor.moveToFirst()) return null
                return rowToAliment(
                    id = cursor.getString(0),
                    source = cursor.getString(1),
                    nom = cursor.getString(2),
                    nomNormalise = cursor.getString(3),
                    marque = cursor.getString(4),
                    codeBarres = cursor.getString(5),
                    categorie = cursor.getString(6),
                    kcal = cursor.nullableDouble(7),
                    proteines = cursor.nullableDouble(8),
                    glucides = cursor.nullableDouble(9),
                    lipides = cursor.nullableDouble(10),
                )
            }
        }
    }

    private fun Cursor.nullableDouble(index: Int): Double? =
        if (isNull(index)) null else getDouble(index)

    private companion object {
        const val QUERY_BY_ID = """
            SELECT id, source, nom, nom_normalise, marque, code_barres, categorie,
                   kcal, proteines, glucides, lipides
            FROM aliment
            WHERE id = ?
        """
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
)
