package com.rehanthedev.iftapp.data.storage

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.data.repository.SqlDelightTrackerRepository
import com.rehanthedev.iftapp.database.TrackerDatabase
import com.rehanthedev.iftapp.domain.repository.TrackerRepository
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual fun createPlatformTrackerRepository(): TrackerRepository {
    val directory = requireNotNull(
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )?.path,
    )

    return SqlDelightTrackerRepository(
        driver = NativeSqliteDriver(TrackerDatabase.Schema, "$directory/$DATABASE_NAME"),
        seedRepository = SampleTrackerRepository(),
    )
}

private const val DATABASE_NAME = "islamic_finance_tracker.db"
