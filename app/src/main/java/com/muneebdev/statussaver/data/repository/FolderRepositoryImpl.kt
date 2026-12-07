package com.muneebdev.statussaver.data.repository

import com.muneebdev.statussaver.data.local.dao.FolderConnectionDao
import com.muneebdev.statussaver.data.mapper.toDomain
import com.muneebdev.statussaver.data.mapper.toEntity
import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FolderRepositoryImpl @Inject constructor(
    private val folderConnectionDao: FolderConnectionDao
) : FolderRepository {

    override fun observeAll(): Flow<List<FolderConnection>> {

        return folderConnectionDao
            .observeAll()
            .map { entities ->

                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    override fun observeConnection(
        sourceType: SourceType
    ): Flow<FolderConnection?> {

        return folderConnectionDao
            .observeById(
                id = sourceType.databaseId
            )
            .map { entity ->

                entity?.toDomain()
            }
    }

    override suspend fun getConnection(
        sourceType: SourceType
    ): FolderConnection? {

        return folderConnectionDao
            .getById(
                id = sourceType.databaseId
            )
            ?.toDomain()
    }

    override suspend fun saveConnection(
        connection: FolderConnection
    ) {

        folderConnectionDao.upsert(
            connection = connection.toEntity()
        )
    }

    override suspend fun removeConnection(
        sourceType: SourceType
    ) {

        folderConnectionDao.deleteById(
            id = sourceType.databaseId
        )
    }

    override suspend fun removeAllConnections() {

        folderConnectionDao.deleteAll()
    }
}