package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.ErreurAjoutCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurCombinaison
import fr.rjayez.supersmashcalorie.domain.ErreurPesee
import fr.rjayez.supersmashcalorie.domain.ErreurPortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.ErreurRecette
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Sexe
import fr.rjayez.supersmashcalorie.domain.Unite
import fr.rjayez.supersmashcalorie.domain.UnitePortion

@StringRes
internal fun Creneau.labelRes(): Int = when (this) {
    Creneau.PETIT_DEJEUNER -> R.string.creneau_petit_dejeuner
    Creneau.DEJEUNER -> R.string.creneau_dejeuner
    Creneau.DINER -> R.string.creneau_diner
    Creneau.COLLATION -> R.string.creneau_collation
}

@StringRes
internal fun Creneau.addFeedbackRes(): Int = when (this) {
    Creneau.PETIT_DEJEUNER -> R.string.feedback_added_to_petit_dejeuner
    Creneau.DEJEUNER -> R.string.feedback_added_to_dejeuner
    Creneau.DINER -> R.string.feedback_added_to_diner
    Creneau.COLLATION -> R.string.feedback_added_to_collation
}

@StringRes
internal fun ErreurQuantite.messageRes(unite: Unite = Unite.G): Int = when (this) {
    ErreurQuantite.VIDE -> if (unite == Unite.CL) R.string.quantity_error_empty_cl else R.string.quantity_error_empty
    ErreurQuantite.NON_NUMERIQUE -> R.string.quantity_error_not_number
    ErreurQuantite.NON_POSITIVE -> R.string.quantity_error_not_positive
}

@StringRes
internal fun ErreurQuantite.messageRes(unite: UnitePortion): Int = when (this) {
    ErreurQuantite.VIDE -> if (unite == UnitePortion.PARTS) R.string.quantity_error_empty_parts else R.string.quantity_error_empty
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

@StringRes
internal fun ErreurRecette.messageRes(): Int = when (this) {
    ErreurRecette.NOM_VIDE -> R.string.recette_error_nom_vide
    ErreurRecette.SANS_INGREDIENT -> R.string.recette_error_sans_ingredient
    ErreurRecette.QUANTITE_INVALIDE -> R.string.recette_error_quantite_invalide
    ErreurRecette.POIDS_CUIT_INVALIDE -> R.string.recette_error_poids_cuit_invalide
    ErreurRecette.NOMBRE_PARTS_INVALIDE -> R.string.recette_error_nombre_parts_invalide
}

@StringRes
internal fun Sexe.labelRes(): Int = when (this) {
    Sexe.HOMME -> R.string.sexe_homme
    Sexe.FEMME -> R.string.sexe_femme
}

@StringRes
internal fun NiveauActivite.labelRes(): Int = when (this) {
    NiveauActivite.SEDENTAIRE -> R.string.activite_sedentaire
    NiveauActivite.LEGERE -> R.string.activite_legere
    NiveauActivite.MODEREE -> R.string.activite_moderee
    NiveauActivite.ACTIVE -> R.string.activite_active
    NiveauActivite.TRES_ACTIVE -> R.string.activite_tres_active
}

@StringRes
internal fun ErreurProfil.messageRes(): Int = when (this) {
    ErreurProfil.SEXE_MANQUANT -> R.string.profil_error_sexe
    ErreurProfil.AGE_INVALIDE -> R.string.profil_error_age
    ErreurProfil.TAILLE_INVALIDE -> R.string.profil_error_taille
    ErreurProfil.POIDS_INVALIDE -> R.string.profil_error_poids
    ErreurProfil.ECART_INVALIDE -> R.string.profil_error_ecart
}

@StringRes
internal fun ErreurPesee.messageRes(): Int = when (this) {
    ErreurPesee.DATE_INVALIDE -> R.string.pesee_error_date
    ErreurPesee.POIDS_INVALIDE -> R.string.pesee_error_poids
}

@StringRes
internal fun ErreurPortionPersonnelle.messageRes(): Int = when (this) {
    ErreurPortionPersonnelle.NOM_VIDE -> R.string.personal_portion_error_nom_vide
    ErreurPortionPersonnelle.QUANTITE_INVALIDE -> R.string.quantity_error_not_positive
}

@StringRes
internal fun AddFeedback.messageRes(): Int = creneau.addFeedbackRes()

@StringRes
internal fun ActionFeedback.messageRes(): Int = when (this) {
    ActionFeedback.ENTREE_MODIFIEE -> R.string.feedback_entry_modified
    ActionFeedback.ENTREE_SUPPRIMEE -> R.string.feedback_entry_deleted
    ActionFeedback.COMBINAISON_ENREGISTREE -> R.string.feedback_combinaison_saved
    ActionFeedback.COMBINAISON_AJOUTEE -> R.string.feedback_combinaison_added
    ActionFeedback.COMBINAISON_SUPPRIMEE -> R.string.feedback_combinaison_deleted
    ActionFeedback.RECETTE_ENREGISTREE -> R.string.feedback_recette_saved
    ActionFeedback.RECETTE_AJOUTEE -> R.string.feedback_recette_added
    ActionFeedback.RECETTE_SUPPRIMEE -> R.string.feedback_recette_deleted
    ActionFeedback.PROFIL_ENREGISTRE -> R.string.feedback_profile_saved
    ActionFeedback.PESEE_AJOUTEE -> R.string.feedback_weight_added
}
