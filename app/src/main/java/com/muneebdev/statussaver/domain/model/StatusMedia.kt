package com.muneebdev.statussaver.domain.model

data class StatusMedia(
    val id: Long = 0L,
    val uri: String,
    val fileName: String,
    val mimeType: String,
    val mediaType: MediaType,
    val size: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val isFavorite: Boolean = false,
    val isSaved: Boolean = false,
    val savedUri: String? = null,
    val sourceType: SourceType,
    val createdAt: Long = System.currentTimeMillis()
)