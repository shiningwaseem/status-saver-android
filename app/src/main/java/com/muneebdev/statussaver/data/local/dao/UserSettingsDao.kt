package com.muneebdev.statussaver.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.muneebdev.statussaver.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {

    @Query(
        """
        SELECT *
        FROM user_settings
        WHERE id = 1
        LIMIT 1
        """
    )
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query(
        """
        SELECT *
        FROM user_settings
        WHERE id = 1
        LIMIT 1
        """
    )
    suspend fun getSettings(): UserSettingsEntity?

    @Upsert
    suspend fun upsert(
        settings: UserSettingsEntity
    )
}