package fr.rjayez.supersmashcalorie.app.data.aliments

import android.content.Context
import java.io.File
import java.io.IOException

const val FOOD_DATABASE_NAME = "aliments.db"

// AAPT décompresse automatiquement les assets `.gz` et retire l'extension : la base livrée par le script a pour nom `aliments.db` dans l'APK.
const val FOOD_DATABASE_ASSET = "aliments.db"

/**
 * Prépare la base d'aliments livrée dans l'APK en la copiant sur le téléphone
 * au premier lancement.
 */
class DatabasePreparation(
    private val databaseFile: File,
    private val copyDatabase: (File) -> Unit,
) {
    fun isPrepared(): Boolean = databaseFile.exists()

    fun prepare() {
        if (isPrepared()) return
        databaseFile.parentFile?.mkdirs()
        val temporary = File(databaseFile.parentFile, "${databaseFile.name}.tmp")
        try {
            copyDatabase(temporary)
            if (!temporary.renameTo(databaseFile)) {
                throw IOException("Impossible de déplacer la base préparée vers ${databaseFile.path}")
            }
        } catch (e: Exception) {
            temporary.delete()
            throw e
        }
        databaseFile.setWritable(false)
    }
}

/** Copie l'asset de la base livrée vers le fichier cible. */
fun copyBundledDatabase(context: Context, target: File) {
    context.assets.open(FOOD_DATABASE_ASSET).use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    }
}
