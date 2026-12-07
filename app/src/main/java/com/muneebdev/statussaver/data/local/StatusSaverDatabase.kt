package com.muneebdev.statussaver.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.muneebdev.statussaver.data.local.dao.FolderConnectionDao
import com.muneebdev.statussaver.data.local.dao.PremiumStateDao
import com.muneebdev.statussaver.data.local.dao.StatusMediaDao
import com.muneebdev.statussaver.data.local.dao.UserSettingsDao
import com.muneebdev.statussaver.data.local.entity.FolderConnectionEntity
import com.muneebdev.statussaver.data.local.entity.PremiumStateEntity
import com.muneebdev.statussaver.data.local.entity.StatusMediaEntity
import com.muneebdev.statussaver.data.local.entity.UserSettingsEntity

@Database(
    entities = [
        StatusMediaEntity::class,
        FolderConnectionEntity::class,
        UserSettingsEntity::class,
        PremiumStateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StatusSaverDatabase :
    RoomDatabase() {

    abstract fun statusMediaDao():
            StatusMediaDao

    abstract fun folderConnectionDao():
            FolderConnectionDao

    abstract fun userSettingsDao():
            UserSettingsDao

    abstract fun premiumStateDao():
            PremiumStateDao

    companion object {

        const val DATABASE_NAME =
            "status_saver_database.db"

        val MIGRATION_1_2 =
            object :
                Migration(
                    1,
                    2
                ) {

                override fun migrate(
                    database:
                    SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        ALTER TABLE status_media
                        ADD COLUMN savedUri TEXT
                        DEFAULT NULL
                        """
                            .trimIndent()
                    )
                }
            }
    }
}