package com.rehanthedev.iftapp.data.storage

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.data.repository.SqlDelightTrackerRepository
import com.rehanthedev.iftapp.database.TrackerDatabase
import com.rehanthedev.iftapp.domain.repository.TrackerRepository

private lateinit var applicationContext: Context

fun initializeTrackerStorage(context: Context) {
    applicationContext = context.applicationContext
}

actual fun createPlatformTrackerRepository(): TrackerRepository {
    check(::applicationContext.isInitialized) {
        "initializeTrackerStorage(context) must be called before creating the repository on Android."
    }

    return SqlDelightTrackerRepository(
        driver = AndroidSqliteDriver(TrackerDatabase.Schema, applicationContext, DATABASE_NAME),
        seedRepository = SampleTrackerRepository(),
    )
}

private const val DATABASE_NAME = "islamic_finance_tracker.db"
