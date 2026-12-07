package com.muneebdev.statussaver.ui.screens.statuses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.domain.usecase.ScanStatusesResult
import com.muneebdev.statussaver.domain.usecase.ScanStatusesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatusesUiState(
    val sourceType:
    SourceType =
        SourceType.WHATSAPP,
    val statuses:
    List<StatusMedia> =
        emptyList(),
    val sortOrder:
    SortOrder =
        SortOrder.NEWEST_FIRST,
    val isRefreshing:
    Boolean =
        false,
    val errorMessage:
    String? =
        null
)

@HiltViewModel
class StatusesViewModel @Inject constructor(
    savedStateHandle:
    SavedStateHandle,
    private val statusRepository:
    StatusRepository,
    private val scanStatusesUseCase:
    ScanStatusesUseCase
) : ViewModel() {

    private val sourceType =
        runCatching {

            SourceType.valueOf(
                savedStateHandle[
                    "sourceType"
                ] ?: SourceType
                    .WHATSAPP
                    .name
            )
        }.getOrDefault(
            SourceType.WHATSAPP
        )

    private val sortOrder =
        MutableStateFlow(
            SortOrder.NEWEST_FIRST
        )

    private val isRefreshing =
        MutableStateFlow(
            false
        )

    private val errorMessage =
        MutableStateFlow<String?>(
            null
        )

    val uiState =
        combine(
            statusRepository
                .observeBySource(
                    sourceType
                ),
            sortOrder,
            isRefreshing,
            errorMessage
        ) {
                statuses,
                selectedSortOrder,
                refreshing,
                error ->

            val sortedStatuses =
                when (
                    selectedSortOrder
                ) {

                    SortOrder.NEWEST_FIRST -> {

                        statuses.sortedByDescending {
                                media ->
                            media.dateModified
                        }
                    }

                    SortOrder.OLDEST_FIRST -> {

                        statuses.sortedBy {
                                media ->
                            media.dateModified
                        }
                    }
                }

            StatusesUiState(
                sourceType =
                    sourceType,
                statuses =
                    sortedStatuses,
                sortOrder =
                    selectedSortOrder,
                isRefreshing =
                    refreshing,
                errorMessage =
                    error
            )
        }
            .stateIn(
                scope =
                    viewModelScope,
                started =
                    SharingStarted
                        .WhileSubscribed(
                            stopTimeoutMillis =
                                5_000
                        ),
                initialValue =
                    StatusesUiState(
                        sourceType =
                            sourceType
                    )
            )

    init {

        refresh()
    }

    fun refresh() {

        if (
            isRefreshing.value
        ) {

            return
        }

        viewModelScope.launch {

            isRefreshing.value =
                true

            errorMessage.value =
                null

            when (
                val result =
                    scanStatusesUseCase(
                        sourceType
                    )
            ) {

                is ScanStatusesResult.Success -> {

                    errorMessage.value =
                        null
                }

                ScanStatusesResult.NotConnected -> {

                    errorMessage.value =
                        "No ${sourceType.displayName} status folder is connected."
                }

                ScanStatusesResult.PermissionLost -> {

                    errorMessage.value =
                        "Folder access is no longer available. Please reconnect the ${sourceType.displayName} folder."
                }

                is ScanStatusesResult.Failure -> {

                    errorMessage.value =
                        result.message
                }
            }

            isRefreshing.value =
                false
        }
    }

    fun toggleSortOrder() {

        sortOrder.value =
            when (
                sortOrder.value
            ) {

                SortOrder.NEWEST_FIRST ->
                    SortOrder.OLDEST_FIRST

                SortOrder.OLDEST_FIRST ->
                    SortOrder.NEWEST_FIRST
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
}