package com.muneebdev.statussaver.data.repository

import com.muneebdev.statussaver.data.local.dao.UserSettingsDao
import com.muneebdev.statussaver.data.mapper.toDomain
import com.muneebdev.statussaver.data.mapper.toEntity
import com.muneebdev.statussaver.domain.model.UserSettings
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val userSettingsDao: UserSettingsDao
) : SettingsRepository {

    override fun observeSettings(): Flow<UserSettings> {

        return userSettingsDao
            .observeSettings()
            .map { entity ->

                entity?.toDomain()
                    ?: UserSettings()
            }
    }

    override suspend fun getSettings(): UserSettings {

        return userSettingsDao
            .getSettings()
            ?.toDomain()
            ?: UserSettings()
    }

    override suspend fun saveSettings(
        settings: UserSettings
    ) {

        userSettingsDao.upsert(
            settings =
                settings.toEntity()
        )
    }
}