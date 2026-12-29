package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate

/** Dépôt des entrées du journal adossé à la base utilisateur Room. */
class RoomJournalRepository(private val dao: EntreeDao) : DepotJournal {
    override fun entreesDuJour(jour: LocalDate): List<Entree> =
        dao.entreesDuJour(jour.toString()).map { it.toEntree() }

    override fun enregistrerEntree(entree: Entree): Long =
        dao.inserer(entree.toEntity())

    override fun modifierEntree(entree: Entree) = dao.modifier(entree.toEntity())

    override fun supprimerEntree(id: Long) = dao.supprimer(id)
}

/** Convertit une ligne Room en entrée du domaine. */
internal fun EntreeEntity.toEntree(): Entree = Entree(
    id = id,
    jour = LocalDate.parse(jour),
    creneau = Creneau.valueOf(creneau),
    alimentId = alimentId,
    alimentNom = alimentNom,
    quantiteG = quantiteG,
    kcalPour100g = kcalPour100g,
    proteinesPour100g = proteinesPour100g,
    glucidesPour100g = glucidesPour100g,
    lipidesPour100g = lipidesPour100g,
    unite = Unite.valueOf(unite),
)

/** Convertit une entrée du domaine en ligne Room. */
internal fun Entree.toEntity(): EntreeEntity = EntreeEntity(
    id = id,
    jour = jour.toString(),
    creneau = creneau.name,
    alimentId = alimentId,
    alimentNom = alimentNom,
    quantiteG = quantiteG,
    kcalPour100g = kcalPour100g,
    proteinesPour100g = proteinesPour100g,
    glucidesPour100g = glucidesPour100g,
    lipidesPour100g = lipidesPour100g,
    unite = unite.name,
)
