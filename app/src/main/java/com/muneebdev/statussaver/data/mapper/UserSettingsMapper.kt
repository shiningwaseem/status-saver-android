package com.muneebdev.statussaver.data.mapper

import com.muneebdev.statussaver.data.local.entity.UserSettingsEntity
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.ThemeMode
import com.muneebdev.statussaver.domain.model.UserSettings

fun UserSettingsEntity.toDomain(): UserSettings {

    return UserSettings(
        themeMode = runCatching {
            ThemeMode.valueOf(
                theme
            )
        }.getOrDefault(
            ThemeMode.SYSTEM
        ),
        gridSize = gridSize.coerceIn(
            minimumValue = 2,
            maximumValue = 3
        ),
        sortOrder = runCatching {
            SortOrder.valueOf(
                sortOrder
            )
        }.getOrDefault(
            SortOrder.NEWEST_FIRST
        ),
        onboardingCompleted = onboardingCompleted,
        autoRefresh = autoRefresh
    )
}

fun UserSettings.toEntity(): UserSettingsEntity {

    return UserSettingsEntity(
        id = 1,
        theme = themeMode.name,
        gridSize = gridSize.coerceIn(
            minimumValue = 2,
            maximumValue = 3
        ),
        sortOrder = sortOrder.name,
        onboardingCompleted = onboardingCompleted,
        autoRefresh = autoRefresh
    )
}