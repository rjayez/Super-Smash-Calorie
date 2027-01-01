package fr.rjayez.supersmashcalorie.app.ui

import fr.rjayez.supersmashcalorie.domain.Creneau

/** Retour affiché à l'écran après une action réussie (ajout, modification ou suppression). */
enum class ActionFeedback {
    ENTREE_MODIFIEE,
    ENTREE_SUPPRIMEE,
    COMBINAISON_ENREGISTREE,
    COMBINAISON_AJOUTEE,
    COMBINAISON_SUPPRIMEE,
    RECETTE_ENREGISTREE,
    RECETTE_AJOUTEE,
    RECETTE_SUPPRIMEE,
    PROFIL_ENREGISTRE,
    PESEE_AJOUTEE,
}

/** Retour de l'écran d'ajout après un ajout ; l'identifiant relance le bandeau à chaque ajout. */
data class AddFeedback(val creneau: Creneau, val id: Long)
