package com.rehanthedev.iftapp.domain.service

import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.DashboardSummary
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.model.TransactionType

class TrackerSummaryCalculator {
    private val zakatableCategories = setOf(
        AccountCategory.CASH,
        AccountCategory.SAVINGS,
        AccountCategory.INVESTMENT,
    )

    operator fun invoke(snapshot: TrackerSnapshot): DashboardSummary {
        val totalAssets = snapshot.accounts
            .filterNot { it.category == AccountCategory.LIABILITY }
            .sumOf { it.balance }
        val totalLiabilities = snapshot.accounts
            .filter { it.category == AccountCategory.LIABILITY }
            .sumOf { it.balance }
        val halalAssets = snapshot.accounts
            .filter { it.category != AccountCategory.LIABILITY && it.shariahStatus == ShariahStatus.HALAL }
            .sumOf { it.balance }
        val reviewAssets = snapshot.accounts
            .filter { it.category != AccountCategory.LIABILITY && it.shariahStatus == ShariahStatus.REVIEW }
            .sumOf { it.balance }
        val monthlyIncome = snapshot.transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val monthlyExpenses = snapshot.transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val charityOutflow = snapshot.transactions
            .filter { it.type == TransactionType.CHARITY }
            .sumOf { it.amount }
        val monthlySurplus = monthlyIncome - monthlyExpenses - charityOutflow
        val savingsRate = if (monthlyIncome > 0.0) {
            (monthlySurplus / monthlyIncome).coerceAtLeast(0.0)
        } else {
            0.0
        }
        val zakatableAssets = snapshot.accounts
            .filter { it.category in zakatableCategories && it.shariahStatus != ShariahStatus.ACTION_REQUIRED }
            .sumOf { it.balance }
            .minus(totalLiabilities)
            .coerceAtLeast(0.0)

        return DashboardSummary(
            totalAssets = totalAssets,
            totalLiabilities = totalLiabilities,
            halalAssets = halalAssets,
            reviewAssets = reviewAssets,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            charityOutflow = charityOutflow,
            monthlySurplus = monthlySurplus,
            savingsRate = savingsRate,
            zakatableAssets = zakatableAssets,
            estimatedZakat = zakatableAssets * 0.025,
        )
    }
}
