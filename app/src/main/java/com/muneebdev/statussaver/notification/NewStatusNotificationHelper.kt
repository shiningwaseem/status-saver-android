package com.muneebdev.statussaver.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.muneebdev.statussaver.MainActivity
import com.muneebdev.statussaver.R
import com.muneebdev.statussaver.domain.model.SourceType

object NewStatusNotificationHelper {

    private const val CHANNEL_ID =
        "new_status_updates"

    private const val CHANNEL_NAME =
        "New Status Updates"

    private const val CHANNEL_DESCRIPTION =
        "Notifications when new WhatsApp statuses are detected."

    fun createChannel(
        context: Context
    ) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager
                        .IMPORTANCE_DEFAULT
                ).apply {

                    description =
                        CHANNEL_DESCRIPTION
                }

            val notificationManager =
                context.getSystemService(
                    NotificationManager::class.java
                )

            notificationManager
                .createNotificationChannel(
                    channel
                )
        }
    }

    fun canShowNotifications(
        context: Context
    ): Boolean {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            val permission =
                ContextCompat
                    .checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    )

            if (
                permission !=
                PackageManager.PERMISSION_GRANTED
            ) {

                return false
            }
        }

        return NotificationManagerCompat
            .from(
                context
            )
            .areNotificationsEnabled()
    }

    fun showNewStatusNotification(
        context: Context,
        sourceType: SourceType,
        newCount: Int
    ) {

        if (
            newCount <= 0 ||
            !canShowNotifications(
                context
            )
        ) {

            return
        }

        createChannel(
            context
        )

        val sourceName =
            when (
                sourceType
            ) {

                SourceType.WHATSAPP ->
                    "WhatsApp"

                SourceType.WHATSAPP_BUSINESS ->
                    "WA Business"
            }

        val title =
            if (
                newCount == 1
            ) {

                "New $sourceName Status"

            } else {

                "New $sourceName Statuses"
            }

        val message =
            if (
                newCount == 1
            ) {

                "1 new status is available to view."

            } else {

                "$newCount new statuses are available to view."
            }

        val openAppIntent =
            Intent(
                context,
                MainActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

        val pendingIntent =
            PendingIntent.getActivity(
                context,
                sourceType.databaseId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification =
            NotificationCompat
                .Builder(
                    context,
                    CHANNEL_ID
                )
                .setSmallIcon(
                    R.drawable.ic_notification_status
                )
                .setContentTitle(
                    title
                )
                .setContentText(
                    message
                )
                .setStyle(
                    NotificationCompat
                        .BigTextStyle()
                        .bigText(
                            message
                        )
                )
                .setPriority(
                    NotificationCompat
                        .PRIORITY_DEFAULT
                )
                .setAutoCancel(
                    true
                )
                .setOnlyAlertOnce(
                    true
                )
                .setContentIntent(
                    pendingIntent
                )
                .setNumber(
                    newCount
                )
                .build()

        NotificationManagerCompat
            .from(
                context
            )
            .notify(
                8_000 +
                        sourceType.databaseId,
                notification
            )
    }
}