package fr.rjayez.supersmashcalorie.app.data.journal

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import java.time.LocalDateTime

/** Ligne Room d'un code-barres inconnu : une seule ligne par code. */
@Entity(tableName = "code_inconnu")
data class CodeInconnuEntity(
    @PrimaryKey val code: String,
    val derniereRencontre: String,
)

/** Convertit la ligne Room d'un code inconnu en type du domaine. */
internal fun CodeInconnuEntity.toCodeInconnu(): CodeInconnu = CodeInconnu(
    code = code,
    derniereRencontre = LocalDateTime.parse(derniereRencontre),
)

/** Convertit un code inconnu du domaine en ligne Room. */
internal fun CodeInconnu.toEntity(): CodeInconnuEntity = CodeInconnuEntity(
    code = code,
    derniereRencontre = derniereRencontre.toString(),
)
