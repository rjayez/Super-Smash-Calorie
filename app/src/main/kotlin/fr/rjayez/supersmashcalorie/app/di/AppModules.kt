package fr.rjayez.supersmashcalorie.app.di

import androidx.room.Room
import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.aliments.LocalAlimentRepository
import fr.rjayez.supersmashcalorie.app.data.aliments.copyBundledDatabase
import fr.rjayez.supersmashcalorie.app.data.journal.JOURNAL_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.journal.JournalDatabase
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_1_2
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_2_3
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_3_4
import fr.rjayez.supersmashcalorie.app.data.journal.RoomJournalRepository
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import java.io.File
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val dayModule = module { viewModel { DayViewModel(get()) } }
val addModule = module { viewModel { AddViewModel(get(), get()) } }
val savedMealsModule = module { viewModel { SavedMealsViewModel(get(), get()) } }
val recipesModule = module { viewModel { RecipesViewModel(get(), get()) } }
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

val journalModule = module {
    single {
        Room.databaseBuilder(androidContext(), JournalDatabase::class.java, JOURNAL_DATABASE_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()
    }
    single<DepotJournal> {
        val database = get<JournalDatabase>()
        RoomJournalRepository(database.entreeDao(), database.combinaisonDao(), database.recetteDao())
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
    journalModule,
    preparationModule,
)
