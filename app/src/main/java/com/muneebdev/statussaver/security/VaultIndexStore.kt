package com.muneebdev.statussaver.security

import android.content.Context
import com.muneebdev.statussaver.domain.model.MediaType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class VaultItem(
    val id: String,
    val sourceIdentity: String,
    val sourceMediaId: Long,
    val fileName: String,
    val mimeType: String,
    val mediaType: MediaType,
    val sizeBytes: Long,
    val encryptedFileName: String,
    val createdAt: Long
)

@Singleton
class VaultIndexStore @Inject constructor(
    @ApplicationContext
    context: Context
) {

    private val lock =
        Any()

    private val directory =
        File(
            context.noBackupFilesDir,
            VAULT_DIRECTORY_NAME
        ).apply {

            if (
                !exists()
            ) {

                mkdirs()
            }
        }

    private val indexFile =
        File(
            directory,
            INDEX_FILE_NAME
        )

    private val _items =
        MutableStateFlow(
            loadItems()
        )

    val items =
        _items.asStateFlow()

    fun containsSource(
        sourceIdentity: String
    ): Boolean {

        return synchronized(
            lock
        ) {

            _items
                .value
                .any {
                        item ->

                    item.sourceIdentity ==
                            sourceIdentity
                }
        }
    }

    fun createItem(
        sourceIdentity: String,
        sourceMediaId: Long,
        fileName: String,
        mimeType: String,
        mediaType: MediaType,
        sizeBytes: Long,
        encryptedFileName: String
    ): VaultItem {

        return VaultItem(
            id =
                UUID
                    .randomUUID()
                    .toString(),
            sourceIdentity =
                sourceIdentity,
            sourceMediaId =
                sourceMediaId,
            fileName =
                fileName,
            mimeType =
                mimeType,
            mediaType =
                mediaType,
            sizeBytes =
                sizeBytes,
            encryptedFileName =
                encryptedFileName,
            createdAt =
                System.currentTimeMillis()
        )
    }

    fun add(
        item: VaultItem
    ): Boolean {

        return synchronized(
            lock
        ) {

            if (
                _items
                    .value
                    .any {
                            existing ->

                        existing.sourceIdentity ==
                                item.sourceIdentity
                    }
            ) {

                return@synchronized false
            }

            val updated =
                (
                        _items.value +
                                item
                        )
                    .sortedByDescending {
                            entry ->

                        entry.createdAt
                    }

            persist(
                updated
            )

            _items.value =
                updated

            true
        }
    }

    fun remove(
        ids: Set<String>
    ) {

        synchronized(
            lock
        ) {

            val updated =
                _items
                    .value
                    .filterNot {
                            item ->

                        item.id in
                                ids
                    }

            persist(
                updated
            )

            _items.value =
                updated
        }
    }

    fun replaceAll(
        items: List<VaultItem>
    ) {

        synchronized(
            lock
        ) {

            val sorted =
                items
                    .sortedByDescending {
                            item ->

                        item.createdAt
                    }

            persist(
                sorted
            )

            _items.value =
                sorted
        }
    }

    private fun loadItems():
            List<VaultItem> {

        if (
            !indexFile.exists()
        ) {

            return emptyList()
        }

        return runCatching {

            val text =
                indexFile.readText()

            if (
                text.isBlank()
            ) {

                return@runCatching emptyList()
            }

            val jsonArray =
                JSONArray(
                    text
                )

            buildList {

                for (
                index in
                0 until
                        jsonArray.length()
                ) {

                    val objectValue =
                        jsonArray
                            .optJSONObject(
                                index
                            )
                            ?: continue

                    val mediaType =
                        runCatching {

                            MediaType
                                .valueOf(
                                    objectValue
                                        .getString(
                                            KEY_MEDIA_TYPE
                                        )
                                )

                        }.getOrNull()
                            ?: continue

                    add(
                        VaultItem(
                            id =
                                objectValue
                                    .getString(
                                        KEY_ID
                                    ),
                            sourceIdentity =
                                objectValue
                                    .getString(
                                        KEY_SOURCE_IDENTITY
                                    ),
                            sourceMediaId =
                                objectValue
                                    .optLong(
                                        KEY_SOURCE_MEDIA_ID,
                                        0L
                                    ),
                            fileName =
                                objectValue
                                    .getString(
                                        KEY_FILE_NAME
                                    ),
                            mimeType =
                                objectValue
                                    .optString(
                                        KEY_MIME_TYPE,
                                        "*/*"
                                    ),
                            mediaType =
                                mediaType,
                            sizeBytes =
                                objectValue
                                    .optLong(
                                        KEY_SIZE_BYTES,
                                        0L
                                    ),
                            encryptedFileName =
                                objectValue
                                    .getString(
                                        KEY_ENCRYPTED_FILE_NAME
                                    ),
                            createdAt =
                                objectValue
                                    .optLong(
                                        KEY_CREATED_AT,
                                        0L
                                    )
                        )
                    )
                }
            }

        }.getOrDefault(
            emptyList()
        )
    }

    private fun persist(
        items: List<VaultItem>
    ) {

        if (
            !directory.exists()
        ) {

            directory.mkdirs()
        }

        val jsonArray =
            JSONArray()

        items.forEach {
                item ->

            jsonArray.put(
                JSONObject()
                    .put(
                        KEY_ID,
                        item.id
                    )
                    .put(
                        KEY_SOURCE_IDENTITY,
                        item.sourceIdentity
                    )
                    .put(
                        KEY_SOURCE_MEDIA_ID,
                        item.sourceMediaId
                    )
                    .put(
                        KEY_FILE_NAME,
                        item.fileName
                    )
                    .put(
                        KEY_MIME_TYPE,
                        item.mimeType
                    )
                    .put(
                        KEY_MEDIA_TYPE,
                        item.mediaType.name
                    )
                    .put(
                        KEY_SIZE_BYTES,
                        item.sizeBytes
                    )
                    .put(
                        KEY_ENCRYPTED_FILE_NAME,
                        item.encryptedFileName
                    )
                    .put(
                        KEY_CREATED_AT,
                        item.createdAt
                    )
            )
        }

        val temporaryFile =
            File(
                directory,
                "$INDEX_FILE_NAME.tmp"
            )

        temporaryFile.writeText(
            jsonArray.toString()
        )

        if (
            indexFile.exists()
        ) {

            indexFile.delete()
        }

        if (
            !temporaryFile.renameTo(
                indexFile
            )
        ) {

            temporaryFile.copyTo(
                target =
                    indexFile,
                overwrite =
                    true
            )

            temporaryFile.delete()
        }
    }

    companion object {

        private const val VAULT_DIRECTORY_NAME =
            "private_vault"

        private const val INDEX_FILE_NAME =
            "vault_index.json"

        private const val KEY_ID =
            "id"

        private const val KEY_SOURCE_IDENTITY =
            "sourceIdentity"

        private const val KEY_SOURCE_MEDIA_ID =
            "sourceMediaId"

        private const val KEY_FILE_NAME =
            "fileName"

        private const val KEY_MIME_TYPE =
            "mimeType"

        private const val KEY_MEDIA_TYPE =
            "mediaType"

        private const val KEY_SIZE_BYTES =
            "sizeBytes"

        private const val KEY_ENCRYPTED_FILE_NAME =
            "encryptedFileName"

        private const val KEY_CREATED_AT =
            "createdAt"
    }
}