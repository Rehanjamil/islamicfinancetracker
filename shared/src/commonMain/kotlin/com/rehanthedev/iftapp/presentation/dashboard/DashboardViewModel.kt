package com.rehanthedev.iftapp.presentation.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.repository.TrackerRepository
import com.rehanthedev.iftapp.domain.usecase.GetDashboardSummaryUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerInsightsUseCase
import com.rehanthedev.iftapp.domain.usecase.GetTrackerSnapshotUseCase
import kotlin.random.Random

class DashboardViewModel(
    private val platformName: String,
    private val repository: TrackerRepository,
    private val getTrackerSnapshot: GetTrackerSnapshotUseCase,
    private val getDashboardSummary: GetDashboardSummaryUseCase,
    private val getTrackerInsights: GetTrackerInsightsUseCase,
) : ViewModel() {
    var uiState by mutableStateOf(buildState())
        private set

    fun refresh() {
        uiState = buildState()
    }

    fun saveAccount(input: AccountEditorInput) {
        val account = input.toDomain {
            generateUniqueId(prefix = "acc", seed = input.name, exists = repository::getAccount)
        } ?: return

        if (input.isEditing) {
            repository.updateAccount(account)
        } else {
            repository.createAccount(account)
        }
        refresh()
    }

    fun deleteAccount(id: String) {
        repository.deleteAccount(id)
        refresh()
    }

    fun saveTransaction(input: TransactionEditorInput) {
        val transaction = input.toDomain {
            generateUniqueId(prefix = "txn", seed = input.title, exists = repository::getTransaction)
        } ?: return

        if (input.isEditing) {
            repository.updateTransaction(transaction)
        } else {
            repository.createTransaction(transaction)
        }
        refresh()
    }

    fun deleteTransaction(id: String) {
        repository.deleteTransaction(id)
        refresh()
    }

    fun saveGoal(input: GoalEditorInput) {
        val goal = input.toDomain {
            generateUniqueId(prefix = "goal", seed = input.title, exists = repository::getGoal)
        } ?: return

        if (input.isEditing) {
            repository.updateGoal(goal)
        } else {
            repository.createGoal(goal)
        }
        refresh()
    }

    fun deleteGoal(id: String) {
        repository.deleteGoal(id)
        refresh()
    }

    private fun buildState(): DashboardUiState {
        val snapshot = getTrackerSnapshot()
        val summary = getDashboardSummary(snapshot)
        val insights = getTrackerInsights(snapshot, summary)

        return DashboardUiState(
            platformName = platformName,
            summary = summary,
            insights = insights,
            accounts = snapshot.accounts,
            transactions = snapshot.transactions,
            goals = snapshot.goals,
            roadmap = listOf(
                RoadmapStep("1", "Add account and transaction search, filters, and sort controls."),
                RoadmapStep("2", "Model real zakat settings: nisab source, haul date, purification, and exclusions."),
                RoadmapStep("3", "Connect CSV or bank imports so CRUD does not rely on manual entry."),
            ),
        )
    }

    private fun AccountEditorInput.toDomain(generateId: () -> String): FinanceAccount? {
        val balanceValue = balance.toDoubleOrNull() ?: return null
        val normalizedName = name.trim()
        if (normalizedName.isEmpty()) return null

        return FinanceAccount(
            id = id ?: generateId(),
            name = normalizedName,
            category = category,
            balance = balanceValue,
            shariahStatus = shariahStatus,
            note = note.trim(),
        )
    }

    private fun TransactionEditorInput.toDomain(generateId: () -> String): FinanceTransaction? {
        val amountValue = amount.toDoubleOrNull() ?: return null
        val normalizedTitle = title.trim()
        val normalizedCategory = categoryLabel.trim()
        val normalizedAccountName = accountName.trim()
        val normalizedDateLabel = dateLabel.trim()
        if (
            normalizedTitle.isEmpty() ||
            normalizedCategory.isEmpty() ||
            normalizedAccountName.isEmpty() ||
            normalizedDateLabel.isEmpty()
        ) {
            return null
        }

        return FinanceTransaction(
            id = id ?: generateId(),
            title = normalizedTitle,
            amount = amountValue,
            type = type,
            categoryLabel = normalizedCategory,
            accountName = normalizedAccountName,
            dateLabel = normalizedDateLabel,
        )
    }

    private fun GoalEditorInput.toDomain(generateId: () -> String): SavingsGoal? {
        val targetAmountValue = targetAmount.toDoubleOrNull() ?: return null
        val currentAmountValue = currentAmount.toDoubleOrNull() ?: return null
        val normalizedTitle = title.trim()
        val normalizedDeadline = deadlineLabel.trim()
        val normalizedPurpose = purpose.trim()
        if (normalizedTitle.isEmpty() || normalizedDeadline.isEmpty() || normalizedPurpose.isEmpty()) {
            return null
        }

        return SavingsGoal(
            id = id ?: generateId(),
            title = normalizedTitle,
            targetAmount = targetAmountValue,
            currentAmount = currentAmountValue,
            deadlineLabel = normalizedDeadline,
            purpose = normalizedPurpose,
        )
    }

    private fun <T> generateUniqueId(
        prefix: String,
        seed: String,
        exists: (String) -> T?,
    ): String {
        repeat(20) {
            val candidate = buildString {
                append(prefix)
                append('_')
                append(slug(seed))
                append('_')
                append(Random.nextInt(1000, 9999))
            }
            if (exists(candidate) == null) return candidate
        }
        error("Failed to generate a unique id for $prefix")
    }

    private fun slug(value: String): String = value
        .lowercase()
        .map { character -> if (character.isLetterOrDigit()) character else '_' }
        .joinToString(separator = "")
        .replace(Regex("_+"), "_")
        .trim('_')
        .ifBlank { "item" }
}
