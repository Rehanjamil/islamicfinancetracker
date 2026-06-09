package com.rehanthedev.iftapp.domain.repository

import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot

interface TrackerRepository {
    fun getTrackerSnapshot(): TrackerSnapshot

    fun getAccount(id: String): FinanceAccount?
    fun createAccount(account: FinanceAccount)
    fun updateAccount(account: FinanceAccount)
    fun deleteAccount(id: String)

    fun getTransaction(id: String): FinanceTransaction?
    fun createTransaction(transaction: FinanceTransaction)
    fun updateTransaction(transaction: FinanceTransaction)
    fun deleteTransaction(id: String)

    fun getGoal(id: String): SavingsGoal?
    fun createGoal(goal: SavingsGoal)
    fun updateGoal(goal: SavingsGoal)
    fun deleteGoal(id: String)
}
