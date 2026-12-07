package com.muneebdev.statussaver.domain.repository

import com.muneebdev.statussaver.domain.model.PremiumState
import kotlinx.coroutines.flow.Flow

interface PremiumStateRepository {

    fun observePremiumState(): Flow<PremiumState?>

    suspend fun savePremiumState(
        state: PremiumState
    )

    suspend fun removePremiumState(
        productId: String
    )

    suspend fun clearPremiumState()
}