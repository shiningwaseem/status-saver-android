package com.muneebdev.statussaver.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.muneebdev.statussaver.data.local.entity.StatusMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusMediaDao {

    @Query(
        """
        SELECT *
        FROM status_media
        ORDER BY dateModified DESC
        """
    )
    fun observeAll(): Flow<List<StatusMediaEntity>>

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE id = :id
        LIMIT 1
        """
    )
    fun observeById(
        id: Long
    ): Flow<StatusMediaEntity?>

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun getById(
        id: Long
    ): StatusMediaEntity?

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE isSaved = 1
        ORDER BY dateModified DESC
        """
    )
    fun observeSaved(): Flow<List<StatusMediaEntity>>

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE isFavorite = 1
        ORDER BY dateModified DESC
        """
    )
    fun observeFavorites(): Flow<List<StatusMediaEntity>>

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE sourceType = :sourceType
        ORDER BY dateModified DESC
        """
    )
    fun observeBySource(
        sourceType: String
    ): Flow<List<StatusMediaEntity>>

    @Query(
        """
        SELECT *
        FROM status_media
        WHERE uri = :uri
        LIMIT 1
        """
    )
    suspend fun getByUri(
        uri: String
    ): StatusMediaEntity?

    @Insert(
        onConflict = OnConflictStrategy.IGNORE
    )
    suspend fun insert(
        media: StatusMediaEntity
    ): Long

    @Insert(
        onConflict = OnConflictStrategy.IGNORE
    )
    suspend fun insertAll(
        media: List<StatusMediaEntity>
    ): List<Long>

    @Query(
        """
        UPDATE status_media
        SET isFavorite = :isFavorite
        WHERE uri = :uri
        """
    )
    suspend fun setFavorite(
        uri: String,
        isFavorite: Boolean
    )

    @Query(
        """
        UPDATE status_media
        SET isSaved = 1,
            savedUri = :savedUri
        WHERE uri = :originalUri
        """
    )
    suspend fun markSaved(
        originalUri: String,
        savedUri: String
    )

    @Query(
        """
        UPDATE status_media
        SET isSaved = 0,
            savedUri = NULL
        WHERE uri = :originalUri
        """
    )
    suspend fun markUnsaved(
        originalUri: String
    )

    @Query(
        """
        DELETE FROM status_media
        WHERE uri = :uri
        """
    )
    suspend fun deleteByUri(
        uri: String
    )

    @Query(
        """
        DELETE FROM status_media
        WHERE sourceType = :sourceType
        AND isSaved = 0
        AND isFavorite = 0
        """
    )
    suspend fun clearTemporaryBySource(
        sourceType: String
    )
}