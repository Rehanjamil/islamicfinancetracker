package com.rehanthedev.iftapp.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rehanthedev.iftapp.data.storage.createPlatformTrackerRepository
import com.rehanthedev.iftapp.domain.service.TrackerInsightGenerator
import com.rehanthedev.iftapp.domain.service.TrackerSummaryCalculator
import com.rehanthedev.iftapp.domain.usecase.GetDashboardSummaryUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerInsightsUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerSnapshotUseCase
import com.rehanthedev.iftapp.presentation.dashboard.DashboardViewModel

object TrackerAppContainer {
    private val repository by lazy { createPlatformTrackerRepository() }
    private val summaryCalculator = TrackerSummaryCalculator()
    private val insightGenerator = TrackerInsightGenerator()

    private val getTrackerSnapshot = GetTrackerSnapshotUseCase(repository)
    private val getDashboardSummary = GetDashboardSummaryUseCase(summaryCalculator)
    private val getTrackerInsights = GetTrackerInsightsUseCase(insightGenerator)

    fun createDashboardViewModel(platformName: String): DashboardViewModel = DashboardViewModel(
        platformName = platformName,
        repository = repository,
        getTrackerSnapshot = getTrackerSnapshot,
        getDashboardSummary = getDashboardSummary,
        getTrackerInsights = getTrackerInsights,
    )

    fun dashboardViewModelFactory(platformName: String): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            createDashboardViewModel(platformName)
        }
    }
}
