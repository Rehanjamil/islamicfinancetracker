package com.rehanthedev.iftapp.data.storage

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.data.repository.SqlDelightTrackerRepository
import com.rehanthedev.iftapp.database.TrackerDatabase
import com.rehanthedev.iftapp.domain.repository.TrackerRepository
import java.io.File

actual fun createPlatformTrackerRepository(): TrackerRepository {
    val dataDirectory = File(System.getProperty("user.home"), ".islamic-finance-tracker")
    dataDirectory.mkdirs()
    val databaseFile = File(dataDirectory, DATABASE_NAME)

    return SqlDelightTrackerRepository(
        driver = JdbcSqliteDriver(
            url = "jdbc:sqlite:${databaseFile.absolutePath}",
            schema = TrackerDatabase.Schema,
        ),
        seedRepository = SampleTrackerRepository(),
    )
}

private const val DATABASE_NAME = "islamic_finance_tracker.db"
