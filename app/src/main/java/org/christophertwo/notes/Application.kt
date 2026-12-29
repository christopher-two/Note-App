package org.christophertwo.notes

import android.app.Application
import org.christophertwo.notes.di.DataModule
import org.christophertwo.notes.di.DomainModule
import org.christophertwo.notes.di.PresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.logger.Level

class Application : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@Application)
            allowOverride(true)
            printLogger(Level.DEBUG)
            modules(
                DataModule.module,
                DomainModule.module,
                PresentationModule.module
            )
        }
    }
}
