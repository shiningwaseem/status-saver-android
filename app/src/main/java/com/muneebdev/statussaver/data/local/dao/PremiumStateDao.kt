package com.muneebdev.statussaver.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.muneebdev.statussaver.data.local.entity.PremiumStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PremiumStateDao {

    @Query(
        """
        SELECT *
        FROM premium_state
        ORDER BY updatedAt DESC
        LIMIT 1
        """
    )
    fun observeLatest(): Flow<PremiumStateEntity?>

    @Query(
        """
        SELECT *
        FROM premium_state
        WHERE productId = :productId
        LIMIT 1
        """
    )
    suspend fun getByProductId(
        productId: String
    ): PremiumStateEntity?

    @Upsert
    suspend fun upsert(
        state: PremiumStateEntity
    )

    @Query(
        """
        DELETE FROM premium_state
        WHERE productId = :productId
        """
    )
    suspend fun delete(
        productId: String
    )

    @Query(
        """
        DELETE FROM premium_state
        """
    )
    suspend fun clear()
}