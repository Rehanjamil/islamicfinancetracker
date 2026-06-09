package com.rehanthedev.iftapp.presentation.dashboard

import com.rehanthedev.iftapp.domain.model.DashboardSummary
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.TrackerInsight

enum class DashboardSection(val label: String) {
    OVERVIEW("Overview"),
    ACCOUNTS("Accounts"),
    ACTIVITY("Activity"),
    GOALS("Goals"),
}

data class RoadmapStep(
    val index: String,
    val text: String,
)

data class DashboardUiState(
    val platformName: String,
    val summary: DashboardSummary,
    val insights: List<TrackerInsight>,
    val accounts: List<FinanceAccount>,
    val transactions: List<FinanceTransaction>,
    val goals: List<SavingsGoal>,
    val roadmap: List<RoadmapStep>,
)
