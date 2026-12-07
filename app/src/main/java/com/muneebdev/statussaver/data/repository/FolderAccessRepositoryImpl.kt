package com.muneebdev.statussaver.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.muneebdev.statussaver.domain.repository.FolderAccessRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderAccessRepositoryImpl @Inject constructor(
    @ApplicationContext
    private val context: Context
) : FolderAccessRepository {

    private val contentResolver
        get() = context.contentResolver

    override suspend fun persistReadAccess(
        treeUri: String
    ): Result<Unit> {

        return withContext(
            Dispatchers.IO
        ) {

            runCatching {

                val uri = Uri.parse(
                    treeUri
                )

                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    override suspend fun releasePersistedAccess(
        treeUri: String
    ): Result<Unit> {

        return withContext(
            Dispatchers.IO
        ) {

            runCatching {

                val uri = Uri.parse(
                    treeUri
                )

                val persistedPermission =
                    contentResolver
                        .persistedUriPermissions
                        .firstOrNull { permission ->
                            permission.uri == uri
                        }

                if (persistedPermission != null) {

                    var flags = 0

                    if (
                        persistedPermission
                            .isReadPermission
                    ) {

                        flags =
                            flags or
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }

                    if (
                        persistedPermission
                            .isWritePermission
                    ) {

                        flags =
                            flags or
                                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    }

                    if (flags != 0) {

                        contentResolver
                            .releasePersistableUriPermission(
                                uri,
                                flags
                            )
                    }
                }
            }
        }
    }

    override suspend fun hasPersistedReadAccess(
        treeUri: String
    ): Boolean {

        return withContext(
            Dispatchers.IO
        ) {

            runCatching {

                val uri = Uri.parse(
                    treeUri
                )

                contentResolver
                    .persistedUriPermissions
                    .any { permission ->

                        permission.uri == uri &&
                                permission.isReadPermission
                    }
            }.getOrDefault(
                false
            )
        }
    }

    override suspend fun isTreeReadable(
        treeUri: String
    ): Boolean {

        return withContext(
            Dispatchers.IO
        ) {

            runCatching {

                val uri = Uri.parse(
                    treeUri
                )

                val hasPermission =
                    contentResolver
                        .persistedUriPermissions
                        .any { permission ->

                            permission.uri == uri &&
                                    permission.isReadPermission
                        }

                if (!hasPermission) {
                    return@runCatching false
                }

                val documentFile =
                    DocumentFile.fromTreeUri(
                        context,
                        uri
                    )

                documentFile != null &&
                        documentFile.exists() &&
                        documentFile.canRead()
            }.getOrDefault(
                false
            )
        }
    }

    override suspend fun getDisplayName(
        treeUri: String
    ): String {

        return withContext(
            Dispatchers.IO
        ) {

            runCatching {

                val uri = Uri.parse(
                    treeUri
                )

                DocumentFile
                    .fromTreeUri(
                        context,
                        uri
                    )
                    ?.name
                    ?.takeIf { name ->
                        name.isNotBlank()
                    }
                    ?: "Selected folder"
            }.getOrDefault(
                "Selected folder"
            )
        }
    }
}