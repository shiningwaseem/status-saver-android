package com.muneebdev.statussaver.ui.screens.story

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.storage.DirectShareManager
import com.muneebdev.statussaver.storage.DirectShareResult
import com.muneebdev.statussaver.storage.DirectShareTarget
import com.muneebdev.statussaver.storage.MediaBulkActionManager
import com.muneebdev.statussaver.storage.SeenStatusStore
import com.muneebdev.statussaver.ui.screens.home.HomeMediaFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoryViewerUiState(
    val isLoading: Boolean =
        true,
    val sourceType: SourceType =
        SourceType.WHATSAPP,
    val filter: HomeMediaFilter =
        HomeMediaFilter.ALL,
    val items: List<StatusMedia> =
        emptyList(),
    val startIndex: Int =
        0,
    val savingIds: Set<Long> =
        emptySet()
)

@HiltViewModel
class StoryViewerViewModel @Inject constructor(
    savedStateHandle:
    SavedStateHandle,
    private val statusRepository:
    StatusRepository,
    private val settingsRepository:
    SettingsRepository,
    private val seenStatusStore:
    SeenStatusStore,
    private val bulkActionManager:
    MediaBulkActionManager,
    private val directShareManager:
    DirectShareManager
) : ViewModel() {

    private val sourceType =
        runCatching {

            SourceType.valueOf(
                savedStateHandle
                    .get<String>(
                        STORY_SOURCE_ARGUMENT
                    )
                    ?: SourceType
                        .WHATSAPP
                        .name
            )

        }.getOrDefault(
            SourceType.WHATSAPP
        )

    private val filter =
        runCatching {

            HomeMediaFilter.valueOf(
                savedStateHandle
                    .get<String>(
                        STORY_FILTER_ARGUMENT
                    )
                    ?: HomeMediaFilter
                        .ALL
                        .name
            )

        }.getOrDefault(
            HomeMediaFilter.ALL
        )

    private val startingMediaId =
        savedStateHandle
            .get<Long>(
                STORY_MEDIA_ID_ARGUMENT
            )
            ?: 0L

    private val _uiState =
        MutableStateFlow(
            StoryViewerUiState(
                sourceType =
                    sourceType,
                filter =
                    filter
            )
        )

    val uiState =
        _uiState.asStateFlow()

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    init {

        loadStories()
    }

    private fun loadStories() {

        viewModelScope.launch {

            val settings =
                settingsRepository
                    .getSettings()

            val allStatuses =
                statusRepository
                    .observeBySource(
                        sourceType
                    )
                    .first()

            val sorted =
                when (
                    settings.sortOrder
                ) {

                    SortOrder.NEWEST_FIRST ->
                        allStatuses
                            .sortedByDescending {
                                it.dateModified
                            }

                    SortOrder.OLDEST_FIRST ->
                        allStatuses
                            .sortedBy {
                                it.dateModified
                            }
                }

            val seenUris =
                seenStatusStore
                    .observeSeenUris(
                        sourceType
                    )
                    .value

            val filtered =
                when (filter) {

                    HomeMediaFilter.ALL ->
                        sorted

                    HomeMediaFilter.IMAGES ->
                        sorted.filter {
                            it.mediaType ==
                                    MediaType.IMAGE
                        }

                    HomeMediaFilter.VIDEOS ->
                        sorted.filter {
                            it.mediaType ==
                                    MediaType.VIDEO
                        }

                    HomeMediaFilter.NEW ->
                        sorted.filter {
                            it.uri !in
                                    seenUris
                        }
                }

            val startIndex =
                filtered
                    .indexOfFirst {
                        it.id ==
                                startingMediaId
                    }
                    .takeIf {
                        it >= 0
                    }
                    ?: 0

            _uiState.update {
                    current ->

                current.copy(
                    isLoading =
                        false,
                    sourceType =
                        sourceType,
                    filter =
                        filter,
                    items =
                        filtered,
                    startIndex =
                        startIndex
                )
            }
        }
    }

    fun markSeen(
        media: StatusMedia
    ) {

        seenStatusStore
            .markSeen(
                sourceType =
                    sourceType,
                uri =
                    media.uri
            )
    }

    fun toggleFavorite(
        media: StatusMedia
    ) {

        viewModelScope.launch {

            statusRepository
                .setFavorite(
                    uri =
                        media.uri,
                    isFavorite =
                        !media.isFavorite
                )

            refreshMedia(
                media.id
            )
        }
    }

    fun save(
        media: StatusMedia
    ) {

        if (
            media.isSaved ||
            media.id in
            _uiState.value.savingIds
        ) {

            viewModelScope.launch {

                _messages.emit(
                    "Already saved."
                )
            }

            return
        }

        _uiState.update {
                current ->

            current.copy(
                savingIds =
                    current.savingIds +
                            media.id
            )
        }

        viewModelScope.launch {

            try {

                val result =
                    bulkActionManager
                        .saveSelected(
                            listOf(media)
                        )

                _messages.emit(
                    result.message
                )

                refreshMedia(
                    media.id
                )

            } finally {

                _uiState.update {
                        current ->

                    current.copy(
                        savingIds =
                            current.savingIds -
                                    media.id
                    )
                }
            }
        }
    }

    fun share(
        media: StatusMedia
    ) {

        val result =
            bulkActionManager
                .shareSelected(
                    listOf(media)
                )

        viewModelScope.launch {

            _messages.emit(
                result.message
            )
        }
    }

    fun shareWhatsApp(
        media: StatusMedia
    ) {

        handleDirectShare(
            directShareManager.share(
                media =
                    media,
                target =
                    DirectShareTarget.WHATSAPP
            )
        )
    }

    fun shareWhatsAppBusiness(
        media: StatusMedia
    ) {

        handleDirectShare(
            directShareManager.share(
                media =
                    media,
                target =
                    DirectShareTarget.WHATSAPP_BUSINESS
            )
        )
    }

    private fun handleDirectShare(
        result: DirectShareResult
    ) {

        viewModelScope.launch {

            when (result) {

                DirectShareResult.Success -> Unit

                is DirectShareResult.AppNotInstalled -> {

                    _messages.emit(
                        when (
                            result.target
                        ) {

                            DirectShareTarget.WHATSAPP ->
                                "WhatsApp is not installed."

                            DirectShareTarget.WHATSAPP_BUSINESS ->
                                "WhatsApp Business is not installed."
                        }
                    )
                }

                is DirectShareResult.Failure -> {

                    _messages.emit(
                        result.message
                    )
                }
            }
        }
    }

    private suspend fun refreshMedia(
        mediaId: Long
    ) {

        val refreshed =
            statusRepository
                .getById(
                    mediaId
                )
                ?: return

        _uiState.update {
                current ->

            current.copy(
                items =
                    current.items.map {
                            media ->

                        if (
                            media.id ==
                            refreshed.id
                        ) {

                            refreshed

                        } else {

                            media
                        }
                    }
            )
        }
    }

    companion object {

        const val STORY_SOURCE_ARGUMENT =
            "sourceType"

        const val STORY_FILTER_ARGUMENT =
            "filter"

        const val STORY_MEDIA_ID_ARGUMENT =
            "mediaId"
    }
}