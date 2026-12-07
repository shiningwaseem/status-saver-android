package com.muneebdev.statussaver.domain.model

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val gridSize: Int = 2,
    val sortOrder: SortOrder = SortOrder.NEWEST_FIRST,
    val onboardingCompleted: Boolean = false,
    val autoRefresh: Boolean = true
)