package com.rehanthedev.iftapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rehanthedev.iftapp.di.TrackerAppContainer
import com.rehanthedev.iftapp.presentation.dashboard.DashboardScreen
import com.rehanthedev.iftapp.presentation.dashboard.DashboardViewModel
import com.rehanthedev.iftapp.ui.theme.TrackerTheme

@Composable
@Preview
fun App() {
    val platformName = remember { getPlatform().name }

    TrackerTheme {
        val dashboardViewModel = if (LocalInspectionMode.current) {
            remember(platformName) {
                TrackerAppContainer.createDashboardViewModel(platformName)
            }
        } else {
            viewModel<DashboardViewModel>(
                factory = remember(platformName) {
                    TrackerAppContainer.dashboardViewModelFactory(platformName)
                },
            )
        }

        DashboardScreen(
            state = dashboardViewModel.uiState,
            onSaveAccount = dashboardViewModel::saveAccount,
            onDeleteAccount = dashboardViewModel::deleteAccount,
            onSaveTransaction = dashboardViewModel::saveTransaction,
            onDeleteTransaction = dashboardViewModel::deleteTransaction,
            onSaveGoal = dashboardViewModel::saveGoal,
            onDeleteGoal = dashboardViewModel::deleteGoal,
        )
    }
}
