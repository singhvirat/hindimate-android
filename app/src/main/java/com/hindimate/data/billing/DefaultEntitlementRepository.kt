package com.hindimate.data.billing

import com.hindimate.domain.model.EntitlementStatus
import com.hindimate.domain.model.ProBillingPeriod
import com.hindimate.domain.model.ProPlan
import com.hindimate.domain.model.SubscriptionTier
import com.hindimate.domain.repository.EntitlementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Honest pre-Play-Store entitlement repository.
 * Reports FREE tier and real planned SKU pricing until Play Console Billing SKUs and
 * FastAPI backend purchase verification are configured.
 */
@Singleton
class DefaultEntitlementRepository @Inject constructor() : EntitlementRepository {

    private val _entitlement = MutableStateFlow(
        EntitlementStatus(
            tier = SubscriptionTier.FREE,
            isBillingConfigured = false,
            statusNote = "Core offline keyboard & translator are 100% free. Play Billing connects once Store SKUs go live."
        )
    )
    override val entitlement: StateFlow<EntitlementStatus> = _entitlement.asStateFlow()

    override fun availablePlans(): List<ProPlan> = listOf(
        ProPlan(
            productId = "hindimate_pro_monthly",
            title = "HindiMate Pro Monthly",
            priceDisplay = "₹49 / month",
            billingPeriod = ProBillingPeriod.MONTHLY,
            monthlyAiCredits = 500,
            highlights = listOf(
                "500 cloud AI grammar & tone rewrites / month",
                "Formal ↔ casual Hindi & bilingual smart replies",
                "Cloud voice-to-translated-Hindi transcription",
                "Encrypted phrase & preference sync across devices"
            )
        ),
        ProPlan(
            productId = "hindimate_pro_annual",
            title = "HindiMate Pro Annual",
            priceDisplay = "₹399 / year",
            billingPeriod = ProBillingPeriod.ANNUAL,
            monthlyAiCredits = 600,
            badge = "Save 32%",
            highlights = listOf(
                "600 cloud AI grammar & tone rewrites / month",
                "Formal ↔ casual Hindi & bilingual smart replies",
                "Priority cloud voice translation & cross-device sync",
                "Supports ongoing open Indian language packs"
            )
        )
    )

    override suspend fun refreshEntitlements(): EntitlementStatus = _entitlement.value
}
