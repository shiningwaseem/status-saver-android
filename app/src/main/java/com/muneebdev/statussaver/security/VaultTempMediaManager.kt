package com.muneebdev.statussaver.security

import android.content.Context
import android.webkit.MimeTypeMap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultTempMediaManager @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val cryptoManager: VaultCryptoManager
) {

    private val tempDirectory =
        File(
            context.cacheDir,
            TEMP_DIRECTORY_NAME
        ).apply {

            if (
                !exists()
            ) {

                mkdirs()
            }
        }

    suspend fun preparePreviewFile(
        item: VaultItem
    ): File {

        return withContext(
            Dispatchers.IO
        ) {

            cleanupExpiredFiles()

            val extension =
                resolveExtension(
                    item
                )

            val finalFile =
                File(
                    tempDirectory,
                    "${item.id}.$extension"
                )

            val temporaryFile =
                File(
                    tempDirectory,
                    "${item.id}.$extension.tmp"
                )

            deleteTempFilesForItem(
                item.id
            )

            try {

                cryptoManager
                    .openDecryptedInputStream(
                        item.encryptedFileName
                    )
                    .use {
                            input ->

                        FileOutputStream(
                            temporaryFile
                        ).use {
                                output ->

                            input.copyTo(
                                output,
                                COPY_BUFFER_SIZE
                            )

                            output.flush()
                        }
                    }

                if (
                    !temporaryFile.exists() ||
                    temporaryFile.length() <= 0L
                ) {

                    throw IllegalStateException(
                        "Unable to prepare Vault preview."
                    )
                }

                if (
                    finalFile.exists()
                ) {

                    finalFile.delete()
                }

                if (
                    !temporaryFile.renameTo(
                        finalFile
                    )
                ) {

                    temporaryFile.copyTo(
                        target =
                            finalFile,
                        overwrite =
                            true
                    )

                    temporaryFile.delete()
                }

                finalFile.setLastModified(
                    System.currentTimeMillis()
                )

                finalFile

            } catch (
                throwable: Throwable
            ) {

                runCatching {
                    temporaryFile.delete()
                }

                runCatching {
                    finalFile.delete()
                }

                throw throwable
            }
        }
    }

    fun deleteTempFilesForItem(
        itemId: String
    ) {

        tempDirectory
            .listFiles()
            ?.filter {
                    file ->

                file.name.startsWith(
                    "$itemId."
                )
            }
            ?.forEach {
                    file ->

                runCatching {
                    file.delete()
                }
            }
    }

    fun cleanupAll() {

        tempDirectory
            .listFiles()
            ?.forEach {
                    file ->

                runCatching {
                    file.deleteRecursively()
                }
            }
    }

    fun cleanupExpiredFiles() {

        val cutoff =
            System.currentTimeMillis() -
                    TEMP_FILE_MAX_AGE_MS

        tempDirectory
            .listFiles()
            ?.forEach {
                    file ->

                if (
                    file.lastModified() <
                    cutoff
                ) {

                    runCatching {
                        file.deleteRecursively()
                    }
                }
            }
    }

    private fun resolveExtension(
        item: VaultItem
    ): String {

        val fromMime =
            MimeTypeMap
                .getSingleton()
                .getExtensionFromMimeType(
                    item.mimeType
                )
                ?.lowercase()
                ?.takeIf {
                        extension ->

                    extension.matches(
                        SAFE_EXTENSION_REGEX
                    )
                }

        if (
            fromMime != null
        ) {

            return fromMime
        }

        val fromName =
            item.fileName
                .substringAfterLast(
                    '.',
                    ""
                )
                .lowercase()
                .takeIf {
                        extension ->

                    extension.matches(
                        SAFE_EXTENSION_REGEX
                    )
                }

        if (
            fromName != null
        ) {

            return fromName
        }

        return when (
            item.mediaType
        ) {

            com.muneebdev.statussaver.domain.model.MediaType.IMAGE ->
                "jpg"

            com.muneebdev.statussaver.domain.model.MediaType.VIDEO ->
                "mp4"
        }
    }

    companion object {

        private const val TEMP_DIRECTORY_NAME =
            "private_vault_preview"

        private const val COPY_BUFFER_SIZE =
            64 * 1024

        private const val TEMP_FILE_MAX_AGE_MS =
            15L * 60L * 1000L

        private val SAFE_EXTENSION_REGEX =
            Regex(
                "^[a-z0-9]{1,8}$"
            )
    }
}