package com.muneebdev.statussaver.data.mapper

import com.muneebdev.statussaver.data.local.entity.PremiumStateEntity
import com.muneebdev.statussaver.domain.model.PremiumEntitlementState
import com.muneebdev.statussaver.domain.model.PremiumState

fun PremiumStateEntity.toDomain(): PremiumState {

    return PremiumState(
        productId = productId,
        purchaseToken = purchaseToken,
        entitlementState = runCatching {
            PremiumEntitlementState.valueOf(
                entitlementState
            )
        }.getOrDefault(
            PremiumEntitlementState.INACTIVE
        ),
        expiryTime = expiryTime,
        updatedAt = updatedAt
    )
}

fun PremiumState.toEntity(): PremiumStateEntity {

    return PremiumStateEntity(
        productId = productId,
        purchaseToken = purchaseToken,
        entitlementState = entitlementState.name,
        expiryTime = expiryTime,
        updatedAt = updatedAt
    )
}