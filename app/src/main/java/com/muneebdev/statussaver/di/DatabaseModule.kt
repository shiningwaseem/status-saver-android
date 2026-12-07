package com.muneebdev.statussaver.di

import android.content.Context
import androidx.room.Room
import com.muneebdev.statussaver.data.local.StatusSaverDatabase
import com.muneebdev.statussaver.data.local.dao.FolderConnectionDao
import com.muneebdev.statussaver.data.local.dao.PremiumStateDao
import com.muneebdev.statussaver.data.local.dao.StatusMediaDao
import com.muneebdev.statussaver.data.local.dao.UserSettingsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(
    SingletonComponent::class
)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideStatusSaverDatabase(
        @ApplicationContext
        context: Context
    ): StatusSaverDatabase {

        return Room
            .databaseBuilder(
                context,
                StatusSaverDatabase::class.java,
                StatusSaverDatabase.DATABASE_NAME
            )
            .addMigrations(
                StatusSaverDatabase
                    .MIGRATION_1_2
            )
            .build()
    }

    @Provides
    fun provideStatusMediaDao(
        database:
        StatusSaverDatabase
    ): StatusMediaDao {

        return database
            .statusMediaDao()
    }

    @Provides
    fun provideFolderConnectionDao(
        database:
        StatusSaverDatabase
    ): FolderConnectionDao {

        return database
            .folderConnectionDao()
    }

    @Provides
    fun provideUserSettingsDao(
        database:
        StatusSaverDatabase
    ): UserSettingsDao {

        return database
            .userSettingsDao()
    }

    @Provides
    fun providePremiumStateDao(
        database:
        StatusSaverDatabase
    ): PremiumStateDao {

        return database
            .premiumStateDao()
    }
}