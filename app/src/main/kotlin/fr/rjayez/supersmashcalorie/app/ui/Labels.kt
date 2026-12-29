package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.Unite

@StringRes
internal fun Creneau.labelRes(): Int = when (this) {
    Creneau.PETIT_DEJEUNER -> R.string.creneau_petit_dejeuner
    Creneau.DEJEUNER -> R.string.creneau_dejeuner
    Creneau.DINER -> R.string.creneau_diner
    Creneau.COLLATION -> R.string.creneau_collation
}

@StringRes
internal fun ErreurQuantite.messageRes(unite: Unite = Unite.G): Int = when (this) {
    ErreurQuantite.VIDE -> if (unite == Unite.CL) R.string.quantity_error_empty_cl else R.string.quantity_error_empty
    ErreurQuantite.NON_NUMERIQUE -> R.string.quantity_error_not_number
    ErreurQuantite.NON_POSITIVE -> R.string.quantity_error_not_positive
}

@StringRes
internal fun ErreurCombinaison.messageRes(): Int = when (this) {
    ErreurCombinaison.NOM_VIDE -> R.string.combinaison_error_nom_vide
    ErreurCombinaison.SANS_LIGNE -> R.string.combinaison_error_sans_ligne
    ErreurCombinaison.QUANTITE_INVALIDE -> R.string.combinaison_error_quantite_invalide
}

@StringRes
internal fun ErreurAjoutCombinaison.messageRes(): Int = when (this) {
    ErreurAjoutCombinaison.ALIMENT_INTROUVABLE -> R.string.combinaison_error_aliment_introuvable
    ErreurAjoutCombinaison.QUANTITE_INVALIDE -> R.string.combinaison_error_quantite_invalide
}
