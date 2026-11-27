package com.rdagent.assistant

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class RdAgentApplication : Application() {
    @Inject
    lateinit var databaseOpener: FoundationDatabaseOpener

    override fun onCreate() {
        super.onCreate()
        databaseOpener.start()
    }
}
