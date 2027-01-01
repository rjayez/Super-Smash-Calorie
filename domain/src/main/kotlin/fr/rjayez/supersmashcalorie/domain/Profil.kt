package fr.rjayez.supersmashcalorie.domain

import kotlin.math.max

/** Sexe de l'utilisateur, qui détermine la constante de Mifflin-St Jeor et le Plancher. */
enum class Sexe {
    HOMME,
    FEMME,
}

/** Niveau d'activité et son coefficient appliqué au métabolisme de repos. */
enum class NiveauActivite(val coefficient: Double) {
    SEDENTAIRE(1.2),
    LEGERE(1.375),
    MODEREE(1.55),
    ACTIVE(1.725),
    TRES_ACTIVE(1.9),
}

/** Écart calorique initial : 250 kcal par jour, soit environ 0,25 kg par semaine. */
const val ECART_INITIAL = 250.0

/**
 * Profil de l'utilisateur : sexe, âge (années), taille (cm), poids actuel (kg),
 * niveau d'activité et Écart courant.
 */
data class Profil(
    val sexe: Sexe,
    val age: Int,
    val tailleCm: Double,
    val poidsKg: Double,
    val activite: NiveauActivite,
    val ecart: Double = ECART_INITIAL,
)

/** Erreurs de validation d'un profil. */
enum class ErreurProfil {
    SEXE_MANQUANT,
    AGE_INVALIDE,
    TAILLE_INVALIDE,
    POIDS_INVALIDE,
    ECART_INVALIDE,
}

/** Résultat explicite de la validation d'un profil. */
sealed interface ResultatProfil {
    data class Valide(val profil: Profil) : ResultatProfil
    data class Invalide(val erreur: ErreurProfil) : ResultatProfil
}

/** Valide un profil : âge positif, taille et poids finis et positifs, écart fini. */
fun validerProfil(profil: Profil): ResultatProfil {
    if (profil.age <= 0) return ResultatProfil.Invalide(ErreurProfil.AGE_INVALIDE)
    if (!profil.tailleCm.isFinite() || profil.tailleCm <= 0.0) {
        return ResultatProfil.Invalide(ErreurProfil.TAILLE_INVALIDE)
    }
    if (!profil.poidsKg.isFinite() || profil.poidsKg <= 0.0) {
        return ResultatProfil.Invalide(ErreurProfil.POIDS_INVALIDE)
    }
    if (!profil.ecart.isFinite()) return ResultatProfil.Invalide(ErreurProfil.ECART_INVALIDE)
    return ResultatProfil.Valide(profil)
}

/**
 * Valide les champs saisis au clavier d'un profil (virgule ou point acceptés) et le construit.
 * Renvoie la première erreur rencontrée, avec un résultat typé.
 */
fun validerSaisieProfil(
    sexe: Sexe?,
    ageSaisie: String,
    tailleSaisie: String,
    poidsSaisie: String,
    activite: NiveauActivite,
    ecartSaisie: String,
): ResultatProfil {
    if (sexe == null) return ResultatProfil.Invalide(ErreurProfil.SEXE_MANQUANT)
    val age = ageSaisie.trim().toIntOrNull()
    if (age == null) return ResultatProfil.Invalide(ErreurProfil.AGE_INVALIDE)
    val taille = parseDecimal(tailleSaisie)
        ?: return ResultatProfil.Invalide(ErreurProfil.TAILLE_INVALIDE)
    val poids = parseDecimal(poidsSaisie)
        ?: return ResultatProfil.Invalide(ErreurProfil.POIDS_INVALIDE)
    val ecart = parseDecimal(ecartSaisie)
        ?: return ResultatProfil.Invalide(ErreurProfil.ECART_INVALIDE)
    return validerProfil(Profil(sexe, age, taille, poids, activite, ecart))
}

private fun parseDecimal(saisie: String): Double? =
    saisie.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** Métabolisme de repos selon Mifflin-St Jeor, en kcal par jour. */
fun metabolismeRepos(profil: Profil): Double {
    val constante = if (profil.sexe == Sexe.HOMME) 5.0 else -161.0
    return 10.0 * profil.poidsKg + 6.25 * profil.tailleCm - 5.0 * profil.age + constante
}

/** Dépense quotidienne : métabolisme de repos x coefficient d'activité. */
fun depense(profil: Profil): Double = metabolismeRepos(profil) * profil.activite.coefficient

/** Plancher de prudence de l'objectif calorique, en kcal par jour. */
fun plancher(sexe: Sexe): Int = when (sexe) {
    Sexe.HOMME -> 1500
    Sexe.FEMME -> 1200
}

/** Objectif calorique : maximum entre (dépense - écart) et le plancher, arrondi à l'unité. */
fun objectifCalorique(profil: Profil): Int =
    Math.round(max(depense(profil) - profil.ecart, plancher(profil.sexe).toDouble())).toInt()

/**
 * Reste calorique de la journée : objectif calorique moins calories consommées.
 * Il peut être négatif en cas de dépassement. Il est inconnu quand le consommé est inconnu.
 */
fun resteCalorique(objectifKcal: Int, consommeKcal: Double?): Double? =
    consommeKcal?.let { objectifKcal - it }

/** Objectifs quotidiens de macros, en grammes, arrondis à l'unité. */
data class ObjectifsMacros(
    val proteines: Int,
    val lipides: Int,
    val glucides: Int,
)

/**
 * Objectifs de macros à partir de l'objectif calorique et du poids actuel :
 * protéines à 1,2 g/kg, lipides à 37,5 % des calories, glucides le reste.
 * Garde-fou : si les glucides tombent sous 40 % des calories ou si les protéines dépassent
 * 20 % de l'objectif, les protéines sont plafonnées à 20 % de l'objectif, puis lipides et
 * glucides sont recalculés. Chaque valeur est arrondie à l'unité.
 */
fun objectifsMacros(profil: Profil): ObjectifsMacros {
    val objectif = objectifCalorique(profil)
    val lipidesKcal = objectif * 0.375
    val proteinesKcalInitiales = profil.poidsKg * 1.2 * 4.0
    val glucidesKcalInitiales = objectif - proteinesKcalInitiales - lipidesKcal
    val proteinesKcal = if (
        glucidesKcalInitiales < objectif * 0.40 || proteinesKcalInitiales > objectif * 0.20
    ) {
        objectif * 0.20
    } else {
        proteinesKcalInitiales
    }
    val glucidesKcal = objectif - proteinesKcal - lipidesKcal
    return ObjectifsMacros(
        proteines = Math.round(proteinesKcal / 4.0).toInt(),
        lipides = Math.round(lipidesKcal / 9.0).toInt(),
        glucides = Math.round(glucidesKcal / 4.0).toInt(),
    )
}
