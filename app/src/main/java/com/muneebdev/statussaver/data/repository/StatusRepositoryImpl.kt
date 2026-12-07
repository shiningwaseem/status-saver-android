package com.muneebdev.statussaver.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.muneebdev.statussaver.data.local.dao.StatusMediaDao
import com.muneebdev.statussaver.data.mapper.toDomain
import com.muneebdev.statussaver.data.mapper.toEntity
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.repository.StatusRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatusRepositoryImpl @Inject constructor(

    @ApplicationContext
    private val context: Context,

    private val statusMediaDao:
    StatusMediaDao

) : StatusRepository {

    companion object {

        private const val FAVORITES_FOLDER =
            "favorite_statuses"

        private const val FAVORITES_PREFS =
            "status_saver_favorite_copies"

        private const val PREF_PREFIX =
            "favorite_copy_"
    }


    /*
     * =========================================================
     * FAVORITE PRIVATE STORAGE
     * =========================================================
     *
     * Files saved here:
     *
     * /data/data/<package>/files/favorite_statuses/
     *
     * They:
     *
     * - do NOT appear in Gallery
     * - remain available after WhatsApp removes the status
     * - remain local to Status Saver
     * - are removed when the user unfavorites the status
     */

    private val favoriteDirectory: File
        get() =
            File(
                context.filesDir,
                FAVORITES_FOLDER
            ).apply {

                if (!exists()) {

                    mkdirs()
                }
            }


    private val favoritePreferences
        get() =
            context.getSharedPreferences(
                FAVORITES_PREFS,
                Context.MODE_PRIVATE
            )


    /*
     * =========================================================
     * OBSERVE ALL
     * =========================================================
     */

    override fun observeAll():
            Flow<List<StatusMedia>> {

        return statusMediaDao
            .observeAll()
            .map { entities ->

                entities.map { entity ->

                    decorateWithFavoriteCopy(
                        entity.toDomain()
                    )
                }
            }
    }


    /*
     * =========================================================
     * OBSERVE BY ID
     * =========================================================
     */

    override fun observeById(
        id: Long
    ): Flow<StatusMedia?> {

        return statusMediaDao
            .observeById(
                id = id
            )
            .map { entity ->

                entity
                    ?.toDomain()
                    ?.let { media ->

                        decorateWithFavoriteCopy(
                            media
                        )
                    }
            }
    }


    /*
     * =========================================================
     * GET BY ID
     * =========================================================
     */

    override suspend fun getById(
        id: Long
    ): StatusMedia? {

        return statusMediaDao
            .getById(
                id = id
            )
            ?.toDomain()
            ?.let { media ->

                decorateWithFavoriteCopy(
                    media
                )
            }
    }


    /*
     * =========================================================
     * SAVED
     * =========================================================
     */

    override fun observeSaved():
            Flow<List<StatusMedia>> {

        return statusMediaDao
            .observeSaved()
            .map { entities ->

                entities.map { entity ->

                    decorateWithFavoriteCopy(
                        entity.toDomain()
                    )
                }
            }
    }


    /*
     * =========================================================
     * FAVORITES
     * =========================================================
     */

    override fun observeFavorites():
            Flow<List<StatusMedia>> {

        return statusMediaDao
            .observeFavorites()
            .map { entities ->

                entities.map { entity ->

                    decorateWithFavoriteCopy(
                        entity.toDomain()
                    )
                }
            }
    }


    /*
     * =========================================================
     * SOURCE
     * =========================================================
     */

    override fun observeBySource(
        sourceType: SourceType
    ): Flow<List<StatusMedia>> {

        return statusMediaDao
            .observeBySource(
                sourceType =
                    sourceType.name
            )
            .map { entities ->

                entities.map { entity ->

                    decorateWithFavoriteCopy(
                        entity.toDomain()
                    )
                }
            }
    }


    /*
     * =========================================================
     * ADD / REFRESH STATUSES
     * =========================================================
     */

    override suspend fun addStatuses(
        statuses: List<StatusMedia>
    ) {

        if (statuses.isEmpty()) {

            return
        }

        statusMediaDao.insertAll(
            media =
                statuses.map { status ->

                    status.toEntity()
                }
        )
    }


    /*
     * =========================================================
     * FAVORITE
     * =========================================================
     */

    override suspend fun setFavorite(
        uri: String,
        isFavorite: Boolean
    ) {

        if (isFavorite) {

            /*
             * Create the private copy BEFORE Room emits
             * the Favorite state.
             *
             * This means FavoritesScreen receives the
             * media with its persistent fallback already
             * available.
             */

            withContext(
                Dispatchers.IO
            ) {

                runCatching {

                    ensureFavoriteCopy(
                        originalUri = uri
                    )
                }
            }


            statusMediaDao.setFavorite(
                uri = uri,
                isFavorite = true
            )

        } else {

            /*
             * First update metadata.
             */

            statusMediaDao.setFavorite(
                uri = uri,
                isFavorite = false
            )


            /*
             * Then clean the private Favorite copy.
             *
             * A normal downloaded copy is NOT touched.
             */

            withContext(
                Dispatchers.IO
            ) {

                removeFavoriteCopy(
                    originalUri = uri
                )
            }
        }
    }


    /*
     * =========================================================
     * MARK SAVED
     * =========================================================
     */

    override suspend fun markSaved(
        originalUri: String,
        savedUri: String
    ) {

        statusMediaDao.markSaved(
            originalUri =
                originalUri,

            savedUri =
                savedUri
        )

        /*
         * Important:
         *
         * If media is both Saved and Favorite,
         * keep its private Favorite copy.
         *
         * This protects the Favorite if the user
         * later deletes the Gallery saved copy
         * after WhatsApp has already removed the
         * original status.
         */
    }


    /*
     * =========================================================
     * MARK UNSAVED
     * =========================================================
     */

    override suspend fun markUnsaved(
        originalUri: String
    ) {

        statusMediaDao.markUnsaved(
            originalUri =
                originalUri
        )

        /*
         * If the media is Favorite, observe/get methods
         * automatically restore the private Favorite URI
         * as the display fallback.
         */
    }


    /*
     * =========================================================
     * REMOVE METADATA
     * =========================================================
     */

    override suspend fun removeMetadata(
        uri: String
    ) {

        withContext(
            Dispatchers.IO
        ) {

            removeFavoriteCopy(
                originalUri = uri
            )
        }

        statusMediaDao.deleteByUri(
            uri = uri
        )
    }


    /*
     * =========================================================
     * CLEAR TEMPORARY
     * =========================================================
     */

    override suspend fun clearTemporaryStatuses(
        sourceType: SourceType
    ) {

        statusMediaDao
            .clearTemporaryBySource(
                sourceType =
                    sourceType.name
            )
    }


    /*
     * =========================================================
     * DOMAIN DECORATION
     * =========================================================
     *
     * Room keeps savedUri reserved for actual Saved media.
     *
     * At runtime, when:
     *
     * - media is Favorite
     * - media is NOT saved to Gallery
     * - a private Favorite copy exists
     *
     * we expose the private copy through savedUri.
     *
     * isSaved remains FALSE.
     *
     * Existing UI already prefers:
     *
     * savedUri ?: originalUri
     *
     * so no database migration is needed.
     */

    private fun decorateWithFavoriteCopy(
        media: StatusMedia
    ): StatusMedia {

        /*
         * Real Gallery saved copy always wins.
         */

        if (
            !media.savedUri
                .isNullOrBlank()
        ) {

            return media
        }


        if (!media.isFavorite) {

            return media
        }


        val privateCopyUri =
            getFavoriteCopyUri(
                originalUri =
                    media.uri
            )
                ?: return media


        return media.copy(
            savedUri =
                privateCopyUri
        )
    }


    /*
     * =========================================================
     * CREATE PRIVATE FAVORITE COPY
     * =========================================================
     */

    private fun ensureFavoriteCopy(
        originalUri: String
    ): String? {

        /*
         * Existing valid private copy.
         */

        getFavoriteCopyUri(
            originalUri =
                originalUri
        )?.let {

            return it
        }


        val sourceUri =
            Uri.parse(
                originalUri
            )


        val extension =
            resolveExtension(
                originalUri =
                    originalUri,
                uri =
                    sourceUri
            )


        val hash =
            sha256(
                originalUri
            )


        val fileName =
            if (
                extension.isBlank()
            ) {

                hash

            } else {

                "$hash.$extension"
            }


        val destinationFile =
            File(
                favoriteDirectory,
                fileName
            )


        /*
         * If file exists from a previous interrupted
         * preference write, reuse it.
         */

        if (
            destinationFile.exists() &&
            destinationFile.isFile &&
            destinationFile.length() > 0L
        ) {

            saveFavoriteCopyPath(
                originalUri =
                    originalUri,
                file =
                    destinationFile
            )

            return Uri
                .fromFile(
                    destinationFile
                )
                .toString()
        }


        val tempFile =
            File(
                favoriteDirectory,
                "$fileName.tmp"
            )


        runCatching {

            if (tempFile.exists()) {

                tempFile.delete()
            }


            val input =
                openSourceInputStream(
                    originalUri =
                        originalUri
                )
                    ?: return null


            input.use { inputStream ->

                tempFile
                    .outputStream()
                    .buffered()
                    .use { outputStream ->

                        inputStream.copyTo(
                            outputStream
                        )

                        outputStream.flush()
                    }
            }


            if (
                !tempFile.exists() ||
                tempFile.length() <= 0L
            ) {

                tempFile.delete()

                return null
            }


            /*
             * Atomic-ish finalization.
             */

            if (
                !tempFile.renameTo(
                    destinationFile
                )
            ) {

                tempFile.copyTo(
                    target =
                        destinationFile,

                    overwrite =
                        true
                )

                tempFile.delete()
            }


            if (
                !destinationFile.exists() ||
                destinationFile.length() <= 0L
            ) {

                destinationFile.delete()

                return null
            }


            saveFavoriteCopyPath(
                originalUri =
                    originalUri,
                file =
                    destinationFile
            )


            return Uri
                .fromFile(
                    destinationFile
                )
                .toString()

        }.onFailure {

            runCatching {

                tempFile.delete()
            }

            runCatching {

                if (
                    destinationFile.length() <= 0L
                ) {

                    destinationFile.delete()
                }
            }
        }


        return null
    }


    /*
     * =========================================================
     * OPEN ORIGINAL MEDIA
     * =========================================================
     */

    private fun openSourceInputStream(
        originalUri: String
    ): InputStream? {

        val uri =
            Uri.parse(
                originalUri
            )


        return when (
            uri.scheme
                ?.lowercase()
        ) {

            ContentResolver.SCHEME_FILE -> {

                val path =
                    uri.path
                        ?: return null

                val file =
                    File(
                        path
                    )

                if (
                    file.exists() &&
                    file.isFile
                ) {

                    file.inputStream()

                } else {

                    null
                }
            }


            null -> {

                val file =
                    File(
                        originalUri
                    )

                if (
                    file.exists() &&
                    file.isFile
                ) {

                    file.inputStream()

                } else {

                    null
                }
            }


            else -> {

                context
                    .contentResolver
                    .openInputStream(
                        uri
                    )
            }
        }
    }


    /*
     * =========================================================
     * RESOLVE FILE EXTENSION
     * =========================================================
     */

    private fun resolveExtension(
        originalUri: String,
        uri: Uri
    ): String {

        /*
         * MIME type first.
         */

        val mimeExtension =
            runCatching {

                context
                    .contentResolver
                    .getType(
                        uri
                    )
                    ?.let { mimeType ->

                        MimeTypeMap
                            .getSingleton()
                            .getExtensionFromMimeType(
                                mimeType
                            )
                    }

            }.getOrNull()
                ?.sanitizeExtension()


        if (
            !mimeExtension
                .isNullOrBlank()
        ) {

            return mimeExtension
        }


        /*
         * URI filename fallback.
         */

        val lastSegment =
            uri
                .lastPathSegment
                .orEmpty()


        val uriExtension =
            lastSegment
                .substringAfterLast(
                    delimiter = '.',
                    missingDelimiterValue = ""
                )
                .substringBefore(
                    '?'
                )
                .sanitizeExtension()


        if (
            uriExtension.isNotBlank()
        ) {

            return uriExtension
        }


        /*
         * Plain string fallback.
         */

        return originalUri
            .substringAfterLast(
                delimiter = '.',
                missingDelimiterValue = ""
            )
            .substringBefore(
                '?'
            )
            .sanitizeExtension()
    }


    /*
     * =========================================================
     * FAVORITE COPY LOOKUP
     * =========================================================
     */

    private fun getFavoriteCopyUri(
        originalUri: String
    ): String? {

        val key =
            preferenceKey(
                originalUri
            )


        val storedPath =
            favoritePreferences
                .getString(
                    key,
                    null
                )
                ?: return null


        val file =
            File(
                storedPath
            )


        if (
            !file.exists() ||
            !file.isFile ||
            file.length() <= 0L
        ) {

            /*
             * Remove stale mapping.
             */

            favoritePreferences
                .edit()
                .remove(
                    key
                )
                .apply()

            return null
        }


        return Uri
            .fromFile(
                file
            )
            .toString()
    }


    /*
     * =========================================================
     * SAVE FAVORITE COPY PATH
     * =========================================================
     */

    private fun saveFavoriteCopyPath(
        originalUri: String,
        file: File
    ) {

        favoritePreferences
            .edit()
            .putString(
                preferenceKey(
                    originalUri
                ),
                file.absolutePath
            )
            .apply()
    }


    /*
     * =========================================================
     * DELETE FAVORITE PRIVATE COPY
     * =========================================================
     */

    private fun removeFavoriteCopy(
        originalUri: String
    ) {

        val key =
            preferenceKey(
                originalUri
            )


        val storedPath =
            favoritePreferences
                .getString(
                    key,
                    null
                )


        if (
            !storedPath
                .isNullOrBlank()
        ) {

            runCatching {

                File(
                    storedPath
                ).delete()
            }
        }


        /*
         * Also remove predictable file if preferences
         * became corrupted/lost.
         */

        val hash =
            sha256(
                originalUri
            )


        runCatching {

            favoriteDirectory
                .listFiles()
                ?.filter { file ->

                    file.name ==
                            hash ||
                            file.name
                                .startsWith(
                                    "$hash."
                                )
                }
                ?.forEach { file ->

                    file.delete()
                }
        }


        favoritePreferences
            .edit()
            .remove(
                key
            )
            .apply()
    }


    /*
     * =========================================================
     * SHARED PREFERENCES KEY
     * =========================================================
     */

    private fun preferenceKey(
        originalUri: String
    ): String {

        return PREF_PREFIX +
                sha256(
                    originalUri
                )
    }


    /*
     * =========================================================
     * SHA-256
     * =========================================================
     */

    private fun sha256(
        value: String
    ): String {

        val bytes =
            MessageDigest
                .getInstance(
                    "SHA-256"
                )
                .digest(
                    value.toByteArray(
                        Charsets.UTF_8
                    )
                )


        return bytes
            .joinToString(
                separator = ""
            ) { byte ->

                "%02x".format(
                    byte.toInt() and 0xFF
                )
            }
    }


    /*
     * =========================================================
     * EXTENSION SANITIZER
     * =========================================================
     */

    private fun String.sanitizeExtension():
            String {

        return lowercase()
            .filter { character ->

                character.isLetterOrDigit()
            }
            .take(
                10
            )
    }
}