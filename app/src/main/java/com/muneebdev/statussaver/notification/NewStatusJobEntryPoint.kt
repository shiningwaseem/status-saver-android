package com.muneebdev.statussaver.notification

import com.muneebdev.statussaver.domain.repository.FolderAccessRepository
import com.muneebdev.statussaver.domain.repository.FolderRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.domain.usecase.ScanStatusesUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(
    SingletonComponent::class
)
interface NewStatusJobEntryPoint {

    fun folderRepository():
            FolderRepository

    fun folderAccessRepository():
            FolderAccessRepository

    fun statusRepository():
            StatusRepository

    fun scanStatusesUseCase():
            ScanStatusesUseCase
}