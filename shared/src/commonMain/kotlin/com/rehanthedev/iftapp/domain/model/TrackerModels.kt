package com.rehanthedev.iftapp.domain.model

enum class AccountCategory {
    CASH,
    SAVINGS,
    INVESTMENT,
    PROPERTY,
    LIABILITY,
}

enum class ShariahStatus {
    HALAL,
    REVIEW,
    ACTION_REQUIRED,
}

enum class TransactionType {
    INCOME,
    EXPENSE,
    CHARITY,
    TRANSFER,
}

enum class InsightTone {
    Stable,
    Watch,
    Action,
}

data class FinanceAccount(
    val id: String,
    val name: String,
    val category: AccountCategory,
    val balance: Double,
    val shariahStatus: ShariahStatus,
    val note: String,
)

data class FinanceTransaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val categoryLabel: String,
    val accountName: String,
    val dateLabel: String,
)

data class SavingsGoal(
    val id: String,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val deadlineLabel: String,
    val purpose: String,
)

data class TrackerInsight(
    val title: String,
    val detail: String,
    val tone: InsightTone,
)

data class DashboardSummary(
    val totalAssets: Double,
    val totalLiabilities: Double,
    val halalAssets: Double,
    val reviewAssets: Double,
    val monthlyIncome: Double,
    val monthlyExpenses: Double,
    val charityOutflow: Double,
    val monthlySurplus: Double,
    val savingsRate: Double,
    val zakatableAssets: Double,
    val estimatedZakat: Double,
) {
    val netWorth: Double
        get() = totalAssets - totalLiabilities
}

data class TrackerSnapshot(
    val accounts: List<FinanceAccount>,
    val transactions: List<FinanceTransaction>,
    val goals: List<SavingsGoal>,
)
