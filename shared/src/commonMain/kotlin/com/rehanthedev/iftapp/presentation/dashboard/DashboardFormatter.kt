package com.rehanthedev.iftapp.presentation.dashboard

import com.rehanthedev.iftapp.domain.model.FinanceTransaction
import com.rehanthedev.iftapp.domain.model.TransactionType
import kotlin.math.abs
import kotlin.math.roundToLong

fun formatMoney(
    amount: Double,
    currency: String = "PKR",
    showPlus: Boolean = false,
): String {
    val rounded = amount.roundToLong()
    val sign = when {
        rounded < 0 -> "-"
        rounded > 0 && showPlus -> "+"
        else -> ""
    }

    return "$sign$currency ${groupThousands(abs(rounded))}"
}

fun percent(value: Float): String = "${(value.coerceIn(0f, 1f) * 100).roundToLong()}%"

fun goalProgress(goal: com.rehanthedev.iftapp.domain.model.SavingsGoal): Float = when {
    goal.targetAmount <= 0.0 -> 0f
    goal.currentAmount >= goal.targetAmount -> 1f
    else -> (goal.currentAmount / goal.targetAmount).toFloat()
}

fun transactionAmountLabel(transaction: FinanceTransaction): String = when (transaction.type) {
    TransactionType.INCOME -> formatMoney(transaction.amount, showPlus = true)
    TransactionType.EXPENSE,
    TransactionType.CHARITY -> formatMoney(-transaction.amount)
    TransactionType.TRANSFER -> formatMoney(transaction.amount)
}

private fun groupThousands(value: Long): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits

    val grouped = StringBuilder()
    digits.forEachIndexed { index, char ->
        if (index > 0 && (digits.length - index) % 3 == 0) {
            grouped.append(',')
        }
        grouped.append(char)
    }
    return grouped.toString()
}
