package fr.rjayez.supersmashcalorie.app.di

import androidx.room.Room
import fr.rjayez.supersmashcalorie.app.data.aliments.CODES_INCONNUS_EXPORT_NAME
import fr.rjayez.supersmashcalorie.app.data.aliments.DatabasePreparation
import fr.rjayez.supersmashcalorie.app.data.aliments.FOOD_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.aliments.LocalAlimentRepository
import fr.rjayez.supersmashcalorie.app.data.aliments.RoomCodesInconnusRepository
import fr.rjayez.supersmashcalorie.app.data.aliments.copyBundledDatabase
import fr.rjayez.supersmashcalorie.app.data.aliments.readBundledDatabaseVersion
import fr.rjayez.supersmashcalorie.app.data.journal.JOURNAL_DATABASE_NAME
import fr.rjayez.supersmashcalorie.app.data.journal.JournalDatabase
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_1_2
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_2_3
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_3_4
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_4_5
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_5_6
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_6_7
import fr.rjayez.supersmashcalorie.app.data.journal.MIGRATION_7_8
import fr.rjayez.supersmashcalorie.app.data.journal.RoomJournalRepository
import fr.rjayez.supersmashcalorie.app.data.journal.RoomPoidsRepository
import fr.rjayez.supersmashcalorie.app.data.journal.RoomProfilRepository
import fr.rjayez.supersmashcalorie.app.data.preferences.AdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.data.preferences.DataStoreAdjustmentProposalStore
import fr.rjayez.supersmashcalorie.app.data.scan.CameraCodeBarresScanner
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.preparation.PreparationViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.domain.DepotAliments
import fr.rjayez.supersmashcalorie.domain.DepotCodesInconnus
import fr.rjayez.supersmashcalorie.domain.DepotJournal
import fr.rjayez.supersmashcalorie.domain.DepotPoids
import fr.rjayez.supersmashcalorie.domain.DepotProfil
import fr.rjayez.supersmashcalorie.domain.ScannerCodeBarres
import java.io.File
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dayModule = module { viewModel { DayViewModel(get(), get(), get()) } }
val scanModule = module {
    single<ScannerCodeBarres> { CameraCodeBarresScanner(androidContext()) }
}
val addModule = module { viewModel { AddViewModel(get(), get(), scanner = get(), codesInconnus = get()) } }
val savedMealsModule = module { viewModel { SavedMealsViewModel(get(), get()) } }
val recipesModule = module { viewModel { RecipesViewModel(get(), get()) } }
val profileWeightModule = module {
    single<DepotProfil> { RoomProfilRepository(get<JournalDatabase>().profilDao()) }
    single<DepotPoids> { RoomPoidsRepository(get<JournalDatabase>().peseeDao()) }
    single<AdjustmentProposalStore> { DataStoreAdjustmentProposalStore(androidContext()) }
    viewModel { ProfileWeightViewModel(get(), get(), adjustmentStore = get()) }
}

val alimentsModule = module {
    single<DepotAliments> {
        LocalAlimentRepository(
            databaseFile = File(androidContext().filesDir, FOOD_DATABASE_NAME),
            portionPersonnelleDao = get<JournalDatabase>().portionPersonnelleDao(),
        )
    }
    single {
        val context = androidContext()
        DatabasePreparation(
            databaseFile = File(context.filesDir, FOOD_DATABASE_NAME),
            bundledVersion = { readBundledDatabaseVersion(context) },
            copyDatabase = { target -> copyBundledDatabase(context, target) },
        )
    }
    single<DepotCodesInconnus> {
        val context = androidContext()
        RoomCodesInconnusRepository(
            dao = get<JournalDatabase>().codeInconnuDao(),
            exportFile = File(
                context.getExternalFilesDir(null) ?: context.filesDir,
                CODES_INCONNUS_EXPORT_NAME,
            ),
        )
    }
}

val journalModule = module {
    single {
        Room.databaseBuilder(androidContext(), JournalDatabase::class.java, JOURNAL_DATABASE_NAME)
            .addMigrations(
                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
            )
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
    scanModule,
    addModule,
    savedMealsModule,
    recipesModule,
    profileWeightModule,
    alimentsModule,
    journalModule,
    preparationModule,
)
