package fr.rjayez.supersmashcalorie.app.data.aliments

import android.content.Context
import java.io.File
import java.io.IOException

const val FOOD_DATABASE_NAME = "aliments.db"

// AAPT décompresse automatiquement les assets `.gz` et retire l'extension : la base livrée par le script a pour nom `aliments.db` dans l'APK.
const val FOOD_DATABASE_ASSET = "aliments.db"
const val FOOD_DATABASE_VERSION_NAME = "aliments.db.version"
const val FOOD_DATABASE_VERSION_ASSET = "aliments.db.version"

/**
 * Prépare la base d'aliments livrée dans l'APK en la copiant sur le téléphone
 * au premier lancement, ou quand la version livrée diffère de la version installée.
 */
class DatabasePreparation(
    private val databaseFile: File,
    private val bundledVersion: () -> String,
    private val copyDatabase: (File) -> Unit,
) {
    private val versionFile = File(databaseFile.parentFile, FOOD_DATABASE_VERSION_NAME)

    fun isPrepared(): Boolean {
        if (!databaseFile.exists()) return false
        val version = runCatching { bundledVersion() }.getOrNull() ?: return false
        return installedVersion() == version.trim()
    }

    private fun installedVersion(): String? =
        versionFile.takeIf { it.exists() }?.runCatching { readText().trim() }?.getOrNull()

    fun prepare() {
        if (isPrepared()) return
        databaseFile.parentFile?.mkdirs()
        val temporary = File(databaseFile.parentFile, "${databaseFile.name}.tmp")
        val temporaryVersion = File(databaseFile.parentFile, "${versionFile.name}.tmp")
        try {
            val version = bundledVersion().trim()
            copyDatabase(temporary)
            temporaryVersion.writeText(version)
            if (!temporary.renameTo(databaseFile)) {
                throw IOException("Impossible de déplacer la base préparée vers ${databaseFile.path}")
            }
            if (!temporaryVersion.renameTo(versionFile)) {
                throw IOException("Impossible d'écrire la version de la base ${versionFile.path}")
            }
        } catch (e: Exception) {
            temporary.delete()
            temporaryVersion.delete()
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

/** Lit l'empreinte de la base livrée embarquée avec l'asset. */
fun readBundledDatabaseVersion(context: Context): String =
    context.assets.open(FOOD_DATABASE_VERSION_ASSET).bufferedReader().use { it.readText().trim() }
