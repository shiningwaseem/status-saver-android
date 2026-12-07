package com.muneebdev.statussaver.domain.repository

interface FolderAccessRepository {

    suspend fun persistReadAccess(
        treeUri: String
    ): Result<Unit>

    suspend fun releasePersistedAccess(
        treeUri: String
    ): Result<Unit>

    suspend fun hasPersistedReadAccess(
        treeUri: String
    ): Boolean

    suspend fun isTreeReadable(
        treeUri: String
    ): Boolean

    suspend fun getDisplayName(
        treeUri: String
    ): String
}