package fr.rjayez.supersmashcalorie.app.di

import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.DepotAliments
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
            modules(module { single<DepotAliments> { FakeDepotAliments() } })
        }.koin

        assertNotNull(koin.get<DayViewModel>())
        assertNotNull(koin.get<AddViewModel>())
        assertNotNull(koin.get<SavedMealsViewModel>())
        assertNotNull(koin.get<RecipesViewModel>())
        assertNotNull(koin.get<ProfileWeightViewModel>())
    }

    private class FakeDepotAliments : DepotAliments {
        override fun trouverParId(id: String): Aliment? = null

        override fun rechercher(requete: String): List<Aliment> = emptyList()
    }
}
