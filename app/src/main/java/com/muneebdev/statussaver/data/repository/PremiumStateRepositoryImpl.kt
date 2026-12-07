package com.muneebdev.statussaver.data.repository

import com.muneebdev.statussaver.data.local.dao.PremiumStateDao
import com.muneebdev.statussaver.data.mapper.toDomain
import com.muneebdev.statussaver.data.mapper.toEntity
import com.muneebdev.statussaver.domain.model.PremiumState
import com.muneebdev.statussaver.domain.repository.PremiumStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PremiumStateRepositoryImpl @Inject constructor(
    private val premiumStateDao: PremiumStateDao
) : PremiumStateRepository {

    override fun observePremiumState(): Flow<PremiumState?> {

        return premiumStateDao
            .observeLatest()
            .map { entity ->

                entity?.toDomain()
            }
    }

    override suspend fun savePremiumState(
        state: PremiumState
    ) {

        premiumStateDao.upsert(
            state = state.toEntity()
        )
    }

    override suspend fun removePremiumState(
        productId: String
    ) {

        premiumStateDao.delete(
            productId = productId
        )
    }

    override suspend fun clearPremiumState() {

        premiumStateDao.clear()
    }
}