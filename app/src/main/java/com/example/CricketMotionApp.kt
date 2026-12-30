package com.example

import android.app.Application
import com.example.data.ai.AiRepository
import com.example.data.ai.LocalSampleAiRepository
import com.example.data.db.AppDatabase
import com.example.data.prefs.UserPreferences
import com.example.data.repo.StudioRepository

class AppContainer(application: Application) {
    private val database: AppDatabase = AppDatabase.getInstance(application)
    private val preferences: UserPreferences = UserPreferences(application)

    val repository: StudioRepository = StudioRepository(
        templateDao = database.templateDao(),
        projectDao = database.projectDao(),
        jobDao = database.jobDao(),
        reportDao = database.reportDao(),
        preferences = preferences,
    )

    val aiRepository: AiRepository = LocalSampleAiRepository()
}

class CricketMotionApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
