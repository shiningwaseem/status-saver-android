package com.muneebdev.statussaver.di

import com.muneebdev.statussaver.data.repository.FolderAccessRepositoryImpl
import com.muneebdev.statussaver.data.repository.FolderRepositoryImpl
import com.muneebdev.statussaver.data.repository.PremiumStateRepositoryImpl
import com.muneebdev.statussaver.data.repository.SettingsRepositoryImpl
import com.muneebdev.statussaver.data.repository.StatusRepositoryImpl
import com.muneebdev.statussaver.domain.repository.FolderAccessRepository
import com.muneebdev.statussaver.domain.repository.FolderRepository
import com.muneebdev.statussaver.domain.repository.PremiumStateRepository
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(
    SingletonComponent::class
)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStatusRepository(
        implementation: StatusRepositoryImpl
    ): StatusRepository

    @Binds
    @Singleton
    abstract fun bindFolderRepository(
        implementation: FolderRepositoryImpl
    ): FolderRepository

    @Binds
    @Singleton
    abstract fun bindFolderAccessRepository(
        implementation: FolderAccessRepositoryImpl
    ): FolderAccessRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindPremiumStateRepository(
        implementation: PremiumStateRepositoryImpl
    ): PremiumStateRepository
}