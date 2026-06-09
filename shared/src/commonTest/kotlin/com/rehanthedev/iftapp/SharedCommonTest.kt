package com.rehanthedev.iftapp

import com.rehanthedev.iftapp.data.repository.SampleTrackerRepository
import kotlin.test.Test
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun sample_repository_contains_accounts() {
        val snapshot = SampleTrackerRepository().getTrackerSnapshot()

        assertTrue(snapshot.accounts.isNotEmpty())
        assertTrue(snapshot.transactions.isNotEmpty())
    }
}
