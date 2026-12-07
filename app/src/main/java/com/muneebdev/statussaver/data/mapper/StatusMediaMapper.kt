package com.muneebdev.statussaver.data.mapper

import com.muneebdev.statussaver.data.local.entity.StatusMediaEntity
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia

fun StatusMediaEntity.toDomain(): StatusMedia {

    return StatusMedia(
        id = id,
        uri = uri,
        fileName = fileName,
        mimeType = mimeType,
        mediaType = runCatching {
            MediaType.valueOf(
                mediaType
            )
        }.getOrDefault(
            MediaType.IMAGE
        ),
        size = size,
        dateAdded = dateAdded,
        dateModified = dateModified,
        isFavorite = isFavorite,
        isSaved = isSaved,
        savedUri = savedUri,
        sourceType = runCatching {
            SourceType.valueOf(
                sourceType
            )
        }.getOrDefault(
            SourceType.WHATSAPP
        ),
        createdAt = createdAt
    )
}

fun StatusMedia.toEntity(): StatusMediaEntity {

    return StatusMediaEntity(
        id = id,
        uri = uri,
        fileName = fileName,
        mimeType = mimeType,
        mediaType = mediaType.name,
        size = size,
        dateAdded = dateAdded,
        dateModified = dateModified,
        isFavorite = isFavorite,
        isSaved = isSaved,
        savedUri = savedUri,
        sourceType = sourceType.name,
        createdAt = createdAt
    )
}