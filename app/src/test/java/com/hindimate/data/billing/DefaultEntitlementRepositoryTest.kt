package com.hindimate.data.billing

import com.hindimate.domain.model.ProBillingPeriod
import com.hindimate.domain.model.SubscriptionTier
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultEntitlementRepositoryTest {

    @Test
    fun `default repository honestly reports free tier until store SKUs go live`() = runTest {
        val repo = DefaultEntitlementRepository()
        val initial = repo.entitlement.value
        assertEquals(SubscriptionTier.FREE, initial.tier)
        assertFalse(initial.isPro)
        assertFalse(initial.isBillingConfigured)

        val refreshed = repo.refreshEntitlements()
        assertEquals(initial, refreshed)
    }

    @Test
    fun `availablePlans exposes monthly and annual INR plans`() {
        val repo = DefaultEntitlementRepository()
        val plans = repo.availablePlans()
        assertEquals(2, plans.size)
        assertTrue(plans.any { it.billingPeriod == ProBillingPeriod.MONTHLY && it.priceDisplay.contains("₹49") })
        assertTrue(plans.any { it.billingPeriod == ProBillingPeriod.ANNUAL && it.priceDisplay.contains("₹399") })
    }
}
