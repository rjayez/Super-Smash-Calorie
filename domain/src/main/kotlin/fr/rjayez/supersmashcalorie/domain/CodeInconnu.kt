package fr.rjayez.supersmashcalorie.domain

import java.time.LocalDateTime

/** Un code-barres absent de la base locale, rencontré par un scan ou une saisie manuelle. */
data class CodeInconnu(
    val code: String,
    val derniereRencontre: LocalDateTime,
)
