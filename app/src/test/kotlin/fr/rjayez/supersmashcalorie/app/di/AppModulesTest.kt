package fr.rjayez.supersmashcalorie.app.di

import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.dsl.koinApplication

class AppModulesTest {
    @Test
    fun `les cinq ViewModels historiques se chargent depuis les modules Koin`() {
        val koin = koinApplication { modules(appModules) }.koin

        assertNotNull(koin.get<DayViewModel>())
        assertNotNull(koin.get<AddViewModel>())
        assertNotNull(koin.get<SavedMealsViewModel>())
        assertNotNull(koin.get<RecipesViewModel>())
        assertNotNull(koin.get<ProfileWeightViewModel>())
    }
}
