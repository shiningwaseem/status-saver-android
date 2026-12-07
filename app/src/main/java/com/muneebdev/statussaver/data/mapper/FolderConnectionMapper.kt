package com.muneebdev.statussaver.data.mapper

import com.muneebdev.statussaver.data.local.entity.FolderConnectionEntity
import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.SourceType

fun FolderConnectionEntity.toDomain(): FolderConnection {

    val parsedSource = runCatching {
        SourceType.valueOf(
            sourceType
        )
    }.getOrDefault(
        SourceType.WHATSAPP
    )

    return FolderConnection(
        id = id.toLong(),
        sourceType = parsedSource,
        treeUri = treeUri,
        displayName = displayName,
        connectedAt = connectedAt,
        lastCheckedAt = lastCheckedAt
    )
}

fun FolderConnection.toEntity(): FolderConnectionEntity {

    return FolderConnectionEntity(
        id = sourceType.databaseId,
        sourceType = sourceType.name,
        treeUri = treeUri,
        displayName = displayName,
        connectedAt = connectedAt,
        lastCheckedAt = lastCheckedAt
    )
}