package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Sexe

/** Dépôt du profil adossé à la base utilisateur Room. */
class RoomProfilRepository(private val profilDao: ProfilDao) : DepotProfil {
    override fun profil(): Profil? = profilDao.profil()?.toProfil()

    override fun enregistrerProfil(profil: Profil) = profilDao.enregistrer(profil.toEntity())
}

/** Convertit la ligne Room du profil en profil du domaine. */
internal fun ProfilEntity.toProfil(): Profil = Profil(
    sexe = Sexe.valueOf(sexe),
    age = age,
    tailleCm = tailleCm,
    poidsKg = poidsKg,
    activite = NiveauActivite.valueOf(activite),
    ecart = ecart,
)

/** Convertit un profil du domaine en ligne Room. */
internal fun Profil.toEntity(): ProfilEntity = ProfilEntity(
    sexe = sexe.name,
    age = age,
    tailleCm = tailleCm,
    poidsKg = poidsKg,
    activite = activite.name,
    ecart = ecart,
)
