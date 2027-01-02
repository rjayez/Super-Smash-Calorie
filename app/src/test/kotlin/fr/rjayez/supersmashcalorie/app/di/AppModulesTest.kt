package fr.rjayez.supersmashcalorie.app.di

import fr.rjayez.supersmashcalorie.app.data.preferences.AdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.data.preferences.InMemoryAdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.CodeInconnu
import fr.rjayez.supersmashcalorie.domain.Combinaison
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotCodesInconnus
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.Entree
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.PortionPersonnelle
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Recette
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class AppModulesTest {
    @Test
    fun `les cinq ViewModels historiques se chargent depuis les modules Koin`() {
        val koin = koinApplication {
            allowOverride(true)
            modules(appModules)
            modules(
                module {
                    single<DepotAliments> { FakeDepotAliments() }
                    single<DepotCodesInconnus> { FakeDepotCodesInconnus() }
                    single<DepotJournal> { FakeDepotJournal() }
                    single<ScannerCodeBarres> { ScannerCodeBarres { null } }
                    single<DepotProfil> { FakeDepotProfil() }
                    single<DepotPoids> { FakeDepotPoids() }
                    single<AdjustmentProposalStore> { InMemoryAdjustmentProposalStore() }
                },
            )
        }.koin

        assertNotNull(koin.get<DayViewModel>())
        assertNotNull(koin.get<AddViewModel>())
        assertNotNull(koin.get<SavedMealsViewModel>())
        assertNotNull(koin.get<RecipesViewModel>())
        assertNotNull(koin.get<ProfileWeightViewModel>())
    }

    private class FakeDepotProfil : DepotProfil {
        override fun profil(): Profil? = null

        override fun enregistrerProfil(profil: Profil) = Unit
    }

    private class FakeDepotPoids : DepotPoids {
        override fun pesees(): List<Pesee> = emptyList()

        override fun enregistrerPesee(pesee: Pesee): Long = 1L
    }

    private class FakeDepotCodesInconnus : DepotCodesInconnus {
        override fun enregistrer(code: String, rencontre: LocalDateTime) = Unit

        override fun codes(): List<CodeInconnu> = emptyList()
    }

    private class FakeDepotAliments : DepotAliments {
        override fun trouverParId(id: String): Aliment? = null

        override fun trouverParCodeBarres(code: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> = emptyList()

        override fun portionPersonnelle(alimentId: String): PortionPersonnelle? = null

        override fun enregistrerPortionPersonnelle(portion: PortionPersonnelle) = Unit
    }

    private class FakeDepotJournal : DepotJournal {
        override fun entreesDuJour(jour: LocalDate): List<Entree> = emptyList()

        override fun toutesLesEntrees(): List<Entree> = emptyList()

        override fun enregistrerEntree(entree: Entree): Long = 1L

        override fun enregistrerEntrees(entrees: List<Entree>) = Unit

        override fun modifierEntree(entree: Entree) = Unit

        override fun supprimerEntree(id: Long) = Unit

        override fun combinaisons(): List<Combinaison> = emptyList()

        override fun enregistrerCombinaison(combinaison: Combinaison): Long = 1L

        override fun modifierCombinaison(combinaison: Combinaison) = Unit

        override fun supprimerCombinaison(id: Long) = Unit

        override fun recettes(): List<Recette> = emptyList()

        override fun enregistrerRecette(recette: Recette): Long = 1L

        override fun modifierRecette(recette: Recette) = Unit

        override fun supprimerRecette(id: Long) = Unit
    }
}
