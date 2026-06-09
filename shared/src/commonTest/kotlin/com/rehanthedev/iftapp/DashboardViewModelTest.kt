package com.rehanthedev.iftapp

import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TransactionType
import com.rehanthedev.iftapp.domain.service.TrackerInsightGenerator
import com.rehanthedev.iftapp.domain.service.TrackerSummaryCalculator
import com.rehanthedev.iftapp.domain.usecase.GetDashboardSummaryUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerInsightsUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerSnapshotUseCase
import com.rehanthedev.iftapp.presentation.dashboard.AccountEditorInput
import com.rehanthedev.iftapp.presentation.dashboard.DashboardViewModel
import com.rehanthedev.iftapp.presentation.dashboard.GoalEditorInput
import com.rehanthedev.iftapp.presentation.dashboard.TransactionEditorInput
import com.rehanthedev.iftapp.presentation.dashboard.toEditorInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DashboardViewModelTest {
    private val repository = SampleTrackerRepository()
    private val summaryCalculator = TrackerSummaryCalculator()
    private val insightGenerator = TrackerInsightGenerator()

    private val viewModel = DashboardViewModel(
        platformName = "Test Platform",
        repository = repository,
        getTrackerSnapshot = GetTrackerSnapshotUseCase(repository),
        getDashboardSummary = GetDashboardSummaryUseCase(summaryCalculator),
        getTrackerInsights = GetTrackerInsightsUseCase(insightGenerator),
    )

    @Test
    fun viewModel_builds_dashboard_state_from_injected_dependencies() {
        val state = viewModel.uiState

        assertEquals("Test Platform", state.platformName)
        assertEquals(6, state.accounts.size)
        assertEquals(7, state.transactions.size)
        assertEquals(3, state.goals.size)
        assertTrue(state.insights.isNotEmpty())
        assertEquals(3, state.roadmap.size)
    }

    @Test
    fun viewModel_supports_account_transaction_and_goal_crud() {
        viewModel.saveAccount(
            AccountEditorInput(
                name = "Travel cash",
                category = AccountCategory.SAVINGS,
                balance = "75000",
                shariahStatus = ShariahStatus.HALAL,
                note = "Set aside for Umrah planning.",
            ),
        )
        val createdAccount = assertNotNull(viewModel.uiState.accounts.find { it.name == "Travel cash" })
        viewModel.saveAccount(createdAccount.toEditorInput().copy(balance = "90000", note = "Adjusted target reserve."))
        assertEquals(90_000.0, assertNotNull(viewModel.uiState.accounts.find { it.id == createdAccount.id }).balance)
        viewModel.deleteAccount(createdAccount.id)
        assertTrue(viewModel.uiState.accounts.none { it.id == createdAccount.id })

        viewModel.saveTransaction(
            TransactionEditorInput(
                title = "Bonus payout",
                amount = "42000",
                type = TransactionType.INCOME,
                categoryLabel = "Employment",
                accountName = "Meezan Current",
                dateLabel = "09 Jun",
            ),
        )
        val createdTransaction = assertNotNull(viewModel.uiState.transactions.find { it.title == "Bonus payout" })
        viewModel.saveTransaction(createdTransaction.toEditorInput().copy(type = TransactionType.CHARITY, categoryLabel = "Donation"))
        assertEquals(TransactionType.CHARITY, assertNotNull(viewModel.uiState.transactions.find { it.id == createdTransaction.id }).type)
        viewModel.deleteTransaction(createdTransaction.id)
        assertTrue(viewModel.uiState.transactions.none { it.id == createdTransaction.id })

        viewModel.saveGoal(
            GoalEditorInput(
                title = "Education fund",
                targetAmount = "500000",
                currentAmount = "85000",
                deadlineLabel = "2028",
                purpose = "Separate pool for school fees.",
            ),
        )
        val createdGoal = assertNotNull(viewModel.uiState.goals.find { it.title == "Education fund" })
        viewModel.saveGoal(createdGoal.toEditorInput().copy(currentAmount = "120000"))
        assertEquals(120_000.0, assertNotNull(viewModel.uiState.goals.find { it.id == createdGoal.id }).currentAmount)
        viewModel.deleteGoal(createdGoal.id)
        assertTrue(viewModel.uiState.goals.none { it.id == createdGoal.id })
    }
}
