package com.hindimate.domain.repository

import com.hindimate.domain.model.EntitlementStatus
import com.hindimate.domain.model.ProPlan
import kotlinx.coroutines.flow.StateFlow

/**
 * Contract for Google Play Billing + backend-verified subscription entitlements.
 * Replaceable without altering UI or domain use cases.
 */
interface EntitlementRepository {
    val entitlement: StateFlow<EntitlementStatus>

    fun availablePlans(): List<ProPlan>

    suspend fun refreshEntitlements(): EntitlementStatus
}
