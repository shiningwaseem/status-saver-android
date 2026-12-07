package com.muneebdev.statussaver.domain.usecase

import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.repository.FolderAccessRepository
import com.muneebdev.statussaver.domain.repository.FolderRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.storage.StatusScanResult
import com.muneebdev.statussaver.storage.StatusScanner
import javax.inject.Inject

sealed interface ScanStatusesResult {

    data class Success(
        val count: Int
    ) : ScanStatusesResult

    data object NotConnected :
        ScanStatusesResult

    data object PermissionLost :
        ScanStatusesResult

    data class Failure(
        val message: String
    ) : ScanStatusesResult
}

class ScanStatusesUseCase @Inject constructor(
    private val folderRepository:
    FolderRepository,
    private val folderAccessRepository:
    FolderAccessRepository,
    private val statusRepository:
    StatusRepository,
    private val statusScanner:
    StatusScanner
) {

    suspend operator fun invoke(
        sourceType: SourceType
    ): ScanStatusesResult {

        val connection =
            folderRepository
                .getConnection(
                    sourceType
                )
                ?: return ScanStatusesResult
                    .NotConnected

        val readable =
            folderAccessRepository
                .isTreeReadable(
                    connection.treeUri
                )

        if (!readable) {

            folderRepository
                .removeConnection(
                    sourceType
                )

            return ScanStatusesResult
                .PermissionLost
        }

        return when (
            val result =
                statusScanner.scan(
                    treeUri =
                        connection.treeUri,
                    sourceType =
                        sourceType
                )
        ) {

            is StatusScanResult.Success -> {

                /*
                 * Remove old temporary scan entries.
                 *
                 * Saved/favorite metadata is deliberately retained.
                 */
                statusRepository
                    .clearTemporaryStatuses(
                        sourceType
                    )

                statusRepository
                    .addStatuses(
                        result.statuses
                    )

                ScanStatusesResult.Success(
                    count =
                        result.statuses.size
                )
            }

            is StatusScanResult.Failure -> {

                ScanStatusesResult.Failure(
                    message =
                        result.message
                )
            }
        }
    }
}