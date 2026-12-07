package com.muneebdev.statussaver.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "status_media",
    indices = [
        Index(
            value = ["uri"],
            unique = true
        ),
        Index(
            value = ["sourceType"]
        ),
        Index(
            value = ["isSaved"]
        ),
        Index(
            value = ["isFavorite"]
        )
    ]
)
data class StatusMediaEntity(

    @PrimaryKey(
        autoGenerate = true
    )
    val id: Long = 0L,

    val uri: String,

    val fileName: String,

    val mimeType: String,

    val mediaType: String,

    val size: Long,

    val dateAdded: Long,

    val dateModified: Long,

    val isFavorite: Boolean,

    val isSaved: Boolean,

    val savedUri: String?,

    val sourceType: String,

    val createdAt: Long
)