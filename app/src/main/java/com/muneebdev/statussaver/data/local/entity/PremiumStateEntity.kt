package com.muneebdev.statussaver.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "premium_state"
)
data class PremiumStateEntity(

    @PrimaryKey
    val productId: String,

    val purchaseToken: String?,

    val entitlementState: String,

    val expiryTime: Long?,

    val updatedAt: Long
)