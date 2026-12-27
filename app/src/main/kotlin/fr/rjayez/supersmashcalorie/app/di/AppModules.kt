package fr.rjayez.supersmashcalorie.app.di

import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.aliments.LocalAlimentRepository
import fr.rjayez.supersmashcalorie.app.data.aliments.copyBundledDatabase
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import java.io.File
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dayModule = module { viewModelOf(::DayViewModel) }
val addModule = module { viewModel { AddViewModel(get()) } }
val savedMealsModule = module { viewModelOf(::SavedMealsViewModel) }
val recipesModule = module { viewModelOf(::RecipesViewModel) }
val profileWeightModule = module { viewModelOf(::ProfileWeightViewModel) }

val alimentsModule = module {
    single<DepotAliments> {
        LocalAlimentRepository(File(androidContext().filesDir, FOOD_DATABASE_NAME))
    }
    single {
        val context = androidContext()
        DatabasePreparation(
            databaseFile = File(context.filesDir, FOOD_DATABASE_NAME),
            copyDatabase = { target -> copyBundledDatabase(context, target) },
        )
    }
}

val preparationModule = module { viewModel { PreparationViewModel(get()) } }

val appModules = listOf(
    dayModule,
    addModule,
    savedMealsModule,
    recipesModule,
    profileWeightModule,
    alimentsModule,
    preparationModule,
)
