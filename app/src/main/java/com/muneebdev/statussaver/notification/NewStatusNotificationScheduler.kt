package com.muneebdev.statussaver.notification

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context

object NewStatusNotificationScheduler {

    private const val JOB_ID =
        7_701

    private const val INTERVAL_MILLIS =
        15L *
                60L *
                1_000L

    fun schedule(
        context: Context
    ) {

        val scheduler =
            context.getSystemService(
                JobScheduler::class.java
            )

        val alreadyScheduled =
            scheduler
                .allPendingJobs
                .any {
                        jobInfo ->

                    jobInfo.id ==
                            JOB_ID
                }

        if (
            alreadyScheduled
        ) {

            return
        }

        val componentName =
            ComponentName(
                context,
                NewStatusJobService::class.java
            )

        val jobInfo =
            JobInfo
                .Builder(
                    JOB_ID,
                    componentName
                )
                .setRequiredNetworkType(
                    JobInfo.NETWORK_TYPE_NONE
                )
                .setPeriodic(
                    INTERVAL_MILLIS
                )
                .build()

        scheduler.schedule(
            jobInfo
        )
    }

    fun cancel(
        context: Context
    ) {

        val scheduler =
            context.getSystemService(
                JobScheduler::class.java
            )

        scheduler.cancel(
            JOB_ID
        )
    }
}