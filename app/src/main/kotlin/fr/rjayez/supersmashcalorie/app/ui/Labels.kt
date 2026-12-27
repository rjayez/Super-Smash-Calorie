package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite

@StringRes
internal fun Creneau.labelRes(): Int = when (this) {
    Creneau.PETIT_DEJEUNER -> R.string.creneau_petit_dejeuner
    Creneau.DEJEUNER -> R.string.creneau_dejeuner
    Creneau.DINER -> R.string.creneau_diner
    Creneau.COLLATION -> R.string.creneau_collation
}

@StringRes
internal fun ErreurQuantite.messageRes(): Int = when (this) {
    ErreurQuantite.VIDE -> R.string.quantity_error_empty
    ErreurQuantite.NON_NUMERIQUE -> R.string.quantity_error_not_number
    ErreurQuantite.NON_POSITIVE -> R.string.quantity_error_not_positive
}
