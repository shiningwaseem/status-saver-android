package com.muneebdev.statussaver.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "folder_connections"
)
data class FolderConnectionEntity(

    @PrimaryKey
    val id: Int,

    val sourceType: String,

    val treeUri: String,

    val displayName: String,

    val connectedAt: Long,

    val lastCheckedAt: Long?
)