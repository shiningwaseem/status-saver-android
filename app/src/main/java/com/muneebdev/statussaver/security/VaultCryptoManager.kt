package com.muneebdev.statussaver.security

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

data class VaultEncryptionResult(
    val encryptedFileName: String,
    val plainSizeBytes: Long
)

@Singleton
class VaultCryptoManager @Inject constructor(
    @ApplicationContext
    private val context: Context
) {

    private val vaultDirectory: File =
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

    fun encryptUri(
        uriString: String
    ): VaultEncryptionResult {

        val uri =
            Uri.parse(
                uriString
            )

        val inputStream =
            context
                .contentResolver
                .openInputStream(
                    uri
                )
                ?: throw IllegalStateException(
                    "Unable to open source media."
                )

        return inputStream.use {
                input ->

            encryptInputStream(
                input
            )
        }
    }

    private fun encryptInputStream(
        sourceInput: InputStream
    ): VaultEncryptionResult {

        val encryptedFileName =
            "${UUID.randomUUID()}$VAULT_FILE_EXTENSION"

        val finalFile =
            File(
                vaultDirectory,
                encryptedFileName
            )

        val temporaryFile =
            File(
                vaultDirectory,
                "$encryptedFileName.tmp"
            )

        val key =
            getOrCreateSecretKey()

        val cipher =
            Cipher.getInstance(
                TRANSFORMATION
            ).apply {

                init(
                    Cipher.ENCRYPT_MODE,
                    key
                )
            }

        val iv =
            cipher.iv

        var totalPlainBytes =
            0L

        try {

            FileOutputStream(
                temporaryFile
            ).use {
                    fileOutput ->

                BufferedOutputStream(
                    fileOutput
                ).use {
                        bufferedOutput ->

                    val headerOutput =
                        DataOutputStream(
                            bufferedOutput
                        )

                    headerOutput.writeInt(
                        FILE_MAGIC
                    )

                    headerOutput.writeInt(
                        FILE_VERSION
                    )

                    headerOutput.writeInt(
                        iv.size
                    )

                    headerOutput.write(
                        iv
                    )

                    headerOutput.flush()

                    CipherOutputStream(
                        bufferedOutput,
                        cipher
                    ).use {
                            encryptedOutput ->

                        BufferedInputStream(
                            sourceInput
                        ).use {
                                bufferedInput ->

                            val buffer =
                                ByteArray(
                                    COPY_BUFFER_SIZE
                                )

                            while (
                                true
                            ) {

                                val read =
                                    bufferedInput.read(
                                        buffer
                                    )

                                if (
                                    read <= 0
                                ) {

                                    break
                                }

                                encryptedOutput.write(
                                    buffer,
                                    0,
                                    read
                                )

                                totalPlainBytes +=
                                    read.toLong()
                            }
                        }
                    }
                }
            }

            if (
                finalFile.exists()
            ) {

                finalFile.delete()
            }

            val renamed =
                temporaryFile.renameTo(
                    finalFile
                )

            if (
                !renamed
            ) {

                temporaryFile
                    .copyTo(
                        target =
                            finalFile,
                        overwrite =
                            true
                    )

                temporaryFile.delete()
            }

            return VaultEncryptionResult(
                encryptedFileName =
                    encryptedFileName,
                plainSizeBytes =
                    totalPlainBytes
            )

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

    fun openDecryptedInputStream(
        encryptedFileName: String
    ): InputStream {

        val encryptedFile =
            getEncryptedFile(
                encryptedFileName
            )

        if (
            !encryptedFile.exists()
        ) {

            throw IllegalStateException(
                "Encrypted Vault file is missing."
            )
        }

        val fileInput =
            FileInputStream(
                encryptedFile
            )

        try {

            val bufferedInput =
                BufferedInputStream(
                    fileInput
                )

            val headerInput =
                DataInputStream(
                    bufferedInput
                )

            val magic =
                headerInput.readInt()

            if (
                magic !=
                FILE_MAGIC
            ) {

                throw IllegalStateException(
                    "Invalid Vault file."
                )
            }

            val version =
                headerInput.readInt()

            if (
                version !=
                FILE_VERSION
            ) {

                throw IllegalStateException(
                    "Unsupported Vault file version."
                )
            }

            val ivSize =
                headerInput.readInt()

            if (
                ivSize <= 0 ||
                ivSize >
                MAX_IV_SIZE
            ) {

                throw IllegalStateException(
                    "Invalid Vault encryption header."
                )
            }

            val iv =
                ByteArray(
                    ivSize
                )

            headerInput.readFully(
                iv
            )

            val cipher =
                Cipher.getInstance(
                    TRANSFORMATION
                ).apply {

                    init(
                        Cipher.DECRYPT_MODE,
                        getOrCreateSecretKey(),
                        GCMParameterSpec(
                            GCM_TAG_LENGTH_BITS,
                            iv
                        )
                    )
                }

            return CipherInputStream(
                bufferedInput,
                cipher
            )

        } catch (
            throwable: Throwable
        ) {

            runCatching {
                fileInput.close()
            }

            throw throwable
        }
    }

    fun encryptedFileExists(
        encryptedFileName: String
    ): Boolean {

        return getEncryptedFile(
            encryptedFileName
        ).exists()
    }

    fun deleteEncryptedFile(
        encryptedFileName: String
    ): Boolean {

        val file =
            getEncryptedFile(
                encryptedFileName
            )

        return !file.exists() ||
                file.delete()
    }

    private fun getEncryptedFile(
        encryptedFileName: String
    ): File {

        require(
            VALID_FILE_NAME_REGEX
                .matches(
                    encryptedFileName
                )
        ) {
            "Invalid Vault file name."
        }

        return File(
            vaultDirectory,
            encryptedFileName
        )
    }

    private fun getOrCreateSecretKey():
            SecretKey {

        val keyStore =
            KeyStore
                .getInstance(
                    ANDROID_KEYSTORE
                )
                .apply {

                    load(
                        null
                    )
                }

        val existing =
            keyStore
                .getKey(
                    KEY_ALIAS,
                    null
                ) as? SecretKey

        if (
            existing != null
        ) {

            return existing
        }

        val keyGenerator =
            KeyGenerator
                .getInstance(
                    KeyProperties
                        .KEY_ALGORITHM_AES,
                    ANDROID_KEYSTORE
                )

        val specification =
            KeyGenParameterSpec
                .Builder(
                    KEY_ALIAS,
                    KeyProperties
                        .PURPOSE_ENCRYPT or
                            KeyProperties
                                .PURPOSE_DECRYPT
                )
                .setBlockModes(
                    KeyProperties
                        .BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties
                        .ENCRYPTION_PADDING_NONE
                )
                .setKeySize(
                    256
                )
                .setRandomizedEncryptionRequired(
                    true
                )
                .build()

        keyGenerator.init(
            specification
        )

        return keyGenerator
            .generateKey()
    }

    companion object {

        private const val VAULT_DIRECTORY_NAME =
            "private_vault"

        private const val VAULT_FILE_EXTENSION =
            ".ssv"

        private const val ANDROID_KEYSTORE =
            "AndroidKeyStore"

        private const val KEY_ALIAS =
            "status_saver_private_vault_key_v1"

        private const val TRANSFORMATION =
            "AES/GCM/NoPadding"

        private const val GCM_TAG_LENGTH_BITS =
            128

        private const val FILE_MAGIC =
            0x53535631

        private const val FILE_VERSION =
            1

        private const val COPY_BUFFER_SIZE =
            64 * 1024

        private const val MAX_IV_SIZE =
            64

        private val VALID_FILE_NAME_REGEX =
            Regex(
                "^[a-fA-F0-9-]{36}\\.ssv$"
            )
    }
}