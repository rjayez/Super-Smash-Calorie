package fr.rjayez.supersmashcalorie.app

import android.app.Application
import fr.rjayez.supersmashcalorie.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SmashApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SmashApplication)
            modules(appModules)
        }
    }
}
