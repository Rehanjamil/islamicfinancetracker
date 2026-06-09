package com.rehanthedev.iftapp.domain.usecase

import com.rehanthedev.iftapp.domain.model.DashboardSummary
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.service.TrackerSummaryCalculator

class GetDashboardSummaryUseCase(
    private val calculator: TrackerSummaryCalculator,
) {
    operator fun invoke(snapshot: TrackerSnapshot): DashboardSummary = calculator(snapshot)
}
