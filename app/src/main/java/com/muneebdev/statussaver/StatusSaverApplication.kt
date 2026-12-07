package com.muneebdev.statussaver

import android.app.Application
import com.muneebdev.statussaver.notification.NewStatusNotificationHelper
import com.muneebdev.statussaver.notification.NewStatusNotificationScheduler
import com.muneebdev.statussaver.storage.CacheAutoCleanupStore
import com.muneebdev.statussaver.storage.CacheCleanupManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class StatusSaverApplication :
    Application() {

    private val applicationScope =
        CoroutineScope(
            SupervisorJob() +
                    Dispatchers.IO
        )

    override fun onCreate() {

        super.onCreate()

        NewStatusNotificationHelper
            .createChannel(
                this
            )

        NewStatusNotificationScheduler
            .schedule(
                this
            )

        applicationScope.launch {

            val cleanupStore =
                CacheAutoCleanupStore(
                    this@StatusSaverApplication
                )

            CacheCleanupManager
                .cleanIfNeeded(
                    context =
                        this@StatusSaverApplication,
                    policy =
                        cleanupStore
                            .getPolicy()
                )
        }
    }
}