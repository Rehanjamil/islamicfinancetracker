package com.rehanthedev.iftapp.domain.usecase

import com.rehanthedev.iftapp.domain.model.DashboardSummary
import com.rehanthedev.iftapp.domain.model.TrackerInsight
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.service.TrackerInsightGenerator

class GetTrackerInsightsUseCase(
    private val generator: TrackerInsightGenerator,
) {
    operator fun invoke(
        snapshot: TrackerSnapshot,
        summary: DashboardSummary,
    ): List<TrackerInsight> = generator(snapshot, summary)
}
