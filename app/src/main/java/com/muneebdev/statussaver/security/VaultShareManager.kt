package com.muneebdev.statussaver.security

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.muneebdev.statussaver.domain.model.MediaType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

enum class VaultShareTarget {

    SYSTEM,

    WHATSAPP,

    WHATSAPP_BUSINESS
}

sealed interface VaultShareResult {

    data object Success :
        VaultShareResult

    data class AppNotInstalled(
        val target: VaultShareTarget
    ) : VaultShareResult

    data class Failure(
        val message: String
    ) : VaultShareResult
}

@Singleton
class VaultShareManager @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val cryptoManager:
    VaultCryptoManager
) {

    private val shareDirectory =
        File(
            context.cacheDir,
            SHARE_DIRECTORY_NAME
        ).apply {

            if (
                !exists()
            ) {

                mkdirs()
            }
        }

    private val cleanupHandler =
        Handler(
            Looper.getMainLooper()
        )

    init {

        /*
         * App process mein manager create hote hi
         * purani stale decrypted share files remove.
         */
        cleanupExpiredShareFiles()
    }

    suspend fun share(
        item: VaultItem,
        target: VaultShareTarget
    ): VaultShareResult {

        val shareFile =
            try {

                withContext(
                    Dispatchers.IO
                ) {

                    cleanupExpiredShareFiles()

                    prepareShareFile(
                        item
                    )
                }

            } catch (
                throwable: Throwable
            ) {

                return VaultShareResult
                    .Failure(
                        throwable.message
                            ?.takeIf {
                                    message ->

                                message.isNotBlank()
                            }
                            ?: "Unable to prepare Vault media for sharing."
                    )
            }

        val contentUri =
            try {

                FileProvider
                    .getUriForFile(
                        context,
                        "${context.packageName}$AUTHORITY_SUFFIX",
                        shareFile
                    )

            } catch (
                throwable: Throwable
            ) {

                runCatching {
                    shareFile.delete()
                }

                return VaultShareResult
                    .Failure(
                        throwable.message
                            ?: "Unable to create secure share link."
                    )
            }

        val mimeType =
            resolveMimeType(
                item
            )

        val sendIntent =
            Intent(
                Intent.ACTION_SEND
            ).apply {

                type =
                    mimeType

                putExtra(
                    Intent.EXTRA_STREAM,
                    contentUri
                )

                clipData =
                    ClipData.newUri(
                        context.contentResolver,
                        "Private Vault media",
                        contentUri
                    )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

        val launchIntent =
            when (
                target
            ) {

                VaultShareTarget.SYSTEM -> {

                    Intent.createChooser(
                        sendIntent,
                        "Share Vault media"
                    ).apply {

                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK
                        )

                        addFlags(
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }

                VaultShareTarget.WHATSAPP -> {

                    sendIntent
                        .apply {

                            setPackage(
                                WHATSAPP_PACKAGE
                            )

                            addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK
                            )
                        }
                }

                VaultShareTarget.WHATSAPP_BUSINESS -> {

                    sendIntent
                        .apply {

                            setPackage(
                                WHATSAPP_BUSINESS_PACKAGE
                            )

                            addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK
                            )
                        }
                }
            }

        return try {

            withContext(
                Dispatchers.Main.immediate
            ) {

                context.startActivity(
                    launchIntent
                )
            }

            /*
             * Receiving app ko media read karne ka time
             * milta hai. Decrypted share copy permanent
             * nahi rehti.
             */
            scheduleAutomaticCleanup(
                shareFile
            )

            VaultShareResult.Success

        } catch (
            _: ActivityNotFoundException
        ) {

            runCatching {
                shareFile.delete()
            }

            VaultShareResult
                .AppNotInstalled(
                    target
                )

        } catch (
            throwable: Throwable
        ) {

            runCatching {
                shareFile.delete()
            }

            VaultShareResult
                .Failure(
                    throwable.message
                        ?: "Unable to share Vault media."
                )
        }
    }

    fun cleanupExpiredShareFiles() {

        if (
            !shareDirectory.exists()
        ) {

            return
        }

        val cutoff =
            System.currentTimeMillis() -
                    SHARE_FILE_MAX_AGE_MS

        shareDirectory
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

    fun cleanupAllShareFiles() {

        shareDirectory
            .listFiles()
            ?.forEach {
                    file ->

                runCatching {
                    file.deleteRecursively()
                }
            }
    }

    private fun prepareShareFile(
        item: VaultItem
    ): File {

        if (
            !shareDirectory.exists()
        ) {

            shareDirectory.mkdirs()
        }

        val extension =
            resolveExtension(
                item
            )

        val safeName =
            sanitizeBaseName(
                item.fileName
            )

        val uniquePart =
            UUID
                .randomUUID()
                .toString()
                .take(
                    8
                )

        val finalFile =
            File(
                shareDirectory,
                "${safeName}_$uniquePart.$extension"
            )

        val temporaryFile =
            File(
                shareDirectory,
                "${finalFile.name}.tmp"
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
                temporaryFile.length() <=
                0L
            ) {

                throw IllegalStateException(
                    "Unable to decrypt Vault media for sharing."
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

            return finalFile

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

    private fun scheduleAutomaticCleanup(
        file: File
    ) {

        cleanupHandler
            .postDelayed(
                {

                    runCatching {

                        if (
                            file.exists()
                        ) {

                            file.delete()
                        }
                    }

                },
                SHARE_FILE_MAX_AGE_MS
            )
    }

    private fun resolveMimeType(
        item: VaultItem
    ): String {

        val savedMime =
            item.mimeType
                .trim()
                .takeIf {
                        mime ->

                    mime.contains(
                        '/'
                    )
                }

        if (
            savedMime != null
        ) {

            return savedMime
        }

        val extension =
            resolveExtension(
                item
            )

        val mapped =
            MimeTypeMap
                .getSingleton()
                .getMimeTypeFromExtension(
                    extension
                )

        if (
            !mapped.isNullOrBlank()
        ) {

            return mapped
        }

        return when (
            item.mediaType
        ) {

            MediaType.IMAGE ->
                "image/*"

            MediaType.VIDEO ->
                "video/*"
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

                    SAFE_EXTENSION_REGEX
                        .matches(
                            extension
                        )
                }

        if (
            fromMime != null
        ) {

            return fromMime
        }

        val fromFileName =
            item.fileName
                .substringAfterLast(
                    '.',
                    ""
                )
                .lowercase()
                .takeIf {
                        extension ->

                    SAFE_EXTENSION_REGEX
                        .matches(
                            extension
                        )
                }

        if (
            fromFileName != null
        ) {

            return fromFileName
        }

        return when (
            item.mediaType
        ) {

            MediaType.IMAGE ->
                "jpg"

            MediaType.VIDEO ->
                "mp4"
        }
    }

    private fun sanitizeBaseName(
        fileName: String
    ): String {

        val withoutExtension =
            fileName
                .substringBeforeLast(
                    '.',
                    fileName
                )

        val sanitized =
            withoutExtension
                .replace(
                    UNSAFE_FILE_NAME_REGEX,
                    "_"
                )
                .trim(
                    '_'
                )
                .take(
                    MAX_BASE_NAME_LENGTH
                )

        return sanitized
            .ifBlank {
                "vault_media"
            }
    }

    companion object {

        private const val AUTHORITY_SUFFIX =
            ".vault.fileprovider"

        private const val SHARE_DIRECTORY_NAME =
            "private_vault_share"

        private const val WHATSAPP_PACKAGE =
            "com.whatsapp"

        private const val WHATSAPP_BUSINESS_PACKAGE =
            "com.whatsapp.w4b"

        private const val COPY_BUFFER_SIZE =
            64 * 1024

        /*
         * Successful share ke baad decrypted copy
         * maximum 60 minutes rakhi jati hai.
         *
         * Isse large videos ko receiving app ke paas
         * read karne ke liye enough time milta hai.
         */
        private const val SHARE_FILE_MAX_AGE_MS =
            60L * 60L * 1000L

        private const val MAX_BASE_NAME_LENGTH =
            48

        private val SAFE_EXTENSION_REGEX =
            Regex(
                "^[a-z0-9]{1,8}$"
            )

        private val UNSAFE_FILE_NAME_REGEX =
            Regex(
                "[^A-Za-z0-9_-]+"
            )
    }
}