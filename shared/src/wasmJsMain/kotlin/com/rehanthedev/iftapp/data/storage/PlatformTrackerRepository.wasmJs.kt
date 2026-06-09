package com.rehanthedev.iftapp.data.storage

import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.domain.repository.TrackerRepository

actual fun createPlatformTrackerRepository(): TrackerRepository = SampleTrackerRepository()
