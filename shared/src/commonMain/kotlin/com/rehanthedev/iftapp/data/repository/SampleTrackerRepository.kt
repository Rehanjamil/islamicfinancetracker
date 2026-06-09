package com.rehanthedev.iftapp.data.repository

import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import com.rehanthedev.iftapp.domain.model.TransactionType
import com.rehanthedev.iftapp.domain.repository.TrackerRepository

class SampleTrackerRepository(
    seedSnapshot: TrackerSnapshot = sampleTrackerSnapshot(),
) : TrackerRepository {
    private val accounts = seedSnapshot.accounts.toMutableList()
    private val transactions = seedSnapshot.transactions.toMutableList()
    private val goals = seedSnapshot.goals.toMutableList()

    override fun getTrackerSnapshot(): TrackerSnapshot = TrackerSnapshot(
        accounts = accounts.toList(),
        transactions = transactions.toList(),
        goals = goals.toList(),
    )

    override fun getAccount(id: String): FinanceAccount? = accounts.firstOrNull { it.id == id }

    override fun createAccount(account: FinanceAccount) {
        require(getAccount(account.id) == null) { "Account with id ${account.id} already exists." }
        accounts += account
    }

    override fun updateAccount(account: FinanceAccount) {
        val index = accounts.indexOfFirst { it.id == account.id }
        require(index >= 0) { "Account with id ${account.id} was not found." }
        accounts[index] = account
    }

    override fun deleteAccount(id: String) {
        accounts.removeAll { it.id == id }
    }

    override fun getTransaction(id: String): FinanceTransaction? = transactions.firstOrNull { it.id == id }

    override fun createTransaction(transaction: FinanceTransaction) {
        require(getTransaction(transaction.id) == null) { "Transaction with id ${transaction.id} already exists." }
        transactions += transaction
    }

    override fun updateTransaction(transaction: FinanceTransaction) {
        val index = transactions.indexOfFirst { it.id == transaction.id }
        require(index >= 0) { "Transaction with id ${transaction.id} was not found." }
        transactions[index] = transaction
    }

    override fun deleteTransaction(id: String) {
        transactions.removeAll { it.id == id }
    }

    override fun getGoal(id: String): SavingsGoal? = goals.firstOrNull { it.id == id }

    override fun createGoal(goal: SavingsGoal) {
        require(getGoal(goal.id) == null) { "Goal with id ${goal.id} already exists." }
        goals += goal
    }

    override fun updateGoal(goal: SavingsGoal) {
        val index = goals.indexOfFirst { it.id == goal.id }
        require(index >= 0) { "Goal with id ${goal.id} was not found." }
        goals[index] = goal
    }

    override fun deleteGoal(id: String) {
        goals.removeAll { it.id == id }
    }
}

private fun sampleTrackerSnapshot(): TrackerSnapshot = TrackerSnapshot(
    accounts = listOf(
        FinanceAccount(
            id = "acc_meezan_current",
            name = "Meezan Current",
            category = AccountCategory.CASH,
            balance = 380_000.0,
            shariahStatus = ShariahStatus.HALAL,
            note = "Daily spending and salary settlement account.",
        ),
        FinanceAccount(
            id = "acc_emergency",
            name = "Emergency Cash Reserve",
            category = AccountCategory.SAVINGS,
            balance = 445_000.0,
            shariahStatus = ShariahStatus.HALAL,
            note = "Held for 6 months of household expenses.",
        ),
        FinanceAccount(
            id = "acc_sukuk_fund",
            name = "Sukuk Income Fund",
            category = AccountCategory.INVESTMENT,
            balance = 240_000.0,
            shariahStatus = ShariahStatus.HALAL,
            note = "Low-volatility income sleeve screened for shariah compliance.",
        ),
        FinanceAccount(
            id = "acc_equities",
            name = "Equity Screening Pool",
            category = AccountCategory.INVESTMENT,
            balance = 180_000.0,
            shariahStatus = ShariahStatus.REVIEW,
            note = "Requires quarterly purification and sector screening review.",
        ),
        FinanceAccount(
            id = "acc_apartment",
            name = "Family Apartment Equity",
            category = AccountCategory.PROPERTY,
            balance = 2_700_000.0,
            shariahStatus = ShariahStatus.HALAL,
            note = "Primary residence equity tracked separately from zakatable assets.",
        ),
        FinanceAccount(
            id = "acc_credit_card",
            name = "Conventional Card Balance",
            category = AccountCategory.LIABILITY,
            balance = 72_000.0,
            shariahStatus = ShariahStatus.ACTION_REQUIRED,
            note = "Prioritize full settlement to eliminate interest-bearing debt.",
        ),
    ),
    transactions = listOf(
        FinanceTransaction(
            id = "txn_salary",
            title = "Salary credited",
            amount = 325_000.0,
            type = TransactionType.INCOME,
            categoryLabel = "Employment",
            accountName = "Meezan Current",
            dateLabel = "02 Jun",
        ),
        FinanceTransaction(
            id = "txn_freelance",
            title = "Freelance app retainer",
            amount = 85_000.0,
            type = TransactionType.INCOME,
            categoryLabel = "Side income",
            accountName = "Meezan Current",
            dateLabel = "05 Jun",
        ),
        FinanceTransaction(
            id = "txn_rent",
            title = "Home rent and utilities",
            amount = 72_000.0,
            type = TransactionType.EXPENSE,
            categoryLabel = "Household",
            accountName = "Meezan Current",
            dateLabel = "03 Jun",
        ),
        FinanceTransaction(
            id = "txn_groceries",
            title = "Groceries and essentials",
            amount = 38_000.0,
            type = TransactionType.EXPENSE,
            categoryLabel = "Family",
            accountName = "Meezan Current",
            dateLabel = "06 Jun",
        ),
        FinanceTransaction(
            id = "txn_takaful",
            title = "Takaful contribution",
            amount = 14_500.0,
            type = TransactionType.EXPENSE,
            categoryLabel = "Protection",
            accountName = "Meezan Current",
            dateLabel = "06 Jun",
        ),
        FinanceTransaction(
            id = "txn_zakat",
            title = "Zakat distribution",
            amount = 25_000.0,
            type = TransactionType.CHARITY,
            categoryLabel = "Obligation",
            accountName = "Meezan Current",
            dateLabel = "07 Jun",
        ),
        FinanceTransaction(
            id = "txn_purification",
            title = "Dividend purification reserve",
            amount = 6_500.0,
            type = TransactionType.CHARITY,
            categoryLabel = "Purification",
            accountName = "Meezan Current",
            dateLabel = "07 Jun",
        ),
    ),
    goals = listOf(
        SavingsGoal(
            id = "goal_emergency",
            title = "Emergency fund",
            targetAmount = 900_000.0,
            currentAmount = 445_000.0,
            deadlineLabel = "Dec 2026",
            purpose = "Reach six months of family expenses without using debt.",
        ),
        SavingsGoal(
            id = "goal_hajj",
            title = "Hajj reserve",
            targetAmount = 3_000_000.0,
            currentAmount = 640_000.0,
            deadlineLabel = "2029",
            purpose = "Long-horizon savings bucket separated from regular investments.",
        ),
        SavingsGoal(
            id = "goal_qard_hasan",
            title = "Qard Hasan support pool",
            targetAmount = 250_000.0,
            currentAmount = 120_000.0,
            deadlineLabel = "Ramadan 2027",
            purpose = "Liquid pool for family support or benevolent loans.",
        ),
    ),
)
