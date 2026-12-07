package com.muneebdev.statussaver.domain.repository

import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import kotlinx.coroutines.flow.Flow

interface StatusRepository {

    fun observeAll(): Flow<List<StatusMedia>>

    fun observeById(
        id: Long
    ): Flow<StatusMedia?>

    suspend fun getById(
        id: Long
    ): StatusMedia?

    fun observeSaved(): Flow<List<StatusMedia>>

    fun observeFavorites(): Flow<List<StatusMedia>>

    fun observeBySource(
        sourceType: SourceType
    ): Flow<List<StatusMedia>>

    suspend fun addStatuses(
        statuses: List<StatusMedia>
    )

    suspend fun setFavorite(
        uri: String,
        isFavorite: Boolean
    )

    suspend fun markSaved(
        originalUri: String,
        savedUri: String
    )

    suspend fun markUnsaved(
        originalUri: String
    )

    suspend fun removeMetadata(
        uri: String
    )

    suspend fun clearTemporaryStatuses(
        sourceType: SourceType
    )
}