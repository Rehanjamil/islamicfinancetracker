package com.rehanthedev.iftapp.domain.usecase

import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.repository.TrackerRepository

class GetTrackerSnapshotUseCase(
    private val repository: TrackerRepository,
) {
    operator fun invoke(): TrackerSnapshot = repository.getTrackerSnapshot()
}
