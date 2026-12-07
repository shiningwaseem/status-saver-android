package com.muneebdev.statussaver.domain.repository

import com.muneebdev.statussaver.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun observeSettings(): Flow<UserSettings>

    suspend fun getSettings(): UserSettings

    suspend fun saveSettings(
        settings: UserSettings
    )
}