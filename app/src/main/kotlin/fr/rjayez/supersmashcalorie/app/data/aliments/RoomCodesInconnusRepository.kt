package fr.rjayez.supersmashcalorie.app.data.aliments

import fr.rjayez.supersmashcalorie.app.data.journal.CodeInconnuDao
import fr.rjayez.supersmashcalorie.app.data.journal.toCodeInconnu
import fr.rjayez.supersmashcalorie.app.data.journal.toEntity
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import fr.rjayez.supersmashcalorie.domain.DepotCodesInconnus
import java.io.File
import java.time.LocalDateTime

const val CODES_INCONNUS_EXPORT_NAME = "codes_inconnus.json"

/**
 * Stocke les codes-barres inconnus dans la base utilisateur Room et réécrit à chaque rencontre
 * le fichier JSON exportable depuis le téléphone, sans appel réseau.
 */
class RoomCodesInconnusRepository(
    private val dao: CodeInconnuDao,
    private val exportFile: File,
) : DepotCodesInconnus {
    override fun enregistrer(code: String, rencontre: LocalDateTime) {
        dao.enregistrer(CodeInconnu(code = code, derniereRencontre = rencontre).toEntity())
        // shortcut: un échec d'écriture du fichier export laisse le code en base, le fichier sera réécrit à la prochaine rencontre.
        runCatching { exporter() }
    }

    override fun codes(): List<CodeInconnu> = dao.codes().map { it.toCodeInconnu() }

    private fun exporter() {
        val lignes = codes().joinToString(separator = ",\n") { codeInconnu ->
            """  {"code": "${codeInconnu.code}", "derniereRencontre": "${codeInconnu.derniereRencontre}"}"""
        }
        exportFile.absoluteFile.parentFile.mkdirs()
        exportFile.writeText("[\n$lignes\n]\n")
    }
}
