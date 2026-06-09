package com.rehanthedev.iftapp.domain.service

import com.rehanthedev.iftapp.domain.model.DashboardSummary
import com.rehanthedev.iftapp.domain.model.InsightTone
import com.rehanthedev.iftapp.domain.model.ShariahStatus
import com.rehanthedev.iftapp.domain.model.TrackerInsight
import com.rehanthedev.iftapp.domain.model.TrackerSnapshot
import kotlin.math.roundToLong

class TrackerInsightGenerator {
    operator fun invoke(
        snapshot: TrackerSnapshot,
        summary: DashboardSummary,
    ): List<TrackerInsight> {
        val insights = mutableListOf<TrackerInsight>()
        val flaggedAccounts = snapshot.accounts.filter { it.shariahStatus != ShariahStatus.HALAL }

        if (flaggedAccounts.isNotEmpty()) {
            val actionAccounts = flaggedAccounts.filter { it.shariahStatus == ShariahStatus.ACTION_REQUIRED }
            insights += if (actionAccounts.isNotEmpty()) {
                TrackerInsight(
                    title = "Reduce non-compliant exposure",
                    detail = "${actionAccounts.size} account needs a disposal or refinancing plan to remove riba exposure.",
                    tone = InsightTone.Action,
                )
            } else {
                TrackerInsight(
                    title = "Review mixed-compliance positions",
                    detail = "${flaggedAccounts.size} account is marked for screening before you treat it as fully halal.",
                    tone = InsightTone.Watch,
                )
            }
        }

        insights += if (summary.monthlySurplus > 0.0) {
            TrackerInsight(
                title = "Positive monthly surplus",
                detail = "You are retaining ${formatMoney(summary.monthlySurplus)} this month. Route it into halal goals before lifestyle spend absorbs it.",
                tone = InsightTone.Stable,
            )
        } else {
            TrackerInsight(
                title = "Cash flow needs attention",
                detail = "This month is running at a deficit. Trim discretionary outflows before adding new investment exposure.",
                tone = InsightTone.Action,
            )
        }

        if (summary.estimatedZakat > 0.0) {
            insights += TrackerInsight(
                title = "Zakat estimate ready",
                detail = "Estimated annual zakat is ${formatMoney(summary.estimatedZakat)} on ${formatMoney(summary.zakatableAssets)} of eligible assets. Confirm nisab and haul before payment.",
                tone = InsightTone.Watch,
            )
        }

        val nearestGoal = snapshot.goals.maxByOrNull { goalProgress(it) }
        if (nearestGoal != null) {
            insights += TrackerInsight(
                title = "Closest goal: ${nearestGoal.title}",
                detail = "${percent(goalProgress(nearestGoal))} funded toward a target of ${formatMoney(nearestGoal.targetAmount)}.",
                tone = if (goalProgress(nearestGoal) >= 0.65f) InsightTone.Stable else InsightTone.Watch,
            )
        }

        return insights
    }

    private fun goalProgress(goal: com.rehanthedev.iftapp.domain.model.SavingsGoal): Float = when {
        goal.targetAmount <= 0.0 -> 0f
        goal.currentAmount >= goal.targetAmount -> 1f
        else -> (goal.currentAmount / goal.targetAmount).toFloat()
    }

    private fun formatMoney(amount: Double): String = "PKR ${amount.roundToLong().toString().reversed().chunked(3).joinToString(",").reversed()}"

    private fun percent(value: Float): String = "${(value.coerceIn(0f, 1f) * 100).roundToLong()}%"
}
