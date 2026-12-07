package com.muneebdev.statussaver.ui.screens.preview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.storage.DeleteSavedMediaResult
import com.muneebdev.statussaver.storage.MediaStoreManager
import com.muneebdev.statussaver.storage.SaveMediaResult
import com.muneebdev.statussaver.storage.ShareManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaPreviewViewModel @Inject constructor(
    savedStateHandle:
    SavedStateHandle,
    private val statusRepository:
    StatusRepository,
    private val mediaStoreManager:
    MediaStoreManager,
    private val shareManager:
    ShareManager
) : ViewModel() {

    private val mediaId =
        savedStateHandle
            .get<Long>(
                "mediaId"
            )
            ?: 0L

    val media =
        statusRepository
            .observeById(
                mediaId
            )
            .stateIn(
                scope =
                    viewModelScope,
                started =
                    SharingStarted
                        .WhileSubscribed(
                            5_000
                        ),
                initialValue =
                    null
            )

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity = 2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    fun save() {

        viewModelScope.launch {

            val current =
                media.value
                    ?: return@launch

            when (
                val result =
                    mediaStoreManager
                        .saveMedia(
                            current
                        )
            ) {

                is SaveMediaResult.Success -> {

                    statusRepository
                        .markSaved(
                            originalUri =
                                current.uri,
                            savedUri =
                                result.savedUri
                        )

                    _messages.emit(
                        "Status saved successfully."
                    )
                }

                SaveMediaResult.AlreadySaved -> {

                    _messages.emit(
                        "This status is already saved."
                    )
                }

                is SaveMediaResult.Failure -> {

                    _messages.emit(
                        result.message
                    )
                }
            }
        }
    }

    fun share() {

        val current =
            media.value
                ?: return

        val uriToShare =
            current.savedUri
                ?: current.uri

        val result =
            shareManager.shareSingle(
                uriString =
                    uriToShare,
                mimeType =
                    current.mimeType
            )

        if (
            result.isFailure
        ) {

            viewModelScope.launch {

                _messages.emit(
                    "Could not open the share menu."
                )
            }
        }
    }

    fun toggleFavorite() {

        viewModelScope.launch {

            val current =
                media.value
                    ?: return@launch

            statusRepository
                .setFavorite(
                    uri =
                        current.uri,
                    isFavorite =
                        !current.isFavorite
                )
        }
    }

    fun deleteSavedCopy() {

        viewModelScope.launch {

            val current =
                media.value
                    ?: return@launch

            val savedUri =
                current.savedUri

            if (
                savedUri.isNullOrBlank()
            ) {

                _messages.emit(
                    "This status has not been saved."
                )

                return@launch
            }

            when (
                val result =
                    mediaStoreManager
                        .deleteSavedMedia(
                            savedUri
                        )
            ) {

                DeleteSavedMediaResult.Success -> {

                    statusRepository
                        .markUnsaved(
                            originalUri =
                                current.uri
                        )

                    _messages.emit(
                        "Saved copy deleted."
                    )
                }

                is DeleteSavedMediaResult.Failure -> {

                    _messages.emit(
                        result.message
                    )
                }
            }
        }
    }
}