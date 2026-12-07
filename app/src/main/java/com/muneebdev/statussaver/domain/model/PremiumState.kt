package com.muneebdev.statussaver.domain.model

data class PremiumState(
    val productId: String,
    val purchaseToken: String?,
    val entitlementState: PremiumEntitlementState,
    val expiryTime: Long?,
    val updatedAt: Long
) {

    val isPremium: Boolean
        get() = entitlementState == PremiumEntitlementState.ACTIVE
}