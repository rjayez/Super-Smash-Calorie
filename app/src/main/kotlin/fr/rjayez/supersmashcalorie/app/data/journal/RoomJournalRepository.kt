package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Ingredient
import fr.rjayez.supersmashcalorie.domain.LigneCombinaison
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.Unite
import java.time.LocalDate

/** Dépôt des entrées du journal, des combinaisons et des recettes adossé à la base utilisateur Room. */
class RoomJournalRepository(
    private val entreeDao: EntreeDao,
    private val combinaisonDao: CombinaisonDao,
    private val recetteDao: RecetteDao,
) : DepotJournal {
    override fun entreesDuJour(jour: LocalDate): List<Entree> =
        entreeDao.entreesDuJour(jour.toString()).map { it.toEntree() }

    override fun toutesLesEntrees(): List<Entree> =
        entreeDao.toutesLesEntrees().map { it.toEntree() }

    override fun enregistrerEntree(entree: Entree): Long =
        entreeDao.inserer(entree.toEntity())

    override fun enregistrerEntrees(entrees: List<Entree>) {
        entreeDao.insererToutes(entrees.map { it.toEntity() })
    }

    override fun modifierEntree(entree: Entree) = entreeDao.modifier(entree.toEntity())

    override fun supprimerEntree(id: Long) = entreeDao.supprimer(id)

    override fun combinaisons(): List<Combinaison> =
        combinaisonDao.combinaisons().map { entite ->
            Combinaison(
                id = entite.id,
                nom = entite.nom,
                lignes = combinaisonDao.lignes(entite.id).map { it.toLigne() },
            )
        }

    override fun enregistrerCombinaison(combinaison: Combinaison): Long = combinaisonDao.enregistrerAvecLignes(
        CombinaisonEntity(nom = combinaison.nom),
        combinaison.lignes.map { it.toEntity(0) },
    )

    override fun modifierCombinaison(combinaison: Combinaison) = combinaisonDao.modifierAvecLignes(
        CombinaisonEntity(id = combinaison.id, nom = combinaison.nom),
        combinaison.lignes.map { it.toEntity(combinaison.id) },
    )

    override fun supprimerCombinaison(id: Long) = combinaisonDao.supprimerAvecLignes(id)

    override fun recettes(): List<Recette> =
        recetteDao.recettes().map { entite ->
            Recette(
                id = entite.id,
                nom = entite.nom,
                ingredients = recetteDao.ingredients(entite.id).map { it.toIngredient() },
                poidsCuitG = entite.poidsCuitG,
                nombreParts = entite.nombreParts,
            )
        }

    override fun enregistrerRecette(recette: Recette): Long = recetteDao.enregistrerAvecIngredients(
        RecetteEntity(
            nom = recette.nom,
            poidsCuitG = recette.poidsCuitG,
            nombreParts = recette.nombreParts,
        ),
        recette.ingredients.map { it.toEntity(0) },
    )

    override fun modifierRecette(recette: Recette) = recetteDao.modifierAvecIngredients(
        RecetteEntity(
            id = recette.id,
            nom = recette.nom,
            poidsCuitG = recette.poidsCuitG,
            nombreParts = recette.nombreParts,
        ),
        recette.ingredients.map { it.toEntity(recette.id) },
    )

    override fun supprimerRecette(id: Long) = recetteDao.supprimerAvecIngredients(id)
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

internal fun LigneCombinaisonEntity.toLigne(): LigneCombinaison = LigneCombinaison(
    alimentId = alimentId,
    alimentNom = alimentNom,
    quantiteG = quantiteG,
)

internal fun LigneCombinaison.toEntity(combinaisonId: Long): LigneCombinaisonEntity =
    LigneCombinaisonEntity(
        combinaisonId = combinaisonId,
        alimentId = alimentId,
        alimentNom = alimentNom,
        quantiteG = quantiteG,
    )

internal fun IngredientEntity.toIngredient(): Ingredient = Ingredient(
    alimentId = alimentId,
    alimentNom = alimentNom,
    quantiteG = quantiteG,
)

internal fun Ingredient.toEntity(recetteId: Long): IngredientEntity = IngredientEntity(
    recetteId = recetteId,
    alimentId = alimentId,
    alimentNom = alimentNom,
    quantiteG = quantiteG,
)
