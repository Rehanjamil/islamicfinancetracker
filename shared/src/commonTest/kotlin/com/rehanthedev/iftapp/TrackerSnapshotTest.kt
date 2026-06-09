package com.rehanthedev.iftapp

import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import com.rehanthedev.iftapp.domain.model.InsightTone
import com.rehanthedev.iftapp.domain.service.TrackerInsightGenerator
import com.rehanthedev.iftapp.domain.service.TrackerSummaryCalculator
import com.rehanthedev.iftapp.presentation.dashboard.formatMoney
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TrackerSnapshotTest {
    private val repository = SampleTrackerRepository()
    private val summaryCalculator = TrackerSummaryCalculator()
    private val insightGenerator = TrackerInsightGenerator()

    @Test
    fun summary_calculates_expected_totals_for_sample_data() {
        val snapshot = repository.getTrackerSnapshot()
        val summary = summaryCalculator(snapshot)

        assertEquals(3_945_000.0, summary.totalAssets)
        assertEquals(72_000.0, summary.totalLiabilities)
        assertEquals(3_765_000.0, summary.halalAssets)
        assertEquals(180_000.0, summary.reviewAssets)
        assertEquals(410_000.0, summary.monthlyIncome)
        assertEquals(124_500.0, summary.monthlyExpenses)
        assertEquals(31_500.0, summary.charityOutflow)
        assertEquals(254_000.0, summary.monthlySurplus)
        assertEquals(1_173_000.0, summary.zakatableAssets)
        assertEquals(29_325.0, summary.estimatedZakat)
    }

    @Test
    fun insights_include_action_when_non_compliant_debt_exists() {
        val snapshot = repository.getTrackerSnapshot()
        val summary = summaryCalculator(snapshot)
        val insights = insightGenerator(snapshot, summary)

        assertTrue(insights.any { it.tone == InsightTone.Action })
        assertTrue(insights.any { it.title.contains("non-compliant", ignoreCase = true) })
    }

    @Test
    fun money_formatter_groups_thousands_and_signs() {
        assertEquals("PKR 1,250,000", formatMoney(1_250_000.0))
        assertEquals("+PKR 18,000", formatMoney(18_000.0, showPlus = true))
        assertEquals("-PKR 72,000", formatMoney(-72_000.0))
    }
}
