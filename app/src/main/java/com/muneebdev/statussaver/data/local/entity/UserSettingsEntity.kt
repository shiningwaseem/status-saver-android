package com.muneebdev.statussaver.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_settings"
)
data class UserSettingsEntity(

    @PrimaryKey
    val id: Int = 1,

    val theme: String,

    val gridSize: Int,

    val sortOrder: String,

    val onboardingCompleted: Boolean,

    val autoRefresh: Boolean
)