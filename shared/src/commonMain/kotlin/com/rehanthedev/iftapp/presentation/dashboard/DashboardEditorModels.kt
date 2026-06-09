package com.rehanthedev.iftapp.presentation.dashboard

import com.rehanthedev.iftapp.domain.model.AccountCategory
import com.rehanthedev.iftapp.domain.model.FinanceAccount
import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.SavingsGoal
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TransactionType

data class AccountEditorInput(
    val id: String? = null,
    val name: String = "",
    val category: AccountCategory = AccountCategory.CASH,
    val balance: String = "",
    val shariahStatus: ShariahStatus = ShariahStatus.HALAL,
    val note: String = "",
) {
    val isEditing: Boolean
        get() = id != null

    val canSave: Boolean
        get() = name.isNotBlank() && balance.toDoubleOrNull() != null
}

data class TransactionEditorInput(
    val id: String? = null,
    val title: String = "",
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryLabel: String = "",
    val accountName: String = "",
    val dateLabel: String = "",
) {
    val isEditing: Boolean
        get() = id != null

    val canSave: Boolean
        get() = title.isNotBlank() && amount.toDoubleOrNull() != null && categoryLabel.isNotBlank() && accountName.isNotBlank() && dateLabel.isNotBlank()
}

data class GoalEditorInput(
    val id: String? = null,
    val title: String = "",
    val targetAmount: String = "",
    val currentAmount: String = "",
    val deadlineLabel: String = "",
    val purpose: String = "",
) {
    val isEditing: Boolean
        get() = id != null

    val canSave: Boolean
        get() = title.isNotBlank() && targetAmount.toDoubleOrNull() != null && currentAmount.toDoubleOrNull() != null && deadlineLabel.isNotBlank() && purpose.isNotBlank()
}

fun FinanceAccount.toEditorInput(): AccountEditorInput = AccountEditorInput(
    id = id,
    name = name,
    category = category,
    balance = balance.toPlainString(),
    shariahStatus = shariahStatus,
    note = note,
)

fun FinanceTransaction.toEditorInput(): TransactionEditorInput = TransactionEditorInput(
    id = id,
    title = title,
    amount = amount.toPlainString(),
    type = type,
    categoryLabel = categoryLabel,
    accountName = accountName,
    dateLabel = dateLabel,
)

fun SavingsGoal.toEditorInput(): GoalEditorInput = GoalEditorInput(
    id = id,
    title = title,
    targetAmount = targetAmount.toPlainString(),
    currentAmount = currentAmount.toPlainString(),
    deadlineLabel = deadlineLabel,
    purpose = purpose,
)

private fun Double.toPlainString(): String = if (this % 1.0 == 0.0) {
    toLong().toString()
} else {
    toString()
}
