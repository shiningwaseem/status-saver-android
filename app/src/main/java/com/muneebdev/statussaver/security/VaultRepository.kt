package com.muneebdev.statussaver.security

import com.muneebdev.statussaver.domain.model.StatusMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AddToVaultResult {

    data class Success(
        val item: VaultItem
    ) : AddToVaultResult

    data object AlreadyExists :
        AddToVaultResult

    data class Failure(
        val message: String
    ) : AddToVaultResult
}

data class DeleteFromVaultResult(
    val deletedCount: Int,
    val failedCount: Int
)

@Singleton
class VaultRepository @Inject constructor(
    private val cryptoManager:
    VaultCryptoManager,
    private val indexStore:
    VaultIndexStore
) {

    val items:
            StateFlow<List<VaultItem>> =
        indexStore.items

    init {

        reconcileMissingFiles()
    }

    suspend fun addMedia(
        media: StatusMedia
    ): AddToVaultResult {

        return withContext(
            Dispatchers.IO
        ) {

            addMediaInternal(
                media
            )
        }
    }

    private fun addMediaInternal(
        media: StatusMedia
    ): AddToVaultResult {

        /*
         * Duplicate protection.
         */
        if (
            indexStore.containsSource(
                media.uri
            )
        ) {

            return AddToVaultResult
                .AlreadyExists
        }

        /*
         * Saved MediaStore copy ko pehle try karenge.
         * Agar available/readable na ho to original
         * authorized WhatsApp SAF URI fallback hai.
         */
        val sourceCandidates =
            mutableListOf<String>()

        val savedUri =
            media.savedUri
                ?.takeIf {
                        uri ->

                    uri.isNotBlank()
                }

        if (
            savedUri != null
        ) {

            sourceCandidates.add(
                savedUri
            )
        }

        if (
            media.uri !in
            sourceCandidates
        ) {

            sourceCandidates.add(
                media.uri
            )
        }

        /*
         * Kisi reason se dono URIs missing hon.
         */
        if (
            sourceCandidates.isEmpty()
        ) {

            return AddToVaultResult
                .Failure(
                    message =
                        "No readable media source is available."
                )
        }

        var encryptionResult:
                VaultEncryptionResult? =
            null

        var lastErrorMessage =
            "Unable to encrypt media."

        for (
        sourceUri in
        sourceCandidates
        ) {

            try {

                val result =
                    cryptoManager
                        .encryptUri(
                            sourceUri
                        )

                encryptionResult =
                    result

                break

            } catch (
                throwable: Throwable
            ) {

                lastErrorMessage =
                    throwable.message
                        ?.takeIf {
                                message ->

                            message.isNotBlank()
                        }
                        ?: "Unable to read or encrypt source media."
            }
        }

        val encrypted =
            encryptionResult

        if (
            encrypted == null
        ) {

            return AddToVaultResult
                .Failure(
                    message =
                        lastErrorMessage
                )
        }

        val vaultItem =
            indexStore
                .createItem(
                    sourceIdentity =
                        media.uri,

                    sourceMediaId =
                        media.id,

                    fileName =
                        media.fileName,

                    mimeType =
                        media.mimeType,

                    mediaType =
                        media.mediaType,

                    sizeBytes =
                        encrypted
                            .plainSizeBytes,

                    encryptedFileName =
                        encrypted
                            .encryptedFileName
                )

        val added =
            try {

                indexStore.add(
                    vaultItem
                )

            } catch (
                throwable: Throwable
            ) {

                /*
                 * Index save fail hua to encrypted
                 * orphan file remove kar dete hain.
                 */
                runCatching {

                    cryptoManager
                        .deleteEncryptedFile(
                            encrypted
                                .encryptedFileName
                        )
                }

                return AddToVaultResult
                    .Failure(
                        message =
                            throwable.message
                                ?.takeIf {
                                        message ->

                                    message.isNotBlank()
                                }
                                ?: "Unable to save Vault information."
                    )
            }

        /*
         * Same media race condition mein already
         * insert ho chuka ho sakta hai.
         */
        if (
            !added
        ) {

            runCatching {

                cryptoManager
                    .deleteEncryptedFile(
                        encrypted
                            .encryptedFileName
                    )
            }

            return AddToVaultResult
                .AlreadyExists
        }

        return AddToVaultResult
            .Success(
                item =
                    vaultItem
            )
    }

    suspend fun deleteItems(
        items: List<VaultItem>
    ): DeleteFromVaultResult {

        return withContext(
            Dispatchers.IO
        ) {

            deleteItemsInternal(
                items
            )
        }
    }

    private fun deleteItemsInternal(
        items: List<VaultItem>
    ): DeleteFromVaultResult {

        if (
            items.isEmpty()
        ) {

            return DeleteFromVaultResult(
                deletedCount =
                    0,
                failedCount =
                    0
            )
        }

        val successfullyDeletedIds =
            mutableSetOf<String>()

        var failedCount =
            0

        for (
        item in
        items
        ) {

            val deleted =
                try {

                    cryptoManager
                        .deleteEncryptedFile(
                            item.encryptedFileName
                        )

                } catch (
                    _: Throwable
                ) {

                    false
                }

            if (
                deleted
            ) {

                successfullyDeletedIds
                    .add(
                        item.id
                    )

            } else {

                failedCount++
            }
        }

        if (
            successfullyDeletedIds
                .isNotEmpty()
        ) {

            try {

                indexStore.remove(
                    successfullyDeletedIds
                )

            } catch (
                _: Throwable
            ) {

                /*
                 * Physical encrypted files delete ho chuki hain.
                 * Agar index update fail ho jaye to next app start
                 * reconcileMissingFiles() stale entries remove karega.
                 */
            }
        }

        return DeleteFromVaultResult(
            deletedCount =
                successfullyDeletedIds
                    .size,
            failedCount =
                failedCount
        )
    }

    private fun reconcileMissingFiles() {

        val currentItems =
            indexStore
                .items
                .value

        if (
            currentItems.isEmpty()
        ) {

            return
        }

        val validItems =
            currentItems
                .filter {
                        item ->

                    try {

                        cryptoManager
                            .encryptedFileExists(
                                item.encryptedFileName
                            )

                    } catch (
                        _: Throwable
                    ) {

                        false
                    }
                }

        if (
            validItems.size !=
            currentItems.size
        ) {

            runCatching {

                indexStore.replaceAll(
                    validItems
                )
            }
        }
    }
}