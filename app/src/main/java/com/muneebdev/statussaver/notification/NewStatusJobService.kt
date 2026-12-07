package com.muneebdev.statussaver.notification

import android.app.job.JobParameters
import android.app.job.JobService
import dagger.hilt.android.EntryPointAccessors
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.usecase.ScanStatusesResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NewStatusJobService :
    JobService() {

    private var runningJob:
            Job? =
        null

    override fun onStartJob(
        params: JobParameters?
    ): Boolean {

        if (
            params == null
        ) {

            return false
        }

        if (
            !NewStatusNotificationHelper
                .canShowNotifications(
                    applicationContext
                )
        ) {

            return false
        }

        val scope =
            CoroutineScope(
                SupervisorJob() +
                        Dispatchers.IO
            )

        runningJob =
            scope.launch {

                var shouldRetry =
                    false

                try {

                    checkForNewStatuses()

                } catch (
                    _: CancellationException
                ) {

                    shouldRetry =
                        true

                } catch (
                    _: Throwable
                ) {

                    shouldRetry =
                        true

                } finally {

                    jobFinished(
                        params,
                        shouldRetry
                    )
                }
            }

        return true
    }

    override fun onStopJob(
        params: JobParameters?
    ): Boolean {

        runningJob
            ?.cancel()

        runningJob =
            null

        return true
    }

    private suspend fun checkForNewStatuses() {

        val entryPoint =
            EntryPointAccessors
                .fromApplication(
                    applicationContext,
                    NewStatusJobEntryPoint::class.java
                )

        val folderRepository =
            entryPoint
                .folderRepository()

        val folderAccessRepository =
            entryPoint
                .folderAccessRepository()

        val statusRepository =
            entryPoint
                .statusRepository()

        val scanStatusesUseCase =
            entryPoint
                .scanStatusesUseCase()

        SourceType
            .entries
            .forEach {
                    sourceType ->

                val connection =
                    folderRepository
                        .getConnection(
                            sourceType
                        )
                        ?: return@forEach

                val readable =
                    folderAccessRepository
                        .isTreeReadable(
                            connection.treeUri
                        )

                if (
                    !readable
                ) {

                    return@forEach
                }

                val beforeStatuses =
                    statusRepository
                        .observeBySource(
                            sourceType
                        )
                        .first()

                val beforeUris =
                    beforeStatuses
                        .map {
                                media ->
                            media.uri
                        }
                        .toSet()

                val scanResult =
                    scanStatusesUseCase(
                        sourceType
                    )

                if (
                    scanResult !is
                            ScanStatusesResult.Success
                ) {

                    return@forEach
                }

                val afterStatuses =
                    statusRepository
                        .observeBySource(
                            sourceType
                        )
                        .first()

                /*
                 * When there is no previous baseline,
                 * populate the DB silently and avoid
                 * notifying the user about every existing
                 * status on the first background scan.
                 */
                if (
                    beforeUris.isEmpty()
                ) {

                    return@forEach
                }

                val newStatuses =
                    afterStatuses
                        .filter {
                                media ->

                            media.uri !in
                                    beforeUris
                        }

                if (
                    newStatuses.isNotEmpty()
                ) {

                    NewStatusNotificationHelper
                        .showNewStatusNotification(
                            context =
                                applicationContext,
                            sourceType =
                                sourceType,
                            newCount =
                                newStatuses.size
                        )
                }
            }
    }
}