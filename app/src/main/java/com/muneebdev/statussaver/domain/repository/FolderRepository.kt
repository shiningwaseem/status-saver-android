package com.muneebdev.statussaver.domain.repository

import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.SourceType
import kotlinx.coroutines.flow.Flow

interface FolderRepository {

    fun observeAll(): Flow<List<FolderConnection>>

    fun observeConnection(
        sourceType: SourceType
    ): Flow<FolderConnection?>

    suspend fun getConnection(
        sourceType: SourceType
    ): FolderConnection?

    suspend fun saveConnection(
        connection: FolderConnection
    )

    suspend fun removeConnection(
        sourceType: SourceType
    )

    suspend fun removeAllConnections()
}