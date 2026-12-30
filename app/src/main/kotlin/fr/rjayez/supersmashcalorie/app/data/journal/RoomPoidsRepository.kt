package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.Pesee
import java.time.LocalDate

/** Dépôt des Pesées adossé à la base utilisateur Room. */
class RoomPoidsRepository(private val peseeDao: PeseeDao) : DepotPoids {
    override fun pesees(): List<Pesee> = peseeDao.pesees().map { it.toPesee() }

    override fun enregistrerPesee(pesee: Pesee): Long = peseeDao.inserer(pesee.toEntity())
}

/** Convertit une ligne Room en Pesée du domaine. */
internal fun PeseeEntity.toPesee(): Pesee = Pesee(
    id = id,
    date = LocalDate.parse(date),
    poidsKg = poidsKg,
)

/** Convertit une Pesée du domaine en ligne Room. */
internal fun Pesee.toEntity(): PeseeEntity = PeseeEntity(
    id = id,
    date = date.toString(),
    poidsKg = poidsKg,
)
