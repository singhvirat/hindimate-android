package com.hindimate.domain.model

enum class SubscriptionTier {
    FREE,
    PRO
}

enum class ProBillingPeriod(val label: String) {
    MONTHLY("Monthly"),
    ANNUAL("Annual")
}

data class ProPlan(
    val productId: String,
    val title: String,
    val priceDisplay: String,
    val billingPeriod: ProBillingPeriod,
    val monthlyAiCredits: Int,
    val badge: String? = null,
    val highlights: List<String>
)

data class EntitlementStatus(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val activeProductId: String? = null,
    val monthlyAiCreditsRemaining: Int = 0,
    val monthlyAiCreditsLimit: Int = 0,
    val isBillingConfigured: Boolean = false,
    val statusNote: String = "Running 100% free on-device features. Play Billing activates at store launch."
) {
    val isPro: Boolean get() = tier == SubscriptionTier.PRO
}
