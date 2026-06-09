package com.rehanthedev.iftapp.data.repository

import app.cash.sqldelight.db.SqlDriver
import com.rehanthedev.iftapp.database.TrackerDatabase
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.repository.TrackerRepository

class SqlDelightTrackerRepository(
    driver: SqlDriver,
    private val seedRepository: TrackerRepository = SampleTrackerRepository(),
) : TrackerRepository {
    private val database = TrackerDatabase(driver)
    private val accountQueries = database.accountEntityQueries
    private val transactionQueries = database.transactionEntityQueries
    private val goalQueries = database.goalEntityQueries

    override fun getTrackerSnapshot(): TrackerSnapshot = TrackerSnapshot(
        accounts = accountQueries.selectAllAccounts(::mapAccount).executeAsList(),
        transactions = transactionQueries.selectAllTransactions(::mapTransaction).executeAsList(),
        goals = goalQueries.selectAllGoals(::mapGoal).executeAsList(),
    )

    override fun getAccount(id: String): FinanceAccount? = accountQueries.selectAccountById(id, ::mapAccount).executeAsOneOrNull()

    override fun createAccount(account: FinanceAccount) {
        accountQueries.insertAccount(
            id = account.id,
            sort_index = accountQueries.selectNextAccountSortIndex().executeAsOne(),
            name = account.name,
            category = account.category.name,
            balance = account.balance,
            shariah_status = account.shariahStatus.name,
            note = account.note,
        )
    }

    override fun updateAccount(account: FinanceAccount) {
        accountQueries.updateAccount(
            name = account.name,
            category = account.category.name,
            balance = account.balance,
            shariah_status = account.shariahStatus.name,
            note = account.note,
            id = account.id,
        )
    }

    override fun deleteAccount(id: String) {
        accountQueries.deleteAccountById(id)
    }

    override fun getTransaction(id: String): FinanceTransaction? =
        transactionQueries.selectTransactionById(id, ::mapTransaction).executeAsOneOrNull()

    override fun createTransaction(transaction: FinanceTransaction) {
        transactionQueries.insertTransaction(
            id = transaction.id,
            sort_index = transactionQueries.selectNextTransactionSortIndex().executeAsOne(),
            title = transaction.title,
            amount = transaction.amount,
            type = transaction.type.name,
            category_label = transaction.categoryLabel,
            account_name = transaction.accountName,
            date_label = transaction.dateLabel,
        )
    }

    override fun updateTransaction(transaction: FinanceTransaction) {
        transactionQueries.updateTransaction(
            title = transaction.title,
            amount = transaction.amount,
            type = transaction.type.name,
            category_label = transaction.categoryLabel,
            account_name = transaction.accountName,
            date_label = transaction.dateLabel,
            id = transaction.id,
        )
    }

    override fun deleteTransaction(id: String) {
        transactionQueries.deleteTransactionById(id)
    }

    override fun getGoal(id: String): SavingsGoal? = goalQueries.selectGoalById(id, ::mapGoal).executeAsOneOrNull()

    override fun createGoal(goal: SavingsGoal) {
        goalQueries.insertGoal(
            id = goal.id,
            sort_index = goalQueries.selectNextGoalSortIndex().executeAsOne(),
            title = goal.title,
            target_amount = goal.targetAmount,
            current_amount = goal.currentAmount,
            deadline_label = goal.deadlineLabel,
            purpose = goal.purpose,
        )
    }

    override fun updateGoal(goal: SavingsGoal) {
        goalQueries.updateGoal(
            title = goal.title,
            target_amount = goal.targetAmount,
            current_amount = goal.currentAmount,
            deadline_label = goal.deadlineLabel,
            purpose = goal.purpose,
            id = goal.id,
        )
    }

    override fun deleteGoal(id: String) {
        goalQueries.deleteGoalById(id)
    }

    private fun seedIfEmpty() {
        if (accountQueries.countAccounts().executeAsOne() > 0L) return

        val snapshot = seedRepository.getTrackerSnapshot()
        database.transaction {
            accountQueries.deleteAllAccounts()
            transactionQueries.deleteAllTransactions()
            goalQueries.deleteAllGoals()

            snapshot.accounts.forEachIndexed { index, account ->
                accountQueries.insertAccount(
                    id = account.id,
                    sort_index = index.toLong(),
                    name = account.name,
                    category = account.category.name,
                    balance = account.balance,
                    shariah_status = account.shariahStatus.name,
                    note = account.note,
                )
            }

            snapshot.transactions.forEachIndexed { index, transaction ->
                transactionQueries.insertTransaction(
                    id = transaction.id,
                    sort_index = index.toLong(),
                    title = transaction.title,
                    amount = transaction.amount,
                    type = transaction.type.name,
                    category_label = transaction.categoryLabel,
                    account_name = transaction.accountName,
                    date_label = transaction.dateLabel,
                )
            }

            snapshot.goals.forEachIndexed { index, goal ->
                goalQueries.insertGoal(
                    id = goal.id,
                    sort_index = index.toLong(),
                    title = goal.title,
                    target_amount = goal.targetAmount,
                    current_amount = goal.currentAmount,
                    deadline_label = goal.deadlineLabel,
                    purpose = goal.purpose,
                )
            }
        }
    }

    private fun mapAccount(
        id: String,
        name: String,
        category: String,
        balance: Double,
        shariahStatus: String,
        note: String,
    ): FinanceAccount = FinanceAccount(
        id = id,
        name = name,
        category = enumValueOf(category),
        balance = balance,
        shariahStatus = enumValueOf(shariahStatus),
        note = note,
    )

    private fun mapTransaction(
        id: String,
        title: String,
        amount: Double,
        type: String,
        categoryLabel: String,
        accountName: String,
        dateLabel: String,
    ): FinanceTransaction = FinanceTransaction(
        id = id,
        title = title,
        amount = amount,
        type = enumValueOf(type),
        categoryLabel = categoryLabel,
        accountName = accountName,
        dateLabel = dateLabel,
    )

    private fun mapGoal(
        id: String,
        title: String,
        targetAmount: Double,
        currentAmount: Double,
        deadlineLabel: String,
        purpose: String,
    ): SavingsGoal = SavingsGoal(
        id = id,
        title = title,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        deadlineLabel = deadlineLabel,
        purpose = purpose,
    )

    private inline fun <reified T : Enum<T>> enumValueOf(name: String): T = kotlin.enumValueOf(name)
}
