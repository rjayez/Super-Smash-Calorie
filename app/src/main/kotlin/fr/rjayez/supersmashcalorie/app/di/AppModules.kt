package fr.rjayez.supersmashcalorie.app.di

import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dayModule = module { viewModelOf(::DayViewModel) }
val addModule = module { viewModelOf(::AddViewModel) }
val savedMealsModule = module { viewModelOf(::SavedMealsViewModel) }
val recipesModule = module { viewModelOf(::RecipesViewModel) }
val profileWeightModule = module { viewModelOf(::ProfileWeightViewModel) }

val appModules = listOf(dayModule, addModule, savedMealsModule, recipesModule, profileWeightModule)
