package com.muneebdev.statussaver.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.muneebdev.statussaver.data.local.entity.FolderConnectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderConnectionDao {

    @Query(
        """
        SELECT *
        FROM folder_connections
        ORDER BY id ASC
        """
    )
    fun observeAll(): Flow<List<FolderConnectionEntity>>

    @Query(
        """
        SELECT *
        FROM folder_connections
        WHERE id = :id
        LIMIT 1
        """
    )
    fun observeById(
        id: Int
    ): Flow<FolderConnectionEntity?>

    @Query(
        """
        SELECT *
        FROM folder_connections
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun getById(
        id: Int
    ): FolderConnectionEntity?

    @Upsert
    suspend fun upsert(
        connection: FolderConnectionEntity
    )

    @Query(
        """
        DELETE FROM folder_connections
        WHERE id = :id
        """
    )
    suspend fun deleteById(
        id: Int
    )

    @Query(
        """
        DELETE FROM folder_connections
        """
    )
    suspend fun deleteAll()
}