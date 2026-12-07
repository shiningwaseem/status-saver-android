package com.muneebdev.statussaver.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.model.UserSettings
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.storage.DirectShareManager
import com.muneebdev.statussaver.storage.DirectShareResult
import com.muneebdev.statussaver.storage.DirectShareTarget
import com.muneebdev.statussaver.storage.MediaBulkActionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedUiState(
    val statuses: List<StatusMedia> =
        emptyList(),
    val gridSize: Int =
        2,
    val sortOrder: SortOrder =
        SortOrder.NEWEST_FIRST,
    val selectedIds: Set<Long> =
        emptySet()
) {

    val selectionMode: Boolean
        get() =
            selectedIds.isNotEmpty()

    val selectedStatuses: List<StatusMedia>
        get() =
            statuses.filter { media ->

                media.id in selectedIds
            }
}

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val statusRepository:
    StatusRepository,
    private val settingsRepository:
    SettingsRepository,
    private val bulkActionManager:
    MediaBulkActionManager,
    private val directShareManager:
    DirectShareManager
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            SavedUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity = 2
        )

    val messages: Flow<String> =
        _messages.asSharedFlow()

    private var savedStatuses:
            List<StatusMedia> =
        emptyList()

    private var currentSettings =
        UserSettings()

    init {

        observeSavedStatuses()
        observeSettings()
    }

    private fun observeSavedStatuses() {

        viewModelScope.launch {

            statusRepository
                .observeSaved()
                .collectLatest { statuses ->

                    savedStatuses =
                        statuses

                    publishStatuses()
                }
        }
    }

    private fun observeSettings() {

        viewModelScope.launch {

            settingsRepository
                .observeSettings()
                .collectLatest { settings ->

                    currentSettings =
                        settings

                    _uiState.update { current ->

                        current.copy(
                            gridSize =
                                settings
                                    .gridSize
                                    .coerceIn(
                                        2,
                                        3
                                    ),
                            sortOrder =
                                settings
                                    .sortOrder
                        )
                    }

                    publishStatuses()
                }
        }
    }

    private fun publishStatuses() {

        val sorted =
            when (
                _uiState
                    .value
                    .sortOrder
            ) {

                SortOrder.NEWEST_FIRST -> {

                    savedStatuses
                        .sortedByDescending {
                                media ->

                            media.dateModified
                        }
                }

                SortOrder.OLDEST_FIRST -> {

                    savedStatuses
                        .sortedBy {
                                media ->

                            media.dateModified
                        }
                }
            }

        val validIds =
            sorted
                .map {
                        media ->

                    media.id
                }
                .toSet()

        _uiState.update { current ->

            current.copy(
                statuses =
                    sorted,
                selectedIds =
                    current
                        .selectedIds
                        .intersect(
                            validIds
                        )
            )
        }
    }

    fun toggleSortOrder() {

        val next =
            when (
                _uiState
                    .value
                    .sortOrder
            ) {

                SortOrder.NEWEST_FIRST ->
                    SortOrder.OLDEST_FIRST

                SortOrder.OLDEST_FIRST ->
                    SortOrder.NEWEST_FIRST
            }

        val updated =
            currentSettings.copy(
                sortOrder =
                    next
            )

        currentSettings =
            updated

        _uiState.update { current ->

            current.copy(
                sortOrder =
                    next
            )
        }

        publishStatuses()

        viewModelScope.launch {

            settingsRepository
                .saveSettings(
                    updated
                )
        }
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
        }
    }

    fun shareSingle(
        media: StatusMedia
    ) {

        val result =
            bulkActionManager
                .shareSelected(
                    listOf(
                        media
                    )
                )

        viewModelScope.launch {

            _messages.emit(
                result.message
            )
        }
    }

    fun shareToWhatsApp(
        media: StatusMedia
    ) {

        val result =
            directShareManager
                .share(
                    media =
                        media,
                    target =
                        DirectShareTarget.WHATSAPP
                )

        handleDirectShare(
            result
        )
    }

    fun shareToWhatsAppBusiness(
        media: StatusMedia
    ) {

        val result =
            directShareManager
                .share(
                    media =
                        media,
                    target =
                        DirectShareTarget
                            .WHATSAPP_BUSINESS
                )

        handleDirectShare(
            result
        )
    }

    private fun handleDirectShare(
        result: DirectShareResult
    ) {

        viewModelScope.launch {

            when (
                result
            ) {

                DirectShareResult.Success -> {
                    // Target app opened.
                }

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

    fun startSelection(
        mediaId: Long
    ) {

        if (
            _uiState
                .value
                .statuses
                .none {
                        media ->

                    media.id ==
                            mediaId
                }
        ) {

            return
        }

        _uiState.update { current ->

            current.copy(
                selectedIds =
                    current
                        .selectedIds +
                            mediaId
            )
        }
    }

    fun toggleSelection(
        mediaId: Long
    ) {

        _uiState.update { current ->

            val next =
                if (
                    mediaId in
                    current.selectedIds
                ) {

                    current
                        .selectedIds -
                            mediaId

                } else {

                    current
                        .selectedIds +
                            mediaId
                }

            current.copy(
                selectedIds =
                    next
            )
        }
    }

    fun selectAll() {

        _uiState.update { current ->

            current.copy(
                selectedIds =
                    current
                        .statuses
                        .map {
                                media ->

                            media.id
                        }
                        .toSet()
            )
        }
    }

    fun clearSelection() {

        _uiState.update { current ->

            current.copy(
                selectedIds =
                    emptySet()
            )
        }
    }

    fun shareSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        val result =
            bulkActionManager
                .shareSelected(
                    selected
                )

        viewModelScope.launch {

            _messages.emit(
                result.message
            )
        }

        clearSelection()
    }

    fun favoriteSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .setFavoriteSelected(
                        media =
                            selected,
                        isFavorite =
                            true
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    fun unfavoriteSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .setFavoriteSelected(
                        media =
                            selected,
                        isFavorite =
                            false
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    fun deleteSelectedSavedCopies() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .deleteSavedCopies(
                        selected
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }
}