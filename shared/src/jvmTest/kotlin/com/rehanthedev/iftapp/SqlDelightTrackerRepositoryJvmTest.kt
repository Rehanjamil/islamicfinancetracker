package com.rehanthedev.iftapp

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.data.repository.SqlDelightTrackerRepository
import com.rehanthedev.iftapp.database.TrackerDatabase
import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TransactionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SqlDelightTrackerRepositoryJvmTest {

    @Test
    fun sqlDelight_repository_seeds_once_and_reads_snapshot() {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            schema = TrackerDatabase.Schema,
        )

        val repository = SqlDelightTrackerRepository(
            driver = driver,
            seedRepository = SampleTrackerRepository(),
        )
        val firstSnapshot = repository.getTrackerSnapshot()
        val secondSnapshot = SqlDelightTrackerRepository(
            driver = driver,
            seedRepository = SampleTrackerRepository(),
        ).getTrackerSnapshot()

        assertEquals(6, firstSnapshot.accounts.size)
        assertEquals(7, firstSnapshot.transactions.size)
        assertEquals(3, firstSnapshot.goals.size)
        assertEquals(6, secondSnapshot.accounts.size)
        assertEquals(firstSnapshot, secondSnapshot)
    }

    @Test
    fun sqlDelight_repository_supports_crud_for_all_entities() {
        val repository = SqlDelightTrackerRepository(
            driver = JdbcSqliteDriver(
                url = JdbcSqliteDriver.IN_MEMORY,
                schema = TrackerDatabase.Schema,
            ),
            seedRepository = SampleTrackerRepository(),
        )

        val account = FinanceAccount(
            id = "acc_test_cash",
            name = "Test cash",
            category = AccountCategory.CASH,
            balance = 12_500.0,
            shariahStatus = ShariahStatus.HALAL,
            note = "Used by the CRUD test.",
        )
        repository.createAccount(account)
        repository.updateAccount(account.copy(balance = 19_000.0, note = "Updated"))
        assertEquals(19_000.0, assertNotNull(repository.getAccount(account.id)).balance)
        repository.deleteAccount(account.id)
        assertTrue(repository.getAccount(account.id) == null)

        val transaction = FinanceTransaction(
            id = "txn_test_cash",
            title = "Test deposit",
            amount = 12_500.0,
            type = TransactionType.INCOME,
            categoryLabel = "Test",
            accountName = "Test cash",
            dateLabel = "09 Jun",
        )
        repository.createTransaction(transaction)
        repository.updateTransaction(transaction.copy(type = TransactionType.TRANSFER, accountName = "Travel cash"))
        assertEquals(TransactionType.TRANSFER, assertNotNull(repository.getTransaction(transaction.id)).type)
        repository.deleteTransaction(transaction.id)
        assertTrue(repository.getTransaction(transaction.id) == null)

        val goal = SavingsGoal(
            id = "goal_test_cash",
            title = "Test goal",
            targetAmount = 250_000.0,
            currentAmount = 50_000.0,
            deadlineLabel = "2027",
            purpose = "Used by the CRUD test.",
        )
        repository.createGoal(goal)
        repository.updateGoal(goal.copy(currentAmount = 65_000.0, purpose = "Updated"))
        assertEquals(65_000.0, assertNotNull(repository.getGoal(goal.id)).currentAmount)
        repository.deleteGoal(goal.id)
        assertTrue(repository.getGoal(goal.id) == null)
    }
}
